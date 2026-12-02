package io.github.zeekjager.hms.data;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {

    @Test
    void hashesVerifyAndAreSalted() {
        String first = PasswordHasher.hash("demo1234");
        String second = PasswordHasher.hash("demo1234");
        assertNotEquals(first, second, "each hash gets its own salt");
        assertTrue(PasswordHasher.matches("demo1234", first));
        assertTrue(PasswordHasher.matches("demo1234", second));
    }

    @Test
    void rejectsWrongPasswordsAndPlainTextHashes() {
        String hash = PasswordHasher.hash("demo1234");
        assertFalse(PasswordHasher.matches("demo12345", hash));
        assertFalse(PasswordHasher.matches("demo1234", "demo1234"), "plain-text values never match");
        assertFalse(PasswordHasher.matches("demo1234", null));
        assertFalse(PasswordHasher.matches(null, hash));
    }
}
