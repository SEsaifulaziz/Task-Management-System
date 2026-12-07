package com.devsaif.task.management.service;

import com.devsaif.task.management.config.JwtProperties;
import com.devsaif.task.management.entity.PlatformRole;
import com.devsaif.task.management.entity.UserEntity;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

public class JwtTokenServiceTest {

    private static final String SECRET = "unit-test-secret-that-is-at-least-32-characters-long";

    private JwtTokenService tokenService;
    private JwtDecoder decoder;
    private UserEntity user;

    private static SecretKey keyFor(String secret) {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    private static JwtDecoder decoderFor(SecretKey key) {
        return NimbusJwtDecoder.withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    @BeforeEach
    void setUp() {
        SecretKey key = keyFor(SECRET);
        tokenService = new JwtTokenService(
                new NimbusJwtEncoder(new ImmutableSecret<>(key)),
                new JwtProperties(SECRET, 30));
        decoder = decoderFor(key);

        // Assign to the class field (no 'UserEntity' type prefix)
        user = UserEntity.builder()
                .id(5L)
                .name("Ali")
                .email("ali@example.com")
                .passwordHash("hash")
                .platformRole(PlatformRole.ROLE_USER)
                .build();
    }

    @Test
    void shouldIssueTokenWithSubjectEmailRoleAndExpiry() {
        // Use the 'user' initialized in setUp()
        Jwt jwt = decoder.decode(tokenService.generateToken(user));

        assertEquals("5", jwt.getSubject());
        assertEquals("ali@example.com", jwt.getClaimAsString("email"));
        assertTrue(jwt.getClaimAsStringList("roles").contains("ROLE_USER"));
        assertEquals(30, Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt()).toMinutes());
    }

    @Test
    void shouldNotAcceptTokenSignedWithAnotherSecret() {
        String token = tokenService.generateToken(user);
        JwtDecoder otherDecoder = decoderFor(keyFor("another-secret-that-is-also-32-character-long"));

        assertThrows(JwtException.class, () -> otherDecoder.decode(token));
    }

    @Test
    void shouldReportExpiryInSeconds() {
        assertEquals(1800, tokenService.getExpiresInSeconds());
    }
}
