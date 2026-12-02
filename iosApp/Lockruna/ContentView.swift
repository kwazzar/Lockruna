import SwiftUI
import Shared
import UIKit

struct ContentView: View {
    @ObservedObject var model: AppModel
    @Environment(\.scenePhase) private var scenePhase
    @State private var route: String = "list"
    @State private var selectedId: String? = nil
    @State private var revealed: String? = nil

    private var isAuthenticated: Bool {
        ["vault", "devices", "settings"].contains(model.screen)
    }

    var body: some View {
        ZStack {
            DarkZenBackground()
            if isAuthenticated {
                // All three screens stay mounted like TabView pages; the
                // liquid-glass bar lives in the bottom safe-area inset.
                ZStack {
                    VaultContainer(model: model, route: $route, selectedId: $selectedId)
                        .opacity(model.screen == "vault" ? 1 : 0)
                        .allowsHitTesting(model.screen == "vault")
                        .accessibilityHidden(model.screen != "vault")
                    DevicesView(model: model)
                        .opacity(model.screen == "devices" ? 1 : 0)
                        .allowsHitTesting(model.screen == "devices")
                        .accessibilityHidden(model.screen != "devices")
                    SettingsView(model: model)
                        .opacity(model.screen == "settings" ? 1 : 0)
                        .allowsHitTesting(model.screen == "settings")
                        .accessibilityHidden(model.screen != "settings")
                }
                .tint(DarkZen.accent)
                .safeAreaInset(edge: .bottom, spacing: 0) {
                    DarkZenTabBar(screen: Binding(
                        get: { model.screen },
                        set: { model.screen = $0 }
                    ))
                }
            } else {
                Group {
                    switch model.screen {
                    case "":
                        ProgressView()
                    case "unlock":
                        UnlockView(model: model)
                    case "login":
                        LoginView(model: model)
                    case "register":
                        RegisterView(model: model)
                    case "recovery":
                        RecoveryView(model: model)
                    default:
                        VaultContainer(model: model, route: $route, selectedId: $selectedId)
                    }
                }
            }
            if model.showBlur {
                Color.black.opacity(0.85).ignoresSafeArea()
                    .overlay(Text("Lockruna").foregroundColor(.white))
            }
        }
        .preferredColorScheme(.dark)
        .onChange(of: scenePhase) { _, newPhase in
            if newPhase == .background {
                model.showBlur = true
                model.backgroundedAt = Date()
            } else if newPhase == .active {
                model.showBlur = false
                Task { await model.sync() }
                if let ts = model.backgroundedAt {
                    let mono = Int64(ts.timeIntervalSince1970 * 1000)
                    Task { try await model.sessionStore.dispatch(intent: PresentationSessionIntentResumed(backgroundedAtMonotonicMillis: KotlinLong(value: mono))) }
                    model.backgroundedAt = nil
                }
            }
        }
    }
}

struct UnlockView: View {
    @ObservedObject var model: AppModel
    @State private var email: String = ""
    @State private var password: String = ""
    @State private var task: Task<Void, Error>?

    var body: some View {
        DarkZenAuthShell(title: "Unlock") {
            VStack(spacing: 12) {
                TextField("Email", text: $email)
                    .textFieldStyle(DarkZenTextFieldStyle())
                SecureField("Password", text: $password)
                    .textFieldStyle(DarkZenTextFieldStyle())
                Button("Unlock") {
                    task?.cancel()
                    task = Task {
                        do {
                            try await model.unlockStore.dispatch(intent: PresentationUnlockIntentEmailChanged(value: email))
                            try await model.unlockStore.dispatch(intent: PresentationUnlockIntentPasswordChanged(value: password))
                            try await model.unlockStore.dispatch(intent: PresentationUnlockIntentSubmitPassword())
                        } catch {
                            print("unlock failed: \(error)")
                        }
                    }
                }
                .buttonStyle(DarkZenPrimaryButtonStyle(cornerRadius: 999))
                if model.unlockStore.state.value.biometricAvailable {
                    Button("Use biometrics") {
                        Task {
                            do {
                                try await model.unlockStore.dispatch(intent: PresentationUnlockIntentSubmitBiometrics())
                            } catch {
                                print("biometric unlock failed: \(error)")
                            }
                        }
                    }
                    .buttonStyle(.plain)
                    .foregroundColor(DarkZen.textSecondary)
                }
                if model.unlockStore.state.value.error != nil {
                    Text("Invalid credentials")
                        .foregroundColor(DarkZen.danger)
                }
            }
        }
        .onDisappear { task?.cancel() }
        // The vault key opened: leave the unlock screen.
        .onChange(of: model.vaultUnlocked) { _, unlocked in
            if unlocked && model.screen == "unlock" {
                password = ""
                model.screen = "vault"
                Task { await model.sync() }
            }
        }
    }
}

struct LoginView: View {
    @ObservedObject var model: AppModel
    @State private var email: String = ""
    @State private var password: String = ""
    @State private var deviceName: String = UIDevice.current.name
    @State private var task: Task<Void, Error>?

    var body: some View {
        DarkZenAuthShell(title: "Sign in") {
            VStack(spacing: 12) {
                TextField("Email", text: $email)
                    .textFieldStyle(DarkZenTextFieldStyle())
                SecureField("Password", text: $password)
                    .textFieldStyle(DarkZenTextFieldStyle())
                TextField("Device name", text: $deviceName)
                    .textFieldStyle(DarkZenTextFieldStyle())
                Button("Sign in") {
                    task?.cancel()
                    task = Task {
                        do {
                            try await model.loginStore.dispatch(intent: PresentationLoginIntentEmailChanged(value: email))
                            try await model.loginStore.dispatch(intent: PresentationLoginIntentPasswordChanged(value: password))
                            try await model.loginStore.dispatch(intent: PresentationLoginIntentDeviceNameChanged(value: deviceName))
                            try await model.loginStore.dispatch(intent: PresentationLoginIntentSubmit())
                        } catch {
                            print("sign in failed: \(error)")
                        }
                    }
                }
                .buttonStyle(DarkZenPrimaryButtonStyle(cornerRadius: 999))
                Button("Create account") { model.screen = "register" }
                    .buttonStyle(.plain)
                    .foregroundColor(DarkZen.textSecondary)
                Button("Lost access") { model.screen = "recovery" }
                    .buttonStyle(.plain)
                    .foregroundColor(DarkZen.textSecondary)
                if model.loginStore.state.value.error != nil {
                    Text("Login failed")
                        .foregroundColor(DarkZen.danger)
                }
            }
        }
        .onDisappear { task?.cancel() }
        .onChange(of: model.vaultUnlocked) { _, unlocked in
            if unlocked && model.screen == "login" {
                password = ""
                model.screen = "vault"
                Task { await model.sync() }
            }
        }
    }
}

struct VaultContainer: View {
    @ObservedObject var model: AppModel
    @Binding var route: String
    @Binding var selectedId: String?

    var body: some View {
        if route == "list" {
            VaultListView(model: model, route: $route, selectedId: $selectedId)
        } else if route == "detail" {
            ItemDetailView(model: model, route: $route, selectedId: selectedId)
        } else {
            ItemEditView(model: model, route: $route)
        }
    }
}

struct VaultListView: View {
    @ObservedObject var model: AppModel
    @Binding var route: String
    @Binding var selectedId: String?
    var previewItems: [PresentationItemUi]? = nil
    @State private var search: String = ""

    private var items: [PresentationItemUi] { previewItems ?? model.vaultListStore.state.value.items }

    var body: some View {
        ZStack(alignment: .topLeading) {
            VStack(alignment: .leading, spacing: 16) {
                Text("Vault").font(.title).bold()
                    .padding(.horizontal, 14)
                TextField("Search", text: $search)
                    .textFieldStyle(DarkZenTextFieldStyle())
                    .padding(.horizontal, 14)
                    .onChange(of: search) { _, value in
                        Task { try? await model.vaultListStore.dispatch(intent: PresentationVaultListIntentSearch(query: value.isEmpty ? nil : value)) }
                    }
                ScrollView {
                    LazyVStack(spacing: 12) {
                        ForEach(items, id: \.id) { item in
                            Button(action: {
                                selectedId = item.id
                                Task {
                                    try await model.vaultListStore.dispatch(intent: PresentationVaultListIntentItemClicked(id: item.id))
                                }
                                route = "detail"
                            }) {
                                HStack {
                                    VStack(alignment: .leading, spacing: 8) {
                                        Text(item.title)
                                            .font(.subheadline)
                                            .fontWeight(.semibold)
                                            .foregroundColor(DarkZen.textPrimary)
                                        if let username = item.username {
                                            Text(username)
                                                .font(.caption)
                                                .foregroundColor(DarkZen.textSecondary)
                                        }
                                    }
                                    Spacer()
                                }
                                .padding(14)
                                .background(DarkZen.card)
                                .cornerRadius(DarkZen.cardRadius)
                                .overlay(
                                    RoundedRectangle(cornerRadius: DarkZen.cardRadius)
                                        .stroke(DarkZen.divider, lineWidth: 2)
                                )
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(.horizontal, 14)
                }
            }

            VStack {
                Spacer(minLength: 0)
                Button("New item") { route = "edit" }
                    .buttonStyle(DarkZenPrimaryButtonStyle())
                    .frame(maxWidth: .infinity, minHeight: 50)
                    .padding(.horizontal, 14)
                    .padding(.bottom, 14)
            }
        }
    }
}

struct ItemDetailView: View {
    @ObservedObject var model: AppModel
    @Binding var route: String
    var previewItem: PresentationItemUi? = nil
    let selectedId: String?
    @State private var revealed: String? = nil

    private var item: PresentationItemUi? { previewItem ?? model.itemDetailStore.state.value.item }

    private func openItem() async {
        guard previewItem == nil, let id = selectedId else { return }
        try? await model.itemDetailStore.open(id: id)
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                Button("Back") {
                    withAnimation { route = "list" }
                }
                .buttonStyle(.plain)
                .foregroundColor(DarkZen.textSecondary)
                .frame(width: 44, height: 44)
                .accessibilityLabel("Back")

                VStack(alignment: .leading, spacing: 8) {
                    Text(item?.title ?? "")
                        .font(.title)
                        .bold()
                        .foregroundColor(DarkZen.textPrimary)
                    Text(item?.username ?? "")
                        .font(.body)
                        .foregroundColor(DarkZen.textSecondary)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(20)
                .background(DarkZen.panel)
                .cornerRadius(DarkZen.panelRadius)

                if let secret = revealed {
                    VStack(alignment: .leading, spacing: 8) {
                        Text("Secret:")
                            .font(.caption)
                            .foregroundColor(DarkZen.textSecondary)
                        Text(secret)
                            .font(.body.monospaced())
                            .foregroundColor(DarkZen.textPrimary)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(14)
                    .background(DarkZen.card)
                    .cornerRadius(DarkZen.cardRadius)
                    .overlay(
                        RoundedRectangle(cornerRadius: DarkZen.cardRadius)
                            .stroke(DarkZen.divider, lineWidth: 1)
                    )
                }

                Button("Reveal") {
                    Task { try await model.itemDetailStore.dispatch(intent: PresentationItemDetailIntentReveal()) }
                }
                .buttonStyle(DarkZenPrimaryButtonStyle())

                Button("Hide") {
                    revealed = nil
                    Task { try await model.itemDetailStore.dispatch(intent: PresentationItemDetailIntentHide()) }
                }
                .buttonStyle(DarkZenSecondaryButtonStyle())

                Button("Copy") {
                    Task { try await model.itemDetailStore.dispatch(intent: PresentationItemDetailIntentCopy()) }
                }
                .buttonStyle(DarkZenPrimaryButtonStyle())

                Button("Edit") {
                    Task { try await model.itemDetailStore.dispatch(intent: PresentationItemDetailIntentEdit()) }
                }
                .buttonStyle(DarkZenSecondaryButtonStyle())

                Button("Delete") {
                    Task { try await model.itemDetailStore.dispatch(intent: PresentationItemDetailIntentDeleteConfirmed()) }
                }
                .buttonStyle(DarkZenDangerButtonStyle())
            }
            .padding(20)
        }
        .task { await openItem() }
        .onDisappear { revealed = nil }
        .onChange(of: model.itemDetailStore.state.value.secretVisible) { _, visible in
            if !visible { revealed = nil }
        }
        .task {
            for await effect in model.itemDetailStore.effects {
                if let revealed = effect as? PresentationItemDetailEffectSecretRevealed {
                    self.revealed = revealed.value
                }
            }
        }
    }
}

struct ItemEditView: View {
    @ObservedObject var model: AppModel
    @Binding var route: String
    @State private var title: String = ""
    @State private var username: String = ""
    @State private var secret: String = ""
    @State private var url: String = ""
    @State private var typeIndex: Int = 0
    var previewFolders: [PresentationItemUi]? = nil

    private let types: [(String, DomainVaultItemType)] = [("Login", .login), ("Card", .card), ("Note", .note), ("Folder", .folder)]

    private var type: DomainVaultItemType { types[typeIndex].1 }

    private var folders: [(String, String)] {
        (previewFolders ?? model.vaultListStore.state.value.items)
            .filter { $0.type == .folder }
            .map { ($0.id, $0.title) }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
            header

            Picker("Type", selection: $typeIndex) {
                ForEach(types.indices, id: \.self) { index in
                    Text(types[index].0).tag(index)
                }
            }
            .pickerStyle(.menu)
            .accentColor(DarkZen.accent)

            .onChange(of: typeIndex) { _, index in
                Task {
                    try await model.itemEditStore.dispatch(
                        intent: PresentationItemEditIntentTypeChanged(type: types[index].1)
                    )
                }
            }
            .onChange(of: username) { _, value in
                Task { try? await model.itemEditStore.dispatch(intent: PresentationItemEditIntentUsernameChanged(value: value)) }
            }
            .onChange(of: secret) { _, value in
                Task { try? await model.itemEditStore.dispatch(intent: PresentationItemEditIntentSecretChanged(value: value)) }
            }
            .onChange(of: url) { _, value in
                Task { try? await model.itemEditStore.dispatch(intent: PresentationItemEditIntentUrlChanged(value: value)) }
            }

            TextField("Title", text: $title)
                .textFieldStyle(DarkZenTextFieldStyle())

            if type == .login || type == .card {
                TextField(type == .card ? "Card holder" : "Username", text: $username)
                    .textFieldStyle(DarkZenTextFieldStyle())
            }
            if type != .folder {
                if type == .note {
                    TextField("Note", text: $secret)
                        .textFieldStyle(DarkZenTextFieldStyle())
                } else {
                    SecureField(type == .card ? "Card number" : "Password", text: $secret)
                        .textFieldStyle(DarkZenTextFieldStyle())
                }
            }
            if type == .login {
                TextField("URL", text: $url)
                    .textFieldStyle(DarkZenTextFieldStyle())
            }

            VStack(alignment: .leading, spacing: 8) {
                Text("Folder").font(.body).bold()
                if folders.isEmpty {
                    Text("No folder").font(.caption).foregroundColor(DarkZen.textSecondary)
                } else {
                    ForEach(folders, id: \.0) { folder in
                        Button {
                            Task {
                                try await model.itemEditStore.dispatch(
                                    intent: PresentationItemEditIntentFolderSelected(folderId: folder.0)
                                )
                            }
                        } label: {
                            HStack {
                                Image(systemName: model.itemEditStore.state.value.folderId == folder.0 ? "checkmark" : "")
                                    .foregroundColor(model.itemEditStore.state.value.folderId == folder.0 ? DarkZen.accent : DarkZen.textSecondary)
                                Text(folder.1)
                                    .foregroundColor(model.itemEditStore.state.value.folderId == folder.0 ? DarkZen.accent : DarkZen.textPrimary)
                                Spacer()
                            }
                            .padding(12)
                            .background(model.itemEditStore.state.value.folderId == folder.0 ? DarkZen.accent.opacity(0.15) : DarkZen.card)
                            .cornerRadius(DarkZen.cardRadius)
                            .overlay(
                                RoundedRectangle(cornerRadius: DarkZen.cardRadius)
                                    .stroke(model.itemEditStore.state.value.folderId == folder.0 ? DarkZen.accent : Color.clear, lineWidth: 2)
                            )
                            .accessibilityAddTraits(.isSelected)
                        }
                    }
                    if model.itemEditStore.state.value.folderId != nil {
                        Button {
                            Task {
                                try await model.itemEditStore.dispatch(
                                    intent: PresentationItemEditIntentFolderSelected(folderId: nil)
                                )
                            }
                        } label: {
                            HStack {
                                Text("No folder")
                                    .foregroundColor(DarkZen.textSecondary)
                                Spacer()
                            }
                            .padding(12)
                            .background(DarkZen.card)
                            .cornerRadius(DarkZen.cardRadius)
                            .overlay(
                                RoundedRectangle(cornerRadius: DarkZen.cardRadius)
                                    .stroke(DarkZen.divider, lineWidth: 1)
                            )
                        }
                    }
                }
            }

            if let error = model.itemEditStore.state.value.error {
                Text(saveFailedMessage(error))
                    .font(.caption)
                    .foregroundColor(DarkZen.danger)
            }
            Button("Save") {
                Task {
                    do {
                        try await model.itemEditStore.dispatch(intent: PresentationItemEditIntentUsernameChanged(value: username))
                        try await model.itemEditStore.dispatch(intent: PresentationItemEditIntentSecretChanged(value: secret))
                        try await model.itemEditStore.dispatch(intent: PresentationItemEditIntentUrlChanged(value: url))
                        try await model.itemEditStore.dispatch(intent: PresentationItemEditIntentTitleChanged(value: title))
                        try await model.itemEditStore.dispatch(intent: PresentationItemEditIntentSave())
                        // Stay on the screen when the store refused the save, so the reason is visible.
                        guard model.itemEditStore.state.value.error == nil else { return }
                        route = "list"
                        await model.sync()
                    } catch {
                    }
                }
            }
            .buttonStyle(DarkZenPrimaryButtonStyle())

            Button("Back") { route = "list" }
                .buttonStyle(.plain)
                .foregroundColor(DarkZen.textSecondary)
                .frame(width: 44, height: 44)
                .accessibilityLabel("Back")
            }
            .padding(20)
        }
        .task {
            for await effect in model.itemEditStore.effects {
                if let filled = effect as? PresentationItemEditEffectClipboardFilled {
                    applyClipboard(filled)
                }
            }
        }
    }

    private var header: some View {
        HStack {
            Text("Edit").font(.title).bold()
            Spacer()
            if type == .login {
                Button("Paste") {
                    Task { try? await model.itemEditStore.dispatch(intent: PresentationItemEditIntentPasteFromClipboard()) }
                }
                .buttonStyle(.plain)
                .foregroundColor(DarkZen.accent)
            }
        }
    }

    /// Only blank inputs are filled, so a paste never overwrites typed text.
    private func applyClipboard(_ filled: PresentationItemEditEffectClipboardFilled) {
        if isBlank(title), !filled.title.isEmpty { title = filled.title }
        if isBlank(username), !filled.username.isEmpty { username = filled.username }
        if secret.isEmpty, !filled.secret.isEmpty { secret = filled.secret }
        if isBlank(url), !filled.url.isEmpty { url = filled.url }
    }

    private func isBlank(_ text: String) -> Bool {
        text.trimmingCharacters(in: .whitespaces).isEmpty
    }
}

// MARK: - Previews

/// App chrome around a screen, so previews look like the running app.
func previewShell<Content: View>(_ content: Content) -> some View {
    ZStack {
        DarkZenBackground()
        content
    }
    .preferredColorScheme(.dark)
}

/// Fake rows for SwiftUI previews. Never reaches the app: previews only.
enum PreviewStubs {
    static func login(_ id: String, _ title: String, username: String?, folderId: String? = nil) -> PresentationItemUi {
        PresentationItemUi(id: id, type: .login, title: title, username: username, folderId: folderId, updatedAtMillis: 0, hasSecret: true)
    }

    static func folder(_ id: String, _ title: String) -> PresentationItemUi {
        PresentationItemUi(id: id, type: .folder, title: title, username: nil, folderId: nil, updatedAtMillis: 0, hasSecret: false)
    }

    static let vaultItems = [
        login("1", "GitHub", username: "nazar"),
        folder("2", "Work"),
        login("3", "Revolut", username: "nazar@example.com", folderId: "2"),
    ]
}

#Preview("App · loading") {
    previewShell(ContentView(model: AppModel(startScreen: "")))
}

#Preview("Unlock") {
    previewShell(ContentView(model: AppModel(startScreen: "unlock")))
}

#Preview("Login") {
    previewShell(ContentView(model: AppModel(startScreen: "login")))
}

#Preview("Vault list") {
    previewShell(VaultListView(
        model: AppModel(startScreen: "vault"),
        route: .constant("list"),
        selectedId: .constant(nil),
        previewItems: PreviewStubs.vaultItems
    ))
}

#Preview("Item detail") {
    previewShell(ItemDetailView(
        model: AppModel(startScreen: "vault"),
        route: .constant("detail"),
        previewItem: PreviewStubs.vaultItems[0],
        selectedId: nil
    ))
}

#Preview("Item edit") {
    previewShell(ItemEditView(
        model: AppModel(startScreen: "vault"),
        route: .constant("edit"),
        previewFolders: PreviewStubs.vaultItems
    ))
}

/// Why the save failed, in words a user can act on (a silent failure was the old behaviour).
private func saveFailedMessage(_ error: DomainAppError) -> String {
    if error is DomainAppErrorVaultLocked {
        return "The vault is locked. Unlock it and save again."
    }
    if error is DomainAppErrorClipboardEmpty {
        return "Nothing to paste. Copy a login or password first."
    }
    return "Save failed. Check the fields."
}
