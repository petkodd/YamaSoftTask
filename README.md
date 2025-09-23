# YamaSoftTask

A sample Android app built with Kotlin, Jetpack Compose, Hilt, Room, and Retrofit. It showcases:

- Places discovery (list and map) with favorites.
- Garage with Add/Edit Vehicle via a bottom sheet and inline validation.
- Clean architecture layering (data, domain, presentation) and unit tests.

---

## Running

- Requirements
  - Android Studio Giraffe+ (or newer)
  - JDK 17 (Android Studio-managed JDK is fine)
  - Android device or emulator running API level matching your project config

- Steps
  1. Open the project in Android Studio: `File > Open...` and select the project root `YamaSoftTask/`.
  2. Sync Gradle when prompted.
  3. Run the app: select a device/emulator and click Run.

- Gradle CLI (optional)
  - Assemble debug: `./gradlew assembleDebug`
  - Install on connected device: `./gradlew installDebug`

---

## Architecture & Design Choices

- Layers
  - **domain/**: `model/`, `usecase/`, repository interfaces. Pure Kotlin, free of Android framework.
  - **data/**: `remote/` (Retrofit API + DTOs), `local/` (Room DAOs/entities), `repository/` (implementations, mapping, error handling).
  - **presentation/**: Jetpack Compose UI + ViewModels (Hilt), state flows and screen-level logic.

- Dependency Injection
  - Hilt provides singletons for Retrofit, Room, and repositories.

- Networking
  - Retrofit interface `data/remote/RoadtrippersApi.kt`
  - DTOs in `data/remote/DiscoverResponse.kt`

- Persistence
  - Room DAOs/entities for vehicles and favorite places.

- UI
  - Jetpack Compose throughout.
  - Navigation via `presentation/navigation/AppNavHost.kt`.
  - Places screen offers List and Map tabs. Place card click opens a Material 3 `ModalBottomSheet` detail sheet that can expand to full height (`presentation/places/PlacesScreen.kt`, `PlaceDetailsSheet.kt`).
  - Garage screen shows a list of vehicles; FAB opens an Add/Edit bottom sheet (`presentation/garage/VehicleEditSheet.kt`). Tapping a card opens Edit.

- Validation (Vehicles)
  - Centralized in `domain/validation/VehicleValidator.kt`.
  - Constraints surfaced for UX clarity:
    - Year range: 1960..(currentYear + 1)
    - VIN length: 11–17 (optional)
  - UI shows helper texts when no error is present.

- Error Handling
  - Repository layer wraps IO/DB/Unknown into `AppError` sealed types.
  - ViewModels expose `CommonResult<T>` to screens for Loading/Error/Success rendering.

---

## How to Run Tests

- From Android Studio
  - Right-click a test class or the `test/` package and choose Run.

- Gradle CLI
  - Unit tests: `./gradlew test`

- Key Test Classes
  - Places repository mapping and favorites logic: `app/src/test/java/.../data/repository/PlacesRepositoryImplTest.kt`
  - Place service API success/empty/error: `app/src/test/java/.../data/remote/PlaceServiceTest.kt`
  - Vehicle validation rules and helper text: `app/src/test/java/.../domain/validation/VehicleValidatorTest.kt`

---

## Error/Empty State Handling

- Places and Favorites screens consume `CommonResult<T>` from their ViewModels:
  - **Loading**: shows `CircularProgressIndicator()`
  - **Error**: shows a friendly error text (e.g., "Failed to load places")
  - **Success**: renders content (list or map). If the list is empty, shows an empty state message.

- Repositories translate exceptions:
  - Network failures -> `AppError.NetworkError`
  - Database issues -> `AppError.DatabaseError`
  - Others -> `AppError.UnknownError`

- Favorites logic attempts a larger page size retry to surface favorite items when the initial set is insufficient.

---

## What I’d Build Next (If I Had More Time)

- **Compose UI tests**
  - Verify vehicle and place card content and favorite icon toggling.
  - Verify bottom sheet behavior (open, expand, dismiss) for both Places and Garage.

- **Deep links & intents**
  - Open place URLs in a Custom Tab from the detail sheet.
  - Open coordinates in Maps.

- **Offline-first & caching**
  - Cache places responses and images for reduced network dependency.

- **Better error surfaces**
  - Snackbar/toast with retry actions.
  - Dedicated error views with diagnostics.

- **Input polish**
  - Numeric keyboard and input filters for Year/VIN.
  - VIN uppercase alphanumeric enforcement.

- **Design system**
  - Theming, typography, spacing, iconography improvements and dark theme audit.

- **Accessibility**
  - Content descriptions, focus order, and TalkBack verification.

---

## Key Files & Paths

- `presentation/places/PlacesScreen.kt`, `presentation/places/PlaceDetailsSheet.kt`
- `presentation/places/PlaceCard.kt`, `presentation/places/PlacesMap.kt`
- `presentation/garage/GarageScreen.kt`, `presentation/garage/VehicleEditSheet.kt`
- `domain/validation/VehicleValidator.kt`
- `data/remote/RoadtrippersApi.kt`, `data/remote/DiscoverResponse.kt`
- `data/repository/PlacesRepositoryImpl.kt`
- Tests under `app/src/test/java/`
