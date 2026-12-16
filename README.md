# PHANTOM

Native Android call-screening and call-management application.

Native Android project targeting the Infinix Smart 8 (Android 13). Current scaffold supports dual-SIM discovery and GitHub Releases update checks. It does not yet block calls.

## Safety and platform limits

An ordinary third-party Android app cannot universally activate carrier-side incoming-call barring or prevent circuit-switched fallback (CSFB). PHANTOM must not label a SIM protected until carrier-side barring has been activated and independently verified. MTN, Airtel, Glo and 9mobile require separate tests. Do not force LTE-only as a substitute for verified call barring.

## Build

Open in Android Studio with JDK 17. Uses Android Gradle Plugin 8.7.3, Kotlin 2.0.21 and compile SDK 35.

Pushes to `main` produce test APK artifacts. These use the runner's debug signing identity and are for clean-install testing only; they are not safe upgrade packages.

## Permanent release signing (required before public releases)

Create one private Android release keystore and keep it backed up securely. Never commit it to this repository. Configure these GitHub Actions repository secrets:

- `PHANTOM_KEYSTORE_BASE64`: the keystore file encoded as one base64 string.
- `PHANTOM_KEYSTORE_PASSWORD`: keystore password.
- `PHANTOM_KEY_ALIAS`: signing key alias.
- `PHANTOM_KEY_PASSWORD`: signing key password.

The workflow refuses to publish a tagged release unless all four secrets are configured. Keep the same keystore and credentials for every future version; losing or changing the signing key prevents Android from installing in-app updates over the existing app.

After configuring the secrets, push a version tag such as `v0.1.1`. The workflow builds a signed APK, attaches `app-release.apk` to a GitHub Release, and the in-app updater can offer it to users. Android still requires user approval for package installation.

## Current status

- Implemented: native app shell, active SIM discovery, GitHub release update check and package-installer handoff.
- Not implemented: carrier call barring, independent per-SIM protection, reliable LTE/VoLTE/CSFB monitoring, and validated gameplay mode.
- Not device-tested: updater installation, dual-SIM behavior, and network continuity on the Infinix Smart 8.

## Roadmap

1. Validate SIM discovery, operator, VoLTE and LTE state on the Infinix Smart 8.
2. Establish carrier-supported incoming-call barring per subscription.
3. Implement activation, verification and rollback only where supported.
4. Measure LTE registration, data continuity, latency and packet loss during call attempts.
5. Expand compatibility using real carrier/device test results.


## App icon

The adaptive Android launcher icon uses the PHANTOM black-and-crimson artwork, cropped to emphasize the hooded figure, stop-hand gesture and blocked-phone symbol.


## Version 2.0

PHANTOM 2.0 release build includes the updated launcher artwork and current Ghost Mode implementation.


## Version 2.1

Improves Ghost Mode call screening by requesting Android Contacts permission so saved contacts can also be screened. Android may still withhold calls with restricted or unavailable caller-number presentation from third-party call-screening apps.

## Version 2.2 release note

Adds an in-app version panel showing the installed version and the latest published version, with a manual update check and install prompt. Refreshes the setup screen with clearer Android call-screening permission guidance. This remains a setup preview: incoming-call rejection is not yet enabled through the app interface and must not be treated as active protection.

PHANTOM 2.2 release build includes the installed/latest version panel and manual update check.

PHANTOM 2.2 signed release workflow corrected and ready.


PHANTOM 2.5 includes persistent Ghost Mode setup state so confirmed forwarding and granted DND access are reused instead of repeating setup. [release 2.5]


PHANTOM 2.5 also separates call-forwarding setup and Do Not Disturb access into independent steps. Ghost Mode remains disabled until both are complete. [release 2.5]


PHANTOM 2.6 release: versioned build and GitHub Release publishing workflow updated to publish the signed APK as v2.6. [release 2.6]


PHANTOM 2.7: setup completion now requires a fresh carrier forwarding-status verification for each configured SIM; old assumed forwarding/skip flags are cleared on upgrade. Do Not Disturb completion is based on Android's live notification-policy access state. [release 2.7]


PHANTOM 2.8: Ghost Mode unlocks after call forwarding is verified and Android call-screening access is granted. Do Not Disturb is optional and no longer blocks activation. If DND access is available, PHANTOM can still use it to suppress notification pop-ups. [release 2.8]


PHANTOM 2.9: Adds a visible in-app APK download progress bar with percentage and downloaded/total size during updates. [release 2.9]


## Version 3.0 development

The 3.0 interface is being reorganized into five pages: Home, Call Forwarding, DND & Notifications, Update Center, and Settings. The Home page centres on a large Ghost Mode control. The interface uses concise operational language and a dark crimson circuit background with animated light pulses. Animation is disabled when Android battery saver or system animation settings require it.

PHANTOM 3.0 introduces the multi-page interface, a prominent Ghost Mode control, and an animated crimson circuit background. The Android APK is built and signed by the release workflow. Device-specific behaviour should still be validated on the target handset after installation.


## Version 3.1 release

PHANTOM 3.1 adds a dedicated DND on/off control that changes Android's actual Do Not Disturb filter, a Network page for SIM/operator, Wi-Fi and connection-speed information with live refresh, and Call Screening role access controls in Settings. The Updates panel is now part of Settings and retains APK download progress and installation handoff. Network fields depend on Android permissions, carrier exposure and device support; unavailable values are shown as unavailable. Validate DND restoration, call-screening role changes, dual-SIM reporting and network readings on the target phone before relying on them.
