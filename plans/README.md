# Planes de Nonno

Un archivo por entrega: `NNN-nombre.md`. Cada plan dice arriba su estado y su lugar en el orden. Después explica por qué se hace, lo ya decidido, cómo se integra, cómo está el código hoy, los pasos, las reglas de [`CRITICAL.md`](../docs/CRITICAL.md) que podría romper y cómo se comprueba que quedó hecho.

**Todo plan cumple [`docs/INTEGRATION.md`](../docs/INTEGRATION.md)** (regla 15): su lugar en el inicio, su fila en Ajustes y su valor por defecto quedan escritos en el plan; desde el 018 se declaran en el catálogo de funciones con su vista previa «Así se ve» y aparecen en [`docs/FEATURES.md`](../docs/FEATURES.md); su diseño pasa por el kit de `design/system/` antes del código. Un plan se escribe cuando JC decide la entrega, y tiene que pasar antes por [`docs/SCOPE.md`](../docs/SCOPE.md). Las decisiones que tome JC en el camino van al plan **y** a `docs/DECISIONS.md`. Cuando la entrega sale en Play, el estado del plan pasa a HECHO con la versión y la fecha, y [`docs/STATUS.md`](../docs/STATUS.md) se reescribe.

El número es el orden en que se escribió el plan, no el orden de trabajo. El orden de trabajo es el de esta tabla y el de [`docs/ROADMAP.md`](../docs/ROADMAP.md): intercalado (JC, 2026-12-24); del 008 en adelante es una propuesta.

## Índice, en orden de trabajo

| Orden | Plan | Qué | Columna | Estado |
| --- | --- | --- | --- | --- |
| Primero | [024](024-primeras-instalaciones.md) | Las primeras instalaciones: una versión a producción, ficha, capturas y posts públicos | Distribución | EN CURSO: AAB, capturas, ficha y borradores listos; falta lo de JC |
| 1 | [019](019-design-system-tonal.md) | Design system Tonal profundo y color principal configurable (seis colores, Petróleo por defecto) | Accesibilidad | LISTO PARA PUBLICAR (0.4.0) |
| 2 | [018](018-base-de-integracion.md) | Base de integración: catálogo de funciones, «Así se ve», mapa del espacio y guardia en CI | Todas | LISTO PARA PUBLICAR (0.5.0) |
| 3 | [020](020-prueba-gratis.md) | Prueba gratis de 7 días y compra única; al vencer, lo que protege nunca se apaga | Distribución | EN PAUSA (sigue de pago; se revisa al 31 mar 2027 o al 30 jun 2027) |
| 4 | [001](001-rechazar-numeros.md) | Rechazar números: silenciar o rechazar, número por número, con una nota | Llamadas | LISTO PARA PUBLICAR (0.7.0) |
| 5 | [004](004-estado-del-telefono.md) | El estado del teléfono en el inicio: silencio, señal, batería | Accesibilidad | LISTO PARA PUBLICAR (0.8.0) |
| 6 | [021](021-foto-de-la-familia.md) | La foto de la familia: de fondo, en su marco, junto al reloj y en la pantalla de bloqueo | Accesibilidad | LISTO PARA PUBLICAR (maneras, foto en grande y bloqueo en 0.9.0; carrusel en 0.25.0) |
| 7 | [005](005-asistente-de-configuracion.md) | Asistente de la primera configuración e información de emergencia | Familiar | LISTO PARA PUBLICAR (0.10.0) |
| 8 | [002](002-contactos-favoritos.md) | Contactos favoritos en su propia pantalla | Llamadas | LISTO PARA PUBLICAR (0.11.0) |
| 9 | [006](006-esto-es-una-estafa.md) | «¿Esto es una estafa?» y la tarjeta de la semana | Apps y estafas | LISTO PARA PUBLICAR (0.12.0) |
| 10 | [007](007-compartir-un-mensaje.md) | Compartir un mensaje con Nonno | Apps y estafas | LISTO PARA PUBLICAR (0.13.0) |
| 11 | [003](003-app-de-telefono.md) | App de teléfono de Nonno (`ROLE_DIALER`) | Llamadas | LISTO PARA PROBAR EN TELÉFONO (0.26.0; no se publica sin la prueba de JC) |
| 12 | [008](008-despues-de-la-llamada.md) | Después de la llamada y la pausa del banco (necesita 003) | Llamadas | POR HACER (después del 003) |
| 13 | [009](009-leer-en-voz-alta.md) | Leer en voz alta y decir quién llama | Accesibilidad | EN CURSO (0.14.0 listo: leer los avisos; quién llama espera al 003) |
| 14 | [010](010-recordatorios-de-medicamentos.md) | Recordatorios de medicamentos | Accesibilidad | LISTO PARA PUBLICAR (0.15.0) |
| 15 | [011](011-reloj-lupa-y-linterna.md) | Reloj con el momento del día, lupa y linterna | Accesibilidad | LISTO PARA PUBLICAR (reloj y linterna en 0.16.0, lupa en 0.24.0) |
| 16 | [012](012-tolerancia-al-temblor.md) | Tolerancia al temblor | Accesibilidad | LISTO PARA PUBLICAR (0.17.0) |
| 17 | [013](013-listas-dentro-de-la-app.md) | Listas dentro de la app: números de estafa y apps de cuidado | Llamadas y apps | EN CURSO: copias de WhatsApp LISTO PARA PUBLICAR (0.27.0); la lista de números espera la descarga |
| 18 | [014](014-palabra-secreta.md) | Palabra secreta familiar | Llamadas | LISTO PARA PUBLICAR (0.18.0) |
| 19 | [015](015-estoy-bien-y-resumen-semanal.md) | «Estoy bien» y resumen semanal | Familiar | LISTO PARA PUBLICAR (0.19.0) |
| 20 | [016](016-cambios-firmados.md) | Cambios firmados a distancia | Familiar | LISTO PARA PUBLICAR (0.20.0) |
| 21 | [017](017-respaldo.md) | Respaldo de la configuración | Familiar | LISTO PARA PUBLICAR (0.21.0) |
| 22 | [022](022-herramientas.md) | Herramientas: lo puntual sale del núcleo (entrega, espacio, tarjeta) | Todas | LISTO PARA PUBLICAR (0.22.0) |
| 23 | [023](023-web-del-producto.md) | La sección de Nonno en cocuylabs.xyz: página principal, guía de uso, términos y privacidad | Distribución | POR HACER |
| 24 | [025](025-hoy-noticias-y-aspecto-limpio.md) | La página «Hoy», «Noticias» (Brave sugerido) y el aspecto limpio del clásico | Inicio | HECHO EN CÓDIGO, sin publicar |
| 25 | [026](026-instalar-una-app.md) | Instalar una app sin perderse: el botón, la ficha que se abre sola, el PIN igual | Familiar | HECHO EN CÓDIGO, sin publicar |
| 26 | [027](027-apps-recomendadas.md) | Apps recomendadas: una lista corta con su porqué y «Instalar», sin afiliación ni responsabilidad | Familiar | HECHO EN CÓDIGO, sin publicar |
| 27 | [028](028-pasada-de-ux.md) | Una pasada por la UI con JC, pantalla por pantalla en un teléfono real (incluye los desplazamientos) | Todas | POR HACER |
