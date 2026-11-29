# Development Conventions

## Storage

- **Item lists:** Room databases in `:mobile:data:items` and `:wear:data:items`.
- **Auth token (`:mobile:data:token`):** AndroidX DataStore (`TokenDataSource`, `token_v1.json`) storing `StoredTokenState` encrypted with Tink AEAD (`AeadSerializer` + `TokenAeadManager`, AES256-GCM). `LegacyTokenDataSource` and `CryptoManager` (AES-CBC) remain only as temporary pre-AEAD upgrade migration code.
- **Project settings (`:mobile:data:settings`):** AndroidX DataStore (`ProjectDataStore`) serialized with Protobuf (`project.proto`).

## Stack

- **DI:** Hilt (`@HiltViewModel`, `@Inject`).
- **Networking & sync:** Ktor client with ContentNegotiation and Kotlinx Serialization on mobile (`:mobile:common:network`); Google Play Services Wearable `DataClient` between mobile and Wear OS.
- **UI:** Jetpack Compose (Material 3 on mobile; Wear Compose Material 3 and Horologist on Wear OS).
- **State management:** ViewModels with observable UI state expose `StateFlow`; command-only ViewModels expose `suspend` functions directly without holding state.
- **Logging:** Timber (`Timber.d(...)`, `Timber.e(...)`).
