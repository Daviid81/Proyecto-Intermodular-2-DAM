# Sistema de diseño de CUSTOS

Traduce el diseño de Figma a código Compose. **Figma es la fuente de verdad**. Este documento recoge cómo se lleva a `ui/theme` y `ui/components`.

> **Estado de los valores.** Leyenda común a todos los documentos de `docs/`:
> - ✅ **Confirmado:** extraído de Figma (MCP, 13/12/2026) o confirmado por el responsable del diseño.
> - 🟡 **Provisional:** propuesta en uso hasta que se decida otra cosa.
> - ⏳ **Pendiente:** falta el dato o la funcionalidad. No se implementa hasta tenerlo.

---

## 1. Relación con Figma

Archivo: `vlBi3SqYfSgc1SwcOkDBUG`

| Nodo | Contenido | Se usa en |
|---|---|---|
| [52-98](https://www.figma.com/design/vlBi3SqYfSgc1SwcOkDBUG?node-id=52-98) | *CUSTOS / Onboarding del padre · pantallas*: estado final de las 3 pantallas | `ONBOARDING.md`, `ui/screens/onboarding` |
| [52-277](https://www.figma.com/design/vlBi3SqYfSgc1SwcOkDBUG?node-id=52-277) | *Onboarding · estados de entrada (Smart Animate)*: estado inicial de cada pantalla antes de su animación | `ONBOARDING.md` §4 |
| [52-456](https://www.figma.com/design/vlBi3SqYfSgc1SwcOkDBUG?node-id=52-456) | *Onboarding · Especificaciones para Kotlin* (título "Onboarding · Motion") | `ONBOARDING.md` §4 y §5 |
| [62-116](https://www.figma.com/design/vlBi3SqYfSgc1SwcOkDBUG?node-id=62-116) | Conjunto de acceso | `ROADMAP_FRONTEND.md` Fase 3 |
| [62-129](https://www.figma.com/design/vlBi3SqYfSgc1SwcOkDBUG?node-id=62-129) | Bienvenida | Fase 3 |
| [62-189](https://www.figma.com/design/vlBi3SqYfSgc1SwcOkDBUG?node-id=62-189) | Login | Fase 3 |
| [62-268](https://www.figma.com/design/vlBi3SqYfSgc1SwcOkDBUG?node-id=62-268) | Registro | Fase 3 |
| [62-350](https://www.figma.com/design/vlBi3SqYfSgc1SwcOkDBUG?node-id=62-350) | Recuperación de contraseña | Fase 3 |

⏳ Las pantallas de acceso (62-xxx) están documentadas en `ACCESO.md` a partir de la especificación del diseñador, **pendiente de cotejar con Figma**.

⚠️ La nota de Figma 52-456 dice que el acceso está "pendiente de diseñar". **Está desactualizada** (lo confirma el responsable del diseño). Conviene corregirla en Figma para que no confunda a otros agentes.

El file no tiene **variables** de Figma definidas (`get_variable_defs` devuelve vacío). Los tokens de este documento salen de los valores directos de las capas.

### Proceso para pasar de Figma a código
1. Abrir el nodo en **Dev Mode** y anotar los valores en este documento **antes** de programarlos.
2. Pasarlos a `ui/theme/` (`Color.kt`, `Type.kt`, `Dimens.kt`, `Theme.kt`).
3. **Assets:** exportar en **SVG** y convertir a VectorDrawable (*Android Studio → New → Vector Asset*) en `res/drawable/`.
   - La nota de Figma pide exportar el logo y las ilustraciones **por capas**, porque algunas capas se animan por separado (ver `ONBOARDING.md` §4).
   - El fondo amarillo de la ilustración y su sombra **no son imágenes**: son rectángulos redondeados que se dibujan en Compose.
4. Si el diseño cambia en Figma, se actualiza **primero este documento** y luego el código.

### Reglas de fidelidad
- Frame de referencia: **390 × 844**. Las medidas en px de Figma pasan 1:1 a `dp`, y los tamaños de texto a `sp` (nota de Figma: "390 × 844 como referencia; usar dp y sp").
- **No se implementan** las capas que simulan el sistema: `Hora`, `Estado` (cobertura/wifi/batería), `Barra de sistema` y el radio de 26 del frame. Las dibuja Android. La app va en *edge-to-edge* y respeta los `WindowInsets`.
- El diseño usa posiciones absolutas. En Compose se traducen a `Column`/`Row` con espaciados equivalentes, no a `offset` fijos (ver `ONBOARDING.md` §5).
- Si algo de Figma choca con las pautas de Android (área táctil, contraste…), se adapta y se anota en §7.

## 2. Identidad visual

**CUSTOS** viene del latín *custos*, "guardián".

| Elemento | Valor |
|---|---|
| Estilo | **Oscuro**: fondo azul marino casi negro con acento **amarillo mostaza**. Ilustraciones planas con contorno grueso oscuro, sombra desplazada sólida (sin desenfoque) y decoración geométrica (+, ×, círculos). |
| Marca | Isotipo de 30 × 30 + palabra "Custos" (Sora Bold 20), separados 8 dp, arriba a la izquierda. ✅ |
| Isotipo | Capa `Custos / isotipo original` (`52:108`). Exportar como SVG → `ic_custos_isotipo`. |
| Tono de los textos | Cercano, en segunda persona ("Tú eliges…", "Tus hijos…"), frases cortas con punto final en los titulares. |
| Modo claro / oscuro | El diseño **solo define tema oscuro**. La primera versión usa únicamente `darkColorScheme` y **no sigue** el modo del sistema. |

## 3. Colores ✅

En `ui/theme/Color.kt`, asignados al `ColorScheme` en `Theme.kt`. Las pantallas usan **siempre** `MaterialTheme.colorScheme.*` (o `CustosTheme.colores.*` para los colores extra).

| Token (código) | Hex | Rol Material 3 | Uso en Figma |
|---|---|---|---|
| `CustosMarino` | `#191F2A` | `background`, `surface`, `onPrimary` | Fondo de pantalla, texto del botón principal |
| `CustosAmarillo` | `#E7C34C` | `primary` | Botón principal, superficie de la ilustración, indicador activo, etiqueta de capítulo |
| `CustosCrema` | `#F7F4EA` | `onBackground`, `onSurface` | Titulares y texto principal |
| `CustosGrisTexto` | `#B4BCC9` | `onSurfaceVariant` | Descripción, "Omitir", "Atrás" |
| `CustosGrisPizarra` | `#647083` | `outlineVariant`, `outline` | Puntos inactivos del indicador; borde de los campos de texto |
| `CustosSombra` | `#10151E` | *(extra)* | Sombra desplazada de la ilustración |
| `CustosCampo` | `#222A37` | `surfaceContainer` 🟡 | Fondo de los campos de texto (acceso, ⏳ cotejar con Figma) |

Notas:
- El texto "Custos" del logo usa `#F4F1E8`, casi igual que `CustosCrema`. **Se unifica con `CustosCrema`** (ver §7).
- `CustosSombra` no tiene un rol claro en Material 3. Va en un pequeño `CustosColoresExtra` expuesto con `CompositionLocal`, o como constante privada del componente de la ilustración si solo se usa ahí. Se elige al implementarlo.
- ⏳ **Color de error** y demás colores de formularios: se extraerán de las pantallas de login y registro (62-189, 62-268).

## 4. Tipografía ✅

Familia única: **Sora** (Google Fonts, licencia OFL). Pesos usados: **Regular (400)**, **SemiBold (600)** y **Bold (700)**. Los `.ttf` van en `res/font/` (`sora_regular.ttf`, `sora_semibold.ttf`, `sora_bold.ttf`), así no hace falta ninguna dependencia.

Interlineado: Figma usa "normal". Medido en las cajas de texto, equivale a **1,25 × tamaño** (por ejemplo, el titular de 32 ocupa 40 por línea).

| Estilo Material 3 | Uso en CUSTOS | Peso | Tamaño | Interlineado | Color |
|---|---|---|---|---|---|
| `headlineLarge` | Titular del onboarding | Bold | 32 sp | 40 sp | `onBackground` |
| `titleLarge` | Palabra "Custos" del logo | Bold | 20 sp | 28 sp (1,4) | `onBackground` |
| `bodyLarge` | Descripción del onboarding | Regular | 16 sp | 20 sp | `onSurfaceVariant` |
| `labelLarge` | Texto del botón principal | Bold | 16 sp | 20 sp | `onPrimary` |
| `labelMedium` | Botones de texto ("Omitir", "Atrás") | SemiBold | 13 sp | 16 sp | `onSurfaceVariant` |
| `labelSmall` | Etiqueta de capítulo ("01 / TÚ DECIDES") | Bold | 12 sp | 15 sp | `primary` |

La etiqueta de capítulo está **en mayúsculas en el propio texto** de Figma. En `strings.xml` se guarda tal cual, en mayúsculas.

## 5. Espaciado, radios y tamaños ✅

En `ui/theme/Dimens.kt`:

| Token | Valor | Uso en Figma |
|---|---|---|
| `MargenPantalla` | 24.dp | Margen lateral de todo el contenido |
| `EspacioLogo` | 8.dp | Isotipo ↔ palabra "Custos" |
| `EspacioTexto` | 12.dp | Capítulo ↔ titular ↔ descripción |
| `EspacioIlustracionTexto` | 32.dp | Ilustración (termina en y=448) ↔ bloque de texto (y=480) |
| `EspacioIndicadorBoton` | 26.dp | Indicador (termina en y=704) ↔ botón (y=730) |
| `EspacioBotonIcono` | 14.dp | Texto del botón ↔ flecha |
| `TamanoIsotipo` | 30.dp | Isotipo del logo |
| `TamanoIconoBoton` | 24.dp | Flecha del botón principal |
| `AltoBotonPrincipal` | 58.dp | Botón "Siguiente"/"Empezar" (ancho completo: 342 = 390 − 2×24) |
| `RadioBotonPrincipal` | 14.dp | Esquinas del botón |
| `AltoCampo` | 52.dp | Campos de texto del acceso (⏳ cotejar con Figma) |
| `RadioCampo` | 12.dp | Esquinas de los campos (⏳ cotejar con Figma) |
| `IlustracionAncho` × `IlustracionAlto` | 342 × 320 dp | Contenedor de la ilustración |
| `RadioIlustracion` | 24.dp | Superficie y sombra (334 × 312) |
| `DesplazamientoSombra` | x 7.dp, y 8.dp | Sombra sólida de la ilustración |
| `IndicadorActivo` | 28 × 8 dp, radio 4 | Punto de la página actual (`#E7C34C`) |
| `IndicadorInactivo` | 8 × 8 dp, radio 4 | Resto de puntos (`#647083`) |
| `EspacioIndicador` | 6.dp | ✅ Separación uniforme aprobada por diseño. Sustituye a la irregular (4/8) del diseño original. |

Posiciones de referencia en el frame (para comprobar visualmente): logo y=55, ilustración y=128, texto y=480, indicador y=694, botón y=730, "Atrás" y=803.

## 6. Componentes base

Se crean en `ui/components/` cuando se necesitan por primera vez.

| Componente | Origen en Figma | Especificación | Estados |
|---|---|---|---|
| `CustosPrimaryButton` | Componente `Custos / Onboarding / CTA` (`52:463`), propiedad `etiqueta` | Fondo `primary`, alto 58, radio 14, texto `labelLarge` + icono flecha 24 dp a 14 dp del texto. Centrado. | normal ✅; pulsado 🟡 (efecto por defecto de Material); deshabilitado y cargando ⏳ (ver pantallas de acceso) |
| `CustosTextButton` | Textos `Omitir` / `Atrás` | `labelMedium` en `onSurfaceVariant`. "Atrás" lleva un chevron "‹" delante. | normal ✅; pulsado 🟡 (efecto por defecto de Material) |
| `PageIndicator` | `Indicador de páginas` | ✅ Activo 28×8 `primary`, inactivos 8×8 `outlineVariant`, radio 4, separación 6. | transición del ancho y del color 🟡 (no definida en Figma) |
| `CustosLogo` | `Marque / isotipo y Custos` | Isotipo 30 dp + "Custos" `titleLarge`, separación 8 dp | — |
| `CustosIlustracion` | `Ilustración` | Caja 342×320: sombra `CustosSombra` desplazada (7, 8) + superficie `primary` radio 24 + capas de la ilustración encima | — |
| `CustosTextField`, `CustosPasswordField` | Pantallas de acceso (`ACCESO.md`) | Fondo `CustosCampo`, borde `outline`, alto 52, radio 12 (⏳ cotejar con Figma) | foco, error ⏳ |
| Botón "Continuar con Google" | Pantallas de acceso | ⏳ Estilo pendiente de extraer de Figma | ⏳ |

Icono de la flecha: capa `Flecha` (`52:465`). Exportar como `ic_flecha_derecha`.

Reglas de los componentes:
- Sin estado de negocio: reciben valores y callbacks.
- Primer parámetro opcional `modifier: Modifier = Modifier`.
- `@Preview` con todos sus estados (fondo `CustosMarino`).
- Se construyen **sobre los componentes de Material 3** (`Button`, `TextButton`) personalizando colores y forma.

## 7. Accesibilidad y adaptaciones respecto a Figma

Contraste comprobado con los colores de Figma (WCAG AA):

| Combinación | Ratio aprox. | Resultado |
|---|---|---|
| `CustosCrema` sobre `CustosMarino` | ~15:1 | ✅ |
| `CustosGrisTexto` sobre `CustosMarino` | ~8.5:1 | ✅ |
| `CustosMarino` sobre `CustosAmarillo` (botón) | ~9.5:1 | ✅ |
| `CustosAmarillo` sobre `CustosMarino` (capítulo 12 sp) | ~9.5:1 | ✅ |
| `CustosGrisPizarra` sobre `CustosMarino` (indicador, no es texto) | ~3.2:1 | ✅ (≥ 3:1) |

**Registro de adaptaciones:**

| Fecha | Cambio respecto a Figma | Motivo |
|---|---|---|
| 13/12/2026 | "Omitir" y "Atrás" (44 × 16 en Figma) tendrán un área táctil mínima de 48 × 48 dp sin cambiar su aspecto | Área táctil mínima de Android |
| 13/12/2026 | El color del texto del logo (`#F4F1E8`) se unifica con `CustosCrema` (`#F7F4EA`) | La diferencia no se aprecia y evita un token extra |
| 13/12/2026 | Separación única del indicador de 6 dp en lugar de 4/8 | Coherencia al animar el cambio de página. ✅ **Aprobado por el responsable del diseño.** |
| 13/12/2026 | Las pantallas se maquetan con `Column` y espacios flexibles, no con posiciones absolutas | Que se adapte a móviles más altos o más bajos que 844 |
