package nl.wereldfietser.sprekers2.speaker;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import nl.wereldfietser.sprekers2.domain.Speaker;

import java.util.List;

@Path("/speakers")
@Produces(MediaType.APPLICATION_JSON)
public class SpeakerResource {

    @Inject
    private SpeakerRepository speakerRepository;

    @GET
    public List<Speaker> findAll() {
        return speakerRepository.findAll();
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Long id) {
        Speaker speaker = speakerRepository.findById(id);
        if (speaker == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(speaker).build();
    }
}