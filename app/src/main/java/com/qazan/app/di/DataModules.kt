package com.qazan.app.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.qazan.app.BuildConfig
import com.qazan.app.data.local.QazanDatabase
import com.qazan.app.data.remote.api.MealDbApi
import com.qazan.app.data.remote.firebase.RecipeRemoteDataSource
import com.qazan.app.data.repository.AuthRepositoryImpl
import com.qazan.app.data.repository.MealRepositoryImpl
import com.qazan.app.data.repository.PhotoRepositoryImpl
import com.qazan.app.data.repository.RecipeRepositoryImpl
import com.qazan.app.data.repository.SettingsRepositoryImpl
import com.qazan.app.data.timer.CookingTimerImpl
import com.qazan.app.data.timer.TimerNotifications
import com.qazan.app.domain.repository.AuthRepository
import com.qazan.app.domain.repository.CookingTimer
import com.qazan.app.domain.repository.MealRepository
import com.qazan.app.domain.repository.PhotoRepository
import com.qazan.app.domain.repository.RecipeRepository
import com.qazan.app.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

val databaseModule = module {
    single {
        Room.databaseBuilder(androidContext(), QazanDatabase::class.java, QazanDatabase.NAME).build()
    }
    single { get<QazanDatabase>().recipeDao() }
    single { get<QazanDatabase>().mealDao() }
    single<DataStore<Preferences>> { androidContext().settingsDataStore }
}

val networkModule = module {
    single { Json { ignoreUnknownKeys = true } }
    single {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        OkHttpClient.Builder().addInterceptor(logging).build()
    }
    single<MealDbApi> {
        Retrofit.Builder()
            .baseUrl("https://www.themealdb.com/api/json/v1/${BuildConfig.MEALDB_API_KEY}/")
            .client(get())
            .addConverterFactory(get<Json>().asConverterFactory("application/json".toMediaType()))
            .build()
            .create(MealDbApi::class.java)
    }
}

val firebaseModule = module {
    single { FirebaseAuth.getInstance() }
    single { FirebaseFirestore.getInstance() }
    single { RecipeRemoteDataSource(firestore = get()) }
}

val repositoryModule = module {
    single<CoroutineDispatcher> { Dispatchers.IO }
    single<AuthRepository> { AuthRepositoryImpl(firebaseAuth = get(), ioDispatcher = get()) }
    single<RecipeRepository> {
        RecipeRepositoryImpl(
            recipeDao = get(),
            remote = get(),
            authRepository = get(),
            ioDispatcher = get(),
        )
    }
    single<MealRepository> { MealRepositoryImpl(api = get(), mealDao = get(), ioDispatcher = get()) }
    single<SettingsRepository> { SettingsRepositoryImpl(dataStore = get()) }
    single<PhotoRepository> { PhotoRepositoryImpl(context = androidContext(), ioDispatcher = get()) }
}

val timerModule = module {
    single { TimerNotifications(context = androidContext()) }
    // The service updates the implementation, everyone else sees only the interface.
    single { CookingTimerImpl(context = androidContext()) }
    single<CookingTimer> { get<CookingTimerImpl>() }
}
