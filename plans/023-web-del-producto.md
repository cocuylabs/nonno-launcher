# Plan 023 — La sección de Nonno en cocuylabs.xyz

**Estado: POR HACER** (pedido por JC el 2026-12-25). Se trabaja en el repo del sitio, `~/Code/jc/cocuy-labs` (Astro, Cloudflare), no en este. Se publica cuando JC lo pida.

## Por qué

JC (2026-12-25): Nonno necesita su propia sección en la web de Cocuy Labs, con una página principal del producto, una guía completa de cómo usarlo, y los términos, la privacidad y el resto en un solo lugar. Hoy solo existen `/nonno/privacy-policy` y `/nonno/terms` (en, es y pt), sin una página que las reúna ni que explique la app. La ficha de Play no alcanza para un familiar que quiere entender qué hace Nonno antes de instalarlo, ni para ayudarlo después a configurarlo.

Pasa `SCOPE.md` por la regla 1 (el familiar decide por lo que lee) y destraba la reescritura de la ficha (plan 022).

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | **Una página principal del producto en `/nonno`**, con el núcleo arriba (llamadas, apps nuevas, Ayuda, el familiar) y las herramientas en una lista, igual que la ficha de Play | JC, 2026-12-25 |
| D2 | **Una ruta aparte con la guía completa de uso** (propuesta: `/nonno/guide`), paso a paso: instalar, hacerlo el inicio, el PIN, emparejar al familiar, cada página de Ajustes y cada herramienta | JC, 2026-12-25 |
| D3 | **Lo legal en la misma sección:** términos, privacidad y lo que haga falta (contacto y soporte, seguridad), con las rutas de hoy sin romperse | JC, 2026-12-25 |
| D4 | En los tres idiomas (en, es, pt-BR), con la [voz](../docs/VOICE.md) de Nonno y sin prometer de más (regla 11) | `CRITICAL.md` reglas 11 y 14 |

## Pasos

1. **Mapa de rutas** en los tres idiomas: `/nonno` (principal), la guía, `/nonno/privacy-policy` y `/nonno/terms` (ya existen, no cambian de dirección), y las que se sumen (contacto, seguridad). Navegación común entre todas.
2. **Página principal:** qué es Nonno en una frase, para quién es, el núcleo, las herramientas, «Lo que Nonno no hace» (honestidad, regla 11), el precio, el enlace a Play y a F-Droid o el código, y la marca (`design/brand/`, usada tal cual).
3. **Guía de uso** en `/nonno/guide` (R1): dos capítulos, el teléfono de la persona y el del familiar (R3), una sección por tema. Las capturas salen de un script en el emulador, por idioma y con datos de ejemplo (R2).
4. **Legal:** mover a la sección los textos de `PRIVACY.md` y `TERMS.md`, que siguen siendo la fuente; sumar contacto y `SECURITY.md` si hace falta.
5. **Desde la app:** Ayuda y Acerca de Nonno ya abren los términos; sumar «Cómo se usa» (la guía) con el navegador del teléfono. Abrir el navegador no es un permiso de Internet de Nonno.
6. **Ficha de Play** (plan 022): el texto y la página principal dicen lo mismo, y la ficha enlaza a la guía.
7. **Docs:** `PUBLISHING.md` (actualizar la web en cada versión que cambie lo que dice), `STATUS.md`, `DECISIONS.md`.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 10 | El sitio mide a quien lo visita y se confunde con lo que hace la app | La página dice qué mide el sitio, aparte de la privacidad de la app; la app sigue sin analítica |
| 11 | La web promete más que la app | Revisar los textos con `DECISIONS.md`, como la ficha; «Lo que Nonno no hace» en la principal |
| 14 | Una página sin traducir | Las tres versiones salen juntas |

## Verificación

- El sitio compila y las rutas de hoy (`/nonno/privacy-policy`, `/nonno/terms`, en los tres idiomas) siguen respondiendo.
- Cada paso de la guía se sigue en un teléfono real sin ayuda.
- La ficha de Play, la página principal y la app dicen lo mismo.

## Respuestas de JC (2026-12-25)

| # | Decisión |
| --- | --- |
| R1 | **La guía va en `/nonno/guide`**, igual en los tres idiomas (`/es/nonno/guide`, `/pt/nonno/guide`), con la misma forma que las rutas de hoy |
| R2 | **Las capturas salen del emulador, generadas por idioma** con un script y datos de ejemplo (en, es y pt-BR), y se vuelven a sacar con cada versión. Nunca con datos reales de nadie |
| R3 | **La guía cubre los dos teléfonos, cada uno en su capítulo:** «En el teléfono de tu papá o mamá» y «En tu teléfono» (modo familiar, enlace de entrega, cambios firmados, «Estoy bien») |
| R4 | **Si la prueba de WhatsApp pide App Links, viven en esta sección:** `/nonno/open/…` como página de respaldo, que explica que el enlace se abre con Nonno en el teléfono emparejado y enlaza a la guía, y `/.well-known/assetlinks.json` en la raíz del sitio. Solo se hace si la prueba lo pide |
