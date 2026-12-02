package io.github.zeekjager.hms.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class EntityTypeTest {

    private static final Pattern IDENTIFIER = Pattern.compile("^[a-z_]+$");

    @Test
    void sqlIdentifiersAreSafeConstants() {
        for (EntityType type : EntityType.values()) {
            assertTrue(IDENTIFIER.matcher(type.table()).matches(), type.table());
            for (Field field : type.fields()) {
                assertTrue(IDENTIFIER.matcher(field.storageColumn()).matches(), field.storageColumn());
            }
        }
        for (Role role : Role.values()) {
            assertTrue(IDENTIFIER.matcher(role.table()).matches(), role.table());
        }
    }

    @Test
    void everyListStartsWithTheNameAndHasLogins() {
        for (EntityType type : EntityType.values()) {
            assertEquals("name", type.listedFields().get(0).column());
            assertTrue(type.fields().stream().anyMatch(f -> f.kind() == Field.Kind.USERNAME));
            assertTrue(type.fields().stream().anyMatch(f -> f.kind() == Field.Kind.PASSWORD));
        }
    }

    @Test
    void passwordsAreStoredAsHashes() {
        Field password = EntityType.DOCTOR.fields().stream()
                .filter(f -> f.kind() == Field.Kind.PASSWORD).findFirst().orElseThrow();
        assertEquals("password_hash", password.storageColumn());
    }
}
