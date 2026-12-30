# Mapa del espacio de Nonno

Cada función configurable, dónde vive en el inicio y en Ajustes, y su valor por defecto. Es el mapa que garantiza que una función no pisa el espacio de otra (`INTEGRATION.md` §1, regla 15).

## Lo que existe

Lo escribe `FeatureCatalogTest` desde el catálogo (`ui/features/FeatureCatalog.kt`), y el CI falla si no coincide con el código. Una función que cambia de lugar se ve en el diff.

<!-- Generado por FeatureCatalogTest: no editar a mano. -->

### El Dynamic Header

Una sola a la vez; gana la de número menor (`HeaderSlot`).

| Prioridad | Aviso | Función |
| --- | --- | --- |
| 1 | `NO_SIGNAL` | Aviso: modo avión |
| 2 | `PROTECTION_OFF` | Aviso: Nonno no puede avisar de las llamadas |
| 3 | `SILENT` | Aviso: el teléfono en silencio |
| 4 | `MEDICINE` | Medicamentos |
| 5 | `DANGER_APP` | Aviso: se instaló una app peligrosa |
| 6 | `RISKY_CALL` | Aviso: te llamó un número con señales de estafa |
| 7 | `LOW_BATTERY` | Aviso: batería baja |
| 8 | `SPECIAL_ACCESS` | Aviso: una app puede ver tu teléfono |
| 9 | `CHECK_IN` | Aviso diario «estoy bien» |
| 10 | `NO_INTERNET` | Aviso: sin internet |
| 11 | `STORAGE_FULL` | Aviso: el teléfono casi lleno |
| 12 | `TRIAL` | — (reservada por su plan) |
| 13 | `WEEKLY_CARD` | Tarjeta de la semana en el inicio |

### Ajustes, por página

| Página | Posición | Función | Control | En el inicio | Valor por defecto | Al vencer la prueba |
| --- | --- | --- | --- | --- | --- | --- |
| Inicio y apariencia | 10 | Modo del inicio | Básico, Clásico, con «Así se ve» | — | Básico |
| Inicio y apariencia | 20 | Bloquear íconos del Clásico | Interruptor, con «Así se ve» | — | Encendido |
| Inicio y apariencia | 22 | Aspecto limpio (solo el Clásico) | Interruptor, con «Así se ve» | — | Apagado |
| Inicio y apariencia | 30 | Columnas de las pantallas del Clásico | Pantalla o lista | — | Las columnas que caben |
| Inicio y apariencia | 40 | Fijas del Clásico | Pantalla o lista | — | Una línea de 4 |
| Inicio y apariencia | 50 | Botones del inicio | Pantalla o lista | Botón `phone`, Botón `messages`, Botón `camera`, Botón `photos`, Botón `family`, Fila tranquila `help` | El orden de fábrica |
| Inicio y apariencia | 60 | Tamaño del texto | Normal, Grande, Más grande, El más grande, con «Así se ve» | — | Normal |
| Inicio y apariencia | 70 | Tema | Tema del teléfono, Claro, Oscuro, con «Así se ve» | — | Tema del teléfono |
| Inicio y apariencia | 80 | Color | Petróleo, Marino, Índigo, Ciruela, Cacao, Grafito, con «Así se ve» | — | Petróleo |
| Inicio y apariencia | 90 | Foto de la familia | Pantalla o lista | — | Sin foto |
| Inicio y apariencia | 92 | Dónde va la foto | De fondo, Arriba, en su marco, Junto al reloj, con «Así se ve» | Reloj | Junto al reloj (quien ya tenía foto de fondo, de fondo) |
| Inicio y apariencia | 94 | Ponerla también en la pantalla de bloqueo | Interruptor, con «Así se ve» | — | Apagado |
| Inicio y apariencia | 95 | Decir el momento del día | Interruptor, con «Así se ve» | Reloj | Apagado |
| Inicio y apariencia | 96 | Leer en voz alta | No, Solo con el botón Escuchar, Leer los avisos solos, con «Así se ve» | — | No |
| Inicio y apariencia | 97 | Ignorar toques repetidos | No, Medio segundo, Un segundo, con «Así se ve» | — | No |
| Llamadas | 5 | Nonno como app de teléfono | Pantalla o lista | — | Apagado (la activa el familiar; Android pregunta) |
| Llamadas | 10 | Silenciar llamadas con señales de riesgo | Interruptor, con «Así se ve» | — | Apagado |
| Llamadas | 12 | Números reportados en EE. UU. | Interruptor, con «Así se ve» | — | Encendido, solo en un teléfono de EE. UU. (no aparece en otro país) |
| Llamadas | 15 | Aviso: te llamó un número con señales de estafa | Interruptor, con «Así se ve» | Dynamic Header `RISKY_CALL` | Encendido |
| Llamadas | 20 | Números silenciados y rechazados | Pantalla o lista | — | Vacía |
| Llamadas | 30 | Siempre suenan | Pantalla o lista | — | Vacía |
| Llamadas | 40 | Llamadas silenciadas y rechazadas | Pantalla o lista | — | — |
| Apps | 5 | Instalar una app | Pantalla o lista | — | Abre Google Play; lo que se instala espera al familiar con el PIN |
| Apps | 7 | Apps recomendadas | Pantalla o lista | — | Una lista corta con su porqué; Nonno no está afiliado |
| Apps | 10 | Apps nuevas | Pantalla o lista | — | Fuera del inicio hasta que el familiar la permite |
| Apps | 15 | Aviso: se instaló una app peligrosa | Interruptor, con «Así se ve» | Dynamic Header `DANGER_APP` | Encendido |
| Apps | 20 | Apps permitidas | Pantalla o lista | — | Las de fábrica |
| Apps | 30 | Apps de cuidado | Pantalla o lista | — | Play, Facebook, navegador, Archivos, Ajustes |
| Seguridad del teléfono | 10 | Acceso especial y lista de protección | Pantalla o lista | — | — |
| Seguridad del teléfono | 15 | Aviso: una app puede ver tu teléfono | Interruptor, con «Así se ve» | Dynamic Header `SPECIAL_ACCESS` | Encendido |
| Seguridad del teléfono | 20 | Apps de orígenes desconocidos | Pantalla o lista | — | El ajuste del teléfono |
| Seguridad del teléfono | 42 | Revisar mensajes compartidos | Interruptor, con «Así se ve» | — | Encendido |
| Herramientas | 10 | Botón «Necesito ayuda» | Interruptor, con «Así se ve» | Botón `sos` | En el inicio |
| Herramientas | 20 | Ventana «espero una entrega» | Cualquiera la abre, Pedir el PIN, Apagada, con «Así se ve» | Fila tranquila `delivery` | Desde el inicio; el botón empieza oculto (quien actualiza lo conserva) |
| Herramientas | 30 | Botón «Espacio del teléfono» | Interruptor, con «Así se ve» | Fila tranquila `storage` | Oculto (quien actualiza lo conserva) |
| Herramientas | 40 | Favoritos | Pantalla o lista | Botón `favorites` | Vacía; el botón empieza oculto |
| Herramientas | 50 | ¿Esto es una estafa? | Pantalla o lista | Botón `scam_check` | Siempre en Ayuda; el botón empieza oculto |
| Herramientas | 60 | Botón Linterna | Interruptor, con «Así se ve» | Botón `torch` | Oculto |
| Herramientas | 65 | Botón Lupa | Interruptor, con «Así se ve» | Botón `magnifier` | Oculto |
| Herramientas | 66 | Página Hoy (en el Clásico, la primera página; en el Básico, un botón) | Interruptor, con «Así se ve» | Botón `today` | Oculta |
| Herramientas | 67 | Botón Noticias | Interruptor, con «Así se ve» | Botón `news` | Oculto |
| Herramientas | 70 | Medicamentos | Pantalla o lista | Dynamic Header `MEDICINE` | Sin recordatorios |
| Herramientas | 80 | Aviso diario «estoy bien» | No, A las 9, A las 12, A las 18, A las 20, con «Así se ve» | Dynamic Header `CHECK_IN` | No |
| Herramientas | 90 | Resumen semanal | Interruptor, con «Así se ve» | — | Apagado; usa el lugar del aviso diario |
| Herramientas | 100 | Palabra secreta | Pantalla o lista | — | Sin palabra |
| Herramientas | 110 | Tarjeta de la semana en el inicio | Interruptor, con «Así se ve» | Dynamic Header `WEEKLY_CARD` | Apagado |
| Herramientas | 120 | Recibir cambios de tu familiar | Interruptor, con «Así se ve» | — | Encendido |
| Herramientas | 130 | Respaldo | Pantalla o lista | — | Sin respaldo |
| Familia y PIN | 10 | Emparejamiento | Pantalla o lista | — | Sin familiar |
| Familia y PIN | 20 | Cambiar el PIN | Pantalla o lista | — | Sin PIN de fábrica |
| Este teléfono | 0 | Aviso: Nonno no puede avisar de las llamadas | Interruptor, con «Así se ve» | Dynamic Header `PROTECTION_OFF` | Encendido |
| Este teléfono | 1 | Aviso: el teléfono en silencio | Interruptor, con «Así se ve» | Dynamic Header `SILENT` | Encendido |
| Este teléfono | 2 | Aviso: modo avión | Interruptor, con «Así se ve» | Dynamic Header `NO_SIGNAL` | Encendido |
| Este teléfono | 3 | Aviso: batería baja | Interruptor, con «Así se ve» | Dynamic Header `LOW_BATTERY` | Encendido |
| Este teléfono | 4 | Aviso: sin internet | Interruptor, con «Así se ve» | Dynamic Header `NO_INTERNET` | Encendido |
| Este teléfono | 5 | Aviso: el teléfono casi lleno | Interruptor, con «Así se ve» | Dynamic Header `STORAGE_FULL` | Encendido |
| Este teléfono | 10 | Permisos | Pantalla o lista | — | — |
| Este teléfono | 20 | Apps predeterminadas | Pantalla o lista | — | — |
| Acerca de Nonno | 10 | Versión, términos y privacidad | Pantalla o lista | — | — |

<!-- Fin de lo generado. -->

## Lo que proponen los planes

Escrito a mano. Cuando un plan sale, su función entra al catálogo y deja esta lista.

### El Dynamic Header

Un aviso a la vez. Gana el de número menor; el número es el de `HeaderSlot`.

| Prioridad | Aviso | Plan | Valor por defecto |
| --- | --- | --- | --- |
| 7 | «Tu familiar tiene que activar Nonno» (prueba vencida o por vencer; se descarta y avisa al familiar) | 020 | Solo en `play`, los últimos 3 días de la prueba y después |

### Ajustes, por página

| Página | Función | Plan | Control | Valor por defecto |
| --- | --- | --- | --- | --- |
| Llamadas | Usar la lista de números con reportes | 013 | Interruptor | Encendido |
| Llamadas | Decir quién llama | 009 | Interruptor | Apagado |
| Llamadas | Preguntar al colgar con un desconocido | 008 | Interruptor | Encendido con la app de teléfono |
| Apps | Apps del banco | 008 | Lista | Vacía |
| Apps | Pausa al abrir el banco durante una llamada | 008 | Interruptor | Encendido si hay una app del banco marcada |

«—» es una pantalla de acciones o de lista sin un valor que se encienda.
