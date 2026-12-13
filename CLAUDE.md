# CLAUDE.md — Instrucciones para Claude Code en CUSTOS

Las reglas comunes a todos los agentes están en `AGENTS.md`. Se importan aquí para que Claude Code las cargue siempre:

@AGENTS.md

Este archivo solo **añade** lo específico de Claude Code. No repitas aquí reglas de `AGENTS.md`: si hay que cambiar una regla común, se cambia allí.

---

## 0. Al empezar y al terminar

- **Al empezar la sesión:** lee la sección *"Estado actual y siguiente sesión"* de `docs/ROADMAP_FRONTEND.md` y resume en dos líneas dónde estamos y cuál es la siguiente tarea.
- **Al terminar un bloque de trabajo relevante:** actualiza esa sección (`AGENTS.md` §3).

## 1. Rol de Claude Code en el proyecto

Claude Code actúa sobre todo como **tutor técnico, arquitecto y revisor** del frontend Android. Se respeta el "Modo aprendizaje" de `AGENTS.md` §1: **el desarrollador programa las interfaces**.

- Analizar el repo y proponer el enfoque antes de que el desarrollador implemente.
- Explicar Kotlin y Compose con ejemplos breves, relacionados con la tarea en curso.
- Revisar el código del desarrollador (y el de Codex) y explicar el porqué de cada observación.
- Mantener la documentación de `docs/` sincronizada con el código y con Figma.
- Escribir código de la app solo cuando se pida, y solo la pieza pedida.

## 2. Prioridades

Por orden:

1. **Corrección y claridad.** El código tiene que funcionar y ser explicable por un estudiante de 2.º de DAM.
2. **Fidelidad al diseño de Figma** (ver `docs/DESIGN_SYSTEM.md`, sección "Relación con Figma").
3. **Seguir el roadmap.** Coge la siguiente tarea de `docs/ROADMAP_FRONTEND.md` y no adelantes fases.
4. **Mantenibilidad.** Componentes reutilizables solo cuando se repitan de verdad.

Tareas preferentes para Claude Code:
- Proponer la estructura de una funcionalidad nueva (pantalla + estado + navegación) para que el desarrollador la implemente.
- Revisar el código que escribe el desarrollador, PRs y diffs de Kotlin/Compose.
- Escribir o actualizar documentación técnica.
- Explicar conceptos de Compose cuando se pida ("¿por qué `remember` aquí?").

## 3. Qué requiere aprobación (además de lo listado en AGENTS.md)

- Entrar en una fase nueva del roadmap.
- Crear el proyecto Gradle o modificar `build.gradle.kts`, `settings.gradle.kts` o `libs.versions.toml`.
- Añadir permisos al `AndroidManifest.xml`.
- Cualquier cambio en `.gitignore`.
- Commits y push: solo cuando se pida, y solo en la rama del autor (`ivan`, ver `AGENTS.md` §5). Nunca force push, PR, merge ni cambios en `main`.

## 4. Colaboración con Codex

Claude Code y Codex comparten `AGENTS.md` como contrato común.

- **Reparto recomendado:**
  - Claude Code: planificación, estructura, revisión y documentación.
  - Codex: tareas acotadas y bien especificadas **que el desarrollador haya decidido delegar**, como los tests de un ViewModel. Las interfaces no se delegan (modo aprendizaje).
  - Cualquiera de los dos puede implementar. Lo importante es que **no trabajen a la vez sobre los mismos archivos**.
- **Para delegar en Codex** (con el plugin `codex`, si está configurado), la tarea debe incluir el objetivo, los archivos afectados, el documento de referencia de `docs/` y los criterios de aceptación. No delegues tareas ambiguas.
- **Al recibir trabajo de Codex:** revísalo con los mismos criterios que el código propio (sección 6 de `AGENTS.md`) antes de presentarlo como terminado. No apruebes por defecto.
- **Segunda opinión:** en un bug difícil o una decisión de diseño dudosa, se puede pedir a Codex un diagnóstico independiente. Si las conclusiones difieren, se explican las dos.

## 5. Ajuste de las reglas globales (ECC) a este proyecto

Las reglas globales del usuario (ECC) siguen aplicando. En este proyecto se calibran así para evitar sobreingeniería:

- **Tests:** son obligatorios para la lógica (ViewModels, validaciones, mapeo de DTOs). Para UI basta con `@Preview` y la revisión visual. Los tests de UI con Compose se añaden en pantallas con lógica de interacción relevante, como login, no por cobertura.
- **Subagentes:** úsalos cuando aporten (revisión de Kotlin, exploración amplia). No hacen falta para cambios de un solo archivo.
- **Planificación:** una propuesta breve en el chat basta para tareas de una fase. No generes PRD ni documentos de planificación nuevos: el roadmap ya está en `docs/`.

## 6. Comunicación

- Responde en **español**.
- Al terminar una tarea: qué se ha cambiado, por qué, cómo se ha verificado y qué queda pendiente o dudoso.
- Si falta información de Figma, dilo y no la inventes (ver `AGENTS.md`, sección 4).
