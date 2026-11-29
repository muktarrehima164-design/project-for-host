package com.ethiocareer.security;

import org.junit.Before;
import org.junit.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import static org.junit.Assert.*;

public class JwtTokenProviderTest {

    private JwtTokenProvider provider;

    private JwtTokenProvider newProvider(String secret, int expirationMs) {
        JwtTokenProvider p = new JwtTokenProvider();
        ReflectionTestUtils.setField(p, "jwtSecret", secret);
        ReflectionTestUtils.setField(p, "jwtExpirationMs", expirationMs);
        return p;
    }

    private Authentication authFor(String email) {
        UserDetails details = new org.springframework.security.core.userdetails.User(
            email, "password", Collections.emptyList());
        return new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
    }

    @Before
    public void setUp() {
        provider = newProvider("unit-test-secret-key-for-jwt-123456", 60000);
    }

    @Test
    public void testGenerateToken_ProducesValidToken() {
        String token = provider.generateToken(authFor("user@test.com"));

        assertNotNull(token);
        assertTrue(provider.validateToken(token));
    }

    @Test
    public void testGetUsernameFromToken_ReturnsTheEmail() {
        String token = provider.generateToken(authFor("user@test.com"));

        assertEquals("user@test.com", provider.getUsernameFromToken(token));
    }

    @Test
    public void testValidateToken_RandomText_ReturnsFalse() {
        assertFalse(provider.validateToken("this-is-not-a-jwt"));
    }

    @Test
    public void testValidateToken_EmptyString_ReturnsFalse() {
        assertFalse(provider.validateToken(""));
    }

    @Test
    public void testValidateToken_SignedWithDifferentSecret_ReturnsFalse() {
        JwtTokenProvider other = newProvider("a-completely-different-secret-key-98765", 60000);
        String foreignToken = other.generateToken(authFor("user@test.com"));

        assertFalse(provider.validateToken(foreignToken));
    }

    @Test
    public void testValidateToken_ExpiredToken_ReturnsFalse() {
        JwtTokenProvider expiredProvider = newProvider("unit-test-secret-key-for-jwt-123456", -1000);
        String expiredToken = expiredProvider.generateToken(authFor("user@test.com"));

        assertFalse(provider.validateToken(expiredToken));
    }
}
