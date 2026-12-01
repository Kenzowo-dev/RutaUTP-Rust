# Evaluación y plan de migración a Rust

## Decisión de arquitectura

Mantener la app iOS como aplicación nativa SwiftUI y trasladar gradualmente al crate `rutautp-core` las reglas de negocio deterministas que puedan expresarse sin frameworks de Apple. UniFFI será la frontera para exponer la misma API Rust a Swift y, cuando se solicite, a Kotlin. La interfaz Swift y la app iOS original continúan siendo el punto de referencia de comportamiento.

UniFFI genera bindings para Swift y Kotlin, pero no compila ni distribuye por sí solo las bibliotecas nativas. Para iOS habrá que compilar los artefactos Rust para simulador y dispositivo e integrarlos con Xcode; para Android, generar bibliotecas por ABI y conectarlas con Gradle cuando esa plataforma pase a alcance activo. Se fija la dependencia UniFFI en una versión exacta, pues el proyecto sigue antes de 1.0 y sus cambios pueden requerir ajustes al actualizar. [Guía UniFFI](https://mozilla.github.io/uniffi-rs/latest/), [integración con Xcode](https://mozilla.github.io/uniffi-rs/latest/swift/xcode.html), [integración Kotlin/Gradle](https://mozilla.github.io/uniffi-rs/next/kotlin/gradle.html), [historial de versiones](https://github.com/mozilla/uniffi-rs/blob/main/CHANGELOG.md).

## Estado observado

- App SwiftUI organizada por pantallas, servicios, modelos y utilidades; destino mínimo iOS 17.5, Swift 5, `SWIFT_STRICT_CONCURRENCY = targeted` y esquema Xcode `RutaUTP`.
- Dependencia Swift Package Manager fijada: CocoaMQTT 2.4.0 (con Starscream 4.0.8 y MqttCocoaAsyncSocket 1.0.8).
- No había crate Rust ni configuración Android en el repositorio.
- La app usa MapKit, CoreLocation, CoreMotion, SwiftUI, AVFoundation, PhotosUI, notificaciones y UserDefaults. GTFS está incluido como archivos locales. Los servicios de rutas dependen de Apple Directions para calcular caminatas y conservan una estimación aproximada como alternativa.
- El feed GTFS alimenta modelos que contienen `Color`, `CLLocationCoordinate2D` y texto localizado. Por eso no conviene exponer directamente los modelos Swift actuales por FFI: el core necesita tipos de transporte propios, simples y estables.
- La lógica de rutas tiene cobertura extensa de candidatos, transbordos, métricas, caché y conversión a caminatas de Apple. El motor de detección de pasajeros y el matching de rutas tienen pruebas unitarias de Swift. Existe además cobertura de persistencia, MQTT, pagos QR, mapas y navegación UI.
- La persistencia está versionada y guarda datos de usuario mediante almacenes de Swift/UserDefaults. Mantenerla en Swift evita cambiar el formato instalado en dispositivos y la secuencia de migraciones durante la primera etapa.
- Compilación de referencia en esta máquina: `xcodebuild ... -sdk iphonesimulator ... build` terminó con `BUILD SUCCEEDED` antes de iniciar cambios en la copia. No se ejecutaron pruebas XCTest.
- La copia conserva el cambio local previo de `DEVELOPMENT_TEAM` en `ios/MyApp/RutaUTP.xcodeproj/project.pbxproj` y el archivo local no rastreado `DISENO_UI_UX.md`.

## Qué pasa a Rust y qué permanece nativo

| Área | Decisión | Motivo / límite |
| --- | --- | --- |
| Cálculo geométrico de polilíneas, distancias, proyección y rumbo | Candidato a Rust | Cálculos puros; definir primero una representación propia de coordenadas y comprobar equivalencia con los resultados actuales. |
| Parseo de CSV GTFS y normalización de datos | Candidato a Rust | No necesita APIs de Apple. El repositorio/caché y la carga de recursos del bundle pueden seguir en Swift. |
| Reglas de itinerarios, selección y métricas | Candidato a Rust por partes | El algoritmo puede ser compartido; `MKDirections`, sus rutas/pasos, caché de solicitudes y fallback offline permanecen en Swift. |
| Máquina de estados de detección de pasajero y matching de candidatos | Candidato a Rust | Se basa en muestras, umbrales y geometría. Core Motion/Core Location siguen produciendo las muestras en Swift y MQTT conserva la publicación en Swift inicialmente. |
| Modelos que incluyen `Color`, `CLLocation`, `MKPolyline`, `MKRoute`, `Date` localizado o vistas | Permanecen en Swift | Tipos de presentación y frameworks nativos; se convierten en un adapter de frontera. |
| UI, navegación, accesibilidad, idiomas, mapas, ubicación, sensores, cámara, fotos, notificaciones, permisos, haptics | Permanecen nativos | Capacidades y experiencia propias de cada plataforma. |
| Persistencia actual, respaldo/restauración y migraciones del esquema local | Permanecen en Swift durante esta migración | Protege los datos ya instalados y evita un cambio de formato. Las reglas de validación puras se pueden estudiar luego sin mover el almacenamiento. |
| MQTT y servicios HTTP | Permanecen en Swift inicialmente | Conserva la conexión, seguridad, ciclo de vida y funcionamiento existente; se reconsidera solo si aparece un beneficio concreto para Android. |

## Plan por fases

### Fase 0 — Aislar y fijar referencia (completada)

Trabajar en `/Users/kenzoquiros/Documents/RutaUTP-Rust`, conservar el repo original, registrar el estado previo y construir la app sin firma. La compilación de referencia pasó.

### Fase 1 — Crate, API y toolchain (completada)

Se creó `core`, el workspace Cargo y un binario de generación UniFFI. La versión `0.32.2` está fijada. La biblioteca compila y genera bindings Swift y Kotlin en modo local. Kotlin no tiene `ktlint` instalado, así que UniFFI reporta que no pudo autoformatear el archivo generado; la generación sí terminó. El target iOS compila y enlaza la biblioteca estática para la arquitectura activa mediante un script Xcode y usa los bindings Swift generados.

### Fase 2 — Motor de detección de pasajeros (completada)

El motor de detección de pasajeros está portado con muestras y umbrales FFI neutrales. Swift conserva un adapter a sus modelos existentes; sensores, selección geométrica de ruta y MQTT permanecen en Swift. Las pruebas XCTest existentes del motor ahora pasan por el adapter. Las seis pruebas Rust cubren las transiciones principales. El proyecto iOS y el bundle de pruebas compilan. No se pudo ejecutar XCTest porque este entorno no tiene simuladores iOS disponibles; por eso todavía falta confirmar la suite en runtime.

### Fase 3 — Portar geometría y matching

Trasladar polilíneas, distancias y matching de candidatos a tipos de coordenadas neutrales. Mantener conversión desde `CLLocation`/`CLLocationCoordinate2D` en Swift. Comparar criterios de puntos inválidos, extremos, tolerancias y rumbo con las pruebas existentes antes de cambiar el algoritmo activo.

### Fase 4 — GTFS y cálculo de itinerarios

Separar modelos de dominio de modelos de presentación, mover parser y reglas puras de planificación en porciones pequeñas. Swift seguirá cargando el bundle, llamando a Apple Directions, localizando textos y creando `MKPolyline`/`MKRoute` visibles. Comparar candidatos, tarifas, orden, métricas y resultados de fallback antes de reemplazar la ruta Swift.

### Fase 5 — Endurecimiento y entrega iOS

Documentar la generación de bindings, compilación por arquitectura, actualización fijada de UniFFI, errores FFI, concurrencia y depuración. Confirmar que el esquema iOS sigue compilando y que el usuario puede volver a la implementación Swift si un área falla.

### Fase 6 — Base Android (esqueleto inicial implementado)

Existe una app Kotlin/Jetpack Compose en `android/`, con Gradle Wrapper, navegación compacta/adaptable, tema claro/oscuro derivado de los tokens iOS, permisos de ubicación, Google Maps Compose con fallback local, contratos de dominio para ubicación/rutas y binding Kotlin UniFFI. La regla de caminata directa ya vive en Rust y la consumen iOS y Android.

Esta base no equivale a la migración funcional completa. GTFS, planificación de itinerarios, almacenamiento, tracking, notificaciones y servicios de comunidad todavía requieren adapters y portado por fases. Los binarios Android se compilan para cuatro ABI mediante `tools/build-rust-android.sh`; requieren JDK 17, SDK/NDK y targets Rust instalados. El mapa real requiere una clave Google Maps configurada fuera del repositorio.

## Riesgos a controlar

1. Diferencias de punto flotante o de borde cambian rutas cercanas, ranking o decisiones de abordaje.
2. Mezclar DTOs FFI con tipos MapKit/localizados contamina el core y encarece Android.
3. Cambiar simultáneamente parser, algoritmo, almacenamiento y UI dificulta atribuir regresiones.
4. Xcode necesita los artefactos adecuados tanto para simulator como para device; una biblioteca compilada para una arquitectura no basta.
5. Cada actualización de UniFFI puede afectar el código generado; mantener versión exacta y bindings reproducibles.

## Próximo paso concreto

Ejecutar en un simulador la suite XCTest del motor, y luego continuar con `PolylineMatching` y `RouteCandidateMatcher` usando las pruebas Swift actuales como contrato de comportamiento.

Para Android, conectar un proveedor de ubicación, importar el catálogo GTFS y portar el planificador de itinerarios a modelos de dominio compartidos antes de habilitar el formulario de rutas.
