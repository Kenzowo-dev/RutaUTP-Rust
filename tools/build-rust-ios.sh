#!/bin/sh
set -eu

ROOT="$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)"
MANIFEST="$ROOT/Cargo.toml"
BUILD_DIR="${BUILD_DIR:?Xcode debe definir BUILD_DIR}/rutautp-core"
INCLUDE_DIR="$BUILD_DIR/include"
LIBRARY="$BUILD_DIR/librutautp_core.a"
CARGO_BIN="${CARGO_BIN:-$(command -v cargo 2>/dev/null || true)}"
OBJECTS=""
ARM64_SIM_OBJECT=""
X86_64_SIM_OBJECT=""
DEVICE_OBJECT=""

# Xcode launched from Finder does not always inherit the shell PATH where
# rustup installs Cargo. Look up the usual per-user and system locations.
if [ -z "$CARGO_BIN" ]; then
	for CANDIDATE in "${HOME:-}/.cargo/bin/cargo" /opt/homebrew/bin/cargo /usr/local/bin/cargo; do
		if [ -x "$CANDIDATE" ]; then
			CARGO_BIN="$CANDIDATE"
			break
		fi
	done
fi

if [ -z "$CARGO_BIN" ] || [ ! -x "$CARGO_BIN" ]; then
	echo "No se encontró Cargo. Instala Rust con rustup o define CARGO_BIN en el entorno de Xcode." >&2
	exit 1
fi

mkdir -p "$INCLUDE_DIR"

build_target() {
	TARGET="$1"
	"$CARGO_BIN" build --locked --release --manifest-path "$MANIFEST" -p rutautp-core --target "$TARGET"
	case "$TARGET" in
		aarch64-apple-ios) DEVICE_OBJECT="$ROOT/target/$TARGET/release/librutautp_core.a" ;;
		aarch64-apple-ios-sim) ARM64_SIM_OBJECT="$ROOT/target/$TARGET/release/librutautp_core.a" ;;
		x86_64-apple-ios) X86_64_SIM_OBJECT="$ROOT/target/$TARGET/release/librutautp_core.a" ;;
	esac
}

case "${SDK_NAME:-}" in
	iphonesimulator*)
		for ARCH in $ARCHS; do
			case "$ARCH" in
				arm64) build_target aarch64-apple-ios-sim ;;
				x86_64) build_target x86_64-apple-ios ;;
				*) echo "Arquitectura de simulador Rust no configurada: $ARCH" >&2; exit 1 ;;
			esac
		done
		;;
	iphoneos*)
		build_target aarch64-apple-ios
		;;
	*)
		echo "SDK de Apple no compatible con rutautp-core: ${SDK_NAME:-sin definir}" >&2
		exit 1
		;;
esac

if [ -n "$DEVICE_OBJECT" ]; then
	cp "$DEVICE_OBJECT" "$LIBRARY"
elif [ -n "$ARM64_SIM_OBJECT" ] && [ -n "$X86_64_SIM_OBJECT" ]; then
	lipo -create "$ARM64_SIM_OBJECT" "$X86_64_SIM_OBJECT" -output "$LIBRARY"
elif [ -n "$ARM64_SIM_OBJECT" ]; then
	cp "$ARM64_SIM_OBJECT" "$LIBRARY"
elif [ -n "$X86_64_SIM_OBJECT" ]; then
	cp "$X86_64_SIM_OBJECT" "$LIBRARY"
else
	echo "No se compiló ninguna arquitectura de rutautp-core." >&2
	exit 1
fi

cp "$ROOT/bindings/generated/ios/rutautp_coreFFI.h" "$INCLUDE_DIR/"
cp "$ROOT/bindings/generated/ios/rutautp_coreFFI.modulemap" "$INCLUDE_DIR/module.modulemap"
