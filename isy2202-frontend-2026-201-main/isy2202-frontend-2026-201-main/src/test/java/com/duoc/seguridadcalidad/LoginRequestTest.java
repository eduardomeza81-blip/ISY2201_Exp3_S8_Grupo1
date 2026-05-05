package com.duoc.seguridadcalidad;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LoginRequestTest {

    @Test
    void testGettersAndSetters() {
        LoginRequest request = new LoginRequest();

        request.setUsername("eduardo");
        request.setPassword("1234");

        assertEquals("eduardo", request.getUsername());
        assertEquals("1234", request.getPassword());
    }
    @Test
    void testLoginRequestNullValues() {
        LoginRequest req = new LoginRequest();

        assertNull(req.getUsername());
        assertNull(req.getPassword());
    }
    @Test
    void testLoginRequestSettersAgain() {
        LoginRequest req = new LoginRequest();

        req.setUsername("admin");
        req.setPassword("123");

        assertNotEquals("", req.getUsername());
        assertNotEquals("", req.getPassword());
    }
    @Test
    void testLoginRequestOverwriteValues() {
        LoginRequest req = new LoginRequest();

        req.setUsername("user1");
        req.setPassword("pass1");

        req.setUsername("user2");
        req.setPassword("pass2");

        assertEquals("user2", req.getUsername());
        assertEquals("pass2", req.getPassword());
    }
}