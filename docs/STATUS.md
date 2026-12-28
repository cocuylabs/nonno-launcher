# Estado de Nonno

_Actualizado el 2026-12-28 (America/Santiago)._

Este archivo existe para que una sesión que arranca en frío sepa qué está publicado, qué está en curso y qué falta, sin reconstruirlo desde el código ni desde la bitácora. **Reescribe los bloques cuando dejen de ser ciertos**; no agregues entradas con fecha abajo. La historia va en [`NEXT.md`](NEXT.md) (bitácora) y [`DECISIONS.md`](DECISIONS.md) (decisiones).

## Ahora

- **Google Play:** 0.3.0 (`versionCode` 3) en producción desde el 2026-12-14, «Nonno: Easy Phone for Seniors», US$2,39 en EE. UU., 177 países, publicación automática. Las capturas nuevas y la descripción de 0.3.0 se mandaron a revisión el 2026-12-15. Según los docs; no verificado en Play Console desde entonces.
- **Repo:** `main` con 0.4.0 a 0.29.0 en código (ninguna publicada en Play). Etiquetas `v0.1.0` y `v0.3.1` (0.2.0 y 0.3.0 no tienen). La rama `release/0.3.1` lleva solo la corrección de `sameDigits` sobre 0.3.0; no se sube a Play (JC, 2026-12-28). Dos PR de Dependabot abiertos (#1 `zxing`, #2 `libphonenumber`).
- **Build (2026-12-28):** guardia de UI, spotless, pruebas, capturas, lint y los APK de release de los dos sabores pasan sobre 0.29.0. 287 pruebas, 124 capturas de referencia.
- **Comisión:** tramo del 15 % activo desde el 2026-12-13 (grupo «Cocuy Labs SpA»).
- **Legal:** sin abogado (JC, 2026-12-14). `PRIVACY.md` y `TERMS.md` publicados en cocuylabs.xyz en los tres idiomas.

## En la app hoy

**En Play (0.3.0):** inicio Básico (dos columnas, botones que el familiar ordena y oculta) y Clásico (pantallas, fijas, bloqueado por defecto), foto de fondo, tema. Ayuda sin PIN con «Llamar a mi familiar»; «Necesito ayuda» llama con un toque. Ajustes en páginas detrás de un PIN con hash. Aviso de llamadas por niveles, sin rechazar; números silenciados con duración y registro; ventana «espero una entrega». Emparejamiento en persona con QR. Cuarentena de apps nuevas, aviso de apps de control remoto, apps con acceso especial, lista de protección, espacio real del teléfono. Mensajes y estado del teléfono desde Familia.

**En `main`, sin publicar (0.4.0 a 0.29.0):** Tonal profundo con seis colores; catálogo de funciones con «Así se ve»; el Dynamic Header arriba del inicio (el reloj, o un aviso en su lugar: avisos del teléfono, también sin internet; medicamento, «Estoy bien», tarjeta de la semana); rechazar números con nota; la foto de la familia en tres lugares y en la pantalla de bloqueo, con un carrusel de hasta 10; asistente de configuración; Favoritos; «¿Esto es una estafa?» y Compartir → Revisar con Nonno; leer en voz alta; el momento del día, la Linterna y la Lupa; ignorar toques repetidos; palabra secreta; cambios firmados a distancia; respaldo cifrado; Nonno como app de teléfono (apagada de fábrica); el aviso de copias de WhatsApp. Los botones nuevos empiezan ocultos.

## En curso

- **[Plan 019](../plans/019-design-system-tonal.md), LISTO PARA PUBLICAR como 0.4.0:** Tonal profundo con seis colores y la fila «Color».
- **[Plan 018](../plans/018-base-de-integracion.md), LISTO PARA PUBLICAR como 0.5.0:** el catálogo de funciones, «Así se ve», la banda del inicio, las capturas de referencia y el guardia en CI.
- Las dos esperan lo de JC (AAB, Play Console, revisión del kit y prueba con sus papás); la lista está en cada plan, «Resultado».
- **[Plan 020](../plans/020-prueba-gratis.md), EN PAUSA (JC, 2026-12-28):** Nonno sigue de pago por adelantado. La puente 0.6.0 sale igual. Se retoma si al 31 de marzo de 2027 hay menos de unas 30 instalaciones activas, o en la revisión del 30 de junio de 2027.
- **[Plan 001](../plans/001-rechazar-numeros.md), LISTO PARA PUBLICAR como 0.7.0:** silenciar o rechazar número por número, con nota. Falta la prueba en teléfonos reales y una pregunta de JC.
- **[Plan 004](../plans/004-estado-del-telefono.md), LISTO PARA PUBLICAR como 0.8.0:** el estado del teléfono en la banda del inicio.
- **[Plan 021](../plans/021-foto-de-la-familia.md), LISTO PARA PUBLICAR:** las tres maneras, la foto en grande y la pantalla de bloqueo (0.9.0); el carrusel de hasta 10 fotos, una por día (0.25.0).
- **[Plan 005](../plans/005-asistente-de-configuracion.md), LISTO PARA PUBLICAR como 0.10.0:** el asistente paso a paso y la información de emergencia.
- **[Plan 002](../plans/002-contactos-favoritos.md), LISTO PARA PUBLICAR como 0.11.0:** favoritos.
- **Corrección grave** (`sameDigits`, desde 0.2.0): un número de la lista podía silenciar otros del mismo largo. Está en `main` desde 0.11.0 y llega a Play con la 0.29.0. La 0.3.1 (`versionCode` 4, rama `release/0.3.1`, etiqueta `v0.3.1`) no se sube: JC prefirió ir directo con la 0.26.0 (2026-12-28).
- **[Plan 006](../plans/006-esto-es-una-estafa.md), LISTO PARA PUBLICAR como 0.12.0:** «¿Esto es una estafa?» y la tarjeta de la semana.
- **[Plan 007](../plans/007-compartir-un-mensaje.md), LISTO PARA PUBLICAR como 0.13.0:** compartir un mensaje con Nonno.
- **[Plan 003](../plans/003-app-de-telefono.md), LISTO PARA PROBAR EN TELÉFONO como 0.26.0:** Nonno como app de teléfono, apagada de fábrica: contestar y colgar con botones, la pantalla en llamada, el teclado y Favoritos. Probado en emulador; **no se publica sin la prueba de JC en un teléfono real** (D3).
- **[Plan 008](../plans/008-despues-de-la-llamada.md), POR HACER:** JC respondió las preguntas el 2026-12-25; ya tiene la app de teléfono.
- **[Plan 009](../plans/009-leer-en-voz-alta.md), EN CURSO:** leer los avisos, LISTO PARA PUBLICAR como 0.14.0; decir quién llama espera al 003.
- **[Plan 010](../plans/010-recordatorios-de-medicamentos.md), LISTO PARA PUBLICAR como 0.15.0:** recordatorios de medicamentos.
- **[Plan 011](../plans/011-reloj-lupa-y-linterna.md), LISTO PARA PUBLICAR:** el momento del día y la linterna como 0.16.0; la lupa como 0.24.0 (CameraX), oculta de inicio, en Herramientas.
- **[Plan 012](../plans/012-tolerancia-al-temblor.md), LISTO PARA PUBLICAR como 0.17.0:** ignorar toques repetidos.
- **[Plan 013](../plans/013-listas-dentro-de-la-app.md), EN CURSO:** las copias de WhatsApp, LISTO PARA PUBLICAR como 0.27.0 (aviso por el nombre, sin lista). La lista de números espera: JC prefirió no bajar todavía los datos de la FTC.
- **[Plan 014](../plans/014-palabra-secreta.md), LISTO PARA PUBLICAR como 0.18.0:** palabra secreta.
- **[Plan 015](../plans/015-estoy-bien-y-resumen-semanal.md), LISTO PARA PUBLICAR como 0.19.0:** «Estoy bien» y resumen semanal.
- **[Plan 016](../plans/016-cambios-firmados.md), LISTO PARA PUBLICAR como 0.20.0:** cambios firmados a distancia.
- **[Plan 017](../plans/017-respaldo.md), LISTO PARA PUBLICAR como 0.21.0:** respaldo de la configuración.
- **[Plan 022](../plans/022-herramientas.md), LISTO PARA PUBLICAR como 0.22.0:** página Herramientas; entrega y espacio salen del inicio de fábrica (quien actualiza los conserva); la tarjeta de la semana nace apagada.
- **0.23.0, LISTO PARA PUBLICAR:** el aviso «sin internet» (004), el momento del día apagado por defecto (011), «Así se ve» plegado, el aviso del contacto guardado con su nombre (001) y la ficha de Play reescrita (`store-listing/`; JC la pega en Play Console). Comprobado en emulador: el aviso sale sin Wi-Fi ni datos, se va con el Wi-Fi, el modo avión le gana, y «Ver el Wi-Fi» abre el panel de Internet.
- **0.28.0, LISTO PARA PUBLICAR:** el Dynamic Header (el reloj o un aviso en su lugar, de un solo alto: arregla Ayuda escondida en el Clásico, visto en un Xiaomi real) y la ventana de entrega como herramienta menor (el aviso de llamada ya no nombra al repartidor). 
- **0.29.0, LISTO PARA PUBLICAR:** cinco avisos nuevos en el Dynamic Header, cada uno con su interruptor: Nonno no puede avisar de las llamadas, app peligrosa instalada, después de una llamada con señales de estafa, una app puede ver el teléfono (ya no es una pantalla entera al abrir) y teléfono casi lleno.
- Ver «Lo que sigue».

## Lo que sigue (respuestas de JC del 2026-12-25)

0. **[Plan 024](../plans/024-primeras-instalaciones.md), EN CURSO, va primero (JC, 2026-12-28):** una sola versión a producción con lo que hay en `main`. Lo de Claude está hecho: AAB firmado de la 0.29.0 (JC, en vez de la 0.26.0), notas que juntan todo desde la 0.3.0 (`changelogs/29.txt`), seis capturas nuevas por idioma, la ficha revisada y los borradores de los posts (`store-listing/*/posts.md`). Le toca a JC: probarla en su Android con la lista del plan (desde la prueba interna), la declaración de `USE_FULL_SCREEN_INTENT`, «Seguridad de los datos», subirla a producción, pegar la ficha y, cuando esté publicada, las capturas, los códigos y los posts. Hoy hay 0 instalaciones.
1. **Planes:** la lista de números del 013 (cuando JC dé el okay para bajar los datos de la FTC), 008, lo que falta del 009 y Recientes (003, con `READ_CALL_LOG`, en su propia versión).
2. **[Plan 023](../plans/023-web-del-producto.md):** la sección de Nonno en cocuylabs.xyz (página principal, guía de uso, términos y privacidad), en el repo `cocuy-labs`.

**Sigue abierto, de JC:** probar un enlace `nonno://` en WhatsApp real (016 y la entrega), en la ronda de pruebas en teléfonos reales.

## Falta (abierto)

| Qué | Quién | Nota |
| --- | --- | --- |
| Probar en los teléfonos de los papás (Google Phone y Samsung Phone), incluida una llamada oculta y la ubicación en el estado del teléfono | JC | 0.2.0 y 0.3.0 salieron sin prueba en teléfono real (riesgo aceptado, 2026-12-14) |
| Constancia de la prueba de recientes / `finishAndRemoveTask` | Claude con JC | `MainActivity.kt`, `AndroidManifest.xml` |
| Legibilidad de las placas de la foto al 85 % | JC | Sin constancia de prueba |
| `LABEL_EM = 0.51f` | JC decide | `GridColumns.kt` |
| `uploads/` en el historial de `c1efbde` | JC decide | Solo en el historial, no en el árbol |
| Revisar Dependabot #1 y #2 | Claude | |
| Etiquetas `v0.2.0` y `v0.3.0` | Claude, con okay de JC para subirlas | Ver [`PUBLISHING.md`](PUBLISHING.md) |
| Confirmar en Play Console el nombre exacto de la métrica de instalaciones activas | JC | [`SCOPE.md`](SCOPE.md) → Métrica principal |

## Próximas fechas

- **Sin fecha:** las 21 entregas, en el orden de [`ROADMAP.md`](ROADMAP.md) (019, 018, 020, 001, 004, 021, 005, 002, 006, 007, 003 y el resto).
- **Enero de 2027:** vence la verificación de desarrollador de Google (`PLAN.md` §13).
- **2027-06-30:** se decide si seguir o cambiar de rumbo ([`SCOPE.md`](SCOPE.md)).
