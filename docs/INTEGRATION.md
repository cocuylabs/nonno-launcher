# Cómo entra una función en Nonno

Nonno es **un solo producto**, no una colección de funciones (JC, 2026-12-24: «todas deben ir con una buena UI para que se sienta bien integrado, no un mess; esto es crítico y es el producto»). Y es **lo que vendemos** (JC, 2026-12-24): que cada función se vea parte del mismo diseño, que respete su espacio y el de las demás, y que encenderla sea un toque con un ejemplo visual de lo que hace. Este archivo es el contrato que cumple cada función antes de salir. Es la regla 15 de [`CRITICAL.md`](CRITICAL.md).

**Lo garantiza el código, no la memoria:**

- **El catálogo de funciones** (`ui/features/FeatureCatalog.kt`). Cada función configurable se declara una vez: página, posición, control, valor por defecto, lugar en el inicio y vista previa. Cada página de Ajustes recorre su lista del catálogo en ese orden, y `FeatureCatalogTest` falla si dos funciones chocan en una página, en un botón del inicio o en la banda, o si falta un texto en un idioma.
- **El mapa del espacio**, [`FEATURES.md`](FEATURES.md). Lo genera esa prueba con cada función, su lugar y su valor por defecto, y falla si el archivo del repo no coincide.
- **«Así se ve»** (`ui/FeatureToggle.kt`) junto a cada interruptor y cada grupo de opciones, plegado detrás de «Ver cómo se ve»: una muestra viva hecha con los componentes reales de la función (`ui/features/FeaturePreviews.kt`). Un interruptor o una opción del catálogo sin vista previa no compila.
- **La banda del inicio** (`ui/HomeBanner.kt`): una pieza, una sola a la vez, con la prioridad fija de `BannerSlot`. Cada función le pasa su aviso al inicio por `extraNotices`; el inicio elige el de mayor prioridad.
- **Los botones nuevos de Nonno empiezan ocultos** (`HomeTiles.OPTIONAL`): el inicio de quien actualiza no cambia hasta que el familiar los muestra en «Botones del inicio» (regla 13).
- **Las piezas comunes filtran los toques repetidos** (`guarded()` en `ui/TapGuard.kt`, plan 012). Una pieza nueva de `ui/` que se toca envuelve su clic igual.
- **Quitar algo de una lista pide confirmación** con `ConfirmRemove` (regla 8).
- **Recordatorios a una hora** (medicamentos, «Estoy bien», la entrega): `clock/ReminderAlarm.kt`, dos alarmas inexactas sin el permiso de alarmas exactas.
- **El guardia en CI:** capturas de referencia (Roborazzi, `CatalogScreenshotTest`, en `app/src/test/screenshots/`) en claro, oscuro, al 100 % y al 200 %, y `scripts/ui-guard.sh` contra tamaños, colores, toasts, diálogos y el `Button` de Material fuera de `ui/`.

**Agregar una función:** declararla en el catálogo con su página, posición, control, lugares y vista previa; dibujar su caso en la página de Ajustes; correr las pruebas (reescriben `FEATURES.md`) y `./gradlew recordRoborazziPlayDebug`; revisar el diff del mapa y de las capturas.

Las pantallas, los componentes y los tokens que se nombran aquí existen hoy en `ui/NonnoScreen.kt`, `ui/NonnoComponents.kt` y `ui/theme/Tokens.kt`. La referencia visual es el kit de `design/system/` (su `readme.md` tiene los fundamentos de contenido y visuales).

## 1. Un lugar para cada cosa

Ninguna función inventa su propio lugar. Usa uno de estos.

### En el inicio

| Lugar | Qué va | Hoy |
| --- | --- | --- |
| **Botón** (grilla del Básico, ícono del Clásico) | Algo que la persona abre | Teléfono, Mensajes, Familia, SOS, Entrega, Espacio, Ayuda; ocultos de inicio: Favoritos, «¿Esto es una estafa?», Linterna, Lupa |
| **Banda del inicio** (ancha, arriba de la grilla; en el Clásico, bajo el reloj) | Algo que la persona tiene que saber **ahora**. **Una sola a la vez** | Avisos del teléfono, medicamento, entrega abierta, «Estoy bien», tarjeta de la semana |
| **Filas tranquilas** (bajo la grilla) | Botones de uso ocasional | Entrega cerrada, Espacio, Ayuda (`UxFlags.quietHomeRows`) |
| **Reloj** | La hora, la fecha y el momento del día | Reloj, día con el momento del día («Jueves por la tarde») y fecha |

**La banda del inicio nunca se apila.** Si hay más de una cosa, se muestra la de mayor prioridad, y el resto queda en «Para revisar» dentro de Ajustes. Prioridad, de mayor a menor:

1. Sin señal o modo avión (plan 004)
2. El teléfono en silencio (plan 004)
3. Un medicamento que toca ahora (plan 010)
4. Batería baja (plan 004)
5. Entrega abierta (existe)
6. «¿Le avisas a tu familia que estás bien?» (plan 015)
7. Sin internet (plan 004). Las llamadas siguen funcionando, así que va debajo de la entrega y de «Estoy bien»: a quien no tiene datos fuera de casa se los taparía todo el día.
8. «Tu familiar tiene que activar Nonno» (plan 020). Nunca pide dinero a la persona.
9. Tarjeta de la semana (plan 006). Nunca le quita el lugar a un problema.

El orden vive en `BannerSlot` (`ui/features/FeatureCatalog.kt`) y lo dibuja `HomeBanner`; `FeatureCatalogTest` falla si dos funciones piden el mismo lugar.

Un problema que la persona puede arreglar lleva el botón que lo arregla («Activar el sonido»). Uno que no, dice a quién llamar.

### Fuera del inicio

- **Pantalla de la persona:** `NonnoScreen` o `NonnoForm`, una acción principal fija abajo, Volver fijo arriba (regla 2), el tipo de `NonnoType`.
- **Notificación:** solo para lo que pasa con el teléfono bloqueado o desde otra app (una llamada, una app nueva, un medicamento). Una por cosa, con el ícono `ic_stat_nonno`, el título según la [voz](VOICE.md) y un toque que abre la pantalla de Nonno que corresponde. Nada de notificaciones de «consejo».
- **Hoja** (`NonnoSheet`): elegir entre pocas cosas sin salir de la pantalla. Tocar fuera la cierra.
- **Nunca:** un toast, un diálogo que aparece solo, una pantalla con estilo propio, un permiso pedido sin explicar para qué.

### En los Ajustes de Nonno (familiar, detrás del PIN)

Cada función vive en **una** de las páginas que ya existen. Una página nueva solo con una entrada en `DECISIONS.md`.

| Página | Qué va |
| --- | --- |
| Inicio y apariencia | Botones del inicio, modo, foto, tema, texto, reloj, la banda del inicio |
| Llamadas | Aviso de llamadas, silenciar naranja y rojo, números silenciados y rechazados, siempre suenan, la app de teléfono, la voz en las llamadas |
| Apps | Apps permitidas, apps nuevas, apps de cuidado |
| Seguridad del teléfono | Lista de protección, acceso especial, compartir mensajes con Nonno |
| Herramientas | Lo que resuelve un dolor puntual y se enciende aquí: Necesito ayuda, entrega, espacio del teléfono, favoritos, «¿Esto es una estafa?», linterna, lupa, medicamentos, «estoy bien», resumen semanal, palabra secreta, tarjeta de la semana, cambios a distancia, respaldo. Cada una con botón tiene «Mostrar en el inicio» (plan 022) |
| Familia y PIN | Emparejamiento, mensajes al familiar |
| Este teléfono | Estado, avisos del teléfono, permisos, apps predeterminadas |
| Acerca de Nonno | Versión, términos, privacidad |

**Configurar es fácil:**

- **Una fila por función**, declarada en el catálogo y dibujada con `FeatureToggle`: el título, una línea de resumen (las llaves `*_short`), el interruptor o las opciones, y **«Así se ve»** (plegado, se abre con «Ver cómo se ve»), la miniatura de la función encendida, con «Encendido» y «Apagado» para comparar. Lo largo va en «Más sobre esto».
- **Elegir es tocar:** `ChoiceCards` para 2 a 4 opciones, nunca un campo libre si una lista alcanza.
- **El valor por defecto está escrito en el plan** y es el más seguro para la persona (regla 1). Regla general: lo que avisa de un problema en el teléfono nace **encendido**; lo que suena, envía algo o cambia cómo se contesta nace **apagado** hasta que el familiar lo activa.
- **«Para revisar»** arriba de Ajustes junta lo que pide atención.
- **El asistente** (plan 005) presenta las funciones importantes en la primera configuración, con su valor por defecto ya puesto. Nada se configura solo en el asistente: todo lo que ofrece también está en su página.

## 2. Mismas piezas

- Solo los componentes de `ui/NonnoComponents.kt` y `ui/NonnoScreen.kt`. Si hace falta uno nuevo, se agrega ahí y al kit de `design/system/`, y lo usa la próxima función que lo necesite.
- Tamaños, márgenes y radios de `Tokens.kt` (`Space`, `Radius`, `Measure`); colores del tema. Nunca un `dp` ni un color sueltos.
- Íconos: marcas sólidas de 24 en `res/drawable`, dibujadas como las que existen (`ic_tile_*`). Siempre con texto.
- Textos según [`VOICE.md`](VOICE.md), en los tres idiomas, y sus entradas en [`TEXTOS-REVISION.md`](TEXTOS-REVISION.md).

## 3. Diseño antes del código

Cada plan con pantallas nuevas pasa primero por el kit de `design/system/`: las pantallas en claro y en oscuro, el lugar en el inicio y la fila en Ajustes. **JC lo revisa antes de escribir el código.** Si el diseño cambia una regla roja del kit, la idea va detrás de un flag en `UxFlags`, apagada hasta que JC la confirme.

## 4. Lista antes de salir

Una función sale cuando cumple todo esto, y su plan lo anota:

- [ ] Tiene su lugar (sección 1) y no agrega uno nuevo.
- [ ] Está en el catálogo, con su vista previa «Así se ve», y `FEATURES.md` muestra su lugar sin pisar a otra.
- [ ] Se configura en una fila de su página de Ajustes, con su valor por defecto escrito en el plan.
- [ ] Funciona en el inicio Básico y en el Clásico, con y sin foto de fondo.
- [ ] Se lee entera al 200 % de fuente, con TalkBack, en claro y en oscuro (regla 12).
- [ ] No deja ninguna pantalla sin salida (regla 2), y si falla o le falta un permiso, explica qué pasa (regla 6).
- [ ] Textos en en, es y pt-BR con la voz de Nonno (regla 14).
- [ ] Las capturas de referencia de su vista previa y de cada pantalla nueva están en el repo, JC las revisó contra el kit, y el guardia pasa.
- [ ] No suma una notificación, un permiso ni una banda que no estén en su plan.

## 5. Lo que hace un desorden

Esto es lo que se evita, y se rechaza en una revisión:

- Avisos apilados en el inicio, o el mismo problema dicho en dos lugares distintos.
- Una función con su propio estilo de botón, de tarjeta o de color.
- Un ajuste escondido en una pantalla suelta, fuera de su página.
- Una pantalla que hace dos cosas.
- Pedir un permiso al abrir la app, sin contexto.
- Notificaciones que no piden hacer nada.
