# Plan 024 — Las primeras instalaciones

**Estado: POR HACER** (decidido por JC el 2026-12-28, en una sesión de party mode). Va antes que cualquier entrega nueva: sin instalaciones, nada de lo que está en `main` le llega a nadie. **Meta:** unas 30 instalaciones activas al 31 de marzo de 2027, que es el disparador del plan 020.

## Por qué

Al 2026-12-28, Nonno tiene 0 instalaciones y 0 ventas. En Play está la 0.3.0. En `main`, sin publicar, están de la 0.4.0 a la 0.26.0. Quien instala hoy recibe la versión vieja, y la ficha reescrita (0.23.0) describe herramientas que todavía no están en Play.

Con 0 reseñas, la búsqueda de Play no trae a nadie. Las primeras instalaciones salen de personas que leen una historia, no del algoritmo. JC no tiene una red de conocidos con papás mayores en EE. UU., y sus papás están lejos. Por eso las primeras instalaciones salen de canales públicos.

Pasa `SCOPE.md`, porque la métrica principal son las instalaciones activas. No agrega funciones ni telemetría.

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | **Una sola versión a producción** con lo que hay en `main`, en vez de una versión por entrega. Las entregas siguen numeradas en `main`; lo que cambia es lo que sube a Play | JC, 2026-12-28 |
| D2 | **La historia se cuenta en público:** «lo hice para mis papás». Sin sus nombres, sus números ni sus fotos | JC, 2026-12-28 |
| D3 | **No hay una ronda a mano con conocidos.** Las primeras instalaciones salen de posts públicos | JC, 2026-12-28 (no hay red) |
| D4 | **Los códigos de promoción se dan a cambio de una opinión, nunca de una reseña.** Play prohíbe las reseñas a cambio de algo | Política de Play |
| D5 | **Se mide con enlaces UTM** (`utm_source`, `utm_campaign`) en los enlaces a Play, y se mira la adquisición en Play Console. Nada cambia en el código (regla 10) | Propuesta aceptada con D1 |
| D6 | **`foss` en IzzyOnDroid o F-Droid queda para después:** no suma a la métrica, y la verificación de desarrollador de enero de 2027 lo complica | Propuesta aceptada con D1 |

## Pasos

1. **La versión de producción.** Con lo que hay en `main` (0.26.0 o la que siga), según `docs/PUBLISHING.md`. Antes, la prueba a distancia con los papás de JC (ver «Abierto»).
2. **Capturas nuevas** en en-US y es-419, primero del aspecto Tonal profundo, y en pt-BR después. Solo lo que está en esa versión. Si se puede, un video de 30 segundos del emparejamiento con el QR.
3. **Pegar la ficha** de `store-listing/`, revisada contra lo que trae la versión publicada.
4. **Pedir códigos de promoción** en Play Console (unos 500 por trimestre).
5. **El post, en inglés:** Show HN, r/AgingParents, r/eldercare y r/androidapps (cada uno según sus reglas para desarrolladores). Lleva la historia, la ausencia de `INTERNET` y de analítica, que el código es abierto (GPL), y un enlace a Play con UTM. Se ofrece un código a quien lo pida y cuente qué le costó.
6. **El post, en español:** grupos de familias latinas en EE. UU., con la misma historia, en la voz de `docs/VOICE.md`.
7. **La web del plan 023** como destino de los posts, si está lista. No bloquea el paso 5: el post puede apuntar a Play y a GitHub.
8. **Lo que cuenten los primeros usuarios** entra en la versión siguiente, como pide `SCOPE.md` → Lo primero.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 10 | Medir con analítica | Solo UTM en los enlaces y Play Console; nada en la app |
| Privacidad | Exponer a los papás de JC | D2: sin nombres, números ni fotos |
| Política de Play | Reseñas a cambio de códigos | D4 |
| `TRADEMARK.md` | Un post usa mal el nombre o el logo | Se usan los recursos de `design/brand/` tal como están |

## Verificación

- La versión de producción está en Play, y la ficha y las capturas coinciden con ella.
- Cada post tiene su `utm_source`, y Play Console muestra de dónde vinieron las instalaciones.
- Al 31 de marzo de 2027: unas 30 instalaciones activas. Si no se llega, se retoma el plan 020.

## Abierto

- **La prueba con los papás de JC, a distancia.** El `ROADMAP` pide que la prueben antes de publicar, pero están lejos. Propuesta: agregar sus cuentas a la prueba interna de Play («Nonno - prueba interna»), que instalen desde ahí y hacer la prueba por videollamada de WhatsApp, con una lista corta (llamar, «Necesito ayuda», una llamada de un número desconocido, emparejar). JC decide.
- La fecha del post: después de que la versión de producción pase la revisión de Play.
