# Mapa del espacio de Nonno

Cada función configurable, dónde vive en el inicio y en Ajustes, y su valor por defecto. Es el mapa que garantiza que una función no pisa el espacio de otra (`INTEGRATION.md` §1, regla 15).

**Hoy está escrito a mano** (2026-12-24), con lo que existe y lo que proponen los planes. **Desde el plan 018 lo genera la prueba del catálogo** (`FeatureCatalogTest`) y el CI falla si no coincide con el código. Cuando eso pase, este párrafo se reemplaza por «Generado; no editar a mano».

## La banda del inicio

Una sola a la vez. Gana la de número menor.

| Prioridad | Aviso | Plan | Valor por defecto |
| --- | --- | --- | --- |
| 1 | Sin señal o modo avión | 004 | Encendido |
| 2 | El teléfono en silencio | 004 | Encendido |
| 3 | Un medicamento que toca ahora | 010 | Sin recordatorios hasta que el familiar agregue uno |
| 4 | Batería baja | 004 | Encendido |
| 5 | Entrega abierta | Existe | Al abrirla |
| 5 | «¿Le avisas a tu familia que estás bien?» | 015 | Apagado |
| 6 | «Tu familiar tiene que activar Nonno» (prueba vencida o por vencer; se descarta y avisa al familiar) | 020 | Solo en `play`, los últimos 3 días de la prueba y después |
| 7 | Tarjeta de la semana | 006 | Encendido (propuesta) |

La entrega y «estoy bien» comparten la prioridad 5: no coinciden, porque «estoy bien» se va solo a las 2 horas (plan 015). Si el catálogo los encuentra juntos, el plan 018 los separa.

## Botones del inicio

El familiar los agrega, ordena y oculta en «Botones del inicio». Ninguno aparece solo en el inicio de alguien que actualiza.

| Botón | Plan | En el inicio al instalar |
| --- | --- | --- |
| Teléfono, Mensajes, Cámara, Fotos | Existe | Sí |
| Familia, SOS, Entrega, Espacio, Ayuda | Existe | Sí (Entrega, Espacio y Ayuda en filas tranquilas) |
| Apps permitidas | Existe | Cuando el familiar las permite |
| Favoritos | 002 | No, lo agrega el familiar |
| ¿Esto es una estafa? | 006 | No, lo agrega el familiar (siempre está en Ayuda) |
| Lupa, Linterna | 011 | No, los agrega el familiar |

## Reloj

| Qué | Plan | Valor por defecto |
| --- | --- | --- |
| Hora y fecha | Existe | Siempre |
| «por la mañana», «por la tarde»… | 011 | Encendido en el Básico (propuesta) |
| La foto de la familia junto al reloj (F3) | 021 | La manera por defecto cuando hay foto |

## Ajustes, por página

| Página | Función | Plan | Control | Valor por defecto |
| --- | --- | --- | --- | --- |
| Inicio y apariencia | Modo del inicio | Existe | Básico o Clásico | Básico |
| Inicio y apariencia | Bloquear íconos del Clásico | Existe | Interruptor | Encendido |
| Inicio y apariencia | Pantallas y fijas del Clásico | Existe | Opciones | — |
| Inicio y apariencia | Botones del inicio | Existe | Lista | El orden de fábrica |
| Inicio y apariencia | Tamaño del texto | Existe | Opciones | — |
| Inicio y apariencia | Tema | Existe | Sistema, Claro u Oscuro | Sistema |
| Inicio y apariencia | Color | 019 | Petróleo, Marino, Índigo, Ciruela, Cacao o Grafito | Petróleo |
| Inicio y apariencia | Foto de la familia | Existe; 021 suma las maneras | Elegir, ordenar o quitar las fotos (una o un carrusel); de fondo, en su marco o junto al reloj; en el marco y junto al reloj, un toque la abre en grande con Volver, y con más de una, «Anterior» y «Siguiente» | Sin foto; con foto, junto al reloj (quien ya tiene foto de fondo, de fondo) |
| Inicio y apariencia | Cambiar la foto (con más de una) | 021 | Cada hora, cada día o al encender la pantalla | Cada día (propuesta) |
| Inicio y apariencia | Ponerla también en la pantalla de bloqueo | 021 | Interruptor | Apagado |
| Inicio y apariencia | Decir el momento del día | 011 | Interruptor | Encendido en el Básico (propuesta) |
| Inicio y apariencia | Leer en voz alta | 009 | No, con «Escuchar» o solo | No |
| Inicio y apariencia | Ignorar toques repetidos | 012 | No, medio segundo o un segundo | No |
| Llamadas | Silenciar llamadas con señales de riesgo | Existe | Interruptor | Apagado |
| Llamadas | Números silenciados y rechazados | 001 | Lista | Vacía |
| Llamadas | Siempre suena | Existe | Lista | Vacía |
| Llamadas | Favoritos | 002 | Lista | Vacía |
| Llamadas | Palabra secreta | 014 | Texto | Sin palabra |
| Llamadas | Usar la lista de números con reportes | 013 | Interruptor | Encendido |
| Llamadas | App de teléfono de Nonno | 003 | Interruptor | Apagado (propuesta) |
| Llamadas | Decir quién llama | 009 | Interruptor | Apagado |
| Llamadas | Preguntar al colgar con un desconocido | 008 | Interruptor | Encendido con la app de teléfono |
| Llamadas | Ventana «espero una entrega» | Existe | Opciones | Desde el inicio |
| Apps | Apps permitidas y apps nuevas | Existe | Lista | Las de fábrica |
| Apps | Apps de cuidado | Existe | Lista | Play, Facebook, navegador, Archivos, Ajustes |
| Apps | Apps del banco | 008 | Lista | Vacía |
| Apps | Pausa al abrir el banco durante una llamada | 008 | Interruptor | Encendido si hay una app del banco marcada |
| Seguridad del teléfono | Lista de protección | Existe | Lista | — |
| Seguridad del teléfono | Acceso especial | Existe | Lista | — |
| Seguridad del teléfono | Revisar mensajes compartidos | 007 | Interruptor | Encendido |
| Seguridad del teléfono | Tarjeta de la semana | 006 | Interruptor | Encendido (propuesta) |
| Familia y PIN | Emparejamiento | Existe | Pasos | Sin familiar |
| Familia y PIN | Aviso diario «estoy bien» | 015 | Interruptor y hora | Apagado |
| Familia y PIN | Resumen semanal | 015 | Interruptor | Apagado |
| Familia y PIN | Recibir cambios del familiar | 016 | Interruptor | Encendido con un familiar emparejado |
| Este teléfono | Avisos del teléfono en el inicio | 004 | Tres interruptores | Encendidos |
| Este teléfono | Medicamentos | 010 | Lista | Vacía |
| Este teléfono | Respaldo | 017 | Guardar o restaurar | — |
| Acerca de Nonno | Volver a configurar paso a paso | 005 | Acción | — |

«—» es una pantalla de acciones o de lista sin un valor que se encienda. Los ajustes de la entrega viven hoy dentro de la página «Llamadas» (`OptionsScreen.kt`).
