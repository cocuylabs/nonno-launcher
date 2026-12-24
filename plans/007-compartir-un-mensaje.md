# Plan 007 — Compartir un mensaje con Nonno

**Estado: POR HACER.** Va sexto, después del 006 (`docs/ROADMAP.md`). Es la idea 8 del 2026-12-24.

## Por qué

Muchas estafas llegan por mensaje: «tu paquete no se pudo entregar», «tu cuenta está bloqueada», un enlace raro por WhatsApp. Nonno no puede leer SMS ni WhatsApp (políticas de Play, `SCOPE.md`). Pero la persona sí puede **compartir** un mensaje con Nonno, como comparte una foto: Android le pasa el texto y Nonno lo revisa en el teléfono, sin pedir permiso de SMS y sin internet.

Pasa `SCOPE.md` por la regla 2 y la 1.

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | Entra, con una UI integrada y fácil de configurar | JC, 2026-12-24 |
| D2 | **Solo lo que la persona comparte.** Nonno no lee mensajes por su cuenta, no guarda el texto y no lo envía a ningún lado | Regla 10 |
| D3 | El resultado usa los mismos niveles y la misma voz que los avisos de llamadas, y nunca dice «es seguro» (regla 11) | Propuesta del plan |

## Cómo se integra

- **Entrada:** el menú «Compartir» de Android → «Nonno». Es el camino de Android, no un gesto oculto.
- **Pantalla:** el texto compartido en una tarjeta, el resultado («Este mensaje tiene señales de estafa» / «Esto parece una estafa» / «No vemos señales. Si dudas, pregúntale a tu familiar»), las razones en frases cortas («Tiene un enlace acortado», «Te pide un código»), y «Enviar a mi familiar» (mensaje prellenado que la persona envía) o «Volver».
- **Ajustes → Seguridad del teléfono:** una fila «Revisar mensajes compartidos» (encendida) y un punto en la lista de protección: «Muéstrale a tu familiar cómo compartir un mensaje con Nonno», con una pantalla que lo explica en tres pasos.
- **Asistente (plan 005):** el mismo punto, dentro de la lista de protección.

## Pasos

1. **Puntaje puro y probado** (`MessageRiskScorer`, lógica delicada): enlaces acortados, dominios que imitan marcas (letras cambiadas, `xn--`), enlaces a una IP, palabras de urgencia, pedidos de pago (tarjetas de regalo, cripto, transferencias), pedidos de códigos o claves, premios. En los tres idiomas.
2. **Actividad para compartir** con `ACTION_SEND` y `text/plain`, sin permisos nuevos. El texto vive solo en memoria mientras la pantalla está abierta.
3. **Pantalla** sobre `NonnoScreen`, reutilizando la marca de nivel de los avisos de llamada.
4. **Enviar a mi familiar:** `MessageIntents` con el texto y una frase («¿Esto es una estafa?»); la persona toca Enviar.
5. **Diseño en el kit** antes del código.
6. **Textos** en en, es y pt-BR. `PRIVACY.md`: Nonno lee el texto que se le comparte, solo en el teléfono, y no lo guarda.
7. **Pruebas** con mensajes reales de estafa y mensajes normales (falsos positivos).

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 10 | Que el texto salga del teléfono | Solo en memoria; sale solo si la persona toca Enviar |
| 11 | Decir que un mensaje es seguro | D3 |
| 1 | Un falso «parece estafa» que asusta por un mensaje del médico | Pruebas de falsos positivos; el texto de «señales» no ordena borrar nada |

## Verificación

- Pruebas, lint y los release de los dos sabores.
- En emulador: compartir desde Mensajes y desde Chrome; un texto vacío; un texto muy largo.
- Lista de `INTEGRATION.md` §4.
- Con los papás de JC: ¿pueden compartir un mensaje solos después de que JC se lo muestre una vez?

## Abierto

- **Capturas de pantalla** (una imagen con el mensaje). Leer texto en una imagen sin internet necesita un modelo dentro de la app (una dependencia nueva). Propuesta: fuera de esta versión.
