# Plan 014 — Palabra secreta familiar

**Estado: LISTO PARA PUBLICAR** como 0.18.0 (`versionCode` 18), 2026-12-24. Falta lo de JC (ver «Resultado»). Va después del 013 (`docs/ROADMAP.md`). Es la idea 2 del 2026-12-24 (estaba en v1.1).

## Por qué

«Abuela, soy yo, tuve un accidente, no le digas a mamá»: el estafador se hace pasar por un nieto, a veces con una voz clonada. La defensa más simple es una palabra que solo la familia conoce: si quien llama no la sabe, no es de la familia. Nonno la recuerda y se la recuerda a la persona en el momento justo.

Pasa `SCOPE.md` por la regla 2.

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | Entra, con una UI integrada y fácil de configurar | JC, 2026-12-24 |
| D2 | **La persona pregunta y quien llama la dice.** Nonno nunca le pide a la persona que diga la palabra en voz alta | Propuesta del plan |
| D3 | La elige el familiar con la persona, con PIN. Se guarda solo en el teléfono (regla 10) | Propuesta del plan |

## Cómo se integra

- **Aviso de llamada** (amarillo o más, y en la pantalla de llamada del plan 003): «Si dice que es de tu familia, pídele la palabra secreta.»
- **Familia** (botón del inicio): una fila «Palabra secreta» que muestra la palabra para comparar: «Si quien llama dice "mariposa", es de tu familia.»
- **Ajustes → Llamadas → «Palabra secreta»:** escribirla, cambiarla o quitarla. Nace sin palabra: la frase del aviso aparece solo cuando hay una.
- **Asistente (plan 005):** un paso opcional.

## Pasos

1. **Store** con la palabra (texto corto), tolerante a valores corruptos (regla 6).
2. **Frase en el aviso de llamada** cuando hay palabra.
3. **Fila en Familia** y **pantalla en Ajustes**.
4. **Diseño en el kit** antes del código.
5. **Textos** en en, es y pt-BR, con un ejemplo de cómo elegir una buena palabra (que no esté en redes sociales).

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 1 | La persona dice la palabra al estafador | D2: los textos piden que quien llama la diga |
| 10 | La palabra sale del teléfono | Solo en el teléfono; no va en el estado ni en los mensajes |

## Verificación

- Pruebas, lint y los release de los dos sabores.
- En emulador: llamada simulada de un desconocido con y sin palabra puesta.
- Lista de `INTEGRATION.md` §4.
- Con los papás de JC: ¿se acuerdan de preguntar?

## Resultado (0.18.0, 2026-12-24)

**Hecho:**
- `family/SecretWord.kt`: `SecretWordStore` (una línea corta, hasta 30 caracteres; vacía o rota = sin palabra), con prueba.
- **Aviso de llamada** (amarillo o más): suma «Si dice que es de tu familia, pídele la palabra secreta.» **La palabra no va en el aviso**: las notificaciones se ven con el teléfono bloqueado (decidido al hacerlo).
- **Familia:** «Si quien llama dice "mariposa", es de tu familia.», sin PIN (propuesta del Abierto), con o sin familiar emparejado.
- **Ajustes → Llamadas → Palabra secreta:** escribirla, cambiarla y quitarla con confirmación, con el consejo de cómo elegirla.
- Corregido de paso: el inglés usaba «» en textos nuevos desde 0.13.0; ahora usa comillas inglesas como el resto.

**No hecho:** el paso opcional del asistente (plan 005); la frase en la pantalla de llamada (plan 003). El diseño en el kit.

**Comprobado en emulador:** Familia muestra la palabra para comparar.

**Las 15 reglas:** 1 (D2: los textos piden que la diga quien llama); 6 (vacía o rota = sin palabra); 9 (se elige con PIN); 10 (solo en el teléfono; ni en el aviso, ni en el estado, ni en mensajes); 14 (tres idiomas).

**Le toca a JC:**
1. Con tus papás: ¿se acuerdan de pedir la palabra?
2. El AAB de 0.18.0 y `changelogs/18.txt`.

## Abierto

- Si la fila de Familia muestra la palabra sin PIN. Propuesta: sí, porque es de la persona y la necesita durante la llamada.
