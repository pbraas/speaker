package nl.wereldfietser.sprekers2.admin;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import nl.wereldfietser.sprekers2.domain.Speaker;

import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

@ApplicationScoped
public class AdminSpeakerService {

    @PersistenceContext(unitName = "sprekersPU")
    private EntityManager entityManager;

    public List<SpeakerAdminRow> findAllRows() {
        List<?> photoIds = entityManager.createNativeQuery(
                "SELECT id FROM speakers WHERE photo_data IS NOT NULL AND photo_content_type IS NOT NULL"
        ).getResultList();

        Set<Long> speakersWithPhotos = new HashSet<>();
        for (Object id : photoIds) {
            speakersWithPhotos.add(((Number) id).longValue());
        }
        List<Speaker> speakers = entityManager.createQuery(
                        "SELECT s FROM Speaker s ORDER BY s.fullName", Speaker.class)
                .setHint("eclipselink.refresh", true)
                .getResultList();

        List<SpeakerAdminRow> rows = new ArrayList<>();
        for (Speaker speaker : speakers) {
            SpeakerAdminRow row = new SpeakerAdminRow();
            row.setId(speaker.getId());
            row.setFullName(speaker.getFullName());
            row.setEmailAddress(speaker.getEmailAddress());
            row.setPresentationTopics(speaker.getPresentationTopics());
            row.setInfoReceived(speaker.isInfoReceived());
            row.setPhotosReceived(speaker.isPhotosReceived());
            row.setApproved(speaker.isApproved());
            row.setUpdatedAt(speaker.getUpdatedAt());
            row.setHasPhoto(speakersWithPhotos.contains(speaker.getId()));
            rows.add(row);
        }
        return rows;
    }

    public SpeakerAdminForm findFormById(Long id) {
        Speaker speaker = findById(id);
        if (speaker == null) {
            return null;
        }

        SpeakerAdminForm form = new SpeakerAdminForm();
        form.setId(speaker.getId());
        form.setFirstName(speaker.getFirstName());
        form.setInfix(speaker.getInfix());
        form.setLastName(speaker.getLastName());
        form.setAddress(speaker.getAddress());
        form.setPostalCode(speaker.getPostalCode());
        form.setCity(speaker.getCity());
        form.setCountry(speaker.getCountry());
        form.setEmailAddress(speaker.getEmailAddress());
        form.setPhoneNumber(speaker.getPhoneNumber());
        form.setBirthDate(speaker.getBirthDate());
        form.setGender(speaker.getGender());
        form.setSocialLinks(speaker.getSocialLinks());
        form.setRecentTravels(speaker.getRecentTravels());
        form.setPresentationTopics(speaker.getPresentationTopics());
        form.setCyclingRouteYear(speaker.getCyclingRouteYear());
        form.setPreviousPresentationCount(speaker.getPreviousPresentationCount());
        form.setPreviousPresentationOccasion(speaker.getPreviousPresentationOccasion());
        form.setInfoReceived(speaker.isInfoReceived());
        form.setPhotosReceived(speaker.isPhotosReceived());
        form.setSpeakerNote(speaker.getSpeakerNote());
        form.setAdminNote(speaker.getAdminNote());
        form.setApproved(speaker.isApproved());
        return form;
    }

    public Speaker findById(Long id) {
        return entityManager.find(Speaker.class, id);
    }

    @Transactional
    public void save(Speaker speaker) {
        if (speaker.getId() == null) {
            entityManager.persist(speaker);
        } else {
            entityManager.merge(speaker);
        }
    }

    @Transactional
    public void saveForm(SpeakerAdminForm form) {
        Speaker speaker = findById(form.getId());
        if (speaker == null) {
            speaker = new Speaker();
        }

        speaker.setFirstName(form.getFirstName());
        speaker.setInfix(form.getInfix());
        speaker.setLastName(form.getLastName());
        speaker.setAddress(form.getAddress());
        speaker.setPostalCode(form.getPostalCode());
        speaker.setCity(form.getCity());
        speaker.setCountry(form.getCountry());
        speaker.setEmailAddress(form.getEmailAddress());
        speaker.setPhoneNumber(form.getPhoneNumber());
        speaker.setBirthDate(form.getBirthDate());
        speaker.setGender(form.getGender());
        speaker.setSocialLinks(form.getSocialLinks());
        speaker.setRecentTravels(form.getRecentTravels());
        speaker.setPresentationTopics(form.getPresentationTopics());
        speaker.setCyclingRouteYear(form.getCyclingRouteYear());
        speaker.setPreviousPresentationCount(form.getPreviousPresentationCount());
        speaker.setPreviousPresentationOccasion(form.getPreviousPresentationOccasion());
        speaker.setInfoReceived(form.isInfoReceived());
        speaker.setPhotosReceived(form.isPhotosReceived());
        speaker.setSpeakerNote(form.getSpeakerNote());
        speaker.setAdminNote(form.getAdminNote());
        speaker.setApproved(form.isApproved());
        save(speaker);
    }

    @Transactional
    public void updateStatus(Long id, Boolean infoReceived, Boolean photosReceived, Boolean approved) {
        Speaker speaker = findById(id);
        if (speaker == null) {
            return;
        }
        if (infoReceived != null) {
            speaker.setInfoReceived(infoReceived);
        }
        if (photosReceived != null) {
            speaker.setPhotosReceived(photosReceived);
        }
        if (approved != null) {
            speaker.setApproved(approved);
        }
        save(speaker);
    }

    @Transactional
    public void deleteById(Long id) {
        Speaker speaker = findById(id);
        if (speaker == null) {
            return;
        }
        entityManager.remove(speaker);
    }

    public boolean hasPhoto(Long speakerId) {
        Number count = (Number) entityManager.createNativeQuery(
                "SELECT COUNT(*) FROM speakers WHERE id = ?1 "
                        + "AND photo_data IS NOT NULL"
        ).setParameter(1, speakerId).getSingleResult();

        return count.longValue() > 0;
    }
}
