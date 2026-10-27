package nl.wereldfietser.sprekers2.speaker;

import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import nl.wereldfietser.sprekers2.domain.Speaker;

import java.util.List;
import java.util.Map;

@Path("/speakers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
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

    @POST
    public Response create(Speaker speaker) {
        if (speaker == null || speaker.getEmailAddress() == null || speaker.getEmailAddress().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("message", "emailAddress is verplicht."))
                    .build();
        }

        Speaker existing = speakerRepository.findByEmailAddress(speaker.getEmailAddress());
        if (existing != null) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(Map.of("message", "Er bestaat al een spreker met dit e-mailadres.", "speakerId", existing.getId()))
                    .build();
        }

        try {
            Speaker saved = speakerRepository.save(speaker);
            return Response.status(Response.Status.CREATED).entity(saved).build();
        } catch (PersistenceException exception) {
            Speaker duplicate = speakerRepository.findByEmailAddress(speaker.getEmailAddress());
            if (duplicate != null) {
                return Response.status(Response.Status.CONFLICT)
                        .entity(Map.of("message", "Er bestaat al een spreker met dit e-mailadres.", "speakerId", duplicate.getId()))
                        .build();
            }
            throw exception;
        }
    }
}