# Planes de Nonno

Un archivo por entrega grande: `NNN-nombre.md`, numerado en el orden en que se decidió. Cada plan dice su estado arriba, por qué se hace, lo que ya está decidido, cómo está el código hoy, los pasos, las reglas de [`CRITICAL.md`](../docs/CRITICAL.md) que podría romper y cómo se comprueba que quedó hecho.

Un plan se escribe cuando JC decide la entrega, y tiene que pasar antes por [`docs/SCOPE.md`](../docs/SCOPE.md). Las decisiones que tome JC en el camino van al plan **y** a `docs/DECISIONS.md`. Cuando la entrega sale en Play, el estado del plan pasa a HECHO con la versión y la fecha, y [`docs/STATUS.md`](../docs/STATUS.md) se reescribe.

## Índice

Orden fijado por JC el 2026-12-15: cada plan sale en su propia versión y se prueba antes de empezar el siguiente.

| Plan | Qué | Columna | Estado |
| --- | --- | --- | --- |
| [001](001-rechazar-numeros.md) | Rechazar números: el familiar elige silenciar o rechazar, número por número, con una nota | Llamadas | POR HACER (siguiente) |
| [002](002-contactos-favoritos.md) | Contactos favoritos en su propia pantalla, que se llaman aunque Teléfono esté oculto | Llamadas | POR HACER (después de 001) |
| [003](003-app-de-telefono.md) | App de teléfono de Nonno (`ROLE_DIALER`): contestar sin deslizar, en llamada, teclado, favoritos, recientes | Llamadas | POR HACER (después de 002) |
