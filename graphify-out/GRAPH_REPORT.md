# Graph Report - Lockruna  (2026-11-29)

## Corpus Check
- 355 files · ~119,852 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 2963 nodes · 5230 edges · 234 communities (170 shown, 64 thin omitted)
- Extraction: 85% EXTRACTED · 15% INFERRED · 0% AMBIGUOUS · INFERRED: 764 edges (avg confidence: 0.8)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `131b85d6`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AppError
- Рішення
- PassKeeper: модель загроз (STRIDE)
- opencode.json
- Рішення
- PassKeeper: вимоги до MVP
- command
- Рішення
- DDD audit — Lockruna
- AGENTS.md
- Adding an aggregate — Lockruna
- ContentView.swift
- ItemTypeDto
- KdfParamsDtoTest
- LayerDependencyTest
- DatabaseDriverFactory
- ADR-001: KMP-ядро + нативний UI
- ADR-002: Clean Architecture + DDD-lite, MVI у presentation
- VaultItemType
- MainActivity
- gradlew
- ServerConfigTest
- DatabaseDriverFactory
- DatabaseDriverFactory
- DatabaseDriverFactory
- MasterPasswordTest
- graphify.js
- ServerConfig.kt
- verify.sh
- Application.kt
- ItemUi.kt
- SharedCore.kt
- KdfParams
- PasswordNormalizer
- Крипто-ядро клієнта (Crypto Core) — Implementation Plan
- withCBytes
- CryptoVectors.kt
- CryptoLayerTest
- caveman/SKILL.md
- KeyHierarchyTest
- NormalizationVectorsTest
- HkdfLabels.kt
- UserRecord
- ExposedRefreshTokenRepository
- JwtTokenService
- ServerSettings.kt
- Result
- FakeCryptoService
- InMemoryVaultItemRepository
- VaultItemTest
- PostgresTest
- VaultItem
- create
- SqlDelightVaultItemRepository
- Клієнтське ядро vault (Client Vault Core) — Implementation Plan
- Розглянуті підходи
- StoredResponse
- RedisDeviceDenylist
- GcmCiphertext
- FakeCryptoService
- RateLimitDecision
- ServerSettingsTest
- VaultLayerTest
- AuthKeys
- Tables.kt
- PlatformCrypto
- FakeCryptoService
- ServerLayerTest
- .invoke
- PlatformCrypto
- VaultItemContent
- ItemId.kt
- installSafeCallLogging
- Cursor
- SafeCallLoggingTest
- MigrationTest
- .invoke
- DatabaseFactoryTest
- LockVault
- .invoke
- VaultKey
- .unlock
- .respond
- .register
- SyncNowTest
- AuthenticatedUser
- toDomain
- AuthTokens
- PendingChange
- .invoke
- .weakPasswordReturnsWeakMasterPassword
- KdfParams
- Review Focus
- FakeBiometricPolicyStore
- SqlDelightSyncStoreTest
- serverModule
- SyncRoutes.kt
- PushChanges
- SqlDelightSyncStore
- Review Focus
- identityRoutes
- PasswordNormalizer
- .login
- SyncPortsTest
- .spendAndRotate
- RemoteItem
- AuthDtos.kt
- SyncDtos.kt
- .invoke
- installStatusPages
- .logoutClearsSessionAndLocks
- AuthLayerTest
- SyncLayerTest
- .get
- .resolveDevice
- deviceRoutes
- PreloginUser
- DevicePlatform
- createAuthApi
- DeviceDto.kt
- InMemoryRateLimiter
- RateLimitDecision
- ItemDetailStoreTest
- InMemoryVaultItemRepository
- AuthTypes.kt
- PresentationLayerTest
- requireSession
- FakeCryptoService
- .invoke
- ItemUiMappingTest
- AuthDtos.kt
- AuthTokens
- FakeBiometricGate
- ItemId.kt
- .resolveDevice
- PreloginUser
- .invoke
- DevicePlatform
- SessionStoreTest
- .push
- Argon2
- WeakPasswordReason
- HasStoredSession
- AccessTokenClaims
- StoredResponse
- JwtTokenService
- .graph
- SessionStore
- InMemoryVaultItemRepository
- authModule
- BiometricGate
- RegisterStoreTest
- from
- .resolveDevice
- PlatformNormalizer
- PreloginUser
- testSettings
- ItemDetailStore
- ByteArray
- LockedAwareInMemoryRepository
- MongoAuditEventRepository
- AppScreens
- Застосунки: акаунт, налаштування та тригери синку (App Account UI) — Implementation Plan
- Клієнт: життєвий цикл акаунта (Client Account Lifecycle) — Implementation Plan
- Сервер: відновлення доступу та видалення акаунта (Server Recovery + Account) — Implementation Plan
- TokenFlowTest
- DevicesStore
- UserRepositoryTest
- ItemRow
- .invoke
- ExposedDeviceRepositoryTest
- androidPlatformModule
- .onCreate
- ItemEditTypeTest
- CurrentActivityProvider
- .decode
- RegisterIntent
- RefreshTokenRepositoryTest
- DarkZenBackground
- SessionAccessTokenProvider
- VaultListStore
- LoginStoreTest
- InMemoryVaultItemRepository
- .wireUp
- PresentationModuleTest
- .createUser
- AuditEventTest
- FixedBiometricPolicyStore
- .invoke
- BiometricSettings.kt
- SecureAutoLockSettingsStore
- DevicesStoreTest
- ObserveVaultState
- iosMain/kotlin/com/kwazzar/lockruna/data/platform/PlatformFactories.kt
- ObserveItems
- ItemUi
- MasterPassword.kt
- ItemEditTypeTest
- ObserveItems
- syncModule
- iosMain/kotlin/com/kwazzar/lockruna/data/platform/PlatformFactories.kt
- jvmMain/kotlin/com/kwazzar/lockruna/data/platform/PlatformFactories.kt
- FakeCryptoService
- SettingsIntent
- ServerSettings.kt
- .graph
- DevAccount
- AccessTokenProvider
- androidMain/kotlin/com/kwazzar/lockruna/data/platform/PlatformFactories.kt
- DevAccountTest
- flatMap
- MongoTest
- ItemEditSaveErrorTest
- Argon2PerformanceTest
- SyncWorker
- DevicePlatform

## God Nodes (most connected - your core abstractions)
1. `AppError` - 138 edges
2. `Result` - 127 edges
3. `module()` - 77 edges
4. `InMemoryRateLimiter` - 57 edges
5. `AuthenticatedUser` - 55 edges
6. `VaultItem` - 44 edges
7. `InMemoryDeviceDenylist` - 41 edges
8. `AppModel` - 37 edges
9. `ItemId` - 33 edges
10. `AuthTokens` - 31 edges

## Surprising Connections (you probably didn't know these)
- `AppRoot()` --calls--> `startScreen()`  [INFERRED]
  androidApp/src/main/kotlin/com/kwazzar/lockruna/ui/AppRoot.kt → shared/presentation/src/commonMain/kotlin/com/kwazzar/lockruna/presentation/app/AppScreen.kt
- `identityRoutes()` --calls--> `PreloginResponse`  [INFERRED]
  server/src/main/kotlin/com/kwazzar/lockruna/server/identity/api/IdentityRoutes.kt → api-contract/src/commonMain/kotlin/com/kwazzar/lockruna/contract/AuthDtos.kt
- `toDto()` --calls--> `DeviceInfoDto`  [INFERRED]
  shared/data/src/commonMain/kotlin/com/kwazzar/lockruna/data/auth/KtorAuthApi.kt → api-contract/src/commonMain/kotlin/com/kwazzar/lockruna/contract/AuthDtos.kt
- `identityRoutes()` --calls--> `TokenPairDto`  [INFERRED]
  server/src/main/kotlin/com/kwazzar/lockruna/server/identity/api/IdentityRoutes.kt → api-contract/src/commonMain/kotlin/com/kwazzar/lockruna/contract/AuthDtos.kt
- `identityRoutes()` --calls--> `RecoveryStartResponseDto`  [INFERRED]
  server/src/main/kotlin/com/kwazzar/lockruna/server/identity/api/IdentityRoutes.kt → api-contract/src/commonMain/kotlin/com/kwazzar/lockruna/contract/AuthDtos.kt

## Import Cycles
- None detected.

## Communities (234 total, 64 thin omitted)

### Community 0 - "AppError"
Cohesion: 0.14
Nodes (7): EmailAlreadyRegisteredException, RuntimeException, ByteArray, UserRecord, UserRepository, ExposedUserRepository, ByteArray

### Community 1 - "Рішення"
Cohesion: 0.09
Nodes (21): 10. Тестування, 1. Структура, 2. Стек, 3. Sync, 4. Токени й пристрої, 5. Автентифікація й анти-enumeration, 6. Rate limiting, 7. Аудит (+13 more)

### Community 2 - "PassKeeper: модель загроз (STRIDE)"
Cohesion: 0.12
Nodes (16): 1. Обсяг, 2. Припущення (поза межами моделі), 3. Активи, 4. Межі довіри, 5. Зловмисники, 6.1 `/auth`: реєстрація, вхід, токени, 6.2 `/auth/recovery/*`, 6.3 `/sync` і `/devices` (+8 more)

### Community 4 - "Рішення"
Cohesion: 0.12
Nodes (15): 10. Тестування, 1. Модулі Gradle, 2. Domain, 3. Application: use cases, 4. Помилки, 5. Локальне сховище без SQLCipher, 6. Папки, 7. Sync-рушій на клієнті (+7 more)

### Community 5 - "PassKeeper: вимоги до MVP"
Cohesion: 0.12
Nodes (15): PassKeeper: вимоги до MVP, US-01 Реєстрація і майстер-пароль, US-02 Вхід, US-03 Recovery key і відновлення доступу, US-04 Створення запису, US-05 Редагування і видалення, US-06 Перегляд і копіювання, US-07 Біометричне розблокування (+7 more)

### Community 6 - "command"
Cohesion: 0.08
Nodes (25): agents, build, plan, permissions, XCODEBUILDMCP_ENABLED_WORKFLOWS, XCODEBUILDMCP_SENTRY_DISABLED, mcp, servers (+17 more)

### Community 7 - "Рішення"
Cohesion: 0.13
Nodes (14): 1. Примітиви, 2. Ієрархія ключів, 3. Шифрування записів і AAD, 4. Відновлення, 5. Argon2id: гібрид за портом `Argon2`, 6. Біометрія, 7. Пам'ять, ADR-003: Криптографічна модель (+6 more)

### Community 8 - "DDD audit — Lockruna"
Cohesion: 0.15
Nodes (12): 10. Done criteria, 1. Layer boundaries, 2. Aggregate / anemic model, 3. Value Objects, 4. Consistency boundaries, 5. Ports, repositories, use cases, 6. Presentation, 7. Errors and logging (+4 more)

### Community 9 - "AGENTS.md"
Cohesion: 0.20
Nodes (8): Commands, Done means, graphify, Invariants live in the aggregate, Naming, Rules that are easy to break, Skills, Workflow

### Community 10 - "Adding an aggregate — Lockruna"
Cohesion: 0.20
Nodes (9): Adding an aggregate — Lockruna, Common mistakes, Step 0 — Plan before code, Step 1 — Domain (`shared/domain`), Step 2 — Port (`shared/domain`), Step 3 — Data (`shared/data`), Step 4 — Application (`shared/application`), Step 5 — Presentation and DI (+1 more)

### Community 11 - "ContentView.swift"
Cohesion: 0.10
Nodes (18): Date, AppModel, Bool, Error, Never, PresentationDevicesStore, PresentationRecoveryStore, PresentationRegisterStore (+10 more)

### Community 12 - "ItemTypeDto"
Cohesion: 0.33
Nodes (5): ItemTypeDto, CARD, FOLDER, LOGIN, NOTE

### Community 13 - "KdfParamsDtoTest"
Cohesion: 0.17
Nodes (4): FixedAutoLockSettingsStore, AutoLockPolicy, AutoLockSettingsStore, InMemoryAutoLockSettingsStore

### Community 15 - "DatabaseDriverFactory"
Cohesion: 0.18
Nodes (4): SecureAuthStateStore, FakeClock, ByteArray, SecureAuthStateStoreTest

### Community 16 - "ADR-001: KMP-ядро + нативний UI"
Cohesion: 0.33
Nodes (5): ADR-001: KMP-ядро + нативний UI, Альтернативи, Контекст, Наслідки, Рішення

### Community 17 - "ADR-002: Clean Architecture + DDD-lite, MVI у presentation"
Cohesion: 0.33
Nodes (5): ADR-002: Clean Architecture + DDD-lite, MVI у presentation, Альтернативи, Контекст, Наслідки, Рішення

### Community 18 - "VaultItemType"
Cohesion: 0.37
Nodes (4): FakeCryptoService, PassKeeperDatabase, SqlDriver, SqlDelightVaultItemRepositoryTest

### Community 19 - "MainActivity"
Cohesion: 0.12
Nodes (8): Flow, ObserveVaultState, Locked, State, Unlocked, VaultSession, VaultSessionTest, StateFlow

### Community 20 - "gradlew"
Cohesion: 0.83
Nodes (3): gradlew script, die(), warn()

### Community 21 - "ServerConfigTest"
Cohesion: 0.12
Nodes (23): DarkZenBackground(), DarkZenCard(), DarkZenDangerButton(), DarkZenPalette, DarkZenPrimaryButton(), DarkZenSecondaryButton(), DarkZenTextField(), Modifier (+15 more)

### Community 23 - "DatabaseDriverFactory"
Cohesion: 0.31
Nodes (3): CredentialsCommand, Login, LoginTest

### Community 27 - "ServerConfig.kt"
Cohesion: 0.06
Nodes (31): 10. Поведінка, яка не змінюється, 11. Доступність і платформні деталі, 12. Межі реалізації, 13. Перевірка та критерії приймання, 14. Рішення, залишені виконавцю, 15. Референси, 1. Намір і контекст, 2. Рішення, які вже прийнято (+23 more)

### Community 29 - "Application.kt"
Cohesion: 0.19
Nodes (10): InMemoryDeviceDenylist, SyncClient, change(), ByteArray, JsonObject, record(), register(), registerUser() (+2 more)

### Community 30 - "ItemUi.kt"
Cohesion: 0.13
Nodes (12): DeviceNameChanged, EmailChanged, ErrorDismissed, Flow, NewPasswordChanged, Recovered, RecoveryEffect, RecoveryIntent (+4 more)

### Community 43 - "KdfParams"
Cohesion: 0.11
Nodes (11): LockrunaApplication, Application, io, createAuthApi(), authModule(), HttpClient, Module, HttpClient (+3 more)

### Community 44 - "PasswordNormalizer"
Cohesion: 0.14
Nodes (9): Applied, ApplyResult, ChangeRecord, Conflict, SealedItemRecord, VaultItemRepository, ExposedVaultItemRepository, ByteArray (+1 more)

### Community 45 - "Крипто-ядро клієнта (Crypto Core) — Implementation Plan"
Cohesion: 0.15
Nodes (12): Global Constraints, Review Focus, Task 1: Доменні порти, KDF-параметри та HKDF-рядки, Task 2: Реалізація для JVM і Android (BouncyCastle), Task 3: Реалізація для iOS (libsodium через ionspin), Task 4: Спільні KAT-вектори й збіжність платформ, Task 5: Ієрархія ключів, архітектурний тест і правка ADR, Власність файлів (паралельна робота) (+4 more)

### Community 46 - "withCBytes"
Cohesion: 0.30
Nodes (5): ByteArray, T, withCBytes(), ByteArray, PlatformCrypto

### Community 47 - "CryptoVectors.kt"
Cohesion: 0.43
Nodes (5): Argon2Case, CryptoVectors, hexToByteArray(), ByteArray, NormalizationCase

### Community 49 - "caveman/SKILL.md"
Cohesion: 0.33
Nodes (5): Auto-Clarity, Boundaries, Intensity, Persistence, Rules

### Community 57 - "UserRecord"
Cohesion: 0.06
Nodes (12): Algorithm, DecodedJWT, JWTVerifier, ByteArray, RefreshTokenRecord, RefreshTokenRepository, AccessTokenClaims, TokenService (+4 more)

### Community 58 - "ExposedRefreshTokenRepository"
Cohesion: 0.13
Nodes (12): SyncWorker, Conflict, CoroutineWorker, KoinComponent, Batch, ConflictOutcome, Continue, Failed (+4 more)

### Community 59 - "JwtTokenService"
Cohesion: 0.29
Nodes (3): requireSession(), AuthenticateSession, bearerToken()

### Community 60 - "ServerSettings.kt"
Cohesion: 0.27
Nodes (5): HikariConfig, DatabaseFactory, Database, DataSource, HikariDataSource

### Community 61 - "Result"
Cohesion: 0.18
Nodes (3): TestIdGenerator, IdGenerator, FixedItemIdGenerator

### Community 62 - "FakeCryptoService"
Cohesion: 0.18
Nodes (11): handleException(), ByteArray, HttpClient, T, KtorAuthApi, toDomain(), toDto(), toFailure() (+3 more)

### Community 63 - "InMemoryVaultItemRepository"
Cohesion: 0.14
Nodes (6): SupportFakesTest, FakeClock, FakeIdGenerator, InMemoryVaultItemRepository, VaultItemRepository, toHexString()

### Community 65 - "PostgresTest"
Cohesion: 0.15
Nodes (7): PostgreSQLContainer, ExposedTransactionRunner, T, TransactionRunner, Database, HikariDataSource, PostgresTest

### Community 66 - "VaultItem"
Cohesion: 0.18
Nodes (7): DataSource, main(), module(), IdentityApiTest, ByteArray, HttpResponse, JsonObject

### Community 67 - "create"
Cohesion: 0.18
Nodes (11): daysFromCivil(), daysInMonth(), fromBase64(), invalidInstant(), isLeapYear(), ByteArray, parseInstantMillis(), toBase64() (+3 more)

### Community 68 - "SqlDelightVaultItemRepository"
Cohesion: 0.11
Nodes (20): Any, DomainAutoLockPolicy, DomainDeviceInfo, describe(), DevicesView, RecoveryView, RegisterView, SettingsView (+12 more)

### Community 69 - "Клієнтське ядро vault (Client Vault Core) — Implementation Plan"
Cohesion: 0.15
Nodes (12): Global Constraints, Task 1: Value objects і агрегат VaultItem, Task 2: Порти та тестові фейки, Task 3: SQLDelight-реалізація репозиторію, Task 4: Use cases для роботи з записами, Task 5: Сесія, автоблокування та інтеграційний цикл, Власність файлів (паралельна робота), Залежність від інших планів (і правило злиття) (+4 more)

### Community 70 - "Розглянуті підходи"
Cohesion: 0.17
Nodes (11): Global Constraints, Task 1: Каркас сервера: шари, Ktor, Koin, конфіг, помилки, Task 2: Схема БД, Exposed-таблиці та репозиторії, Task 3: Identity API — prelogin, register, login, Task 4: Токени, refresh-ротація та керування пристроями, Task 5: Sync API — курсор, push, ідемпотентність, конфлікти, Власність файлів (паралельна робота), Не в обсязі цього плану (+3 more)

### Community 71 - "StoredResponse"
Cohesion: 0.12
Nodes (9): CopySecret, CopySecretTest, FailingClipboard, RecordingClipboard, IosClipboard, Clock, Clipboard, FakeClock (+1 more)

### Community 72 - "RedisDeviceDenylist"
Cohesion: 0.22
Nodes (3): DeviceDenylist, AutoCloseable, RedisDeviceDenylist

### Community 73 - "GcmCiphertext"
Cohesion: 0.22
Nodes (5): KeyDerivation, ByteArray, com, CryptoService, ByteArray

### Community 75 - "RateLimitDecision"
Cohesion: 0.07
Nodes (4): FakeSyncStore, LocalRecord, Outbox, SyncStore

### Community 79 - "Tables.kt"
Cohesion: 0.43
Nodes (7): Devices, IdempotencyKeys, ItemHistory, RefreshTokens, Users, VaultItems, Table

### Community 83 - ".invoke"
Cohesion: 0.08
Nodes (24): Worktree A, Worktree A — Item history core, Worktree B, Worktree B — Mongo audit, Worktree C — Plan completion та bookkeeping, Worktree C та main, Базa та merge-порядок, Верифікація (+16 more)

### Community 84 - "PlatformCrypto"
Cohesion: 0.24
Nodes (3): ByteArray, PlatformCrypto, GcmCiphertext

### Community 85 - "VaultItemContent"
Cohesion: 0.12
Nodes (8): AccountApi, ByteArray, RecoveryApi, RecoveryStartData, FakeRecoveryApiForStore, ByteArray, com, FakeAccountApi

### Community 86 - "ItemId.kt"
Cohesion: 0.13
Nodes (13): BiometricsEnabled, EmailChanged, EnableBiometrics, ErrorDismissed, Flow, PasswordChanged, SubmitBiometrics, SubmitPassword (+5 more)

### Community 87 - "installSafeCallLogging"
Cohesion: 0.17
Nodes (4): SecureBiometricPolicyStore, InMemorySecureStorage, ByteArray, SecureBiometricPolicyStoreTest

### Community 91 - ".invoke"
Cohesion: 0.12
Nodes (12): CardCvvChanged, CardExpiryChanged, CardNumberChanged, FolderSelected, ItemEditIntent, NoteBodyChanged, Save, SecretChanged (+4 more)

### Community 94 - "LockVault"
Cohesion: 0.15
Nodes (11): DeviceNameChanged, EmailChanged, ErrorDismissed, Flow, LoggedIn, LoginEffect, LoginIntent, LoginState (+3 more)

### Community 95 - ".invoke"
Cohesion: 0.17
Nodes (3): DeviceRecord, DeviceRepository, ExposedDeviceRepository

### Community 96 - "VaultKey"
Cohesion: 0.18
Nodes (5): KeychainSecureStorage, ByteArray, CFDataRef, CFStringRef, KeychainSecureStorageTest

### Community 97 - ".unlock"
Cohesion: 0.16
Nodes (4): EnableBiometrics, UnlockWithBiometrics, EnableBiometricsTest, UnlockWithBiometricsTest

### Community 98 - ".respond"
Cohesion: 0.14
Nodes (6): MockEngine, HttpResponse, T, KtorSyncApiTest, KtorAuthApiHttpTest, KtorRecoveryApiHttpTest

### Community 99 - ".register"
Cohesion: 0.18
Nodes (5): DeviceInfoDto, ByteArray, HttpResponse, JsonObject, RecoveryAccountApiTest

### Community 100 - "SyncNowTest"
Cohesion: 0.27
Nodes (6): SyncNowTest, AppliedChange, Conflict, PushResult, SyncPage, com

### Community 101 - "AuthenticatedUser"
Cohesion: 0.17
Nodes (3): CreateItemCommand, VaultCycleTest, VaultUseCasesTest

### Community 102 - "toDomain"
Cohesion: 0.14
Nodes (13): ButtonStyle, CGFloat, Configuration, DarkZen, DarkZenAuthShell, DarkZenPrimaryButtonStyle, DarkZenTextFieldStyle, Content (+5 more)

### Community 103 - "AuthTokens"
Cohesion: 0.12
Nodes (9): DeleteAccountRequest, LoginRequest, PreloginRequest, RecoveryCompleteRequest, RecoveryStartResponseDto, RefreshRequest, KdfParamsDto, AuthDtosTest (+1 more)

### Community 104 - "PendingChange"
Cohesion: 0.16
Nodes (9): RegisterRequest, DeviceApiTest, bearer(), IdentityClient, json(), ByteArray, HttpResponse, JsonObject (+1 more)

### Community 105 - ".invoke"
Cohesion: 0.06
Nodes (23): Flow, VaultItemRepository, LockedAwareInMemoryRepository, ByteArray, Flow, T, VaultItemRepository, SqlDelightVaultItemRepository (+15 more)

### Community 106 - ".weakPasswordReturnsWeakMasterPassword"
Cohesion: 0.15
Nodes (6): ByteArray, Register, RegisterCommand, RegisterOutcome, RegisterTest, FakePasswordNormalizer

### Community 107 - "KdfParams"
Cohesion: 0.06
Nodes (19): DomainKdfParams, FakeAuthApi, createAuthApi(), HttpClient, Argon2VectorsTest, createAuthApi(), HttpClient, createAuthApi() (+11 more)

### Community 108 - "Review Focus"
Cohesion: 0.15
Nodes (12): Global Constraints, Review Focus, Task 0: Оновлення docs (ADR-003, погроза), Task 1: Domain-типи auth і порти, Task 2: Login, Logout, Unlock (use cases), Task 3: Register, Task 4: Біометрия: EnableBiometrics, UnlockWithBiometrics, Task 5: KtorAuthApi і SessionAccessTokenProvider (+4 more)

### Community 109 - "FakeBiometricPolicyStore"
Cohesion: 0.11
Nodes (3): FakeBiometricPolicyStore, BiometricPolicyStore, FakeBiometricPolicyStore

### Community 111 - "serverModule"
Cohesion: 0.10
Nodes (12): DeleteAccount, ByteArray, ListDevices, LogoutSession, PreloginResult, PreloginUser, RecoveryStartResult, StartRecovery (+4 more)

### Community 112 - "SyncRoutes.kt"
Cohesion: 0.17
Nodes (18): requireAllowed(), RevokeDevice, RuntimeException, Problem, ProblemException, unauthorized(), receiveTextLimited(), asUuid() (+10 more)

### Community 113 - "PushChanges"
Cohesion: 0.18
Nodes (7): FakeSecureKeyStore, from(), ByteArray, random(), SecureKeyStore, VaultKey, FakeSecureKeyStore

### Community 115 - "Review Focus"
Cohesion: 0.18
Nodes (10): Global Constraints, Review Focus, Task 1: Domain-типи sync і порти, Task 2: SQLDelight-запити + SqlDelightSyncStore, Task 3: KtorSyncApi, Task 4: SyncNow — use case sync-алгоритму, Task 5: Koin-модуль + архітектурний тест + повна верифікація, Не в обсязі цієї хвилі (+2 more)

### Community 116 - "identityRoutes"
Cohesion: 0.23
Nodes (14): AuthResponseDto, PreloginResponse, TokenPairDto, accountRoutes(), clientIp(), fromBase64(), identityRoutes(), ByteArray (+6 more)

### Community 117 - "PasswordNormalizer"
Cohesion: 0.24
Nodes (4): FakeClock, ApplyAutoLockPolicy, AutoLockPolicyTest, FakeAutoLockSettingsStore

### Community 118 - ".login"
Cohesion: 0.06
Nodes (19): Logout, FakeAuthStateStore, AuthSessionCodec, from(), KdfParamsRecord, ByteArray, SessionRecord, InMemoryAuthStateStore (+11 more)

### Community 120 - ".spendAndRotate"
Cohesion: 0.39
Nodes (6): Issued, RefreshSession, Rejected, Reused, Rotation, TokenPair

### Community 121 - "RemoteItem"
Cohesion: 0.13
Nodes (4): contentEqualsOrNull(), ByteArray, PendingChange, RemoteItem

### Community 123 - "SyncDtos.kt"
Cohesion: 0.32
Nodes (5): AppliedChange, Conflict, ByteArray, PushChanges, PushOutcome

### Community 124 - ".invoke"
Cohesion: 0.21
Nodes (6): RegisterCommand, AuthSession, LoginCommand, LoginUser, RegisterCommand, RegisterUser

### Community 125 - "installStatusPages"
Cohesion: 0.29
Nodes (3): installStatusPages(), respondProblem(), StatusPagesTest

### Community 126 - ".logoutClearsSessionAndLocks"
Cohesion: 0.29
Nodes (6): App, BackgroundTasks, LockrunaApp, Network, Scene, Shared

### Community 129 - ".get"
Cohesion: 0.21
Nodes (13): ItemEditScreen(), com, saveFailedMessage(), secretLabel(), titleLabel(), typeLabel(), usernameLabel(), toItemType() (+5 more)

### Community 130 - ".resolveDevice"
Cohesion: 0.08
Nodes (16): ConfirmationChanged, ConfirmRecoveryWords, DeviceNameChanged, EmailChanged, ErrorDismissed, Flow, PasswordChanged, PasswordConfirmationChanged (+8 more)

### Community 132 - "PreloginUser"
Cohesion: 0.18
Nodes (10): Global Constraints, Review Focus, Task 0: Платформа пристрою в `CredentialsCommand`, Task 1: LoginStore, Task 2: UnlockStore, Task 3: SessionStore, Task 4: AppGate — стартовий екран, Task 5: Koin + Konsist + повна верифікація (+2 more)

### Community 133 - "DevicePlatform"
Cohesion: 0.23
Nodes (9): PrivacyOverlay, PrivacyShield, PrivacyShieldModifier, ScreenshotWarningBanner, Bool, Content, Void, View (+1 more)

### Community 134 - "createAuthApi"
Cohesion: 0.17
Nodes (11): Global Constraints, Review Focus, Review волни (після Task 6), Task 1: ItemUi v2 + мапінг, Task 2: Порт Clipboard + Reveal/Copy use cases, Task 3: VaultListStore, Task 4: ItemDetailStore, Task 5: ItemEditStore (+3 more)

### Community 135 - "DeviceDto.kt"
Cohesion: 0.50
Nodes (3): DeviceDto, deviceRoutes(), toDto()

### Community 136 - "InMemoryRateLimiter"
Cohesion: 0.14
Nodes (13): 1. Генератор — у Swift для iOS, у Kotlin для Android, 2. Точка входу — лише debug, 3. Крок з 12 словами залишається справжнім, 4. Розглянуті ризики рев'ю, Анти-цілі (провал, навіть якщо технічно "працює"), Дев-режим: швидкий акаунт (скіпнути набір форми реєстрації), Намір і чому, Не-цілі (+5 more)

### Community 137 - "RateLimitDecision"
Cohesion: 0.20
Nodes (5): KeystoreSecureStorage, ByteArray, SecretKey, ByteArray, SecureStorage

### Community 139 - "InMemoryVaultItemRepository"
Cohesion: 0.18
Nodes (10): Global Constraints, Review Focus, Task 1: Android composition root + app shell, Task 2: Android екрани розблокування, входу і vault, Task 3: Android lifecycle, приватність, accessibility, Task 4: iOS Kotlin-фасад + Swift app shell, Task 5: iOS екрани, Task 6: iOS lifecycle, приватність, accessibility + фінальна верифікація (+2 more)

### Community 140 - "AuthTypes.kt"
Cohesion: 0.18
Nodes (17): DomainAppError, DomainVaultItemType, Int, ContentView, ItemDetailView, ItemEditView, LoginView, PreviewStubs (+9 more)

### Community 142 - "requireSession"
Cohesion: 0.20
Nodes (6): DatabaseDriverFactory, SqlDriver, iosPlatformModule(), Module, Module, platformModule()

### Community 144 - ".invoke"
Cohesion: 0.18
Nodes (9): FragmentActivity, MainActivity, AppLifecycleEffects(), AppNetworkSync(), AppRoot(), AppScreens(), VaultRoutes(), androidx (+1 more)

### Community 145 - "ItemUiMappingTest"
Cohesion: 0.23
Nodes (3): Cipher, AndroidBiometricVault, SecretKey

### Community 147 - "AuthDtos.kt"
Cohesion: 0.21
Nodes (7): AccountDeleted, BiometricsChanged, Flow, PolicySaved, SettingsEffect, SettingsState, SettingsStore

### Community 148 - "AuthTokens"
Cohesion: 0.20
Nodes (9): Dark Zen UI для Lockruna — Android Implementation Plan, File Map, Global Constraints, Review Focus, Task 1: Dark Zen palette, components та Material theme, Task 2: Темизація authentication screens, Task 3: Темизація Vault list, Item Detail та Item Edit, Task 4: Темизація Devices та Settings (+1 more)

### Community 150 - "ItemId.kt"
Cohesion: 0.16
Nodes (10): AppScreen, DEVICES, LOGIN, RECOVERY, REGISTER, SETTINGS, UNLOCK, VAULT (+2 more)

### Community 151 - ".resolveDevice"
Cohesion: 0.18
Nodes (6): Allowed, Blocked, RateLimitDecision, RateLimiter, AutoCloseable, RedisRateLimiter

### Community 152 - "PreloginUser"
Cohesion: 0.22
Nodes (8): Global Constraints, Review Focus, Task 1: Спільне сховище сесії, Task 2: Android Keystore + біометрія + буфер, Task 3: iOS Keychain + біометрія + буфер, Task 4: Фабрики платформи та coreModule, Нативний platform-шар клієнта (Native Platform Layer) — Implementation Plan, Порядок злиття

### Community 153 - ".invoke"
Cohesion: 0.14
Nodes (8): DeleteAccount, ListDevices, RevokeDevice, DeleteAccountTest, DeviceUseCasesTest, FakeRecoveryApi, ByteArray, DeviceInfo

### Community 154 - "DevicePlatform"
Cohesion: 0.12
Nodes (4): String, HasStoredSession, HasStoredSessionTest, LockrunaIos

### Community 156 - ".push"
Cohesion: 0.05
Nodes (35): CreateItem, T, FakeSyncApi, PushCall, KtorSyncApi, PreLoginData, DeviceApi, Failure (+27 more)

### Community 157 - "Argon2"
Cohesion: 0.12
Nodes (10): Argon2Factory, PlatformNormalizer, Argon2Factory, Argon2Libsodium, ByteArray, Argon2BouncyCastle, Argon2Factory, ByteArray (+2 more)

### Community 158 - "WeakPasswordReason"
Cohesion: 0.20
Nodes (5): FakeAuthStateStore, ByteArray, com, SettingsStoreTest, user()

### Community 159 - "HasStoredSession"
Cohesion: 0.27
Nodes (3): AuthModuleTest, HttpClient, KoinApplication

### Community 161 - "StoredResponse"
Cohesion: 0.27
Nodes (5): IdempotencyRepository, ByteArray, StoredResponse, ExposedIdempotencyRepository, ByteArray

### Community 163 - ".graph"
Cohesion: 0.26
Nodes (4): LAContext, IosBiometricVault, CFDataRef, CFStringRef

### Community 164 - "SessionStore"
Cohesion: 0.22
Nodes (8): Flow, Lock, Locked, Resumed, SessionEffect, SessionIntent, SessionState, SessionStore

### Community 165 - "InMemoryVaultItemRepository"
Cohesion: 0.27
Nodes (3): UnlockWithPassword, LogoutTest, UnlockWithPasswordTest

### Community 166 - "authModule"
Cohesion: 0.15
Nodes (13): Closed, Copy, DeleteConfirmed, Edit, Hide, ItemDetailEffect, ItemDetailIntent, ItemDetailState (+5 more)

### Community 168 - "RegisterStoreTest"
Cohesion: 0.20
Nodes (9): Dark Zen UI для Lockruna — iOS Implementation Plan, File Map, Global Constraints, Review Focus, Task 1: Dark Zen design layer та root shell, Task 2: Темизація authentication screens, Task 3: Темизація vault list, detail та edit, Task 4: Темизація Devices та Settings (+1 more)

### Community 169 - "from"
Cohesion: 0.35
Nodes (3): CompleteRecovery, RecoverCommand, CompleteRecoveryTest

### Community 173 - "testSettings"
Cohesion: 0.25
Nodes (3): MongoAuditEventRepositoryTest, HealthRouteTest, testSettings()

### Community 174 - "ItemDetailStore"
Cohesion: 0.13
Nodes (6): RevealSecret, Fields, T, UpdateItem, ItemId, of()

### Community 175 - "ByteArray"
Cohesion: 0.22
Nodes (3): Bip39Test, ByteArray, Sha256Crypto

### Community 176 - "LockedAwareInMemoryRepository"
Cohesion: 0.16
Nodes (7): CompleteRecovery, ByteArray, RotatedKeys, DeleteAccount, ByteArray, ValidateMasterPassword, canonicalEmail()

### Community 177 - "MongoAuditEventRepository"
Cohesion: 0.32
Nodes (5): Document, MongoCollection, MongoClient, MongoAuditEventRepository, provisionIndexes()

### Community 178 - "AppScreens"
Cohesion: 0.31
Nodes (5): ItemEditEffect, ItemEditState, ItemEditStore, Saved, ValidationError

### Community 179 - "Застосунки: акаунт, налаштування та тригери синку (App Account UI) — Implementation Plan"
Cohesion: 0.15
Nodes (12): File Structure, Global Constraints, Review Focus, Spec coverage, Task 1: iOS фасад — нові стори, Task 2: Android — реєстрація та recovery, Task 3: Android — пристрої та налаштування, Task 4: Android — CARD/NOTE і папки (+4 more)

### Community 180 - "Клієнт: життєвий цикл акаунта (Client Account Lifecycle) — Implementation Plan"
Cohesion: 0.15
Nodes (12): File Structure, Global Constraints, Review Focus, Spec coverage, Task 1: `CryptoService.sha256()` + KAT, Task 2: BIP39 кодек, Task 3: Порти `RecoveryApi`, `DeviceApi`, `AutoLockSettingsStore`, Task 4: Use cases (+4 more)

### Community 181 - "Сервер: відновлення доступу та видалення акаунта (Server Recovery + Account) — Implementation Plan"
Cohesion: 0.15
Nodes (12): File Structure, Global Constraints, Review Focus, Spec coverage, Task 1: Contract DTOs, Task 2: Репозиторії — delete / revoke all, Task 3: StartRecovery, Task 4: CompleteRecovery (+4 more)

### Community 182 - "TokenFlowTest"
Cohesion: 0.15
Nodes (5): ByteArray, TokenFlowTest, Counter, InMemoryRateLimiter, Timestamp

### Community 183 - "DevicesStore"
Cohesion: 0.22
Nodes (9): DeviceRevoked, DevicesEffect, DevicesIntent, DevicesState, DevicesStore, ErrorDismissed, Flow, Load (+1 more)

### Community 185 - "ItemRow"
Cohesion: 0.33
Nodes (4): ItemRow(), VaultListScreen(), ItemUi, toItemUi()

### Community 188 - "androidPlatformModule"
Cohesion: 0.18
Nodes (8): DatabaseDriverFactory, Context, SqlDriver, androidPlatformModule(), Context, Module, AndroidClipboard, Job

### Community 189 - ".onCreate"
Cohesion: 0.20
Nodes (4): FakeBiometricGate, FakePasswordNormalizer, FixedIdGenerator, CompletableDeferred

### Community 190 - "ItemEditTypeTest"
Cohesion: 0.22
Nodes (3): AuditEvent, AuditEventRepository, InMemoryAuditEventRepository

### Community 191 - "CurrentActivityProvider"
Cohesion: 0.28
Nodes (4): CurrentActivityProvider, FragmentActivity, ActivityProvider, FragmentActivity

### Community 192 - ".decode"
Cohesion: 0.42
Nodes (3): IntArray, Bip39, ByteArray

### Community 194 - "RefreshTokenRepositoryTest"
Cohesion: 0.60
Nodes (5): hasValidDashes(), hasValidHexChars(), hasValidVariant(), hasValidVersion(), isValidUuidV4()

### Community 195 - "DarkZenBackground"
Cohesion: 0.50
Nodes (4): previewShell(), Content, DarkZenBackground, UnitPoint

### Community 196 - "SessionAccessTokenProvider"
Cohesion: 0.22
Nodes (3): PlatformNormalizer, PlatformNormalizer, PasswordNormalizer

### Community 197 - "VaultListStore"
Cohesion: 0.47
Nodes (3): FakeArgon2Test, FakeArgon2, ByteArray

### Community 199 - "InMemoryVaultItemRepository"
Cohesion: 0.22
Nodes (8): ChangeDto, ApplicationTestBuilder, HttpResponse, change(), historyVersions(), ItemHistoryTest, RegisteredUser, registerUser()

### Community 201 - "PresentationModuleTest"
Cohesion: 0.25
Nodes (4): BlockingVaultItemRepository, FixedIdGenerator, Flow, VaultItemRepository

### Community 206 - "BiometricSettings.kt"
Cohesion: 0.50
Nodes (3): BiometricUnlockState, DisableBiometrics, ObserveBiometricUnlock

### Community 210 - "iosMain/kotlin/com/kwazzar/lockruna/data/platform/PlatformFactories.kt"
Cohesion: 0.22
Nodes (9): AuditAction, ACCOUNT_DELETE, DEVICE_REVOKE, LOGIN, LOGIN_FAILED, RECOVERY, REGISTER, SYNC_PUSH (+1 more)

### Community 211 - "ObserveItems"
Cohesion: 0.12
Nodes (10): LockVault, DeleteItem, GetItem, Flow, ObserveItems, coreModule(), HttpClient, platformClock() (+2 more)

### Community 212 - "ItemUi"
Cohesion: 0.10
Nodes (14): CopySecret, ItemClicked, Job, Lock, OpenItem, RevealSecret, Search, SecretCopied (+6 more)

### Community 213 - "MasterPassword.kt"
Cohesion: 0.47
Nodes (4): isCommonPattern(), isSequential(), strength(), PasswordStrength

### Community 216 - "ObserveItems"
Cohesion: 0.22
Nodes (3): InMemoryVaultItemRepository, Flow, VaultItemRepository

### Community 217 - "syncModule"
Cohesion: 0.39
Nodes (7): AppliedChangeDto, ConflictDto, EncryptedItemDto, PushRequestDto, PushResultDto, SyncPageDto, toDto()

### Community 218 - "iosMain/kotlin/com/kwazzar/lockruna/data/platform/PlatformFactories.kt"
Cohesion: 0.40
Nodes (3): HttpClient, platformHttpClient(), platformIdGenerator()

### Community 219 - "jvmMain/kotlin/com/kwazzar/lockruna/data/platform/PlatformFactories.kt"
Cohesion: 0.40
Nodes (3): HttpClient, platformHttpClient(), platformIdGenerator()

### Community 221 - "SettingsIntent"
Cohesion: 0.25
Nodes (7): BiometricsToggled, DeleteAccount, DeletionPasswordChanged, ErrorDismissed, Load, PolicyChanged, SettingsIntent

### Community 222 - "ServerSettings.kt"
Cohesion: 0.46
Nodes (7): fromEnv(), ByteArray, required(), ServerSettings, toFakeSecret(), toJwtKey(), toPepper()

### Community 223 - ".graph"
Cohesion: 0.43
Nodes (3): CoreModuleTest, FakeClipboard, KoinApplication

### Community 226 - "androidMain/kotlin/com/kwazzar/lockruna/data/platform/PlatformFactories.kt"
Cohesion: 0.40
Nodes (3): HttpClient, platformHttpClient(), platformIdGenerator()

### Community 228 - "flatMap"
Cohesion: 0.60
Nodes (4): R, flatMap(), E, map()

### Community 233 - "DevicePlatform"
Cohesion: 0.50
Nodes (3): DevicePlatform, ANDROID, IOS

## Knowledge Gaps
- **423 isolated node(s):** `DarkZenPalette`, `LOGIN`, `CARD`, `NOTE`, `FOLDER` (+418 more)
  These have ≤1 connection - possible missing edges or undocumented components.
- **64 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `module()` connect `VaultItem` to `deviceRoutes`, `DeviceDto.kt`, `requireSession`, `.resolveDevice`, `Application.kt`, `HasStoredSession`, `JwtTokenService`, `KdfParams`, `testSettings`, `TokenFlowTest`, `androidPlatformModule`, `InMemoryVaultItemRepository`, `RedisDeviceDenylist`, `ObserveItems`, `ServerSettings.kt`, `.graph`, `.register`, `PendingChange`, `serverModule`, `SyncRoutes.kt`, `identityRoutes`, `installStatusPages`?**
  _High betweenness centrality (0.190) - this node is a cross-community bridge._
- **Why does `Result` connect `.push` to `.decode`, `.respond`, `flatMap`, `AuthDtos.kt`, `StoredResponse`, `.invoke`, `KdfParams`, `ItemDetailStore`, `LockedAwareInMemoryRepository`, `VaultItemContent`, `.login`, `DatabaseDriverFactory`, `ObserveItems`, `.invoke`, `ExposedRefreshTokenRepository`, `FakeCryptoService`?**
  _High betweenness centrality (0.106) - this node is a cross-community bridge._
- **Why does `AppError` connect `.push` to `.decode`, `.respond`, `StoredResponse`, `.invoke`, `KdfParams`, `ItemDetailStore`, `LockedAwareInMemoryRepository`, `VaultItemContent`, `.login`, `DatabaseDriverFactory`, `ObserveItems`, `.invoke`, `AuthDtos.kt`, `FakeCryptoService`?**
  _High betweenness centrality (0.094) - this node is a cross-community bridge._
- **Are the 71 inferred relationships involving `module()` (e.g. with `deviceRoutes()` and `accountRoutes()`) actually correct?**
  _`module()` has 71 INFERRED edges - model-reasoned connections that need verification._
- **Are the 51 inferred relationships involving `InMemoryRateLimiter` (e.g. with `.`a device of another user is not revoked`()` and `.`deleting a device blocks its access token immediately`()`) actually correct?**
  _`InMemoryRateLimiter` has 51 INFERRED edges - model-reasoned connections that need verification._
- **Are the 15 inferred relationships involving `AuthenticatedUser` (e.g. with `.wireUp()` and `.aSavedSessionMeansAStoredSession()`) actually correct?**
  _`AuthenticatedUser` has 15 INFERRED edges - model-reasoned connections that need verification._
- **What connects `DarkZenPalette`, `LOGIN`, `CARD` to the rest of the system?**
  _423 weakly-connected nodes found - possible documentation gaps or missing edges._