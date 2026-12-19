package com.qazan.app.domain.usecase

import com.qazan.app.domain.common.AppError
import com.qazan.app.domain.model.MealDetails
import com.qazan.app.domain.model.RecipeCategory
import com.qazan.app.domain.model.RecipeDraft
import com.qazan.app.domain.model.RecipeField
import com.qazan.app.domain.model.SortOrder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeUseCasesTest {

    private val draft = RecipeDraft(
        title = "  Beshbarmak ",
        category = RecipeCategory.MAIN,
        ingredients = "Beef\n\n  Dough \n",
        steps = "Boil the meat",
        cookTime = "120",
        photoPath = null,
    )

    @Test
    fun `new recipe is trimmed and gets an id`() = runTest {
        val repository = FakeRecipeRepository()
        val saveRecipe = SaveRecipeUseCase(repository, now = { 100 }, newId = { "new" })

        assertEquals(SaveRecipeResult.Saved, saveRecipe(draft, existingId = null))

        val saved = repository.stored.value.single()
        assertEquals("new", saved.id)
        assertEquals("Beshbarmak", saved.title)
        assertEquals(listOf("Beef", "Dough"), saved.ingredients)
        assertEquals(120, saved.cookTimeMinutes)
        assertEquals(100, saved.createdAt)
    }

    @Test
    fun `editing keeps the creation date and the favorite mark`() = runTest {
        val repository = FakeRecipeRepository(recipe("1", isFavorite = true, createdAt = 5))
        val saveRecipe = SaveRecipeUseCase(repository, now = { 100 })

        saveRecipe(draft, existingId = "1")

        val saved = repository.stored.value.single()
        assertEquals("Beshbarmak", saved.title)
        assertEquals(5, saved.createdAt)
        assertEquals(100, saved.updatedAt)
        assertTrue(saved.isFavorite)
    }

    @Test
    fun `invalid form is not saved`() = runTest {
        val repository = FakeRecipeRepository()
        val invalid = draft.copy(title = " ", ingredients = "\n", steps = "", cookTime = "0")

        val result = SaveRecipeUseCase(repository)(invalid, existingId = null)

        assertEquals(SaveRecipeResult.Invalid(RecipeField.entries.toSet()), result)
        assertTrue(repository.stored.value.isEmpty())
    }

    @Test
    fun `cooking time is optional`() = runTest {
        val repository = FakeRecipeRepository()

        val result = SaveRecipeUseCase(repository)(draft.copy(cookTime = ""), existingId = null)

        assertEquals(SaveRecipeResult.Saved, result)
    }

    @Test
    fun `editing a deleted recipe fails`() = runTest {
        val result = SaveRecipeUseCase(FakeRecipeRepository())(draft, existingId = "gone")

        assertEquals(SaveRecipeResult.Failed(AppError.NOT_FOUND), result)
    }

    @Test
    fun `list is filtered by title and ingredient`() = runTest {
        val repository = FakeRecipeRepository(
            recipe("1", title = "Plov", ingredients = listOf("Rice", "Carrot")),
            recipe("2", title = "Rice pudding"),
            recipe("3", title = "Borsch"),
        )

        val found = ObserveRecipesUseCase(repository)(" rice ", SortOrder.TITLE).first()

        assertEquals(listOf("1", "2"), found.map { it.id })
    }

    @Test
    fun `favorites are first in every sort order`() = runTest {
        val repository = FakeRecipeRepository(
            recipe("slow", cookTimeMinutes = 90, createdAt = 3),
            recipe("fast", cookTimeMinutes = 10, createdAt = 1),
            recipe("unknown", createdAt = 2),
            recipe("loved", cookTimeMinutes = 60, isFavorite = true),
        )
        val observeRecipes = ObserveRecipesUseCase(repository)

        assertEquals(
            listOf("loved", "fast", "slow", "unknown"),
            observeRecipes("", SortOrder.COOK_TIME).first().map { it.id },
        )
        assertEquals(
            listOf("loved", "slow", "unknown", "fast"),
            observeRecipes("", SortOrder.NEWEST).first().map { it.id },
        )
    }

    @Test
    fun `deleting a recipe deletes its photo`() = runTest {
        val recipe = recipe("1", photoPath = "soup.jpg")
        val repository = FakeRecipeRepository(recipe)
        val photos = FakePhotoRepository()

        DeleteRecipeUseCase(repository, photos)(recipe)

        assertTrue(repository.stored.value.isEmpty())
        assertEquals(listOf("soup.jpg"), photos.deleted)
    }

    @Test
    fun `saving the same meal twice does not create a duplicate`() = runTest {
        val repository = FakeRecipeRepository()
        val meal = MealDetails(
            id = "52772",
            name = "Teriyaki Chicken",
            thumbnailUrl = null,
            category = "Chicken",
            area = "Japanese",
            instructions = "Bake",
            ingredients = listOf("Chicken"),
        )
        val saveMeal = SaveMealToRecipesUseCase(repository)

        saveMeal(meal)
        saveMeal(meal)

        assertEquals(listOf("mealdb-52772"), repository.stored.value.map { it.id })
    }
}
