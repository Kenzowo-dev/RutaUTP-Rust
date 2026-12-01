# Núcleo Rust de RutaUTP

El workspace contiene `rutautp-core`, la librería neutral de plataforma, y el binario local de UniFFI. La versión de UniFFI está fijada en `0.32.2` tanto para el crate como para la generación de bindings.

## Compilar y generar bindings de desarrollo

Desde la raíz del repositorio:

```sh
cargo build -p rutautp-core
cargo run -p uniffi-bindgen -- generate --library target/debug/librutautp_core.dylib --language swift --out-dir bindings/generated/ios
cargo run -p uniffi-bindgen -- generate --library target/debug/librutautp_core.dylib --language kotlin --out-dir bindings/generated/android --no-format
```

Los bindings de esta comprobación quedan en `target/`, que está ignorado por Git. La primera API incluye el motor de detección de pasajeros. Xcode genera y enlaza la biblioteca estática para la arquitectura activa antes de compilar la app.

El proyecto Xcode compila el crate para la arquitectura activa y enlaza la biblioteca estática desde DerivedData con `tools/build-rust-ios.sh`. Requiere que Rust tenga instalado `aarch64-apple-ios` para dispositivo, `aarch64-apple-ios-sim` para simulador ARM y `x86_64-apple-ios` para simulador Intel; el script no instala targets automáticamente.

## Estado

`core_version` confirma la generación de bindings. `PassengerDetectionEngine` es el primer algoritmo portado; la app iOS ya lo consume mediante un adapter Swift que conserva los modelos que usan las pantallas y el coordinador. Seis pruebas Rust cubren las transiciones principales. La suite XCTest compila, pero aún no se ha ejecutado en un simulador.
