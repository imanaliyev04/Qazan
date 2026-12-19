package com.qazan.app.di

import com.qazan.app.domain.usecase.DeleteRecipeUseCase
import com.qazan.app.domain.usecase.ObserveRecipesUseCase
import com.qazan.app.domain.usecase.SaveMealToRecipesUseCase
import com.qazan.app.domain.usecase.SaveRecipeUseCase
import com.qazan.app.domain.usecase.ToggleFavoriteUseCase
import com.qazan.app.domain.usecase.ValidateCredentialsUseCase
import com.qazan.app.presentation.AppViewModel
import com.qazan.app.presentation.auth.AuthViewModel
import com.qazan.app.presentation.discover.DiscoverViewModel
import com.qazan.app.presentation.editrecipe.EditRecipeViewModel
import com.qazan.app.presentation.mealdetails.MealDetailsViewModel
import com.qazan.app.presentation.recipedetails.RecipeDetailsViewModel
import com.qazan.app.presentation.recipes.RecipesViewModel
import com.qazan.app.presentation.settings.SettingsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val useCaseModule = module {
    factory { ObserveRecipesUseCase(recipeRepository = get()) }
    factory { SaveRecipeUseCase(recipeRepository = get()) }
    factory { DeleteRecipeUseCase(recipeRepository = get(), photoRepository = get()) }
    factory { ToggleFavoriteUseCase(recipeRepository = get()) }
    factory { SaveMealToRecipesUseCase(recipeRepository = get()) }
    factory { ValidateCredentialsUseCase() }
}

val viewModelModule = module {
    viewModelOf(::AppViewModel)
    viewModelOf(::AuthViewModel)
    viewModelOf(::RecipesViewModel)
    viewModelOf(::RecipeDetailsViewModel)
    viewModelOf(::EditRecipeViewModel)
    viewModelOf(::DiscoverViewModel)
    viewModelOf(::MealDetailsViewModel)
    viewModelOf(::SettingsViewModel)
}

val appModules = listOf(
    databaseModule,
    networkModule,
    firebaseModule,
    repositoryModule,
    timerModule,
    useCaseModule,
    viewModelModule,
)
