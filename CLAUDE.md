# LocalLlmChat

Android application for chatting with local LLM models using MediaPipe LLM Inference API.

## Package
`ru.haraev.localllmchat`

## Build
- **minSdk**: 29 (Android 10)
- **targetSdk**: 36
- **compileSdk**: 36
- **Gradle**: 9.3.1
- **AGP**: 9.1.0
- **Kotlin**: 2.2.10

## Commands
```bash
./gradlew assembleDebug   # Build debug APK
./gradlew lint             # Run lint checks
```

## Tech Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3 (dynamic colors, dark/light theme)
- **Architecture**: Clean Architecture (data -> domain -> presentation), MVI pattern
- **Async**: Kotlin Coroutines + Flow
- **DI**: Dagger 2 (pure Dagger with @Component, @Module) via KSP
- **LLM Runtime**: MediaPipe LLM Inference API (`com.google.mediapipe:tasks-genai:0.10.27`)
- **Model Source**: HuggingFace (.task files for MediaPipe)
- **Background Work**: WorkManager (model downloading)
- **Navigation**: Jetpack Compose Navigation
- **HTTP**: OkHttp 4.12.0 (model downloads from HuggingFace)

## Architecture

### MVI Pattern
Each screen follows strict MVI:
- **State**: single immutable data class representing entire screen state
- **Event**: sealed interface for user actions
- **SideEffect**: sealed interface for one-shot effects (navigation, toasts, URL opening)
- ViewModel exposes `state: StateFlow<State>` and `sideEffect: SharedFlow<SideEffect>`
- ViewModel has `onEvent(event: Event)` function

### Module/Package Map
```
app/src/main/java/ru/haraev/localllmchat/
├── App.kt                          # Application class, Dagger AppComponent init
├── MainActivity.kt                 # Single activity, Compose host
├── di/                             # Dagger components and modules
│   ├── AppComponent.kt             # @Singleton @Component
│   ├── AppModule.kt                # @Module with @Provides
│   └── ApplicationContext.kt       # @Qualifier
├── domain/
│   ├── model/                      # LlmModel, ChatMessage, DownloadState
│   ├── repository/                 # ModelRepository, ChatRepository interfaces
│   └── usecase/                    # GetModelsUseCase, DownloadModelUseCase, SendMessageUseCase
├── data/
│   ├── repository/                 # ModelRepositoryImpl, ChatRepositoryImpl
│   ├── remote/                     # ModelConfig (hardcoded model list), ModelDownloader (OkHttp)
│   ├── local/                      # ModelFileManager (file storage)
│   └── inference/                  # MediaPipeInferenceEngine (LlmInference wrapper)
├── presentation/
│   ├── theme/                      # Color.kt, Type.kt, Theme.kt (Material3)
│   ├── navigation/                 # NavGraph.kt, Routes.kt
│   ├── models/                     # ModelsScreen, ModelsViewModel, ModelsState/Event/SideEffect
│   └── chat/                       # ChatScreen, ChatViewModel, ChatState/Event/SideEffect
└── worker/
    └── ModelDownloadWorker.kt      # WorkManager CoroutineWorker for background download
```

### DI Graph
- **AppComponent** (@Singleton): top-level component with @Component.Factory
  - Provides: Context (@ApplicationContext), OkHttpClient, ModelConfig, ModelFileManager,
    ModelDownloader, MediaPipeInferenceEngine, ModelRepository, ChatRepository
  - ViewModels: ModelsViewModel, ChatViewModel (via constructor injection of use cases)
  - Worker injection: inject(ModelDownloadWorker)
- **AppModule** (@Module object): all @Provides methods for data layer dependencies

### Key Decisions
- ViewModels are NOT AndroidX ViewModels with SavedStateHandle - they're simple Dagger-created instances
  obtained directly from AppComponent. This means they don't survive process death but that's acceptable
  since chat history is in-memory only.
- ModelDownloadWorker uses field injection via init { appComponent.inject(this) }
- Data layer classes (ModelDownloader, ModelFileManager, etc.) use plain constructors without @Inject,
  all wiring is done via @Provides methods in AppModule.

### Available Models (hardcoded in ModelConfig)
- Gemma 3 1B IT (int4) - 529 MB - litert-community/Gemma3-1B-IT
- Gemma 3 1B IT (int8) - 1005 MB - litert-community/Gemma3-1B-IT
- Gemma 2 2B IT (int4) - 1400 MB - litert-community/Gemma2-2B-IT

### Conventions
- File naming: PascalCase for classes, matching file names
- Package-by-feature within layers
- All UI strings in `strings.xml`
- State classes are data classes, Events/SideEffects are sealed interfaces
- Repository interfaces in domain, implementations in data

### Known Issue
- Gradle build fails with "Unable to establish loopback connection" due to Radmin VPN
  or Windows firewall interfering with Java socket creation. The build should be run
  from Android Studio or after disabling Radmin VPN.
