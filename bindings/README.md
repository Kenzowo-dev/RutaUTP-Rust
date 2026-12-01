# Núcleo Rust de RutaUTP

El workspace contiene `rutautp-core`, la librería neutral de plataforma, y el binario local de UniFFI. La versión de UniFFI está fijada en `0.32.2` tanto para el crate como para la generación de bindings.

## Compilar y generar bindings de desarrollo

Desde la raíz del repositorio:

```sh
cargo build --locked -p rutautp-core
cargo run --locked -p uniffi-bindgen -- generate --library target/debug/librutautp_core.dylib --language swift --out-dir bindings/generated/ios --no-format
```

Al cambiar la interfaz UniFFI, actualizar en el mismo commit los tres archivos generados en `bindings/generated/ios/`. Cargo escribe la biblioteca que se usa para generarlos en `target/`.

La salida Kotlin para Android se genera en `bindings/generated/android/` desde la misma biblioteca. `core/uniffi.toml` configura el cleaner de Android y la versión Kotlin objetivo. El módulo Android incluye esa salida como fuente y usa JNA; los binarios `.so` se compilan por ABI con `tools/build-rust-android.sh`.
Los archivos del repositorio se guardan sin espacios al final de línea y con un solo salto final.

Xcode invoca `tools/build-rust-ios.sh` en cada build para que Cargo detecte los cambios de Rust. La biblioteca estática y las cabeceras se copian al directorio de productos de la configuración y el SDK activos en DerivedData. Cargo reutiliza sus resultados en `target/` o en el directorio indicado por `CARGO_TARGET_DIR`. Instalar el target Rust correspondiente: `aarch64-apple-ios` para dispositivo, `aarch64-apple-ios-sim` para simulador ARM o `x86_64-apple-ios` para simulador Intel.

## Estado

`core_version` confirma la generación de bindings. `PassengerDetectionEngine` es el primer algoritmo portado; la app iOS ya lo consume mediante un adapter Swift que conserva los modelos que usan las pantallas y el coordinador. Seis pruebas Rust cubren las transiciones principales. La suite XCTest compila, pero aún no se ha ejecutado en un simulador.
