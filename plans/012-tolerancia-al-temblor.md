# Plan 012 — Tolerancia al temblor

**Estado: LISTO PARA PUBLICAR** como 0.17.0 (`versionCode` 17), 2026-12-24. Falta lo de JC (ver «Resultado»). Va después del 011 (`docs/ROADMAP.md`). Es la idea 16 del 2026-12-24 (estaba en v1.1).

## Por qué

Con temblor, un toque se vuelve dos o tres: se abre una app, después otra, o se llama dos veces. Nonno puede ignorar los toques repetidos sobre sus propios botones, y guiar al familiar a los ajustes de Android para el resto del teléfono.

Pasa `SCOPE.md` por la regla 1 y la 2.

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | Entra, con una UI integrada y fácil de configurar | JC, 2026-12-24 |
| D2 | **Nace apagado:** cambia cómo responde el teléfono, y eso lo decide el familiar | `INTEGRATION.md`, valores por defecto |
| D3 | **No agrega gestos.** No pide mantener pulsado: solo ignora un segundo toque demasiado seguido (regla 12) | Propuesta del plan |

## Cómo se integra

- **Ajustes → Inicio y apariencia → «Ignorar toques repetidos»:** `ChoiceCards` con «No», «Medio segundo», «Un segundo». Un ejemplo en «Más sobre esto».
- **Lista de protección:** un punto que abre los ajustes de accesibilidad de Android para el resto del teléfono (tiempo de pulsación, toques repetidos, donde el fabricante los tenga).
- No cambia ninguna pantalla: el mismo botón, que no se activa dos veces seguidas.

## Pasos

1. **Filtro de toques** en las piezas comunes (`WideButton`, botones del inicio, `ChoiceCards`, filas de Ajustes), con el tiempo elegido. Una función pura y probada decide si un toque cuenta.
2. **Ajuste** en su página.
3. **Punto de la lista de protección** con el intent de accesibilidad de Android.
4. **Textos** en en, es y pt-BR.
5. **Pruebas** del filtro.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 4 | Un SOS o «Necesito ayuda» que se ignora | Solo se ignora el segundo toque; el primero siempre cuenta |
| 12 | TalkBack (doble toque para activar) | Con TalkBack, el filtro no se aplica |
| 15 | Un ajuste que solo cambia algunas pantallas | Va en las piezas comunes, así cubre todo Nonno |

## Verificación

- Pruebas, lint y los release de los dos sabores.
- En emulador: dos toques seguidos en un botón del inicio abren una sola vez; con TalkBack, todo responde normal.
- Lista de `INTEGRATION.md` §4.
- Con los papás de JC, si alguno tiene temblor.

## Resultado (0.17.0, 2026-12-24)

**Hecho:**
- `ui/TapGuard.kt`: `TapGuard.counts`, pura y probada (`TapGuardTest`): el primer toque siempre cuenta, solo se ignora uno que llega antes de la ventana, con TalkBack todo cuenta, y un reloj que vuelve atrás no traba los botones. **Un solo reloj para todo Nonno:** un toque de temblor que cae en el botón siguiente también es repetido.
- El filtro va en las piezas comunes: `WideButton`, Volver, `ActionRow`, `ChoiceCards`, `SwitchRow`, la banda del inicio, los botones del inicio y Ayuda. Las pantallas no cambian.
- Ajustes → Inicio y apariencia: «Ignorar toques repetidos» con «No», «Medio segundo» y «Un segundo», apagado (D2), con «Así se ve» y el límite («Solo dentro de Nonno»). La ventana se pone en el tema y queda en 0 con TalkBack.
- Lista de protección: «Ajustes de toque para todo el teléfono», que abre la accesibilidad de Android.

**No hecho:** el diseño en el kit.

**Comprobado en emulador:** en «¿Esto es una estafa?», dos toques seguidos en «No» avanzan dos preguntas sin filtro y una con «Un segundo».

**Las 15 reglas:** 4 (el primer toque siempre cuenta, también en «Necesito ayuda»); 6 (un valor roto es «No»); 9 (detrás del PIN); 12 (sin gestos nuevos; con TalkBack no se aplica); 14 (tres idiomas); 15 (en las piezas comunes, cubre todo Nonno).

**Le toca a JC:**
1. Si alguno de tus papás tiene temblor, probarlo con «Medio segundo».
2. El AAB de 0.17.0 y `changelogs/17.txt`.

