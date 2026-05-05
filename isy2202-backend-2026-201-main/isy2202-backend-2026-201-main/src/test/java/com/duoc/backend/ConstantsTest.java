package com.duoc.backend;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ConstantsTest {

    @Test
    void testConstantsValues() {
        assertNotNull(Constants.SUPER_SECRET_KEY);
        assertNotNull(Constants.HEADER_AUTHORIZACION_KEY);
        assertNotNull(Constants.TOKEN_BEARER_PREFIX);
    }
}