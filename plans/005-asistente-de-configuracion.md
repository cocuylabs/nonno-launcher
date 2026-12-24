# Plan 005 — Asistente de la primera configuración

**Estado: POR HACER.** Va tercero, después del 004 (`docs/ROADMAP.md`). Junta las ideas 18 (asistente) y 22 (información de emergencia de Android) del 2026-12-24.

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

## Abierto

- Si el asistente arranca solo la primera vez que se abre Nonno, o solo desde Ayuda. Propuesta: desde Ayuda, porque la persona mayor no debe ver una pantalla de configuración al tocar el inicio.
