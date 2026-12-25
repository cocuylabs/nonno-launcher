# Plan 003 — App de teléfono de Nonno

**Estado: POR HACER** (desbloqueado el 2026-12-25; ver «Respuestas de JC»). Va séptimo, después del plan 007 (`docs/ROADMAP.md`), y es la entrega más riesgosa. Los planes 008 y 009 dependen de ella. Sale en su propia versión, y no se publica sin probarla en un teléfono real.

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
