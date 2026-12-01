#!/bin/sh
set -eu

ROOT="$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)"
NDK="${ANDROID_NDK_HOME:-${ANDROID_NDK_ROOT:-}}"
API_LEVEL="${ANDROID_API_LEVEL:-26}"

if [ -z "$NDK" ] || [ ! -d "$NDK/toolchains/llvm" ]; then
	echo "Set ANDROID_NDK_HOME to the installed Android NDK directory." >&2
	exit 2
fi

case "$(uname -s)-$(uname -m)" in
	Darwin-arm64) HOST_TAG=darwin-arm64 ;;
	Darwin-x86_64) HOST_TAG=darwin-x86_64 ;;
	Linux-x86_64) HOST_TAG=linux-x86_64 ;;
	*) echo "Unsupported host for Android NDK: $(uname -s)-$(uname -m)" >&2; exit 2 ;;
esac

TOOLCHAIN="$NDK/toolchains/llvm/prebuilt/$HOST_TAG/bin"
if [ ! -d "$TOOLCHAIN" ]; then
	echo "Android NDK toolchain not found: $TOOLCHAIN" >&2
	exit 2
fi

export CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER="$TOOLCHAIN/aarch64-linux-android${API_LEVEL}-clang"
export CARGO_TARGET_ARMV7_LINUX_ANDROIDEABI_LINKER="$TOOLCHAIN/armv7a-linux-androideabi${API_LEVEL}-clang"
export CARGO_TARGET_I686_LINUX_ANDROID_LINKER="$TOOLCHAIN/i686-linux-android${API_LEVEL}-clang"
export CARGO_TARGET_X86_64_LINUX_ANDROID_LINKER="$TOOLCHAIN/x86_64-linux-android${API_LEVEL}-clang"

OUT="$ROOT/android/app/build/rust/jniLibs"
mkdir -p "$OUT/arm64-v8a" "$OUT/armeabi-v7a" "$OUT/x86" "$OUT/x86_64"

build_and_stage() {
	TARGET="$1"
	ABI="$2"
	if ! rustup target list --installed | rg -qx "$TARGET"; then
		echo "Rust target missing: $TARGET. Install it with rustup target add $TARGET" >&2
		exit 2
	fi
	cargo build --locked --release -p rutautp-core --target "$TARGET" --manifest-path "$ROOT/Cargo.toml"
	cp "$ROOT/target/$TARGET/release/librutautp_core.so" "$OUT/$ABI/"
}

build_and_stage aarch64-linux-android arm64-v8a
build_and_stage armv7-linux-androideabi armeabi-v7a
build_and_stage i686-linux-android x86
build_and_stage x86_64-linux-android x86_64
echo "Staged UniFFI Rust libraries in $OUT"
