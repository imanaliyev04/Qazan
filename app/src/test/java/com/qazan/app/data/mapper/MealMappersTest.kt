package com.qazan.app.data.mapper

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MealMappersTest {

    @Test
    fun `numbered ingredient fields become a list`() {
        val json = """
            {
              "idMeal": "1", "strMeal": "Soup", "strCategory": "Starter", "strArea": null,
              "strInstructions": "Boil", "strMealThumb": "https://example.com/1.jpg",
              "strIngredient1": "Water", "strMeasure1": "1 l",
              "strIngredient2": "Salt", "strMeasure2": " ",
              "strIngredient3": "", "strMeasure3": "", "strIngredient4": null
            }
        """

        val meal = Json.parseToJsonElement(json).jsonObject.toMealDetailsEntity()?.toDomain()

        assertEquals(listOf("Water – 1 l", "Salt"), meal?.ingredients)
        assertEquals("Soup", meal?.name)
        assertNull(meal?.area)
    }

    @Test
    fun `record without an id is skipped`() {
        assertNull(Json.parseToJsonElement("""{"strMeal": "Soup"}""").jsonObject.toMealDetailsEntity())
    }
}
