package com.elleined.pointofsaleapi.jwt;

import com.elleined.pointofsaleapi.model.user.Staff;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

class JWTServiceTest {

    private static final String TEST_SECRET = "ZGV2LW9ubHktcG9pbnQtb2Ytc2FsZS1hcGktc2VjcmV0LWtleS1jaGFuZ2UtaW4tcHJvZA==";
    private static final long TEST_EXPIRATION_MS = 60_000L;

    private JWTService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JWTService(TEST_SECRET, TEST_EXPIRATION_MS);
    }

    @Test
    void generateToken_validUser_extractsEmailAndValidatesToken() {
        // Arrange
        String email = "alice@store.com";
        UserDetails userDetails = Staff.builder().email(email).password("hash").build();

        // Act
        String token = jwtService.generateToken(email);
        String header = "Bearer " + token;

        // Assert
        assertThat(jwtService.getEmail(header)).isEqualTo(email);
        assertThat(jwtService.isTokenValid(header, userDetails)).isTrue();
    }

    @Test
    void isTokenValid_differentUser_returnsFalse() {
        // Arrange
        String token = jwtService.generateToken("alice@store.com");
        String header = "Bearer " + token;
        UserDetails otherUser = Staff.builder().email("bob@store.com").password("hash").build();

        // Act
        boolean valid = jwtService.isTokenValid(header, otherUser);

        // Assert
        assertThat(valid).isFalse();
    }

    @Test
    void isTokenValid_expiredToken_throwsExpiredJwtException() {
        // Arrange
        JWTService expiredJwtService = new JWTService(TEST_SECRET, -1_000L);
        String email = "expired@store.com";
        String token = expiredJwtService.generateToken(email);
        String header = "Bearer " + token;
        UserDetails userDetails = Staff.builder().email(email).password("hash").build();

        // Act
        Throwable thrown = catchThrowable(() -> expiredJwtService.isTokenValid(header, userDetails));

        // Assert
        assertThat(thrown).isNotNull();
    }

    @Test
    void getEmail_missingBearerPrefix_throwsIllegalArgumentException() {
        // Arrange
        String rawToken = jwtService.generateToken("alice@store.com");

        // Act
        Throwable thrown = catchThrowable(() -> jwtService.getEmail(rawToken));

        // Assert
        assertThat(thrown)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Bearer");
    }
}
