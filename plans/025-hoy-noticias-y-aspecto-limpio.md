# Plan 025 — La página «Hoy», «Noticias» y el aspecto limpio del clásico

**Estado: HECHO EN CÓDIGO** (2026-12-29), sin publicar. Falta: que el papá de JC lo pruebe, y un selector de la app de noticias para el familiar (hoy Nonno elige solo: Brave, si no el navegador).

## Por qué

JC (2026-12-29): a su papá, que se maneja bien con el teléfono, le encanta el feed que algunos launchers muestran al deslizar a la derecha. Y es orgulloso: le gusta la vista limpia de un launcher normal, no una que se vea «para viejos». Nonno no tiene ninguna de las dos cosas.

Pasa `SCOPE.md` por la regla 1: un familiar lo pide por su nombre, para que la persona no cambie de launcher (y pierda los avisos de llamadas y la cuarentena de apps).

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | **Una página «Hoy» en el inicio clásico, a la izquierda de la primera**: se llega deslizando a la derecha, como entre las otras páginas, o tocando su punto, que lleva una marca propia. No es un gesto escondido: es el mismo de las páginas, con su punto a la vista (regla 5) | JC, 2026-12-29 |
| D2 | **«Hoy» muestra lo que Nonno ya tiene, sin internet**: las fotos de la familia, la tarjeta de la semana, los recordatorios del día y una tarjeta «Noticias». Nonno no trae titulares: no tiene permiso de internet (`SCOPE.md`) | JC, 2026-12-29 |
| D3 | **«Noticias» abre la app de noticias que elige el familiar**, con Brave sugerido: bloquea anuncios y rastreadores, por donde entran las estafas de un feed, y su inicio trae su propio feed. Al abrirla sale el aviso del navegador que ya existe (apps cuidadosas) | JC, 2026-12-29 |
| D4 | **En el inicio básico**, que no tiene páginas: «Hoy» y «Noticias» son dos botones opcionales | JC, 2026-12-29 |
| D5 | **El aspecto limpio es una opción del clásico**, no un tercer modo: íconos y letra de tamaño normal, sin bandeja marcada, la foto de fondo protagonista. Lo que protege no cambia (avisos de llamadas, cuarentena de apps, Ayuda alcanzable) | JC, 2026-12-29 |
| D7 | **En el aspecto limpio, los nombres de los íconos van en 18**, debajo de los 20 del texto (regla 5 de producto): es una opción del familiar, apagada de fábrica, para quien se maneja bien | JC, 2026-12-29 |
| D6 | Todo apagado de fábrica y en Ajustes → Herramientas («Página Hoy», «Noticias» con su app) y Ajustes → Inicio y apariencia («Aspecto limpio», solo con el clásico) | `INTEGRATION.md` |

## Integración

- **Inicio:** la página «Hoy» (clásico) o los botones «Hoy» y «Noticias» (básico, `HomeTiles.OPTIONAL`). El Dynamic Header sigue arriba en «Hoy», con sus avisos.
- **Ajustes:** tres filas en el catálogo de funciones, cada una con «Así se ve». «Noticias» elige la app entre las permitidas; sin app elegida, sugiere Brave y abre su ficha en Play.
- **Por defecto:** apagado. Una actualización no cambia el inicio de nadie.

## Pasos

1. **Kit (JC revisa):** S-HOME-CLASSIC con la página «Hoy» y su punto; la tarjeta «Noticias»; el aspecto limpio, en claro, oscuro y con foto; los botones del básico; las tres filas de Ajustes.
2. **Página «Hoy»:** una página más en el clásico, siempre la primera, que no se mueve ni se borra con el menú de páginas. Las piezas reusan las de hoy (foto, tarjeta, recordatorios).
3. **«Noticias»:** la app elegida se guarda como un paquete permitido; si se desinstala, la tarjeta dice que no está y lleva a Ajustes (regla 2, nunca un callejón).
4. **Aspecto limpio:** tokens propios del clásico limpio (tamaño de ícono y de nombre, bandeja), sin tocar el básico ni los mínimos de toque (56).
5. **Opcional, a decidir en el kit:** un enlace en Ajustes al DNS privado de Android para un filtro familiar. Nonno solo abre el ajuste.
6. **Los puntos de página, más finos, en los dos aspectos del clásico** (JC, 2026-12-29: los de borde se veían toscos): rellenos de 8, juntos a 12 uno del otro, el activo una pastilla de 24, el sol de «Hoy» sin círculo. Lo que se toca no es el punto: la fila entera se parte en una parte igual por página (unos 109 de ancho con tres), así el toque queda muy por encima de 56 aunque los puntos estén juntos.
7. Pruebas, capturas de referencia, `FEATURES.md`, textos en los tres idiomas.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 5 | Un gesto que la persona no conoce | El mismo deslizar de las páginas, con su punto a la vista y que se puede tocar |
| 2 | La app de noticias se desinstaló y la tarjeta no lleva a ningún lado | La tarjeta lo dice y lleva a Ajustes |
| 11 | Prometer noticias seguras | Nonno dice qué hace Brave (bloquea anuncios) y nada más; el aviso del navegador sigue |
| 15 | Un modo que se vea de otro producto | El aspecto limpio usa las mismas piezas y tokens, con otros tamaños |
| — | Menos tamaño, menos legible | Los mínimos de toque y de contraste no cambian; es una opción del familiar, apagada |

## Verificación

- El papá de JC usa «Hoy» y «Noticias» sin ayuda, y vuelve al inicio solo.
- Con el aspecto limpio, Ayuda sigue alcanzable y los avisos de llamada siguen saliendo.
- Capturas de referencia del clásico con y sin «Hoy» y con el aspecto limpio, al 100 % y 200 %.

## Resultado, primera parte (2026-12-29)

- **Puntos de página** (`ClassicHome.PageDots`): rellenos de 8, juntos a 12, el activo una pastilla de 24 en el color del texto, los otros en el secundario. Una parte igual de la fila por página para tocar. Ya listos para el sol de «Hoy» (`todayFirst`).
- **Aspecto limpio** (`CLEAN_LOOK`, Inicio y apariencia, apagado, solo con el clásico): `LocalCleanLook` alrededor del clásico; marcas de 52 (`Measure.iconClean`), nombres en `NonnoType.iconNameClean` (18), y el ajuste de palabras mide con ese estilo; la bandeja de los fijos sin fondo salvo al arrastrar. Visto en el emulador.

## Resultado, segunda parte (2026-12-29)

- **«Hoy» y «Noticias» son dos botones opcionales** (`HomeTiles.TODAY`, `HomeTiles.NEWS`), apagados, en Herramientas («Página Hoy», «Botón Noticias»), con «Así se ve». Un solo interruptor por cosa: en el clásico «Hoy» no es un ícono sino la primera página; en el básico es un botón que abre la misma página como pantalla (`TodayKey`).
- **La página** (`home/TodayPage.kt`): «Noticias» arriba, el remedio que sigue hoy (`MedicineSchedule.laterToday`, con su prueba), la franja de fotos y la tarjeta de la semana. Cabe por prioridad con `ui/FitByPriority`, la misma pieza de la pantalla de llamada: sale primero la tarjeta, después las fotos.
- **En el clásico** (`ClassicBoard`): «Hoy» es la página 0 del carrusel y todo lo de las páginas de íconos (soltar, agregar, quitar, el borde al arrastrar) sigue contando solo páginas de íconos, corridas en uno. Abre en la primera de íconos; el sol de «Hoy» va en lugar del primer punto. Sin menú de páginas sobre «Hoy».
- **«Noticias»** abre, después del aviso del navegador, Brave si está y no espera al familiar, si no el navegador del teléfono (`AppDirectory.newsPackage`). De paso: Brave cuenta como navegador, y el aviso abre la app que se tocó, no el navegador predeterminado (`CarefulKey.packageName`).
- **Visto en el emulador:** los dos botones en el básico, la pantalla «Hoy», el aviso del navegador al tocar «Noticias», y en el clásico la página a un deslizar a la derecha.

**Probado en el Xiaomi (2026-12-29):** «Noticias» mostró el aviso del navegador y abrió Brave en una pestaña nueva, por su acceso directo «Nueva pestaña» (`LauncherApps.startShortcut`; desde la consola Android no lo deja, solo al launcher). Dos cosas para el familiar, de Brave y no de Nonno: la primera vez Brave muestra su bienvenida y pregunta si ser el navegador predeterminado, y Brave News viene apagado; se enciende en Brave → Configuración → Nueva pestaña. Cada «Noticias» abre una pestaña nueva, así que con el tiempo se juntan pestañas: revisar en la pasada de UX (plan 028).

