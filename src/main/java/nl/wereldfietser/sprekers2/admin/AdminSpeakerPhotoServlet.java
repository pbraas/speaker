package nl.wereldfietser.sprekers2.admin;

import jakarta.annotation.Resource;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.sql.DataSource;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;

import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.Part;
import java.io.InputStream;


@MultipartConfig(maxFileSize = 5242880, maxRequestSize = 6291456)
@WebServlet("/admin/photo")
public class AdminSpeakerPhotoServlet extends HttpServlet {

    private static final Set<String> ALLOWED_TYPES =
            Set.of("image/jpeg", "image/png", "image/webp");

    @Resource(lookup = "jdbc/sprekersteam")
    private DataSource dataSource;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !Boolean.TRUE.equals(session.getAttribute("adminLoggedIn"))) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        final long id;
        try {
            id = Long.parseLong(request.getParameter("id"));
        } catch (NumberFormatException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT photo_data, photo_content_type FROM speakers WHERE id = ?")) {
            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                byte[] photo = result.getBytes("photo_data");
                String contentType = result.getString("photo_content_type");
                if (photo == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                if (!ALLOWED_TYPES.contains(contentType)) {
                    throw new ServletException("Ongeldig opgeslagen fotoformaat.");
                }

                response.setContentType(contentType);
                response.setContentLength(photo.length);
                response.setHeader("Cache-Control", "private, no-store");
                response.setHeader("X-Content-Type-Options", "nosniff");
                response.getOutputStream().write(photo);
            }
        } catch (SQLException exception) {
            throw new ServletException("Foto kon niet worden opgehaald.", exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !Boolean.TRUE.equals(session.getAttribute("adminLoggedIn"))) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        Object expectedToken = session.getAttribute("photoCsrfToken");
        String submittedToken = request.getParameter("csrf");
        if (!(expectedToken instanceof String)
                || submittedToken == null
                || !expectedToken.equals(submittedToken)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        final long id;
        try {
            id = Long.parseLong(request.getParameter("id"));
            if (id <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Ongeldige spreker.");
            return;
        }

        String action = request.getParameter("action");
        byte[] data = null;
        String contentType = null;

        if ("replace".equals(action)) {
            Part part = request.getPart("photo");
            if (part == null || part.getSize() == 0 || part.getSize() > 5 * 1024 * 1024) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "Kies een foto van maximaal 5 MB.");
                return;
            }

            try (InputStream input = part.getInputStream()) {
                data = input.readNBytes(5 * 1024 * 1024 + 1);
            }

            if (data.length > 5 * 1024 * 1024) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Foto is groter dan 5 MB.");
                return;
            }

            contentType = detectPhotoType(data);
            if (contentType == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "Alleen JPG, PNG of WebP is toegestaan.");
                return;
            }
        } else if (!"delete".equals(action)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Onbekende fotoactie.");
            return;
        }

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE speakers SET photo_data = ?, photo_content_type = ? WHERE id = ?")) {
            statement.setBytes(1, data);
            statement.setString(2, contentType);
            statement.setLong(3, id);

            int updated = statement.executeUpdate();
            if (updated == 0) {
                try (PreparedStatement check = connection.prepareStatement(
                        "SELECT 1 FROM speakers WHERE id = ?")) {
                    check.setLong(1, id);
                    try (ResultSet result = check.executeQuery()) {
                        if (!result.next()) {
                            response.sendError(HttpServletResponse.SC_NOT_FOUND);
                            return;
                        }
                    }
                }
            }
        } catch (SQLException exception) {
            throw new ServletException("Foto kon niet worden opgeslagen.", exception);
        }

        response.sendRedirect(request.getContextPath() + "/admin/speaker?id=" + id);
    }

    private static String detectPhotoType(byte[] data) {
        if (data.length >= 3
                && (data[0] & 0xFF) == 0xFF
                && (data[1] & 0xFF) == 0xD8
                && (data[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        if (data.length >= 8
                && (data[0] & 0xFF) == 0x89
                && data[1] == 'P' && data[2] == 'N' && data[3] == 'G'
                && data[4] == 0x0D && data[5] == 0x0A
                && data[6] == 0x1A && data[7] == 0x0A) {
            return "image/png";
        }
        if (data.length >= 12
                && data[0] == 'R' && data[1] == 'I'
                && data[2] == 'F' && data[3] == 'F'
                && data[8] == 'W' && data[9] == 'E'
                && data[10] == 'B' && data[11] == 'P') {
            return "image/webp";
        }
        return null;
    }
}