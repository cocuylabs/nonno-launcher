# Estado de Nonno

_Actualizado el 2026-12-24 (America/Santiago)._

Este archivo existe para que una sesión que arranca en frío sepa qué está publicado, qué está en curso y qué falta, sin reconstruirlo desde el código ni desde la bitácora. **Reescribe los bloques cuando dejen de ser ciertos**; no agregues entradas con fecha abajo. La historia va en [`NEXT.md`](NEXT.md) (bitácora) y [`DECISIONS.md`](DECISIONS.md) (decisiones).

## Ahora

- **Google Play:** 0.3.0 (`versionCode` 3) en producción desde el 2026-12-14, «Nonno: Easy Phone for Seniors», US$2,39 en EE. UU., 177 países, publicación automática. Las capturas nuevas y la descripción de 0.3.0 se mandaron a revisión el 2026-12-15. Según los docs; no verificado en Play Console desde entonces.
- **Repo:** `origin/main` = `a2c6b90`; `main` local va bastante más adelante (0.4.0 a 0.22.0), sin subir: JC decide cuándo. Solo `v0.1.0` tiene etiqueta (0.2.0 y 0.3.0 no). Dos PR de Dependabot abiertos (#1 `zxing`, #2 `libphonenumber`).
- **Build (2026-12-24):** guardia de UI, spotless, pruebas, capturas, lint y los APK de release de los dos sabores pasan sobre 0.22.0. 253 pruebas, 84 capturas de referencia.
- **Comisión:** tramo del 15 % activo desde el 2026-12-13 (grupo «Cocuy Labs SpA»).
- **Legal:** sin abogado (JC, 2026-12-14). `PRIVACY.md` y `TERMS.md` publicados en cocuylabs.xyz en los tres idiomas.

## En la app hoy

**En Play (0.3.0):** inicio Básico (dos columnas, botones que el familiar ordena y oculta) y Clásico (pantallas, fijas, bloqueado por defecto), foto de fondo, tema. Ayuda sin PIN con «Llamar a mi familiar»; «Necesito ayuda» llama con un toque. Ajustes en páginas detrás de un PIN con hash. Aviso de llamadas por niveles, sin rechazar; números silenciados con duración y registro; ventana «espero una entrega». Emparejamiento en persona con QR. Cuarentena de apps nuevas, aviso de apps de control remoto, apps con acceso especial, lista de protección, espacio real del teléfono. Mensajes y estado del teléfono desde Familia.

**En `main`, sin publicar (0.4.0 a 0.22.0):** Tonal profundo con seis colores; catálogo de funciones con «Así se ve»; la banda del inicio (avisos del teléfono, medicamento, entrega, «Estoy bien», tarjeta de la semana); rechazar números con nota; la foto de la familia en tres lugares y en la pantalla de bloqueo; asistente de configuración; Favoritos; «¿Esto es una estafa?» y Compartir → Revisar con Nonno; leer en voz alta; el momento del día y la Linterna; ignorar toques repetidos; palabra secreta; cambios firmados a distancia; respaldo cifrado. Los botones nuevos empiezan ocultos.

## En curso

- **[Plan 019](../plans/019-design-system-tonal.md), LISTO PARA PUBLICAR como 0.4.0:** Tonal profundo con seis colores y la fila «Color».
- **[Plan 018](../plans/018-base-de-integracion.md), LISTO PARA PUBLICAR como 0.5.0:** el catálogo de funciones, «Así se ve», la banda del inicio, las capturas de referencia y el guardia en CI.
- Las dos esperan lo de JC (AAB, Play Console, revisión del kit y prueba con sus papás); la lista está en cada plan, «Resultado».
- **[Plan 020](../plans/020-prueba-gratis.md), puente 0.6.0 LISTO PARA PUBLICAR;** el resto bloqueado en el paso 2 (¿la compra funciona sin permiso de Internet?), espera a JC.
- **[Plan 001](../plans/001-rechazar-numeros.md), LISTO PARA PUBLICAR como 0.7.0:** silenciar o rechazar número por número, con nota. Falta la prueba en teléfonos reales y una pregunta de JC.
- **[Plan 004](../plans/004-estado-del-telefono.md), LISTO PARA PUBLICAR como 0.8.0:** el estado del teléfono en la banda del inicio.
- **[Plan 021](../plans/021-foto-de-la-familia.md): 0.9.0 LISTO PARA PUBLICAR** (las tres maneras, la foto en grande, la pantalla de bloqueo); falta el carrusel.
- **[Plan 005](../plans/005-asistente-de-configuracion.md), LISTO PARA PUBLICAR como 0.10.0:** el asistente paso a paso y la información de emergencia.
- **[Plan 002](../plans/002-contactos-favoritos.md), LISTO PARA PUBLICAR como 0.11.0:** favoritos.
- **Corrección grave** (`sameDigits`, desde 0.2.0): un número de la lista podía silenciar otros del mismo largo. Está en 0.11.0; JC decide si sale antes como 0.3.1.
- **[Plan 006](../plans/006-esto-es-una-estafa.md), LISTO PARA PUBLICAR como 0.12.0:** «¿Esto es una estafa?» y la tarjeta de la semana.
- **[Plan 007](../plans/007-compartir-un-mensaje.md), LISTO PARA PUBLICAR como 0.13.0:** compartir un mensaje con Nonno.
- **[Plan 003](../plans/003-app-de-telefono.md) y [008](../plans/008-despues-de-la-llamada.md), BLOQUEADOS:** esperan dos respuestas de JC (Recientes y la pantalla de bloqueo).
- **[Plan 009](../plans/009-leer-en-voz-alta.md), EN CURSO:** leer los avisos, LISTO PARA PUBLICAR como 0.14.0; decir quién llama espera al 003.
- **[Plan 010](../plans/010-recordatorios-de-medicamentos.md), LISTO PARA PUBLICAR como 0.15.0:** recordatorios de medicamentos.
- **[Plan 011](../plans/011-reloj-lupa-y-linterna.md), EN CURSO:** el momento del día y la linterna, LISTOS PARA PUBLICAR como 0.16.0; la lupa espera CameraX.
- **[Plan 012](../plans/012-tolerancia-al-temblor.md), LISTO PARA PUBLICAR como 0.17.0:** ignorar toques repetidos.
- **[Plan 013](../plans/013-listas-dentro-de-la-app.md), BLOQUEADO:** espera la fuente de datos (ver el plan).
- **[Plan 014](../plans/014-palabra-secreta.md), LISTO PARA PUBLICAR como 0.18.0:** palabra secreta.
- **[Plan 015](../plans/015-estoy-bien-y-resumen-semanal.md), LISTO PARA PUBLICAR como 0.19.0:** «Estoy bien» y resumen semanal.
- **[Plan 016](../plans/016-cambios-firmados.md), LISTO PARA PUBLICAR como 0.20.0:** cambios firmados a distancia.
- **[Plan 017](../plans/017-respaldo.md), LISTO PARA PUBLICAR como 0.21.0:** respaldo de la configuración.
- **[Plan 022](../plans/022-herramientas.md), LISTO PARA PUBLICAR como 0.22.0:** página Herramientas; entrega y espacio salen del inicio de fábrica (quien actualiza los conserva); la tarjeta de la semana nace apagada.
- **No queda ningún plan por hacer que no espere a JC.** Ver «Preguntas para JC».

## Preguntas para JC

| # | Pregunta | Plan |
| --- | --- | --- |
| 1 | ¿Recientes (`READ_CALL_LOG`) sale en otra versión de la app de teléfono? ¿La llamada entrante puede mostrarse sobre la pantalla de bloqueo? | 003 (bloquea 003, 008 y parte del 009) |
| 2 | ¿Se agrega la librería de pagos de Play, aunque pida Internet? Producto en Play Console, pasar a gratis y `PAID_UPFRONT` a `false` | 020 |
| 3 | ¿Rechazar a un contacto guardado necesita que la persona lo confirme en su pantalla? | 001 |
| 4 | ¿Entra «Sin datos ni Wi-Fi» (`ACCESS_NETWORK_STATE`)? | 004 |
| 5 | Carrusel de fotos: ¿hasta 10 y «Cada día» por defecto? | 021 |
| 6 | ¿Se aprueba CameraX para la lupa? | 011 |
| 7 | ¿Se bajan los reportes de la FTC y qué apps se marcan «se usan en estafas»? | 013 |
| 8 | ¿La corrección de `sameDigits` sale antes como 0.3.1? | 002 |
| 9 | El momento del día nace encendido también para quien actualiza (cambia el reloj): ¿bien? La tarjeta de la semana ya nace apagada (plan 022) | 011 |
| 10 | ¿WhatsApp deja tocar un enlace `nonno://`? Si no, hace falta un enlace `https` (App Links en cocuylabs.xyz) | 016 y la entrega |
| 11 | Revisar el kit y las propuestas de «Así se ve»; la redacción de `SCOPE.md` sobre lo que garantiza el código | 018 |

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
