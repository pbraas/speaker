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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

@Path("/speakers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SpeakerResource {

    private static final int MAX_PHOTO_BYTES = 5 * 1024 * 1024;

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
    @Path("/{id}/photo")
    @Consumes({"image/jpeg", "image/png", "image/webp"})
    public Response uploadPhoto(@PathParam("id") Long id, byte[] data) {
        Speaker speaker = speakerRepository.findById(id);
        if (speaker == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        if (data == null || data.length == 0 || data.length > MAX_PHOTO_BYTES) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("message", "Foto is leeg of groter dan 5 MB."))
                    .build();
        }
        String extension = detectExtension(data);
        if (extension == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("message", "Alleen JPG, PNG of WebP is toegestaan."))
                    .build();
        }
        try {
            java.nio.file.Path directory = Paths.get(System.getProperty("photo.upload.dir",
                    System.getProperty("java.io.tmpdir") + java.io.File.separator + "sprekers-photos"));
            Files.createDirectories(directory);
            java.nio.file.Path target = directory.resolve("speaker-" + id + "." + extension);
            if (Files.exists(target)) {
                return Response.status(Response.Status.CONFLICT)
                        .entity(Map.of("message", "Er is al een foto voor deze spreker."))
                        .build();
            }
            Files.write(target, data);
        } catch (IOException e) {
            return Response.serverError().entity(Map.of("message", "Foto kon niet worden opgeslagen.")).build();
        }
        return Response.status(Response.Status.CREATED).build();
    }

    private static String detectExtension(byte[] d) {
        if (d.length > 3 && (d[0] & 0xFF) == 0xFF && (d[1] & 0xFF) == 0xD8 && (d[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (d.length > 8 && (d[0] & 0xFF) == 0x89 && d[1] == 'P' && d[2] == 'N' && d[3] == 'G') {
            return "png";
        }
        if (d.length > 12 && d[0] == 'R' && d[1] == 'I' && d[2] == 'F' && d[3] == 'F'
                && d[8] == 'W' && d[9] == 'E' && d[10] == 'B' && d[11] == 'P') {
            return "webp";
        }
        return null;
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