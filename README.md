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

The app embeds a bootstrap archive per ABI. The archives are published as assets of
the `bootstrap-v2` release, not committed to git. Place `bootstrap-aarch64.zip` and
`bootstrap-arm.zip` inside `exelyn-shell/src/main/cpp/`, or point
`EXELYN_BOOTSTRAP_BASE_URL` at the release base URL that hosts them.

```bash
EXELYN_BOOTSTRAP_BASE_URL="https://github.com/EXELYN404/exelyn-shell/releases/download/bootstrap-v2" ./gradlew assembleDebug
```

The APK is written to `exelyn-shell/build/outputs/apk/debug/`.

## How the bundled userland runs at the new package path

The prebuilt userland archives were compiled for a different application prefix. The
`bootstrap-v2` assets re-point every embedded absolute path to
`/data/data/com.exelyn.shell` with length-preserving byte patches, and the installer
creates two stable aliases in the app data directory:

- `usr` -> `files/usr`
- `home` -> `files/home`

The app also hosts its `am` socket at `/data/data/com.exelyn.shell/files/am.sock`, so
the bundled `termux-am` client connects to it. The MOTD and the login hook are rebranded.

### Package manager limitation

`apt` still points at the upstream package repository. Packages installed from it were
built for the old prefix, so their binaries do not run until their embedded paths are
re-pointed. Everything shipped inside the APK (shell, coreutils, apt, dpkg) works out
of the box.

## Continuous integration

`.github/workflows/build-apk.yml` builds the debug APK on every push and publishes it
as the `Exelyn-Shell-APK` workflow artifact. The build downloads the two bootstrap
archives from the repository's `bootstrap-v2` release; override the download base URL
with the repository variable `EXELYN_BOOTSTRAP_BASE_URL` if you mirror them elsewhere.

## License

Released under GPLv3 only. See [LICENSE.md](LICENSE.md).
