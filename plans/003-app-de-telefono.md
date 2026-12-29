# Plan 003 — App de teléfono de Nonno

**Estado: LISTO PARA PROBAR EN TELÉFONO** como 0.26.0 (`versionCode` 26), 2026-12-28. No se publica sin la prueba de JC en un teléfono real (D3). Recientes va en su propia versión, después. Va séptimo, después del plan 007 (`docs/ROADMAP.md`), y es la entrega más riesgosa. Los planes 008 y 009 dependen de ella. Sale en su propia versión, y no se publica sin probarla en un teléfono real.

## Por qué

Contestar una llamada en Android pide deslizar, y muchas personas mayores no lo logran: el teléfono suena y la llamada se pierde. La app Teléfono del sistema también está llena de pestañas, menús y botones chicos. JC (2026-12-15): «queremos hacer la app de teléfono de Nonno». Adelanta `ROLE_DIALER`, que el plan inicial dejaba para la fase 2 (`PLAN.md` §4). No necesita servidor.

Pasa `SCOPE.md` por la regla 2 (le quita un riesgo real: perder llamadas por no poder contestar) y la 1.

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | **Primera versión:** llamada entrante con botones grandes de Contestar y Colgar (sin deslizar), pantalla en llamada (altavoz, silencio, teclado, colgar), teclado para marcar, favoritos (plan 002) y recientes | JC, 2026-12-15 |
| D2 | **Recientes pide `READ_CALL_LOG`**, que Play solo permite a la app de teléfono predeterminada y con la declaración de permisos. Cambia la regla «sin permisos de registro de llamadas en el MVP» de `CLAUDE.md` y `SCOPE.md` | JC, 2026-12-15 |
| D3 | **Antes de publicarla se prueba en un teléfono real**, también una llamada de emergencia de prueba sin marcarla de verdad, y la vuelta a la app de teléfono del sistema | JC, 2026-12-15 (reglas 3 y 5) |

## Cómo está hoy

- Nonno tiene `ROLE_CALL_SCREENING` (`NonnoCallScreeningService`), no `ROLE_DIALER`. No hay `InCallService`.
- El botón Teléfono abre la app de teléfono del sistema (`ACTION_DIAL`, `home/HomeLogos.kt`, `apps/AppLauncher.kt`). Llamar al familiar usa `ACTION_CALL` con `CALL_PHONE`.
- Nada en `app/src/main` toca la pantalla de bloqueo (`showWhenLocked`, `turnScreenOn`, `fullScreenIntent`); el PM lo revisa en cada ronda.

## Pasos

1. **Rol.** Una `InCallService` con la interfaz de llamada (`android.telecom.IN_CALL_SERVICE_UI`, `BIND_INCALL_SERVICE`), una actividad que atiende `ACTION_DIAL` y `tel:`, y la petición del rol con `RoleManager` desde los Ajustes de Nonno (detrás del PIN). La persona nunca ve la petición sola.
2. **Llamada entrante.** Pantalla completa con el nombre o el número grande, el aviso de riesgo del filtro si lo hay, y dos botones grandes: «Contestar» (verde) y «Colgar» (rojo), con texto y sin deslizar (regla 12). Sobre la pantalla de bloqueo hace falta `showWhenLocked`, `turnScreenOn` y una notificación de pantalla completa (`USE_FULL_SCREEN_INTENT`, que Android 14 permite a las apps de llamadas). Ver Abierto.
3. **En llamada.** Altavoz, silencio, teclado y Colgar, todos con texto; la duración; el nombre. Si la llamada viene de un número que no está en contactos, la frase «Nunca des claves ni códigos» queda a la vista.
4. **Marcar.** Teclado con números grandes y «Llamar». Respeta las reglas del inicio: si el familiar ocultó Teléfono, desde Nonno no se marcan otros números, pero el familiar emparejado y los favoritos sí (regla 4).
5. **Favoritos y recientes.** Favoritos del plan 002. Recientes con `READ_CALL_LOG`: nombre o número, entrante, saliente o perdida (con texto), y «Llamar». Las llamadas rechazadas por el plan 001 se marcan como tales.
6. **Fallo y vuelta (regla 3).** Si la pantalla de Nonno falla, la llamada no se pierde: comprobar qué hace Telecom cuando la `InCallService` predeterminada se cae, y que nunca quede una llamada sin forma de contestar. En Ajustes, «Volver al teléfono del sistema» abre los ajustes de apps predeterminadas. Al desinstalar Nonno o borrar sus datos, el teléfono vuelve a funcionar.
7. **Emergencias (regla 5).** Una llamada a un número de emergencia desde Nonno sale siempre, sin PIN ni confirmación, aunque Teléfono esté oculto. El marcador de emergencia de la pantalla de bloqueo sigue siendo el del sistema. Cómo probarlo sin marcar de verdad: ver Abierto.
8. **Play.** Declaración de `READ_CALL_LOG` (app de teléfono predeterminada) en Play Console **(JC)**; actualizar «Seguridad de los datos», `PRIVACY.md` y las páginas de cocuylabs.xyz.
9. **Textos** en en, es y pt-BR, con la [voz](../docs/VOICE.md), y sus entradas en `docs/TEXTOS-REVISION.md`.
10. **Docs.** `CLAUDE.md` (regla de producto 2, «Other entry points», «Current behavior»), `SCOPE.md` → Lo que no se hace (el registro de llamadas), `CRITICAL.md` (cómo se comprueban las reglas 3 y 5 con la app de teléfono), entrada en `DECISIONS.md`.
11. **Pruebas:** la lógica pura (qué se puede marcar con Teléfono oculto, qué muestra cada reciente, qué hacer si falta un permiso).

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 3 | Si la pantalla de llamada falla, la persona no puede contestar | Paso 6; prueba de fallo forzado en teléfono real |
| 4 y 5 | Una emergencia que no sale o no suena | Paso 7; las emergencias no pasan por el PIN ni por las reglas del inicio |
| 6 | Un permiso negado o un registro de llamadas ilegible deja la app en blanco | Cada pantalla tiene su estado sin permiso, con texto |
| 10 | El registro de llamadas sale del teléfono | Se lee solo para mostrarlo; nada se guarda aparte ni se envía |
| 12 | Gestos para contestar | Botones con texto, sin deslizar, con TalkBack |

## Verificación

- Diseño en el kit de `design/system/` revisado por JC antes del código, y la lista de `docs/INTEGRATION.md` §4 (regla 15).
- Pruebas, lint y los release de los dos sabores.
- En emulador: contestar y colgar con un toque, con la pantalla bloqueada y desbloqueada; altavoz, silencio y teclado; marcar; recientes; Teléfono oculto; quitar el rol y volver al sistema.
- **En un teléfono real (JC), antes de publicar:** Google Phone y Samsung Phone de los papás, una llamada entrante real con la pantalla bloqueada, la prueba de emergencia acordada, forzar el cierre de Nonno durante una llamada, y la vuelta a la app de teléfono del sistema.

## Abierto

- **La pantalla de bloqueo.** Contestar con el teléfono bloqueado pide `showWhenLocked`, `turnScreenOn` y `USE_FULL_SCREEN_INTENT`, que hoy el PM revisa que no existan. Decidir con JC si entran solo para la pantalla de llamada.
- **Cómo probar una emergencia sin marcarla.** Proponer un método (número de prueba del operador, modo de prueba del sistema) y confirmarlo con JC.
- **Si el rol se pide al instalar o lo activa el familiar.** Propuesta: lo activa el familiar en Ajustes, apagado por defecto, porque cambiar la app de teléfono es un cambio grande.
- **Números ocultos.** Como app de teléfono, Nonno sí ve las llamadas de número oculto y podría avisar en la pantalla de llamada (`PLAN.md` §4, fase 2). Fuera de esta primera versión salvo que JC lo pida.

## Respuestas de JC (2026-12-25)

- **Recientes (`READ_CALL_LOG`) va en una versión aparte, después.** La primera versión trae contestar y colgar sin deslizar, la pantalla en llamada, el teclado y Favoritos.
- **La pantalla de llamada puede mostrarse sobre la pantalla de bloqueo** (`showWhenLocked`, `turnScreenOn`, `USE_FULL_SCREEN_INTENT`), y solo ella.
- **La activa el familiar, apagada de fábrica,** desde Ajustes → Llamadas, detrás del PIN; «Volver al teléfono del sistema» siempre a mano.
- **Emergencias:** se prueban con pruebas unitarias (un número de emergencia salta el PIN y el botón Teléfono oculto) y marcando 911 en el emulador, que no tiene red. En teléfonos reales no se marca; se comprueba que el marcador de emergencia de la pantalla de bloqueo sigue siendo el del sistema.
- **Números ocultos:** en la primera versión, una frase en la pantalla de llamada («Número oculto: si pide dinero o claves, cuelga»). No cambia si suena.

## Resultado (0.26.0, 2026-12-28)

**Hecho:**
- **El rol**, apagado de fábrica: Ajustes → Llamadas → «Usar Nonno como app de teléfono» (detrás del PIN), y Android pregunta. Encendido, la fila dice que Nonno es la app de teléfono y ofrece «Volver al teléfono del sistema» (las apps predeterminadas de Android). `DialerRole`: el marcador (`DialerActivity`, con `ACTION_DIAL` y `tel:`) está **apagado mientras Nonno no tiene el rol**, así un número tocado en otra app nunca ofrece Nonno; se sincroniza al abrir Nonno y al volver a Ajustes.
- **`NonnoInCallService`** (`IN_CALL_SERVICE_UI`, sin `IN_CALL_SERVICE_RINGING`): **Telecom sigue haciendo sonar el teléfono**, como siempre; Nonno solo dibuja. `CallBook` junta las llamadas; cada acción va envuelta (regla 3).
- **Llamada entrante** (`CallActivity`, la única pantalla sobre la pantalla de bloqueo, JC 2026-12-25): «Te están llamando», el nombre o el número grande, el aviso del filtro (`LastScreened`, en memoria, solo para llamadas entrantes), «Número oculto: si pide dinero o claves, cuelga.», y **«Contestar» (verde) y «Colgar» (rojo), separados y fijos abajo**, sin deslizar. Notificación de pantalla completa (`USE_FULL_SCREEN_INTENT`) con Contestar y Colgar.
- **En llamada:** «En llamada · 3:05», «Altavoz», «Silenciar mi voz», «Teclado» (tonos) y **«Colgar» fijo abajo** (el teclado abierto lo empujaba fuera de la pantalla: encontrado en emulador). Con un número que no está en contactos y sin aviso del filtro: «Nunca des claves ni códigos por teléfono.». Notificación de llamada en curso con Colgar. Se cierra sola al terminar.
- **Marcar** (`DialerScreen`): teclas grandes, el número agrupado al escribirlo, «Borrar», «Llamar», «Llamar a mi familiar» y Favoritos. `DialPolicy`, puro y probado: una emergencia sale siempre, sin PIN; el familiar emparejado y los favoritos siempre; el resto solo con Teléfono en el inicio (regla 4). Las llamadas salen por Telecom.
- **Encontrado al hacerlo:** con Nonno como app de teléfono, Android también le pasa al filtro las llamadas que hace la persona; el filtro las trataba como entrantes (aviso, registro de repeticiones y resumen semanal). Ahora una llamada saliente pasa sin puntaje.
- `PRIVACY.md`, `CLAUDE.md` (regla de producto 2, entradas, comportamiento) y `CRITICAL.md` (cómo se comprueban las reglas 3 y 5).

**Comprobado en emulador** (el rol puesto desde la consola, como si Android hubiera preguntado; llamadas simuladas con `gsm call`):
- Entrante con el aviso del filtro, Contestar, el tiempo, Silenciar mi voz, el teclado con tonos, y Colgar; rechazar mientras suena.
- Con la pantalla apagada, la llamada la enciende y muestra la pantalla de Nonno.
- **Matar a Nonno en medio de una llamada: la llamada sigue y Telecom muestra la notificación de llamada del marcador del sistema** (regla 3).
- Saliente desde el botón Teléfono y desde un enlace `tel:` (el número llega ya escrito), sin el aviso del filtro.
- **911:** Nonno la marca sin preguntar y Android la pasa a su propia pantalla de emergencia.
- Volver al marcador del sistema: el marcador de Nonno se apaga solo y `ACTION_DIAL` abre otra vez el de fábrica.

**No probado:** el altavoz (el emulador solo tiene altavoz); la pantalla de bloqueo con PIN o patrón (poner uno en el emulador cambia un ajuste de seguridad); un número oculto (el emulador no lo simula); TalkBack; el diseño en el kit.

**Las 15 reglas:** 1 (Contestar y Colgar separados; nada se rechaza solo); 2 (Colgar siempre a la vista; el marcador tiene Volver); 3 (respaldo de Telecom comprobado; «Volver al teléfono del sistema»); 4 y 5 (emergencias sin PIN ni reglas del inicio; Telecom sigue sonando; `DialPolicyTest`); 6 (cada llamada al sistema envuelta; sin permiso de notificaciones la pantalla abre igual); 9 (el rol, detrás del PIN); 10 (nada se guarda: el riesgo, solo en memoria; sin `READ_CALL_LOG`); 11 (la frase de número oculto no promete cubrirlos); 12 (botones con texto, sin deslizar); 14 (tres idiomas).

**Le toca a JC, antes de publicar:**
1. En los teléfonos de tus papás (Google Phone y Samsung Phone): activar Nonno como app de teléfono, una llamada entrante real con la pantalla bloqueada (con PIN o patrón), contestar, el altavoz, colgar; una saliente; forzar el cierre de Nonno durante una llamada; «Volver al teléfono del sistema».
2. Comprobar que el marcador de emergencia de la pantalla de bloqueo sigue siendo el del sistema (sin marcar).
3. En Play Console, la declaración de `USE_FULL_SCREEN_INTENT` (app de llamadas); actualizar «Seguridad de los datos» y la página de privacidad en cocuylabs.xyz.
4. El AAB de 0.26.0 y `changelogs/26.txt`, solo después de las pruebas.

## Prueba en un Xiaomi real (2026-12-28, con JC)

Nonno como app de teléfono en un Xiaomi (Android 13, MIUI), con llamadas reales de JC desde otro teléfono.

**Funciona:** activarlo desde Ajustes → Llamadas (Android preguntó); la entrante con «Contestar» y «Colgar» abajo; en llamada, el tiempo, el nombre del contacto y «Altavoz»; colgar desde el otro lado cierra la pantalla; la llamada perdida (Android pone su propia notificación); el marcador con teclas grandes y «Llamar»; «Llamando…» con el nombre.

**Corregido al probar:** como app de teléfono, Android también le pasa al filtro las llamadas de contactos. El filtro no avisaba de ellas en la notificación, pero guardaba su riesgo, y la pantalla de llamada y el Dynamic Header mostraban a un contacto (JC) como «señales de estafa». Ahora el riesgo solo se guarda cuando Nonno avisa.

**Para rediseñar (JC: «la UI de la app de teléfono está rara»):**
1. El botón Teléfono del inicio muestra el escudo de Nonno, porque toma el ícono de la app de teléfono.
2. Mientras suena con el teléfono en uso, la notificación de Android tapa «Te están llamando» y el nombre.
3. Un vacío grande entre el nombre y los botones, sonando y en llamada.
4. En modo oscuro, los botones quedan en tonos pastel, sin jerarquía; «Colgar» no se impone.
5. Cuando una llamada no sale (la saliente se cortó con un error de la red), la pantalla se cierra sin decir nada. Debería decir que no salió y ofrecer volver a llamar.

## Rediseño (2026-12-28, después de la prueba en el Xiaomi)

Diseño en el kit (`S-CALL`, `S-DIALER`), revisado por JC; después en el código.

- **Una columna que llena la pantalla:** el estado arriba en una línea, la persona en el medio (círculo con la inicial, o el teléfono para un número; el nombre grande; el número de un contacto debajo), las acciones fijas abajo.
- **Contestar, Colgar y Llamar** en verde y rojo profundos con letra crema en los dos temas, con su ícono, alto 96 (`CallButton`, `Measure.callButton`). Los pasteles del tema oscuro se veían apagados.
- **Controles en filas iguales** (`CallControl`): ícono, qué es, y debajo cómo está, dicho en positivo: Altavoz · Apagado/Encendido, Mi voz · Se oye/No se oye (en rojo, micrófono tachado), Teclado · Mostrar/Ocultar. Antes, «Silenciar mi voz · Apagado» era una doble negación. Van con la persona en la zona que se desplaza; solo «Colgar» queda fijo abajo, así la letra grande nunca lo empuja.
- **Cómo terminó una llamada saliente** (`CallEnds`, con pruebas): no contestaron (ocupado o sin respuesta) o no salió (error de la red, sin saldo). La pantalla se queda con «Volver a llamar» y «Volver al inicio»; las demás se cierran solas con la duración.
- **La notificación que suena** pasa al canal tranquilo mientras la pantalla de Nonno está a la vista: ya no la tapa.
- **El botón Teléfono del inicio** dibuja el teléfono cuando la app de teléfono es Nonno.
- **Marcador:** el número en su caja, teclas de 72 en tono elevado, «Llamar» en el verde de Contestar (gris hasta que el número se puede llamar).

**Comprobado en emulador:** suena sin banner encima; contestar; altavoz y «Mi voz · No se oye»; saliente desde el marcador; colgar muestra «Duró 0:27» y se cierra. **Falta en el Xiaomi:** «La llamada no salió» (allí la saliente se corta por la red) y verlo en el tema oscuro real.

## Contra el toque accidental (JC, 2026-12-28)

JC: «los slides siempre han existido para evitar contestar accidentalmente». Sin deslizar, tres defensas juntas:

1. **Sensor de proximidad:** mientras una llamada suena o sigue, la pantalla se apaga cuando algo tapa la parte de arriba (bolsillo, cartera, mejilla), como el teléfono de Android. Permiso nuevo: `WAKE_LOCK` (lo da Android solo; JC lo aprobó).
2. **Mantener apretado** «Contestar» y «Colgar» mientras suena: medio segundo, con una barra que se llena dentro del botón y la frase «Mantén apretado medio segundo». Con TalkBack, el doble toque actúa al instante. «Colgar» en llamada sigue siendo un toque: ahí protege el sensor.
3. **Medio segundo sin responder** después de que la llamada enciende la pantalla.

**También corregido:** el número de una llamada marcada sin código de país se mostraba como de EE. UU. («+1 961234567» en un teléfono en Chile). Ahora se lee en la región del teléfono.

**Visto en el Xiaomi:** «La llamada no salió» se quedó en pantalla con «Volver a llamar» (el teléfono no tenía saldo). Con el teléfono en otra app, MIUI no dejó que la pantalla de llamada se abriera sola (falta «Mostrar ventanas emergentes en segundo plano»); la notificación con «Responder» funcionó. MIUI también negó «Mostrar en pantalla de bloqueo» (`Show when locked PermissionDenied` en el log). Por eso, en un Xiaomi con Nonno como app de teléfono, Ajustes → Llamadas muestra «En los Xiaomi, un paso más» mientras MIUI diga que falta alguno de los dos, con un botón a la pantalla de permisos de MIUI para Nonno (`XiaomiCallAccess`). Android no puede darlos solo. Con los dos activados, una llamada con el Xiaomi bloqueado abrió la pantalla de Nonno sola (JC, 2026-12-29).

**En cualquier marca (JC, 2026-12-29):** vivo, Oppo, realme, Huawei, Honor, Tecno e Infinix tienen, según guías de terceros sin comprobar, permisos parecidos que Nonno no puede leer. Por eso Nonno nota el bloqueo sin mirar la marca (`CallScreenWatch`): tres segundos después de que entra una llamada, si sigue sonando y la pantalla de Nonno no está al frente, lo anota. La persona contesta desde la notificación; el familiar ve en Ajustes → Llamadas «La pantalla de llamada no se abrió sola», con un botón a los ajustes de la app y, siempre, «Volver al teléfono del sistema». Una llamada posterior que abre la pantalla sola borra el aviso. Solo lo ve el familiar (JC). En el emulador (Android puro) la pantalla se abrió sola sobre Ajustes y no quedó aviso.

**Cabe en una pantalla (JC, 2026-12-29):** la pantalla de llamada no desplaza. Si el medio no cabe, saca por orden el círculo con la inicial, la línea bajo el nombre y la explicación del aviso, cuyo título queda (`CallFit`); y su texto llega como mucho al 150 % (`CALL_MAX_FONT_SCALE`), porque ya empieza grande. En el emulador, con el texto del sistema al 200 %, una llamada con aviso entró entera. Un número que no es válido en la región del teléfono se muestra tal como llegó, sin «+1» delante.

**Corregido (2026-12-29):** el aviso del filtro bajaba como banner y tapaba «Te están llamando». Con Nonno como app de teléfono, y solo si su pantalla de verdad se abre (ninguna llamada la encontró bloqueada y en un Xiaomi no faltan sus permisos), el aviso va a la cortina sin banner ni sonido (`call_warnings_quiet`); la pantalla de llamada ya lo muestra. Si no, baja como siempre. Visto en el emulador.

**Corregido:** una llamada que entró y se rechazó con «Colgar» terminó diciendo «No contestaron» en el Xiaomi: Nonno la tomó por una que hizo la persona. Ahora una llamada es entrante si alguna vez sonó, o si Android 10 o más nuevo dice que es entrante. Comprobado en el Xiaomi bloqueado: la pantalla se abrió sola, «Colgar» mantenido rechazó la llamada y la pantalla dijo «La llamada terminó» y se cerró.

**Las defensas, en el Xiaomi (2026-12-29), con llamadas reales de JC:** un toque rápido en «Contestar» no hizo nada; mantenerlo apretado llenó la barra y contestó; tapar la parte de arriba apagó la pantalla a mitad de llamada y al colgar el otro lado se volvió a prender; el número chileno se leyó con su +56.
