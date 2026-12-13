# Roadmap del frontend de CUSTOS

Orden de trabajo del frontend Android. Cada tarea es pequeña y se hace en la rama del autor (`AGENTS.md` §5). **Marca la casilla al terminar**, en el mismo commit que la tarea.

Leyenda de tareas: ☐ pendiente · ☑ hecho · 🔒 necesita una decisión o aprobación antes de empezar
Leyenda de estado: ✅ confirmado · 🟡 provisional · ⏳ pendiente

> **Modo aprendizaje:** las tareas de interfaz (pantallas, componentes, tema, navegación) las implementa **el desarrollador**. Los agentes explican, orientan y revisan (`AGENTS.md` §1). Solo el desarrollador marca como hechas sus tareas.

---

## Estado actual y siguiente sesión

> **Léela al empezar cada sesión** (con cualquier agente y desde cualquier ordenador). **Actualízala al terminar** cada bloque de trabajo relevante. Es un resumen: el detalle está en las secciones siguientes y en los demás documentos de `docs/`.

**Última actualización:** 13/12/2026, al cerrar la fase de documentación.

**Trabajo completado**
- Documentación base: `AGENTS.md`, `CLAUDE.md`, `docs/FRONTEND.md`, `DESIGN_SYSTEM.md`, `ONBOARDING.md`, `ACCESO.md` y este roadmap. Publicada en la rama `ivan` (sin PR a `main` todavía).
- Valores de Figma del onboarding extraídos y confirmados por diseño (tareas F1-1 y O-1).
- Todavía **no hay código Android**: `frontend/` solo tiene los paquetes vacíos.

**Decisiones confirmadas ✅:** C-1 a C-8. Destacan el tema solo oscuro, los textos y las animaciones del onboarding, el indicador con separación de 6 dp, Google como único proveedor externo y la nomenclatura `Tutor` (código) / "Administrador" (interfaz).

**Decisiones provisionales 🟡:** P-0 (arquitectura Firebase + backend propio), P-1 (correo y contraseña) y P-2 (configuración del proyecto Android).

**Pendientes ⏳:** D-1 a D-6. En la práctica: aprobar la autenticación, las dependencias de Firebase, el cliente HTTP, la persistencia de la sesión, cotejar el acceso con Figma y el diseño del panel.

**Bloqueos actuales**
- **D-1:** la arquitectura de autenticación está pendiente de aprobación del equipo. Bloquea la integración (A-7), no la maquetación de las pantallas.
- **D-5:** el MCP de Figma está en el límite de llamadas del plan Starter. Bloquea A-1 (cotejar `ACCESO.md`). Alternativa: Dev Mode a mano.
- **Ninguno bloquea la Fase 0.**

**Siguiente tarea exacta: Fase 0, preparación del proyecto Android y aprendizaje de Kotlin**
1. **F0-1:** el desarrollador crea el proyecto en Android Studio con la plantilla *Empty Activity (Compose)*.
   - Ubicación: `frontend/`.
   - Paquete: `es.dam.controlparental`.
   - `minSdk` 26 y Kotlin DSL.
   - Antes de crearlo, se confirma P-2.
2. **F0-2:** añadir las entradas de Android a `.gitignore`. Necesita aprobación (`CLAUDE.md` §3).
3. **F0-3:** compilar y arrancar en el emulador.
4. Mientras tanto, el agente explica la estructura generada (Gradle, `MainActivity`, `setContent`, `@Composable`, `@Preview`) y los fundamentos de Kotlin que aparezcan.

**Recordatorio:** modo aprendizaje activo. **El desarrollador programa; los agentes enseñan, orientan y revisan.** Sin código Kotlin no solicitado, sin dependencias, sin commits ni push sin permiso.

---

## Flujo de la app ✅

```
onboarding ──▶ bienvenida ──▶ login ──────────┐
                    │           └─▶ recuperación │
                    └──────▶ registro ─────────┴──▶ panel del administrador
```

El acceso está **reservado al adulto administrador** (el tutor).

## Decisiones

### Confirmadas ✅

| # | Decisión |
|---|---|
| C-1 | Tema solo oscuro (es lo que define el diseño). |
| C-2 | Textos del onboarding definitivos (`ONBOARDING.md` §2). |
| C-3 | Parámetros de animación del onboarding (`ONBOARDING.md` §4). |
| C-4 | Indicador de páginas con separación uniforme de 6 dp (`DESIGN_SYSTEM.md` §5). |
| C-5 | Las pantallas de acceso están diseñadas: bienvenida, login, registro y recuperación (Figma 62-116). |
| C-6 | La integración de la autenticación la hará **el compañero del equipo**. |
| C-7 | **Google** es el único proveedor externo previsto. |
| C-8 | Nomenclatura: **`Tutor`** como entidad de dominio en el código (como en el backend); **"Administrador"** en la interfaz para el rol del adulto. No se renombran entidades existentes. |

### Provisionales 🟡

| # | Decisión | Hasta cuándo |
|---|---|---|
| P-0 | **Arquitectura de autenticación:** Firebase Authentication autentica; el backend y la base de datos propios de Custos se mantienen; el backend verifica los tokens de Firebase y asocia el UID al `Tutor` correspondiente | Hasta que la apruebe el equipo (D-1) |
| P-1 | Acceso con correo y contraseña | Hasta acordar la integración |
| P-2 | Configuración del proyecto: `minSdk` 26, paquete `es.dam.controlparental`, Kotlin DSL (`FRONTEND.md` §1) | Hasta crear el proyecto (Fase 0) |

### Pendientes ⏳

| # | Decisión | Afecta a | Quién decide |
|---|---|---|---|
| D-1 | **Aprobar la propuesta P-0.** Si se aprueba, queda por decidir qué pasa con el login y el registro propios del backend (`POST /api/tutores/login`, `POST /api/tutores`) y dónde se guarda el UID de Firebase. Mientras tanto, **no se modifican ni eliminan** esos endpoints ni la base de datos. | Fases 3-4, backend | Equipo |
| D-2 | Dependencias de Firebase (BoM de Firebase, plugin `google-services`, Credential Manager para Google) y si `google-services.json` se versiona en el repo (no es una contraseña, pero identifica el proyecto de Firebase; el equipo debe decidirlo) | Fase 3 | Compañero responsable de Firebase |
| D-3 | Cliente HTTP para el resto de la API del backend (propuesta: Retrofit + kotlinx.serialization) | Fase 4 | Equipo |
| D-4 | Persistencia de la sesión: con Firebase, la sesión la gestiona su SDK. Queda por decidir si hace falta guardar algo más (por ejemplo, "onboarding visto" en DataStore) | Fases 3-4 | Equipo |
| D-5 | Cotejar `ACCESO.md` con Figma (62-129 a 62-350) | Fase 3 | Cuando el MCP de Figma tenga cupo, o en Dev Mode |
| D-6 | Contenido del **panel del Administrador** (no hay diseño enlazado todavía) | Fase 4 | Diseño |

## Fase 0 — Preparación del proyecto

- ☐ 🔒 F0-1. Crear el proyecto Gradle en `frontend/` con la plantilla *Empty Activity (Compose)*, respetando los paquetes existentes (P-2).
- ☐ F0-2. Añadir las entradas de Android a `.gitignore` (`.gradle/`, `build/`, `local.properties`, `captures/`, `*.apk`).
- ☐ F0-3. Comprobar que `./gradlew assembleDebug` compila y la app arranca en el emulador.
- ☐ F0-4. Actualizar `frontend/README.md` con cómo abrir y ejecutar el proyecto.

## Fase 1 — Base del sistema de diseño

- ☑ F1-1. Documentar en `DESIGN_SYSTEM.md` los valores de Figma del onboarding.
- ☐ F1-2. Crear `ui/theme/Color.kt`, `Type.kt`, `Dimens.kt` y `Theme.kt` (`CustosTheme`, solo `darkColorScheme`).
- ☐ F1-3. Añadir la fuente **Sora** (Regular, SemiBold, Bold) a `res/font/`.
- ☐ F1-4. `CustosApp.kt` + `navigation/` con un `NavHost` mínimo según el flujo de la app, con pantallas placeholder.

## Fase 2 — Onboarding
Especificación: `ONBOARDING.md`

- ☑ O-1. Documentar en `ONBOARDING.md` los textos y las animaciones (confirmados por diseño).
- ☐ O-2. Añadir los textos a `strings.xml`. Exportar de Figma el isotipo, la flecha y las ilustraciones **por capas** (`ONBOARDING.md` §4) a `res/drawable/`.
- ☐ O-3. Componentes `CustosLogo`, `CustosPrimaryButton`, `CustosTextButton`, `CustosIlustracion` y `PageIndicator`, con previews.
- ☐ O-4. `OnboardingPagina` (una página, ilustración estática) con preview.
- ☐ O-5. `OnboardingScreen` con `HorizontalPager` (300 ms), indicador, Omitir, Siguiente/Empezar y Atrás.
- ☐ O-6. Animaciones de entrada de las 3 ilustraciones (450 ms), según `ONBOARDING.md` §4, validadas visualmente.
- ☐ O-7. Conectar con la navegación: "Empezar"/"Omitir" llevan a la **bienvenida** y se limpia la pila.
- ☐ O-8. Revisar los criterios de aceptación de `ONBOARDING.md` §5.

## Fase 3 — Acceso del administrador
Diseño: Figma [62-116](https://www.figma.com/design/vlBi3SqYfSgc1SwcOkDBUG?node-id=62-116)

Reparto: **la interfaz** la hace el desarrollador; **la integración con Firebase Authentication**, el compañero (C-6). Las pantallas se pueden maquetar antes de tener Firebase, con callbacks vacíos y previews.

Especificación: `ACCESO.md` (⏳ pendiente de cotejar con Figma).

- ☐ 🔒 A-1. Cotejar `ACCESO.md` y los tokens de los campos en `DESIGN_SYSTEM.md` con Figma (D-5).
- ☐ A-2. Componentes de formulario: `CustosTextField`, `CustosPasswordField`, botón "Continuar con Google" (según el diseño).
- ☐ A-3. Pantalla de **bienvenida** con navegación a login y registro.
- ☐ A-4. Pantalla de **login**: UI con estados (vacío, cargando, error), `LoginUiState` + `LoginViewModel`, con tests del ViewModel.
- ☐ A-5. Pantalla de **registro**: UI, estado y validaciones de formulario, con tests.
- ☐ A-6. Pantalla de **recuperación** de contraseña. 🟡 Depende de que se mantenga el acceso con correo y contraseña (P-1).
- ☐ 🔒 A-7. Integración de la autenticación según lo aprobado en D-1 (compañero; D-1, D-2).
- ☐ A-8. Navegar al panel del administrador tras acceder, limpiando la pila de acceso.

## Fase 4 — Sesión y panel (siguientes pasos)

- ☐ 🔒 S-1. Destino inicial dinámico: onboarding, bienvenida o panel, según si el onboarding se vio y si hay sesión de Firebase (D-4).
- ☐ S-2. Cerrar sesión.
- ☐ 🔒 S-3. Panel del administrador (D-6).
- ☐ 🔒 S-4. Cliente HTTP para la API del backend, autenticado según lo decidido en D-1 (D-3).

## Fase 5 — Funcionalidad principal (visión, se detallará más adelante)

Dependen de nuevos endpoints del backend y de nuevos diseños de Figma:

- Lista de menores y alta y edición de un menor (`/api/menores`).
- Configuración del menor: tiempo entre semana y en fin de semana, máximo de minutos ganados, minutos por acierto, modalidad y origen de las preguntas.
- Repositorios de preguntas (propias / IA / mixtas).
- Estadísticas de uso.
- Lado del menor: responder preguntas y ver los minutos ganados. Requiere decidir si es la misma app con otro modo o una app aparte.
- Bloqueo real de apps (`UsageStatsManager`, servicio de accesibilidad…). Es técnicamente complejo y **requiere un análisis propio**.

---

## Cómo usar este roadmap

1. Coge la **primera tarea ☐ sin 🔒** de la fase actual.
2. Si tiene 🔒, resuelve antes la decisión con el equipo.
3. Sigue el flujo de `AGENTS.md` §3: analizar → proponer → implementar → revisar. En las tareas de interfaz, **implementa el desarrollador** y el agente acompaña.
4. Al terminar, márcala ☑ en la misma PR.
