# Dev mode: quick account (skip the registration typing)

Date: 2026-11-28
Status: proposed
Owner: Nazar Vesnych

## Intent and the why

Manual testing and E2E run on a device need a disposable account over and over.
Today every run means typing an email, a 12+ character master password and a device
name, then typing the 12 recovery words back. That is slow and it is also what made
the device tests flaky: repeated registrations for the same address hit
`409 EmailAlreadyRegistered` and then `429` rate limiting on the server.

The goal is to reach the vault in one tap **without weakening anything**: the real
`Register` use case still runs, the real Argon2 parameters still derive the vault
key, a real account is created on the server, and a real recovery key is issued.

## Goals

- One tap on the Sign in screen creates a fresh account and lands in the vault.
- Debug builds only. The entry point must not exist in a release binary.
- The real verification of the recovery words still runs.
- No new dependency, no crypto change, no change to `shared/domain`,
  `shared/application` or `shared/data`.

## Non-goals

- Skipping the crypto: no vault is opened without a derived key.
- Storing any master password, even in debug builds (AGENTS.md forbids it).
- Changing the threat model or any ADR.

## Anti-goals (a failure even if it works)

- The button, or any of its code, reachable in a release build.
- A dev account that leaves real data on the shared local server.
- Any test or fixture that contains a fixed master password.

## Constraints

- `AGENTS.md`: master password and recovery key must never be logged, printed or
  serialized. The generated password lives only in the `RegisterStore` draft while
  the screen is open, exactly as a typed one does.
- `VaultSession` only unlocks through a derived key; there is no bypass path and
  this design does not add one.
- Consistently with `AGENTS.md`, the change touches only the platform UI layers.

## Approaches considered

| Approach | What it is | Trade-off |
|---|---|---|
| **A (chosen)** | One tap generates a random email + password and dispatches the existing `RegisterStore` intents; the real flow runs. | Costs the same 2-4 s Argon2 and one server request as typing. Nothing is weakened. |
| B | Jump straight into an empty vault with a locally generated key. | Local-only vault: sync cannot work (no account), data dies on reinstall. It is a demo mode, and it contradicts ADR-005 (all writes go through `/sync/push`). |
| C | Auto sign-in to a fixed dev account whose password is remembered. | Requires storing a master password, which `AGENTS.md` forbids. |

## The design

### 1. A pure generator, in `shared/presentation`

```kotlin
data class DevCredentials(val email: String, val password: String)

object DevAccount {
    /** A unique email and a password that satisfies `MasterPassword.of`. */
    fun credentials(): DevCredentials
}
```

`DevCredentials` is a data class, not a `Pair`: `Pair<String, String>` bridges to Swift
as optional `NSString`s, which forces a nil dance at the call site.

- Email: `dev-<4 random bytes as hex>@dev.local` — unique per run, so no `409` and no `429`.
- Password: 20 characters from `A-Za-z0-9!@#$%^&*`, uniformly random, seeded by `Random.Default`.
- The object carries no state and stores nothing; the password is a return value
  that the caller hands straight to the same `PasswordChanged` intent a typed
  password uses.
- Tested once in `shared/presentation/src/commonTest` (jvmTest): length, charset,
  uniqueness of two consecutive calls, and that it clears `MasterPassword.of`.

The object itself is always compiled in; only the button is debug-only. It is
referenced by release code as little as a string resource nobody reads, and it is
small enough that this is cheaper than duplicating it in both platforms.

### 2. The entry point, debug only

Both platforms put the button on the **Create account** screen, not on Sign in:
`RegisterScreen` keeps the password in a local `var password`, so filling it from
another screen would leave a visibly empty field whose value is actually set.

Android (`RegisterScreen.kt`): `DarkZenSecondaryButton` labelled `Dev: quick
account`, inside `if (BuildConfig.DEBUG)`, above the Email field.
iOS (`AccountViews.swift`, `RegisterView`): an equivalent `Button` inside `#if DEBUG`.

Android sets the local `password` and dispatches; iOS reuses `submit()` as is:

```
password = credentials.password
EmailChanged(credentials.email)
PasswordChanged(credentials.password)
DeviceNameChanged(existing device name)
Submit
```

Device name reuses the value already in the field — no extra generation.

### 3. The recovery words step stays real

`RegisterScreen` / `RegisterView` already keep the 12 words in their own state, and the
confirmation is verified against them (`RegisterStore.confirmRecoveryWords` compares the
typed words to the issued ones). The dev path only auto-types that list into the existing
confirmation field through a one-shot `autoConfirmKey` flag, so the real comparison still
runs and the user still confirms with the visible button. Nothing in the store changes,
and nothing is skipped in a release build.

### 4. Keeping the Kotlin object reachable from iOS

`LockrunaIos.devCredentials()` is the only reason iOS sees `DevAccount`. Kotlin/Native
links a framework with unused-declaration elimination, so an object referenced by nobody
in the framework's own code is dropped from the binary and the `.swiftmodule` even though
it exists in the dependency klib. The wrapper both exposes the call and keeps the
declaration reachable; its KDoc says so.

## What is left to the builder

Nothing beyond the plan: the design above is the plan.