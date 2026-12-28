# Nonno Launcher · sistema de diseño

> «Nonno dice que no.»

Nonno es la pantalla de inicio de un teléfono Android para una persona mayor. Un familiar de confianza, en el mismo teléfono y detrás de un PIN, decide qué se ve y cómo suenan las llamadas. No hay servidor: nada sale del teléfono hasta que alguien pulsa Enviar en WhatsApp o Mensajes. Código abierto (GPL-3.0), estado `0.1.0`, Kotlin + Jetpack Compose.

Este proyecto es el sistema visual y la **recomposición de UX de cada pantalla S-** pedida en el brief. No es un rediseño de logo.

## Fuentes
- Código: `nonno-launcher/` (carpeta local montada; repo público `github.com/cocuylabs/nonno-launcher`). Leídos: `ui/theme/{Color,Surfaces,Tokens,Type,Theme}.kt`, `ui/NonnoComponents.kt`, `ui/NonnoScreen.kt`, `home/HomeScreen.kt`, `home/ClassicHome.kt`, `apps/EducationScreen.kt`, `res/values-es/strings.xml`, `res/drawable/*`, `design/README.md`.
- `../nonno-ux-brief.pdf` — brief de 17 páginas: ids C-, S-, SH-, reglas rojas. Es la estructura actual, no una propuesta.
- `assets/brand/nonno-wordmark-navy.svg` — wordmark final (copia de `design/brand/svg/`). `nonno-wordmark-n-escudo.jpg` queda como boceto viejo.
- `design/nonno-launcher.jpg` — boceto de personaje (copiado a `assets/brand/nonno-personaje-boceto.jpg`).
- No usados a propósito: wordmarks de mano y de prohibido, la variante «Nonfo», y los nombres descartados (bunker, okina, bunkie).

## Personas
- **Persona** (mayor): toca botones grandes, no arrastra en Básico, una acción principal por pantalla, no cambia ajustes sin PIN.
- **Familiar**: entra por Ayuda + PIN; reordena, permite apps, empareja, decide si algunas llamadas se silencian. Sus pantallas pueden ser más largas.
- **Teléfono HELPER**: el del familiar; muestra un código de 6 dígitos y arma enlaces de entrega.

## Reglas que ningún diseño rompe (rojo)
Nonno avisa y nunca rechaza una llamada · silenciar nace apagado · un número oculto no llega al filtro y no se dice que se cubre · un contacto o una emergencia no se silencia · sin Teléfono en el inicio no se marca desde Nonno, y se dice · si Ayuda está oculta queda C-HELPDOOR · no hay PIN de fábrica (0000 no abre nada) · nada sale del teléfono sin Enviar · el aviso de Play, Facebook, navegador, Archivos y Ajustes no bloquea ni pide PIN · sin gestos en Básico · toda pantalla tiene salida visible · texto ≥ 20, toques ≥ 56, AA, el color nunca es la única señal, funciona al 200 % y con TalkBack · nombres de app sin puntos suspensivos ni palabras partidas · etiquetas de botón en una línea. No se inventa servidor, cuenta, limpiador, antivirus ni marcador de emergencia propio. No usar «protege», «bloquea todas las estafas» ni «100 %».

## CONTENT FUNDAMENTALS
- **Idioma**: inglés de origen; español es-419 con **tú**; portugués de Brasil con *você*. Textos nuevos: en español, de tú.
- **Voz**: frases cortas, declarativas, sin adornos. Explica la **consecuencia**, no el mecanismo: «Las llamadas siguen sonando», no «El filtro reduce el puntaje».
- **Límites explícitos**: Nonno dice lo que no hace. «Nonno no limpia la memoria.» «Nonno no puede cerrar otras apps.» «Esto no llama a emergencias.»
- **Avisos**: primero la lección, luego qué hacer. «Si un anuncio dice que el teléfono se va a llenar en minutos, es una estafa. No instales nada. Pregúntale a tu familiar.»
- **Ejemplos**: empiezan por «Por ejemplo,».
- **Errores**: en texto, nunca solo en color. «Ese PIN no es correcto. Inténtalo de nuevo.»
- **Mayúsculas**: oración (solo la primera). Nombres de apps y de botones de Nonno con mayúscula inicial: Ayuda, Familia, Opciones.
- **Botones**: verbo o destino, una línea: «Abrir Play Store», «Ya lo anoté», «Escribir a mi familiar», «Volver».
- **Sin emoji**, sin signos de exclamación salvo la marca «!» del aviso, sin jerga técnica frente a la persona («filtro», «rol» solo en pantallas del familiar).
- **Estados vacíos**: qué falta y a quién pedirlo. «Pídele a quien te ayuda con el teléfono que abra Ayuda contigo.»
- **Slogan**: «Nonno dice que no.» No cambia.

## VISUAL FOUNDATIONS
- **Dirección: Tonal profundo** (plan 019, JC, 2026-12-24). Los botones de cada día son un bloque de color de verdad, con el nombre en una tinta oscura del mismo color y el borde en el color pleno. Lo premium está en el medallón, el reloj fino, las filas con borde y Ajustes en tarjetas. Lo accesible no cambia.
- **Color principal, configurable**: el familiar elige uno de seis en Ajustes → Inicio y apariencia → **Color** («Por ejemplo, los botones del inicio»). Petróleo `#0B4F6C` por defecto, Marino `#1F3A6B`, Índigo `#3B3B8F`, Ciruela `#5E2A5C`, Cacao `#6A3B22`, Grafito `#33404F`. Se pone con `data-palette="…"` en cualquier antepasado; sin él, Petróleo. Cada uno trae su pleno, su tono (34 % sobre crema; 30 % sobre noche en oscuro), su tinta (35 % del color con navy) y su tono suave (10 %; 16 % en oscuro). Los valores están en `tokens/colors.css` y en la tarjeta «Seis colores». Es una lista medida, no un selector libre: todo texto pasa 7:1 sobre su fondo y todo borde 3:1, en claro y en oscuro.
- **Lo fijo**: crema `#FFFCF5` de fondo y navy `#14213D` de texto; secundario `#43506B`. Acción `#09623A` solo para Teléfono (el gesto de marcar); peligro `#A61B1B` para Necesito ayuda, Quitar, Desemparejar; aviso `#FFD166` para la marca «!». Su color dice algo, por eso ningún color principal es verde, rojo ni amarillo. Tintes: aviso y banda `#FFF4D6`, peligro `#FBEAEA`; la nota info va en el tono suave del color. Borde neutro `#878C99` (3,3:1 sobre crema) y `#9AA6C0` en oscuro. Oscuro `#0F1B2E` con acentos aclarados (`#7FD9A8`, `#FFB4AB` y el oscuro de cada color).
- **Roles que leen los componentes**: `--nn-tone` / `--nn-on-tone` / `--nn-tone-edge` (el botón de cada día), `--nn-medal` / `--nn-on-medal` (el medallón), `--nn-accent` (el día del reloj, los íconos de las filas tranquilas, los chevrons de Ajustes), `--nn-tone-soft` / `--nn-on-tone-soft` (lo elegido, la nota info, «En orden»), `--nn-edge` (borde neutro), `--nn-page` / `--nn-card` (página y tarjeta de Ajustes). Nunca un color suelto.
- **Tipo**: Atkinson Hyperlegible Next, variable. Roles: reloj 84 semibold con cifras tabulares y −0,03em, que se achica al ancho de la pantalla; día 26/30 semibold en el color; fecha 22/28; título 32/38 negrita; fila 26/30 semi; botón 24/28 negrita; cuerpo 22/30; ayuda 20/28; nombre de ícono 20/24; códigos 48 negrita tabular. Interlineado ajustado (JC, 2026-12-24): unos 1,15 en filas y botones, 1,35 en el cuerpo, 1,4 en la ayuda, para que un texto en dos líneas no se coma la pantalla. Escala propia 1 · 1,25 · 1,5 · 1,75 (`--nn-text-scale`); el título crece al 35 % de esa escala y la fila al 60 %, como la escala no lineal de Android 14. Con texto grande: el inicio pasa a una columna cuando un nombre no cabe en dos (como `visibleColumns()` en `GridColumns.kt`), C-CHOICE a una por fila, y el estado o el interruptor de una fila baja debajo del título. Un botón puede pasar a dos líneas entre palabras; nunca se parte una palabra.
- **Espaciado**: 4 · 8 · 12 · 16 · 24 · 32 · 48. Margen de pantalla 24, del inicio 16, piezas separadas 16.
- **Radios**: botón del inicio 28 (alto mínimo 132), tarjeta y botón 24, fila tranquila 20 (alto 72), campo y nota 12, ícono 16, etiqueta sobre foto 8, Volver y chips en píldora. Medallón redondo de 48. Trazo 2; elegido 4.
- **Fondos**: crema liso o una foto local recortada a pantalla completa. Sin degradados, sin texturas, sin ilustraciones en pantallas de uso. Ajustes va en el contenedor crema `#F3ECDC` con las tarjetas en crema (en oscuro, noche y tarjetas `#1B2B45`).
- **Sobre foto**: el reloj va en una placa crema; los botones básicos son opacos (el tono es un color sólido, y las filas tranquilas llevan el fondo crema detrás del borde); los nombres del clásico van sobre una etiqueta crema de radio 8. Nunca blur ni transparencia sobre texto.
- **Tarjetas**: sin sombra y sin borde de color lateral. Las de Ajustes son crema de radio 24 sobre el contenedor. Las notas son bloques tintados de radio 12; el aviso y la banda llevan borde neutro. Las elevadas (diálogo, hoja, notificación) usan sombra de 4 dp en claro y cambian de tono sin sombra en oscuro.
- **Bordes**: 2 dp. El botón de cada día y el botón secundario en el color pleno; las filas tranquilas, los avisos del Dynamic Header y lo no elegido en el borde neutro; Volver y los campos en `--nn-outline`. Discontinuo solo para lugares vacíos y zonas de arrastre, y para el «papel» del código de recuperación.
- **Pulsado**: capa navy al 14–16 % encima del relleno (equivale al ripple). Sin escala, sin rebote. Sin hover (es táctil).
- **Movimiento**: mínimo. 120–220 ms, `cubic-bezier(.2,0,0,1)`, solo para cambiar de estado (interruptor, ancho del punto de página, ícono levantado). Respeta reducir movimiento.
- **Foco**: anillo de 3 px en primario.
- **Iconos**: marcas sólidas de 24 de `res/drawable`; los íconos de apps del sistema son los reales del teléfono.
- **Diseño**: una columna. Volver fijo arriba; acción principal fija abajo en SH-FORM; reloj fijo en el inicio; zona fija del clásico siempre visible.
- **Imágenes**: no hay fotografía de marca. La foto del inicio es del familiar y no sale del teléfono.

## ICONOGRAPHY
- Set propio y mínimo, copiado de `app/src/main/res/drawable` a `assets/icons/`: `tile-family`, `tile-help`, `tile-sos`, `tile-storage`, `tile-delivery`, `stat-shield` (ahora `ic_stat_nonno`) (24×24, relleno sólido, `currentColor`). Están en el componente `Glyph` como datos de trazado.
- Chevron: línea de 2 dp, igual que el que dibuja `NonnoComponents.kt`.
- Apps del sistema (Teléfono, Mensajes, Cámara, Fotos y las permitidas): en el teléfono, su ícono real, pedido al sistema. En los mocks se usan sustitutos de **Material Icons** rellenos (misma familia que las marcas de `res/drawable`): `assets/icons/app-*.svg` y `Glyph` (phone, messages, camera, photos, store, browser, files, settings…). Apps de terceros con marca propia (WhatsApp, Facebook, TikTok) se ven con su primera letra, el fallback del código: no se dibujan logos ajenos.
- Sin fuente de íconos, sin emoji, sin caracteres Unicode como ícono. La única marca tipográfica es «!» dentro de un círculo ámbar en C-NOTE-WARN.
- Ícono de la app: escudo crema con la n calada sobre navy (`assets/brand/nonno-icon.svg`) y monocromo. La wordmark no es ícono.

## Componentes (inventario C- del brief)
Namespace del bundle: `window.NonnoLauncherDesignSystem_71753f`.
- `components/text/` — **ScreenHeader** (C-HEADER), **Body** (C-BODY), **Help** (C-HELP)
- `components/actions/` — **Button** (C-BUTTON-PRIMARY / SECONDARY / DANGER), **BackButton** (C-BACK), **HelpDoor** (C-HELPDOOR)
- `components/feedback/` — **Note** (C-NOTE-INFO / C-NOTE-WARN), **Chip** (C-CHIP), **Sheet** (C-PAGEMENU + C-DIALOG, SH-OVERLAY)
- `components/forms/` — **Field** (C-FIELD), **Choice** (C-CHOICE), **SwitchRow** (C-SWITCH), **Section** (C-SECTION), **ValueRow** (C-VALUE), **FeatureToggle** (C-FEATURE: una función del catálogo con «Así se ve», plan 018), **ListRow** (C-ROW)
- `components/pin/` — **Keypad** (C-KEYPAD), **PinMask** (C-MASK), **Code** (C-CODE), **QrBlock** (C-QR)
- `components/home/` — **DynamicHeader** (C-HEADER), **Clock** (C-CLOCK), **Tile** (C-TILE), **HomeIcon** (C-ICON), **Dock** (C-DOCK), **Slot** (C-SLOT), **PageDots** (C-DOTS), **Backdrop** (C-BACKDROP)
- `components/shells/` — **Screen** (SH-SCREEN / SH-FORM / SH-LIST), **Notification** (SH-NOTIF)
- `components/core/` — **Glyph**, **AppMark**

### Adiciones intencionales
- **Glyph**: envuelve las marcas de `res/drawable` para no repetir trazados.
- **AppMark**: la placa crema del logo (LogoPlate 48, radio 16) y la marca redonda del clásico; en el código vive dentro de HomeScreen.kt.
- **Sheet** reemplaza C-PAGEMENU y C-DIALOG (el brief permite que sean la misma pieza).
- SH-HOME-BASIC y SH-HOME-CLASSIC no son componentes: son la composición del UI kit.

### Cambios propuestos a piezas (resumen)
Dynamic Header (2026-12-28): arriba de los dos inicios, de un solo alto; el reloj, o un aviso en su lugar con la hora en una línea. Reemplaza a la banda del inicio.

Tonal profundo (plan 019): Tile en tono con el medallón y el nombre centrados · Clock fino con el día en el color · Note con su botón · Section como tarjeta · Choice, Chip y SwitchRow en el color · Button secundario en el color.

Antes: Tile en tres pesos (media, ancha, fila tranquila) · Note con frase-título y tamaño grande · Dock visible en reposo · PinMask en cajas de 56 · Code como «papel» discontinuo · SwitchRow con la palabra del estado · BackButton con chevron · Button con sublínea opcional. Detalle por pantalla en el UI kit.

## UI kit
`ui_kits/nonno-app/index.html` — teléfono navegable con las 19 superficies S-, cada una con sus estados, la lista de piezas (se queda / cambia / se funde / nueva), las reglas rojas y las ideas que tocan una regla, marcadas aparte. Claro/oscuro, escala de texto y los seis colores en la barra izquierda; la fila «Color» de Opciones también cambia el color.

## Índice
- `_ds_bundle.js` — los componentes compilados; se rehace con `scripts/build-design-bundle.mjs` (en la raíz del repo) después de tocar `components/` o `ui_kits/`.
- `styles.css` — punto de entrada (solo `@import`).
- `tokens/` — `fonts.css`, `colors.css` (los seis `[data-palette]`, claro y `[data-theme="dark"]`), `typography.css`, `spacing.css`, `base.css`.
- `assets/fonts/` — Atkinson Hyperlegible Next (TTF variable) + OFL.
- `assets/brand/` — `nonno-icon.svg`, `nonno-icon-mono.svg`, `nonno-wordmark-navy.svg`, `nonno-wordmark-n-escudo.jpg` (boceto viejo), `nonno-personaje-boceto.jpg`.
- `assets/icons/` — marcas de `res/drawable`.
- `guidelines/` — tarjetas de color, tipo, espaciado, marca.
- `components/` — ver arriba.
- `ui_kits/nonno-app/` — recomposición de pantallas.
- `SKILL.md` — para usar como skill de agente.
