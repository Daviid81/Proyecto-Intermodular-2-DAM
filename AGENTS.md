# AGENTS.md — Guía para agentes IA en CUSTOS

Este archivo es la referencia común para **cualquier agente IA** (Codex, Claude Code u otros) que trabaje en este repositorio. Las personas del equipo también lo pueden usar como guía rápida.

> Si una instrucción de este archivo choca con una petición explícita de una persona del equipo, manda la petición de la persona. Pero el agente debe señalar el conflicto antes de actuar.

---

## 1. Qué es CUSTOS

CUSTOS es una app Android de control parental. Está pensada para que el **tutor** (padre o madre) gestione el uso de la tecnología del **menor**:

1. El tutor configura preguntas o retos y el tiempo de uso.
2. El menor responde las preguntas.
3. Cada acierto le da minutos de uso para determinadas apps o para el tiempo de pantalla.

Es un proyecto intermodular de 2.º de DAM. El objetivo incluye **aprender** mientras se desarrolla. Por eso el código y los cambios tienen que poder entenderse y explicarse.

### Modo aprendizaje (frontend)
En esta fase **el desarrollador escribe personalmente las interfaces** en Kotlin y Jetpack Compose: pantallas, componentes, tema y navegación. Los agentes **no programan el frontend por su cuenta**. Su papel es:

- **Explicar** conceptos de Kotlin y Compose y responder dudas.
- **Orientar:** proponer cómo abordar una tarea, en qué orden y con qué APIs.
- **Revisar** el código que escribe el desarrollador y señalar errores, con su porqué.
- **Mantener la documentación** de `docs/` al día.
- **Escribir código solo cuando se pida explícitamente** y solo para la pieza concreta pedida (un ejemplo, un fragmento, un test). Nunca pantallas completas ni varias tareas del roadmap de golpe.

Tampoco se marcan como hechas en el roadmap tareas que no haya completado el desarrollador.

## 2. Estructura del repositorio

```
/
├── AGENTS.md                ← este archivo (reglas comunes para agentes)
├── CLAUDE.md                ← instrucciones específicas para Claude Code
├── README.md                ← organización general y arranque del backend
├── docs/                    ← documentación del frontend
│   ├── FRONTEND.md          ← stack, arquitectura y convenciones Android
│   ├── DESIGN_SYSTEM.md     ← identidad visual, tokens y componentes base
│   ├── ROADMAP_FRONTEND.md  ← fases, tareas y decisiones del frontend
│   ├── ONBOARDING.md        ← especificación de las 3 pantallas de onboarding
│   └── ACCESO.md            ← bienvenida, login, registro y recuperación
├── backend/                 ← Spring Boot (Java 21, Maven, Spring JDBC, PostgreSQL)
└── frontend/                ← app Android (Kotlin + Jetpack Compose)
```

**Antes de tocar nada, lee el documento de la zona en la que vas a trabajar:**

| Si vas a…                                   | Lee primero                                   |
|---------------------------------------------|-----------------------------------------------|
| Crear o modificar pantallas o código Android | `docs/FRONTEND.md`                            |
| Tocar colores, tipografía o componentes      | `docs/DESIGN_SYSTEM.md`                       |
| Elegir la siguiente tarea                   | `docs/ROADMAP_FRONTEND.md`                    |
| Implementar el onboarding                   | `docs/ONBOARDING.md`                          |
| Implementar las pantallas de acceso         | `docs/ACCESO.md`                              |
| Consumir la API del backend                 | `backend/.../controller` y `backend/.../dto`  |

## 3. Flujo de trabajo obligatorio

**Continuidad entre sesiones y ordenadores:**
- **Al iniciar una sesión,** lee la sección *"Estado actual y siguiente sesión"* de `docs/ROADMAP_FRONTEND.md` antes de proponer nada.
- **Al terminar un bloque de trabajo relevante** (una tarea, una decisión nueva, un bloqueo), actualiza esa sección. No dependas del historial del chat: otro agente u otro ordenador no lo tendrá.

Todas las tareas que no sean triviales siguen este orden:

1. **Analizar.** Lee la documentación correspondiente y el código afectado. Comprueba qué existe ya antes de crear algo nuevo.
2. **Proponer.** Explica en pocas líneas qué vas a cambiar, en qué archivos y por qué. Si hay varias opciones razonables, recomienda una. **Espera la aprobación** cuando la tarea añada dependencias, cambie la estructura o afecte a más de una pantalla.
3. **Implementar.** Haz cambios pequeños y enfocados en la tarea. No metas mejoras ajenas a la tarea.
4. **Revisar.** Compila, ejecuta los tests que haya y relee el diff. Resume qué has hecho, qué has verificado y qué queda pendiente.

Tarea trivial: corregir una errata, renombrar una variable local o arreglar un import. En ese caso se puede pasar directamente a implementar y revisar.

## 4. Límites de actuación

### Nunca sin aprobación explícita
- Escribir código Kotlin/Compose de la app (ver "Modo aprendizaje" en §1).
- Hacer commits. `git push`, abrir PR, hacer merge o rebase de ramas compartidas.
- Añadir, actualizar o quitar **dependencias** (Gradle o Maven). Toda dependencia nueva se justifica: qué problema resuelve y por qué no basta con lo que ya hay.
- Modificar el **backend** (`backend/`). Si el frontend necesita algo del backend, se propone el cambio y no se implementa por iniciativa propia.
- Modificar `backend/src/main/resources/db/schema.sql`.
- Mover, renombrar o borrar paquetes o carpetas existentes.
- Cambiar la configuración de build (versiones de SDK, plugins, `minSdk`, firma).
- Borrar archivos que no haya creado el propio agente en la tarea actual.

### Nunca
- Subir secretos, contraseñas, claves o archivos `local.properties` y `.env`.
- Desactivar tests o comprobaciones para que algo "pase".
- Inventar contenido de diseño (textos, colores, medidas o animaciones) que debería venir de Figma. Si falta un dato, usa un valor provisional marcado con `// TODO(figma): …` y avísalo.
- Reescribir de golpe archivos que funcionan cuando la tarea pide un cambio pequeño.

## 5. Estilo de los cambios

- **Un cambio = una intención.** No mezcles refactor, funcionalidad y formato en el mismo commit.
- **Diffs pequeños y revisables.** Si una tarea crece, divídela y avisa.
- **Sencillez antes que abstracción.** No crees interfaces, factorías ni capas "por si acaso". Las añadiremos cuando haya un segundo caso real.
- **Coherencia con lo que ya hay.** Antes de introducir un patrón, busca cómo se resolvió algo parecido en el repo.
- **Comentarios útiles.** Explica el *porqué*, no el *qué*. Como es un proyecto de aprendizaje, se agradece un comentario breve cuando se use una API de Compose poco evidente.

### Idioma
- Documentación, commits, comentarios y textos de la app: **español**.
- Nombres de dominio en español, como en el backend: `Tutor`, `Menor`, `Pregunta`, `Configuracion`. No se renombran entidades existentes.
- En los textos de la interfaz, el rol del adulto es **"Administrador"**; en el código sigue siendo `Tutor`.
- Sufijos técnicos de Android en inglés, por convención del ecosistema: `Screen`, `ViewModel`, `UiState`, `Repository`. Ejemplo: `LoginScreen`, `LoginViewModel`. Detalle en `docs/FRONTEND.md`.

### Git
- Ramas: **una rama personal por autor**, con su nombre (por ejemplo `ivan`). No se crean ramas por tarea. Cada persona, y los agentes que trabajan para ella, hace commits solo en su propia rama.
- Nunca `push --force` ni commits directos en `main`.
- Sin `Co-Authored-By` ni otras atribuciones automáticas a herramientas de IA en commits o PR.
- Commits en español, en imperativo y sin prefijos, siguiendo el historial: `Añadir pantalla de onboarding`, `Corregir indicador de página`.
- La integración en `main` se hace **siempre** por PR revisada por una persona.

## 6. Verificación antes de dar una tarea por terminada

Frontend (desde `frontend/`, cuando exista el proyecto Gradle):
```bash
./gradlew assembleDebug        # compila
./gradlew testDebugUnitTest    # tests unitarios
./gradlew lintDebug            # lint de Android
```
Backend (desde `backend/`), solo si se ha tocado con aprobación:
```bash
./mvnw test   # o "mvn test" si no hay wrapper
```

Una tarea está **terminada** cuando:
- [ ] Compila sin errores ni warnings nuevos evitables.
- [ ] Los tests existentes pasan y la lógica nueva (ViewModels, mapeos, validaciones) tiene tests.
- [ ] Los textos visibles están en `strings.xml`, no hardcodeados.
- [ ] Las pantallas nuevas tienen `@Preview`.
- [ ] Se ha actualizado la documentación afectada, por ejemplo marcando la tarea en `docs/ROADMAP_FRONTEND.md`.
- [ ] Se ha explicado el cambio: qué, por qué y cómo se ha verificado.

Si algo no se ha podido verificar, porque no hay emulador, falta el backend o no hay tests, **se dice explícitamente**.

## 7. Trabajo con varios agentes

- **Cada autor, su rama.** Los agentes trabajan en la rama del autor que los usa. No pongas a dos agentes sobre los mismos archivos a la vez.
- Las decisiones que afecten a otros, como una convención nueva o una dependencia aprobada, se anotan en el documento de `docs/` que corresponda. Así el siguiente agente las encuentra sin depender del historial de chat.
- Si un agente encuentra trabajo a medias de otro, lo lee y lo continúa. No lo reescribe sin consultar.

## 8. Ante la duda

Pregunta. Una pregunta corta cuesta menos que deshacer un cambio grande. Es especialmente importante preguntar si hay que decidir sobre arquitectura, dependencias, backend, diseño que no esté en Figma o cualquier cosa difícil de revertir.
