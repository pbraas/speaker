package nl.wereldfietser.sprekers2.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

@WebServlet(name = "MicrosoftLoginServlet", urlPatterns = {"/admin/login/microsoft"})
public class MicrosoftLoginServlet extends HttpServlet {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        MicrosoftOAuthSettings settings = MicrosoftOAuthSettings.from(request);
        if (!settings.hasClientCredentials()) {
            HttpSession session = request.getSession();
            session.setAttribute("adminLoginError", "Microsoft login is nog niet geconfigureerd (client-id en client-secret ontbreken).");
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        HttpSession session = request.getSession();
        String state = randomToken();
        String nonce = randomToken();
        session.setAttribute("msAuthState", state);
        session.setAttribute("msAuthNonce", nonce);

        String authorizeUrl = settings.authorizeEndpoint()
                + "?client_id=" + encode(settings.clientId())
                + "&response_type=code"
                + "&redirect_uri=" + encode(settings.resolveRedirectUri(request))
                + "&response_mode=query"
                + "&scope=" + encode("openid profile email")
                + "&state=" + encode(state)
                + "&nonce=" + encode(nonce);

        response.sendRedirect(authorizeUrl);
    }

    private static String randomToken() {
        byte[] random = new byte[32];
        SECURE_RANDOM.nextBytes(random);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(random);
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
