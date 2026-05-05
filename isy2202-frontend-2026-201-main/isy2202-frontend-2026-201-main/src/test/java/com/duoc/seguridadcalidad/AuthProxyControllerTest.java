package com.duoc.seguridadcalidad;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class AuthProxyControllerTest {

    private RestTemplate restTemplate;
    private AuthProxyController controller;

    @BeforeEach
    void setUp() {
        restTemplate = mock(RestTemplate.class);
        controller = new AuthProxyController(restTemplate, "http://localhost:8081");
    }

    @Test
    void login_success_returnsBackendResponse() {
        LoginRequest request = new LoginRequest();
        request.setUsername("eduardo");
        request.setPassword("1234");

        when(restTemplate.exchange(
                eq("http://localhost:8081/login"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(String.class)
        )).thenReturn(ResponseEntity.ok("token123"));

        ResponseEntity<String> response = controller.login(request);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("token123", response.getBody());
    }

    @Test
    void profile_withoutAuthorization_returns401() {
        ResponseEntity<String> response = controller.profile(null);

        assertEquals(401, response.getStatusCode().value());
        assertEquals("Authorization token missing", response.getBody());
        verifyNoInteractions(restTemplate);
    }

    @Test
    void profile_withAuthorization_returnsBackendResponse() {
        when(restTemplate.exchange(
                eq("http://localhost:8081/api/secure/profile"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(String.class)
        )).thenReturn(ResponseEntity.ok("perfil ok"));

        ResponseEntity<String> response = controller.profile("Bearer token123");

        assertEquals(200, response.getStatusCode().value());
        assertEquals("perfil ok", response.getBody());
    }

    @Test
    void getRecipes_returnsBackendResponse() {
        when(restTemplate.exchange(
                eq("http://localhost:8081/recipes"),
                eq(HttpMethod.GET),
                isNull(),
                eq(String.class)
        )).thenReturn(ResponseEntity.ok("[]"));

        ResponseEntity<String> response = controller.getRecipes();

        assertEquals(200, response.getStatusCode().value());
        assertEquals("[]", response.getBody());
    }

    @Test
    void searchRecipes_withFilters_returnsBackendResponse() {
        when(restTemplate.exchange(
                contains("http://localhost:8081/recipes/search"),
                eq(HttpMethod.GET),
                isNull(),
                eq(String.class)
        )).thenReturn(ResponseEntity.ok("[recetas]"));

        ResponseEntity<String> response = controller.searchRecipes(
                "Pastel",
                "Chilena",
                "Choclo",
                "Chile",
                "Media"
        );

        assertEquals(200, response.getStatusCode().value());
        assertEquals("[recetas]", response.getBody());
    }

    @Test
    void getRecipeById_returnsBackendResponse() {
        when(restTemplate.exchange(
                eq("http://localhost:8081/recipes/1"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(String.class)
        )).thenReturn(ResponseEntity.ok("receta 1"));

        ResponseEntity<String> response = controller.getRecipeById(1L, "Bearer token123");

        assertEquals(200, response.getStatusCode().value());
        assertEquals("receta 1", response.getBody());
    }

    @Test
    void createRecipe_withoutAuthorization_returns401() {
        RecipeDto recipe = new RecipeDto();

        ResponseEntity<String> response = controller.createRecipe(null, recipe);

        assertEquals(401, response.getStatusCode().value());
        assertEquals("Authorization token missing", response.getBody());
        verifyNoInteractions(restTemplate);
    }

    @Test
    void createRecipe_withAuthorization_returnsBackendResponse() {
        RecipeDto recipe = new RecipeDto();
        recipe.setName("Pastel");

        when(restTemplate.exchange(
                eq("http://localhost:8081/recipes"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(String.class)
        )).thenReturn(ResponseEntity.status(HttpStatus.CREATED).body("creado"));

        ResponseEntity<String> response = controller.createRecipe("Bearer token123", recipe);

        assertEquals(201, response.getStatusCode().value());
        assertEquals("creado", response.getBody());
    }
    @Test
    void login_whenBackendReturnsForbidden_returnsForbidden() {
        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("badpass");

        org.springframework.web.client.HttpClientErrorException exception =
                org.springframework.web.client.HttpClientErrorException.create(
                        HttpStatus.FORBIDDEN,
                        "Forbidden",
                        HttpHeaders.EMPTY,
                        "Credenciales inválidas".getBytes(),
                        null
                );

        when(restTemplate.exchange(
                eq("http://localhost:8081/login"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(String.class)
        )).thenThrow(exception);

        ResponseEntity<String> response = controller.login(request);

        assertEquals(403, response.getStatusCode().value());
        assertEquals("Credenciales inválidas", response.getBody());
    }
    @Test
    void login_whenBackendThrowsException_returns500() {
        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("password");

        when(restTemplate.exchange(
                eq("http://localhost:8081/login"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(String.class)
        )).thenThrow(new RuntimeException("backend no disponible"));

        ResponseEntity<String> response = controller.login(request);

        assertEquals(500, response.getStatusCode().value());
        assertTrue(response.getBody().contains("backend no disponible"));
    }

    @Test
    void profile_whenBackendReturnsForbidden_returnsForbidden() {
        org.springframework.web.client.HttpClientErrorException exception =
                org.springframework.web.client.HttpClientErrorException.create(
                        HttpStatus.FORBIDDEN,
                        "Forbidden",
                        HttpHeaders.EMPTY,
                        "Token inválido".getBytes(),
                        null
                );

        when(restTemplate.exchange(
                eq("http://localhost:8081/api/secure/profile"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(String.class)
        )).thenThrow(exception);

        ResponseEntity<String> response = controller.profile("Bearer token-invalido");

        assertEquals(403, response.getStatusCode().value());
        assertEquals("Token inválido", response.getBody());
    }

    @Test
    void getRecipes_whenBackendThrowsException_returns500() {
        when(restTemplate.exchange(
                eq("http://localhost:8081/recipes"),
                eq(HttpMethod.GET),
                isNull(),
                eq(String.class)
        )).thenThrow(new RuntimeException("error recetas"));

        ResponseEntity<String> response = controller.getRecipes();

        assertEquals(500, response.getStatusCode().value());
        assertTrue(response.getBody().contains("error recetas"));
    }

    @Test
    void createRecipe_whenBackendThrowsException_returns500() {
        RecipeDto recipe = new RecipeDto();
        recipe.setName("Pastel");

        when(restTemplate.exchange(
                eq("http://localhost:8081/recipes"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(String.class)
        )).thenThrow(new RuntimeException("error creando receta"));

        ResponseEntity<String> response = controller.createRecipe("Bearer token123", recipe);

        assertEquals(500, response.getStatusCode().value());
        assertTrue(response.getBody().contains("error creando receta"));
    }
    @Test
    void searchRecipes_withoutFilters_returnsResponse() {
        when(restTemplate.exchange(
                contains("http://localhost:8081/recipes/search"),
                eq(HttpMethod.GET),
                isNull(),
                eq(String.class)
        )).thenReturn(ResponseEntity.ok("[]"));

        ResponseEntity<String> response = controller.searchRecipes(null, null, null, null, null);

        assertEquals(200, response.getStatusCode().value());
    }
    @Test
    void searchRecipes_partialFilters() {
        when(restTemplate.exchange(
                contains("http://localhost:8081/recipes/search"),
                eq(HttpMethod.GET),
                isNull(),
                eq(String.class)
        )).thenReturn(ResponseEntity.ok("[ok]"));

        ResponseEntity<String> response = controller.searchRecipes(
                "Pastel", null, null, null, null
        );

        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void profile_withEmptyToken_returns401() {
        ResponseEntity<String> response = controller.profile("");

        assertEquals(401, response.getStatusCode().value());
        assertEquals("Authorization token missing", response.getBody());
    }
    @Test
    void searchRecipes_whenBackendThrowsException_returns500() {
        when(restTemplate.exchange(
                contains("http://localhost:8081/recipes/search"),
                eq(HttpMethod.GET),
                isNull(),
                eq(String.class)
        )).thenThrow(new RuntimeException("error search"));

        ResponseEntity<String> response = controller.searchRecipes(null, null, null, null, null);

        assertEquals(500, response.getStatusCode().value());
        assertTrue(response.getBody().contains("error search"));
    }

    @Test
    void getRecipeById_whenBackendThrowsException_returns500() {
        when(restTemplate.exchange(
                eq("http://localhost:8081/recipes/1"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(String.class)
        )).thenThrow(new RuntimeException("error detalle"));

        ResponseEntity<String> response = controller.getRecipeById(1L, null);

        assertEquals(500, response.getStatusCode().value());
        assertTrue(response.getBody().contains("error detalle"));
    }

    @Test
    void getRecipeById_withoutAuthorization_returnsBackendResponse() {
        when(restTemplate.exchange(
                eq("http://localhost:8081/recipes/1"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(String.class)
        )).thenReturn(ResponseEntity.ok("receta sin token"));

        ResponseEntity<String> response = controller.getRecipeById(1L, "");

        assertEquals(200, response.getStatusCode().value());
        assertEquals("receta sin token", response.getBody());
    }
@Test
void searchRecipes_whenBackendReturnsForbidden_returnsForbidden() {
    org.springframework.web.client.HttpClientErrorException exception =
            org.springframework.web.client.HttpClientErrorException.create(
                    HttpStatus.FORBIDDEN,
                    "Forbidden",
                    HttpHeaders.EMPTY,
                    "Búsqueda no autorizada".getBytes(),
                    null
            );

    when(restTemplate.exchange(
            contains("http://localhost:8081/recipes/search"),
            eq(HttpMethod.GET),
            isNull(),
            eq(String.class)
    )).thenThrow(exception);

    ResponseEntity<String> response = controller.searchRecipes(null, null, null, null, null);

    assertEquals(403, response.getStatusCode().value());
    assertEquals("Búsqueda no autorizada", response.getBody());
}

    @Test
    void getRecipeById_whenBackendReturnsNotFound_returnsNotFound() {
        org.springframework.web.client.HttpClientErrorException exception =
                org.springframework.web.client.HttpClientErrorException.create(
                        HttpStatus.NOT_FOUND,
                        "Not Found",
                        HttpHeaders.EMPTY,
                        "Receta no encontrada".getBytes(),
                        null
                );

        when(restTemplate.exchange(
                eq("http://localhost:8081/recipes/99"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(String.class)
        )).thenThrow(exception);

        ResponseEntity<String> response = controller.getRecipeById(99L, "Bearer token123");

        assertEquals(404, response.getStatusCode().value());
        assertEquals("Receta no encontrada", response.getBody());
    }    
}