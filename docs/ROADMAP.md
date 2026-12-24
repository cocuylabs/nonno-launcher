# Roadmap de Nonno

Reescrito el 2026-12-24. Reemplaza la tabla de `PLAN.md` §13 (del 3 de diciembre), que se queda como historia. Lo que está publicado hoy está en [`STATUS.md`](STATUS.md). Cada etapa tiene un criterio de cierre; se cierra cuando se cumple, no en una fecha. Toda etapa nueva pasa antes por [`SCOPE.md`](SCOPE.md).

Las etapas grandes tienen su plan en [`plans/`](../plans/README.md).

## Hecho

| Etapa | Salió en |
| --- | --- |
| Fundamentos: nombre, licencia, repo público, marca, DCO | 2026-12-03 |
| Launcher base: rol HOME, inicio Básico, PIN con hash y código de recuperación, ícono, tipografía y paleta | 0.1.0 |
| Anti-estafa y familiar local: aviso de llamadas sin rechazar, ventana de entrega, emparejamiento, cuarentena, espacio real, ficha en tres idiomas | 0.1.0 |
| Ajustes del familiar: apps permitidas, botones del inicio, modo Clásico, foto de fondo, tema, números silenciados con duración, estado del teléfono, tokens de diseño | 0.1.0 y 0.2.0 |
| Seguridad: aviso de apps de control remoto, apps con acceso especial, lista de protección, estado del teléfono por mensaje | 0.2.0 |
| Ayuda sin PIN, «Necesito ayuda» llama con un toque, ajustes en páginas, términos de uso | 0.3.0 |

## Ahora: pulir el teléfono, en tres entregas

Decidido por JC el 2026-12-15. Estas tres entregas son el pulido de Nonno (`SCOPE.md` → Lo primero; JC, 2026-12-24): hacen útil lo que la persona mayor más usa, que es el teléfono. Cada una sale en su propia versión y se prueba con los papás de JC en sus teléfonos antes de empezar la siguiente. Lo que se trabe en esa prueba, también en lo que ya estaba publicado, entra en la versión siguiente.

| # | Entrega | Plan | Se cierra cuando |
| --- | --- | --- | --- |
| 1 | Rechazar números (el familiar elige silenciar o rechazar, número por número) | [001](../plans/001-rechazar-numeros.md) | Publicada en Play y probada por los papás de JC: una llamada real rechazada y una silenciada |
| 2 | Contactos favoritos en su propia pantalla | [002](../plans/002-contactos-favoritos.md) | Publicada y probada por los papás de JC: llaman a un favorito con el botón Teléfono oculto |
| 3 | App de teléfono de Nonno (`ROLE_DIALER`) | [003](../plans/003-app-de-telefono.md) | Publicada después de probarla en los teléfonos de los papás de JC, incluida la vuelta a la app de teléfono del sistema |

## Antes de cada entrega

No es una etapa: se repite en cada versión.

- Pasar las 14 reglas de [`CRITICAL.md`](CRITICAL.md) y anotar el resultado.
- Los pasos de [`PUBLISHING.md`](PUBLISHING.md).
- Después de publicarla, la prueba con los papás de JC: qué usaron, dónde se trabaron, qué no entendieron. Va a `DECISIONS.md` y a la versión siguiente.

## Después (v1.1, sin servidor)

Sin orden fijo. Cada una necesita su plan y pasar por `SCOPE.md` antes de empezar.

- Paquete de cambios firmado: el familiar manda un cambio por WhatsApp o SMS y la persona lo acepta con un toque (`DECISIONS.md`, 2026-12-03).
- Resumen semanal de llamadas, solo con conteos, enviado por la persona (`DECISIONS.md`, 2026-12-03).
- Respaldo y restauración de la configuración sin backend (`DECISIONS.md`, 2026-12-03).
- Palabra secreta familiar contra el «nieto en apuros».
- Lista de números sospechosos dentro de la app.
- Aviso diario «estoy bien».
- Rotación de fotos de fondo.
- Tolerancia al temblor y recordatorios de medicamentos.

## Nonno Pro (idea tentativa)

No es una etapa ni un plan: no se trabaja en él mientras Nonno no esté pulido (`SCOPE.md` → Lo primero). Lo que necesita un servidor no entra en Nonno (`SCOPE.md` → Lo que no se hace). Si algún día existe un Nonno Pro, estas son las ideas que esperan ahí: asistencia remota en vivo y configurar a distancia. Device Owner no necesita servidor, pero sigue fuera por las políticas de Play (`PLAN.md` §4).

## Lo que puede mover el orden

- **Los teléfonos de los papás:** el filtro de llamadas y la app de teléfono no se cierran sin probarlos en un Google Phone y un Samsung Phone reales.
- **Las políticas de Play:** la declaración de `READ_CALL_LOG` para el plan 003 puede pedir varias vueltas.
- **El rumbo:** el 2027-06-30 se revisa la dirección con la métrica de `SCOPE.md`.
