# Mapa del espacio de Nonno

Cada función configurable, dónde vive en el inicio y en Ajustes, y su valor por defecto. Es el mapa que garantiza que una función no pisa el espacio de otra (`INTEGRATION.md` §1, regla 15).

## Lo que existe

Lo escribe `FeatureCatalogTest` desde el catálogo (`ui/features/FeatureCatalog.kt`), y el CI falla si no coincide con el código. Una función que cambia de lugar se ve en el diff.

<!-- Generado por FeatureCatalogTest: no editar a mano. -->

### La banda del inicio

Una sola a la vez; gana la de número menor (`BannerSlot`).

| Prioridad | Aviso | Función |
| --- | --- | --- |
| 1 | `NO_SIGNAL` | Aviso: modo avión |
| 2 | `SILENT` | Aviso: el teléfono en silencio |
| 3 | `MEDICINE` | Medicamentos |
| 4 | `LOW_BATTERY` | Aviso: batería baja |
| 5 | `DELIVERY` | Ventana «espero una entrega» |
| 6 | `CHECK_IN` | Aviso diario «estoy bien» |
| 7 | `TRIAL` | — (reservada por su plan) |
| 8 | `WEEKLY_CARD` | Tarjeta de la semana en el inicio |

### Ajustes, por página

| Página | Posición | Función | Control | En el inicio | Valor por defecto | Al vencer la prueba |
| --- | --- | --- | --- | --- | --- | --- |
| Inicio y apariencia | 10 | Modo del inicio | Básico, Clásico, con «Así se ve» | — | Básico |
| Inicio y apariencia | 20 | Bloquear íconos del Clásico | Interruptor, con «Así se ve» | — | Encendido |
| Inicio y apariencia | 30 | Columnas de las pantallas del Clásico | Pantalla o lista | — | Las columnas que caben |
| Inicio y apariencia | 40 | Fijas del Clásico | Pantalla o lista | — | Una línea de 4 |
| Inicio y apariencia | 50 | Botones del inicio | Pantalla o lista | Botón `phone`, Botón `messages`, Botón `camera`, Botón `photos`, Botón `family`, Botón `sos`, Fila tranquila `storage`, Fila tranquila `help` | El orden de fábrica |
| Inicio y apariencia | 60 | Tamaño del texto | Normal, Grande, Más grande, El más grande, con «Así se ve» | — | Normal |
| Inicio y apariencia | 70 | Tema | Tema del teléfono, Claro, Oscuro, con «Así se ve» | — | Tema del teléfono |
| Inicio y apariencia | 80 | Color | Petróleo, Marino, Índigo, Ciruela, Cacao, Grafito, con «Así se ve» | — | Petróleo |
| Inicio y apariencia | 90 | Foto de la familia | Pantalla o lista | — | Sin foto |
| Inicio y apariencia | 92 | Dónde va la foto | De fondo, Arriba, en su marco, Junto al reloj, con «Así se ve» | Reloj | Junto al reloj (quien ya tenía foto de fondo, de fondo) |
| Inicio y apariencia | 94 | Ponerla también en la pantalla de bloqueo | Interruptor, con «Así se ve» | — | Apagado |
| Inicio y apariencia | 95 | Decir el momento del día | Interruptor, con «Así se ve» | Reloj | Encendido |
| Inicio y apariencia | 96 | Leer en voz alta | No, Solo con el botón Escuchar, Leer los avisos solos, con «Así se ve» | — | No |
| Inicio y apariencia | 97 | Ignorar toques repetidos | No, Medio segundo, Un segundo, con «Así se ve» | — | No |
| Llamadas | 10 | Silenciar llamadas con señales de riesgo | Interruptor, con «Así se ve» | — | Apagado |
| Llamadas | 15 | Favoritos | Pantalla o lista | Botón `favorites` | Vacía; el botón empieza oculto |
| Llamadas | 17 | Palabra secreta | Pantalla o lista | — | Sin palabra |
| Llamadas | 20 | Números silenciados y rechazados | Pantalla o lista | — | Vacía |
| Llamadas | 30 | Siempre suenan | Pantalla o lista | — | Vacía |
| Llamadas | 40 | Llamadas silenciadas y rechazadas | Pantalla o lista | — | — |
| Llamadas | 50 | Ventana «espero una entrega» | Cualquiera la abre, Pedir el PIN, Apagada, con «Así se ve» | Fila tranquila `delivery`, Banda `DELIVERY` | Desde el inicio |
| Apps | 10 | Apps nuevas | Pantalla o lista | — | Fuera del inicio hasta que el familiar la permite |
| Apps | 20 | Apps permitidas | Pantalla o lista | — | Las de fábrica |
| Apps | 30 | Apps de cuidado | Pantalla o lista | — | Play, Facebook, navegador, Archivos, Ajustes |
| Seguridad del teléfono | 10 | Acceso especial y lista de protección | Pantalla o lista | — | — |
| Seguridad del teléfono | 20 | Apps de orígenes desconocidos | Pantalla o lista | — | El ajuste del teléfono |
| Seguridad del teléfono | 40 | ¿Esto es una estafa? | Pantalla o lista | Botón `scam_check` | Siempre en Ayuda; el botón empieza oculto |
| Seguridad del teléfono | 41 | Tarjeta de la semana en el inicio | Interruptor, con «Así se ve» | Banda `WEEKLY_CARD` | Encendido |
| Seguridad del teléfono | 42 | Revisar mensajes compartidos | Interruptor, con «Así se ve» | — | Encendido |
| Familia y PIN | 10 | Emparejamiento | Pantalla o lista | — | Sin familiar |
| Familia y PIN | 20 | Cambiar el PIN | Pantalla o lista | — | Sin PIN de fábrica |
| Familia y PIN | 30 | Aviso diario «estoy bien» | No, A las %1$s, A las %1$s, A las %1$s, A las %1$s, con «Así se ve» | Banda `CHECK_IN` | No |
| Familia y PIN | 31 | Resumen semanal | Interruptor, con «Así se ve» | — | Apagado; usa la banda del aviso diario |
| Familia y PIN | 32 | Recibir cambios de tu familiar | Interruptor, con «Así se ve» | — | Encendido |
| Este teléfono | 1 | Aviso: el teléfono en silencio | Interruptor, con «Así se ve» | Banda `SILENT` | Encendido |
| Este teléfono | 2 | Aviso: modo avión | Interruptor, con «Así se ve» | Banda `NO_SIGNAL` | Encendido |
| Este teléfono | 3 | Aviso: batería baja | Interruptor, con «Así se ve» | Banda `LOW_BATTERY` | Encendido |
| Este teléfono | 5 | Medicamentos | Pantalla o lista | Banda `MEDICINE` | Sin recordatorios |
| Este teléfono | 10 | Permisos | Pantalla o lista | — | — |
| Este teléfono | 20 | Apps predeterminadas | Pantalla o lista | — | — |
| Este teléfono | 90 | Respaldo | Pantalla o lista | — | Sin respaldo |
| Acerca de Nonno | 10 | Versión, términos y privacidad | Pantalla o lista | — | — |

<!-- Fin de lo generado. -->

## Lo que proponen los planes

Escrito a mano. Cuando un plan sale, su función entra al catálogo y deja esta lista.

### La banda del inicio

Una sola a la vez. Gana la de número menor; el número es el de `BannerSlot` (la entrega, que ya existe, es la 5).

| Prioridad | Aviso | Plan | Valor por defecto |
| --- | --- | --- | --- |
| 3 | Un medicamento que toca ahora | 010 | Sin recordatorios hasta que el familiar agregue uno |
| 6 | «¿Le avisas a tu familia que estás bien?» | 015 | Apagado |
| 7 | «Tu familiar tiene que activar Nonno» (prueba vencida o por vencer; se descarta y avisa al familiar) | 020 | Solo en `play`, los últimos 3 días de la prueba y después |
| 8 | Tarjeta de la semana | 006 | Encendido (propuesta) |

### Botones del inicio

El familiar los agrega, ordena y oculta en «Botones del inicio». Ninguno aparece solo en el inicio de alguien que actualiza.

| Botón | Plan | En el inicio al instalar |
| --- | --- | --- |
| Favoritos | 002 | No, lo agrega el familiar |
| ¿Esto es una estafa? | 006 | No, lo agrega el familiar (siempre está en Ayuda) |
| Lupa, Linterna | 011 | No, los agrega el familiar |

### Reloj

| Qué | Plan | Valor por defecto |
| --- | --- | --- |
| «por la mañana», «por la tarde»… | 011 | Encendido en el Básico (propuesta) |

### Ajustes, por página

| Página | Función | Plan | Control | Valor por defecto |
| --- | --- | --- | --- | --- |
| Inicio y apariencia | Color | 019 | Petróleo, Marino, Índigo, Ciruela, Cacao o Grafito | Petróleo |
| Inicio y apariencia | El carrusel de fotos | 021 | Elegir y ordenar varias fotos; «Anterior» y «Siguiente» en la foto en grande | Una sola foto |
| Inicio y apariencia | Cambiar la foto (con más de una) | 021 | Cada hora, cada día o al encender la pantalla | Cada día (propuesta) |
| Inicio y apariencia | Decir el momento del día | 011 | Interruptor | Encendido en el Básico (propuesta) |
| Inicio y apariencia | Leer en voz alta | 009 | No, con «Escuchar» o solo | No |
| Inicio y apariencia | Ignorar toques repetidos | 012 | No, medio segundo o un segundo | No |
| Llamadas | Números silenciados y rechazados | 001 | Lista | Vacía |
| Llamadas | Favoritos | 002 | Lista | Vacía |
| Llamadas | Palabra secreta | 014 | Texto | Sin palabra |
| Llamadas | Usar la lista de números con reportes | 013 | Interruptor | Encendido |
| Llamadas | App de teléfono de Nonno | 003 | Interruptor | Apagado (propuesta) |
| Llamadas | Decir quién llama | 009 | Interruptor | Apagado |
| Llamadas | Preguntar al colgar con un desconocido | 008 | Interruptor | Encendido con la app de teléfono |
| Apps | Apps del banco | 008 | Lista | Vacía |
| Apps | Pausa al abrir el banco durante una llamada | 008 | Interruptor | Encendido si hay una app del banco marcada |
| Seguridad del teléfono | Revisar mensajes compartidos | 007 | Interruptor | Encendido |
| Seguridad del teléfono | Tarjeta de la semana | 006 | Interruptor | Encendido (propuesta) |
| Familia y PIN | Aviso diario «estoy bien» | 015 | Interruptor y hora | Apagado |
| Familia y PIN | Resumen semanal | 015 | Interruptor | Apagado |
| Familia y PIN | Recibir cambios del familiar | 016 | Interruptor | Encendido con un familiar emparejado |
| Este teléfono | Medicamentos | 010 | Lista | Vacía |
| Este teléfono | Respaldo | 017 | Guardar o restaurar | — |
| Acerca de Nonno | Volver a configurar paso a paso | 005 | Acción | — |

«—» es una pantalla de acciones o de lista sin un valor que se encienda. Los ajustes de la entrega viven hoy dentro de la página «Llamadas» (`OptionsScreen.kt`).
