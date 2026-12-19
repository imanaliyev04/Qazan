# Qazan

Qazan is a personal recipe book for Android. It keeps family recipes in one place, works offline and
syncs between devices. *Qazan* is the Kazakh word for a cauldron.

**Course:** Android Development, Fall 2026 (KBTU, SITE)

## Idea

Family recipes live in chats, screenshots and grandma's notebook, so they get lost exactly when you
stand in the kitchen and need them. Qazan collects them in one searchable book: you write a recipe,
add a photo of the dish and open it later even without internet. It is made for students and young
families who have started to cook for themselves and want to keep home recipes. When you have no idea
what to cook, the Discover tab finds dishes from all over the world and saves them to your book in
one tap. A cooking timer runs in the background and tells you when the food is ready.

## Features

- Sign up, sign in and sign out with email; the session is kept after a restart
- Create, view, edit and delete recipes, and mark favorites
- Search by title or ingredient
- Take a photo of the dish with the camera
- Find dishes in TheMealDB by name or category, and save them to your own recipes
- Read own recipes and already opened catalogue pages offline
- Sync recipes through Cloud Firestore, where each user can open only their own data
- Start a cooking timer that keeps running in the background and sends a notification
- Choose the theme and the sort order; both are remembered

Photos from the camera stay on the device. Only the text of a recipe is synced.

## Screen flow

```mermaid
flowchart TD
    Start([App start]) --> Session{Signed in?}
    Session -- no --> Auth[Sign in / Sign up]
    Session -- yes --> Recipes
    Auth -- success --> Recipes[My recipes]
    Recipes -- tap a recipe --> Details[Recipe details by id]
    Recipes -- add --> Edit[New / edit recipe]
    Details -- edit --> Edit
    Details -- delete --> Recipes
    Details -- start timer --> Timer[[Timer service + notification]]
    Edit -- save --> Saved[Snackbar, previous screen]
    Recipes <-- tabs --> Discover[Discover]
    Discover -- tap a dish --> Meal[Dish details by id]
    Meal -- save --> Recipes
    Recipes <-- tabs --> Settings[Settings]
    Settings -- sign out --> Auth
```

## Screenshots

| Recipes | Details and timer | Edit recipe | Discover | Offline cache | Dark theme |
|---|---|---|---|---|---|
| ![Recipes](docs/screenshots/recipes.png) | ![Details and timer](docs/screenshots/details.png) | ![Edit recipe](docs/screenshots/edit.png) | ![Discover](docs/screenshots/discover.png) | ![Offline cache](docs/screenshots/offline.png) | ![Dark theme](docs/screenshots/dark.png) |

## Demo video and APK

- Demo video (2 minutes): [docs/demo/qazan-demo.mp4](docs/demo/qazan-demo.mp4)
- Debug APK: [release v1.0](https://github.com/imanaliyev04/Qazan/releases/tag/v1.0)

## Setup

You need Android Studio (Meerkat or newer) and JDK 17 or 21, which comes with it.

1. **Clone** the repository and open the folder in Android Studio.
2. **Firebase**
   1. Create a project at [console.firebase.google.com](https://console.firebase.google.com).
   2. Add an Android app with the package name `com.qazan.app`.
   3. Download `google-services.json` and put it into the `app/` folder.
   4. In *Authentication → Sign-in method*, enable **Email/Password**.
   5. In *Firestore Database*, create a database in **production mode**.
   6. In *Firestore Database → Rules*, paste the text of [`firestore.rules`](firestore.rules) and publish it.
3. **API key.** TheMealDB has a public test key `1`, and the app uses it by default. To use your own
   key, add this line to `local.properties`:
   ```properties
   MEALDB_API_KEY=your_key
   ```
4. **Run** the `app` configuration, or use the command line:
   ```bash
   ./gradlew assembleDebug      # APK in app/build/outputs/apk/debug
   ./gradlew testDebugUnitTest  # unit tests
   ./gradlew lint               # static checks
   ```

## Architecture

Clean Architecture with MVVM and unidirectional data flow. `presentation` and `data` depend on
`domain`; `domain` is pure Kotlin and depends on nobody.

```mermaid
flowchart LR
    subgraph P [presentation]
        Screen[Composable screen] -- event --> VM[ViewModel]
        VM -- "StateFlow&lt;UiState&gt;" --> Screen
    end
    subgraph D [domain]
        UC[Use cases] --> RI[Repository interfaces]
    end
    subgraph DA [data]
        Impl[Repository implementations]
        Impl --> Room[(Room)]
        Impl --> Retrofit[Retrofit: TheMealDB]
        Impl --> Firebase[Firebase Auth and Firestore]
        Impl --> DataStore[(DataStore)]
        Service[Cooking timer service]
    end
    VM --> UC
    VM --> RI
    Impl -. implements .-> RI
    Service -. "behind CookingTimer" .-> RI
```

- **Use cases** hold business rules: validation, sorting, what happens on delete. When there is no
  rule and the call only passes data through, a ViewModel uses the repository interface directly.
- **Own recipes are offline-first.** The UI reads only Room. Each change goes to Room and to
  Firestore, which queues it while offline. A Firestore listener brings remote changes into Room.
- **Catalogue.** The response of the API is written to Room and shown from there. If the request
  fails, the cached list stays on the screen with a notice.
- **Errors.** The data layer turns library exceptions into `AppError`, and the presentation layer
  chooses a text for each of them.

### Package tree

```
app/src/main/java/com/qazan/app
├── MainActivity.kt            single Activity, hosts the Compose UI
├── QazanApplication.kt        starts Koin
├── di/                        Koin modules
├── domain/
│   ├── common/                AppResult, AppError
│   ├── model/                 Recipe, Meal, User, UserSettings, TimerState
│   ├── repository/            interfaces
│   └── usecase/               business rules
├── data/
│   ├── common/                exception → AppError
│   ├── local/                 Room: database, dao/, entity/
│   ├── remote/                api/ (Retrofit), dto/, firebase/ (Firestore)
│   ├── mapper/                DTO and entity ↔ domain model
│   ├── repository/            implementations
│   └── timer/                 foreground service and notifications
└── presentation/
    ├── QazanApp.kt            theme and session
    ├── navigation/            routes and NavHost
    ├── theme/                 colors, typography, spacing
    ├── common/                shared components and ContentState
    └── auth/ recipes/ recipedetails/ editrecipe/ discover/ mealdetails/ settings/
```

## Libraries

| Purpose | Library |
|---|---|
| UI | Jetpack Compose, Material 3, Navigation Compose |
| Dependency injection | Koin |
| Local data | Room, DataStore Preferences |
| Network | Retrofit, OkHttp, kotlinx.serialization |
| Cloud | Firebase Authentication, Cloud Firestore |
| Images | Coil |
| Async | Kotlin Coroutines and Flow |
| Tests | JUnit 4, kotlinx-coroutines-test |

## Skills table

Paths are relative to `app/src/main/java/com/qazan/app`.

### Must

| ID | Requirement | Where |
|---|---|---|
| AR-1 | Layers | `presentation/`, `domain/`, `data/`, `di/` |
| AR-2 | Clean domain | `domain/` has no Android, Room, Retrofit or Firebase imports |
| AR-3 | Repository interface and implementation | `domain/repository/RecipeRepository.kt`, `data/repository/RecipeRepositoryImpl.kt` |
| AR-5 | One read-only `StateFlow<UiState>` | `presentation/recipes/RecipesViewModel.kt` and every other ViewModel |
| AR-6 | Unidirectional data flow | `presentation/recipes/RecipesScreen.kt`, `presentation/editrecipe/EditRecipeScreen.kt` |
| AR-7 | Koin | `di/DataModules.kt`, `di/AppModules.kt`, `QazanApplication.kt` |
| AR-9 | Single Activity | `MainActivity.kt` |
| FN-1 | Main flow | `presentation/navigation/QazanNavHost.kt` |
| FN-2 | CRUD | `data/repository/RecipeRepositoryImpl.kt`, `domain/usecase/SaveRecipeUseCase.kt`, `domain/usecase/DeleteRecipeUseCase.kt` |
| FN-3 | 7 screens, argument by id | `presentation/navigation/Routes.kt`, `presentation/navigation/QazanNavHost.kt` |
| FN-4 | Retrofit and JSON | `data/remote/api/MealDbApi.kt`, `data/remote/dto/MealDtos.kt` |
| FN-5 | Loading, Empty, Error + Retry | `presentation/common/ContentState.kt`, `presentation/common/StateContent.kt` |
| FN-6 | Room with Flow | `data/local/QazanDatabase.kt`, `data/local/dao/RecipeDao.kt`, `data/local/entity/` |
| FN-7 | DataStore | `data/repository/SettingsRepositoryImpl.kt` |
| FN-9 | Rotation and lifecycle | `presentation/editrecipe/EditRecipeViewModel.kt` (`SavedStateHandle`), `presentation/common/Components.kt` (`rememberSaveable`) |
| FN-10 | Coroutines | `viewModelScope` in ViewModels, injected `Dispatchers.IO` in `data/repository/` |
| FN-11 | `stateIn` and `catch` | `presentation/recipes/RecipesViewModel.kt`, `data/common/ErrorMapper.kt` |
| FN-12 | Camera and notifications with a permission | `presentation/common/PermissionGate.kt`, `presentation/editrecipe/EditRecipeScreen.kt`, `presentation/recipedetails/TimerCard.kt` |
| FN-13 | Firebase Auth | `data/repository/AuthRepositoryImpl.kt`, `presentation/auth/` |
| FN-14 | Firestore under `users/{uid}` and rules | `data/remote/firebase/RecipeRemoteDataSource.kt`, `firestore.rules` (repository root) |
| UI-1 | Compose only | `presentation/` |
| UI-2 | Lazy lists with keys, `Scaffold` and `TopAppBar` | `presentation/recipes/RecipesScreen.kt`, `presentation/common/QazanScaffold.kt` |
| UI-3 | Own Material 3 theme | `presentation/theme/` |
| UI-10 | State hoisting | `presentation/auth/AuthScreen.kt`, `presentation/editrecipe/EditRecipeScreen.kt` |
| CQ-1 | Idiomatic Kotlin | `domain/common/AppResult.kt`, `domain/usecase/SaveRecipeUseCase.kt` |
| CQ-2 | No `!!` | whole project |
| DD-1 | Commit history | commit log |
| DD-2, DD-3 | README and diagrams | this file |
| DD-6 | Debug APK | Releases |

### Should and Nice

| ID | Requirement | Where |
|---|---|---|
| AR-4 | Use cases | `domain/usecase/` |
| AR-8 | Mappers | `data/mapper/` |
| AR-10 | Service | `data/timer/CookingTimerService.kt`, `AndroidManifest.xml` |
| FN-8 | API cache in Room | `data/repository/MealRepositoryImpl.kt`, `data/local/dao/MealDao.kt` |
| UI-4 | Design system | `presentation/theme/Theme.kt` (`Spacing`), `presentation/common/` |
| UI-5 | Dark theme | `presentation/theme/Color.kt`, Settings |
| UI-6 | Landscape | scrollable screens, `MaxContentWidth` in `presentation/theme/Theme.kt` |
| UI-7 | Accessibility | `contentDescription` on action icons, headings, 48 dp rows in `presentation/settings/SettingsScreen.kt` |
| UI-8 | Validation, keyboards, Snackbar | `presentation/common/Components.kt`, `presentation/common/Messages.kt` |
| UI-9 | Animations | `presentation/common/Components.kt` (`NoticeBanner`), `presentation/recipedetails/TimerCard.kt`, `presentation/navigation/QazanNavHost.kt` |
| CQ-3, CQ-4 | Names, strings in resources | `res/values/strings.xml` |
