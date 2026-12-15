# PHANTOM

**Stay connected. Stay unreachable.**

Native Android project targeting the Infinix Smart 8 (Android 13) with independent dual-SIM discovery, truthful carrier-blocking status, LTE monitoring roadmap, and GitHub Releases auto-updates.

## Important limitation
An ordinary third-party Android app cannot guarantee carrier-side incoming-call blocking or prevent CSFB on every carrier. This scaffold does not claim to block calls yet. A SIM is only protected after carrier-side barring is implemented and verified. MTN, Airtel, Glo and 9mobile require separate testing.

## Build
Open in Android Studio with JDK 17. Uses Android Gradle Plugin 8.7.3, Kotlin 2.0.21 and compile SDK 35.

## Automatic updates
The app checks this repository's GitHub Releases endpoint. A newer release containing `app-release.apk` is offered for installation through Android's package installer; the user must authorize installs from PHANTOM. Push a tag such as `v0.1.1` to trigger a build and GitHub Release. The initial test build uses debug signing; configure a permanent private release keystore before public distribution and keep the signing identity stable.

## Roadmap
1. Validate SIM discovery, operator, VoLTE and LTE state on the Infinix Smart 8.
2. Investigate carrier-supported incoming-call barring per subscription.
3. Implement activation, verification and rollback only where supported.
4. Measure LTE registration, data continuity, latency and packet loss during call attempts.
5. Expand compatibility using real carrier/device test results.
