package nl.wereldfietser.sprekers2.admin;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

final class MicrosoftOAuthSettings {

    private final String clientId;
    private final String clientSecret;
    private final String tenantId;
    private final String redirectUri;
    private final Set<String> allowedEmails;
    private final Set<String> allowedDomains;

    private MicrosoftOAuthSettings(String clientId,
                                   String clientSecret,
                                   String tenantId,
                                   String redirectUri,
                                   Set<String> allowedEmails,
                                   Set<String> allowedDomains) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.tenantId = tenantId;
        this.redirectUri = redirectUri;
        this.allowedEmails = allowedEmails;
        this.allowedDomains = allowedDomains;
    }

    static MicrosoftOAuthSettings from(HttpServletRequest request) {
        ServletContext context = request.getServletContext();

        String clientId = readSetting(context, "microsoft.clientId", "MICROSOFT_CLIENT_ID");
        String clientSecret = readSetting(context, "microsoft.clientSecret", "MICROSOFT_CLIENT_SECRET");
        String tenantId = readSetting(context, "microsoft.tenantId", "MICROSOFT_TENANT_ID");
        String redirectUri = readSetting(context, "microsoft.redirectUri", "MICROSOFT_REDIRECT_URI");
        Set<String> allowedEmails = splitCsv(readSetting(context, "microsoft.allowedEmails", "MICROSOFT_ALLOWED_EMAILS"));
        Set<String> allowedDomains = splitCsv(readSetting(context, "microsoft.allowedDomains", "MICROSOFT_ALLOWED_DOMAINS"));

        if (tenantId == null || tenantId.isBlank()) {
            tenantId = "organizations";
        }

        return new MicrosoftOAuthSettings(clientId, clientSecret, tenantId, redirectUri, allowedEmails, allowedDomains);
    }

    boolean hasClientCredentials() {
        return clientId != null && !clientId.isBlank() && clientSecret != null && !clientSecret.isBlank();
    }

    boolean hasLoginRestrictions() {
        return !allowedEmails.isEmpty() || !allowedDomains.isEmpty();
    }

    String authorizeEndpoint() {
        return "https://login.microsoftonline.com/" + tenantId + "/oauth2/v2.0/authorize";
    }

    String tokenEndpoint() {
        return "https://login.microsoftonline.com/" + tenantId + "/oauth2/v2.0/token";
    }

    String resolveRedirectUri(HttpServletRequest request) {
        if (redirectUri != null && !redirectUri.isBlank()) {
            return redirectUri;
        }
        StringBuilder builder = new StringBuilder();
        builder.append(request.getScheme())
                .append("://")
                .append(request.getServerName());

        boolean nonStandardPort = ("http".equalsIgnoreCase(request.getScheme()) && request.getServerPort() != 80)
                || ("https".equalsIgnoreCase(request.getScheme()) && request.getServerPort() != 443);
        if (nonStandardPort) {
            builder.append(':').append(request.getServerPort());
        }
        builder.append(request.getContextPath()).append("/admin/login/microsoft/callback");
        return builder.toString();
    }

    boolean isAllowedEmail(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        if (allowedEmails.contains(normalized)) {
            return true;
        }
        int atIndex = normalized.indexOf('@');
        if (atIndex <= 0 || atIndex == normalized.length() - 1) {
            return false;
        }
        String domain = normalized.substring(atIndex + 1);
        return allowedDomains.contains(domain);
    }

    String clientId() {
        return clientId;
    }

    String clientSecret() {
        return clientSecret;
    }

    private static String readSetting(ServletContext context, String contextParamName, String envName) {
        String systemPropertyValue = System.getProperty(contextParamName);
        if (systemPropertyValue != null && !systemPropertyValue.isBlank()) {
            return systemPropertyValue.trim();
        }
        String value = context.getInitParameter(contextParamName);
        if (value != null && !value.isBlank()) {
            return value.trim();
        }
        String envValue = System.getenv(envName);
        if (envValue != null && !envValue.isBlank()) {
            return envValue.trim();
        }
        return null;
    }

    private static Set<String> splitCsv(String csv) {
        Set<String> result = new LinkedHashSet<>();
        if (csv == null || csv.isBlank()) {
            return result;
        }
        Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(v -> !v.isEmpty())
                .map(v -> v.toLowerCase(Locale.ROOT))
                .forEach(result::add);
        return result;
    }
}
