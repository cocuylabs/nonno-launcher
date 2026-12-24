# Plan 011 — Reloj con el momento del día, lupa y linterna

**Estado: POR HACER.** Va después del 010 (`docs/ROADMAP.md`). Junta las ideas 14 (reloj) y 15 (lupa y linterna) del 2026-12-24.

## Por qué

Tres cosas chicas que se usan todos los días. «Martes por la mañana» ayuda a quien se desorienta con la hora. La lupa lee la letra chica de una receta o de un frasco. La linterna se busca en un menú que la persona no encuentra.

Pasa `SCOPE.md` por la regla 1.

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | Entra, con una UI integrada y fácil de configurar | JC, 2026-12-24 |
| D2 | Lupa y Linterna son **botones del inicio** que el familiar agrega; no aparecen solos | `INTEGRATION.md` §1 |
| D3 | La lupa no usa pellizcos: «Acercar», «Alejar», «Luz» y «Congelar» son botones (regla 12) | Propuesta del plan |

## Cómo se integra

- **Reloj:** bajo la fecha, una línea «por la mañana», «por la tarde», «por la noche» o «de madrugada». Ajustes → Inicio y apariencia → «Decir el momento del día» (interruptor).
- **Linterna:** un botón del inicio que enciende y apaga, con su estado en texto («Linterna encendida»). Se apaga sola a los 10 minutos (propuesta).
- **Lupa:** un botón del inicio que abre una pantalla con la cámara a pantalla completa y cuatro botones grandes abajo, y Volver arriba.
- **Ajustes → Inicio y apariencia → «Botones del inicio»:** Lupa y Linterna en la lista para agregar, como cualquier botón.

## Cómo está hoy

- `clock/ClockSource.kt` emite la hora cada minuto; `HomeScreen.kt` dibuja el reloj y la fecha.
- `home/HomeTiles.kt`: los botones del inicio con id guardado.

## Pasos

1. **Momento del día:** función pura y probada (franjas propuestas: 6–12 mañana, 12–19 tarde, 19–24 noche, 0–6 madrugada) y la línea en el reloj del Básico y del Clásico.
2. **Linterna:** `CameraManager.setTorchMode`, sin permiso de cámara. Si el teléfono no tiene flash, el botón no se ofrece. Apagado automático.
3. **Lupa:** CameraX (**dependencia nueva**: se menciona a JC antes de agregarla) con zoom por botones, la luz y congelar la imagen. Pide el permiso de cámara la primera vez, con una frase de para qué (`INTEGRATION.md` §1).
4. **Íconos** sólidos de 24 para Lupa y Linterna, dibujados como los `ic_tile_*`.
5. **Diseño en el kit** antes del código.
6. **Textos** en en, es y pt-BR.
7. **Pruebas** del momento del día.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 6 | Sin flash o sin cámara | El botón no se ofrece o la pantalla explica qué falta |
| 12 | Pellizcar para acercar | D3 |
| 15 | Botones que aparecen solos en el inicio | D2 |

## Verificación

- Pruebas, lint y los release de los dos sabores.
- En emulador y en un teléfono real (el emulador no tiene flash).
- Lista de `INTEGRATION.md` §4.

## Abierto

- Si «Decir el momento del día» nace encendido. Propuesta: sí en el Básico, porque solo agrega una línea y ayuda.
- Las franjas exactas del día en cada idioma.
