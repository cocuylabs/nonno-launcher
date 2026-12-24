# Plan 012 — Tolerancia al temblor

**Estado: POR HACER.** Va después del 011 (`docs/ROADMAP.md`). Es la idea 16 del 2026-12-24 (estaba en v1.1).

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
