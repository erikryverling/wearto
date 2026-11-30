# Development Conventions

## Storage

- **Item lists:** Room databases in `:mobile:data:items` and `:wear:data:items`.
- **Auth token (`:mobile:data:token`):** `TokenDataSource` persists `StoredTokenState` in Tink AEAD-encrypted AndroidX DataStore (`AeadSerializer` + `TokenAeadManager`, `token_v1.json`). Leave `LegacyTokenDataSource` and `CryptoManager` (AES-CBC) untouched as temporary pre-AEAD upgrade migration code.
- **Project settings (`:mobile:data:settings`):** `ProjectDataStore` persists Protobuf (`project.proto`) via AndroidX DataStore.

## Stack

- **DI:** Hilt (`@HiltViewModel`, `@Inject`).
- **Networking & sync:** Ktor client with `ContentNegotiation` and `kotlinx.serialization` on mobile (`:mobile:common:network`); Google Play Services Wearable `DataClient` between mobile and Wear OS.
- **UI:** Jetpack Compose (Material 3 on mobile; Wear Compose Material 3 and Horologist on Wear OS).
- **State management:** Expose `StateFlow` from ViewModels with observable UI state; expose `suspend` functions directly from command-only ViewModels without holding state.
- **Logging:** Timber.
