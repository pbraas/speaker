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
}
