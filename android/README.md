# RutaUTP para Android

Aplicación Android nativa en Kotlin y Jetpack Compose. Este módulo establece el punto de partida visual y arquitectónico para portar la app iOS por capas; no implica que todas las funciones iOS ya estén implementadas.

## Requisitos

- Android Studio compatible con Android Gradle Plugin 9.3.1.
- JDK 17, Android SDK Platform 36 y Build Tools 35.
- Gradle 9.5.0 (lo descarga `./gradlew`).
- Para compilar el core Rust: Android NDK 28.2.13676358, los cuatro targets Rust indicados abajo y Cargo.
- Para mostrar el mapa real: una clave de Google Maps SDK para Android habilitada y restringida al paquete de esta app y a su firma.

## Abrir y ejecutar

1. Abre esta carpeta (`android/`) en Android Studio y deja que Gradle descargue las dependencias.
2. Configura `MAPS_API_KEY` como propiedad Gradle o variable de entorno. Sin clave, la app muestra un mapa ilustrativo local.
3. Ejecuta la configuración `app` en un emulador o dispositivo.

Por terminal, desde esta carpeta:

```sh
MAPS_API_KEY="tu-clave-local" ./gradlew :app:assembleDebug
```

No guardes claves en el repositorio. Protege la clave de Maps con restricciones por paquete y certificado de firma.

## Rust y UniFFI

La lógica neutral permanece en `../core`. Kotlin consume el binding versionado en `../bindings/generated/android` y JNA; el proyecto no compila los binarios Android durante cada build de UI.

Instala los targets una vez:

```sh
rustup target add aarch64-linux-android armv7-linux-androideabi i686-linux-android x86_64-linux-android
```

Luego configura `ANDROID_NDK_HOME` y ejecuta:

```sh
./gradlew :app:buildRustAndroid
```

El script deja `librutautp_core.so` en `app/build/rust/jniLibs/<abi>/`, desde donde Gradle lo empaqueta. Para regenerar bindings en macOS, sigue `../bindings/README.md` y agrega `--language kotlin --out-dir bindings/generated/android` al comando UniFFI.

## Estructura

- `ui/`: navegación compacta/adaptable, pantallas iniciales, estados y tema Compose.
- `ui/theme/`: tokens semánticos Android derivados de `ios/MyApp/Views/Design/Colors.swift` y la paleta UTP de `PaletaEmpresa.swift`.
- `domain/`: contratos de ubicación y planificación de rutas sin SDK Android.
- `domain/saved/` y `domain/notifications/`: puertos para datos guardados y avisos, pendientes de implementación Android.
- `data/`: adapters para reglas comunes Rust/UniFFI.
- `platform/`: SDK de mapas aislado; ubicación real y notificaciones se conectarán detrás de los contratos de dominio.

La pestaña Mapa usa Google Maps Compose cuando hay clave y una vista vectorial local cuando no la hay. Las pantallas de Rutas, Seguridad y Perfil fijan la navegación y el lenguaje visual; sus catálogos, persistencia y servicios aún deben portarse. Actualmente el core compartido implementa detección de pasajero y la regla de caminata directa hasta 1 km; GTFS y la planificación de transporte todavía deben migrarse.

El feed GTFS existente se expone a Android como asset de solo lectura desde `../gtfs`, sin duplicar esos archivos. Su parser y el almacenamiento local aún son trabajo pendiente.
