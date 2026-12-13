# Frontend de CUSTOS — Arquitectura y convenciones

App Android en **Kotlin + Jetpack Compose**. Este documento dice **cómo** se construye el frontend. El **qué** y el **cuándo** están en `ROADMAP_FRONTEND.md`.

> Estado actual: `frontend/` solo contiene los paquetes vacíos (`ui/screens`, `ui/viewmodel`, `data/remote`, `data/repository`). Todavía no existe el proyecto Gradle. Crearlo es la Fase 0 del roadmap.

---

## 1. Stack

| Pieza | Elección | Por qué |
|---|---|---|
| Lenguaje | Kotlin | Objetivo del proyecto. |
| UI | Jetpack Compose + **Material 3** | UI declarativa y estándar actual de Android. Material 3 nos da el tema (`MaterialTheme`) sobre el que montamos el diseño de Figma. |
| Gestión de versiones | Compose **BOM** + `gradle/libs.versions.toml` | Alinea las versiones de Compose y deja todas las versiones en un solo archivo. |
| Estado | `ViewModel` + `StateFlow` + corrutinas | Lo recomendado por Android. No hace falta ninguna librería extra. |
| Navegación | Navigation Compose | Librería oficial. Es suficiente para el número de pantallas que tendrá la app. |
| Paginado del onboarding | `HorizontalPager` (`androidx.compose.foundation`) | Ya viene con Compose, así que no añade ninguna dependencia. |
| Inyección de dependencias | **Manual** (sin Hilt ni Koin) | Con pocas pantallas, Hilt añade complejidad sin beneficio claro. Se reevaluará si crece la app. |
| Autenticación | **Firebase Authentication** 🟡 propuesta pendiente de aprobación (Google como único proveedor externo ✅; correo y contraseña 🟡 provisional) | La integración es responsabilidad del **compañero**. Ver `ROADMAP_FRONTEND.md`, P-0 y D-1. |

### Dependencias que se añadirán más adelante, cuando haga falta
Ninguna se instala todavía. Cada una se justifica y se aprueba en su fase (ver `AGENTS.md`, sección 4):

| Dependencia | Fase | Para qué | Estado |
|---|---|---|---|
| Firebase BoM + `firebase-auth` + plugin `google-services` | Acceso (Fase 3) | Login, registro y recuperación | 🟡 pendiente de aprobar la arquitectura (D-1); configuración ⏳ (compañero) |
| Credential Manager (`androidx.credentials` + Google ID) | Acceso (Fase 3) | Inicio de sesión con Google | ⏳ a confirmar por el compañero |
| DataStore Preferences | Fase 4 | Recordar que el onboarding ya se ha visto | 🟡 |
| Cliente HTTP (Retrofit + kotlinx.serialization) | Fase 4 | Resto de la API del backend | 🟡 propuesta |
| `core-splashscreen` | Opcional | Splash nativa coherente con Android 12+ | 🟡 |

### Configuración del proyecto (propuesta, a confirmar en la Fase 0)
- Proyecto Gradle dentro de `frontend/`, con un solo módulo `app`.
- `namespace` y `applicationId`: `es.dam.controlparental`, el mismo paquete que ya existe en el repo y que usa el backend.
- `minSdk` 26 (Android 8.0) y `targetSdk`/`compileSdk` en la última estable que ofrezca Android Studio.
- Scripts en **Kotlin DSL** (`.kts`).
- Versiones: las estables que proponga la plantilla *Empty Activity (Compose)* de Android Studio, fijadas en `libs.versions.toml`.
- Añadir a `.gitignore` las entradas de Android: `.gradle/`, `build/`, `local.properties`, `*.apk`, `captures/`.

## 2. Estructura de carpetas

Se **respeta la estructura acordada** (`ui/screens`, `ui/viewmodel`, `data/...`) y solo se añade lo imprescindible: `theme`, `components` y `navigation`.

```
frontend/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle/libs.versions.toml
└── app/
    ├── build.gradle.kts
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── res/
        │   │   ├── drawable/        ← ilustraciones e iconos (VectorDrawable)
        │   │   ├── font/            ← tipografías de Figma
        │   │   └── values/strings.xml
        │   └── java/es/dam/controlparental/
        │       ├── MainActivity.kt          ← única Activity; solo llama a CustosApp()
        │       ├── CustosApp.kt             ← raíz Compose: CustosTheme + CustosNavHost
        │       ├── navigation/
        │       │   ├── Rutas.kt             ← destinos de la app
        │       │   └── CustosNavHost.kt     ← grafo de navegación
        │       ├── ui/
        │       │   ├── theme/               ← Color.kt, Type.kt, Dimens.kt, Theme.kt
        │       │   ├── components/          ← componentes reutilizables (CustosButton…)
        │       │   ├── screens/
        │       │   │   ├── onboarding/      ← OnboardingScreen.kt, OnboardingPagina.kt…
        │       │   │   ├── bienvenida/      ← BienvenidaScreen.kt
        │       │   │   ├── login/           ← LoginScreen.kt
        │       │   │   ├── registro/        ← RegistroScreen.kt
        │       │   │   ├── recuperacion/    ← RecuperacionScreen.kt
        │       │   │   └── panel/           ← PanelScreen.kt (panel del administrador)
        │       │   └── viewmodel/           ← LoginViewModel.kt, RegistroViewModel.kt…
        │       └── data/
        │           ├── remote/              ← cliente HTTP y DTOs de la API
        │           └── repository/          ← TutorRepository.kt…
        └── test/                            ← tests unitarios (ViewModels, repositorios)
```

> **Decisión abierta:** cuando haya varias pantallas, puede ser más cómodo tener el ViewModel junto a su pantalla (`ui/screens/login/LoginViewModel.kt`) en vez de en `ui/viewmodel/`. No se cambia sin acuerdo del equipo, porque la estructura actual ya está documentada en `frontend/README.md`.

### Qué va en cada capa

| Capa | Responsabilidad | No debe |
|---|---|---|
| `ui/screens` | Dibujar el estado y emitir eventos del usuario. | Llamar a la red ni contener reglas de negocio. |
| `ui/viewmodel` | Mantener el `UiState`, procesar eventos y llamar al repositorio. | Importar clases de Compose UI ni tener `Context` de Activity. |
| `ui/components` | Piezas visuales reutilizables y sin estado. | Conocer ViewModels ni la navegación. |
| `ui/theme` | Colores, tipografía, medidas y `CustosTheme`. | Tener lógica. |
| `navigation` | Rutas y `NavHost`. | Contener UI propia de las pantallas. |
| `data/remote` | Peticiones HTTP y DTOs, que reflejan los del backend. | Exponer DTOs a la UI directamente si no coinciden con lo que la UI necesita. |
| `data/repository` | Única puerta de la UI a los datos. Traduce errores HTTP a errores entendibles. | Conocer pantallas. |

## 3. Convenciones de nomenclatura

| Elemento | Convención | Ejemplo |
|---|---|---|
| Pantalla (composable de ruta) | `<Nombre>Screen` | `OnboardingScreen`, `LoginScreen` |
| Contenido sin ViewModel (previewable) | `<Nombre>Content` | `LoginContent` |
| ViewModel | `<Nombre>ViewModel` | `LoginViewModel` |
| Estado de pantalla | `<Nombre>UiState` (`data class`) | `LoginUiState` |
| Componente reutilizable | prefijo `Custos` | `CustosPrimaryButton`, `CustosTextField` |
| Repositorio | `<Entidad>Repository` | `TutorRepository` |
| DTO de red | igual que en el backend | `TutorLoginDto`, `TutorRespuestaDto` |
| Funciones de evento | `on<Accion>` | `onSiguienteClick`, `onUsuarioChange` |
| Recursos de texto | `snake_case` con prefijo de pantalla | `onboarding_1_titulo`, `login_boton_entrar` |
| Drawables | `ic_` para iconos, `ilustracion_` para ilustraciones | `ilustracion_onboarding_1` |
| Archivos | un composable público principal por archivo, con el mismo nombre | `LoginScreen.kt` |

Dominio en español (`usuario`, `contrasena`, `Menor`) y sufijos técnicos en inglés (`Screen`, `ViewModel`, `UiState`), igual que en `AGENTS.md`.

**Tutor / Administrador ✅:** en el código, el adulto es siempre la entidad **`Tutor`** (como en el backend: `TutorRepository`, `TutorRespuestaDto`). En los textos de la interfaz se le llama **"Administrador"**. No se renombran entidades existentes.

## 4. Estado: flujo unidireccional (UDF)

```
 Evento (click)  ──▶  ViewModel  ──▶  actualiza UiState (StateFlow)
       ▲                                      │
       └──────────  Screen dibuja  ◀──────────┘
```

Patrón base de cada pantalla:

```kotlin
// Ejemplo del patrón. Los campos reales del login saldrán del diseño de Figma (62-189).
data class LoginUiState(
    val email: String = "",
    val contrasena: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
)

// AutenticacionRepository encapsulará Firebase Auth (lo integra el compañero).
class LoginViewModel(private val repositorio: AutenticacionRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(valor: String) = _uiState.update { it.copy(email = valor, error = null) }
    // ...
}

@Composable
fun LoginScreen(viewModel: LoginViewModel, onLoginCorrecto: () -> Unit) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    LoginContent(estado = estado, onEmailChange = viewModel::onEmailChange /* ... */)
}

@Composable
fun LoginContent(estado: LoginUiState, onEmailChange: (String) -> Unit /* ... */) { /* UI pura */ }
```

Reglas:
- `UiState` **inmutable**: se actualiza con `copy()` y nunca se modifica en el sitio.
- La **Screen** conecta el ViewModel. El **Content** solo recibe datos y lambdas, así es fácil de previsualizar y testear.
- Los eventos de un solo uso, como "navegar tras el login", se resuelven pasando un callback (`onLoginCorrecto`) desde el `NavHost`, no guardando la navegación en el estado.
- Estado puramente visual (por ejemplo, si se ve la contraseña): `rememberSaveable` dentro del composable, sin pasar por el ViewModel.
- **Sin ViewModel cuando no hace falta:** el onboarding no tiene lógica de negocio hasta que se persista "ya visto". En su primera versión basta con el estado del `PagerState` (ver `ONBOARDING.md`).

## 5. Navegación

- Un único `NavHost` en `navigation/CustosNavHost.kt`. Las rutas se definen en `navigation/Rutas.kt`.
- Las pantallas **no reciben `NavController`**, sino callbacks (`onTerminar`, `onLoginCorrecto`). Así se pueden previsualizar y reutilizar.
- Flujo confirmado ✅:

```
onboarding ──(Empezar / Omitir)──▶ bienvenida ──▶ login ──────────┐
                                        │           └─▶ recuperación │
                                        └──────▶ registro ─────────┴──▶ panel del administrador
```
- Rutas propuestas 🟡: `onboarding`, `bienvenida`, `login`, `registro`, `recuperacion`, `panel`.
- Se limpia la pila con `popUpTo(...) { inclusive = true }` en dos momentos: al salir del onboarding (para que "Atrás" no vuelva a él) y al entrar en el panel (para que "Atrás" no vuelva al acceso).
- ⏳ El destino inicial (onboarding, bienvenida o panel) dependerá de si el onboarding ya se vio y de si hay sesión de Firebase. Va en la Fase 4 del roadmap.

## 6. Principios para Compose

1. **Composables sin estado por defecto.** Reciben datos y devuelven eventos (*state hoisting*).
2. **Siempre un `modifier: Modifier = Modifier`** como primer parámetro opcional de los componentes públicos, aplicado al elemento raíz.
3. **Nada de valores mágicos.** Colores, tipografía y medidas salen de `MaterialTheme` o de `ui/theme/Dimens.kt`. Nunca `Color(0xFF…)` dentro de una pantalla.
4. **Textos en `strings.xml`** con `stringResource(...)`. Facilita revisar los textos y traducir en el futuro.
5. **`@Preview` en cada pantalla y componente**, con fondo `CustosMarino` (la app solo tiene tema oscuro, ver `DESIGN_SYSTEM.md` §2).
6. **Accesibilidad:**
   - `contentDescription` en imágenes con significado (`null` si son decorativas).
   - Áreas táctiles de al menos 48 dp.
   - Probar con el tamaño de fuente grande del sistema.
7. **Animaciones con las APIs de Compose** (`animate*AsState`, `AnimatedVisibility`, `AnimatedContent`) antes que recurrir a librerías.
8. **Rendimiento razonable, sin obsesión:** `remember` para objetos costosos y `key` en listas. Optimizar solo si hay un problema medido.
9. **Edge-to-edge:** usar `Scaffold` o `WindowInsets` para respetar las barras del sistema.

## 7. Comunicación con el backend

- La API está en `backend/src/main/java/es/dam/controlparental/controller`. Sus DTOs (en `dto/`) son el contrato.
- URL base en desarrollo con el emulador: `http://10.0.2.2:8080/`. Desde el emulador, `10.0.2.2` es el `localhost` del PC.
- Como en desarrollo se usa `http`, hará falta un `network_security_config` que permita tráfico en claro **solo** para `10.0.2.2`. Nunca de forma global.
- Formato de error del backend: `{"error": "mensaje"}` con el código HTTP correspondiente (400, 401, 404, 409). El repositorio lo traduce a un mensaje de UI.
- **Autenticación (🟡 propuesta P-0, pendiente de aprobación):** Firebase Authentication autentica al adulto. El backend y la base de datos de Custos se mantienen. El backend verificaría el token de Firebase de cada petición y asociaría el UID al `Tutor` correspondiente.
- El backend ya tiene login y registro propios (`POST /api/tutores/login` y `POST /api/tutores`). **No se modifican ni eliminan.** Qué papel tendrán si se aprueba la propuesta se decide en D-1 del roadmap.

## 8. Tests

| Qué | Cómo | Obligatorio |
|---|---|---|
| ViewModels | JUnit + `kotlinx-coroutines-test`, con un repositorio falso escrito a mano | Sí, si tienen lógica |
| Repositorios / mapeo de errores | JUnit | Sí |
| Pantallas | `@Preview` y revisión visual | Sí |
| Interacción de UI | `compose-ui-test` | Solo en flujos críticos (login) |

Los tests van en `app/src/test/` (unitarios) y `app/src/androidTest/` (instrumentados).
