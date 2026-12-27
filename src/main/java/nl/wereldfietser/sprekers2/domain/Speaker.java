package nl.wereldfietser.sprekers2.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "speakers")
@Getter
@Setter
@NoArgsConstructor
public class Speaker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "approved", nullable = false)
    private boolean approved;

    @Column(name = "full_name", nullable = false, length = 200)
    private String fullName;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "infix", length = 50)
    private String infix;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "address_line", length = 255)
    private String address;

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Column(name = "city", length = 120)
    private String city;

    @Column(name = "country", length = 500)
    private String country;

    @Column(name = "email_address", nullable = false, length = 190)
    private String emailAddress;

    @Column(name = "phone_number", length = 50)
    private String phoneNumber;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", length = 30)
    private Gender gender;

    @Column(name = "social_links", columnDefinition = "TEXT")
    private String socialLinks;

    @Column(name = "recent_travels", columnDefinition = "TEXT")
    private String recentTravels;

    @Column(name = "presentation_topics", columnDefinition = "TEXT")
    private String presentationTopics;

    @Column(name = "cycling_route_year")
    private Integer cyclingRouteYear;

    @Column(name = "previous_presentation_count")
    private Integer previousPresentationCount;

    @Column(name = "previous_presentation_occasion", columnDefinition = "TEXT")
    private String previousPresentationOccasion;

    @Column(name = "info_received", nullable = false)
    private boolean infoReceived;

    @Column(name = "photos_received", nullable = false)
    private boolean photosReceived;

    @Column(name = "speaker_note", columnDefinition = "TEXT")
    private String speakerNote;

    @Column(name = "admin_note", columnDefinition = "TEXT")
    private String adminNote;

    @OneToMany(mappedBy = "speaker")
    private List<SpeakerTopic> speakerTopics = new ArrayList<>();

    @OneToMany(mappedBy = "speaker")
    private List<Presentation> presentations = new ArrayList<>();

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Integer getAge() {
        if (birthDate == null) {
            return null;
        }
        return Period.between(birthDate, LocalDate.now()).getYears();
    }

    @PrePersist
    @PreUpdate
    private void updateFullName() {
        StringBuilder builder = new StringBuilder();

        if (firstName != null && !firstName.isBlank()) {
            builder.append(firstName.trim());
        }
        if (infix != null && !infix.isBlank()) {
            if (builder.length() > 0) {
                builder.append(' ');
            }
            builder.append(infix.trim());
        }
        if (lastName != null && !lastName.isBlank()) {
            if (builder.length() > 0) {
                builder.append(' ');
            }
            builder.append(lastName.trim());
        }

        this.fullName = builder.toString();
    }
}