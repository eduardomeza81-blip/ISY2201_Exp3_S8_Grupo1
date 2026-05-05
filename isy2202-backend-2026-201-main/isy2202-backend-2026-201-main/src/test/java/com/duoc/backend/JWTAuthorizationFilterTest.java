package com.duoc.backend;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class JWTAuthorizationFilterTest {

    @Test
    void testDoFilterLoginPath() throws Exception {
        JWTAuthorizationFilter filter = new JWTAuthorizationFilter();

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        when(request.getServletPath()).thenReturn("/login");

        filter.doFilterInternal(request, response, chain);

        verify(chain, times(1)).doFilter(request, response);
    }

    @Test
    void testDoFilterWithoutToken() throws Exception {
        JWTAuthorizationFilter filter = new JWTAuthorizationFilter();

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        when(request.getServletPath()).thenReturn("/recipes");
        when(request.getHeader(anyString())).thenReturn(null);

        filter.doFilterInternal(request, response, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(chain, times(1)).doFilter(request, response);
    }

    @Test
    void testDoFilterWithValidToken() throws Exception {
        JWTAuthorizationFilter filter = new JWTAuthorizationFilter();
        JWTAuthenticationConfig config = new JWTAuthenticationConfig();
        String token = config.getJWTToken("admin");

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        when(request.getServletPath()).thenReturn("/api/secure/profile");
        when(request.getHeader(Constants.HEADER_AUTHORIZACION_KEY)).thenReturn(token);

        filter.doFilterInternal(request, response, chain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        assertNotNull(auth);
        assertEquals("admin", auth.getPrincipal());
        verify(chain, times(1)).doFilter(request, response);

        SecurityContextHolder.clearContext();
    }

    @Test
    void testDoFilterWithInvalidTokenReturnsForbidden() throws Exception {
        JWTAuthorizationFilter filter = new JWTAuthorizationFilter();

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        when(request.getServletPath()).thenReturn("/api/secure/profile");
        when(request.getHeader(Constants.HEADER_AUTHORIZACION_KEY)).thenReturn("Bearer token-invalido");

        filter.doFilterInternal(request, response, chain);

        verify(response, times(1)).setStatus(HttpServletResponse.SC_FORBIDDEN);
        verify(response, times(1)).sendError(eq(HttpServletResponse.SC_FORBIDDEN), anyString());
        verify(chain, never()).doFilter(request, response);
    }
}