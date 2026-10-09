package nl.wereldfietser.sprekers2.speaker;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Path("/postcode")
@Produces(MediaType.APPLICATION_JSON)
public class PostcodeLookupResource {

    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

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
                .header("Accept", "application/json")
                .GET()
                .build();

        try {
            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            return Response.status(response.statusCode())
                    .type(MediaType.APPLICATION_JSON)
                    .entity(response.body())
                    .build();
        } catch (IOException e) {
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
}