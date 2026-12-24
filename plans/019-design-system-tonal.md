# Plan 019 — Design system Tonal profundo y color principal configurable

**Estado: EN CURSO** (desde el 2026-12-24; paso 1, el kit, publicado y esperando la revisión de JC). Va **primero**, antes del plan 018 (JC, 2026-12-24): así las capturas de referencia del 018 nacen con el aspecto nuevo. Sale en su propia versión.

## Por qué

JC (2026-12-24): el design system «me gusta, es accesible y básico», pero quiere «que el esquema de colores primarios sea configurable» y «que se vea un poco más premium sin perder lo accesible y básico, encontrar ese sweet spot».

La exploración está en el lienzo «Nonno · Pasada al design system» (https://claude.ai/artifact/GZ3pnDxNeZaUjxrxfCApsm), en este orden:

1. Se compararon tres direcciones: Papel, Tonal y Medallón. JC eligió Tonal.
2. En la revisión de la mesa se vio que el tono pálido de Tonal (14 %) pierde el **bloque de color** que la persona reconoce, sobre todo con cataratas.
3. Se dibujaron dos ajustes y una simulación de cataratas: Sólido fino y Tonal profundo. JC eligió **Tonal profundo**.

Pasa `SCOPE.md` por la regla 1 (el familiar elige cómo se ve el teléfono de su papá) y por «Lo que vendemos».

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | **Dirección Tonal profundo:** los botones de cada día son un bloque de color de verdad (el color al 34 % sobre crema), con el nombre en una tinta oscura del mismo color y el borde en el color pleno. Lo premium de Tonal se queda: medallón, nombre a la izquierda, reloj fino, filas con borde, Ajustes en tarjetas. Reemplaza al Tonal pálido elegido antes ese mismo día | JC, 2026-12-24 |
| D2 | **Seis colores principales**, con **Petróleo por defecto** (el de hoy): Petróleo, Marino, Índigo, Ciruela, Cacao y Grafito. Los elige el familiar en Ajustes → Inicio y apariencia → Color | JC, 2026-12-24 |
| D3 | **Quedan fijos el verde de Teléfono, el rojo de Necesito ayuda y el ámbar del aviso**, sólidos y con el texto en crema, porque su color dice algo. Ningún color principal es verde, rojo ni amarillo | JC, 2026-12-24 |
| D4 | **Una lista medida, no un selector libre:** todo texto pasa 7:1 sobre su fondo, en claro y en oscuro, y todo borde pasa 3:1 | JC, 2026-12-24 |
| D5 | Va antes del plan 018 | JC, 2026-12-24 |
| D6 | **El ajuste se llama «Color»**, con la ayuda «Por ejemplo, los botones del inicio.» (era el Abierto) | JC, 2026-12-24 |
| D7 | **El reloj y los botones de cada día van centrados** (el medallón arriba y el nombre debajo, al centro). Corrige «nombre a la izquierda» de D1. Las filas tranquilas y la banda siguen como filas, alineadas a la izquierda con su chevron | JC, 2026-12-24, al revisar el kit |

## Los colores (medidos con WCAG 2.2)

| Color | Color pleno (claro / oscuro) | Tono del botón (claro) | Tinta del nombre (claro) | Tono del botón (oscuro) | Nombre sobre tono (claro) | Nombre crema sobre tono (oscuro) | Crema sobre color pleno |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Petróleo | `#0B4F6C` / `#8CCBE6` | `#ACC1C6` | `#11314D` | `#345065` | 7,1:1 | 8,3:1 | 8,7:1 |
| Marino | `#1F3A6B` / `#A9C3EE` | `#B3BAC6` | `#182A4D` | `#3D4D68` | 7,3:1 | 8,3:1 | 10,9:1 |
| Índigo | `#3B3B8F` / `#B9B8F2` | `#BCBAD2` | `#222A5A` | `#424A69` | 7,2:1 | 8,5:1 | 9,3:1 |
| Ciruela | `#5E2A5C` / `#E2B4DD` | `#C8B5C1` | `#2E2448` | `#4E4962` | 7,4:1 | 8,4:1 | 10,4:1 |
| Cacao | `#6A3B22` / `#E9BE9E` | `#CCBAAD` | `#322A34` | `#504C50` | 7,4:1 | 8,2:1 | 9,1:1 |
| Grafito | `#33404F` / `#C2CCD8` | `#BABCBD` | `#1F2C43` | `#455061` | 7,3:1 | 8,0:1 | 10,3:1 |

- **Tono del botón:** el color al 34 % sobre crema (en oscuro, al 30 % sobre noche). Se lee como bloque de color.
- **Tinta del nombre:** el color mezclado con navy (35 % del color). En oscuro el nombre va en crema.
- **Borde:** 2 dp en el color pleno. Da 8,7:1 o más contra crema, y en oscuro el color oscuro da 9:1 o más contra noche.
- **Medallón:** el color pleno con el ícono en crema (en oscuro, el color oscuro con el ícono en noche).
- **Fijos:** acción `#0A6B3F` / `#7FD9A8`, peligro `#A61B1B` / `#FFB4AB`, aviso `#FFD166`. Crema, navy, noche y los secundarios no cambian. Borde neutro: `#878C99` en claro (3,3:1 sobre crema) y `#9AA6C0` en oscuro.

## Cómo se ve Tonal profundo (del lienzo)

- **Botones del inicio (Básico):**
  - **De cada día:** fondo en el tono, borde de 2 dp en el color pleno, medallón de 48 en el color con el ícono en crema, nombre en la tinta, 24 negrita. El medallón y el nombre van centrados (D7). Radio 28, alto mínimo 132.
  - **Teléfono:** relleno sólido de acción.
  - **Necesito ayuda:** relleno sólido de peligro.
- **Reloj:** centrado (D7), 84/88 SemiBold, con cifras tabulares y un poco menos de espacio entre letras. El día va en el color, 26 SemiBold. La fecha va en secundario, 22.
- **Filas tranquilas** (Espacio, Ayuda): sin relleno, borde neutro de 2 dp, radio 20, alto 72, ícono en el color y chevron.
- **Ajustes:** el fondo de la página en el contenedor crema (`#F3ECDC`), las tarjetas en crema y radio 24. El interruptor con la pista en el color y la palabra del estado debajo.
- **Banda del inicio** (aviso): tono ámbar (`#FFF4D6`), borde neutro, marca «!» ámbar y el botón en el color.
- **Oscuro:** fondo noche, botones en el tono oscuro con su borde y el nombre en crema, tarjetas `#1B2B45`. Sin sombras.
- **Lo que no cambia:** Atkinson Hyperlegible Next, botones de 56 o más, texto de 20 o más, nada de degradados ni transparencias sobre texto, y el color nunca es la única señal.

## Pasos

1. **Kit de diseño** (`design/system/`):
   - `tokens/colors.css` con los seis colores como conjuntos `[data-palette="…"]` (pleno, tono, tinta y sus valores de oscuro). Petróleo por defecto.
   - Los componentes en Tonal profundo: `Tile`, `Clock`, `Button`, `SwitchRow`, `Note` y la banda, `Section`, `ListRow`, `Choice`, `Chip`.
   - Las pantallas del UI kit.
   - Republicar el design system «Nonno Launcher Design System».
   - **JC lo revisa antes del código.**
2. **Tema en Compose:**
   - `ui/theme/Color.kt` con `NonnoPalette` (los seis, con los valores de la tabla).
   - `NonnoTheme` recibe la paleta.
   - `NonnoSurfaces` suma el tono, la tinta y el borde neutro.
3. **El ajuste:** `FamilySettings` guarda la paleta (`KEY_PALETTE`). Un valor ausente o corrupto da Petróleo (reglas 6 y 13). En Ajustes → Inicio y apariencia, la fila «Color» con `ChoiceCards`: muestra y nombre de cada color. En el 018 pasa al catálogo con su «Así se ve».
4. **Piezas:** los botones del inicio Básico (`HomeScreen.kt`, `BasicHomeLayout.kt`), el reloj, las filas tranquilas, las tarjetas y el interruptor de Ajustes, y la banda de la entrega, en Tonal profundo. El Clásico conserva los íconos reales del sistema.
5. **La foto de fondo de hoy** (F1) con el estilo nuevo: los botones del Básico son opacos y el reloj va en su placa (hoy al 85 %, `PHOTO_PLATE_ALPHA`). Las otras maneras (en su marco y junto al reloj) y la pantalla de bloqueo son el plan 021.
6. **Prueba de contraste** (lógica delicada, `SCOPE.md`): `PaletteContrastTest` calcula la relación WCAG de cada par de cada color, en claro y oscuro. Falla con un texto bajo 7:1 sobre su fondo o un borde bajo 3:1. Un color nuevo no entra sin pasarla.
7. **Docs:** `CLAUDE.md` (Design), `design/system/readme.md` (fundamentos visuales), `docs/FEATURES.md` (la fila «Color»), entrada en `DECISIONS.md`.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 12 | Un color que se lee peor, o botones que no se reconocen | Lista medida (D4), bloque de color al 34 %, borde en el color pleno, prueba de contraste |
| 12 | El color como única señal | Cada botón conserva su nombre y su ícono; Teléfono y Necesito ayuda siguen sólidos |
| 13 | Quien actualiza ve otro inicio sin pedirlo | Petróleo por defecto; el cambio de estilo se anuncia en las notas de la versión |
| 15 | Piezas con el estilo viejo y el nuevo mezcladas | Todo pasa a Tonal profundo en la misma versión |

## Verificación

- Pruebas (incluida la de contraste), lint y los release de los dos sabores.
- En emulador: los seis colores en claro y oscuro, al 200 %, con TalkBack, en Básico y Clásico, con y sin foto de fondo.
- Actualizar sobre 0.3.0: el inicio queda en Petróleo y todos los ajustes siguen igual.
- Lista de `docs/INTEGRATION.md` §4.
- Con los papás de JC: ¿reconocen los botones igual de rápido que antes?

## Medido al pasar el kit (2026-12-24)

- Los seis colores cumplen la tabla de arriba: el nombre sobre el tono da de 7,1 a 7,4:1, crema sobre el tono oscuro de 8,0 a 8,5:1 y crema sobre el pleno de 8,7 a 10,9:1.
- **Tono suave** (nuevo, para lo elegido, la nota info y «En orden»): el color al 10 % sobre crema y al 16 % sobre noche. La tinta sobre él da 11:1 o más y la crema en oscuro 11,7:1 o más.
  - Petróleo `#E7EBE7` / `#23374B`; Marino `#E9E9E7` / `#28364D`; Índigo `#EBE9EB` / `#2A344D`; Ciruela `#EFE7E6` / `#31334A`; Cacao `#F0E9E0` / `#323540`; Grafito `#EBE9E4` / `#2C3749`.
  - En oscuro, «Elegido» va en crema: el color oscuro sobre el tono suave queda bajo 7:1 en Índigo y Marino.
- **Teléfono** (crema sobre `#0A6B3F`) da **6,4:1**. Es un color fijo (D3): pasa AAA como texto grande (24 negrita), no 7:1. Queda anotado; JC decide si se oscurece el verde.
- **El borde neutro `#878C99`** da 3,3:1 sobre crema pero **2,9:1 sobre el contenedor** `#F3ECDC`. Por eso en Ajustes las tarjetas no llevan borde, y la banda y las filas tranquilas van sobre crema.

## Texto grande (JC, 2026-12-24, al revisar el kit)

JC: «en 1.75x se desborda el texto», y los textos que caen en dos líneas ocupan mucho espacio. El kit queda así, y el paso 2 lo lleva a Compose:

- **Interlineado ajustado:** título 32/38, fila 26/30, botón 24/28, cuerpo 22/30, ayuda 20/28, nombre de ícono 20/24, día 26/30, fecha 22/28. Va a `ui/theme/Type.kt`.
- **Lo grande crece menos** con el tamaño de texto de Nonno: el título al 35 % de la escala y la fila al 60 %, como la escala no lineal de Android 14. Medido en la fuente: «emparejamiento» (242 px a 32) cabe en 360 dp a 1,75.
- **El reloj se achica al ancho** de la pantalla; el día y la fecha se parten en líneas.
- **El inicio Básico pasa a una columna** cuando un nombre no cabe en dos líneas, con la regla que ya usa `visibleColumns()` (`GridColumns.kt`). C-CHOICE pasa a una por fila.
- **Las filas de Ajustes** bajan el interruptor o el estado debajo del título cuando no caben al lado.
- **Un botón puede ir en dos líneas, entre palabras.** Nunca se parte una palabra. Esto cambia la regla del brief «etiquetas de botón en una línea»: gana la regla 12 (funciona al 200 %).
- Verificado en el kit: todas las pantallas y estados a 1, 1,25, 1,5 y 1,75, sin texto fuera de su caja ni de la pantalla.

## Abierto

Nada. El nombre del ajuste quedó en «Color» (D6).
