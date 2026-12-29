# Plan 028 — Una pasada por la UI con JC

**Estado: POR HACER** (pedido por JC el 2026-12-29: «vi muchas malas UX»). Se hace con JC, en un teléfono real, pantalla por pantalla.

## Por qué

Hoy, probando en su Xiaomi, JC encontró varios problemas que ninguna prueba ni captura de referencia vio: un aviso con más relleno que texto, puntos de página toscos, una app nueva que se aprobó sin querer porque la pantalla no confirmó la primera, instalar una app sin saber por dónde. Las capturas de referencia dibujan piezas sueltas, casi nunca una pantalla entera en un teléfono de verdad, así que estos problemas solo aparecen usando el teléfono.

## Cómo se hace

1. **Una sesión por grupo de pantallas**, con JC usando el teléfono (Xiaomi) y Claude viendo cada pantalla por `adb` y grabando cuando haga falta. Grupos:
   - la persona: inicio básico y clásico, «Hoy», Familia, Necesito ayuda, avisos del Dynamic Header, apps cuidadosas;
   - las llamadas: sonando, en llamada, terminada, el marcador;
   - el familiar: PIN, Ayuda, cada página de Ajustes, apps nuevas, emparejar, números silenciados;
   - fuera de Nonno: notificaciones, la vuelta a Nonno desde otra app.
2. **Cada problema va a una tabla** en este plan, con: dónde, qué pasa, por qué molesta (en palabras de JC), qué tan grave (bloquea / confunde / se ve mal) y una idea de arreglo.
3. **Se arregla por tandas**, de lo que bloquea a lo que se ve mal. Lo visual pasa por el kit antes del código (`INTEGRATION.md` §3); un error que hace daño (como aprobar una app sin querer) se arregla de inmediato y se muestra.
4. **Cada pantalla se revisa con letra al 100, 150 y 200 %**, en claro y oscuro, y en un teléfono chico si hay uno a mano.

## Lo que ya entra

- **Los desplazamientos** (antes en el ROADMAP, «Después»): dónde hay que desplazar con letra grande, dónde es de verdad necesario (una lista que crece) y dónde se evita sacando por prioridad (`ui/FitByPriority`, como la llamada y «Hoy»), con menos texto o con dos pasos. Donde quede, que se note que hay más abajo.
- **El aviso del filtro de llamadas tapa «Te están llamando»** (plan 003, pendiente): con Nonno como app de teléfono, ese aviso sobra porque la pantalla ya lo muestra.
- **Avisos largos**: el de la pantalla de llamada bloqueada (Ajustes → Llamadas) y otros que ocupan media pantalla; acortarlos según `VOICE.md`.
- **Las pestañas de Brave se juntan**: cada «Noticias» abre una nueva. Ver si conviene reusar la última pestaña de inicio.
- **El aviso del navegador cada vez**: con «Noticias» abre Brave a diario; ver si la persona se cansa de leerlo y qué se puede hacer sin quitar la protección.

## Ya arreglado hoy (2026-12-29), para no repetirlo

- Una página del clásico que no cabe ya no esconde íconos abajo: el último pasa al principio de la página siguiente, nueva si hace falta (`HomeTiles.spill`, con su prueba), hasta que no sobre nada; en el límite de 5 páginas se desplaza como antes. Pasaba con cualquier botón nuevo o app permitida que caía en una página llena (visto con «Noticias» en el Xiaomi); probado en el emulador con letra al 160 %.
- Un relleno por nivel: el texto de un aviso dentro de una tarjeta tenía un tercio del ancho.
- Los puntos de página: rellenos, juntos, con el toque en una parte ancha de la fila.
- Después de permitir una app, una confirmación en vez de la ficha de la siguiente en el mismo lugar.
- La pantalla de llamada cabe por prioridad y su letra llega al 150 %.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 15 | Arreglos sueltos que dejan pantallas distintas | Cada arreglo usa las piezas y tokens comunes; si cambia una pieza, cambia en todas |
| 5 | Achicar para que quepa | Los mínimos de 20 de texto y 56 de toque no bajan (salvo el aspecto limpio, decisión de JC) |

## Verificación

- La tabla de problemas, con cada uno arreglado, descartado con su razón o pasado a un plan propio.
- JC usa el teléfono un día sin anotar nada nuevo de los grupos revisados.

## Problemas encontrados

| # | Dónde | Qué pasa | Gravedad | Arreglo | Estado |
| --- | --- | --- | --- | --- | --- |
| | | | | | |
