# AutoPrefix

[日本語](README.md)

An Android app that adds a call-service prefix (digits placed before the phone number) to calls placed from the standard phone app. On each call it shows a dialog, and you tap the prefix to use.

> **Status: pre-release (preparing 0.1.0).** It has mainly been verified on the developer's own device. It is not guaranteed to work on other devices (see [Verified devices](docs/device-compatibility.md)). The app is designed for Japanese phone numbers.
>
> **Not verified:** I have not checked a call-service statement to confirm that the carrier handled the added prefix as intended. I have verified that the app rewrites the number and places the call.
>
> **Not verified:** I have not done long-term daily use (4 weeks). Behavior after an OS update, and with non-standard calling accounts (SIP, VoIP, etc.), is also unverified.

## What it does

- When you dial a number in the standard phone app, AutoPrefix shows a "Choose a prefix" dialog on top of the phone app.
- It places the call with the chosen prefix in front of the number. If you choose "No prefix", the call goes through unchanged.
- Prefixes are kept in a list (display name, number, on/off, order). 184 and 186 can be added from the add screen. Anything else is registered with "Enter a number yourself". The app does not recommend any carrier or call service.
- The app is available in Japanese and English.

### How it works

It uses Android's `CallRedirectionService`. Just before a call is placed, the system hands the number to the app. The app answers with one of: rewrite the number (`redirectCall()`), place the call unchanged (`placeCallUnmodified()`), or cancel it (`cancelCall()`). The call log keeps the number as originally dialed.

### What it can and cannot do

| Can | Cannot |
| --- | --- |
| Add the chosen prefix to calls to Japanese landlines and mobile numbers (070, 080, 090) | Add a prefix to emergency numbers (110, 118, 119), toll-free numbers (0120, 0800), special numbers such as 0570, or international numbers |
| Leave calls that already start with 184 or 186 unchanged | Read or rewrite the call log |
| Place calls without any prefix when the switch is off | Add a prefix while connected to a network outside Japan |
| Leave numbers it cannot classify unchanged | Check or advise on your call-service contract, rates or discounts |

The decision rules are in [docs/call-rules.md](docs/call-rules.md) (written in Japanese).

In these cases the app shows no dialog and places the call without a prefix:

- The device is locked.
- The call was started by voice (`allowInteractiveResponse=false`).
- A screen reader such as TalkBack is on.
- You did not choose within about 3.5 seconds (the system's response limit is under 5 seconds).

## Required role (no permissions)

The app declares no `uses-permission` at all and never connects to the network. All it needs is Android's call redirection role. Use "Start setup" in the first-run guide and pick "AutoPrefix" on the system screen.

- Only one app can hold the role at a time. If another app already has it, it is replaced.
- If the system screen does not appear, open the device settings, go to "Default apps", and choose this app for call redirection.
- Without the role, calls are placed without a prefix.

## Installation

The app is not on Google Play yet. Either build it yourself, or install the signed pre-release APK from GitHub Releases.

- Supported: Android 10 (API 29) or later.
- A checksum is attached to each APK. Verify it before installing.

## Usage

1. Open the app and follow the first-run guide to set it as the call redirection app.
2. Register prefixes. 184 and 186 are on the add screen. For anything else use "Enter a number yourself" (digits only, 3 or more).
3. Turn on "Show dialog when calling" on the main screen.
4. Place a call from the standard phone app and tap the prefix, or "No prefix", in the dialog.

When "Show dialog when calling" is off, calls are placed without a prefix. There is no mode that adds one automatically.

## Privacy

- The app does not read the call log. It does not send phone numbers over the network (it does not use the network at all).
- Settings and the diagnostic log stay on the device. Automatic backup and device-to-device transfer are disabled.
- The diagnostic log is off by default. When on, numbers are stored with everything except the last 4 digits masked.

See [docs/privacy.md](docs/privacy.md) for details.

## Disclaimer

- There is no warranty (see [LICENSE](LICENSE)). Call charges are your own responsibility. Check each call service's terms to see whether a prefix qualifies for any discount. This app is not affiliated with any call service.
- The app never adds a prefix to emergency numbers (110, 118, 119). Do not call emergency numbers to test it.
- It may not work on some devices or phone apps.

## Building

You need:

- JDK 25 (`toolchainVersion` in `gradle/gradle-daemon-jvm.properties`). Gradle downloads it if missing.
- The Android SDK (compileSdk 37). Open the project in Android Studio, or set `ANDROID_HOME`.

```sh
git clone https://github.com/greendrop/auto-prefix-android.git
cd auto-prefix-android
./gradlew testDebugUnitTest   # unit tests
./gradlew lintDebug           # lint
./gradlew assembleDebug       # debug APK (app/build/outputs/apk/debug/)
```

To contribute, read [CONTRIBUTING.md](CONTRIBUTING.md). Report vulnerabilities as described in [SECURITY.md](SECURITY.md).

## Documents

Most documents under `docs/` are written in Japanese.

- [Call rules](docs/call-rules.md)
- [Summary of design decisions](docs/decisions.md)
- [Privacy](docs/privacy.md)
- [Release procedure (Japanese)](docs/release.md)
- [Verified devices](docs/device-compatibility.md)
- [Design system](docs/design-system/README.md)

## License

[Apache License 2.0](LICENSE). Licenses of the libraries in use are shown in the app under Settings → Open-source licenses.
