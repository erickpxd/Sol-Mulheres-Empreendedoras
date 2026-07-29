package com.sol.security;

import com.sol.TestFixtures;
import com.sol.entity.Role;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "012345678901234567890123456789012345678901234567890123456789";

    @Test
    void generatedTokenContainsUserIdentityAndIsValid() {
        JwtService jwtService = new JwtService(new JwtProperties(SECRET, "sol-backend", 120L));
        var user = TestFixtures.user(UUID.randomUUID(), "maria@example.com", Role.ADMIN);

        String token = jwtService.generateToken(user);

        assertThat(jwtService.extractUsername(token)).isEqualTo("maria@example.com");
        assertThat(jwtService.isTokenValid(token, "maria@example.com")).isTrue();
        assertThat(jwtService.isTokenValid(token, "other@example.com")).isFalse();
        assertThat(jwtService.getExpirationSeconds()).isEqualTo(7200L);
    }

    @Test
    void tokenWithInvalidIssuerIsRejected() {
        JwtService issuerA = new JwtService(new JwtProperties(SECRET, "sol-backend", 120L));
        JwtService issuerB = new JwtService(new JwtProperties(SECRET, "other-issuer", 120L));
        var user = TestFixtures.user(UUID.randomUUID(), "maria@example.com", Role.CLIENT);
        String token = issuerA.generateToken(user);

        assertThatThrownBy(() -> issuerB.extractUsername(token))
                .isInstanceOf(JwtException.class);
    }
}
