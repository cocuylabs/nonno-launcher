# Alcance de Nonno

Una página. Toda función nueva, plan o recomendación de auditoría pasa por este archivo antes de construirse. Revisado: 2026-12-24 (JC).

Las reglas que ninguna función puede romper están en [`CRITICAL.md`](CRITICAL.md); este archivo dice **qué** se construye y qué no. Si chocan, gana `CRITICAL.md`.

## Qué es Nonno

**Un launcher Android para personas mayores en el que el familiar decide qué entra y Nonno avisa del resto.** Todo corre en el teléfono: sin servidor, sin permiso de Internet, sin analítica.

- **Lo usa la persona mayor.** Se diseña para ella: una acción por pantalla, texto grande, sin gestos ocultos.
- **Lo elige, lo paga y lo configura el familiar**, en persona y una vez, con el PIN. La ficha de Play le habla a él.
- **La promesa es el control, no un escudo:** «Tú decides qué entra. Nonno avisa.» Nonno no promete filtrar todo (`DECISIONS.md`, 2026-12-03, Posicionamiento; regla 11).

**Nonno es un regalo para el mundo** (JC, 2026-12-24). Por eso tiene el código abierto, se cobra una sola vez y no tiene servidores. Una vez que la familia lo compra, funciona sin que nadie mantenga nada: no hay cuentas, ni un servidor que se caiga o que haya que pagar cada mes, ni datos que custodiar. Si Cocuy Labs desaparece, Nonno sigue funcionando y cualquiera puede compilarlo.

## Lo que vendemos

**La experiencia, no una lista de funciones** (JC, 2026-12-24). Cada función se ve parte del mismo diseño, respeta su espacio en el inicio y el de las demás, y se enciende con un toque viendo un ejemplo de lo que hace. El contrato está en [`INTEGRATION.md`](INTEGRATION.md) y lo garantiza el código (plan 018).

## Lo primero

**Pulir Nonno y hacerlo de verdad útil para las personas mayores** (JC, 2026-12-24). Una función nueva vale menos que arreglar lo que ya existe y no le sirve a la persona que lo usa: un texto que no se entiende, un botón que no se encuentra, un aviso que asusta o un paso que la deja sin salida. La prueba es la persona mayor usándolo en su teléfono, no el emulador.

## Métrica principal

**Instalaciones activas** en Play Console (dispositivos con Nonno instalado). Mide si las familias lo mantienen, no solo si lo compran. JC, 2026-12-24.

Las acompañan: las ventas, el rating y las reseñas, y las desinstalaciones. No hay otra fuente, y no se crea: la regla 10 prohíbe la analítica, y ninguna función se mide agregando telemetría.

## A quién primero

**Hijos adultos en EE. UU. que configuran el teléfono de sus papás, en inglés y en español**, incluidas las familias latinas. Es el caso real (los papás de JC, con la app Teléfono de Google y la de Samsung) y es donde el precio en dólares rinde más. JC, 2026-12-24.

El foco decide dónde se prueba primero, qué ficha se pule primero (en-US y es-419), y qué estafas se cubren antes (`PLAN.md` §8). La ficha sigue en los 177 países y en los tres idiomas. Chile y Latinoamérica siguen (el scareware de Facebook, `PLAN.md` §5), pero no son el foco.

## Seguir o cambiar de rumbo

Se revisa el **30 de junio de 2027**: **unas 100 instalaciones activas y un rating de 4,0 o más**. Si no se cumple, el producto no está encontrando su lugar: antes de sumar funciones se revisan el precio, la ficha y el foco. Si hay tan pocas reseñas que el rating no dice nada, se anota así y se decide con las instalaciones. JC, 2026-12-24.

## Las cuatro columnas

Toda función se ubica en una sola. Si no cabe en ninguna, no se construye.

1. **Llamadas:** el aviso por niveles, la ventana «espero una entrega», los números silenciados o rechazados por el familiar, los contactos favoritos, la app de teléfono propia, la pregunta al colgar, la palabra secreta, la lista de números con reportes.
2. **Apps:** la cuarentena de apps nuevas, la lista de apps permitidas, el aviso antes de abrir apps de cuidado, el espacio real del teléfono, las apps con acceso especial, la lista de protección, «¿Esto es una estafa?», compartir un mensaje con Nonno.
3. **Accesibilidad:** el inicio Básico y el Clásico, el tamaño del texto, el tema, TalkBack, la foto de fondo, el estado del teléfono en el inicio, leer en voz alta, los medicamentos, el reloj, la lupa y la linterna, la tolerancia al temblor.
4. **Familiar:** el emparejamiento, Ayuda sin PIN, «Necesito ayuda», el SOS, los mensajes y el estado del teléfono, el asistente de configuración, «estoy bien», los cambios firmados, el respaldo.

## Núcleo y herramientas

JC, 2026-12-25 (plan 022). **El núcleo protege siempre y nace encendido:** el inicio, el aviso de llamadas, los números que el familiar silencia o rechaza, la cuarentena de apps, Ayuda, el familiar emparejado, el PIN y los avisos del teléfono. **Lo que resuelve un dolor puntual es una herramienta:** vive en Ajustes → Herramientas, nace apagada o con su botón oculto, y no entra al inicio de fábrica sin una entrada en `DECISIONS.md`. La ventana «espero una entrega» y el espacio real del teléfono son herramientas, no el centro de Nonno. «Necesito ayuda» es una herramienta que nace en el inicio y el familiar puede quitar.

## Distribución y precio

- **De pago por adelantado en Play, un cobro y listo** (JC, 2026-12-28): base US$2,35, un neto de unos US$2. Sin suscripción, anuncios ni compras dentro de la app. Lo que más importa son las instalaciones: a US$2, Nonno es un regalo.
- **La prueba gratis de 7 días (plan 020) está en pausa.** Se retoma si al 31 de marzo de 2027 hay menos de unas 30 instalaciones activas, o en la revisión del 30 de junio de 2027. Si se activa, lo que protege nunca se apaga por falta de pago, y a la persona nunca se le pide dinero.
- **`foss` tiene todas las funciones**, se compila gratis y no tiene prueba ni compra (`BuildConfig.DISTRIBUTION` distingue la tienda).
- Pasar de pago a gratis no tiene vuelta atrás: una app gratis no vuelve a ser de pago sin otra ficha con otro paquete.

## Lo que no se hace

No se construye, no se planifica ni se recomienda en una auditoría sin enmendar antes este archivo:

- **Servidor o permiso de Internet en Nonno.** Nonno nunca depende de un servidor. Lo que necesita uno (la asistencia remota en vivo, el control a distancia, cualquier backend) solo cabría en un posible **Nonno Pro**, aparte. Nonno Pro es una idea tentativa, no un plan, y no se trabaja en ella mientras Nonno no esté pulido (Lo primero): su forma (una app aparte o un plan dentro de esta), su precio y su licencia se deciden en una entrada propia de JC en `DECISIONS.md`, y no pueden quitarle nada a Nonno.
- **Analítica, telemetría o informes de fallos que salgan del teléfono** (regla 10).
- **Rechazar o silenciar por defecto** (regla 5). Rechazar o silenciar es siempre una decisión del familiar, número por número o con su opt-in explícito.
- **`AccessibilityService` y lectura de SMS** (políticas de Play). El registro de llamadas entra solo con la app de teléfono propia (plan 003), como app de teléfono predeterminada, con la declaración de Play y en una versión aparte, después de la primera de la app de teléfono (JC, 2026-12-25).
- **Bloqueo duro de instalaciones con Device Owner** (políticas de Play; `PLAN.md` §4).
- **«Limpiadores», «optimizar» u otras promesas falsas de memoria.** Nonno muestra el espacio real y abre Ajustes (regla 11).
- **Cubrir números ocultos** con `CallScreeningService`: no le llegan. La app de teléfono propia (plan 003) los ve y muestra una frase en la pantalla de llamada; no los puntúa ni los silencia.
- **Atrapar el teléfono:** nada impide cambiar de launcher desde Ajustes (regla 3).

## Reglas para el trabajo nuevo

Una función nueva tiene que cumplir al menos una de estas, y su plan lo dice:

1. **Un familiar la pediría por su nombre** para elegir Nonno o para no desinstalarlo.
2. **Le quita un riesgo real a la persona mayor**, con un caso concreto (una estafa vista, una llamada perdida, una app que se coló).
3. **Destraba lo que sigue en el [`ROADMAP.md`](ROADMAP.md).**

Además:

- **Dice qué regla de `CRITICAL.md` podría romper y cómo lo evita.**
- **Se siente parte de Nonno y se configura fácil** (regla 15): cumple [`INTEGRATION.md`](INTEGRATION.md), con su lugar en el inicio, su fila en Ajustes y su valor por defecto escritos en el plan.
- **Se mantiene sola.** Nonno lo lleva una persona, y una vez publicado no debe pedir mantenimiento. Una función que necesite un servidor, una cuenta, un costo mensual o una API de terceros no entra en Nonno; si vale la pena, se anota para Nonno Pro.
- **Una entrega por versión.** Cada entrega del roadmap sale en su propia versión y se prueba antes de seguir (`DECISIONS.md`, 2026-12-15).
- **No se cobra aparte.** Hay una sola compra, la de Nonno completo (plan 020). Ninguna función se vende por separado.

## Para quien audite o proponga planes

Revisa cada propuesta contra las columnas, lo que no se hace y las reglas de arriba. Si una propuesta choca con «Lo que no se hace», se rechaza con un enlace a este archivo y no entra a la cola. Enmendar este archivo es una decisión de JC, nunca algo que pase de paso dentro de un plan.
