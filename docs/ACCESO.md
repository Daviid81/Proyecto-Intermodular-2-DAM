# Acceso del Administrador

Pantallas de acceso del adulto. En la interfaz se le llama **Administrador**; en el código, la entidad de dominio es **`Tutor`** (ver `FRONTEND.md` §3).

Leyenda: ✅ confirmado · 🟡 provisional · ⏳ pendiente.

> ⏳ **Pendiente de cotejar con Figma.** Este documento recoge las especificaciones originales del diseñador. Antes de implementar cada pantalla hay que compararlo con su nodo de Figma y corregir lo que no coincida.

| Pantalla | Figma |
|---|---|
| Conjunto | [62-116](https://www.figma.com/design/vlBi3SqYfSgc1SwcOkDBUG?node-id=62-116) |
| Bienvenida | [62-129](https://www.figma.com/design/vlBi3SqYfSgc1SwcOkDBUG?node-id=62-129) |
| Login | [62-189](https://www.figma.com/design/vlBi3SqYfSgc1SwcOkDBUG?node-id=62-189) |
| Registro | [62-268](https://www.figma.com/design/vlBi3SqYfSgc1SwcOkDBUG?node-id=62-268) |
| Recuperación | [62-350](https://www.figma.com/design/vlBi3SqYfSgc1SwcOkDBUG?node-id=62-350) |

## 1. Flujo ✅

```
onboarding ──▶ bienvenida ──▶ login ──────────┐
                    │           └─▶ recuperación │
                    └──────▶ registro ─────────┴──▶ panel del Administrador
```

## 2. Contenido de cada pantalla

Las etiquetas de los botones salen de la especificación del diseñador. Los textos exactos (titulares, textos de ayuda, mensajes de error) se tomarán de Figma. ⏳

| Pantalla | Elementos | Navegación |
|---|---|---|
| **Bienvenida** | Ilustración, texto introductorio, botón "Iniciar sesión", botón "Crear cuenta" | → Login · → Registro |
| **Login** | Campo correo electrónico, campo contraseña, enlace "Recuperar contraseña", botón "Iniciar sesión", botón "Continuar con Google", enlace al registro | → Recuperación · → Registro · → Panel (tras acceder) |
| **Registro** | Campo correo electrónico, campo contraseña, campo confirmación de contraseña, botón "Crear cuenta", botón "Continuar con Google", enlace al login | → Login · → Panel (tras registrarse) |
| **Recuperación** | Campo correo electrónico, botón "Enviar enlace", enlace "Volver a iniciar sesión" | → Login |

## 3. Métodos de acceso

| Método | Estado |
|---|---|
| Google (único proveedor externo) | ✅ previsto |
| Correo y contraseña (y, por tanto, la recuperación de contraseña) | 🟡 provisional hasta acordar la integración |
| Integración con Firebase Authentication | 🟡 propuesta, pendiente de aprobación (ver `ROADMAP_FRONTEND.md`, D-1). La hará el compañero |

Mientras no esté aprobada la integración, las pantallas se maquetan con **callbacks vacíos y previews**, sin lógica de autenticación real.

## 4. Identidad visual

Valores de la especificación del diseñador. Coinciden con los del onboarding, salvo los de los campos, que son nuevos. Detalle en `DESIGN_SYSTEM.md`.

| Elemento | Valor |
|---|---|
| Frame de referencia | 390 × 844 |
| Tipografía | Sora |
| Fondo | `#191F2A` |
| Principal | `#E7C34C` |
| Texto | `#F7F4EA` |
| Texto secundario | `#B4BCC9` |
| Fondo de campos | `#222A37` (nuevo) |
| Bordes | `#647083` |
| Campos | alto 52 dp, radio 12 dp (nuevo) |
| Botón principal | alto 58 dp, radio 14 dp |
| Márgenes laterales | 24 dp |

⏳ Falta por definir en Figma: estado de error de los campos (color y mensaje), estado de foco, estilo del botón "Continuar con Google" y estado de carga del botón principal.
