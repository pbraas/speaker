package nl.wereldfietser.sprekers2.speaker;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.time.Duration;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.TrustManagerFactory;

@Path("/postcode")
@Produces(MediaType.APPLICATION_JSON)
public class PostcodeLookupResource {

    private static final Logger LOGGER = Logger.getLogger(PostcodeLookupResource.class.getName());
    private static final HttpClient HTTP_CLIENT = createHttpClient();

    @GET
    @Path("/lookup")
    public Response lookup(@QueryParam("postcode") String postcode,
                           @QueryParam("houseNumber") String houseNumber) {

        if (postcode == null || postcode.trim().isEmpty() || houseNumber == null || houseNumber.trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"postcode and houseNumber are required\"}")
                    .build();
        }

        String normalizedPostcode = postcode.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
        String query = "fq=postcode:" + URLEncoder.encode(normalizedPostcode, StandardCharsets.UTF_8)
                + "&fq=huisnummer:" + URLEncoder.encode(houseNumber.trim(), StandardCharsets.UTF_8)
                + "&rows=1";

        URI uri = URI.create("https://api.pdok.nl/bzk/locatieserver/search/v3_1/free?" + query);
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/json")
                .GET()
                .build();

        try {
            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            return Response.status(response.statusCode())
                    .type(MediaType.APPLICATION_JSON)
                    .entity(response.body())
                    .build();
        } catch (SSLHandshakeException e) {
            LOGGER.log(Level.WARNING, "Postcode lookup SSL handshake failed for URI {0}", uri);
            LOGGER.log(Level.FINE, "SSL handshake exception details", e);
            return Response.status(Response.Status.BAD_GATEWAY)
                    .entity("{\"error\":\"postcode service SSL handshake failed; controleer truststore/cacert\"}")
                    .build();
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Postcode lookup failed for URI " + uri, e);
            return Response.status(Response.Status.BAD_GATEWAY)
                    .entity("{\"error\":\"postcode service unavailable\"}")
                    .build();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Response.status(Response.Status.BAD_GATEWAY)
                    .entity("{\"error\":\"postcode lookup interrupted\"}")
                    .build();
        }
    }

    private static HttpClient createHttpClient() {
        HttpClient.Builder builder = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(20));

        String trustStorePath = readSetting("postcode.lookup.trustStorePath", "POSTCODE_LOOKUP_TRUST_STORE_PATH");
        if (trustStorePath == null || trustStorePath.isBlank()) {
            return builder.build();
        }

        String trustStoreType = readSetting("postcode.lookup.trustStoreType", "POSTCODE_LOOKUP_TRUST_STORE_TYPE");
        String trustStorePassword = readSetting("postcode.lookup.trustStorePassword", "POSTCODE_LOOKUP_TRUST_STORE_PASSWORD");
        String resolvedType = (trustStoreType == null || trustStoreType.isBlank()) ? KeyStore.getDefaultType() : trustStoreType.trim();
        char[] password = trustStorePassword == null ? null : trustStorePassword.toCharArray();

        try (InputStream trustStoreInputStream = Files.newInputStream(Paths.get(trustStorePath))) {
            KeyStore keyStore = KeyStore.getInstance(resolvedType);
            keyStore.load(trustStoreInputStream, password);

            TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            trustManagerFactory.init(keyStore);

            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, trustManagerFactory.getTrustManagers(), null);
            return builder.sslContext(sslContext).build();
        } catch (IOException | GeneralSecurityException e) {
            throw new IllegalStateException("Invalid postcode lookup truststore configuration", e);
        }
    }

    private static String readSetting(String propertyName, String envName) {
        String propertyValue = System.getProperty(propertyName);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue.trim();
        }

        String envValue = System.getenv(envName);
        if (envValue != null && !envValue.isBlank()) {
            return envValue.trim();
        }

        return null;
    }
}