package com.duoc.backend;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class JWTAuthenticationConfigTest {

    @Test
    void testGetJWTToken() {
        JWTAuthenticationConfig config = new JWTAuthenticationConfig();
        String token = config.getJWTToken("user");

        assertNotNull(token);
        assertTrue(token.contains("Bearer"));
    }
}