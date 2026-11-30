package com.example.taskmanager;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private static final String SECRET = "test-secret-key-with-at-least-32-characters-123";
    private static final String OTHER_SECRET = "another-secret-key-with-at-least-32-chars-999";

    @Test
    void tokenGivesBackSameUsername() {
        // Arrange
        JwtService jwtService = new JwtService(SECRET, 3600000);

        // Act
        String token = jwtService.generateToken("alice");
        String username = jwtService.extractUsername(token);

        // Assert
        assertEquals("alice", username);
    }

    @Test
    void tokenSignedWithDifferentSecretIsRejected() {
        // Arrange: a "forger" with a different secret makes a token
        JwtService forger = new JwtService(OTHER_SECRET, 3600000);
        JwtService realService = new JwtService(SECRET, 3600000);
        String fakeToken = forger.generateToken("alice");

        // Act + Assert: our real service must refuse it
        assertThrows(Exception.class, () -> realService.extractUsername(fakeToken));
    }
}