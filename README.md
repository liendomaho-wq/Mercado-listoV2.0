<p align="center">
  <img src="public/assets/aistudio/1797914117115_7df076a0.jpg" alt="MercaoListo — Compras, recetas y menú para Venezuela" style="width:100%;max-width:980px;border-radius:16px;">
</p>

<h1 align="center">MercaoListo</h1>

<p align="center">
  <strong>Planifica · Compra · Cocina · Ahorra</strong><br>
  La app del hogar venezolano: menú por ciclo, lista de compras ordenada por pasillos<br>
  y presupuesto en <strong>USD y bolívares</strong> con tasa BCV — <strong>offline-first, sin cuenta</strong>.
</p>

<p align="center">
  <a href="https://github.com/liendomaho-wq/Mercado-listoV2.0/releases/tag/latest-apk">
    <img src="https://img.shields.io/badge/Descargar%20APK-latest--apk-FFB703?style=flat-square&logo=android&logoColor=1B254B" alt="Descargar APK">
  </a>
  <img src="https://img.shields.io/badge/Android-API%2036-1B254B?style=flat-square&logo=android&logoColor=white" alt="Android API 36">
  <img src="https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin 2.4.21">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.06.01-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/JDK%20CI-21-1B254B?style=flat-square" alt="JDK 21 en CI">
  <img src="https://img.shields.io/badge/Room-2.7.0-1D8348?style=flat-square" alt="Room 2.7.0">
</p>

---

**Contenido**

- [Capturas de la aplicación](#capturas-de-la-aplicación)
- [Funciones](#funciones)
- [Descargar e instalar](#descargar-e-instalar)
- [Compilación y CI](#compilación-y-ci)
- [Tecnología](#tecnología)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Notas](#notas)

## Capturas de la aplicación

<p align="center">
  <img src="public/assets/aistudio/1797914202348_87723b3b.jpg" alt="Pantalla principal, lista por pasillos y plan quincenal" style="width:100%;max-width:920px;border-radius:16px;">
</p>
<p align="center"><em>Pantalla principal y flujo de uso: dashboard del hogar, lista por pasillos en USD/VES y plan detallado por días.</em></p>

<p align="center">
  <img src="public/assets/aistudio/1797914177077_d6099e29.jpg" alt="Guía de bienvenida y personalización" style="width:100%;max-width:920px;border-radius:16px;">
</p>
<p align="center"><em>Guía inicial de 5 pantallas: bienvenida, perfiles familiares, catálogo offline, despensa/Modo Caja y configuración del hogar.</em></p>

<p align="center">
  <img src="public/assets/aistudio/1797914076944_0c049766.jpg" alt="Despensa, cocina de aprovechamiento y lista familiar" style="width:100%;max-width:920px;border-radius:16px;">
</p>
<p align="center"><em>Mi Despensa con alertas de vencimiento, cocina de aprovechamiento («¿qué cocino con lo que tengo?») y lista familiar local con exportación al compartir.</em></p>

<p align="center">
  <img src="public/assets/aistudio/1797914143615_f047f65c.jpg" alt="Modo cocina, planificador y pago mixto" style="width:100%;max-width:920px;border-radius:16px;">
</p>
<p align="center"><em>Modo Cocina paso a paso con checklist y temporizador por paso, planificador por ciclo y calculadora de presupuesto mixto referencial.</em></p>

<p align="center">
  <img src="public/assets/aistudio/1797914059479_7c4a6f90.jpg" alt="Escáner de pasillo, sustitutos e historial de gastos" style="width:100%;max-width:920px;border-radius:16px;">
</p>
<p align="center"><em>Registro manual del precio de anaquel con vista de cámara, sustitutos de emergencia e historial de compras con ahorro de despensa.</em></p>

> Las imágenes son referencias visuales de diseño (AI Studio), no capturas literales de cada build. La descripción vigente de cada función es la de la sección [Funciones](#funciones).

## Funciones

MercaoListo guarda sus datos en SQLite local (Room). Las funciones principales trabajan sin conexión; la única llamada de red de la app es la actualización manual de la tasa BCV cuando presionas el botón de sincronizar.

| Módulo | Qué hace |
|---|---|
| **Inicio** | Dashboard del hogar: presupuesto del ciclo con progreso, «hoy en tu mesa», accesos a lista/menú/presupuesto mixto y sincronización manual de la tasa BCV. |
| **Guía inicial (onboarding)** | 5 pantallas: bienvenida, perfiles familiares, catálogo offline, despensa y Modo Caja, y configuración del hogar (nombre, comensales, ciclo habitual y presupuesto opcional). Se muestra hasta completarla y puede reabrirse desde la app. |
| **Planificador de menús** | Arma el plan por ciclo —**Diario (1 día), Semanal (7), Quincenal (15, por defecto) y Mensual (30)**— con raciones ajustables por comida y asignación a un integrante. |
| **Catálogo offline de 700 recetas** | 400 comidas (136 desayunos, 132 almuerzos y 132 cenas) y 300 postres, cargados desde `menus_catalog.json`. Filtra por tipo, momento del día, dieta (Estándar, Sin gluten, Vegano, Sin lactosa) y texto en nombre/descripción; puede ordenarse primero por costo por porción. |
| **Perfiles de familia** | Crea, edita y elimina integrantes con su dieta; marca perfiles activos/inactivos y consulta cuántos menús tiene cada uno. |
| **Lista de compras consolidada** | Une automáticamente los ingredientes del plan por nombre normalizado y unidad, escala por porciones y los ordena por pasillos: **Carnicería/Charcutería, Verduras/Hortalizas, Víveres, Lácteos/Sin Lactosa y Limpieza**. Descuenta lo que ya está en despensa (marcado o con al menos 25% restante) y muestra el ahorro. Precios duales **USD/VES**. |
| **Modo Caja** | Vigila el «tope en mano» mientras compras: por defecto **USD 40**, con aviso desde el 85% usado y alerta al excederlo. |
| **Mi Despensa & Nevera** | Inventario de la casa con nivel restante y **alerta de vencimiento a 2 días o menos**. La opción «¿Qué cocino hoy?» sugiere recetas según lo disponible, ordenadas por el costo de lo que falta. |
| **Modo Cocina** | Cocina paso a paso con cantidades re-escaladas según porciones, checklist de ingredientes, avance por pasos y **temporizador visual por paso**. |
| **Escáner de pasillo** | Vista de cámara para encuadrar el producto y **registro manual del precio de anaquel** (eliges 1 de 6 productos del catálogo de ingredientes, cantidad y precio). Compara contra el precio guardado y puede sumar el producto a la lista. La foto no se guarda ni se procesa: no hay OCR ni lectura de códigos de barras. |
| **Sustitutos** | Si un ingrediente no aparece o está caro, ofrece reemplazos locales más económicos con su precio y el ahorro/diferencia estimada antes de aplicar el cambio. |
| **Rinde Más** | Compara hasta 3 presentaciones por costo por unidad (kg, L, unid) para elegir la más rendidora, y ordena recetas por costo por porción. |
| **Lista familiar** | Actividad del hogar registrada **localmente** en el dispositivo (quién marcó o agregó productos en esta instalación). La lista puede compartirse como texto USD/VES por WhatsApp u otra app mediante el menú de compartir de Android. |
| **Historial de gastos** | Gráfico con las últimas 6 compras registradas, totales por periodo y ahorro acumulado de despensa. Al cerrar la compra, puedes registrarla desde la lista. |
| **Presupuesto mixto referencial** | Estima cuánto quedaría en bolívares si pagas parte o todo con efectivo en USD, usando la tasa guardada y montos rápidos. Es una estimación personal: no calcula IVA/IGTF ni procesa pagos. |
| **Tasa BCV** | Actualización manual bajo demanda desde `ve.dolarapi.com` con caché local en Room y edición manual 100% offline. Valor inicial de referencia: **Bs. 64,50 por USD**. |
| **Respaldo JSON** | Exporta e importa un respaldo con el selector de archivos de Android: preferencias del hogar, presupuesto y topes, tasa, integrantes, despensa, plan e historial. No incluye ítems manuales de la lista, precios editados de ingredientes ni la actividad familiar. |

En el primer arranque se cargan datos locales de ejemplo (integrantes, plan, despensa, historial y sustitutos) que puedes editar o eliminar desde la app.

## Descargar e instalar

<p align="center">
  <a href="https://github.com/liendomaho-wq/Mercado-listoV2.0/releases/tag/latest-apk">
    <img src="https://img.shields.io/badge/Descargar%20MercaoListo%20APK-FFB703?style=for-the-badge&logo=android&logoColor=1B254B" alt="Descargar MercaoListo APK">
  </a>
</p>

1. Descarga **`MercaoListo-debug.apk`** desde la [Release `latest-apk`](https://github.com/liendomaho-wq/Mercado-listoV2.0/releases/tag/latest-apk) (≈29 MiB; el workflow `build-apk.yml` la actualiza con cada build verde, incluidas las ramas `arena/**`).
2. Ábrelo en tu Android (API 24+) e instala; si el sistema lo pide, permite la instalación desde «orígenes desconocidos» solo para este archivo.
3. Abre MercaoListo y completa la guía de bienvenida. **No requiere cuenta ni conexión** para empezar.

> Este es un APK de **debug**, ideal para probar la app. Para publicar en Play Store se requiere una build firmada con tu keystore de subida (ver [Compilación y CI](#compilación-y-ci)).

## Compilación y CI

### Workflows

| Workflow | Se ejecuta en | Qué hace |
|---|---|---|
| [`android.yml`](.github/workflows/android.yml) | Push a `main`/`master`/`arena/**` y pull requests a `main`/`master` | JDK 21 + SDK 36 → `./gradlew :app:testDebugUnitTest` → `./gradlew :app:assembleDebug` → artefacto `MercaoListo-debug-apk`. |
| [`build-apk.yml`](.github/workflows/build-apk.yml) | Push a `main`/`arena/**` y ejecución manual | JDK 21 + SDK 36 → prepara keystore debug temporal si falta → `assembleDebug` → artefacto del run y publicación en la Release [`latest-apk`](https://github.com/liendomaho-wq/Mercado-listoV2.0/releases/tag/latest-apk). |

**Corrección de CI (JDK):** `android.yml` usaba JDK 17 y el paso de pruebas se detenía antes de generar el APK. Las pruebas fijan `sdk = 36` para Robolectric 4.16.1, y para ese nivel Robolectric exige **Java 21**, por lo que ahora ambos workflows usan **JDK 21**. AGP 9.1.1 con Gradle 9.3.1 admite JDK 17+, pero el proyecto estandariza JDK 21 en CI para que compilación y pruebas usen el mismo entorno.

### En local

Requisitos: **JDK 21** y **Android SDK 36** (`platforms;android-36` y `build-tools;36.0.0`). En Windows se recomienda abrir el proyecto con Android Studio.

```bash
git clone https://github.com/liendomaho-wq/Mercado-listoV2.0.git
cd Mercado-listoV2.0

chmod +x gradlew
./gradlew :app:testDebugUnitTest   # 6 pruebas JVM (4 de dominio, 1 Robolectric, 1 básica)
./gradlew :app:assembleDebug       # APK debug → app/build/outputs/apk/debug/app-debug.apk
```

**Firma debug:** no es obligatorio crear `debug.keystore`. Si existe ese archivo en la raíz, la build debug lo usa; si no existe (clones limpios y CI), AGP firma con su keystore debug por defecto. El workflow `build-apk.yml` genera una temporal solo para firmar el APK que publica.

**Build release (Play Store):** la configuración `release` lee `KEYSTORE_PATH` (por defecto `my-upload-key.jks` en la raíz), `STORE_PASSWORD` y `KEY_PASSWORD` del entorno, con alias `upload`. Con esas variables definidas:

```bash
./gradlew :app:bundleRelease       # AAB para Play Store (o :app:assembleRelease para APK)
```

> No elimines ni modifiques los `signingConfigs` de `app/build.gradle.kts`: son necesarios para construir/instalar la app desde AI Studio.

## Tecnología

| Componente | Versión / detalle |
|---|---|
| Lenguaje | Kotlin 2.4.21 |
| Build | Gradle 9.3.1 · Android Gradle Plugin 9.1.1 |
| CI | JDK 21 (Robolectric SDK 36 exige Java 21) · SDK 36 (build-tools 36.0.0) |
| UI | Jetpack Compose (BOM 2026.06.01) + Material 3, fuentes Montserrat/Inter |
| Navegación | Navigation Compose 2.8.9 — 5 pestañas (Inicio, Menú, Lista, Despensa, Perfil) y riel lateral desde 680 dp |
| Datos locales | Room 2.7.0 (SQLite) — **offline-first**: la base local es la fuente de verdad |
| Red | Retrofit 2.12 + Moshi + OkHttp — solo para la tasa BCV (`ve.dolarapi.com`), con caché local |
| Arquitectura | MVVM + StateFlow/`combine`, repositorio offline-first y motores de dominio puros en `domain/` |
| Pruebas | JUnit 4.13.2 + Robolectric 4.16.1 (`sdk = 36`) |
| Compatibilidad | Android API 24+ (`minSdk 24`) · compile/target API 36 |

## Estructura del proyecto

```
Mercado-listoV2.0/
├── .github/workflows/
│   ├── android.yml                  # Pruebas JVM + APK debug (artefacto)
│   └── build-apk.yml                # APK debug + publicación en Release latest-apk
├── gradle/libs.versions.toml        # Catálogo de versiones y dependencias
├── public/assets/aistudio/          # Referencias visuales de la app (mockups)
└── app/src/main/
    ├── assets/menus_catalog.json    # Catálogo offline: 700 recetas
    └── java/com/example/
        ├── MainActivity.kt
        ├── data/
        │   ├── local/               # Entidades Room, DAOs, semilla y respaldo JSON
        │   ├── remote/              # API de tasa BCV (Retrofit/Moshi)
        │   └── repository/          # Repositorio offline-first
        ├── domain/                  # Consolidación, Rinde Más, presupuesto mixto y formateadores
        └── ui/
            ├── MercaoListoApp.kt            # Navegación principal y diálogos
            ├── MercaoListoViewModel.kt      # Estado global de la app
            ├── components/                  # Componentes compartidos
            ├── screens/                     # 15 pantallas (5 pestañas, onboarding y vistas internas)
            └── theme/                       # Colores, tipografía y tema (azul marino / ámbar / verde)
```

## Notas

- Los precios en USD son **referenciales** del hogar y editables (por ejemplo, en el escáner de pasillo). MercaoListo no procesa pagos ni calcula impuestos: el presupuesto mixto es solo una estimación personal.
- **Sin conexión funciona todo lo principal**: menú, lista, despensa e historial viven en SQLite local. La tasa BCV se actualiza manualmente si hay red o se ajusta a mano.
- La lista familiar **no se sincroniza entre teléfonos**: la actividad se registra en cada dispositivo y la lista se comparte como texto cuando el usuario la envía.
- El escáner de pasillo es un **registro manual** con vista de cámara: no usa OCR ni escaneo de códigos, y la foto no se guarda.
- El temporizador de Modo Cocina es **visual**: en esta versión no mantiene la pantalla activa ni emite sonido/vibración al terminar un paso.
- El historial resume totales y ahorro de despensa; no muestra variación de precio por producto.
- **Migración Room destructiva:** la base usa `fallbackToDestructiveMigration`, así que un cambio de esquema sin migración explícita borrará los datos locales existentes.
- Permisos declarados: `INTERNET` (solo tasa BCV), `ACCESS_NETWORK_STATE` y `CAMERA` (hardware de cámara opcional, para el escáner).
- El APK de la Release es de **debug**; no lo uses como build de producción en tiendas.

---

<p align="center">
  🇻🇪 <strong>Hecho para el hogar venezolano</strong> — Planifica · Compra · Cocina · Ahorra<br>
  <sub>Nexora Systems</sub>
</p>
