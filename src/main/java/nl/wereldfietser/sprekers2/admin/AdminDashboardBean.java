package nl.wereldfietser.sprekers2.admin;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.util.List;

@Named
@RequestScoped
public class AdminDashboardBean {

    @Inject
    private AdminSpeakerService speakerService;

    private List<SpeakerAdminRow> speakers;

    public List<SpeakerAdminRow> getSpeakers() {
        if (speakers != null) {
            return speakers;
        }
        if (!isAdminLoggedIn()) {
            speakers = List.of();
            return speakers;
        }
        speakers = speakerService.findAllRows();
        return speakers;
    }

    private boolean isAdminLoggedIn() {
        Object adminLoggedIn = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getSessionMap()
                .get("adminLoggedIn");
        return Boolean.TRUE.equals(adminLoggedIn);
    }
}
