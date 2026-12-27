package nl.wereldfietser.sprekers2.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.inject.Inject;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "AdminDashboardServlet", urlPatterns = {"/admin", "/admin/list"})
public class AdminDashboardServlet extends HttpServlet {

    @Inject
    private AdminSpeakerService speakerService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!isAdminLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        List<SpeakerAdminRow> speakers = speakerService.findAllRows();
        request.setAttribute("speakers", speakers);
        request.getRequestDispatcher("/admin/index.xhtml").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!isAdminLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        Long speakerId = Long.valueOf(request.getParameter("speakerId"));
        String infoReceivedParam = request.getParameter("infoReceived");
        String photosReceivedParam = request.getParameter("photosReceived");
        String approvedParam = request.getParameter("approved");
        Boolean infoReceived = parseCheckboxValue(infoReceivedParam);
        Boolean photosReceived = parseCheckboxValue(photosReceivedParam);
        Boolean approved = parseCheckboxValue(approvedParam);
        speakerService.updateStatus(speakerId, infoReceived, photosReceived, approved);

        response.sendRedirect(request.getContextPath() + "/admin");
    }

    private boolean isAdminLoggedIn(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && Boolean.TRUE.equals(session.getAttribute("adminLoggedIn"));
    }

    private Boolean parseCheckboxValue(String value) {
        if (value == null) {
            return null;
        }
        return "on".equalsIgnoreCase(value)
                || "true".equalsIgnoreCase(value)
                || "1".equals(value);
    }
}
