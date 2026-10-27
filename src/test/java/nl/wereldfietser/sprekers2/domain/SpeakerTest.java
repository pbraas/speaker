package nl.wereldfietser.sprekers2.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpeakerTest {

    @Test
    void getAgeCalculatesYearsFromBirthDate() {
        Speaker speaker = new Speaker();
        speaker.setBirthDate(LocalDate.now().minusYears(35));

        assertEquals(Integer.valueOf(35), speaker.getAge());
    }

    @Test
    void presentationDetailsCanBeStored() {
        Speaker speaker = new Speaker();
        speaker.setPresentationTopics("Fietsen met kinderen");
        speaker.setCyclingRouteYear(2022);
        speaker.setPreviousPresentationCount(3);
        speaker.setPreviousPresentationOccasion("Fietsevenement");

        assertEquals("Fietsen met kinderen", speaker.getPresentationTopics());
        assertEquals(Integer.valueOf(2022), speaker.getCyclingRouteYear());
        assertEquals(Integer.valueOf(3), speaker.getPreviousPresentationCount());
        assertEquals("Fietsevenement", speaker.getPreviousPresentationOccasion());
    }
}
