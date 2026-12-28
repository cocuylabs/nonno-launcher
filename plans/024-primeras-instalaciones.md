# Plan 024 — Las primeras instalaciones

**Estado: EN ESPERA** (JC, 2026-12-28, tarde): se sale a producción con todo junto cuando el producto esté más avanzado; JC decide cuándo. El AAB y las capturas de «Avance» quedan como referencia y se rehacen ese día. Decidido antes por JC el mismo día, en una sesión de party mode. **Meta:** unas 30 instalaciones activas al 31 de marzo de 2027, que es el disparador del plan 020.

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
| D7 | **La prueba antes de publicar es en el Android de JC**, con la lista de «Prueba en el teléfono de JC». La de sus papás, cuando se pueda, no frena la publicación | JC, 2026-12-28 |

## Pasos

1. **La versión de producción.** Con lo que hay en `main` (la 0.29.0), según `docs/PUBLISHING.md`. Antes, la prueba en el Android de JC (D7).
2. **Capturas nuevas** en en-US y es-419, primero del aspecto Tonal profundo, y en pt-BR después. Solo lo que está en esa versión. Si se puede, un video de 30 segundos del emparejamiento con el QR.
3. **Pegar la ficha** de `store-listing/`, revisada contra lo que trae la versión publicada.
4. **Pedir códigos de promoción** en Play Console (unos 500 por trimestre).
5. **El post, en inglés:** Show HN, r/AgingParents, r/eldercare y r/androidapps (cada uno según sus reglas para desarrolladores). Lleva la historia, la ausencia de `INTERNET` y de analítica, que el código es abierto (GPL), y un enlace a Play con UTM. Se ofrece un código a quien lo pida y cuente qué le costó.
6. **El post, en español:** grupos de familias latinas en EE. UU., con la misma historia, en la voz de `docs/VOICE.md`.
7. **La web del plan 023** como destino de los posts, si está lista. No bloquea el paso 5: el post puede apuntar a Play y a GitHub.
8. **Lo que cuenten los primeros usuarios** entra en la versión siguiente, como pide `SCOPE.md` → Lo primero.

## Avance (2026-12-28)

| Paso | Estado | Dónde |
| --- | --- | --- |
| 1. Versión de producción | **0.29.0 (`versionCode` 29), AAB firmado y verificado** (JC, 2026-12-28: en vez de la 0.26.0, porque trae el Dynamic Header, que arregla Ayuda escondida en un Xiaomi real). Falta la prueba de JC y subirla **(JC)** | Notas en `fastlane/metadata/android/*/changelogs/29.txt`, que resumen todo desde la 0.3.0 |
| 2. Capturas | **Hechas en los tres idiomas**, de pantallas reales de la 0.29.0: inicio, aviso de llamada, app de control remoto, batería baja, «Necesito ayuda» y «¿Esto es una estafa?». Falta el video del QR. Se suben cuando la versión esté en producción **(JC)** | `fastlane/metadata/android/*/images/phoneScreenshots/1.png` … `6.png`, armadas con `design/brand/store/compose.py` |
| 3. Ficha | **Revisada contra la 0.29.0:** suma la app de teléfono, aclara el número oculto y saca la ventana de entrega. Falta pegarla **(JC)** | `store-listing/*/listing.md` |
| 4. Códigos de promoción | **(JC)** | Play Console |
| 5. Post en inglés | **Borradores listos** (Show HN, Reddit), con huecos para JC y un enlace UTM por canal | `store-listing/en-US/posts.md` |
| 6. Post en español | **Borrador listo** | `store-listing/es-419/posts.md` |
| 7. Web del plan 023 | No está lista; no bloquea | Repo `cocuy-labs` |

Si la app de teléfono no pasa el punto 11 de la prueba, antes de publicar se sacan su línea de la ficha y la última viñeta de las notas.

## Prueba en el teléfono de JC

Se instala desde la prueba interna de Play (el mismo AAB que va a producción), no con un APK de debug.

1. Nonno como inicio. Atrás en el inicio no hace nada, y el botón de inicio de Android vuelve a la grilla.
2. Elegir el PIN; entrar a Ajustes; un PIN equivocado no entra.
3. El botón de emergencia abre el marcador con el número. **No se llama a emergencias.**
4. Una llamada desde otro teléfono con un número desconocido: suena y sale el aviso.
5. Silenciar ese número a mano: la próxima llamada no suena y queda en el registro de llamadas.
6. «Necesito ayuda» llama al familiar con un toque (con un familiar emparejado, si hay un segundo teléfono).
7. Instalar una app desde Play: queda fuera del inicio hasta permitirla en Opciones.
8. La ventana de entrega de 1 hora, y terminarla antes con el PIN.
9. Texto del teléfono al máximo y modo oscuro: nada cortado ni con «…» en el inicio ni en Ajustes.
10. Reiniciar el teléfono: Nonno vuelve como inicio, y un recordatorio de medicamento puesto antes sigue en pie.
11. Si se enciende Nonno como app de teléfono (003): contestar y colgar sin deslizar.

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

- La prueba con los papás de JC, cuando se pueda (por ejemplo, con la prueba interna de Play y una videollamada). Lo que encuentren entra en la versión siguiente.
- La fecha del post: después de que la versión de producción pase la revisión de Play.
