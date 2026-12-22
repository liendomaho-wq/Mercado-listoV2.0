<p align="center">
  <img src="public/assets/aistudio/1797914117115_7df076a0.jpg" alt="MercaoListo — Compras, recetas y menú para Venezuela" style="width:100%;max-width:980px;border-radius:16px;">
</p>

<h1 align="center">MercaoListo</h1>

<p align="center">
  <strong>Planifica · Compra · Cocina · Ahorra</strong><br>
  La app del hogar venezolano: menú quincenal, lista de compras por pasillos<br>
  y presupuesto en <strong>USD y bolívares</strong> con tasa BCV — <strong>100% offline-first</strong>.
</p>

<p align="center">
  <a href="https://github.com/liendomaho-wq/Mercadolistov-1.0/actions/workflows/build-apk.yml?branch=arena%2Fb62dcbc1-mercadolistov-1-0">
    <img src="https://img.shields.io/github/actions/workflow/status/liendomaho-wq/Mercadolistov-1.0/build-apk.yml?branch=arena%2Fb62dcbc1-mercadolistov-1-0&label=Build%20APK&style=flat-square" alt="Build APK">
  </a>
  <a href="https://github.com/liendomaho-wq/Mercadolistov-1.0/releases/tag/latest-apk">
    <img src="https://img.shields.io/badge/Descargar%20APK-latest--apk-FFB703?style=flat-square&logo=android&logoColor=1B254B" alt="Descargar APK">
  </a>
  <img src="https://img.shields.io/badge/Android-API%2036-1B254B?style=flat-square&logo=android&logoColor=white" alt="Android API 36">
  <img src="https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin 2.4.21">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.06.01-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Offline--first-Room%20SQLite-1D8348?style=flat-square" alt="Offline-first">
</p>

---

**Contenido**

- [Capturas de la aplicación](#capturas-de-la-aplicación)
- [Funciones](#funciones)
- [Descargar e instalar](#descargar-e-instalar)
- [Compilación](#compilación)
- [Tecnología](#tecnología)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Notas](#notas)

## Capturas de la aplicación

<p align="center">
  <img src="public/assets/aistudio/1797914202348_87723b3b.jpg" alt="Pantalla principal, lista por pasillos y plan quincenal" style="width:100%;max-width:920px;border-radius:16px;">
</p>
<p align="center"><em>Pantalla principal y flujo de uso: dashboard del hogar, lista quincenal por pasillos en USD/VES y plan detallado de 15 días.</em></p>

<p align="center">
  <img src="public/assets/aistudio/1797914177077_d6099e29.jpg" alt="Guía de bienvenida y personalización" style="width:100%;max-width:920px;border-radius:16px;">
</p>
<p align="center"><em>Guía de bienvenida (onboarding): elige comensales, ciclo de compra —diario, semanal, quincenal o mensual— y tu presupuesto estimado.</em></p>

<p align="center">
  <img src="public/assets/aistudio/1797914076944_0c049766.jpg" alt="Despensa, cocina de aprovechamiento y lista familiar" style="width:100%;max-width:920px;border-radius:16px;">
</p>
<p align="center"><em>Mi Despensa &amp; Nevera con alertas de vencimiento, cocina de aprovechamiento («¿qué cocino con lo que tengo?») y lista familiar compartida con exportación a WhatsApp.</em></p>

<p align="center">
  <img src="public/assets/aistudio/1797914143615_f047f65c.jpg" alt="Modo cocina, planificador y pago mixto" style="width:100%;max-width:920px;border-radius:16px;">
</p>
<p align="center"><em>Modo Cocina paso a paso con temporizador, planificador de menús por ciclo y calculadora de presupuesto mixto referencial: si pagas parte en efectivo USD, ves al instante el remanente en bolívares.</em></p>

<p align="center">
  <img src="public/assets/aistudio/1797914059479_7c4a6f90.jpg" alt="Escáner de pasillo, sustitutos e historial de gastos" style="width:100%;max-width:920px;border-radius:16px;">
</p>
<p align="center"><em>Escáner de pasillo para registrar el precio de anaquel, sustitutos inteligentes de emergencia e historial de gastos con la variación de precios de tu cesta.</em></p>

> Las imágenes son las referencias visuales de diseño de la aplicación (AI Studio). Las funciones descritas corresponden a los módulos implementados en el código.

## Funciones

| Módulo | Qué hace |
|---|---|
| **Inicio** | Dashboard del hogar: presupuesto del ciclo con progreso, «hoy en tu mesa» y acceso rápido a lista, menú y calculadora mixta. |
| **Planificador de menús** | Arma tu plan diario/semanal/quincenal/mensual con recetas criollas (pabellón, pollo guisado, pastel de plátano, arepa reina pepiada…) y ajusta porciones por comida. |
| **Lista de compras consolidada** | Consolida automáticamente los ingredientes del plan, los ordena por **pasillos reales de supermercado venezolano** y descuenta lo que ya tienes en despensa, mostrando el ahorro. Precios duales **USD / VES** con tasa BCV. |
| **Mi Despensa & Nevera** | Inventario de la casa con nivel restante y **alertas de vencimiento**; sugiere recetas aprovechables con lo que ya tienes. |
| **Modo Cocina interactivo** | Cocina paso a paso con consejos locales y **temporizador** por paso, pantalla siempre activa y cantidades re-escaladas según porciones. |
| **Escáner de pasillo** | Registra el precio real de anaquel (con foto) para actualizar tu precio referencial y sumarlo a la lista al instante. |
| **Sustitutos inteligentes** | ¿No hay o está muy caro? Reemplaza un producto por opciones locales más económicas con un toque. |
| **Lista familiar** | Actividad compartida del hogar (quién marcó o agregó qué), código familiar y **exportación de la lista por WhatsApp** en texto USD/VES. |
| **Historial de gastos** | Tu registro personal mensual/quincenal con variación de precios por producto y ahorro acumulado de despensa. |
| **Presupuesto mixto referencial** | Estima cuánto queda en bolívares si usas efectivo USD, con la tasa BCV guardada localmente. Herramienta personal: sin pagos ni cálculos fiscales. |
| **Tasa BCV** | Sincronización con la tasa oficial (ve.dolarapi.com) cuando hay red, caché local y edición manual 100% offline. |
| **Onboarding** | Guía inicial de 4 pantallas para personalizar hogar, comensales, ciclo y presupuesto. |

## Descargar e instalar

<p align="center">
  <a href="https://github.com/liendomaho-wq/Mercadolistov-1.0/releases/tag/latest-apk">
    <img src="https://img.shields.io/badge/Descargar%20MercaoListo%20APK-FFB703?style=for-the-badge&logo=android&logoColor=1B254B" alt="Descargar MercaoListo APK">
  </a>
</p>

1. Descarga **`MercaoListo-debug.apk`** desde la [Release `latest-apk`](https://github.com/liendomaho-wq/Mercadolistov-1.0/releases/tag/latest-apk) (≈29 MB; se actualiza en cada build verde).
2. Ábrelo en tu Android (API 24+) e instala; si el sistema lo pide, permite la instalación desde «orígenes desconocidos» solo para este archivo.
3. Abre MercaoListo y completa la guía de bienvenida. **No requiere cuenta ni internet** para empezar.

> Este es un APK de **debug**, ideal para probar la app. Para publicar en Play Store se requiere una build *release* firmada con tu keystore de subida (ver [Compilación](#compilación)).

## Compilación

### Con GitHub Actions (recomendado)

El workflow [`build-apk.yml`](.github/workflows/build-apk.yml) compila el APK en cada push a `main` (y permite ejecución manual con *Run workflow*):

1. **JDK 21** — requerido por AGP 9.1 / Gradle 9.3.1 / Kotlin 2.4.21.
2. **Android SDK 36** — instala `platforms;android-36` y `build-tools;36.0.0` (el repo público de Google aún no publica API 37; por eso `compileSdk/targetSdk = 36`).
3. **Keystore de depuración** — genera un `debug.keystore` temporal si falta (está en `.gitignore`; sin él la firma debug falla en clones limpios).
4. `./gradlew assembleDebug` → APK en *Artifacts* del run y publicado en la [Release `latest-apk`](https://github.com/liendomaho-wq/Mercadolistov-1.0/releases/tag/latest-apk).

### En local

Requisitos: **JDK 21** y **Android SDK 36** (`platforms;android-36`, `build-tools;36.0.0`).

```bash
git clone https://github.com/liendomaho-wq/Mercadolistov-1.0.git
cd Mercadolistov-1.0
./gradlew assembleDebug        # APK debug → app/build/outputs/apk/debug/app-debug.apk
```

Si el paso de firma falla por la keystore, genérala una vez en la raíz del proyecto (también puedes omitir la firma personalizada y dejar que AGP use su keystore debug por defecto):

```bash
keytool -genkeypair -keystore debug.keystore -storepass android -keypass android \
  -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
  -dname "CN=Android Debug,O=Android,C=US"
```

**Build release** (para Play Store): define las variables de entorno `KEYSTORE_PATH`, `STORE_PASSWORD` y `KEY_PASSWORD` con tu keystore de subida y ejecuta `./gradlew assembleRelease`.

## Tecnología

| Componente | Versión / detalle |
|---|---|
| Lenguaje | Kotlin 2.4.21 |
| Build | Gradle 9.3.1 · Android Gradle Plugin 9.1.1 |
| UI | Jetpack Compose (BOM 2026.06.01) + Material 3, fuentes Montserrat/Inter |
| Navegación | Navigation Compose 2.8.9 (5 pestañas: Inicio, Menú, Lista, Despensa, Perfil) |
| Datos locales | Room 2.7.0 (SQLite) — **offline-first**: Room es la única fuente de verdad |
| Red | Retrofit 2.12 + Moshi + OkHttp — tasa BCV desde ve.dolarapi.com (con caché local) |
| Arquitectura | MVVM + StateFlow/`combine`, repositorio offline-first, motores de dominio puros y testeados |
| Compatibilidad | Android API 24+ (`minSdk 24`) · compile/target API 36 |

## Estructura del proyecto

```
Mercadolistov-1.0/
├── .github/workflows/build-apk.yml   # CI: compila y publica el APK
├── gradle/libs.versions.toml         # Catálogo de versiones y dependencias
├── public/assets/aistudio/           # Referencias visuales de la app (capturas)
└── app/src/main/java/com/example/
    ├── MainActivity.kt
    ├── data/
    │   ├── local/                    # Entidades Room, DAOs y datos semilla
    │   ├── remote/                   # API de tasa BCV (Retrofit/Moshi)
    │   └── repository/               # Repositorio offline-first
    ├── domain/                       # Motor de consolidación, formateadores y calculadora mixta
    └── ui/
        ├── MercaoListoApp.kt         # Navegación principal y diálogos
        ├── MercaoListoViewModel.kt   # Estado global de la app
        ├── components/               # Componentes compartidos (pill BCV, precios duales…)
        ├── screens/                  # Inicio, Planificador, Lista, Despensa, Cocina, Escáner…
        └── theme/                    # Colores, tipografía y tema (azul marino / ámbar / cilantro)
```

## Notas

- Los precios en USD son **estimados referenciales** del hogar (editables en el escáner de pasillo); la calculadora de presupuesto mixto es una herramienta personal de estimación, **sin impuestos ni procesamiento de pagos**.
- **Sin conexión funciona todo**: menú, lista, despensa e historial viven en SQLite local; la tasa BCV se sincroniza si hay red o se ajusta a mano.
- El APK de la Release es de **debug**; no lo uses como build de producción en tiendas.

---

<p align="center">
  🇻🇪 <strong>Hecho para el hogar venezolano</strong> — Planifica · Compra · Cocina · Ahorra<br>
  <sub>Nexora Systems</sub>
</p>
