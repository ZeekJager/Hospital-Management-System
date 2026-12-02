package io.github.zeekjager.hms.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ValidatorsTest {

    @Test
    void emails() {
        assertNull(Validators.email("hanna.t@hilcoe.net"));
        assertNotNull(Validators.email("hanna@"));
        assertNotNull(Validators.email("not an email"));
    }

    @Test
    void phones() {
        assertNull(Validators.phone("+251 911 234 567"));
        assertNull(Validators.phone("0911-234567"));
        assertNotNull(Validators.phone("12ab"));
    }

    @Test
    void usernames() {
        assertNull(Validators.username("dr.abebe"));
        assertNotNull(Validators.username("ab"));
        assertNotNull(Validators.username("robert'); DROP TABLE patients;--"));
    }

    @Test
    void dates() {
        assertEquals(LocalDate.of(1990, 5, 17), Validators.parseDate("1990-05-17"));
        assertNull(Validators.parseDate("17/05/1990"));
        assertNull(Validators.pastDate("1990-05-17"));
        assertNotNull(Validators.pastDate(LocalDate.now().plusDays(3).toString()));
    }
}
