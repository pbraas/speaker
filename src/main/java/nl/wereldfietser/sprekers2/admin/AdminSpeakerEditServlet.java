package nl.wereldfietser.sprekers2.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.inject.Inject;
import nl.wereldfietser.sprekers2.domain.Gender;

import java.io.IOException;
import java.time.LocalDate;
import java.util.UUID;

@WebServlet(name = "AdminSpeakerEditServlet", urlPatterns = {"/admin/speaker"})
public class AdminSpeakerEditServlet extends HttpServlet {

    @Inject
    private AdminSpeakerService speakerService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!isAdminLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/admin");
            return;
        }

        SpeakerAdminForm speaker = speakerService.findFormById(Long.valueOf(idParam));
        if (speaker == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Spreker niet gevonden");
            return;
        }

        HttpSession session = request.getSession();
        synchronized (session) {
            if (session.getAttribute("photoCsrfToken") == null) {
                session.setAttribute("photoCsrfToken", UUID.randomUUID().toString());
            }
        }

        request.setAttribute("hasPhoto", speakerService.hasPhoto(speaker.getId()));

        request.setAttribute("speaker", speaker);
        request.getRequestDispatcher("/admin/speaker.xhtml").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!isAdminLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        Long speakerId = Long.valueOf(request.getParameter("id"));
        if ("true".equals(request.getParameter("delete"))) {
            speakerService.deleteById(speakerId);
            response.sendRedirect(request.getContextPath() + "/admin");
            return;
        }

        SpeakerAdminForm form = new SpeakerAdminForm();
        form.setId(speakerId);
        form.setFirstName(request.getParameter("firstName"));
        form.setInfix(request.getParameter("infix"));
        form.setLastName(request.getParameter("lastName"));
        form.setAddress(request.getParameter("address"));
        form.setPostalCode(request.getParameter("postalCode"));
        form.setCity(request.getParameter("city"));
        String country = request.getParameter("country");
        if (country == null || country.isBlank()) {
            form.setCountry(null);
        } else {
            form.setCountry(country.trim());
        }
        form.setEmailAddress(request.getParameter("emailAddress"));
        form.setPhoneNumber(request.getParameter("phoneNumber"));
        form.setBirthDate(parseDate(request.getParameter("birthDate")));
        form.setGender(parseGender(request.getParameter("gender")));
        form.setSocialLinks(request.getParameter("socialLinks"));
        form.setRecentTravels(request.getParameter("recentTravels"));
        String presentationTopics = request.getParameter("presentationTopics");
        form.setPresentationTopics(presentationTopics == null ? null : presentationTopics.trim());
        form.setCyclingRouteYear(parseNullableInteger(request.getParameter("cyclingRouteYear")));
        form.setPreviousPresentationCount(parseNullableInteger(request.getParameter("previousPresentationCount")));
        form.setPreviousPresentationOccasion(request.getParameter("previousPresentationOccasion"));
        form.setInfoReceived("on".equals(request.getParameter("infoReceived")));
        form.setPhotosReceived("on".equals(request.getParameter("photosReceived")));
        form.setSpeakerNote(request.getParameter("speakerNote"));
        form.setAdminNote(request.getParameter("adminNote"));
        form.setApproved("on".equals(request.getParameter("approved")));

        if (form.getPresentationTopics() == null || form.getPresentationTopics().isBlank()) {
            request.setAttribute("error", "Onderwerp(en) presentatie is verplicht.");
            request.setAttribute("speaker", form);
            request.setAttribute("hasPhoto", speakerService.hasPhoto(speakerId));
            request.getRequestDispatcher("/admin/speaker.xhtml").forward(request, response);
            return;
        }
        speakerService.saveForm(form);
        response.sendRedirect(request.getContextPath() + "/admin");
    }

    private boolean isAdminLoggedIn(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && Boolean.TRUE.equals(session.getAttribute("adminLoggedIn"));
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDate.parse(value);
    }

    private Integer parseNullableInteger(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return Integer.valueOf(value);
    }

    private Gender parseGender(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Gender.valueOf(value);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
