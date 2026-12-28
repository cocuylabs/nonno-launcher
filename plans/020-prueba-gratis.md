# Plan 020 — Prueba gratis de 7 días y compra única

**Estado: EN PAUSA** (desde el 2026-12-28). JC decidió seguir de pago por adelantado (ver «Decisión de JC (2026-12-28)»). Están hechos el paso 1 (versión puente 0.6.0), el 4 y el 5, que quedan en el código detrás de `PAID_UPFRONT`. Se retoma si se cumple el disparador. Propuesta de orden: después del 018 y antes del 001 (`docs/ROADMAP.md`). JC puede adelantarlo. Sale en su propia versión, y antes necesita una versión de pago puente (paso 1).

## Por qué

JC (2026-12-24): «pasemos de pago para usar a prueba gratis para que lo puedan probar, eso sí, dejando muy claro que vence, porque un hijo descuidado puede dejar a su mamá sin celular si luego se bloquea por falta de pagos».

Hoy Nonno es de pago en Play (US$2,39 en EE. UU.). Una familia tiene que comprarlo a ciegas para saber si a su papá le sirve. Una prueba deja probarlo con la persona antes de pagar. Pasa `SCOPE.md` por la regla 1 (el familiar lo pediría) y apunta directo a la métrica principal: las instalaciones activas.

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | **Nonno pasa a gratis en Play, con una prueba y después una compra única dentro de la app.** Sigue siendo «un cobro y listo»: sin suscripción ni anuncios. El precio de la compra es el de hoy (base US$2,35) | JC, 2026-12-24 |
| D2 | **La prueba dura 7 días**, contados desde la primera vez que se abre Nonno | JC, 2026-12-24 |
| D3 | **Al vencer, lo que protege nunca se apaga.** El teléfono de la persona sigue igual que estaba: inicio, llamadas, avisos de llamada, Necesito ayuda, cuarentena, números silenciados y rechazados, entrega. Lo único que se bloquea es **cambiar** ajustes, salvo lo que deshace algo: volver a aceptar un número, quitar una app, desemparejar, quitar la foto, cambiar el PIN | JC, 2026-12-24 (reglas 1, 3, 4, 8) |
| D4 | **Una banda en el teléfono de la persona que aparece cada tanto, se descarta y avisa al familiar** | JC, 2026-12-24 |
| D5 | La banda es la banda del inicio (`INTEGRATION.md` §1), **con prioridad por debajo de cualquier problema del teléfono**. Nunca es notificación, ventana emergente ni pantalla completa | Propuesta aceptada con D4 |
| D6 | **A la persona nunca se le pide dinero.** La banda dice «Tu familiar tiene que activar Nonno. Nonno sigue funcionando.» y «Nonno nunca te va a pedir que pagues tú.» La compra solo está en Ajustes de Nonno, detrás del PIN (regla 9) | Propuesta aceptada con D4 |
| D7 | **Frecuencia:** durante los últimos 3 días de la prueba y las 2 semanas después de vencida, una vez al día como máximo; después, una vez por semana. «Ahora no» la esconde hasta la próxima vez | Propuesta aceptada con D4 |
| D8 | **El sabor `foss` no cambia:** completo, sin prueba ni compra (GPL) | `SCOPE.md` |

## Cómo se integra

- **Teléfono de la persona (inicio):** la banda «Tu familiar tiene que activar Nonno», con «Avisar a mi familiar» y «Ahora no». «Avisar a mi familiar» abre WhatsApp o Mensajes con el texto listo («Hola. Nonno me pide que actives la versión completa. Se hace en Ajustes de Nonno, con el PIN.»), y la persona toca Enviar (regla 10). Sin familiar emparejado, el botón abre la app de mensajes sin número.
- **Asistente (plan 005) y primera vez en Ajustes:** «Prueba gratis hasta el {fecha}». Explica en una frase qué pasa al vencer y ofrece «Agregar a mi calendario», que abre el calendario del teléfono del familiar con la fecha (intent de calendario, sin permiso).
- **Ajustes → arriba de todo:** el estado de la prueba con la fecha y «Comprar Nonno» (la compra de Play). Vencida, cada ajuste bloqueado muestra «Para cambiar esto, compra Nonno», y las acciones que deshacen algo siguen libres.
- **Teléfono del familiar** (modo familiar emparejado): guarda la fecha al emparejar y le recuerda 3 días y 1 día antes, con notificaciones en **su** teléfono.
- **Acerca de Nonno:** «Comprado» o «Prueba hasta el…», y «Restaurar la compra».
- **Banda:** `BannerSlot` nuevo con la prioridad más baja de los avisos reales, por encima de la tarjeta de la semana (`docs/FEATURES.md`).

## Pasos

1. **Versión de pago puente**, todavía de pago: marca en el teléfono «comprado» (todas las instalaciones de ese momento son de pago). Se publica y se deja correr antes de pasar a gratis.
2. **Comprobar el permiso de Internet** antes de seguir. Hay reportes de que la librería de pagos de Play, desde la v6, agrega `INTERNET` y `ACCESS_NETWORK_STATE`, y de que se pueden quitar del manifiesto (`tools:node="remove"`) sin romper la compra. Comprobarlo en un teléfono real con una compra de prueba. **Si la compra no funciona sin Internet, se para y se decide con JC**, porque toca la regla 10 y `SCOPE.md`.
3. **Compra única** en Play Console (producto único, precio base US$2,35), con la librería de pagos solo en el sabor `play`. Verificar la compra en el teléfono con la firma de Play, sin servidor.
4. **Estado de la prueba** en un store (`TrialStore`): fecha de inicio, comprado o no, cuándo se mostró la banda. Puro y probado (lógica delicada): días restantes, vencida, frecuencia de la banda, cambio de hora, reloj del teléfono atrasado o adelantado. **Ante la duda, el teléfono queda como comprado** (falla abierta, reglas 3 y 6).
5. **Bloqueo de ajustes:** cada fila del catálogo (plan 018) declara si cambiarla necesita la compra o si deshace algo. Una prueba verifica que ninguna acción que deshace queda bloqueada.
6. **Banda, asistente, Ajustes y Acerca de**, como arriba, con el diseño en el kit antes del código.
7. **Teléfono del familiar:** la fecha al emparejar y sus recordatorios.
8. **Pasar la ficha a gratis** en Play Console **(JC)**. Es irreversible: una app gratis no vuelve a ser de pago sin otra ficha. Actualizar la ficha («Prueba gratis de 7 días»), el aviso de compras dentro de la app, «Seguridad de los datos», `PRIVACY.md`, `TERMS.md` y las páginas de cocuylabs.xyz.
9. **Quien ya compró:** queda como comprado por el paso 1. A quien reinstale, se le da un código de promoción de Play Console.
10. **Docs:** `SCOPE.md` (Distribución y precio), `CLAUDE.md` (sabores), `docs/FEATURES.md`, `docs/INTEGRATION.md` (prioridad de la banda), `store-listing/`, entrada en `DECISIONS.md`.

## Estado del trabajo (2026-12-24)

**Hecho:**
- **Paso 1, versión puente 0.6.0** (`versionCode` 6): `TrialStore` guarda la fecha de la primera apertura y, mientras `BuildConfig.PAID_UPFRONT` es `true` (hoy, en los dos sabores), marca el teléfono como comprado. Quien instale cualquier versión de pago desde 0.6.0 queda comprado para siempre. No cambia nada visible.
- **Paso 4:** `TrialRules`, pura y probada (`TrialRulesTest`): días que quedan, cuándo se bloquea cambiar ajustes, la frecuencia de la banda (diaria desde 3 días antes hasta 2 semanas después, después semanal), el reloj atrasado o adelantado. Ante la duda, comprado: sin fecha, con el reloj antes del inicio o con un valor corrupto, nada se bloquea.
- **Paso 5:** cada función del catálogo declara `AfterTrial` (`LOCKED`, `MIXED` o `FREE`), y `FeatureCatalogTest` comprueba que nada que deshace algo (volver a aceptar un número, quitar una app, desemparejar, quitar la foto, cambiar el PIN) queda bloqueado. `docs/FEATURES.md` lo muestra.
- `BannerSlot.TRIAL` ya tiene su lugar (7), por encima de la tarjeta de la semana.

**Bloqueado, espera a JC:**
- **Paso 2:** la librería de pagos de Play podría agregar `INTERNET` y `ACCESS_NETWORK_STATE`. Para saber si la compra funciona quitándolos hay que probar en un teléfono real con una compra de prueba. Toca la regla 10 y `SCOPE.md`, así que no se agregó la librería.
- **Pasos 3 y 8:** el producto único en Play Console y pasar la ficha a gratis, que es irreversible. Son de JC.
- **Pasos 6 y 7** (la banda, el estado en Ajustes y Acerca de, el bloqueo en pantalla, los recordatorios en el teléfono del familiar) esperan a que se resuelva el paso 2: sin compra posible, no hay que mostrar «Comprar Nonno».
- Para pasar a gratis: `PAID_UPFRONT` a `false` en `play`, solo en la versión que sale junto con la ficha gratis.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 1, 3, 4 | La persona se queda sin teléfono por falta de pago | D3: lo que protege nunca se apaga; ante la duda, comprado |
| 8 | No poder deshacer un error porque venció la prueba | Lo que deshace queda libre, con su prueba |
| 9 | La persona compra, o la engañan para comprar | La compra solo en Ajustes, con PIN; la banda dice que Nonno nunca le pide pagar |
| 10 | La librería de pagos agrega el permiso de Internet | Paso 2: se comprueba y, si no se puede quitar, se para |
| 11 | La banda parece un anuncio que asusta | D5 y D6: banda tranquila, sin pedir plata, con la lección dentro |
| 13 | Quien ya pagó pierde lo comprado | Paso 1 y códigos de promoción |

## Verificación

- Pruebas (incluidas `TrialStore` y la de acciones que deshacen), lint y los release de los dos sabores.
- En emulador, adelantando el reloj: día 1, día 5 (aparece la banda), día 8 (vencida: ajustes bloqueados, inicio igual), 3 semanas (banda semanal). Comprar y restaurar con una cuenta de prueba de licencias.
- Comprobar que `foss` no tiene librería de pagos, banda ni bloqueo.
- Lista de `docs/INTEGRATION.md` §4.
- Con los papás de JC: ¿la banda los asusta o la entienden?

## Abierto

- Si la tarjeta de la semana y la banda de la prueba pueden coincidir. Propuesta: no; la de la prueba gana y la tarjeta espera.
- El texto exacto de la banda en los tres idiomas, con la voz de Nonno (`docs/VOICE.md`).

## Respuestas de JC (2026-12-25)

- **Paso 2 sin decidir:** JC evalúa quedarse de pago upfront y cerrar el plan con la versión puente. **La decisión se itera después en una sesión BMAD (party mode)** (JC, 2026-12-25). No se agrega la librería de pagos hasta entonces.

## Decisión de JC (2026-12-28)

Se decidió en la sesión de party mode. La entrada completa está en `docs/DECISIONS.md` (2026-12-28).

- **Nonno sigue de pago por adelantado.** El plan queda en pausa. Los pasos 1, 4 y 5 se quedan en el código, y no se agrega la librería de pagos.
- **Disparador:** el plan se retoma si al 31 de marzo de 2027 hay menos de unas 30 instalaciones activas, o en la revisión del 30 de junio de 2027. También cuentan las reseñas que digan que no sabían si les iba a servir. El punto de partida es de 0 instalaciones y 0 ventas.
- **Si se retoma,** se empieza por el paso 2 y se siguen las decisiones D1 a D8 de este plan.
- **Julio de 2027 (JC, 2026-12-28):** comprobar el paso 2 en una rama aparte, sin tocar `main`. Se agrega la librería de pagos, se quita `INTERNET` con `tools:node="remove"` y se hace una compra de prueba en un teléfono real. Así, si la prueba gratis se activa, no se traba en el paso 2.
