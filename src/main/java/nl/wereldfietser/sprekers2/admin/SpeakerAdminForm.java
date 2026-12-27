package nl.wereldfietser.sprekers2.admin;

import nl.wereldfietser.sprekers2.domain.Gender;

import java.time.LocalDate;

public class SpeakerAdminForm {

    private Long id;
    private String firstName;
    private String infix;
    private String lastName;
    private String address;
    private String postalCode;
    private String city;
    private String country;
    private String emailAddress;
    private String phoneNumber;
    private LocalDate birthDate;
    private Gender gender;
    private String socialLinks;
    private String recentTravels;
    private String presentationTopics;
    private Integer cyclingRouteYear;
    private Integer previousPresentationCount;
    private String previousPresentationOccasion;
    private boolean infoReceived;
    private boolean photosReceived;
    private String speakerNote;
    private String adminNote;
    private boolean approved;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getInfix() {
        return infix;
    }

    public void setInfix(String infix) {
        this.infix = infix;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFullName() {
        StringBuilder builder = new StringBuilder();
        if (firstName != null && !firstName.isBlank()) {
            builder.append(firstName.trim());
        }
        if (infix != null && !infix.isBlank()) {
            if (!builder.isEmpty()) {
                builder.append(' ');
            }
            builder.append(infix.trim());
        }
        if (lastName != null && !lastName.isBlank()) {
            if (!builder.isEmpty()) {
                builder.append(' ');
            }
            builder.append(lastName.trim());
        }
        return builder.toString();
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public String getSocialLinks() {
        return socialLinks;
    }

    public void setSocialLinks(String socialLinks) {
        this.socialLinks = socialLinks;
    }

    public String getRecentTravels() {
        return recentTravels;
    }

    public void setRecentTravels(String recentTravels) {
        this.recentTravels = recentTravels;
    }

    public String getPresentationTopics() {
        return presentationTopics;
    }

    public void setPresentationTopics(String presentationTopics) {
        this.presentationTopics = presentationTopics;
    }

    public Integer getCyclingRouteYear() {
        return cyclingRouteYear;
    }

    public void setCyclingRouteYear(Integer cyclingRouteYear) {
        this.cyclingRouteYear = cyclingRouteYear;
    }

    public Integer getPreviousPresentationCount() {
        return previousPresentationCount;
    }

    public void setPreviousPresentationCount(Integer previousPresentationCount) {
        this.previousPresentationCount = previousPresentationCount;
    }

    public String getPreviousPresentationOccasion() {
        return previousPresentationOccasion;
    }

    public void setPreviousPresentationOccasion(String previousPresentationOccasion) {
        this.previousPresentationOccasion = previousPresentationOccasion;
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

    public String getSpeakerNote() {
        return speakerNote;
    }

    public void setSpeakerNote(String speakerNote) {
        this.speakerNote = speakerNote;
    }

    public String getAdminNote() {
        return adminNote;
    }

    public void setAdminNote(String adminNote) {
        this.adminNote = adminNote;
    }

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }
}
