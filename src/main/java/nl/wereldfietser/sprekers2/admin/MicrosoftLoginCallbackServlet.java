package nl.wereldfietser.sprekers2.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(name = "MicrosoftLoginCallbackServlet", urlPatterns = {"/admin/login/microsoft/callback"})
public class MicrosoftLoginCallbackServlet extends HttpServlet {

    private static final Pattern JSON_STRING_PATTERN_TEMPLATE = Pattern.compile("\"%s\"\\s*:\\s*\"((?:\\\\.|[^\"])*)\"");
    private static final Logger LOGGER = Logger.getLogger(MicrosoftLoginCallbackServlet.class.getName());
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .build();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            redirectWithError(request, response, "Sessie verlopen. Probeer opnieuw in te loggen.");
            return;
        }

        String error = request.getParameter("error");
        if (error != null && !error.isBlank()) {
            redirectWithError(request, response, "Microsoft login is geannuleerd of mislukt.");
            return;
        }

        String state = request.getParameter("state");
        String expectedState = readAndRemoveSessionString(session, "msAuthState");
        String expectedNonce = readAndRemoveSessionString(session, "msAuthNonce");
        if (state == null || expectedState == null || !state.equals(expectedState)) {
            redirectWithError(request, response, "Ongeldige loginstatus ontvangen. Probeer opnieuw.");
            return;
        }

        String code = request.getParameter("code");
        if (code == null || code.isBlank()) {
            redirectWithError(request, response, "Microsoft logincode ontbreekt.");
            return;
        }

        MicrosoftOAuthSettings settings = MicrosoftOAuthSettings.from(request);
        if (!settings.hasClientCredentials()) {
            redirectWithError(request, response, "Microsoft login is niet geconfigureerd (client-id en client-secret ontbreken).");
            return;
        }
        if (!settings.hasLoginRestrictions()) {
            redirectWithError(request, response, "Microsoft login vereist microsoft.allowedEmails of microsoft.allowedDomains.");
            return;
        }

        try {
            String tokenResponse = exchangeCodeForToken(request, settings, code);
            String idToken = readJsonString(tokenResponse, "id_token");
            if (idToken == null || idToken.isBlank()) {
                redirectWithError(request, response, "Microsoft login mislukt: geen id-token ontvangen.");
                return;
            }

            String payloadJson = decodeJwtPayload(idToken);
            String nonce = readJsonString(payloadJson, "nonce");
            if (expectedNonce == null || nonce == null || !expectedNonce.equals(nonce)) {
                redirectWithError(request, response, "Ongeldige loginbeveiliging ontvangen (nonce).");
                return;
            }

            String email = firstNonBlank(
                    readJsonString(payloadJson, "preferred_username"),
                    readJsonString(payloadJson, "email"),
                    readJsonString(payloadJson, "upn")
            );
            String displayName = firstNonBlank(readJsonString(payloadJson, "name"), email);

            if (!settings.isAllowedEmail(email)) {
                redirectWithError(request, response, "Dit Microsoft-account heeft geen toegang tot de adminomgeving.");
                return;
            }

            session.setAttribute("adminLoggedIn", true);
            session.setAttribute("adminUsername", displayName);
            session.setAttribute("adminEmail", email);
            session.setAttribute("adminLoginProvider", "microsoft");
            response.sendRedirect(request.getContextPath() + "/admin");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            redirectWithError(request, response, "Microsoft login werd onderbroken. Probeer opnieuw.");
        } catch (IllegalStateException e) {
            LOGGER.log(Level.WARNING, "Microsoft OAuth token exchange failed", e);
            redirectWithError(request, response, "Microsoft login mislukt: " + firstNonBlank(e.getMessage(), "onbekende OAuth-fout"));
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Microsoft OAuth callback failed", e);
            redirectWithError(request, response, "Microsoft login mislukt. Controleer de OAuth-instellingen.");
        }
    }

    private String exchangeCodeForToken(HttpServletRequest request, MicrosoftOAuthSettings settings, String code) throws IOException, InterruptedException {
        String form = "client_id=" + encode(settings.clientId())
                + "&client_secret=" + encode(settings.clientSecret())
                + "&grant_type=authorization_code"
                + "&code=" + encode(code)
                + "&redirect_uri=" + encode(settings.resolveRedirectUri(request))
                + "&scope=" + encode("openid profile email");

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(settings.tokenEndpoint()))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();

        HttpResponse<String> response = HTTP_CLIENT.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String errorDescription = readJsonString(response.body(), "error_description");
            throw new IllegalStateException("Token exchange failed: " + (errorDescription != null ? errorDescription : response.body()));
        }
        return response.body();
    }

    private static String decodeJwtPayload(String jwt) {
        String[] parts = jwt.split("\\.");
        if (parts.length < 2) {
            throw new IllegalArgumentException("Invalid JWT token");
        }
        byte[] payload = Base64.getUrlDecoder().decode(parts[1]);
        return new String(payload, StandardCharsets.UTF_8);
    }

    private static String readJsonString(String json, String key) {
        if (json == null || key == null) {
            return null;
        }
        Pattern pattern = Pattern.compile(String.format(JSON_STRING_PATTERN_TEMPLATE.pattern(), Pattern.quote(key)));
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            return null;
        }
        return unescapeJson(matcher.group(1));
    }

    private static String unescapeJson(String value) {
        StringBuilder output = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c != '\\' || i + 1 >= value.length()) {
                output.append(c);
                continue;
            }
            char next = value.charAt(++i);
            switch (next) {
                case '"':
                case '\\':
                case '/':
                    output.append(next);
                    break;
                case 'b':
                    output.append('\b');
                    break;
                case 'f':
                    output.append('\f');
                    break;
                case 'n':
                    output.append('\n');
                    break;
                case 'r':
                    output.append('\r');
                    break;
                case 't':
                    output.append('\t');
                    break;
                case 'u':
                    if (i + 4 < value.length()) {
                        String hex = value.substring(i + 1, i + 5);
                        output.append((char) Integer.parseInt(hex, 16));
                        i += 4;
                    }
                    break;
                default:
                    output.append(next);
            }
        }
        return output.toString();
    }

    private void redirectWithError(HttpServletRequest request, HttpServletResponse response, String message) throws IOException {
        HttpSession session = request.getSession(true);
        session.setAttribute("adminLoginError", message);
        response.sendRedirect(request.getContextPath() + "/admin/login");
    }

    private static String readAndRemoveSessionString(HttpSession session, String key) {
        Object value = session.getAttribute(key);
        session.removeAttribute(key);
        return value instanceof String ? (String) value : null;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
