# Plan 016 — Cambios firmados a distancia

**Estado: LISTO PARA PUBLICAR** como 0.20.0 (`versionCode` 20), 2026-12-24. Falta lo de JC (ver «Resultado»). Va después del 015 (`docs/ROADMAP.md`). Es la idea 19 del 2026-12-24 (el «paquete de cambios firmado» de v1.1, `DECISIONS.md`, 2026-12-03).

## Por qué

JC vive en Chile y sus papás en EE. UU.: si un número quedó rechazado por error o hay que permitir una app, hoy solo se arregla estando juntos. Sin servidor, el familiar puede mandar un cambio por WhatsApp como un enlace firmado con el secreto del emparejamiento. La persona lo abre y lo acepta con un toque.

Pasa `SCOPE.md` por la regla 1 (JC lo pide para sus papás) y la 2.

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | Entra, con una UI integrada y fácil de configurar | JC, 2026-12-24 |
| D2 | **Firmado con el secreto del emparejamiento y con un contador** contra repeticiones, como el enlace de la entrega | `DECISIONS.md`, 2026-12-03 |
| D3 | **La persona acepta cada cambio** con un botón grande; nada se aplica solo | `DECISIONS.md`, 2026-12-03 |
| D4 | **Primera lista de cambios, todos reversibles** (regla 8): volver a aceptar un número, silenciar o rechazar un número, permitir u ocultar una app, agregar o quitar un favorito | Propuesta del plan |

## Cómo se integra

- **En el teléfono del familiar** (el modo familiar que ya arma enlaces de entrega): «Mandar un cambio» → elegir el cambio → «Enviar por WhatsApp» o «por mensaje».
- **En el teléfono de la persona:** el enlace abre una pantalla de Nonno: «Ana quiere: volver a aceptar el +1 555 123 4567.» con «Aceptar» (grande) y «No». Después, «Listo» y el cambio queda visible en su página de Ajustes.
- **Ajustes → Familia y PIN:** «Recibir cambios de Ana» (encendido si hay un familiar emparejado) y la lista de los últimos cambios recibidos.

## Cómo está hoy

- `delivery/DeliveryLinks.kt`: enlace `nonno://delivery` firmado con el secreto del emparejamiento; una firma mala o vencida nunca abre la ventana. `DeliveryLinkActivity` lo recibe.
- `family/PairingStore.kt`, `ApprovalCodes.kt`: el secreto compartido y los códigos derivados de él.

## Pasos

1. **Formato del enlace** (`nonno://change`): tipo de cambio, datos, contador, vencimiento y firma. Puro y probado como `DeliveryLinks` (lógica delicada: firma, repetición, vencimiento, datos corruptos).
2. **Contador** guardado en el teléfono de la persona; un enlace ya usado o más viejo no se acepta.
3. **Pantalla de aceptar** sobre `NonnoScreen`.
4. **Aplicar** cada cambio con el mismo código que usan sus pantallas de Ajustes, sin un camino aparte.
5. **Lado del familiar** en el modo familiar.
6. **Diseño en el kit** antes del código.
7. **Textos** en en, es y pt-BR.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 9 | Un estafador manda un «cambio» | Sin el secreto del emparejamiento la firma no vale; la pantalla dice de quién viene |
| 8 | Un cambio que no se puede deshacer | D4: solo cambios reversibles |
| 1 | Aceptar sin entender | Una frase por cambio, con el número o la app a la vista |

## Verificación

- Pruebas, lint y los release de los dos sabores.
- Dos emuladores emparejados: mandar cada tipo de cambio, repetir un enlace, un enlace vencido, uno alterado.
- Lista de `INTEGRATION.md` §4.
- JC desde Chile con sus papás en EE. UU.

## Resultado (0.20.0, 2026-12-24)

**Hecho:**
- `remote/ChangeLinks.kt`, puro y probado (`ChangeLinksTest`): `nonno://change` con tipo, valor, nombre, contador, vencimiento y firma HMAC-SHA256 con el secreto del emparejamiento. Cada campo va codificado antes de firmar, así ningún valor puede correr a los demás. Se rechaza: otro secreto, cualquier campo alterado, un enlace ya usado o más viejo que el último aceptado, uno vencido (dura una semana), uno «del futuro», y datos rotos (un número que no es E.164, un paquete mal escrito, un favorito sin nombre).
- **El contador es la hora en que el familiar armó el enlace:** el teléfono de la persona guarda el último aceptado y no acepta uno igual o anterior. No hace falta guardar nada en el teléfono del familiar.
- `ChangeLinkActivity`: «Tu familiar quiere: Agregar a Ana María (+1 650 555 0101) a Favoritos» con «Aceptar» y «No» (D3). Nada cambia antes de Aceptar. Aplica con las mismas llamadas que usan sus pantallas de Ajustes (paso 4).
- Primera lista (D4): volver a aceptar, silenciar o rechazar un número, agregar o quitar un favorito, permitir una app nueva. Ocultar una app no entró.
- Teléfono del familiar: Ajustes → Llamadas → «Mandar un cambio» (junto a «Mandar el enlace de entrega»).
- Teléfono de la persona: Ajustes → Familia → «Recibir cambios de tu familiar» (encendido) con los últimos 10 cambios aceptados.

**Comprobado en emulador** (con un secreto de prueba y el enlace firmado desde un script con el mismo HMAC): aceptar un favorito lo guarda; abrir el mismo enlace otra vez, o uno alterado, dice que no cambió nada.

**No hecho:** ocultar una app; el diseño en el kit; la prueba con dos teléfonos emparejados.

**Riesgo a comprobar en teléfono real:** WhatsApp no convierte `nonno://` en un enlace que se toca (pasa lo mismo con el enlace de la entrega). Si no se puede tocar, hará falta un enlace `https` que abra Nonno (App Links con una página en cocuylabs.xyz).

**Las 15 reglas:** 1 (una frase por cambio, con el número o la app a la vista); 6 (datos rotos se rechazan en la puerta); 8 (solo cambios que se deshacen en Ajustes); 9 (sin el secreto la firma no vale; la persona acepta cada uno); 10 (el enlace solo viaja si el familiar lo manda); 14 (tres idiomas).

**Le toca a JC:**
1. Probar con dos teléfonos emparejados, por WhatsApp: ¿el enlace se puede tocar?
2. El AAB de 0.20.0 y `changelogs/20.txt`.

## Abierto

- Si cambiar un ajuste (por ejemplo, el modo del inicio) entra en la primera lista. Propuesta: no; primero los cambios de la lista D4.

## Respuestas de JC (2026-12-25)

- **Enlaces en WhatsApp:** JC prueba un enlace `nonno://` en WhatsApp real **durante la ronda de pruebas en teléfonos reales**, junto con todo lo demás. Si no se puede tocar, se pasa a App Links (`https://cocuylabs.xyz/n/…`, con `assetlinks.json` en el sitio), también para el enlace de la entrega.
