import SwiftUI
import Shared
import UIKit

/// Registration and the one-time recovery key (US-01, US-03).
///
/// The 12 words live in a view-local state only: shown once, typed back, and
/// dropped when the view disappears. They are never written to `AppModel`.
struct RegisterView: View {
    @ObservedObject var model: AppModel
    @State private var email: String = ""
    @State private var password: String = ""
    @State private var deviceName: String = UIDevice.current.name
    @State private var recoveryWords: [String] = []
    @State private var confirmation: String = ""
    // Dev mode only: the next issued key is typed back for the user.
    @State private var autoConfirmKey = false
    @State private var task: Task<Void, Error>?
    @State private var effectsTask: Task<Void, Never>?
    var previewRecoveryWords: [String] = []

    private var store: PresentationRegisterStore { model.registerStore }
    private var words: [String] { recoveryWords.isEmpty ? previewRecoveryWords : recoveryWords }

    var body: some View {
        VStack(spacing: 0) {
            HStack {
                Button("Back") { model.screen = "login" }
                    .buttonStyle(.plain)
                    .foregroundColor(DarkZen.textSecondary)
                Spacer()
            }
            .padding(.horizontal, 24)
            .padding(.top, 12)
            DarkZenAuthShell(title: "Create account") {
            VStack(spacing: 12) {
                if words.isEmpty {
                    form
                } else {
                    recovery
                }
            }
        }
        }
        .onDisappear {
            forget()
            store.close()
            effectsTask?.cancel()
        }
        .onAppear { watchEffects() }
        // The vault also unlocks during registration, so navigation must wait for the
        // confirmation effect (US-03): the words are shown once before the vault opens.
    }

    private var form: some View {
        VStack(spacing: 12) {
            TextField("Email", text: $email)
                .textFieldStyle(DarkZenTextFieldStyle())
            SecureField("Master password", text: $password)
                .textFieldStyle(DarkZenTextFieldStyle())
            Text("At least 12 characters").font(.caption)
            if let s = store.state.value.strength ?? store.state.value.passwordStrength {
                Text("Strength: \(s.level)/4").font(.caption).foregroundColor(DarkZen.textSecondary)
                if !s.warnings.isEmpty {
                    Text(s.warnings.joined(separator: ", ")).font(.caption).foregroundColor(DarkZen.warning)
                }
            }
            TextField("Device name", text: $deviceName)
                .textFieldStyle(DarkZenTextFieldStyle())
            if store.state.value.error != nil {
                Text("Registration failed")
                    .foregroundColor(DarkZen.danger)
            }
            if store.state.value.isSubmitting {
                ProgressView()
                    .tint(DarkZen.accent)
            } else {
                Button("Create account") { submit() }
                    .buttonStyle(DarkZenPrimaryButtonStyle(cornerRadius: 999))
                #if DEBUG
                Button("Dev: quick account") { quickAccount() }
                    .buttonStyle(.plain)
                    .foregroundColor(DarkZen.textSecondary)
                #endif
            }
        }
        // US-01: the warning must appear while typing, as on Android, not after submit.
        .onChange(of: email) { _, value in
            Task { try? await store.dispatch(intent: PresentationRegisterIntentEmailChanged(value: value)) }
        }
        .onChange(of: password) { _, value in
            Task { try? await store.dispatch(intent: PresentationRegisterIntentPasswordChanged(value: value)) }
        }
    }

    private var recovery: some View {
        VStack(spacing: 12) {
            Text("Your recovery key")
                .font(.title3)
                .foregroundColor(DarkZen.textSecondary)
            VStack(alignment: .leading, spacing: 8) {
                Text("Write these 12 words down. Without them a forgotten password cannot be restored.")
                    .font(.caption)
                    .foregroundColor(DarkZen.textSecondary)
                ForEach(Array(words.enumerated()), id: \.offset) { index, word in
                    HStack {
                        Text("\(index + 1).")
                            .font(.subheadline)
                            .foregroundColor(DarkZen.textPrimary)
                        Text(word)
                            .font(.subheadline)
                            .foregroundColor(DarkZen.textPrimary)
                    }
                }
            }
            .padding(DarkZen.cardRadius)
            .background(DarkZen.panel)
            .overlay(
                RoundedRectangle(cornerRadius: DarkZen.cardRadius)
                    .stroke(DarkZen.divider, lineWidth: 1)
            )
            .frame(maxWidth: .infinity, alignment: .center)

            if !words.isEmpty {
                TextField("Type the 12 words back", text: $confirmation)
                    .textFieldStyle(DarkZenTextFieldStyle())
                if store.state.value.error != nil {
                    Text("The words do not match")
                        .foregroundColor(DarkZen.danger)
                }
                Button("I saved them") { confirm() }
                    .buttonStyle(DarkZenPrimaryButtonStyle(cornerRadius: 999))
            }
        }
    }

    private func submit(emailOverride: String? = nil, passwordOverride: String? = nil) {
        task?.cancel()
        task = Task {
            do {
                try await store.dispatch(intent: PresentationRegisterIntentEmailChanged(value: emailOverride ?? email))
                try await store.dispatch(intent: PresentationRegisterIntentPasswordChanged(value: passwordOverride ?? password))
                try await store.dispatch(intent: PresentationRegisterIntentDeviceNameChanged(value: deviceName))
                try await store.dispatch(intent: PresentationRegisterIntentSubmit())
            } catch {
                print("register failed: \(error)")
            }
        }
    }

#if DEBUG
    /// Dev mode: throwaway credentials. Lives in Swift, not the shared module: this file is
    /// compiled out of a release build, so no credential-minting code ships in one.
    private func devCredentials() -> (email: String, password: String) {
        let email = "dev-\(UUID().uuidString.prefix(8))@dev.local"
        let password = String((0..<20).map { _ in characters.randomElement()! })
        return (email, password)
    }

    private let characters = Array("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*")

    /// Dev mode: throwaway credentials, then the same submit a manual run performs.
    private func quickAccount() {
        let credentials = devCredentials()
        email = credentials.email
        password = credentials.password
        autoConfirmKey = true
        // Pass the credentials explicitly so submit() never depends on when SwiftUI
        // publishes the @State writes.
        submit(emailOverride: credentials.email, passwordOverride: credentials.password)
    }
#endif

    private func confirm() {
        task?.cancel()
        task = Task {
            try await store.dispatch(intent: PresentationRegisterIntentConfirmationChanged(value: confirmation))
            try await store.dispatch(intent: PresentationRegisterIntentConfirmRecoveryWords())
        }
    }

    private func watchEffects() {
        effectsTask?.cancel()
        effectsTask = Task {
            for await effect in store.effects {
                if let ready = effect as? PresentationRegisterEffectRecoveryKeyReady {
                    recoveryWords = ready.words
                    if autoConfirmKey {
                        confirmation = ready.words.joined(separator: " ")
                        autoConfirmKey = false
                    }
                } else if effect is PresentationRegisterEffectRegistered {
                    forget()
                    store.close()
                    model.screen = "vault"
                    Task { await model.sync() }
                }
            }
        }
    }

    private func forget() {
        recoveryWords = []
        confirmation = ""
        password = ""
    }
}

/// Restoring access with the recovery key and a new master password (US-03).
struct RecoveryView: View {
    @ObservedObject var model: AppModel
    @State private var email: String = ""
    @State private var words: String = ""
    @State private var password: String = ""
    @State private var deviceName: String = UIDevice.current.name
    @State private var task: Task<Void, Error>?
    @State private var effectsTask: Task<Void, Never>?

    private var store: PresentationRecoveryStore { model.recoveryStore }

    var body: some View {
        VStack(spacing: 0) {
            HStack {
                Button("Back") { model.screen = "login" }
                    .buttonStyle(.plain)
                    .foregroundColor(DarkZen.textSecondary)
                Spacer()
            }
            .padding(.horizontal, 24)
            .padding(.top, 12)
            DarkZenAuthShell(title: "Recover access") {
            VStack(spacing: 12) {
                TextField("Email", text: $email)
                    .textFieldStyle(DarkZenTextFieldStyle())
                TextField("Recovery key (12 words)", text: $words)
                    .textFieldStyle(DarkZenTextFieldStyle())
                SecureField("New master password", text: $password)
                    .textFieldStyle(DarkZenTextFieldStyle())
                if let s = store.state.value.strength ?? store.state.value.passwordStrength {
                    Text("Strength: \(s.level)/4").font(.caption).foregroundColor(DarkZen.textSecondary)
                    if !s.warnings.isEmpty {
                        Text(s.warnings.joined(separator: ", ")).font(.caption).foregroundColor(DarkZen.warning)
                    }
                }
                TextField("Device name", text: $deviceName)
                    .textFieldStyle(DarkZenTextFieldStyle())
                if store.state.value.error != nil {
                    Text("Recovery failed")
                        .foregroundColor(DarkZen.danger)
                }
                if store.state.value.isSubmitting {
                    ProgressView()
                        .tint(DarkZen.accent)
                } else {
                    Button("Restore access") { submit() }
                        .buttonStyle(DarkZenPrimaryButtonStyle(cornerRadius: 999))
                }
            }
        }
        .onChange(of: password) { _, value in
            Task { try? await store.dispatch(intent: PresentationRecoveryIntentNewPasswordChanged(value: value)) }
        }
        .onChange(of: email) { _, value in
            Task { try? await store.dispatch(intent: PresentationRecoveryIntentEmailChanged(value: value)) }
        }
        }
        .onAppear { watchEffects() }
        .onDisappear {
            words = ""
            password = ""
            store.close()
            effectsTask?.cancel()
        }
    }

    private func submit() {
        task?.cancel()
        task = Task {
            try await store.dispatch(intent: PresentationRecoveryIntentEmailChanged(value: email))
            try await store.dispatch(intent: PresentationRecoveryIntentRecoveryWordsChanged(
                words: words.split(separator: " ").map { String($0) }.filter { !$0.isEmpty }
            ))
            try await store.dispatch(intent: PresentationRecoveryIntentNewPasswordChanged(value: password))
            try await store.dispatch(intent: PresentationRecoveryIntentDeviceNameChanged(value: deviceName))
            try await store.dispatch(intent: PresentationRecoveryIntentSubmit())
        }
    }

    private func watchEffects() {
        effectsTask?.cancel()
        effectsTask = Task {
            for await _ in store.effects {
                words = ""
                password = ""
                model.screen = "vault"
            }
        }
    }
}

/// The devices of the account (US-10).
struct DevicesView: View {
    @ObservedObject var model: AppModel
    @State private var revoking: String?
    var previewDevices: [DomainDeviceInfo]? = nil

    private var store: PresentationDevicesStore { model.devicesStore }
    private var devices: [DomainDeviceInfo] { previewDevices ?? store.state.value.devices }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 8) {
                Text("Devices")
                    .font(.body)
                    .bold()
                    .foregroundColor(DarkZen.textPrimary)
 
                if store.state.value.isLoading {
                    VStack(alignment: .center, spacing: 4) {
                        ProgressView()
                            .progressViewStyle(.circular)
                            .tint(DarkZen.accent)
                    }
                    .background(DarkZen.card)
                    .cornerRadius(DarkZen.cardRadius)
                    .padding(20)
                }

                ForEach(devices, id: \.id) { device in
                    VStack(alignment: .leading, spacing: 4) {
                        Text(device.name)
                            .font(.subheadline)
                            .foregroundColor(DarkZen.textPrimary)
                        HStack {
                            Text(device.platform).font(.caption)
                            if device.current {
                                Text("This device").font(.caption)
                            }
                            Spacer()
                            if !device.current {
                                Button("Revoke") { revoking = device.id }
                                    .foregroundColor(DarkZen.danger)
                            }
                        }
                        .font(.caption)
                        .foregroundColor(DarkZen.textSecondary)
                    }
                    .padding(.vertical, 8)
                    .padding(.horizontal, 20)
                    .background(DarkZen.card)
                    .cornerRadius(DarkZen.cardRadius)
                }

                if let error = store.state.value.error {
                    VStack {
                        Text("Could not load the devices. \(describe(error))")
                            .foregroundColor(DarkZen.danger)
                    }
                    .background(DarkZen.card)
                    .cornerRadius(DarkZen.cardRadius)
                    .padding(.horizontal, 20)
                    .padding(.vertical, 4)
                }
            }
            .padding(.horizontal, 20)
        }
        .alert("Revoke this device?", isPresented: Binding(
            get: { revoking != nil },
            set: { if !$0 { revoking = nil } },
        )) {
            Button("Revoke", role: .destructive) {
                if let id = revoking {
                    Task { try await store.dispatch(intent: PresentationDevicesIntentRevoke(deviceId: id)) }
                }
                revoking = nil
            }
            Button("Cancel", role: .cancel) { revoking = nil }
        } message: {
            Text("Its tokens stop working right away.")
        }
        .onAppear {
            guard previewDevices == nil else { return }
            Task {
                do {
                    try await store.dispatch(intent: PresentationDevicesIntentLoad())
                } catch {
                    print("devices load failed: \(error)")
                }
            }
        }
    }
}

/// Auto-lock timeout (US-08), biometric unlock (US-07) and account deletion (US-11).
struct SettingsView: View {
    @ObservedObject var model: AppModel
    @State private var deletionPassword: String = ""
    @State private var showDeleteForm = false
    @State private var task: Task<Void, Error>?
    var previewPolicy: DomainAutoLockPolicy? = nil
    var previewBiometricsEnabled: Bool? = nil
    var previewBiometricsAvailable: Bool? = nil

    private var store: PresentationSettingsStore { model.settingsStore }
    private var state: PresentationSettingsState { store.state.value }
    private var policy: DomainAutoLockPolicy { previewPolicy ?? state.policy }
    private var biometricsEnabled: Bool { previewBiometricsEnabled ?? state.biometricsEnabled }
    private var biometricsAvailable: Bool { previewBiometricsAvailable ?? state.biometricsAvailable }

    var body: some View {
        ScrollView {
            VStack(spacing: 20) {
                Button {
                    Task {
                        try await model.sessionStore.dispatch(intent: PresentationSessionIntentLock())
                        model.screen = "unlock"
                    }
                } label: {
                    HStack {
                        Text("Lock now")
                            .font(.body)
                            .foregroundColor(DarkZen.textPrimary)
                        Spacer()
                        Image(systemName: "lock.fill")
                            .foregroundColor(DarkZen.accent)
                    }
                }
                .padding(20)
                .background(DarkZen.panel)
                .cornerRadius(DarkZen.panelRadius)

                // Auto-lock panel
                VStack(alignment: .leading, spacing: 8) {
                    Text("Auto-lock")
                        .font(.body)
                        .bold()
                        .foregroundColor(DarkZen.textPrimary)
                    ForEach(Array(DomainAutoLockPolicy.companion.ALL.enumerated()), id: \.offset) { _, option in
                        Button {
                            Task { try await store.dispatch(intent: PresentationSettingsIntentPolicyChanged(policy: option)) }
                        } label: {
                            HStack {
                                Text(label(for: option))
                                    .font(.subheadline)
                                    .foregroundColor(DarkZen.textPrimary)
                                Spacer()
                                if policy == option {
                                    Image(systemName: "checkmark")
                                        .foregroundColor(DarkZen.accent)
                                }
                            }
                        }
                    }
                }
                .padding(20)
                .background(DarkZen.panel)
                .cornerRadius(DarkZen.panelRadius)

                // Biometric unlock panel
                VStack(alignment: .leading, spacing: 8) {
                    Text("Biometric unlock")
                        .font(.body)
                        .bold()
                        .foregroundColor(DarkZen.textPrimary)
                    Toggle("Unlock with biometrics", isOn: Binding(
                        get: { biometricsEnabled },
                        set: { enabled in
                            Task { try await store.dispatch(intent: PresentationSettingsIntentBiometricsToggled(enabled: enabled)) }
                        },
                    ))
                    .toggleStyle(SwitchToggleStyle(tint: DarkZen.accent))
                    .disabled(!biometricsAvailable)
                    if !biometricsAvailable {
                        Text("Not available on this device").font(.caption).foregroundColor(DarkZen.textSecondary)
                    }
                }
                .padding(20)
                .background(DarkZen.panel)
                .cornerRadius(DarkZen.panelRadius)

                // Delete account panel
                VStack(alignment: .leading, spacing: 8) {
                    Text("Delete account")
                        .font(.body)
                        .bold()
                        .foregroundColor(DarkZen.textPrimary)
                    Text("The account and every record are erased. This cannot be undone.")
                        .font(.caption)
                        .foregroundColor(DarkZen.textSecondary)
                    if showDeleteForm {
                        SecureField("Master password", text: $deletionPassword)
                            .textFieldStyle(DarkZenTextFieldStyle())
                        if state.error != nil {
                            Text("Something went wrong").foregroundColor(DarkZen.danger)
                        }
                        Button("Delete forever", role: .destructive) { deleteAccount() }
                            .foregroundColor(DarkZen.danger)
                            .disabled(deletionPassword.isEmpty)
                            .opacity(deletionPassword.isEmpty ? 0.4 : 1)
                    } else {
                        Button("Delete account", role: .destructive) { showDeleteForm = true }
                            .foregroundColor(DarkZen.danger)
                    }
                }
                .padding(20)
                .background(DarkZen.panel)
                .cornerRadius(DarkZen.panelRadius)
            }
            .padding(.horizontal, 20)
        }
        .onAppear {
            Task { try await store.dispatch(intent: PresentationSettingsIntentLoad()) }
            watchEffects()
        }
        .onDisappear {
            task?.cancel()
            forget()
        }
    }

    private func deleteAccount() {
        let password = deletionPassword
        forget()
        Task {
            try await store.dispatch(intent: PresentationSettingsIntentDeletionPasswordChanged(value: password))
            try await store.dispatch(intent: PresentationSettingsIntentDeleteAccount())
        }
    }

    private func forget() {
        deletionPassword = ""
        showDeleteForm = false
    }

    private func watchEffects() {
        task?.cancel()
        task = Task {
            for await effect in store.effects {
                if effect is PresentationSettingsEffectAccountDeleted {
                    forget()
                    model.screen = "login"
                }
            }
        }
    }

    private func label(for policy: DomainAutoLockPolicy) -> String {        switch policy.timeoutMillis {
        case DomainAutoLockPolicy.companion.IMMEDIATE_MILLIS: return "Immediately"
        case DomainAutoLockPolicy.companion.ONE_MINUTE_MILLIS: return "After 1 minute"
        case DomainAutoLockPolicy.companion.FIVE_MINUTES_MILLIS: return "After 5 minutes"
        case DomainAutoLockPolicy.companion.FIFTEEN_MINUTES_MILLIS: return "After 15 minutes"
        default: return "After \(policy.timeoutMillis / 1000) seconds"
        }
    }
}

/// A Kotlin error as text the user can read: the SDK prints `AppErrorInvalidCredentials`.
private func describe(_ error: Any) -> String {
    String(describing: error).replacingOccurrences(of: "AppError", with: "")
}

// MARK: - Previews

#Preview("Register") {
    previewShell(ContentView(model: AppModel(startScreen: "register")))
}

#Preview("Register · recovery key") {
    previewShell(RegisterView(
        model: AppModel(startScreen: "register"),
        previewRecoveryWords: ["orbit", "lunar", "cedar", "violet", "anchor", "quartz",
                               "meadow", "silent", "harbor", "copper", "willow", "ember"]
    ))
}

#Preview("Recovery") {
    previewShell(ContentView(model: AppModel(startScreen: "recovery")))
}

#Preview("Devices") {
    previewShell(DevicesView(
        model: AppModel(startScreen: "devices"),
        previewDevices: [
            DomainDeviceInfo(id: "1", name: "iPhone 15 Pro", platform: "iOS 18.0", lastSeen: "2026-11-16T10:00:00Z", current: true),
            DomainDeviceInfo(id: "2", name: "Pixel 8", platform: "Android 15", lastSeen: "2026-11-14T08:30:00Z", current: false),
        ]
    ))
}

#Preview("Settings") {
    previewShell(SettingsView(
        model: AppModel(startScreen: "settings"),
        previewPolicy: DomainAutoLockPolicy.companion.FIVE_MINUTES,
        previewBiometricsEnabled: true,
        previewBiometricsAvailable: true
    ))
}
