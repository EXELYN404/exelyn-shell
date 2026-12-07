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
the `bootstrap-v5` release, not committed to git. Place `bootstrap-aarch64.zip` and
`bootstrap-arm.zip` inside `exelyn-shell/src/main/cpp/`, or point
`EXELYN_BOOTSTRAP_BASE_URL` at the release base URL that hosts them.

```bash
EXELYN_BOOTSTRAP_BASE_URL="https://github.com/EXELYN404/exelyn-shell/releases/download/bootstrap-v5" ./gradlew assembleDebug
```

The APK is written to `exelyn-shell/build/outputs/apk/debug/`.

## UI and Flyline

- Permanent dark theme (Deep Slate / Catppuccin Mocha): `#0F111A` background, `#181825`
  surfaces, cyan `#89DCEB` and purple `#CBA6F7` accents.
- The session drawer, extra-keys bar, dialogs and settings use rounded surfaces, pill
  buttons and a cyan ripple.
- Default ANSI palette is Catppuccin Mocha; the renderer already supports 24-bit color.
- OSC 133 / OSC 633 shell-integration markers are consumed cleanly. OSC 52 clipboard copy,
  SGR mouse reporting and truecolor are supported.
- Flyline v1.11.0 is bundled at `$PREFIX/lib/bash/libflyline.so` for `arm64-v8a` and
  `armeabi-v7a`. `$PREFIX/etc/profile.d/exelyn-flyline.sh` loads it for interactive Bash and
  sets the Exelyn prompt (git branch and last-command-duration widgets).
- Input syntax highlighting, inline autosuggestions, auto-close brackets/quotes and fuzzy
  history come from Flyline, so ANSI output from `vim`, `htop`, `git`, etc. is untouched.
- For Nerd Font glyphs, place a Nerd Font at `~/.exelyn/font.ttf`. The default prompt uses
  standard Unicode (`❯`, `─`) and works without one.
- Rebuild Flyline with `scripts/build_flyline_android.sh --from-source --ndk "$ANDROID_NDK_HOME"`
  (or fetch the official prebuilt Android libraries with the same script).

## How the bundled userland runs at the new package path

The prebuilt userland archives were compiled for a different application prefix. The
`bootstrap-v5` assets re-point every embedded absolute path to
`/data/data/com.exelyn.shell` with length-preserving byte patches, and the installer
creates two stable aliases in the app data directory:

- `usr` -> `files/usr`
- `home` -> `files/home`

The app also hosts its `am` socket at `/data/data/com.exelyn.shell/files/am.sock`, so
the bundled `am` client connects to it. The MOTD and the login hook are rebranded.

### Installing packages

`apt` and `pkg` work with the upstream package repository. A pre-install hook
(`exelyn-repoint-deb`) rewrites every downloaded `.deb` before `dpkg` unpacks it:

- the archive tree moves from the upstream data path to `com.exelyn.shell`
- embedded paths in binaries and scripts are rewritten
- absolute symlink targets are rewritten
- `md5sums` is regenerated and maintainer scripts are made executable

Because the cached archive is modified, `APT::Keep-Downloaded-Packages` is disabled;
run `apt clean` if an interrupted install leaves a cached package behind. Use
`apt install ./local.deb` or `pkg install` so the hook runs; a direct `dpkg -i`
bypasses it.

Package names still follow the upstream repository (`termux-*`) so `apt` keeps
working; the app itself, the prompt, the MOTD and every path are Exelyn Shell.

## Continuous integration

`.github/workflows/build-apk.yml` builds the debug APK on every push and publishes it
as the `Exelyn-Shell-APK` workflow artifact. The build downloads the two bootstrap
archives from the repository's `bootstrap-v5` release; override the download base URL
with the repository variable `EXELYN_BOOTSTRAP_BASE_URL` if you mirror them elsewhere.

## License

Released under GPLv3 only. See [LICENSE.md](LICENSE.md).
