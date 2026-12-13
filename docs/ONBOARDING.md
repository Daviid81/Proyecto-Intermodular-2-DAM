# Onboarding del tutor

Especificación funcional y técnica de las **3 pantallas explicativas** que ve el adulto administrador (el tutor) al abrir la app por primera vez.

- Pantallas: Figma [52-98](https://www.figma.com/design/vlBi3SqYfSgc1SwcOkDBUG?node-id=52-98)
- Estados de entrada (Smart Animate): Figma [52-277](https://www.figma.com/design/vlBi3SqYfSgc1SwcOkDBUG?node-id=52-277)
- Notas de implementación: Figma [52-456](https://www.figma.com/design/vlBi3SqYfSgc1SwcOkDBUG?node-id=52-456). ⚠️ Su frase "acceso pendiente de diseñar" está desactualizada: el acceso ya está diseñado (ver `ROADMAP_FRONTEND.md`, Fase 3).

Colores, tipografía y medidas: ver `DESIGN_SYSTEM.md`.
Leyenda: ✅ confirmado (Figma o responsable del diseño) · 🟡 provisional · ⏳ pendiente.

> **Modo aprendizaje:** el onboarding lo programa el desarrollador. Los fragmentos de código de este documento son **orientativos**: sirven para entender el enfoque, no para copiarlos tal cual (ver `AGENTS.md` §1).

---

## 1. Objetivo

Explicar en tres pasos **cómo funciona CUSTOS** y llevar al adulto a la pantalla de **bienvenida**, desde donde inicia sesión o se registra:

| # | Frame en Figma | Idea |
|---|---|---|
| 1 | `01 · Personalización` (`52:99`) | **Tú decides**: el adulto crea las preguntas y los retos. |
| 2 | `02 · Aprendizaje` (`52:156`) | **Ellos aprenden**: el menor responde retos de cuatro preguntas. |
| 3 | `03 · Recompensa` (`52:219`) | **Todos ganáis**: cada acierto se convierte en minutos de pantalla. |

## 2. Textos ✅ (definitivos)

En `res/values/strings.xml`:

| Clave | Pantalla 1 | Pantalla 2 | Pantalla 3 |
|---|---|---|---|
| `onboarding_N_capitulo` | `01 / TÚ DECIDES` | `02 / ELLOS APRENDEN` | `03 / TODOS GANÁIS` |
| `onboarding_N_titulo` | `Tú eliges qué aprenden.` | `Cuatro preguntas. Un reto.` | `El tiempo se gana.` |
| `onboarding_N_descripcion` | `Crea preguntas y personaliza los retos de tus hijos según lo que quieras que aprendan.` | `Tus hijos completan pequeños retos de cuatro preguntas. Cada acierto les acerca a su recompensa.` | `Convierte sus conocimientos en minutos de pantalla y fomenta un uso más responsable de la tecnología.` |

| Clave | Texto | Dónde aparece |
|---|---|---|
| `onboarding_omitir` | `Omitir` | Arriba a la derecha, **en las 3 pantallas** ✅ |
| `onboarding_siguiente` | `Siguiente` | Botón principal, pantallas 1 y 2 ✅ |
| `onboarding_empezar` | `Empezar` | Botón principal, pantalla 3 ✅ |
| `onboarding_atras` | `Atrás` (con chevron "‹" delante) | Abajo a la izquierda, pantallas 2 y 3 ✅ |
| `onboarding_ilustracion_N` | ⏳ Descripción para TalkBack (no está en Figma, hay que redactarla) | `contentDescription` de cada ilustración |

Los textos que aparecen **dentro de las ilustraciones** ("8 × 7 = ?", "54", "56", "64", "+15", "MINUTOS") forman parte del dibujo, así que **no van en `strings.xml`**. Ver §4.

## 3. Estructura de la pantalla ✅

Las tres pantallas comparten estructura. Solo cambian la ilustración, los textos y los botones.

```
┌──────────── 390 ─────────────┐
│ (barra de estado: sistema)   │
│ [◉ Custos]          Omitir   │  y=55   CustosLogo + CustosTextButton
│                              │
│ ┌──────────────────────────┐ │  y=128  CustosIlustracion 342×320
│ │   ilustración por capas  │ │         (superficie amarilla + sombra)
│ └──────────────────────────┘ │
│                              │  ↕ 32
│ 01 / TÚ DECIDES              │  y=480  capítulo   (labelSmall, amarillo)
│ Tú eliges qué                │  ↕ 12   titular    (headlineLarge, crema)
│ aprenden.                    │
│ Crea preguntas y…            │  ↕ 12   descripción (bodyLarge, gris)
│                              │  ← espacio flexible
│           ▬ • •              │  y=694  PageIndicator (separación 6)
│ [       Siguiente  →       ] │  y=730  CustosPrimaryButton 58 alto
│ ‹ Atrás                      │  y=803  CustosTextButton (pantallas 2 y 3)
│ (barra de gestos: sistema)   │
└──────────────────────────────┘
```

- Todo el contenido va alineado **a la izquierda** con un margen de 24 dp. Solo el indicador y el contenido del botón van centrados.
- El texto de la pantalla 3 es más corto (titular de una línea), pero el indicador y el botón **no se mueven**: van anclados abajo. En Compose se resuelve con un `Spacer(Modifier.weight(1f))` entre el texto y el indicador. 🟡
- "Atrás" no aparece en la pantalla 1. Para que el botón no salte de posición entre páginas, la fila de "Atrás" debe **reservar su altura** también en la pantalla 1. 🟡

### Comportamiento

| Acción | Resultado | Estado |
|---|---|---|
| Deslizar lateralmente | Cambia de página en 300 ms | ✅ |
| **Siguiente** (pantallas 1 y 2) | Pasa a la página siguiente en 300 ms | ✅ |
| **Atrás** (pantallas 2 y 3) | Vuelve a la página anterior en 300 ms | ✅ |
| **Empezar** (pantalla 3) | Va a la pantalla de **bienvenida** | ✅ |
| **Omitir** (todas) | Va a la pantalla de **bienvenida** | ✅ |
| Atrás del sistema | En las páginas 2 y 3 vuelve a la anterior; en la 1 sale de la app | 🟡 |

## 4. Animaciones

Cada pantalla tiene un **estado de entrada** (nodo 52-277) y un **estado final** (nodo 52-98). Al llegar a una página, sus capas animadas pasan del estado de entrada al final.

Parámetros confirmados ✅ (construcción original del diseño). Los detalles finos se **validan visualmente** durante el desarrollo.

| Pantalla | Capa | Animación | Compose (propuesta 🟡) |
|---|---|---|---|
| 1 | `Marca 1`, `Marca 2` (checks del portapapeles) | Opacidad 0 → 1 | `graphicsLayer { alpha }` + `animateFloatAsState` |
| 2 | `Progreso ganado` (segmento de la barra) | Opacidad 0 → 1 | igual |
| 2 | `Respuesta seleccionada` (opción 56) | Opacidad 0 → 1 | igual |
| 2 | `Confirmación` (check de acierto) | Opacidad 0 → 1 | igual |
| 3 | `Aguja` | Rotación 0° → −80° en Figma = **+80°** en Compose | `graphicsLayer { rotationZ }` |
| 3 | `Recompensa` (tarjeta "+15 MINUTOS") | Opacidad 0 → 1 y sube 21 dp | `graphicsLayer { alpha; translationY }` (de +21 dp a 0) |

**¿Por qué −80° en Figma y +80° en Compose?** En Figma el ángulo positivo gira en sentido **antihorario**. En Compose, `rotationZ` positivo gira en sentido **horario**. Los dos valores representan el mismo giro visual (horario, de 80°).

| Parámetro | Valor | Estado |
|---|---|---|
| Duración de las animaciones de las ilustraciones | 450 ms | ✅ |
| Curva de las ilustraciones | ease-out (nota de Figma) | ✅ (en Compose: `CubicBezierEasing(0f, 0f, 0.58f, 1f)` 🟡) |
| Transición entre pantallas | 300 ms | ✅ |
| Pivote de giro de la aguja | Centro de la esfera del cronómetro | ⏳ Ajustar con `transformOrigin` y validar visualmente |
| Animación del indicador | No definida en Figma | 🟡 Transición de ancho y color al cambiar de página |
| Cambio "Siguiente" → "Empezar" | No definida en Figma | 🟡 Cambio directo del texto |

Sin animación en Figma: titular, descripción, logo y botones.

### Requisito para los assets
Para animar capas por separado, cada ilustración se exporta **por capas** (nota de Figma: "Exportar logo e ilustraciones por capas"):

| Pantalla | Capa base (estática) | Capas animadas (un VectorDrawable cada una) |
|---|---|---|
| 1 | `Decoración` + `Portapapeles` + `Lápiz` | `Marca 1`, `Marca 2` |
| 2 | `Decoración` + `Teléfono` + textos "8 × 7 = ?", "54", "56", "64" + `Progreso inicial` | `Progreso ganado`, `Respuesta seleccionada`, `Confirmación` |
| 3 | `Decoración` + `Cronómetro` | `Aguja`, `Recompensa` (tarjeta con "+15 MINUTOS") |

🟡 Recomendaciones de exportación:
- Los textos internos (ecuación, opciones, "+15 MINUTOS") se exportan **convertidos a trazos** dentro de su capa, para no depender de la fuente.
- Todas las capas se exportan con el **mismo marco de 342 × 320**, para apilarlas en un `Box` sin calcular posiciones.
  - Excepción: la `Aguja` conviene exportarla en su propio marco centrado en su eje de giro, para que rote sobre sí misma.
- Nombres: `ilustracion_onboarding_1_base.xml`, `ilustracion_onboarding_1_marca_1.xml`, etc.

## 5. Implementación en Compose (guía para el desarrollador)

### Archivos propuestos 🟡

```
ui/screens/onboarding/
├── OnboardingScreen.kt        ← pantalla: logo, Omitir, pager, indicador, botones
├── OnboardingPagina.kt        ← una página: ilustración + capítulo + titular + descripción
├── PaginasOnboarding.kt       ← contenido de las 3 páginas
└── IlustracionesOnboarding.kt ← las 3 ilustraciones animadas por capas
ui/components/
├── CustosLogo.kt
├── CustosPrimaryButton.kt
├── CustosTextButton.kt
├── CustosIlustracion.kt       ← caja amarilla con sombra; recibe el contenido
└── PageIndicator.kt
```

### Modelo de contenido

```kotlin
data class PaginaOnboarding(
    @StringRes val capitulo: Int,
    @StringRes val titulo: Int,
    @StringRes val descripcion: Int,
)
```

La ilustración no va en el modelo porque cada una tiene animaciones distintas. Se elige por índice con un `when` en `OnboardingPagina`.

### Esqueleto orientativo

```kotlin
@Composable
fun OnboardingScreen(onTerminar: () -> Unit, modifier: Modifier = Modifier) {
    val pagerState = rememberPagerState(pageCount = { paginasOnboarding.size })
    val scope = rememberCoroutineScope()
    val pagina = pagerState.currentPage
    val esUltima = pagina == paginasOnboarding.lastIndex

    fun irA(destino: Int) = scope.launch {
        pagerState.animateScrollToPage(destino, animationSpec = tween(DURACION_PAGINA_MS)) // 300 ms
    }

    BackHandler(enabled = pagina > 0) { irA(pagina - 1) }

    Column(modifier.fillMaxSize().systemBarsPadding().padding(horizontal = MargenPantalla)) {
        // Fila superior: CustosLogo + "Omitir" → onTerminar()
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { indice ->
            OnboardingPagina(indice = indice, estaVisible = pagerState.settledPage == indice)
        }
        PageIndicator(total = paginasOnboarding.size, actual = pagina)
        // CustosPrimaryButton: "Empezar" → onTerminar() / "Siguiente" → irA(pagina + 1)
        // Fila "‹ Atrás": reserva su altura siempre; visible solo si pagina > 0
    }
}
```

Animación de una capa, por ejemplo la tarjeta de recompensa:

```kotlin
val progreso by animateFloatAsState(
    targetValue = if (estaVisible) 1f else 0f,
    animationSpec = tween(DURACION_ENTRADA_MS, easing = curvaEntrada), // 450 ms, ease-out
)
Image(
    painterResource(R.drawable.ilustracion_onboarding_3_recompensa), contentDescription = null,
    modifier = Modifier.graphicsLayer { alpha = progreso; translationY = (1f - progreso) * 21.dp.toPx() },
)
```

Puntos clave para aprender:
- **`settledPage` frente a `currentPage`:** `currentPage` cambia a mitad del gesto. `settledPage` solo cambia cuando la página se ha asentado, que es el momento de lanzar la animación de entrada.
- `rememberPagerState` conserva la página al rotar el móvil (usa `rememberSaveable` por dentro).
- `animateScrollToPage` es `suspend`, por eso se lanza con `rememberCoroutineScope()`.
- `graphicsLayer` anima `alpha`, `rotationZ` y `translationY` sin recomponer el árbol. Es la forma barata de animar en Compose.
- `OnboardingScreen` no conoce la navegación: solo llama a `onTerminar()`, y el `NavHost` decide adónde ir (a la bienvenida).

### Criterios de aceptación (Fase 2 del roadmap)
- [ ] Las 3 páginas muestran el capítulo, el titular, la descripción y la ilustración de Figma.
- [ ] Deslizar, "Siguiente" y "Atrás" cambian de página en 300 ms, y el indicador (separación de 6 dp) refleja la página actual.
- [ ] Cada ilustración reproduce su animación de entrada (450 ms) según la tabla de §4, validada visualmente con Figma.
- [ ] "Siguiente" en las páginas 1 y 2, "Empezar" en la 3. "Omitir" visible en las 3 y "Atrás" en la 2 y la 3.
- [ ] "Empezar" y "Omitir" llevan a la bienvenida, y "Atrás" desde la bienvenida no vuelve al onboarding.
- [ ] El botón y el indicador no cambian de posición entre páginas.
- [ ] Textos en `strings.xml`. Colores y medidas desde el tema (`DESIGN_SYSTEM.md`).
- [ ] Hay `@Preview` de cada página y de la pantalla completa.
- [ ] "Omitir" y "Atrás" tienen un área táctil de al menos 48 dp.
- [ ] Se lee bien con la fuente grande del sistema; el texto puede desplazarse si no cabe.

## 6. Segunda fase (fuera del alcance inicial) ⏳

- **Mostrar el onboarding solo la primera vez:** guardar un indicador en DataStore (dependencia nueva, a justificar). El destino inicial del `NavHost` dependerá de ese valor.
- Respetar "Quitar animaciones" del sistema: mostrar directamente el estado final.
- Animación del indicador ligada al desplazamiento continuo del pager (`currentPageOffsetFraction`).
- Diseño adaptado a tablet u horizontal, si se pide.
- Onboarding del menor, si se diseña más adelante.
