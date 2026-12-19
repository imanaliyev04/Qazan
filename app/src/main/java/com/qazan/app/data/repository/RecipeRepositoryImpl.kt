package com.qazan.app.data.repository

import com.qazan.app.data.common.mapErrors
import com.qazan.app.data.common.safeCall
import com.qazan.app.data.local.dao.RecipeDao
import com.qazan.app.data.mapper.toDomain
import com.qazan.app.data.mapper.toDto
import com.qazan.app.data.mapper.toEntity
import com.qazan.app.data.remote.firebase.RecipeRemoteDataSource
import com.qazan.app.domain.common.AppError
import com.qazan.app.domain.common.AppException
import com.qazan.app.domain.common.AppResult
import com.qazan.app.domain.model.Recipe
import com.qazan.app.domain.repository.AuthRepository
import com.qazan.app.domain.repository.RecipeRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Offline-first: the UI always reads Room. Every change goes to Room and to Firestore, and
 * [syncWithCloud] brings changes from other devices back into Room.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RecipeRepositoryImpl(
    private val recipeDao: RecipeDao,
    private val remote: RecipeRemoteDataSource,
    private val authRepository: AuthRepository,
    private val ioDispatcher: CoroutineDispatcher,
) : RecipeRepository {

    override fun observeRecipes(): Flow<List<Recipe>> =
        authRepository.currentUser
            .flatMapLatest { user ->
                if (user == null) flowOf(emptyList()) else recipeDao.observeAll(user.id)
            }
            .map { entities -> entities.map { it.toDomain() } }
            .mapErrors()
            .flowOn(ioDispatcher)

    override fun observeRecipe(id: String): Flow<Recipe?> =
        authRepository.currentUser
            .flatMapLatest { user ->
                if (user == null) flowOf(null) else recipeDao.observeById(user.id, id)
            }
            .map { it?.toDomain() }
            .mapErrors()
            .flowOn(ioDispatcher)

    override suspend fun saveRecipe(recipe: Recipe): AppResult<Unit> = withContext(ioDispatcher) {
        safeCall {
            val uid = requireUserId()
            remote.save(uid, recipe.id, recipe.toDto())
            recipeDao.upsert(recipe.toEntity(uid))
        }
    }

    override suspend fun deleteRecipe(id: String): AppResult<Unit> = withContext(ioDispatcher) {
        safeCall {
            val uid = requireUserId()
            remote.delete(uid, id)
            recipeDao.delete(uid, id)
        }
    }

    override fun syncWithCloud(): Flow<Unit> =
        authRepository.currentUser
            .flatMapLatest { user ->
                if (user == null) emptyFlow() else syncRecipesOf(user.id)
            }
            .mapErrors()
            .flowOn(ioDispatcher)

    private fun syncRecipesOf(uid: String): Flow<Unit> = remote.observe(uid).map { snapshot ->
        recipeDao.applySnapshot(
            ownerId = uid,
            recipes = snapshot.recipes.map { (id, dto) -> dto.toEntity(uid, id) },
            // The offline cache may be empty after a reinstall, so it must not delete anything.
            deleteMissing = snapshot.isFromServer,
        )
    }

    private suspend fun requireUserId(): String =
        authRepository.currentUser.first()?.id ?: throw AppException(AppError.UNAUTHORIZED)
}
