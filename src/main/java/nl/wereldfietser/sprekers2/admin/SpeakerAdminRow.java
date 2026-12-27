package nl.wereldfietser.sprekers2.admin;

import java.time.LocalDateTime;

public class SpeakerAdminRow {

    private Long id;
    private String fullName;
    private String emailAddress;
    private String presentationTopics;
    private boolean infoReceived;
    private boolean photosReceived;
    private boolean approved;
    private LocalDateTime updatedAt;
    private boolean hasPhoto;

    public boolean isHasPhoto() {
        return hasPhoto;
    }

    public void setHasPhoto(boolean hasPhoto) {
        this.hasPhoto = hasPhoto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
    }

    public String getPresentationTopics() {
        return presentationTopics;
    }

    public void setPresentationTopics(String presentationTopics) {
        this.presentationTopics = presentationTopics;
    }

    public boolean isInfoReceived() {
        return infoReceived;
    }

    public void setInfoReceived(boolean infoReceived) {
        this.infoReceived = infoReceived;
    }

    public boolean isPhotosReceived() {
        return photosReceived;
    }

    public void setPhotosReceived(boolean photosReceived) {
        this.photosReceived = photosReceived;
    }

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }


    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
