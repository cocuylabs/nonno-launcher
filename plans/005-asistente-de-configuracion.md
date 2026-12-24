# Plan 005 — Asistente de la primera configuración

**Estado: LISTO PARA PUBLICAR** como 0.10.0 (`versionCode` 10), 2026-12-24. Falta lo de JC (ver «Resultado»). Va tercero, después del 004 (`docs/ROADMAP.md`). Junta las ideas 18 (asistente) y 22 (información de emergencia de Android) del 2026-12-24.

## Por qué

Hoy el familiar tiene que descubrir solo qué configurar: el PIN, el inicio, el rol de llamadas, los permisos, el emparejamiento, las apps, la lista de protección. Si se salta algo, Nonno ayuda menos y nadie se entera. Un asistente paso a paso hace que la primera hora con el teléfono de sus papás deje todo bien puesto. Es el plan que más pule lo que ya existe.

Pasa `SCOPE.md` por la regla 1 (un familiar lo pide) y la 2.

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | Entra, con una UI integrada y fácil de configurar | JC, 2026-12-24 |
| D2 | **Nada se configura solo en el asistente:** cada paso abre o repite una fila que también está en su página de Ajustes (`INTEGRATION.md` §1) | Propuesta del plan |
| D3 | Cada paso se puede saltar, y el asistente se retoma donde quedó | Propuesta del plan |

## Cómo se integra

- **Entrada:** Ayuda → «Ajustes de Nonno», la primera vez (cuando todavía no hay PIN). Después, Ajustes → Acerca de Nonno → «Volver a configurar paso a paso».
- **Pantallas:** una por paso, con «Paso N de M», una acción principal fija abajo («Siguiente» o la acción del paso), «Saltar este paso» como secundario, Volver arriba (regla 2). Reutiliza las pantallas que ya existen siempre que se pueda (PIN, emparejar, botones del inicio).
- **Al final:** un resumen con lo hecho y lo saltado; lo saltado queda en «Para revisar».

## Pasos del asistente (propuesta)

1. Elegir el PIN y anotar el código de recuperación (ya existe).
2. Nonno como inicio (rol HOME).
3. Filtro de llamadas (rol de llamadas) y permisos de contactos, notificaciones y llamar, cada uno con una frase de para qué sirve.
4. Emparejar al familiar (ya existe).
5. Inicio: Básico o Clásico, y los botones.
6. Apps permitidas.
7. Favoritos (cuando exista el plan 002).
8. La lista de protección, con un punto nuevo: **la información de emergencia de Android** (contactos de emergencia y datos médicos que los paramédicos ven con el teléfono bloqueado).
9. Resumen.

## Cómo está hoy

- `help/PinScreen.kt`: el PIN se elige al abrir Ajustes por primera vez. `family/PairScreen.kt`: emparejamiento en 3 pasos. `home/HomeTilesScreen.kt`: botones del inicio. `apps/AllowedAppsScreen.kt`: apps permitidas.
- `family/ProtectionChecklist.kt`: `ChecklistItem` (spam de mensajes, operador, Play, Chrome, apps desconocidas, número, mapas, contestar). No tiene la información de emergencia.

## Pasos

1. **Estado del asistente** en un store propio: qué pasos se hicieron y cuáles se saltaron. Tolera valores corruptos (regla 6).
2. **Pantalla común de paso** (`SetupStep`) en `ui/`, con el progreso y las dos acciones, y en el kit.
3. **Cada paso** reutiliza la pantalla de su página o la abre con una vuelta al asistente.
4. **Información de emergencia:** un `ChecklistItem` nuevo que abre la pantalla del sistema. Verificar el intent por fabricante (Pixel, Samsung); si no abre, el punto explica dónde está en Ajustes de Android.
5. **Para revisar** suma los pasos saltados.
6. **Diseño en el kit** antes del código.
7. **Textos** en en, es y pt-BR.
8. **Pruebas** del store (pasos hechos, saltados, retomar, valores corruptos).

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 2 | Quedar atrapado en el asistente | Saltar y Volver en cada paso; salir guarda dónde quedó |
| 3 | El asistente insiste en ser el inicio | El paso del rol HOME se puede saltar |
| 9 | La persona abre el asistente | Después del primer paso, todo va detrás del PIN |
| 15 | Configuraciones que solo existen en el asistente | D2 |

## Verificación

- Pruebas, lint y los release de los dos sabores.
- En emulador, recién instalado: el asistente completo, saltando todo, y retomándolo después de cerrar Nonno.
- Lista de `INTEGRATION.md` §4.
- Con los papás de JC: JC lo recorre en su teléfono y anota dónde dudó.

## Resultado (0.10.0, 2026-12-24)

**Hecho:**
- `setup/SetupProgress.kt`: `SetupStep` (inicio, llamadas y permisos, emparejar, cómo se ve el inicio, apps, protección), `SetupProgress` (pura y probada: siguiente paso, hecho, saltado, volver a ofrecer lo saltado, lectura que descarta lo que no conoce) y `SetupStore`.
- `ui/SetupStepScreen.kt`: «Paso N de M», «Siguiente» fijo abajo, «Saltar este paso», Volver arriba.
- `setup/SetupScreen.kt`: cada paso abre lo que ya existe en Ajustes (D2): el rol de inicio, el rol de llamadas y los permisos de contactos y notificaciones, emparejar, el modo del inicio (la misma fila del catálogo) y los botones, las apps permitidas y la lista de protección. Al final, un resumen con lo hecho y lo saltado.
- **Entrada** (Abierto, resuelto con la propuesta): desde Ayuda, la primera vez que se elige el PIN; nunca al tocar el inicio. Después, Ajustes → Acerca de Nonno → «Volver a configurar paso a paso».
- Lo saltado queda en «Para revisar», y tocarlo vuelve a ofrecer los pasos saltados.
- La lista de protección suma «Información de emergencia» (abre la pantalla de Android, y si el fabricante no la tiene, Ajustes).
- Probado en emulador, recién instalado: PIN, código, paso 1 (ya era el inicio: «Listo»), saltar, siguiente, salir con Volver y verlo en «Para revisar».

**No hecho:** el paso de favoritos (llega con el plan 002); el diseño del asistente en el kit (pendiente de dibujar; la pantalla usa solo piezas que ya están en el kit).

**Las 15 reglas:** 2 (Volver y Saltar en cada paso); 3 (el rol de inicio se puede saltar); 9 (todo después del PIN); 6 (el estado corrupto vuelve al principio, prueba); 14 (tres idiomas); 15 (nada se configura solo en el asistente). El resto no cambia.

**Le toca a JC:**
1. Configurar un teléfono de cero con el asistente y anotar dónde dudó.
2. Probar «Información de emergencia» en el Pixel y en el Samsung.
3. El AAB de 0.10.0 y las notas de `changelogs/10.txt`.

## Abierto

- Si el asistente arranca solo la primera vez que se abre Nonno, o solo desde Ayuda. Propuesta: desde Ayuda, porque la persona mayor no debe ver una pantalla de configuración al tocar el inicio.
