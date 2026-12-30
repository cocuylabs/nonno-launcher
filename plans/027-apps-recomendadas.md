# Plan 027 — Apps recomendadas

**Estado: HECHO EN CÓDIGO** (2026-12-29), sin publicar. JC aprobó el kit y el texto del aviso. Falta: la línea de `TERMS.md` en las páginas de cocuylabs.xyz en español y portugués (plan 023), y probarlo en el Xiaomi.

## Por qué

JC (2026-12-29): para «Noticias» (plan 025) Nonno sugiere Brave porque bloquea anuncios, que es por donde entran las estafas de un feed. Hoy esa razón solo está en un texto de Ajustes, y el familiar tiene que buscar Brave solo en Play. Lo mismo va a pasar con otras necesidades: una lista corta de apps que Nonno recomienda, cada una con **por qué**, y un botón para instalarla, le ahorra al familiar buscar y elegir mal (una app de linterna con publicidad engañosa, una copia de WhatsApp).

Pasa `SCOPE.md` por las reglas 1 (el familiar lo pediría) y 2 (le quita un riesgo a la persona: apps con publicidad engañosa o copias).

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | **Una lista corta, armada a mano por JC**, dentro del APK (sin internet). Cada app con: para qué sirve, **por qué la recomienda Nonno** en hechos que se pueden comprobar (Brave: «bloquea anuncios y rastreadores de fábrica»), la fuente y la fecha en que se revisó | JC, 2026-12-29 |
| D2 | **Sin responsabilidad para Cocuy Labs**: cada ficha dice que la app es de otra empresa, que Nonno no está afiliado ni recibe nada por recomendarla, que Nonno no controla lo que la app hace ni sus cambios, y que la decisión de instalarla es del familiar. El texto lo revisa JC antes de publicar, y entra en `TERMS.md` | JC, 2026-12-29 |
| D3 | **Sin enlaces de referido ni pagos**: el botón abre la ficha oficial de la app en Google Play, nada más. Nonno no gana nada con una instalación (regla 10: nada sale del teléfono; regla 11: no prometer de más) | `CRITICAL.md` reglas 10 y 11 |
| D4 | **«Instalar» no se salta nada**: abre Play; la app instalada espera la aprobación del familiar con el PIN, como cualquier otra (plan 026, regla 9) | `CRITICAL.md` regla 9 |
| D5 | **Dónde va**: en «Instalar una app» (plan 026), arriba de abrir Play a secas, y desde la función que la usa («Noticias» → «Instalar Brave» cuando no está) | JC, 2026-12-29 |
| D6 | **La lista se revisa con cada versión**, como la de la FTC: si una app cambió de dueño, empezó a mostrar publicidad o dejó de cumplir el «por qué», sale de la lista | `PUBLISHING.md` |

## Ejemplo de ficha

> **Brave** — para leer noticias e internet.
> **Por qué la recomienda Nonno:** bloquea de fábrica los anuncios y rastreadores de terceros, y por esos anuncios entran muchas estafas («tu teléfono tiene un virus», premios falsos). No bloquea los anuncios del propio sitio. Su página de inicio puede mostrar noticias (Brave News).
> Brave es de Brave Software. Nonno no está afiliado ni recibe nada por recomendarla, y no controla lo que la app hace. Instalarla es tu decisión.
> **[Instalar desde Google Play]**

## Integración

- **Inicio:** nada nuevo.
- **Ajustes:** «Apps recomendadas» dentro de «Instalar una app» (plan 026). Sin interruptor: es una lista que se mira.
- **Por defecto:** está siempre; no instala ni sugiere nada por su cuenta.

## Pasos

1. **La lista** (`docs/APPS-RECOMENDADAS.md` como fuente, con cada «por qué», su fuente y fecha; y un archivo en el APK generado de ahí). Empieza con Brave; JC suma las demás.
2. **El texto legal** (D2) en los tres idiomas, revisado por JC, y una línea en `TERMS.md` y en `PRIVACY.md` si hace falta.
3. **Kit (JC revisa):** la lista y la ficha, dentro de «Instalar una app».
4. **Código:** la ficha, el botón a Play (`market://details?id=…`, con la web de Play si no hay Play), y «Instalar Brave» desde «Noticias» cuando Brave no está.
5. Pruebas de que la lista se lee y de que cada app tiene su «por qué» y su fuente; capturas; textos en los tres idiomas.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 11 | Prometer que una app es segura | Solo hechos comprobables con su fuente y fecha; nunca «segura» ni «sin riesgos» |
| 10 | Un enlace que cuenta instalaciones | Solo la ficha oficial de Play, sin referidos |
| 9 | Instalar se salte la aprobación | La app espera al familiar con el PIN como cualquier otra |
| — | Responsabilidad por lo que haga la app | D2: de otra empresa, sin afiliación, la decisión es del familiar; en `TERMS.md` |

## Verificación

- JC instala Brave desde la lista sin buscarla en Play.
- Cada ficha dice por qué, de quién es la app y que Nonno no está afiliado.
- Ninguna ficha dice «segura».

## Resultado (2026-12-29)

- `apps/RecommendedApps.kt`: la lista (Brave), con nombre y empresa sin traducir y su para qué y su porqué en los tres idiomas. `RecommendedAppsTest` revisa que cada app tenga su entrada con fuentes en `docs/APPS-RECOMENDADAS.md` y que ningún porqué diga «segura», en ningún idioma.
- `RecommendedAppsScreen` (Ajustes → Apps → «Apps recomendadas», `RECOMMENDED_APPS`): cada ficha con su marca, para qué, «Por qué la recomienda Nonno», el aviso sin afiliación y «Instalar desde Google Play» (o «Ya está en este teléfono»). El botón abre la ficha oficial de Play (`AppDirectory.openPlayListing`, sin referidos; la web de Play si no hay Play) y empieza una `InstallSession`: al volver, la app llega a su ficha de aprobación, con el PIN.
- Herramientas → «Botón Noticias»: sin Brave, «Instalar Brave (recomendada)» lleva a la lista.
- `TERMS.md`: una línea sobre las apps recomendadas.

