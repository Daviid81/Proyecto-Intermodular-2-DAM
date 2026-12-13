# Frontend Android

Hemos preparado la estructura de paquetes para el futuro proyecto de Android Studio con Kotlin y Jetpack Compose. Los paquetes están en `app/src/main/java/es/dam/controlparental/`.

- `ui/screens` contendrá las pantallas de Compose. Es la vista de la aplicación.
- `ui/viewmodel` guardará el estado de las pantallas y coordinará las acciones del usuario.
- `data/remote` contendrá el cliente HTTP que se comunica con Spring Boot.
- `data/repository` organizará cómo obtiene los datos la interfaz a través del cliente HTTP.

## Documentación

- [`docs/FRONTEND.md`](../docs/FRONTEND.md): stack, estructura completa, convenciones y principios de Compose.
- [`docs/DESIGN_SYSTEM.md`](../docs/DESIGN_SYSTEM.md): colores, tipografía y componentes base a partir de Figma.
- [`docs/ROADMAP_FRONTEND.md`](../docs/ROADMAP_FRONTEND.md): fases y tareas del frontend.
- [`docs/ONBOARDING.md`](../docs/ONBOARDING.md): especificación de las 3 pantallas de onboarding.
- [`docs/ACCESO.md`](../docs/ACCESO.md): bienvenida, login, registro y recuperación.
- [`AGENTS.md`](../AGENTS.md) y [`CLAUDE.md`](../CLAUDE.md): reglas para trabajar con agentes IA.
