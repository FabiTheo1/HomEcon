# HomEcon

Aplicación para Android en Kotlin con Jetpack Compose, Material 3, Room, WorkManager, Retrofit y BiometricPrompt. El proyecto gestiona finanzas del hogar, metas de ahorro, simulación de bolsa (SIS) y calendario de tareas con recordatorios en el dispositivo.

## Qué hace la aplicación

- **Inicio:** muestra el balance, los ingresos, los gastos, el porcentaje de las metas de ahorro, el valor de la cartera del simulador SIS y las tareas del calendario.
- **Finanzas y Metas de ahorro:** permite añadir y borrar ingresos y gastos, ver un gráfico de categorías con `Canvas`, crear hasta 10 cuentas de ahorro, mover dinero desde la cuenta de origen comprobando el saldo y consultar el historial de traspasos.
- **Simulador SIS:** registra compras y cierres de posiciones de bolsa para practicar sin dinero, calcula el valor de la cartera y usa Retrofit para pedir cotizaciones con respaldo en caché de Room.
- **Calendario de tareas:** muestra el mes y la agenda de cada día con hora, minuto, prioridad, notas y avisos programados con `WorkManager` (`ReminderScheduler` y `TaskReminderWorker`).
- **Acceso con usuario, PIN y biometría:** pide crear un usuario y un PIN al abrir la app por primera vez, guarda el PIN con hash SHA-256 y desbloquea la sesión con PIN o con `BiometricPrompt`.
- **Interfaz por tamaño de pantalla:** en teléfono usa `NavigationBar` y una columna; en tablet usa `NavigationDrawer` y la vista de lista y detalle (`AdaptiveMasterDetailPane`) en Simulador SIS y Calendario.

## Alcance respecto a los mockups de la UT1

Este MVP implementa la estructura de navegación, persistencia en Room y arquitectura MVVM definidas en la UT1:

- **Pantallas y funciones implementadas:** acceso con perfil y PIN / biometría (`OnboardingPinScreen` y `PinUnlockScreen`), Inicio (`HomeScreen`), Finanzas con gráfico, formulario y detalle/edición por parámetro `id` (`FinanceScreen` y `TransactionDetailScreen` mediante `sealed class HomEconRoute`), Metas de ahorro con límite de 10 cuentas e historial (`SavingsGoalsScreen`), Simulador SIS con lista y detalle (`StockSimulatorScreen`) y Calendario de tareas con hora, minuto y recordatorios con `WorkManager` (`CalendarScreen`).
- **Adaptaciones y funciones pospuestas:**
  - La base de datos en nube con Firebase se deja en contratos y adaptadores sin conexión (`NoOpCloudDataSource`) para no sustituir Room en la UT2.
  - La consulta en vivo de bolsa con APIs externas (Google Finance / Yahoo Finance) queda pospuesta al requerir claves de API, manteniendo la simulación y la caché de cotizaciones en Room.
  - La sincronización con Google Calendar se descartó para mantener todas las tareas y recordatorios dentro del dispositivo mediante Room y `WorkManager`.

## Comparativa visual (Mockup UT1 vs. App en ejecución)

Capturas tomadas en dos emuladores (AVD) distintos del proyecto en ejecución:

| Pantalla | Mockup UT1 | AVD 1 — Teléfono (`Pixel 9a API 37.2`) | AVD 2 — Tablet (`Small Tablet API 36.0`) |
|---|---|---|---|
| Inicio (navegación y resumen) | Diseño unicolumna con barra inferior en móvil y menú lateral en tablet definido en UT1 | ![HomEcon en Pixel 9a API 37.2](docs/capturas/ImagenSmartphone.png) | ![HomEcon en Small Tablet API 36.0](docs/capturas/ImagenTablet.png) |

- **AVD 1 (`Pixel 9a API 37.2`):** muestra la barra inferior (`NavigationBar`) con 4 destinos, la barra superior con la fuente configurada y los datos leídos desde Room.
- **AVD 2 (`Small Tablet API 36.0`):** muestra el menú lateral (`PermanentNavigationDrawer`) y las tarjetas de resumen adaptadas al ancho de tablet.

## Uso de IA

En el desarrollo de HomEcon se han usado dos herramientas de IA: **Gemini** (en el navegador) y **Antigravity ADE** (en el editor de código).

### Cómo se repartió el trabajo

- **Gemini:** se usó para planear la estructura de carpetas a partir del PDF de la idea del proyecto (UT1 de PGL), decidir la arquitectura MVVM, redactar la skill `strict-scoped-execution`, escribir los prompts por fases para Antigravity, resolver errores de Git y de compilación en Android Studio y guiar cambios en el código.
- **Antigravity ADE:** ejecutó los prompts fase por fase para generar la configuración de Gradle, la base de datos Room, los contratos de sincronización, los workers, los ViewModels y las pantallas en Jetpack Compose.
- **Alumno (2º DAM):** definió los requisitos de la aplicación, revisó los archivos creados, importó y compiló el proyecto en Android Studio, probó cada pantalla en el emulador, buscó errores, aplicó correcciones y decidió qué funciones mantener o quitar.

### Reglas aplicadas a la IA (`strict-scoped-execution`)

Antes de escribir código con el agente se creó la skill `.agents/skills/strict-scoped-execution/SKILL.md` con estas normas:

1. Ejecutar solo la fase pedida en cada turno sin adelantar archivos ni funciones de otras fases.
2. Añadir únicamente las librerías y plugins pedidos en el prompt.
3. Respetar las capas de MVVM: las pantallas Compose y los ViewModels no acceden a DAOs, Retrofit ni DTOs.
4. Escribir comentarios en el código con un tope de 100 caracteres.
5. Indicar al terminar cada turno la lista de archivos tocados, un resumen de decisiones y lo que falta para la fase que sigue.

## Conversación con Gemini

- **Enlace:** https://share.gemini.google/DmR28zkTkz1d
- **Título en Gemini:** *Estructura Modular para HomEcon*
- **Extensión:** 42 turnos (del 30 de noviembre al 6 de diciembre de 2026)

### Resumen de la conversación por etapas

1. **Planificación y arquitectura desde el PDF (turnos 0 a 2):**
   - A partir del archivo `Idea de Proyecto UT1 PGL Gonzalez Olofsson Fabian (1).pdf`, Gemini propuso una estructura MVVM con cuatro módulos de negocio (Inicio, Finanzas, Simulador SIS y Calendario), `minSdkVersion 26` y `targetSdkVersion 34`.
   - Se concretó la configuración de Android Studio con Kotlin DSL (`build.gradle.kts`) y `libs.versions.toml`.
   - Se adaptó el diseño a Jetpack Compose con `NavHost`, persistencia en SQLite mediante Room (`*LocalDataSource`) y contratos para preparar una integración con Firebase (`SyncStatus`, `NoOpCloudDataSource` y `CloudSyncManager`).

2. **Definición de la skill `strict-scoped-execution` (turnos 3 a 6):**
   - Se diseñó la skill para controlar el alcance de Antigravity, ahorrar tokens, proteger la separación MVVM y limitar los comentarios a 100 caracteres.
   - Se configuró su ruta en `.agents/skills/strict-scoped-execution/SKILL.md`.

3. **Redacción del prompt por fases (turnos 7 a 12):**
   - El prompt pasó de 4 a 6 fases (base Gradle y tema, modelos y Room, capa cloud, seguridad/workers/red, pantallas de Inicio y Finanzas, y pantallas de SIS y Calendario).
   - Se quitaron las marcas de cita del PDF, se añadió el árbol de carpetas del proyecto y se ajustó la fase 1 para no tocar `.gitignore` ni romper el Gradle Wrapper.

4. **Compilación, subida a GitHub y paso al módulo `:app` (turnos 13 a 15):**
   - Tras compilar la base en Android Studio, GitHub Desktop mostró unos 4000 cambios y avisos LF/CRLF por carpetas generadas. Gemini indicó cómo usar `.gitattributes`, configurar `core.autocrlf` y limpiar la caché de Git (`git rm -r --cached .`).
   - En el turno 15 se decidió reducir archivos y agrupar todo el código en el módulo `:app` con paquetes `model/`, `data/`, `worker/`, `security/`, `viewmodel/` y `ui/`, redactando un prompt de 5 fases para Antigravity.

5. **Edición guiada y revisión del repositorio (turnos 16 a 25):**
   - Se pasó a modificar código con ayuda de Gemini para añadir cinco puntos: pantalla de Metas de ahorro, TopBar en color verde (`ForestGreenDark`), SIS conectado a Google Finance o Yahoo Finance, hora y opción de Google Calendar en el calendario, y pantalla de usuario con PIN al abrir la app.
   - Se planteó `SavingsGoalsScreen` con tope de 10 cuentas, control de saldo, traspasos desde la cuenta de origen e historial (`AccountTransferEntity` y versión 2 de `HomEconDatabase`).
   - Se enviaron los archivos del repositorio por lotes para alinear entidades, DAOs, ViewModels y rutas.

6. **Implementación de funciones y corrección de fallos (turnos 26 a 36):**
   - **TopBar y navegación (turno 26):** se añadió `ForestGreenDark` en `Color.kt` y se conectó la ruta `savings_goals` en `AdaptiveNavigationScaffold.kt` y `HomEconNavHost.kt`.
   - **Metas de ahorro y errores de compilación (turnos 27 a 32):** se añadió `provideFactory` en `SavingsGoalsViewModel.kt`, se ajustaron `SavingsGoalDao`, `AccountTransferDao`, `HomEconDatabase` y `FinanceRepository`, y se corrigió `Unresolved reference 'AccountTransfers'` en `HomEconEntities.kt` usando `AccountTransferRecord`.
   - **Usuario y PIN (turnos 33 y 34):** se ampliaron `PinStorage` y `SessionLockViewModel`, se crearon `OnboardingPinScreen` y `PinUnlockScreen`, y se cambió `MainActivity` a `FragmentActivity` para `BiometricPrompt`.
   - **Calendario (turnos 35 y 36):** se añadieron campos de hora y minuto, `GoogleCalendarSyncAdapter` y se corrigieron en `CalendarScreen.kt` la firma de `onAddTask` y la importación de `KeyboardOptions`.

7. **Ajustes de cierre y calendario en el dispositivo (turnos 37 a 41):**
   - En el turno 38 se descartó la conexión con Google Finance y Yahoo Finance para centrarse en revisar `SavingsGoalsScreen`, `AdaptiveNavigationScaffold` y `CalendarScreen` (importes en euros, barra de navegación en metas, prioridades en español y hora en formato `HH:mm`).
   - En el turno 39 se generó un prompt para Antigravity con tres cambios: fuente `AMERICANA BT` en `TopAppBar` con tamaño de 30 sp y sombra, centrado de `OnboardingPinScreen` y `PinUnlockScreen`, y diagnóstico de conectividad con Google Calendar.
   - En el turno 40 se decidió quitar Google Calendar del proyecto y se creó el prompt para eliminar sus archivos, permisos y controles, dejando todas las tareas y recordatorios en Room y `WorkManager`.
   - En el turno 41 se cerró la conversación al terminar la app.

## Estructura del proyecto (`app/src/main/java/com/homecon/app/`)

- `model/`: modelos de dominio y `SyncStatus`.
- `data/`: base de datos Room (`local/`), cliente Retrofit y contratos de nube (`remote/`) y repositorios.
- `worker/`: `TaskReminderWorker`, `CloudSyncWorker` y `ReminderScheduler`.
- `security/`: `BiometricAuthManager`, `PinStorage` y `SessionLockViewModel`.
- `viewmodel/`: `HomeViewModel`, `FinanceViewModel`, `SavingsGoalsViewModel`, `StockSimulatorViewModel` y `CalendarTaskViewModel`.
- `ui/`: tema (`theme/`), navegación (`navigation/`), componentes compartidos (`AdaptiveComponents.kt`) y pantallas Compose.

## Prompts utilizados en Antigravity

<details>
<summary>Prompt 1 — Arquitectura multimódulo (Fase 1)</summary>

````text
/strict-scoped-execution Actúa como un ingeniero Android senior y arquitecto de software en modo de ejecución agéntica sobre el repositorio **HomEcon**. Ejecuta **únicamente la fase indicada en el turno actual**, respetando el árbol de directorios y las reglas de alcance y comentarios (máximo 100 caracteres por comentario en código).

## 1. Contexto y Reglas Arquitectónicas
- **App:** HomEcon (Home & Economy) — aplicación móvil Android de gestión financiera doméstica, simulador educativo de inversión bursátil (SIS) y calendario/gestión de tareas del hogar.
- **Stack:** Proyecto móvil en **Kotlin** con **Jetpack Compose** y `NavHost`, arquitectura MVVM (`UiState` + `StateFlow` + Repositorios), Material 3 (modo claro y oscuro vía `values-night`), `minSdkVersion 26` y `targetSdkVersion 34`.
- **Persistencia y sincronización:**
  - Fuente local primaria (*offline-first*): SQLite vía **Room** (`core/database`) y `*LocalDataSource`.
  - Preparación remota para Firebase: `core/cloud` con `SyncStatus` (`LOCAL_ONLY`, `PENDING_SYNC`, `SYNCED`, `CONFLICT`), interfaces `*RemoteDataSource`, `NoOpCloudDataSource`, `CloudSyncManager` y carpeta `firebase/` lista para futura integración sin acoplar `ViewModel` ni UI.
  - Red SIS: **Retrofit** en `core/network`.
  - Seguridad y segundo plano: `BiometricPrompt` + fallback PIN en `core/security`; `WorkManager` / `AlarmManager` (`TaskReminderWorker`, `CloudSyncWorker`, `ReminderScheduler`) en `core/work` y permiso `POST_NOTIFICATIONS`.
- **Adaptabilidad:** Smartphone (`BottomNavigationBar` de 4 destinos: Inicio, Finanzas, Simulador SIS, Calendario; diseño unicolumna) y Tablet (`NavigationDrawer` y patrón *Máster-Detalle* en Calendario y Simulador SIS, con soportes `sw600dp` / `sw720dp`, `Portrait`/`Landscape` y objetivos táctiles mínimos de `48x48 dp`).

## 2. Estructura de Carpetas del Proyecto Móvil (Kotlin + Jetpack Compose)
Crea y respeta la estructura de carpetas correspondiente a un proyecto móvil Android en **Kotlin** con **Jetpack Compose**, dividida en módulos escalables (respetando `.gitignore` ya existente):
- Raíz y build: `build-logic/convention/src/main/kotlin/`, `gradle/libs.versions.toml`, `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`.
- Módulo `app/`: `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `app/src/main/java/com/homecon/app/` (`HomEconApplication.kt`, `MainActivity.kt`, `navigation/`), `app/src/main/res/` (`values/`, `values-night/`, `layout/`, `layout-sw600dp/`, `layout-sw720dp/`) y carpetas de pruebas `app/src/test/` y `app/src/androidTest/`.
- Módulos `core/*`: `core/model/`, `core/database/` (`datasource/`, `dao/`, `entity/`), `core/network/` (`dto/`), `core/cloud/` (`contract/`, `firebase/`, `firebase/dto/`), `core/security/`, `core/work/` y `core/ui/` (`theme/`, `components/`, `state/`), cada uno bajo `src/main/java/com/homecon/core/<modulo>/`.
- Módulos `feature/*`: `feature/home/`, `feature/finance/`, `feature/sis/` y `feature/calendar/`, cada uno con `data/`, `viewmodel/` y `ui/` bajo `src/main/java/com/homecon/feature/<modulo>/`.

## 3. Normas de Ejecución y Código Limpio
- **Cero adelantos:** No crees archivos, clases, métodos ni módulos de fases posteriores ni añadas dependencias no pedidas; no toques `.gitignore`.
- **Lectura mínima:** Inspecciona solo los archivos necesarios para la fase actual.
- **Código limpio y comentarios <= 100 caracteres:** Escribe código directo, sin relleno ni abstracciones innecesarias. Todo comentario en código debe tener **como máximo 100 caracteres** y explicar el *porqué* o una restricción técnica.
- **Fronteras estrictas:** Ni `@Composable` ni `ViewModel` acceden directamente a DAOs, Retrofit o DTOs/SDKs de Firebase.

## 4. Fases del Proyecto
1. **Fase 1 — Estructura de Carpetas, Base Gradle, Tema Material 3 y `NavHost` Adaptativo:** Crea la estructura de carpetas del proyecto móvil en Kotlin/Jetpack Compose y los archivos base para que sea importable y sincronizable en Android Studio (`settings.gradle.kts`, `gradle/libs.versions.toml`, `build.gradle.kts`, `gradle.properties`, `build-logic/`, `app/build.gradle.kts`, `AndroidManifest.xml` con permisos base y `MainActivity.kt`); crea `core/ui/theme/` (`Color.kt`, `Theme.kt`, `Type.kt`), `SummaryCard.kt`, `AdaptiveMasterDetailPane.kt`, `SyncStatusBadge.kt` y en `app/navigation/`: `HomEconDestinations.kt`, `AdaptiveNavigationScaffold.kt` y `HomEconNavHost.kt`.
2. **Fase 2 — Modelos y Persistencia SQLite/Room (`core/model` y `core/database`):** Crea modelos de dominio (`SyncStatus`, `Transaction`, `SavingsGoal`, `StockQuote`, `PortfolioPosition`, `HouseholdTask`) y `HomEconDatabase`, entidades, DAOs y `*LocalDataSource`.
3. **Fase 3 — Capa Preparada para Firebase (`core/cloud`):** Implementa contratos `*RemoteDataSource`, `NoOpCloudDataSource`, `CloudSyncManager` y DTOs/placeholders de `firebase/` sin acoplar UI ni `ViewModel`.
4. **Fase 4 — Seguridad, Segundo Plano y Red SIS (`core/security`, `core/work`, `core/network`):** Implementa `BiometricAuthManager` y `SessionLockViewModel`; `TaskReminderWorker`, `CloudSyncWorker`, `ReminderScheduler` y gestión de `POST_NOTIFICATIONS`; y `StockApiService`, `StockQuoteDto` y `StockRemoteDataSource` con manejo de errores/offline.
5. **Fase 5 — Módulos `:feature:home` y `:feature:finance`:** Implementa `DashboardRepository`, `FinanceRepository` (SQLite + hook remoto), `ViewModel`s (`StateFlow`), `*UiState`, `*Route` y `*Screen` (`TransactionFormSection`, `ExpenseDistributionChart`).
6. **Fase 6 — Módulos `:feature:sis` y `:feature:calendar`:** Implementa `StockSimulatorRepository`, `CalendarTaskRepository`, `ViewModel`s, `*UiState`, `*Route` y `*Screen` (`PortfolioListPane`, `StockChartDetailPane`, `MonthOverviewPane`, `DayAgendaDetailPane`) con vista *Máster-Detalle* en pantallas amplias.

## 5. Formato de Cierre
Al terminar la fase pedida, entrega únicamente:
1. **Archivos creados/modificados** (rutas exactas).
2. **Resumen técnico breve** (decisiones y contratos clave).
3. **Estado / Pendiente** (qué toca en la siguiente fase o incidencias).

Ejecuta únicamente la **Fase 1** y detente al terminar.
````

</details>

<details>
<summary>Prompt 2 — Arquitectura multimódulo (Fase 2)</summary>

````text
Sigue con la Fase 2
````

</details>

<details>
<summary>Prompt 3 — Arquitectura multimódulo (Fase 3)</summary>

````text
Sigue con la Fase 3
````

</details>

<details>
<summary>Prompt 4 — Arquitectura multimódulo (Fase 4)</summary>

````text
Sigue con la fase 4
````

</details>

<details>
<summary>Prompt 5 — Arquitectura multimódulo (Fase 5)</summary>

````text
Sigue con la Fase 5
````

</details>

<details>
<summary>Prompt 6 — Arquitectura multimódulo (Fase 6)</summary>

````text
Sigue con la Fase 6
````

</details>

<details>
<summary>Prompt 7 — Consolidación en `:app` (Fase 1)</summary>

````text
Actúa como un ingeniero Android senior y arquitecto de software en modo de ejecución agéntica sobre el repositorio **HomEcon**. Reorganiza o implementa el proyecto centralizando el código dentro del módulo base/padre **`app`** con una estructura interna de **MVVM estricto** y un número reducido de ficheros bien agrupados, respetando tu Skill restrictiva y las reglas de alcance y comentarios (máximo 100 caracteres por comentario en código).

## 1. Contexto y Objetivo de Consolidación
- **App:** HomEcon (Home & Economy) — gestión financiera doméstica, simulador educativo de inversión bursátil (SIS) y calendario/gestión de tareas del hogar.
- **Stack:** Proyecto móvil Android en **Kotlin** con **Jetpack Compose** y `NavHost`, arquitectura **MVVM estricto**, **Material 3** (modo claro y oscuro vía `values-night`), `minSdkVersion 26` y `targetSdkVersion 34`.
- **Centralización en `app`:** Concentrar el desarrollo en `app` como módulo base/padre en lugar de dispersarlo en múltiples submódulos Gradle (`core/*`, `feature/*`, `build-logic`), reduciendo la fragmentación de archivos y ficheros de configuración sin perder fronteras limpias por dominio y capa dentro de `app/src/main/java/com/homecon/app/`.
- **Persistencia, red y servicios:**
  - **SQLite vía Room** como fuente local principal (*offline-first*) para finanzas, cartera virtual y calendario.
  - **Preparación para Firebase** mediante contratos remotos, estado de sincronización (`LOCAL_ONLY`, `PENDING_SYNC`, `SYNCED`, `CONFLICT`) y adaptadores *no-op* / placeholders listos para enchufar Firebase sin acoplar `ViewModel` ni UI Compose.
  - **Retrofit** para consultas de cotizaciones en el módulo SIS, con manejo seguro de fallos de red y modo *offline*.
  - **BiometricPrompt** (con alternativa PIN) para proteger el acceso financiero, y **WorkManager / AlarmManager** + permiso `POST_NOTIFICATIONS` para avisos programados y sincronización diferida.
  - **Adaptabilidad:** Smartphone (`BottomNavigationBar` de 4 destinos: Inicio, Finanzas, Simulador SIS, Calendario; diseño unicolumna) y Tablet (`NavigationDrawer` y patrón *Máster-Detalle* en Calendario y Simulador SIS, con recursos `sw600dp` / `sw720dp`, rotación `Portrait`/`Landscape` y *touch targets* mínimos de `48x48 dp`).

## 2. Estructura Interna MVVM en `app` (Compacta y Cohesiva)
Organiza los ficheros bajo `app` agrupando por funcionalidad/capacidad y capa MVVM para minimizar la cantidad de archivos:
- Build y manifiesto: `settings.gradle.kts` (centrado en `:app`), `gradle/libs.versions.toml`, `build.gradle.kts`, `gradle.properties`, `app/build.gradle.kts` y `app/src/main/AndroidManifest.xml` (sin modificar `.gitignore`).
- Recursos: `app/src/main/res/` con `values/`, `values-night/`, `layout/`, `layout-sw600dp/` y `layout-sw720dp/`.
- Código fuente en `app/src/main/java/com/homecon/app/`:
  - `HomEconApplication.kt` y `MainActivity.kt`
  - `model/`: modelos de dominio y estado de sincronización (`HomEconModels.kt` o ficheros mínimos agrupados).
  - `data/`: base de datos Room (`HomEconDatabase.kt`, entidades, DAOs, fuentes locales), cliente Retrofit para SIS, contratos/adaptadores remotos preparados para Firebase (`NoOpCloudDataSource` / placeholders) y repositorios (`FinanceRepository.kt`, `StockSimulatorRepository.kt`, `CalendarTaskRepository.kt`, `DashboardRepository.kt`).
  - `worker/`: `TaskReminderWorker.kt`, `CloudSyncWorker.kt` y `ReminderScheduler.kt`.
  - `security/`: `BiometricAuthManager.kt` y `SessionLockViewModel.kt`.
  - `viewmodel/`: `HomeViewModel.kt`, `FinanceViewModel.kt`, `StockSimulatorViewModel.kt` y `CalendarTaskViewModel.kt` (exponiendo `StateFlow` inmutables; sin acceso directo a DAOs, Retrofit ni SDK/DTOs de Firebase).
  - `ui/`: `theme/` (`Color.kt`, `Theme.kt`, `Type.kt`), `navigation/` (`HomEconNavHost.kt` y `AdaptiveNavigationScaffold.kt`), componentes compartidos (`AdaptiveComponents.kt`) y pantallas (`HomeScreen.kt`, `FinanceScreen.kt`, `StockSimulatorScreen.kt`, `CalendarScreen.kt`), manteniendo las vistas puras de negocio y sin llamadas directas a datos.

## 3. Normas de Ejecución y Código Limpio
- **Ejecución estricta por fase:** Ejecuta **únicamente** la fase indicada en el turno actual; no crees archivos, clases ni lógica de fases posteriores ni añadas dependencias no solicitadas.
- **Lectura mínima:** Inspecciona solo los archivos necesarios para el turno actual.
- **Código limpio y comentarios <= 100 caracteres:** Escribe código directo, concreto y sin sobreingeniería. Todo comentario en el código debe tener **como máximo 100 caracteres** y explicar el *porqué* o una restricción técnica.
- **MVVM estricto:** `Composable` -> `ViewModel` (`StateFlow` / eventos) -> `Repository` -> `LocalDataSource` (Room SQLite) / `RemoteDataSource` (Retrofit o contrato Firebase).

## 4. Fases de Trabajo
1. **Fase 1 — Módulo Base `:app`, Gradle Compacto, Tema Material 3 y `NavHost` Adaptativo:** Configura `settings.gradle.kts` solo con `:app`, `libs.versions.toml`, `build.gradle.kts`, `gradle.properties`, `app/build.gradle.kts`, `AndroidManifest.xml`, `HomEconApplication.kt`, `MainActivity.kt`, tema claro/oscuro (`values` y `values-night`), `AdaptiveNavigationScaffold.kt` y `HomEconNavHost.kt`. elimina submódulos previos no usados  si existen.
2. **Fase 2 — Modelos, Persistencia SQLite/Room y Base Preparada para Firebase (`model/` y `data/`):** Define modelos y `SyncStatus`, `HomEconDatabase` (entidades, DAOs y acceso local *offline-first*) y contratos/adaptadores remotos listos para futura Firebase sin acoplar `ViewModel` ni UI.
3. **Fase 3 — Seguridad Biométrica, Segundo Plano y Red SIS (`security/`, `worker/` y `data/`):** Implementa `BiometricAuthManager` y `SessionLockViewModel`, `TaskReminderWorker`, `CloudSyncWorker`, `ReminderScheduler` (`POST_NOTIFICATIONS`) y cliente `Retrofit` para cotizaciones SIS con manejo offline/errores.
4. **Fase 4 — Repositorios y `ViewModel`s MVVM (`data/` y `viewmodel/`):** Implementa los repositorios y `ViewModel`s (`StateFlow`) para Inicio, Finanzas, Simulador SIS y Calendario/Tareas.
5. **Fase 5 — Pantallas Compose y Adaptabilidad Móvil/Tablet (`ui/`):** Implementa `HomeScreen`, `FinanceScreen`, `StockSimulatorScreen` y `CalendarScreen` con soporte para `BottomNavigationBar` en móvil, `NavigationDrawer` y vista *Máster-Detalle* en tablet, y *touch targets* de `48x48 dp`.

## 5. Formato de Cierre
Al terminar la fase pedida, entrega únicamente:
1. **Archivos creados/modificados** (rutas exactas).
2. **Resumen técnico breve** (decisiones y contratos clave).
3. **Estado / Pendiente** (qué queda para la siguiente fase o incidencias).

Ejecuta únicamente la **Fase 1** y detente al terminar.
````

</details>

<details>
<summary>Prompt 8 — Consolidación en `:app` (Fase 2)</summary>

````text
Sigue con la fase 2
````

</details>

<details>
<summary>Prompt 9 — Consolidación en `:app` (Fase 3)</summary>

````text
Continua con la fase 3
````

</details>

<details>
<summary>Prompt 10 — Consolidación en `:app` (Fases 4 y 5)</summary>

````text
continua con la fase 4 y 5
````

</details>

<details>
<summary>Prompt 11 — TopBar AMERICANA BT, centrado de pantallas de PIN y diagnóstico de Google Calendar</summary>

````text
Trabaja en el proyecto Android **HomEcon** (módulo `:app`, Kotlin, Jetpack Compose, Material 3, Room, WorkManager, BiometricPrompt) manteniendo estrictamente la arquitectura MVVM, sin añadir código anticipado no solicitado y respetando el límite de **máximo 100 caracteres por comentario** en todos los archivos modificados o creados.

Aplica estos tres cambios manteniendo intacta la lógica de negocio existente:

1. **Tipografía "AMERICANA BT" con sombra y mayor tamaño en la TopBar**:
   - Revisa `app/src/main/res/font/` (o crea la carpeta si no existe) y `ui/theme/Type.kt`, `ui/navigation/AdaptiveNavigationScaffold.kt` y `ui/navigation/HomEconNavHost.kt`.
   - Configura una `FontFamily` para **AMERICANA BT** (usando el recurso de fuente `americana_bt` si ya está en `res/font/` o dejando un helper/recurso listo y documentado con comentario <= 100 chars si falta el archivo `.ttf`/`.otf` en el workspace).
   - En la `TopAppBar` (móvil, tablet y pantallas amplias), haz que el título **HomEcon** use la fuente AMERICANA BT, un tamaño de letra mayor (por ejemplo `28.sp`–`32.sp` o `headlineSmall`/`headlineMedium` ajustado para ocupar presencia clara en la barra sin desbordar ni recortarse) y un sombreado de letra (`Shadow` en `TextStyle` con offset sutil y color contrastado).

2. **Centrado de las pantallas de creación de usuario y de ingreso de PIN**:
   - Revisa `ui/OnboardingPinScreen.kt` y `MainActivity.kt` (donde se renderizan `OnboardingPinScreen` y `PinUnlockScreen`).
   - Centra tanto vertical como horizontalmente el contenido principal de ambas pantallas dentro del `Box`/`Column` ocupando `fillMaxSize()`, con un ancho máximo cómodo (por ejemplo `widthIn(max = 420.dp)` o `fillMaxWidth(0.92f)`) para que se vean equilibradas tanto en móvil como en tablet, manteniendo `48.dp` de área táctil mínima en botones y campos accesibles.

3. **Comprobación y diagnóstico de conectividad con Google Calendar**:
   - Revisa `data/remote/GoogleCalendarSyncAdapter.kt`, `data/CalendarTaskRepository.kt`, `data/CalendarTaskViewModel.kt`, `ui/CalendarScreen.kt` y `AndroidManifest.xml`.
   - Añade un mecanismo claro para comprobar el estado/conectividad con Google Calendar (por ejemplo, comprobar disponibilidad del proveedor/permisos/estado de conexión en el adaptador y exponer un estado de conectividad en `CalendarTaskViewModel` / `CalendarScreen` cuando el interruptor opcional de Google Calendar esté activo o al comprobar la conexión).
   - No rompas el comportamiento *opt-in* ni el modo *offline* local en Room: si no hay conectividad, permisos o configuración activa de Google Calendar, informa de forma clara y amigable en la UI sin lanzar excepciones no controladas.

Al terminar, resume qué archivos has tocado, qué falta (si algún archivo de fuente `americana_bt` o credencial/SDK de Google Calendar requiere acción manual) y cómo probar cada punto en el emulador.
````

</details>

<details>
<summary>Prompt 12 — Eliminación de Google Calendar y calendario 100 % local</summary>

````text
Trabaja en el proyecto Android **HomEcon** (módulo `:app`, Kotlin, Jetpack Compose, Material 3, Room, WorkManager) manteniendo estrictamente la arquitectura MVVM, sin añadir código anticipado no solicitado y respetando el límite de **máximo 100 caracteres por comentario** en todos los archivos modificados o creados.

Elimina por completo cualquier rastro, archivo, clase, interfaz, parámetro, función o control de UI relacionado con **Google Calendar**, dejando toda la gestión de tareas y recordatorios 100 % en local:

1. **Archivos y contratos de Google Calendar:**
   - Busca en todo el proyecto archivos o símbolos relacionados con Google Calendar (como `GoogleCalendarSyncAdapter`, `NoOpGoogleCalendarSyncAdapter` o similares).
   - Elimina los archivos exclusivos de Google Calendar y borra cualquier referencia, importación, propiedad o llamada a ellos en `HomEconApplication`, `CalendarTaskRepository`, `CalendarTaskViewModel`, `CalendarScreen` o cualquier otro archivo del módulo `:app`.

2. **Repositorio y ViewModel del calendario (`CalendarTaskRepository` y `CalendarTaskViewModel`):**
   - Elimina parámetros, argumentos o lógica condicional asociada a sincronizar o comprobar conectividad con Google Calendar (por ejemplo `syncWithGoogleCalendar` o estados de conexión a Google Calendar).
   - Mantén intacto el flujo local: guardar y actualizar tareas en Room (`CalendarLocalDataSource`), programar/cancelar recordatorios locales con `ReminderScheduler` / `WorkManager` y conservar el estado de sincronización local existente del proyecto (`SyncStatus` / `SyncBadgeStatus`).

3. **Interfaz de usuario (`CalendarScreen`):**
   - Elimina el interruptor (*Switch*) o cualquier opción/aviso de sincronización o conectividad con Google Calendar en el formulario de creación/edición de tareas.
   - Mantén la selección de fecha, hora y minuto, prioridad, notas, recordatorio local y la vista adaptativa maestro-detalle.

4. **Limpieza final y verificación:**
   - Revisa `AndroidManifest.xml`, `build.gradle.kts` y `libs.versions.toml` para asegurarte de que no haya permisos, dependencias ni configuraciones huérfanas añadidas específicamente para Google Calendar.
   - Verifica que el proyecto compile sin referencias sin resolver ni avisos residuales de Google Calendar.

Al terminar, resume qué archivos se eliminaron o modificaron y confirma que el calendario opera exclusivamente en local.
````

</details>
