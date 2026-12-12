package com.example.expensetracker.service;

import com.example.expensetracker.config.JwtConfig;
import com.example.expensetracker.entity.Role;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "test-only-secret-key-with-at-least-32-characters";

    private final JwtConfig config = new JwtConfig();
    private final JwtService jwtService = new JwtService(config.jwtEncoder(SECRET), 5);
    private final JwtDecoder decoder = config.jwtDecoder(SECRET);

    @Test
    void generateToken_containsEmailRoleAndExpiry() {
        String token = jwtService.generateToken("anna@example.com", Role.ADMIN);

        Jwt jwt = decoder.decode(token);

        assertThat(jwt.getSubject()).isEqualTo("anna@example.com");
        assertThat(jwt.getClaimAsStringList("roles")).containsExactly("ADMIN");
        assertThat(jwt.getExpiresAt()).isAfter(Instant.now().plusSeconds(240));
        assertThat(jwt.getExpiresAt()).isBefore(Instant.now().plusSeconds(360));
    }

    @Test
    void decoder_rejectsTokenSignedWithAnotherSecret() {
        String token = jwtService.generateToken("anna@example.com", Role.USER);
        JwtDecoder otherDecoder = config.jwtDecoder("another-secret-key-with-at-least-32-chars");

        assertThatThrownBy(() -> otherDecoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void getExpirationSeconds_returnsMinutesTimes60() {
        assertThat(jwtService.getExpirationSeconds()).isEqualTo(300);
    }
}