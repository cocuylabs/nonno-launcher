# Roadmap de Nonno

Reescrito el 2026-12-24. Reemplaza la tabla de `PLAN.md` §13 (del 3 de diciembre), que se queda como historia. Lo que está publicado hoy está en [`STATUS.md`](STATUS.md). Cada etapa tiene un criterio de cierre; se cierra cuando se cumple, no en una fecha. Toda etapa nueva pasa antes por [`SCOPE.md`](SCOPE.md).

Las etapas grandes tienen su plan en [`plans/`](../plans/README.md).

## Hecho

| Etapa | Salió en |
| --- | --- |
| Fundamentos: nombre, licencia, repo público, marca, DCO | 2026-12-03 |
| Launcher base: rol HOME, inicio Básico, PIN con hash y código de recuperación, ícono, tipografía y paleta | 0.1.0 |
| Anti-estafa y familiar local: aviso de llamadas sin rechazar, ventana de entrega, emparejamiento, cuarentena, espacio real, ficha en tres idiomas | 0.1.0 |
| Ajustes del familiar: apps permitidas, botones del inicio, modo Clásico, foto de fondo, tema, números silenciados con duración, estado del teléfono, tokens de diseño | 0.1.0 y 0.2.0 |
| Seguridad: aviso de apps de control remoto, apps con acceso especial, lista de protección, estado del teléfono por mensaje | 0.2.0 |
| Ayuda sin PIN, «Necesito ayuda» llama con un toque, ajustes en páginas, términos de uso | 0.3.0 |

## Antes que nada: las primeras instalaciones

**[Plan 024](../plans/024-primeras-instalaciones.md)** (JC, 2026-12-28): lo que hay en `main` sube a producción **en una sola versión**, no una por entrega. Después, la ficha, las capturas y los posts públicos. La meta son unas 30 instalaciones activas al 31 de marzo de 2027.

## Ahora: pulir Nonno, en 24 entregas

Lo primero es pulir Nonno y hacerlo de verdad útil (`SCOPE.md` → Lo primero). Primero va el design system Tonal con el color principal configurable (plan 019, JC, 2026-12-24), para que todo lo que sigue nazca con el aspecto nuevo. Después, la base de integración (plan 018): el catálogo de funciones, «Así se ve» junto a cada interruptor y el guardia en CI, para que todo lo que sigue nazca integrado. Las tres entregas del teléfono las decidió JC el 2026-12-15; las otras 14 salen de las ideas del 2026-12-24, que JC hizo entrar todas, **con una UI bien integrada y fáciles de configurar** (regla 15, [`INTEGRATION.md`](INTEGRATION.md)). El orden va intercalado (JC, 2026-12-24): cada versión trae algo que la persona nota de inmediato. Del 008 en adelante, el orden es una propuesta.

Las entregas se hacen en `main` sin un AAB ni una versión de Play cada una: la versión (`versionCode`, `versionName`, notas) y el AAB se arman una sola vez, cuando JC decide salir a producción con todo junto (JC, 2026-12-28; plan 024). Cada entrega pasa por el kit de `design/system/` antes del código y se prueba con los papás de JC en sus teléfonos antes de empezar la siguiente. Lo que se trabe en esa prueba, también en lo que ya estaba publicado, entra en la versión siguiente. **Toda entrega se cierra cuando está publicada, cumple la lista de `INTEGRATION.md` §4 y la probaron los papás de JC**, más lo que diga su fila.

| # | Entrega | Plan | Además, se cierra cuando |
| --- | --- | --- | --- |
| 1 | Design system Tonal profundo y color principal configurable | [019](../plans/019-design-system-tonal.md) | JC revisó el kit antes del código, y la prueba de contraste pasa con los seis colores |
| 2 | Base de integración: catálogo, «Así se ve», mapa del espacio, guardia en CI | [018](../plans/018-base-de-integracion.md) | Los ajustes de hoy salen del catálogo con su vista previa, y el CI corre el guardia y las capturas. No hay nada nuevo que probar con los papás |
| 3 | Prueba gratis de 7 días y compra única (lo que protege nunca se apaga) | [020](../plans/020-prueba-gratis.md) | **En pausa (JC, 2026-12-28):** sigue de pago; se retoma con el disparador del plan. Si se retoma: la ficha pasó a gratis, la compra funciona sin permiso de Internet y quien ya pagó sigue con su compra |
| 4 | Rechazar números: silenciar o rechazar, número por número | [001](../plans/001-rechazar-numeros.md) | Una llamada real rechazada y una silenciada |
| 5 | El estado del teléfono en el inicio: silencio, señal, batería | [004](../plans/004-estado-del-telefono.md) | La persona arregla un silencio sola |
| 6 | La foto de la familia: de fondo, en su marco, junto al reloj y en la pantalla de bloqueo | [021](../plans/021-foto-de-la-familia.md) | La abuela ve la foto de la nieta en la manera que eligió el familiar |
| 7 | Asistente de la primera configuración e información de emergencia | [005](../plans/005-asistente-de-configuracion.md) | JC configura un teléfono de cero con él |
| 8 | Contactos favoritos | [002](../plans/002-contactos-favoritos.md) | Llaman a un favorito con el botón Teléfono oculto |
| 9 | «¿Esto es una estafa?» y la tarjeta de la semana | [006](../plans/006-esto-es-una-estafa.md) | Responden las preguntas sin ayuda |
| 10 | Compartir un mensaje con Nonno | [007](../plans/007-compartir-un-mensaje.md) | Comparten un mensaje solos |
| 11 | App de teléfono de Nonno (`ROLE_DIALER`) | [003](../plans/003-app-de-telefono.md) | Probada en sus teléfonos, incluida la vuelta a la app del sistema |
| 12 | Después de la llamada y la pausa del banco | [008](../plans/008-despues-de-la-llamada.md) | |
| 13 | Leer en voz alta y decir quién llama | [009](../plans/009-leer-en-voz-alta.md) | |
| 14 | Recordatorios de medicamentos | [010](../plans/010-recordatorios-de-medicamentos.md) | Una semana con un recordatorio real |
| 15 | Reloj con el momento del día, lupa y linterna | [011](../plans/011-reloj-lupa-y-linterna.md) | |
| 16 | Tolerancia al temblor | [012](../plans/012-tolerancia-al-temblor.md) | |
| 17 | Listas dentro de la app: números de estafa y apps de cuidado | [013](../plans/013-listas-dentro-de-la-app.md) | |
| 18 | Palabra secreta familiar | [014](../plans/014-palabra-secreta.md) | |
| 19 | «Estoy bien» y resumen semanal | [015](../plans/015-estoy-bien-y-resumen-semanal.md) | Una semana con «estoy bien» encendido |
| 20 | Cambios firmados a distancia | [016](../plans/016-cambios-firmados.md) | JC manda un cambio desde Chile |
| 21 | Respaldo de la configuración | [017](../plans/017-respaldo.md) | |
| 22 | La página «Hoy», «Noticias» y el aspecto limpio del clásico | [025](../plans/025-hoy-noticias-y-aspecto-limpio.md) | El papá de JC usa «Hoy» y «Noticias» sin ayuda |
| 23 | Instalar una app sin perderse | [026](../plans/026-instalar-una-app.md) | JC instala y permite una app sin buscar nada |
| 24 | Apps recomendadas | [027](../plans/027-apps-recomendadas.md) | JC instala Brave desde la lista sin buscarla |

## Antes de cada entrega

No es una etapa: se repite en cada versión.

- El diseño en el kit de `design/system/`, revisado por JC (`INTEGRATION.md` §3).
- Pasar las 15 reglas de [`CRITICAL.md`](CRITICAL.md) y la lista de `INTEGRATION.md` §4, y anotar el resultado.
- Los pasos de [`PUBLISHING.md`](PUBLISHING.md).
- Después de publicarla, la prueba con los papás de JC: qué usaron, dónde se trabaron, qué no entendieron. Va a `DECISIONS.md` y a la versión siguiente.

## Después (sin plan todavía)

- Avisar de números ocultos en la pantalla de llamada, con la app de teléfono (plan 003, Abierto).
- Leer mensajes en capturas de pantalla (plan 007, Abierto).
- **Evaluar los desplazamientos** (JC, 2026-12-29: «los scrolls pueden ser matadores para los adultos mayores»): recorrer cada pantalla de la persona con texto al 100 %, 150 % y 200 % en un teléfono chico (360 × 640) y anotar dónde hay que desplazar. Separar dónde es de verdad necesario (una lista que crece: apps, favoritos, fotos) de dónde se puede evitar: sacar por prioridad lo menos útil, como la pantalla de llamada (`CallFit`), menos texto, o partir la pantalla en dos pasos. Donde quede, que se note que hay más abajo. Las capturas de referencia cubren después esos tamaños.
- Insignias en los íconos del inicio, para que el familiar y la persona vean que algo pide atención (por ejemplo, la pantalla de llamada que no se abrió sola). Idea de JC, 2026-12-29: primero el diseño en el kit.

## Nonno Pro (idea tentativa)

No es una etapa ni un plan: no se trabaja en él mientras Nonno no esté pulido (`SCOPE.md` → Lo primero). Lo que necesita un servidor no entra en Nonno (`SCOPE.md` → Lo que no se hace). Si algún día existe un Nonno Pro, estas son las ideas que esperan ahí: asistencia remota en vivo (ver la pantalla) y configurar a distancia sin que la persona toque nada. Los cambios a distancia que la persona acepta con un toque no necesitan servidor y están en el plan 016. Device Owner no necesita servidor, pero sigue fuera por las políticas de Play (`PLAN.md` §4).

## Lo que puede mover el orden

- **Los teléfonos de los papás:** el filtro de llamadas y la app de teléfono no se cierran sin probarlos en un Google Phone y un Samsung Phone reales.
- **Las políticas de Play:** la declaración de `READ_CALL_LOG` para el plan 003 puede pedir varias vueltas.
- **El rumbo:** el 2027-06-30 se revisa la dirección con la métrica de `SCOPE.md`.
