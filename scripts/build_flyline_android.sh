#!/usr/bin/env bash
# Build or fetch Flyline (HalFrgrd/flyline) for Android and re-point its RUNPATH
# from the Termux prefix to the Exelyn Shell prefix.
#
# Usage:
#   scripts/build_flyline_android.sh                 # official prebuilt libs (fast)
#   scripts/build_flyline_android.sh --from-source   # NDK + Cargo build
#
# Output: out/flyline/{aarch64,armv7,x86_64}/libflyline.so
set -euo pipefail

FLYLINE_VERSION="${FLYLINE_VERSION:-v1.11.0}"
OUT_DIR="${OUT_DIR:-$(pwd)/out/flyline}"
MODE="prebuilt"
TARGETS=(aarch64 armv7 x86_64)
NDK="${ANDROID_NDK_HOME:-${ANDROID_NDK_ROOT:-}}"

usage() {
  sed -n '2,12p' "$0"
  echo "Options:"
  echo "  --prebuilt            Download official Android release assets (default)"
  echo "  --from-source         Build with Cargo for the Android NDK targets"
  echo "  --ndk PATH            Android NDK path (or set ANDROID_NDK_HOME)"
  echo "  --targets a,b,c       aarch64,armv7,x86_64 (default: all three)"
  echo "  --out DIR             Output directory (default: ./out/flyline)"
}

while [ $# -gt 0 ]; do
  case "$1" in
    --prebuilt) MODE="prebuilt" ;;
    --from-source) MODE="source" ;;
    --ndk) NDK="$2"; shift ;;
    --targets) IFS=',' read -r -a TARGETS <<< "$2"; shift ;;
    --out) OUT_DIR="$2"; shift ;;
    -h|--help) usage; exit 0 ;;
    *) echo "Unknown option: $1" >&2; usage >&2; exit 2 ;;
  esac
  shift
done

triple_for() {
  case "$1" in
    aarch64) echo "aarch64-linux-android" ;;
    armv7) echo "armv7-linux-androideabi" ;;
    x86_64) echo "x86_64-linux-android" ;;
    *) echo "Unsupported target: $1" >&2; exit 2 ;;
  esac
}

patch_runpath() {
  python3 - "$1" <<'PY'
import sys
p = sys.argv[1]
d = open(p, "rb").read()
for old, new in [
    (b"/data/data/com.termux/files/home", b"/data/data/com.exelyn.shell/home"),
    (b"/data/data/com.termux/files/usr", b"/data/data/com.exelyn.shell/usr"),
    (b"/data/data/com.termux/files", b"/data/data/com.exelyn.shell"),
]:
    d = d.replace(old, new)
open(p, "wb").write(d)
PY
}

download() {
  curl -fL --retry 3 --retry-delay 5 "$1" -o "$2"
}

build_prebuilt() {
  for abi in "${TARGETS[@]}"; do
    triple="$(triple_for "$abi")"
    asset="libflyline-${FLYLINE_VERSION}-${triple}.tar.gz"
    base="https://github.com/HalFrgrd/flyline/releases/download/${FLYLINE_VERSION}"
    tmp="$(mktemp -d)"
    download "$base/$asset" "$tmp/$asset"
    download "$base/$asset.sha256" "$tmp/$asset.sha256"
    (cd "$tmp" && sha256sum -c "$asset.sha256")
    tar xzf "$tmp/$asset" -C "$tmp"
    lib="$(find "$tmp" -maxdepth 1 -type f -name 'libflyline.so*' | head -n1)"
    [ -n "$lib" ] || { echo "libflyline.so not found in $asset" >&2; exit 1; }
    mkdir -p "$OUT_DIR/$abi"
    cp "$lib" "$OUT_DIR/$abi/libflyline.so"
    patch_runpath "$OUT_DIR/$abi/libflyline.so"
    rm -rf "$tmp"
  done
}

build_source() {
  [ -n "$NDK" ] || { echo "Set --ndk or ANDROID_NDK_HOME for --from-source" >&2; exit 1; }
  command -v cargo >/dev/null || { echo "cargo is required for --from-source" >&2; exit 1; }
  command -v rustup >/dev/null && rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android

  work="$(mktemp -d)"
  git clone --depth 1 --branch "$FLYLINE_VERSION" https://github.com/HalFrgrd/flyline.git "$work/flyline"
  toolchain="$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin"

  # cc-rs (libmimalloc-sys) looks for unversioned clang wrappers; expose the
  # NDK API-level wrappers under those names.
  mkdir -p "$work/toolchain-bin"
  for cc in aarch64-linux-android armv7a-linux-androideabi arm-linux-androideabi x86_64-linux-android; do
    case "$cc" in
      aarch64*) src="aarch64-linux-android21-clang" ;;
      armv7a*|arm-*) src="armv7a-linux-androideabi21-clang" ;;
      x86_64*) src="x86_64-linux-android21-clang" ;;
    esac
    for pair in "$cc-clang:$src" "$cc-clang++:${src}++" "$cc-ar:llvm-ar" "$cc-ranlib:llvm-ranlib"; do
      name="${pair%%:*}"; target="${pair#*:}"
      printf '#!/bin/sh\nexec "%s" "$@"\n' "$toolchain/$target" > "$work/toolchain-bin/$name"
      chmod +x "$work/toolchain-bin/$name"
    done
  done
  export PATH="$work/toolchain-bin:$toolchain:$PATH"

  # Rust Android targets expect libunwind.a next to libgcc.a (same workaround as
  # the upstream cross Dockerfiles).
  find "$NDK" -name libgcc.a -exec sh -c 'for f; do ln -sf "$f" "$(dirname "$f")/libunwind.a"; done' _ {} + 2>/dev/null || true

  for abi in "${TARGETS[@]}"; do
    triple="$(triple_for "$abi")"
    case "$abi" in
      aarch64) linker="$toolchain/aarch64-linux-android21-clang" ;;
      armv7) linker="$toolchain/armv7a-linux-androideabi21-clang" ;;
      x86_64) linker="$toolchain/x86_64-linux-android21-clang" ;;
    esac
    envvar="CARGO_TARGET_$(echo "$triple" | tr '[:lower:]-' '[:upper:]_')_LINKER"
    dummy="$work/dummy-$abi"
    mkdir -p "$dummy"
    "$linker" -shared -o "$dummy/libreadline.so" -x c /dev/null
    echo "Building $triple with $linker"
    (cd "$work/flyline" && env "$envvar=$linker" RUSTFLAGS="-L native=$dummy" cargo build --release --target "$triple")
    mkdir -p "$OUT_DIR/$abi"
    cp "$work/flyline/target/$triple/release/libflyline.so" "$OUT_DIR/$abi/libflyline.so"
    patch_runpath "$OUT_DIR/$abi/libflyline.so"
  done
  rm -rf "$work"
}

case "$MODE" in
  prebuilt) build_prebuilt ;;
  source) build_source ;;
esac

for abi in "${TARGETS[@]}"; do
  echo "== $OUT_DIR/$abi/libflyline.so"
  file "$OUT_DIR/$abi/libflyline.so" || true
done
