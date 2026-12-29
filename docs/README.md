# Docs

Esta carpeta es la fuente de verdad del producto para quien itere en el repo (Cursor, Claude o Grok Bot). Léela antes de escribir código.

## Empieza aquí

| Archivo | Para qué |
| --- | --- |
| [`STATUS.md`](STATUS.md) | Qué está publicado, qué está en curso y qué falta. Se reescribe, no se agrega abajo. |
| [`SCOPE.md`](SCOPE.md) | Qué es Nonno, la métrica principal, a quién primero, lo que no se hace y las reglas para el trabajo nuevo. Toda función pasa por aquí. |
| [`CRITICAL.md`](CRITICAL.md) | Las 15 reglas que ninguna función puede romper. |
| [`ROADMAP.md`](ROADMAP.md) | Las etapas, en orden, con su criterio de cierre. Los planes de cada una están en [`../plans/`](../plans/README.md). |

## Producto

| Archivo | Para qué |
| --- | --- |
| [`DECISIONS.md`](DECISIONS.md) | Decisiones ya tomadas y su razón, por fecha. No las cambies por tu cuenta. |
| [`PLAN.md`](PLAN.md) | Plan inicial completo: nombre, competidores, funciones, llamadas, arquitectura, políticas de Play, precios, contexto de EE. UU., legal, riesgos y fuentes. Su roadmap (§13) es historia: el vigente es `ROADMAP.md`. |
| [`FEATURES.md`](FEATURES.md) | El mapa del espacio: cada función, su lugar en el inicio y en Ajustes, y su valor por defecto. Lo que existe lo genera `FeatureCatalogTest`; lo que proponen los planes va escrito a mano debajo. |
| [`INTEGRATION.md`](INTEGRATION.md) | Cómo entra una función: su lugar en el inicio, su fila en Ajustes, las mismas piezas, diseño antes del código y la lista antes de salir (regla 15). |
| [`VOICE.md`](VOICE.md) | Cómo hablan los textos. Léelo antes de tocar `strings.xml`, la ficha o los changelogs. |
| [`UX-RECOMPOSITION.md`](UX-RECOMPOSITION.md) | Cada pantalla y su rediseño. |
| [`TEXTOS-REVISION.md`](TEXTOS-REVISION.md) | Textos de la app que esperan revisión. |
| [`APPS-RECOMENDADAS.md`](APPS-RECOMENDADAS.md) | La lista de apps recomendadas (plan 027), con su porqué, fuentes y el aviso. |

## Publicar

| Archivo | Para qué |
| --- | --- |
| [`PUBLISHING.md`](PUBLISHING.md) | Los pasos para sacar una versión a Google Play. |
| [`NEXT.md`](NEXT.md) | Bitácora del trabajo y de las revisiones del PM, por fecha. Los bloques «Estado actual» son historia; el estado vigente es `STATUS.md`. |

La Page viva de la que se exportó el plan es [Plan inicial: Nonno Launcher](https://cursor.com/canvas/store-c439a236-fc9a-4cc7-abfe-bf210778f430/0e7e91b6-e769-4836-ab9a-07fdee0331f9) (export del 3 de diciembre de 2026, zona America/Santiago). Si plan y Page divergieran, `SCOPE.md`, las decisiones de `DECISIONS.md` y lo que esté implementado en este repo ganan para el día a día; actualiza estos archivos cuando se cierre una decisión nueva.

Bocetos de logo y marca: `design/`. Textos de la ficha de Play: `store-listing/`. Cómo construir y las reglas de código: `CLAUDE.md` y `.cursor/rules/`.
