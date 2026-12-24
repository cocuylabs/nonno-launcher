# Plan 007 — Compartir un mensaje con Nonno

**Estado: LISTO PARA PUBLICAR** como 0.13.0 (`versionCode` 13), 2026-12-24. Falta lo de JC (ver «Resultado»). Va sexto, después del 006 (`docs/ROADMAP.md`). Es la idea 8 del 2026-12-24.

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

## Resultado (0.13.0, 2026-12-24)

**Hecho:**
- `scam/MessageRiskScorer.kt`, puro y probado (`MessageRiskScorerTest`, con estafas reales y mensajes normales en los tres idiomas): enlaces acortados, enlaces que imitan una marca (también `xn--` y 0 por o, 1 por l), enlaces que son una IP, urgencia, pagos (tarjetas de regalo, cripto, giros), premios, y **pedir** un código o una clave (un mensaje que solo trae el código no cuenta). Verde = «no vemos señales», nunca «es seguro» (D3). Un signo suave = naranja; enlace falso, IP, pedir un código o dos signos = rojo. El texto se corta a 5000 caracteres.
- `SharedMessageActivity`: Compartir → «Revisar con Nonno» (`ACTION_SEND`, `text/plain`), sin permisos nuevos. El texto vive solo en la memoria de esa pantalla (D2).
- La pantalla: el resultado con la nota de su nivel, las razones en frases cortas, el mensaje compartido y «Enviar a mi familiar» (SMS prellenado con «¿Esto es una estafa?»; la persona toca Enviar).
- Ajustes → Seguridad: «Revisar mensajes compartidos», encendido, con «Así se ve». Apagado, Nonno no aparece en Compartir (se apaga el componente).
- Lista de protección: «Enséñale a compartir un mensaje con Nonno», con los tres pasos en el texto (no una pantalla aparte).
- `PRIVACY.md`: Nonno lee solo lo que se le comparte, en el teléfono, y no lo guarda.

**No hecho:** capturas de pantalla (Abierto: necesita leer texto en imágenes, una dependencia nueva). El diseño en el kit. El asistente (plan 005) ya incluye la lista de protección, así que el punto nuevo aparece ahí sin cambios.

**Comprobado en emulador:** un SMS de estafa de USPS (rojo, «Su enlace imita a una empresa conocida»), un mensaje familiar (sin señales) y un Compartir sin texto («No llegó ningún texto»).

**Las 15 reglas:** 1 (falsos positivos probados; el texto no ordena borrar nada); 2 (Volver arriba; sin texto, lo dice); 6 (leer el texto compartido falla a vacío); 9 (el interruptor, detrás del PIN); 10 (el texto no se guarda y sale solo si la persona toca Enviar); 11 (D3); 12 (frases cortas); 14 (tres idiomas). 3, 4, 5, 7, 8, 13, 15: no los toca.

**Le toca a JC:**
1. Compartir mensajes reales desde Mensajes y WhatsApp en un teléfono real.
2. Con tus papás: ¿pueden compartir un mensaje solos después de verlo una vez?
3. El AAB de 0.13.0 y `changelogs/13.txt`; actualizar la página de privacidad en cocuylabs.xyz.

## Abierto

- **Capturas de pantalla** (una imagen con el mensaje). Leer texto en una imagen sin internet necesita un modelo dentro de la app (una dependencia nueva). Propuesta: fuera de esta versión.
