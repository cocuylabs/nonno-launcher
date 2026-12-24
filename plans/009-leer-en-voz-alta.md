# Plan 009 — Leer en voz alta

**Estado: POR HACER.** Va después del 008 (`docs/ROADMAP.md`). Junta las ideas 17 (leer los avisos) y 6 (decir quién llama; necesita el plan 003) del 2026-12-24.

## Por qué

Para quien ve poco, un aviso escrito no alcanza aunque esté a 200 %. Android trae una voz que funciona sin internet (el motor de texto a voz del teléfono). Nonno puede leer sus propios avisos y decir quién llama antes de contestar.

Pasa `SCOPE.md` por la regla 1 (un familiar lo pide para un papá que ve poco).

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | Entra, con una UI integrada y fácil de configurar | JC, 2026-12-24 |
| D2 | **Nace apagado:** suena, y eso lo decide el familiar (`INTEGRATION.md`, valores por defecto) | Propuesta del plan |
| D3 | Usa el motor de voz del teléfono, sin internet. Si el teléfono no tiene voz para el idioma, la fila lo dice y abre los ajustes de voz de Android | Propuesta del plan |

## Cómo se integra

- **Avisos y pantallas de la persona:** con la voz encendida, un botón «Escuchar» (con texto, no solo un ícono) en los avisos de llamada, la banda del inicio, las apps de cuidado y los resultados de los planes 006 y 007. Las pantallas de aviso se leen solas al abrirse.
- **Llamada entrante** (con el plan 003): «Te llama Ana» o «Te llama un número que no tienes guardado».
- **Ajustes → Inicio y apariencia:** «Leer en voz alta» con `ChoiceCards`: «No», «Solo con el botón Escuchar», «Leer los avisos solos». **Llamadas:** «Decir quién llama» (interruptor, apagado).

## Pasos

1. **Voz común** (`NonnoVoice`) sobre `TextToSpeech`, una sola instancia, con el idioma de la app y el volumen de accesibilidad. Si falla, no hace nada (regla 6).
2. **Botón «Escuchar»** como pieza en `ui/NonnoComponents.kt` y en el kit.
3. **Qué se lee:** el título y la frase del aviso, los mismos textos de la pantalla (sin textos aparte que se desactualicen).
4. **Quién llama**, en la pantalla de llamada entrante del plan 003.
5. **Diseño en el kit** antes del código.
6. **Textos** en en, es y pt-BR.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 6 | Sin voz en el teléfono o un motor que falla | No hace nada y la fila lo explica |
| 12 | El botón Escuchar no se encuentra | Con texto, en el mismo lugar en todas las pantallas |
| 15 | Una voz que habla sola cada vez | D2 y las tres opciones |

## Verificación

- Pruebas, lint y los release de los dos sabores.
- En emulador, en los tres idiomas; con TalkBack encendido (que no se pisen las dos voces).
- Lista de `INTEGRATION.md` §4.

## Abierto

- Qué pasa con TalkBack encendido. Propuesta: con TalkBack, Nonno no lee solo; TalkBack ya lee la pantalla.
