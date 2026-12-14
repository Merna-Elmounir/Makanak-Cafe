package com.makanak.person3;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    private final PasswordHasher passwordHasher = new PasswordHasher();

    @Test
    void shouldGenerateHashForValidPassword() {
        String hash = passwordHasher.hashPassword("Makanak123");

        assertNotNull(hash);
        assertEquals(3, hash.split(":").length);
    }

    @Test
    void shouldGenerateDifferentHashesForSamePassword() {
        String firstHash = passwordHasher.hashPassword("Makanak123");
        String secondHash = passwordHasher.hashPassword("Makanak123");

        assertNotEquals(firstHash, secondHash);
    }

    @Test
    void shouldVerifyCorrectPassword() {
        String hash = passwordHasher.hashPassword("Makanak123");

        assertTrue(passwordHasher.verifyPassword("Makanak123", hash));
    }

    @Test
    void shouldRejectWrongPassword() {
        String hash = passwordHasher.hashPassword("Makanak123");

        assertFalse(passwordHasher.verifyPassword("WrongPassword", hash));
    }

    @Test
    void shouldRejectInvalidStoredHash() {
        assertFalse(passwordHasher.verifyPassword("Makanak123", "invalid-hash"));
    }

    @Test
    void shouldRejectNullPassword() {
        assertFalse(passwordHasher.verifyPassword(null, "invalid-hash"));
    }

    @Test
    void shouldRejectEmptyPasswordWhenHashing() {
        assertThrows(
                IllegalArgumentException.class,
                () -> passwordHasher.hashPassword("")
        );
    }
}