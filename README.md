# ReservasStyle — Sistema de Citas para Barbería

App Android (Kotlin + Jetpack Compose) para gestionar citas de una barbería,
con login funcional contra una API real, menú principal con navegación por
rol, administración de usuarios, y una interfaz complementaria para Wear OS.

Proyecto escolar — arquitectura simple e intencionalmente sin librerías de
inyección de dependencias pesadas (Hilt/Koin), pero organizada para que
crecer con lógica de negocio real sea mecánico.

---

## 1. Tecnologías utilizadas

| Categoría | Tecnología |
|---|---|
| Lenguaje | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Navegación | Navigation Compose |
| Estado / MVVM | ViewModel + StateFlow + Coroutines |
| Networking | Retrofit2 + OkHttp (logging interceptor) + Gson |
| Persistencia de sesión | SharedPreferences (token JWT, email, rol) |
| Inyección de dependencias | Manual (`AppContainer`), sin Hilt/Koin |
| Interfaz de reloj | Wear OS (Wear Compose: Material, Foundation, Navigation) |
| Backend consumido | API REST en **ASP.NET Core 8 (.NET)** — proyecto aparte, no incluido en este repo |
| Build system | Gradle con Kotlin DSL (`build.gradle.kts`) |
| Android Gradle Plugin | 9.2.0 (Kotlin integrado — "Built-in Kotlin", sin plugin `kotlin-android` separado) |
| Kotlin / Compose Compiler | 2.2.10 |
| Gradle Wrapper | 9.4.1 |
| compileSdk / targetSdk | 36 (Android 16 "Baklava") |
| minSdk | 24 (teléfono) / 30 (Wear OS) |
| IDE recomendado | Android Studio Panda 4 o superior |

---

## 2. Estructura del proyecto

Proyecto multi-módulo:

```
ReservasStyleProject/
├── app/     → módulo de teléfono (login, menú, Citas, Servicios, Usuarios)
└── wear/    → módulo de Wear OS (solo diseño ejecutable, sin lógica)
```

### Módulo `app`

```
com.reservasstyle.app
│
├── BarberiaApplication.kt     Crea el AppContainer una sola vez al iniciar
├── MainActivity.kt            Activity única, monta el NavGraph
│
├── di/
│   └── AppContainer.kt        DI manual: SessionManager, ApiService y repositorios
│
├── data/
│   ├── remote/
│   │   ├── ApiService.kt      Endpoints Retrofit (reales + próximos comentados)
│   │   ├── RetrofitClient.kt  Construye el cliente HTTP (BASE_URL aquí)
│   │   ├── AuthInterceptor.kt Agrega el JWT a cada request automáticamente
│   │   └── dto/                AuthDtos, CitaDtos, ServicioDtos, UsuarioDtos
│   ├── repository/
│   │   ├── RepoResult.kt        Success/Error genérico + manejo de errores
│   │   ├── AuthRepository.kt    Login
│   │   ├── CitaRepository.kt    Citas (listar/eliminar)
│   │   ├── ServicioRepository.kt Servicios (listar)
│   │   └── UsuarioRepository.kt Usuarios (listar)
│   └── session/
│       └── SessionManager.kt   Persiste token + email + rol
│
├── domain/
│   └── model/UserRole.kt       Enum ADMINISTRADOR / OPERADOR + UserSession
│
└── ui/
    ├── theme/                  Color.kt, Theme.kt, Type.kt
    ├── common/                 UiState, UiStateContent, GenericViewModelFactory
    ├── navigation/             Screen.kt, NavGraph.kt
    ├── login/                  LoginScreen + LoginViewModel (funcional)
    ├── main/                   MainScreen (Scaffold + BottomNavigation por rol)
    ├── home/                   Dashboard (UI)
    ├── citas/                  Lista de citas (datos reales de la API)
    ├── servicios/               Catálogo de servicios (datos reales de la API)
    └── usuarios/                Administración de usuarios (solo rol Administrador)
```

### Módulo `wear`

```
com.reservasstyle.wear.presentation
├── MainActivity.kt
├── theme/WearTheme.kt
├── navigation/WearNavGraph.kt   SwipeDismissableNavHost
└── citas/                       Lista + detalle de citas (mock, solo UI)
```

---

## 3. Requisitos previos

- **Android Studio Panda 4** (o compatible con AGP 9.2 / Gradle 9.4.1+).
- **JDK 17+** (Android Studio ya trae uno propio integrado).
- Un **emulador** de teléfono (API 24+) y, opcionalmente, uno de **Wear OS**
  (Tools > Device Manager, si no tienes uno creado).
- La **API backend corriendo** (`ApiReservasStyle`, ASP.NET Core 8):
  ```
  dotnet run --launch-profile http
  ```
  por defecto queda escuchando en `http://localhost:5158`.

---

## 4. Cómo levantar el proyecto

1. Descomprime el proyecto en una ruta **corta** (ej. `C:\RS\`), para evitar
   errores de "ruta demasiado larga" en Windows.
2. Abre Android Studio → **File > Open** → selecciona la carpeta
   `ReservasStyleProject` (la que contiene `settings.gradle.kts`).
3. Si es la primera vez que abres un proyecto así (sin pasar por el wizard),
   crea el archivo `local.properties` en la raíz con la ruta a tu SDK:
   ```
   sdk.dir=C:/Users/TU_USUARIO/AppData/Local/Android/Sdk
   ```
   (Android Studio > Settings > Languages & Frameworks > Android SDK, ahí
   ves la ruta exacta si no la sabes.)
4. Espera el **Gradle Sync** (la primera vez descarga dependencias, tarda
   unos minutos).
5. Corre tu API backend (paso 3 de la sección anterior).
6. Selecciona el módulo `app` en el selector de "Run Configuration" y dale ▶️
   sobre un emulador de teléfono.
7. Para el reloj: cambia el selector a `wear` y ejecútalo sobre un emulador
   de Wear OS.

---

## 5. Conexión con la API

Todo lo relacionado a la conexión vive en `data/remote/`:

- **`RetrofitClient.kt`** — define `BASE_URL`. Por defecto:
  ```kotlin
  const val BASE_URL = "http://10.0.2.2:5158/"
  ```
  `10.0.2.2` es el alias que usa el **emulador** para llegar al `localhost`
  de tu PC. Cámbialo según el caso:

  | Situación | BASE_URL |
  |---|---|
  | Emulador + API en tu misma PC | `http://10.0.2.2:5158/` (ya configurado) |
  | Celular físico + API en tu PC (misma red) | `http://<IP-de-tu-PC>:5158/` |
  | API desplegada (Render, Azure, etc.) | `https://tu-api.dominio.com/` |

- **`ApiService.kt`** — declara los endpoints ya conectados: `login`,
  `getCitas`, `getServiciosDetalle`, `getUsuarios`, `deleteCita`; y deja
  comentados (con su firma exacta) los que faltan implementar (crear/editar
  cita, servicio, usuario), para agregarlos cuando exista el formulario.
- **`AuthInterceptor.kt`** — agrega el token guardado en `SessionManager` a
  cada request automáticamente; no hay que tocar nada cuando protejas un
  endpoint nuevo con `[Authorize]` en el backend.
- **`AppContainer.kt`** (en `di/`) — arma el `ApiService` y reparte los
  repositorios; se crea una sola vez en `BarberiaApplication`.

Para depurar: filtra **Logcat** por `OkHttp` en Android Studio — el logging
interceptor ya está activo y muestra cada request/response completo.

---

## 6. Roles y acceso

El login identifica el rol del usuario autenticado (`idRol` que devuelve la
API) y `UserRole.fromIdRol()` lo traduce a `ADMINISTRADOR` u `OPERADOR`.

- **Administrador**: ve Home, Citas, Servicios **y** Usuarios.
- **Operador**: ve Home, Citas y Servicios (sin acceso a Usuarios).

⚠️ Verifica que el mapeo `1 = Administrador`, `2 = Operador` en
`UserRole.kt` coincida con tu tabla `Roles` real; si no, ajústalo ahí.

---

## 7. Qué es funcional y qué falta

| Pantalla / pieza | Estado |
|---|---|
| Login | **Funcional**, consume la API real y guarda token + rol |
| JWT en cada request | **Funcional** (automático vía `AuthInterceptor`) |
| Menú principal | **Funcional** (navegación + filtrado por rol) |
| Home | Solo UI (dashboard con datos de ejemplo) |
| Citas (listar) | **Funcional**, `GET /api/Cita` real |
| Citas (crear/editar/eliminar) | Repositorio y endpoint listos; falta el formulario |
| Servicios (listar) | **Funcional**, `GET /api/Servicios/detalle` real |
| Servicios (crear/editar) | Endpoint es multipart; falta implementarlo |
| Usuarios (listar) | **Funcional**, `GET /api/Auth/Usuarios`, solo Admin |
| Usuarios (crear) | Endpoint documentado (`/api/Auth/register`), no implementado |
| Usuarios (editar/eliminar) | La API no expone estos endpoints todavía |
| Interfaz Wear OS | Solo diseño ejecutable, datos de ejemplo (según alcance pedido) |

---

## 8. Cómo agregar lógica nueva a una pantalla

Ejemplo: "crear cita" en `CitasScreen`.

1. En `ApiService.kt`, descomenta/declara `crearCita(dto: CitaRequest)`.
2. En `CitaRepository.kt`, agrega
   `suspend fun crearCita(dto: CitaRequest) = safeApiCall { apiService.crearCita(dto) }`.
3. En `CitasViewModel.kt`, agrega una función que llame al repositorio y
   luego refresque la lista (`cargarCitas()`).
4. En `CitasScreen.kt`, agrega el formulario/diálogo que invoque esa función.

El mismo patrón aplica para Servicios y Usuarios. El manejo de errores,
estados de carga y el token ya están resueltos una sola vez
(`RepoResult` / `safeApiCall` / `UiState` / `AuthInterceptor`), así que
agregar pantallas nuevas es mecánico, no hay que reinventar nada de eso.

---

## 9. Trabajo en equipo con Git

Este proyecto ya incluye un `.gitignore` en la raíz. Cosas importantes para
todo el equipo antes de clonar/subir:

- ⚠️ **`local.properties` NUNCA se sube al repositorio** (está en el
  `.gitignore` a propósito). Contiene la ruta al SDK de Android de **tu**
  máquina — cada integrante del equipo tiene la suya distinta (rutas de
  Windows, Mac o Linux no coinciden).

  **Cada persona que clone el repo debe crear su propio `local.properties`**
  en la raíz del proyecto, con una sola línea:
  ```
  sdk.dir=C:/Users/TU_USUARIO/AppData/Local/Android/Sdk
  ```
  (o la ruta que le muestre su propio Android Studio en
  **Settings > Languages & Frameworks > Android SDK**).

  Si alguien del equipo abre el proyecto y le sale el error
  `SDK location not found`, es exactamente por esto — no es un bug del
  proyecto, es un paso manual que le toca a cada quien la primera vez.

- La carpeta `.idea/` tampoco se sube (configuración local del IDE de cada
  quien). Si ya la subieron por error antes de tener este `.gitignore`,
  hay que sacarla del control de versiones con:
  ```
  git rm -r --cached .idea
  ```

- Las carpetas `build/` de `app` y `wear` tampoco se suben (se regeneran
  solas al compilar); si ya estaban trackeadas, igual:
  ```
  git rm -r --cached app/build wear/build
  ```

---

## 10. Notas y limitaciones conocidas

- **Nombre de la app**: se cambia en `android:label` dentro de
  `app/src/main/AndroidManifest.xml` (y `wear/.../AndroidManifest.xml` para
  el reloj). Si el nombre lleva `&`, escríbelo como `&amp;` (XML no acepta
  `&` suelto).
- **Fechas/horas de Citas**: `fecha`, `horaInicio`, `horaFin` llegan como
  `String` sin parsear a propósito, para decidir el formato al implementar
  la UI de detalle/edición.
- **Nombre del cliente en Citas**: se muestra `Cliente #idCliente` porque el
  backend no incluye el nombre en `GET /api/Cita`. Se puede resolver
  cruzando contra `UsuarioRepository.getUsuarios()`, o pidiendo al backend
  un endpoint con el join ya hecho (como se hizo para Servicios con
  `/detalle`).
- **HTTP sin cifrar en desarrollo**: `network_security_config.xml` permite
  tráfico sin HTTPS solo para `10.0.2.2` y `localhost` (uso exclusivo de
  desarrollo local). Si despliegas la API con HTTPS, puedes quitar esa
  configuración del manifest.
