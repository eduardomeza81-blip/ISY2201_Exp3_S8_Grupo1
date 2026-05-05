package com.duoc.seguridadcalidad;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RecipeDtoTest {

    @Test
    void testGettersAndSetters() {
        RecipeDto dto = new RecipeDto();

        dto.setName("Pastel");
        dto.setCuisineType("Chilena");
        dto.setCountryOfOrigin("Chile");
        dto.setDifficulty("Media");

        assertEquals("Pastel", dto.getName());
        assertEquals("Chilena", dto.getCuisineType());
        assertEquals("Chile", dto.getCountryOfOrigin());
        assertEquals("Media", dto.getDifficulty());
    }
    @Test
    void testRecipeDtoNullValues() {
        RecipeDto dto = new RecipeDto();

        assertNull(dto.getName());
        assertNull(dto.getCuisineType());
        assertNull(dto.getCountryOfOrigin());
        assertNull(dto.getDifficulty());
        assertNull(dto.getInstructions());
        assertNull(dto.getCookTimeMinutes());
    }
    @Test
    void testRecipeDtoLists() {
        RecipeDto dto = new RecipeDto();

        java.util.List<String> ingredients = java.util.List.of("harina", "huevo");
        java.util.List<String> photos = java.util.List.of("img1.jpg");

        dto.setIngredients(ingredients);
        dto.setPhotos(photos);

        assertEquals(ingredients, dto.getIngredients());
        assertEquals(photos, dto.getPhotos());
    }
}