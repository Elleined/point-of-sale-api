package com.elleined.pointofsaleapi.jwt;

import com.elleined.pointofsaleapi.model.user.Staff;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.security.NoSuchAlgorithmException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

class JWTServiceTest {

    private JWTService jwtService;

    @BeforeEach
    void setUp() throws NoSuchAlgorithmException {
        jwtService = new JWTService();
        ReflectionTestUtils.setField(jwtService, "expiration", 60_000L);
        ReflectionTestUtils.setField(jwtService, "refreshExpiration", 120_000L);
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
    void generateRefreshToken_validEmail_returnsParseableToken() {
        // Arrange
        String email = "refresh@store.com";
        UserDetails userDetails = Staff.builder().email(email).password("hash").build();

        // Act
        String refreshToken = jwtService.generateRefreshToken(email);
        String header = "Bearer " + refreshToken;

        // Assert
        assertThat(jwtService.isTokenValid(header, userDetails)).isTrue();
    }

    @Test
    void isTokenValid_expiredToken_throwsExpiredJwtException() {
        // Arrange
        ReflectionTestUtils.setField(jwtService, "expiration", -1_000L);
        String email = "expired@store.com";
        String token = jwtService.generateToken(email);
        String header = "Bearer " + token;
        UserDetails userDetails = Staff.builder().email(email).password("hash").build();

        // Act
        Throwable thrown = catchThrowable(() -> jwtService.isTokenValid(header, userDetails));

        // Assert
        assertThat(thrown).isNotNull();
    }
}
