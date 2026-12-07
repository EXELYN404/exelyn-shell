# Exelyn Shell

Exelyn Shell is a lightweight Android terminal emulator built from the source of the
open-source Android terminal emulator project, fully rebranded and tuned for devices
with 2 GB of RAM.

- Package name: `com.exelyn.shell`
- Minimum Android version: 5.0 (API 21)
- Supported ABIs: `armeabi-v7a`, `arm64-v8a`
- Default terminal theme: pure black background (`#000000`) with white text (`#FFFFFF`)
- Scrollback buffer: 1000 rows
- Bell: silent, no vibration
- Release builds: code shrinking and resource shrinking enabled

## Building

The app embeds a bootstrap archive per ABI. The archives are not stored in this
repository, so either place `bootstrap-aarch64.zip` and `bootstrap-arm.zip` inside
`exelyn-shell/src/main/cpp/` or point `EXELYN_BOOTSTRAP_BASE_URL` at the release
base URL that hosts them.

```bash
EXELYN_BOOTSTRAP_BASE_URL="https://example.com/releases/download" ./gradlew assembleDebug
```

The APK is written to `exelyn-shell/build/outputs/apk/debug/`.

## Continuous integration

`.github/workflows/build-apk.yml` builds the debug APK on every push and publishes it
as the `Exelyn-Shell-APK` workflow artifact. It reads the bootstrap base URL from the
repository variable `EXELYN_BOOTSTRAP_BASE_URL`; set that variable before running the
workflow.

## License

Released under GPLv3 only. See [LICENSE.md](LICENSE.md).
