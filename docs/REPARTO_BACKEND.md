# Reparto del backend

Equipo de backend: Bartolomé y Manuel.

## Reparto

| Fase | Responsable | Contenido |
|---|---|---|
| 1.1 Repositorios, preguntas y opciones | Manuel | Actualizar la rama con main, pasar las pruebas, probar los endpoints, comprobar las restricciones de los repositorios especiales (el de la IA y el predeterminado) e integrar en main |
| 5 Generación de preguntas con IA | Manuel | Generar, validar (edad objetivo, enunciado, opciones, respuesta correcta, justificación, repetidas) y guardar. La conexión con la IA se hace desde el backend |
| 6 Aplicaciones y dispositivos | Manuel | Vinculación del menor con el móvil y registro de aplicaciones y restricciones |
| 7 Estadísticas | Manuel | Uso diario, aciertos y tiempo ganado |
| 1.2 Configuración del menor | Bartolomé | Configuración predeterminada, límites de minutos ganados y número de preguntas, pruebas |
| 3 Motor de cuestionarios | Bartolomé | Iniciar, responder, corregir, calcular la recompensa y guardar resultados |
| 4 Gestión del tiempo | Bartolomé | Tiempo base, consumido, ganado y disponible; límite diario; entre semana y fin de semana; cambio de día; recompensa una sola vez |
| 2 Autenticación (Firebase) | Bartolomé, cuando se decida | Parada hasta que el equipo apruebe Firebase y se confirme que el módulo lo permite |
| 8 Integración con Android | Los dos | Pruebas completas entre la app y la API |

## Orden

1. Ahora: Manuel con 1.1 y Bartolomé con 1.2. No empezar nada nuevo hasta que las dos estén en main.
2. Después: Bartolomé con cuestionarios y tiempo, y Manuel con la IA. El motor de cuestionarios necesita preguntas y opciones, así que hay que acordar pronto qué devuelven los endpoints de preguntas.
3. Al final: Manuel con dispositivos y estadísticas, y los dos con la integración con Android.

## Reglas para no pisarnos

- Cada uno trabaja en su rama (`feature/...`) y la sube con Pull Request. Antes de empezar: `git checkout main` y `git pull`.
- Cada uno toca solo los archivos de su parte. Si hace falta cambiar algo del otro, se avisa antes.
- Cualquier cambio en `schema.sql` se comenta con el equipo antes de subirlo.
- Hay que evitar clases duplicadas (por ejemplo `MenorController` y `MenorControlador`). Se usan los nombres en el mismo estilo que el resto: `XController`, `XService`, `XDao`.
- Las claves (base de datos, IA) van en variables de entorno, nunca en el repositorio.

## Reglas del motor de cuestionarios

- No se envían al dispositivo del menor las respuestas correctas antes de que conteste.
- El frontend no decide los minutos ganados: los calcula el backend.
- Un cuestionario no puede dar su recompensa dos veces.

## Pendiente de acordar

- Qué devuelven los endpoints de preguntas y opciones (formato JSON).
- Quién crea la clave de la IA y cómo se comparte.
- Si se usa Firebase para el login (hay que confirmar antes si el módulo de Acceso a datos lo permite).
