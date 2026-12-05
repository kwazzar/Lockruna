import SwiftUI
import Network
import BackgroundTasks
import Shared

@MainActor
final class AppModel: ObservableObject {
    @Published var screen: String = ""
    @Published var backgroundedAt: Date? = nil
    @Published var showBlur: Bool = false
    /// Sampled store state. SKIE does not deliver Flow events to SwiftUI here, so the
    /// UI reacts to sampled values instead of an AsyncSequence over a Kotlin channel.
    @Published var vaultUnlocked: Bool = false

    let sessionStore: PresentationSessionStore
    let loginStore: PresentationLoginStore
    let unlockStore: PresentationUnlockStore
    let registerStore: PresentationRegisterStore
    let recoveryStore: PresentationRecoveryStore
    let vaultListStore: PresentationVaultListStore
    let itemDetailStore: PresentationItemDetailStore
    let itemEditStore: PresentationItemEditStore
    let devicesStore: PresentationDevicesStore
    let settingsStore: PresentationSettingsStore

    private var sessionTask: Task<Void, Never>?
    private var routeTask: Task<Void, Error>?
    private var samplerTask: Task<Void, Never>?
    private let monitor = NWPathMonitor()
    private let monitorQueue = DispatchQueue(label: "lockruna.network")

    /// `startScreen` pins the first screen (SwiftUI previews); `nil` keeps the stored-session route.
    init(startScreen: String? = nil) {
        LockrunaIos.shared.start(baseUrl: Self.apiBaseUrl().absoluteString)
        sessionStore = LockrunaIos.shared.sessionStore()
        loginStore = LockrunaIos.shared.loginStore()
        unlockStore = LockrunaIos.shared.unlockStore()
        registerStore = LockrunaIos.shared.registerStore()
        recoveryStore = LockrunaIos.shared.recoveryStore()
        vaultListStore = LockrunaIos.shared.vaultListStore()
        itemDetailStore = LockrunaIos.shared.itemDetailStore()
        itemEditStore = LockrunaIos.shared.itemEditStore()
        devicesStore = LockrunaIos.shared.devicesStore()
        settingsStore = LockrunaIos.shared.settingsStore()

        sessionTask = Task { @MainActor in
            for await effect in sessionStore.effects {
                if effect is PresentationSessionEffectLocked {
                    screen = "unlock"
                }
            }
        }
        // A session is stored → unlock; none → sign in, which is where a new user creates
        // an account or restores access (US-01, US-03).
        if let startScreen {
            screen = startScreen
        } else {
            routeTask = Task { @MainActor in
                let hasSession = (try? await LockrunaIos.shared.hasStoredSession()) ?? false
                screen = hasSession.boolValue ? "unlock" : "login"
            }
        }
        samplerTask = Task { @MainActor [weak self] in
            while !(Task.isCancelled) {
                guard let self else { return }
                self.sample()
                try? await Task.sleep(nanoseconds: 250_000_000)
            }
        }
        startNetworkSync()
        scheduleAppRefresh()
    }

    @MainActor private func sample() {
        vaultUnlocked = sessionStore.state.value.isLocked == false
    }

    /// The API endpoint comes from the `API_BASE_URL` build setting through Info.plist.
    /// Debug allows http only for local development; Release requires https.
    private static func apiBaseUrl() -> URL {
        let raw = Bundle.main.object(forInfoDictionaryKey: "API_BASE_URL") as? String ?? ""
        guard !raw.isEmpty, let url = URL(string: raw) else {
            fatalError("API_BASE_URL is missing or invalid; set the API_BASE_URL build setting (https for Release)")
        }
        #if DEBUG
        let allowed = url.scheme == "https" || ["localhost", "127.0.0.1", "::1"].contains(url.host)
        #else
        let allowed = url.scheme == "https"
        #endif
        guard allowed else {
            fatalError("API_BASE_URL must be https outside local development")
        }
        return url
    }

    deinit {
        sessionTask?.cancel()
        routeTask?.cancel()
        samplerTask?.cancel()
        monitor.cancel()
    }

    /// Sync on unlock, resume, after a local save, by hand and when the network comes back (US-09).
    func sync() async {
        await Task.detached(priority: .utility) {
            _ = try? await LockrunaIos.shared.sync()
        }.value
    }

    private func startNetworkSync() {
        monitor.pathUpdateHandler = { [weak self] path in
            if path.status == .satisfied {
                Task { @MainActor in await self?.sync() }
            }
        }
        monitor.start(queue: monitorQueue)
    }
}

@main
struct LockrunaApp: App {
    @StateObject private var model = AppModel()

    var body: some Scene {
        WindowGroup {
            ContentView(model: model)
                .privacyShield()
        }
        .backgroundTask(.appRefresh("com.kwazzar.lockruna.sync")) {
            Task { @MainActor in
                await model.sync()
                model.scheduleAppRefresh()
            }
        }
    }
}

extension AppModel {
    func scheduleAppRefresh() {
        let request = BGAppRefreshTaskRequest(identifier: "com.kwazzar.lockruna.sync")
        request.earliestBeginDate = Date(timeIntervalSinceNow: 15 * 60)
        try? BGTaskScheduler.shared.submit(request)
    }
}
