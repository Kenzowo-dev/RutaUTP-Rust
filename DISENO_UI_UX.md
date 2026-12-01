# RutaUTP — Guía de Diseño UI/UX (Conceptual, Independiente de Tecnología)

> **Objetivo:** Documentar la identidad visual, la jerarquía de componentes, los flujos de pantalla y la lógica de diseño de RutaUTP de forma abstracta, sin depender de SwiftUI ni de ningún framework, para que cualquier agente de IA pueda recrear el estilo desde cero o extenderlo en otro proyecto.

---

## 1. Acerca del producto y alcance visual

**RutaUTP** es una aplicación de transporte público orientada a estudiantes universitarios. Su propósito principal es ayudar a los usuarios a encontrar rutas de buses y combis hacia el campus, con funciones de mapa en tiempo real, catálogo de líneas, lugares guardados, seguridad comunitaria y perfil personal.

**Principios rectores del diseño visual:**

| Principio | Qué significa en la práctica |
|-----------|------------------------------|
| **Claridad sobre decoración** | Cada elemento tiene una función: informar, navegar o actuar. No hay adornos sin propósito. |
| **Jerarquía por color y tamaño** | El color de marca resalta acciones primarias; los grises y tonos secundarios organizan información sin competir. |
| **Familiaridad de mapa** | Como app de transporte, el mapa es el héroe visual. Todo lo demás (buscar, reportar, guardar) orbita alrededor de él. |
| **Feedback inmediato** | Botones presionables, transiciones suaves y estados de carga visibles. El usuario nunca duda si su acción se registró. |
| **Accesibilidad implícita** | Táctiles grandes (mínimo 48 pt), contraste suficiente, soporte deVoiceOver y modo claro/oscuro. |

---

## 2. Jerarquía de colores por roles (abstracción)

En lugar de nombrar colores por su tono (rojo, azul, verde), definimos cada color por su **rol funcional**. Así el diseño se puede trasladar a cualquier paleta.

A continuación se muestra el **mapeo conceptual**: a la izquierda el rol del diseño original, a la derecha el color de tu nueva paleta que ocupa ese mismo rol.

| Rol funcional | Descripción y uso | Color de tu nueva paleta |
|---------------|-------------------|--------------------------|
| **Color de Marca Principal** | Acción primaria, botones CTA principales, elementos de marca destacados, identidad institucional. | `#0F766E` (Teal principal) |
| **Color de Marca Secundario** | Contenedores secundarios, estados activos de pestañas, información complementaria de marca. | `#1E3A5F` (Azul marino secundario) |
| **Color de Acento / Énfasis** | Elementos que llaman la atención sin ser la acción principal: badges, chips activos, notificaciones, llamadas a atención moderadas. | `#F4B942` (Dorado acento) |
| **Fondo de Pantalla** | Fondo general de la aplicación, áreas vacías, zonas detrás del mapa y paneles flotantes. | `#F8FAFC` (Gris azulado muy claro) |
| **Texto Principal** | Títulos, etiquetas importantes, contenido de lectura principal. Máximo contraste sobre el fondo. | `#1F2937` (Gris azulado oscuro) |
| **Texto Secundario** | Subtítulos, descripciones, metadatos, estados menores. Menor énfasis que el principal. | Derivado de `#1F2937` con menor opacidad (~60%) |
| **Superficie de Tarjeta** | Fondo de tarjetas flotantes, modales, sheets, paneles de información. | Blanco o tono muy claro derivado de `#F8FAFC` |
| **Borde / Divisor** | Líneas divisorias sutiles, bordes de inputs, separación de secciones. | Derivado de `#F8FAFC` con baja opacidad |
| **Éxito / Positivo** | Estados de operación completada, confirmaciones, indicadores "activo". | Verde semántico (derivado de la paleta) |
| **Advertencia / Cuidado** | Estados pendientes, recordatorios, acciones no disponibles aún. | Naranja o amarillo semántico |
| **Error / Peligro** | Acciones destructivas, errores de formulario, cierres de sesión. | Rojo semántico |
| **Superficie Oscura (Modo Nocturno)** | Versión oscura del fondo y superficies para el tema oscuro. | Negro azulado muy oscuro (derivado de `#1F2937`) |

### Reglas de aplicación del color

1. **El Color de Marca Principal (`#0F766E`) solo se usa para:**
   - Botones de acción principal (CTA): "Comenzar", "Reportar", "Guardar", "Cerrar sesión".
   - El título principal de la app en pantallas de bienvenida y encabezados.
   - Estados activos de chips y pestañas seleccionadas.
   - Iconos de acción principal.

2. **El Color Secundario (`#1E3A5F`) se usa para:**
   - Contenedores de estado activo (fondo de chip seleccionado con bajo brillo).
   - Información secundaria de marca: "datos recientes", líneas de transporte secundarias.
   - Elementos que deben verse como "de marca" pero no como acción principal.

3. **El Acento (`#F4B942`) se usa para:**
   - Badges de "nuevo", "próximamente", notificaciones.
   - Chips de destino con colores diferenciados por categoría.
   - Elementos que requieren atención visual moderada sin ser críticos.

4. **El Fondo (`#F8FAFC`) es el lienzo base** de toda la aplicación. Nunca se usa para texto sobre sí mismo; siempre va acompañado de texto principal o secundario.

5. **El Texto Principal (`#1F2937`) lleva la máxima legibilidad.** Se usa en títulos, botones con texto blanco sobre color de marca, y todo contenido de lectura.

---

## 3. Tipografía

La app usa la **fuente del sistema** (no tipografías personalizadas embebidas). Todos los tamaños son fijos; para escalar con Dynamic Type se requeriría migrar a medidas relativas.

### Tokens tipográficos y su uso

| Token | Tamaño base | Peso | Uso |
|-------|-------------|------|-----|
| **Display LG** | Grande (título grande) | Pesado / Heavy | Títulos de héroe en pantallas de bienvenida y pantallas vacías. |
| **Headline LG** | Grande | Negrita | Títulos principales de sección dentro de pantallas. |
| **Headline MD** | Mediano-grande | Negrita | Subtítulos de sección, encabezados de sheets. |
| **Headline SM** | Mediano | Negrita | Títulos de cards, tarjetas de información. |
| **Body LG** | Base | Regular | Texto corriente, descripciones principales. |
| **Body MD** | Base | Regular | Texto de cuerpo en cards, listas, detalles. |
| **Body SM** | Pequeño | Regular | Metadatos, pies de foto, texto auxiliar. |
| **Body XS** | Muy pequeño | Regular | Pequeñas letras, estados, ayudas contextuales. |
| **Label Caps** | Pequeño-mediano | Semibold | Etiquetas en mayúsculas con espaciado amplio (tracking). |
| **Display Number** | Muy grande | Pesado | Números destacados: "3 min", "47", precios, contadores. |

### Espaciado de letras (Tracking)

Se aplica tracking amplio (letras separadas) solo a **etiquetas en mayúsculas** (LABEL CAPS) para darles aire y jerarquía de interfaz. Nunca se aplica a texto de lectura normal.

- **Etiqueta grande:** tracking moderado (~0.15em)
- **Etiqueta mediana:** tracking medio (~0.2em)
- **Etiqueta pequeña:** tracking amplio (~0.25em)
- **Títulos grandes:** tracking ligeramente negativo (más apretado) para compactar titulares

---

## 4. Espaciado y radios

### Tokens de espaciado

| Token | Valor | Uso |
|-------|-------|-----|
| **Unidad base** | 4 px | Múltiplo común para derivar todos los demás. |
| **Gap de apilamiento** | 12 px | Espacio entre elementos apilados verticalmente dentro de un contenedor. |
| **Gutter (margen horizontal)** | 16 px | Espaciado lateral en pantallas y columnas. |
| **Padding de contenedor** | 20 px | Relleno interno de pantallas y paneles principales. |
| **Mínimo táctil** | 48 px | Tamaño mínimo de cualquier área táctil (botón, ícono tocable, fila). |

### Radios de borde

| Token | Valor | Uso |
|-------|-------|-----|
| **Pequeno** | 4 px | Bordes sutiles de inputs, chips pequeños. |
| **Mediano** | 8 px | Tarjetas estándar, botones secundarios. |
| **Grande** | 12 px | Paneles flotantes, sheets, modales. |
| **Extra grande** | 16 px | Contenedores destacados, hero sections. |
| **Card** | 20 px | Tarjetas principales de información. |
| **Card grande** | 26 px | Tarjetas de bienvenida, elementos hero. |
| **Píldora / Cápsula** | 9999 px (círculo completo) | Botones redondeados extremos, chips, indicadores de estado. |

### Sombras y elevación

La app usa sombras suaves para dar sensación de capas:

- **Elevación baja:** sombra suave, radio pequeño, opacidad baja (inputs, chips).
- **Elevación media:** sombra más visible (cards, paneles flotantes).
- **Elevación alta:** sombra pronunciada (hero images, modales que sobresalen del fondo).

Las sombras nunca son negras puras; usan el color de fondo con baja opacidad para mantener armonía con el modo claro/oscuro.

---

## 5. Sistema de componentes (anatomy)

Cada componente se describe por su **función**, **cuándo usarlo** y **cómo se construye visualmente**.

### 5.1 Botón Primario (CTA)

**Función:** Acción principal de la pantalla.

**Anatomía:**
- Fondo sólido en Color de Marca Principal.
- Texto en blanco, peso semibold o negrita.
- Altura mínima táctil: 48-62 px.
- Radio: mediano-grande (12-16 px).
- Sombra proyectada del color de marca con opacidad (~35%).
- Estado presionado: escala ligera (95%) con resorte suave.
- Ícono opcional a la derecha (flecha) para indicar navegación.

**Cuándo usar:** "Comenzar", "Guardar", "Reportar", acciones definitivas.

### 5.2 Botón Secuenciario / Texto

**Función:** Acciones secundarias o de navegación ligera.

**Anatomía:**
- Sin fondo (transparente).
- Texto en Color de Texto Secundario o Color de Marca Principal si es un enlace de acción.
- Sin sombra.
- Padding reducido.

**Cuándo usar:** "Saltar", "Cancelar", "Ver más".

### 5.3 Tarjeta de Información (Card)

**Función:** Contenedor de contenido relacionado (info de viaje, noticia, feature).

**Anatomía:**
- Fondo en Superficie de Tarjeta (blanco o tono claro).
- Radio: grande (20 px) o card grande (26 px para hero).
- Sombra suave de elevación media.
- Padding interno: 20 px.
- Espaciado interno entre elementos: 12-16 px.

**Cuándo usar:** Resumen de ruta, tarjetas de feature en bienvenida, información de negocio.

### 5.4 Chip / Pilulilla

**Función:** Etiqueta seleccionable o estado de categoría.

**Anatomía:**
- Fondo semitransparente del color asignado (opacidad baja: 10-22%).
- Texto en el color correspondiente (opacidad alta).
- Borde sutil del mismo color con mayor opacidad cuando está activo.
- Radio: píldora (cápsula completa).
- Altura: 34-44 px.
- Área táctil ampliada más allá del borde visual.

**Cuándo usar:** Chips de destino en el mapa (UTP, Centro, Huanchaco), estados de ciudad disponibles/bloqueadas.

### 5.5 Input de Búsqueda

**Función:** Campo de texto para buscar destinos o lugares.

**Anatomía:**
- Fondo de superficie baja (tono muy claro).
- Ícono de lupa a la izquierda.
- Texto de placeholder en Color de Texto Secundario.
- Botón de borrar (X) a la derecha cuando hay texto.
- Botón de acción (ej. "Elegir en mapa") a la derecha extrema.
- Radio: mediano (10 px).
- Borde sutil o sin borde, con sombra suave.

**Cuándo usar:** Buscador principal del mapa.

### 5.6 Panel Flotante / Sheet

**Función:** Contenido secundario que se superpone sobre la pantalla principal.

**Anatomía:**
- Se desliza desde abajo o desde un lateral.
- Fondo de superficie adaptativa (claro/oscuro).
- Radio superior grande (14-20 px).
- Indicador de arrastre (drag indicator) en la parte superior.
- Altura dinámica según contenido, con detencións medias y grandes.

**Cuándo usar:** Formularios, menús laterales, detalles de negocio, reportes.

### 5.7 Marcador de Mapa (Pin)

**Función:** Indicar una ubicación geográfica.

**Anatomía:**
- Forma de pin con ancla en la parte inferior (el punto real está en la punta, no en el centro).
- Puede ser estático o animado (pulso para ubicación del usuario).
- Puede contener ícono o número dentro (1 = subir, 2 = bajar, 3 = cambiar).
- Color según el tipo: origen, destino, transbordo, usuario.

**Cuándo usar:** Cualquier punto geográfico en el mapa.

### 5.8 Barra Inferior de Navegación (Bottom Nav)

**Función:** Navegación principal entre las secciones de la app.

**Anatomía:**
- Ubicada en el borde inferior de la pantalla.
- Íconos con etiquetas opcionales.
- Estado activo resaltado con Color de Marca Principal o Secundario.
- Área táctil generosa.

**Cuándo usar:** Mapa, Rutas, Guardado, Seguridad, Perfil.

### 5.9 Drawer Lateral (Side Drawer)

**Función:** Menú secundario que se desliza desde la izquierda.

**Anatomía:**
- Ancho fijo (~300 px).
- Fondo de superficie adaptativa.
- Header con foto de perfil y nombre de la app.
- Lista de ítems con ícono a la izquierda y etiqueta.
- Ítems destructivos (Cerrar sesión) en Color de Marca Principal o rojo semántico.
- Backfade oscuro detrás cuando está abierto.

**Cuándo usar:** Ajustes, ciudad, soporte, cerrar sesión, datos personales.

---

## 6. Pantallas y flujos de trabajo

A continuación se detalla cada pantalla principal: **qué hace, por qué está compuesta así, y cómo recrearla** (en términos de diseño puro, sin código).

### 6.1 Pantalla de Bienvenida (Onboarding)

**Propósito:** Presentar la app, sus beneficios y captar al usuario para llevarlo al mapa principal.

**Composición (de arriba a abajo):**

1. **Barra de progreso** (línea delgada en la parte superior): indica avance entre páginas del carrusel. Colores: tonos claros del Color de Marca Principal.
2. **Header:** Título de la app a la izquierda (Color de Marca Principal), botón "Saltar" a la derecha (texto secundario).
3. **Carrusel de páginas (3 páginas):**
   - **Página 1 (Hero):** Tarjeta de "Llegando en X min" (círculo con ícono de bus, número grande), imagen hero de bus dentro de contenedor redondeado grande, título principal, descripción, grid de características (2 columnas: ícono + etiqueta + título).
   - **Página 2 y 3 (Novedades):** Badge de "Nuevo", título grande, descripción, lista de highlights con íconos a la izquierda.
4. **Indicadores de página:** Círculos pequeños (píldoras) en la parte inferior. El activo es más ancho y del Color de Marca Principal; los inactivos son grises pequeños.
5. **CTA principal:** Botón ancho "Comenzar" con flecha, Color de Marca Principal, sombra proyectada.
6. **Pie legal:** Texto pequeño con enlace a "Términos de Servicio" en Color de Marca Principal.

**Por qué esta composición:** El carrusel permite presentar valor sin abrumar. El hero numérico ("3 min") comunica el beneficio inmediato. El CTA grande y centrado invita a la acción principal.

**Cómo recrearla:**
- Fondo: Color de Fondo de Pantalla.
- Contenido centrado con ancho máximo (para no estirarse en tablets).
- Jerarquía: Título héroe > Descripción > Características > CTA.
- Color de Marca Principal para todo lo interactivo primario.

### 6.2 Pantalla del Mapa (Pantalla principal)

**Propósito:** Mostrar el mapa, permitir buscar destinos, calcular rutas y seguir buses en tiempo real.

**Composición (capas de arriba a abajo, de atrás adelante):**

1. **Fondo:** Mapa completo (ocupa toda la pantalla).
2. **Header flotante (arriba):**
   - Botón de menú (hamburguesa) a la izquierda.
   - Título "Mapa" en Color de Marca Principal.
   - Indicador de estado de datos (ej. "Datos recientes" con chip verde o "Esperando datos" con chip gris).
3. **Panel de búsqueda (debajo del header):**
   - Campo de búsqueda con placeholder "¿A dónde vas hoy?".
   - Chips de destino rápidos (UTP, Centro, lugares guardados).
   - Cada chip tiene un color de acento diferente por categoría.
4. **Resumen de itinerario (cuando hay ruta calculada):**
   - Tarjeta flotante con pasos: caminar → tomar línea → transbordo (si aplica) → caminar hasta destino.
   - Indicador de tiempo estimado.
   - Aviso si la ruta es aproximada.
5. **Controles del mapa (derecha inferior):**
   - Botón "Mi ubicación" (centrar en GPS).
   - Botón "Colocar marcador" (dejar pin en el mapa).
6. **Panel inferior (bottom panel):**
   - Botón "Reportar" (CTA secundario/primario, Color de Marca Principal).
   - "Transportes cercanos" con lista de líneas.
   - Ícono de bus anclado a la derecha.
7. **Popup de detalle de bus:** Cuando se toca un bus en el mapa, se muestra un popup desde abajo con detalles de la línea y opción "Ver ruta completa".
8. **Overlay de colocación de marcador:** Cuando el usuario mueve el mapa para dejar un pin, aparece una instrucción en el centro y un botón cancelar.

**Por qué esta composición:** El mapa es el héroe. Los paneles se retiran (animación de salida) cuando se calcula una ruta, para que el usuario vea el recorrido completo sin obstáculos. El panel inferior mantiene siempre accesible la acción de reportar.

**Cómo recrearla:**
- Capa base: mapa o fondo geográfico.
- Header semi-transparente sobre el mapa.
- Panel de búsqueda con superficie clara y borde sutil.
- Tarjeta de itinerario con elevación media sobre el mapa.
- Botones flotantes con área táctil mínima 48 px.
- Colores de línea de ruta: Color de Marca Principal para la línea principal, colores de acento para transbordos, líneas punteadas para caminatas.

### 6.3 Menú Lateral (Drawer)

**Propósito:** Acceso a configuración secundaria y acciones de cuenta.

**Composición:**

1. **Header (fondo Color de Marca Principal):**
   - Foto de perfil circular (o iniciales si no hay foto).
   - Nombre de la app.
   - Subtítulo "Menú principal".
2. **Cambio de idioma:** Fila con ícono de globo, etiqueta "Idioma", badge con el idioma actual (ES/EN) en cápsula de Color Secundario.
3. **Ítems del menú:** Cada fila tiene ícono a la izquierda, etiqueta, y flecha opcional. Colores de ícono según categoría:
   - Notificaciones: Color Secundario (terciario en el original).
   - Ciudad: Color Secundario.
   - Ajustes, Soporte, Sobre Nosotros: Color de Texto Secundario.
   - Cerrar sesión: Color de Marca Principal (acción destructiva/importante).
4. **Sheets que se abren desde el drawer:** Notificaciones, Ciudad, Ajustes, Soporte, Sobre Nosotros, Cerrar sesión, Datos Personales.

**Por qué esta composición:** Mantiene la navegación principal limpia (solo 5 pestañas en el bottom nav) y mueve funciones secundarias al drawer. El header del drawer usa Color de Marca Principal para crear continuidad visual con la marca.

**Cómo recrearla:**
- Panel lateral con ancho fijo (~75% de la pantalla en móvil).
- Header destacado con color de marca.
- Ítems con fondo de superficie baja y separación sutil (divisor).
- Estados activos con fondo de Color Secundario a baja opacidad.

### 6.4 Pantalla de Rutas (Catálogo de líneas)

**Propósito:** Explorar las líneas de transporte disponibles, buscar por línea o empresa, ver detalles.

**Composición:**

1. **Header:** Título y botón de búsqueda/filtro.
2. **Lista de rutas:** Cada ruta es una fila con:
   - Número/nombre de la línea.
   - Color de la línea (asignado por categoría).
   - Empresa operadora.
   - Indicador de paraderos activos o no.
3. **Detalle de ruta (al tocar):** Mapa con el recorrido de la línea, lista de paraderos, información de tarifas.

**Por qué esta composición:** El catálogo necesita escaneabilidad rápida. El color de la línea permite identificar visualmente cada ruta sin leer el nombre.

**Cómo recrearla:**
- Lista vertical con separación sutil entre filas.
- Cada fila: ícono de bus o círculo de color + nombre + empresa + estado.
- Color de cada línea asignado por categoría (no aleatorio; consistente en toda la app).

### 6.5 Pantalla de Guardado (Lugares favoritos)

**Propósito:** Guardar y acceder rápidamente a lugares frecuentes (casa, universidad, trabajo).

**Composición:**

1. **Header:** Título y botón de añadir (+).
2. **Lista de lugares guardados:** Cada lugar muestra:
   - Nombre del lugar.
   - Dirección o referencia.
   - Ícono de ubicación.
   - Botón de eliminar o editar.
3. **Vacío:** Estado vacío con ilustración o texto alentador para añadir el primer lugar.

**Por qué esta composición:** Acceso rápido a destinos frecuentes desde el mapa. La integración con el mapa permite que un lugar guardado se seleccione como destino con un toque.

**Cómo recrearla:**
- Lista estándar con área táctil completa por fila.
- Estado vacío amigable con CTA de añadir.

### 6.6 Pantalla de Seguridad

**Propósito:** Funciones de seguridad del usuario: paraderos iluminados, comunidad, contacto de emergencia.

**Composición:**

1. **Sección Paraderos guardados:** Lista de paraderos con detalle, ubicación y eliminación.
2. **Sección Comunidad:** Publicaciones comunitarias (demo), con foto y texto.
3. **Botón de llamada de emergencia:** 105 o equivalente local.

**Por qué esta composición:** La seguridad es una preocupación principal para usuarios de transporte público. Se separa en su propia pestaña para darles prominencia.

**Cómo recrearla:**
- Secciones claramente delimitadas con títulos de sección.
- Tarjetas para cada paradero o publicación.
- Botón de emergencia destacado visualmente.

### 6.7 Pantalla de Perfil

**Propósito:** Datos personales, preferencias, carné digital, métodos de pago (demo).

**Composición:**

1. **Header:** Foto de perfil, nombre, correo.
2. **Secciones:**
   - Datos personales (editable).
   - Preferencias (idioma, tema claro/oscuro, notificaciones).
   - Carné digital (visual del carné universitario).
   - Monedero (saldo demo, tarjetas guardadas).
   - Código QR (para escaneo).
3. **Cierre de sesión:** Al final, acción destacada.

**Por qué esta composición:** Centraliza la gestión de cuenta. El carné digital es un elemento visual distintivo (codigo de barras + logo institucional).

**Cómo recrearla:**
- Formularios con inputs claros.
- Carné visual con fondo de marca, código de barras y logo.
- Preferencias como toggles o filas seleccionables.

### 6.8 Pantalla de Tracking / Seguimiento de viaje

**Propósito:** Seguir el avance de un viaje en tiempo real, próximo paradero, desvíos.

**Composición:**

1. **Mapa con ruta del usuario:** Línea continua del recorrido, posición actual del usuario, próximo paradero.
2. **Panel de progreso:** Paradero actual, siguiente, tiempo estimado.
3. **Botones de acción:** "Ya subí", "Ya bajé", reportar incidente.

**Por qué esta composición:** Durante el viaje, el usuario necesita información en un vistazo: dónde está, dónde baja, cuánto falta.

**Cómo recrearla:**
- Mapa con polilínea del recorrido.
- Marcador del usuario con pulso animado.
- Tarjeta de progreso semitransparente sobre el mapa.

---

## 7. Estados de viaje y contribución (flujo especial)

La app incluye un flujo de "contribución anónima" donde el usuario confirma que subió a un bus y reporta la ocupación.

**Flujo visual:**

1. Usuario busca una ruta en el mapa.
2. Aparece tarjeta discreta: "¿Ya subiste? Confirma tu línea".
3. Si el usuario no responde a los 30 segundos, aparece pregunta automática.
4. Al confirmar "Sí, ya subí":
   - Selecciona línea (las cercanas primero).
   - Opcionalmente indica ocupación: Vacío / Con espacio / Lleno.
   - Opcionalmente marca dónde subió en el mapa.
5. Durante el viaje: tarjeta de contribución en la parte inferior del mapa con estado (inactivo, conectando, conectado, fallido).
6. Al bajar: "Ya bajé" termina la sesión.

**Colores de estado de contribución:**
- Inactivo: Color de Texto Secundario.
- Conectando: Acento (ámbar/naranja).
- Conectado: Verde semántico.
- Fallido: Rojo semántico.

---

## 8. Modo claro/oscuro (tema)

La app soporta dos temas. Los colores de superficie y texto son **adaptativos**: cambian según el tema activo. Los colores de marca (principal, secundario, acento) se mantienen igual en ambos temas.

**Mapeo para tu paleta:**

| Rol | Modo Claro | Modo Oscuro |
|-----|-----------|-------------|
| Fondo de pantalla | `#F8FAFC` | Derivado oscuro de `#1F2937` (muy oscuro) |
| Superficie de tarjeta | Blanco / `#F8FAFC` con baja opacidad | Tono muy oscuro derivado de `#1F2937` |
| Texto principal | `#1F2937` | Blanco o gris muy claro |
| Texto secundario | `#1F2937` al 60% | Gris claro al 60-70% |
| Bordes/divisores | `#F8FAFC` derivado con baja opacidad | Tono intermedio oscuro |

**Regla:** El tema se aplica a nivel de ventana (toda la app), no solo a vistas individuales. Los sheets y modales deben heredar el tema elegido.

---

## 9. Accesibilidad e interacción

### Táctiles
- Mínimo **48 px** para cualquier elemento tocable.
- Espaciado mínimo entre elementos táctiles adyacentes.
- Estados presionados visibles (escala ligera u opacidad).

### Tipografía y lectura
- Soporte para tamaños de texto del sistema (Dynamic Type recomendado).
- Contraste mínimo WCAG AA entre texto y fondo.
- Etiquetas en mayúsculas con tracking amplio para escaneo rápido.

### Navegación
- Transiciones suaves entre pantallas (deslizamiento o fundido).
- Botón de "atras" o cierre siempre visible en sheets y modales.
- Indicadores de carga cuando se consulta datos (mapa, rutas).

---

## 10. Guía para recrear este estilo desde cero (checklist)

Si vas a construir una nueva app con este lenguaje visual, sigue este orden:

1. **Define los tokens de rol de color** (ver sección 2) usando tu paleta.
2. **Define la escala tipográfica** (ver sección 3) con fuente del sistema.
3. **Define espaciado y radios** (ver sección 4) como múltiplos de la unidad base.
4. **Crea los componentes base:** botón primario, botón secundario, tarjeta, chip, input, sheet, drawer, bottom nav.
5. **Construye la pantalla de bienvenida** con carrusel, hero, CTA y pie legal.
6. **Construye el mapa como capa base** y coloca los paneles flotantes sobre él.
7. **Añade la navegación principal** (bottom nav o drawer).
8. **Implementa los estados de viaje** (itinerario, contribución, progreso).
9. **Añade el modo claro/oscuro** como capa adaptativa sobre los colores de superficie.
10. **Revisa accesibilidad:** táctiles mínimos, contraste, estados de carga.

---

## 11. Resumen de mapeo de colores para tu nuevo proyecto

| Rol en RutaUTP (original) | Tu nuevo color | Uso principal |
|---------------------------|----------------|---------------|
| Color de Marca Principal | `#0F766E` | CTA, título de marca, estados activos |
| Color de Marca Secundario | `#1E3A5F` | Contenedores secundarios, info complementaria |
| Color de Acento | `#F4B942` | Badges, chips, notificaciones, énfasis |
| Fondo de Pantalla | `#F8FAFC` | Lienzo base de toda la app |
| Texto Principal | `#1F2937` | Títulos, contenido de lectura, máximo contraste |
| Texto Secundario | `#1F2937` (60% opacidad) | Subtítulos, metadatos, texto menor |
| Superficie de Tarjeta | Blanco / `#F8FAFC` claro | Cards, sheets, modales |
| Borde / Divisor | Derivado de `#F8FAFC` (baja opacidad) | Separación sutil |
| Éxito | Verde semántico | Confirmaciones, estados activos |
| Advertencia | Ámaro/Naranja semántico | Pendientes, recordatorios |
| Error / Peligro | Rojo semántico | Acciones destructivas, errores |

---

**Fin del documento.** Este archivo es una referencia de diseño puro. Puedes entregárselo a cualquier agente de IA o diseñador para reconstruir la identidad visual de RutaUTP en cualquier plataforma (web, móvil, escritorio) sin depender de Swift, SwiftUI, Xcode ni de ninguna tecnología específica del proyecto original.