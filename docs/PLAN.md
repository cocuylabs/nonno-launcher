# Plan de Nonno Launcher

Exportado el 3 de diciembre de 2026 (zona America/Santiago) desde la Page viva [Plan inicial: Nonno Launcher](https://cursor.com/canvas/store-c439a236-fc9a-4cc7-abfe-bf210778f430/0e7e91b6-e769-4836-ab9a-07fdee0331f9). Este archivo es la copia de trabajo para Cursor y Claude. Las decisiones firmes están en [`DECISIONS.md`](DECISIONS.md). Lo que sigue ahora está en [`NEXT.md`](NEXT.md).

El esqueleto Android ya existe en este repo (módulo único `:app`, Kotlin + Jetpack Compose). Algunas carpetas del esquema modular de más abajo todavía no están creadas; no las inventes si no hacen falta aún.

## Índice

1. [Resumen y recomendación](#1-resumen-y-recomendación)
2. [Nombre e identidad](#2-nombre-e-identidad)
3. [Competidores](#3-competidores)
4. [Funcionalidades (MVP frente a más adelante)](#4-funcionalidades-mvp-frente-a-más-adelante)
5. [Caso: anuncios de «se quedará sin memoria»](#5-caso-anuncios-de-se-quedará-sin-memoria)
6. [Lógica de llamadas](#6-lógica-de-llamadas)
7. [Identidad visual y tono](#7-identidad-visual-y-tono)
8. [Contexto para EE. UU.](#8-contexto-para-ee-uu)
9. [Arquitectura (sin servidor en el MVP)](#9-arquitectura-sin-servidor-en-el-mvp)
10. [Políticas de Google Play](#10-políticas-de-google-play)
11. [Licencia, distribución y precios](#11-licencia-distribución-y-precios)
12. [Privacidad y legal](#12-privacidad-y-legal)
13. [Roadmap](#13-roadmap)
14. [Preguntas abiertas](#14-preguntas-abiertas)
15. [Lo que no está verificado](#15-lo-que-no-está-verificado)
16. [Fuentes](#16-fuentes)

## 1. Resumen y recomendación

Nonno Launcher es un launcher Android de código abierto para personas mayores, de Cocuy Labs (JC Mujica). Focos: anti-estafas (sobre todo llamadas y scareware), anti-apps maliciosas, accesibilidad y ayuda de un familiar de confianza.

Recomendación de producto (ya adoptada):

- El MVP **no tiene backend**: todo corre en el teléfono.
- El familiar se empareja en persona con un código QR, aprueba con un PIN o un código, y recibe avisos y el SOS por WhatsApp o SMS (mensaje prellenado; la persona pulsa Enviar).
- La asistencia remota en vivo y cualquier servidor quedan para la **fase 2**.
- Licencia GPL-3.0-or-later, marca reservada (`TRADEMARK.md`), código gratis en GitHub y build oficial de pago solo en Google Play (objetivo: US$2 netos por venta).
- Las llamadas de desconocidos **nunca se rechazan por defecto**: perder una de medicinas o de un médico pesa más que dejar pasar spam.
- Los papás de JC viven en EE. UU. y usan la app Teléfono de Google y la de Samsung.

El hueco de mercado es más estrecho de lo que parecía al inicio: Easy Phone (Detective Studio) ya revisa mensajes, avisa «no digas este código» durante la llamada de un desconocido y alerta de apps de fuera de Play, y Digabu filtra llamadas con un panel familiar en servidor. En lo leído de sus fichas no se vio código abierto auditable, aprobación del familiar para cada app nueva ni un tratamiento del scareware de «almacenamiento» en español de Chile.

El caso de más peso en el MVP es el de los papás de JC: anuncios en Facebook que asustan con la memoria o el almacenamiento y empujan a instalar un «limpiador». Eso a menudo llega desde Play, no solo como un APK. Un launcher normal no puede interceptar el anuncio dentro de Facebook ni impedir que el sistema instale la app. Sí puede preparar el teléfono, detectar la app nueva, no mostrarla, pedir aprobación, ofrecer desinstalarla y mostrar el espacio real para que el anuncio pierda fuerza.

JC confirmó que hay ambos escenarios de llamadas: repartidores con número visible y llamadas que aparecen como privadas. El `CallScreeningService` **no recibe** las de número oculto, así que el aviso suave solo cubre números visibles que no están en contactos.

La Ley 21.719 entra en vigencia el 15 de octubre de 2027 (Ley 21.855, 23 de noviembre de 2026). Hoy rige la 19.628; conviene diseñar para la nueva desde ahora.

## 2. Nombre e identidad

| Campo | Valor |
| --- | --- |
| Nombre en Play | Nonno Launcher |
| Paquete | `xyz.cocuylabs.nonno` |
| Repo (nombre) | `nonno-launcher` |
| Eslogan | EN: «Nonno says no.» · ES: «Nonno dice que no.» · PT: «O Nonno diz não.» |
| Subtítulo opcional | EN: «You decide what comes in. Nonno warns.» · ES: «Tú decides qué entra. Nonno avisa.» · PT: «Você decide o que entra. O Nonno avisa.» El anterior («says no to scams») se suavizó el 2026-12-03: la ficha no promete frenar las estafas. |

El eslogan corto aprovecha que «nonno/nono» ya suena a «no, no» en los tres idiomas y describe la función anti-estafa sin condescendencia. El paquete va atado al dominio de Cocuy Labs, no al usuario de GitHub, para poder transferir el repo después sin cambiar el id.

«Nonno» es «abuelo» en italiano; «nono/a» es «abuelo/a» en Argentina, Chile, Perú, Uruguay y Venezuela.

**Golden Launcher** y **Senior Launcher** quedaron descartados (conflicto en Play / término genérico). **Nonno Bunker** queda solo como alternativa descartada y, si se quiere, como idea de eslogan o mascota (el búnker con lentes), no como marca en Play. Otros candidatos documentados y no elegidos: Okina, Bunkie, y varios más rechazados por marca, significado o disponibilidad (Kupuna, Opa, Nope, Fishy, Ojo, Fortín, Afi, Dede, Senex, Matusa, Atalaya, Bastion, Moat, Seguro).

### Disponibilidad de «Nonno Launcher» (verificado el 3 de diciembre de 2026, America/Santiago)

No se encontró en Google Play una ficha actual titulada «Nonno Launcher», ni repos o usuarios `nonnolauncher` / `nonno-launcher` en GitHub, ni «Nonno Launcher» en los datos abiertos de INAPI, y `nonnolauncher.com`, `.app`, `.org` y `.net` estaban libres por RDAP. El riesgo real es de confusión y de marca:

- «Nonno para famílias» sigue viva en Play (`com.nonno.nonnoapp`): app para cuidadores en Brasil, otro rubro, pero familias y mayores, en portugués.
- En sitios de terceros (APKPure, allbestapps.it) aparece un **«Nonno Launcher Tablet DEMO» de ButApps**, un launcher para mayores. **No se pudo confirmar una ficha actual en Google Play.** Hay que revisarlo antes de cerrar el nombre.
- En USPTO aparecen, en búsquedas web (no consulta oficial), marcas «NONNO» de restaurantes (clase 43) de World Wide Restaurants, Inc., registros 5291351 y 5481960. No se vio software en clases 9 o 42, pero **USPTO/TSDR y EUIPO/TMview no se consultaron de forma oficial.**

Cómo leer los chequeos: «ocupado» en dominios significa registrado, no necesariamente en uso. Un usuario de GitHub existente no impide usar el nombre en un repo. Las marcas de Chile se buscaron en los datos abiertos de INAPI (37 archivos, 2009 a 2026) por coincidencia exacta o casi exacta: no detecta similitud de sonido ni logos sin texto, y no reemplaza el buscador oficial.

| Canal | Resultado |
| --- | --- |
| Google Play | La búsqueda de «Nonno Launcher» no devolvió una ficha con ese título. «Nonno para famílias» sí está publicada. «Nonno Launcher Tablet DEMO» (ButApps) aparece en tiendas de terceros; no se confirmó en Play. |
| GitHub | Usuarios `nonnolauncher` y `nonno-launcher`: 404. Búsqueda de repos: 0 resultados. Existe `github.com/nonno` (ajeno a un launcher). |
| Dominios (RDAP) | Libres: `nonnolauncher.com`, `.app`, `.org`, `.net`, `nonno-launcher.com` y `.app`. Ocupados: `nonno.com` (desde 1998) y `nonno.app` (GoDaddy, 4 de marzo de 2024, aparcamiento). |
| INAPI (datos abiertos) | No apareció «Nonno Launcher» ni un «NONNO» solo en clases 9 ni 42. Sí hay Nonno en comida y restaurantes, y un «NONNO» en clase 33 caducado. |
| USPTO | Solo búsquedas web; API de TSDR falló. Falta TSDR o TESS oficial. |
| EUIPO / TMview | No verificado. En la web aparece una solicitud «Nonno Cuore» que podría incluir clase 9; no está confirmado. |

El dueño del repo en GitHub **aún no está decidido**: cuenta personal de JC o la organización ya existente `cocuylabs`.

## 3. Competidores

| App | Precio | Huecos |
| --- | --- | --- |
| BIG Launcher | Gratis con límites. Completo: US$3,49 al mes, US$13,99 al año o US$40,99 único. Suite con ayuda remota: US$79,99 único | Cerrado; el anti-estafa y la aprobación de instalaciones no son su foco |
| Senior Launcher: Big Buttons (BEK Service) | Gratis con anuncios; compra única para quitarlos | Sin cuentas ni familiar remoto; SOS vía SMS |
| Senior Launcher - Simple Phone | Prueba y compra única | Usa accesibilidad solo para bloquear pantalla; sin capa anti-estafa |
| ONYPhone Senior Launcher | Prueba de 7 días y licencia; sin anuncios | Sin familiar remoto ni anti-estafa |
| Simple Launcher (TCL) | Gratis | Última actualización en Play: septiembre de 2019 |
| Necta Launcher | Antes con prueba de 3 días y luego €7,50 (según Stiftung Warentest) | Tiene cliente para ubicar familiares; no se encontró capa anti-estafa |
| Senior Safety Phone | Gratis con anuncios y compras internas | Orientado a letra grande y contactos |
| Fossify Launcher | Gratis, GPLv3, en F-Droid | No es para mayores; sin seguridad |
| BaldPhone | Gratis, FOSS, vía F-Droid (según senioren-tech.de) | No está en Play; instalación difícil sin ayuda |
| Easy Phone: Senior Launcher (Detective Studio) | Gratis con compras internas; «Family Pack» de pago único (precio no verificado). 5K+ descargas | El más cercano a este plan: revisa mensajes, avisa de apps de fuera de Play y de «no digas este código». No se verificó si su código es abierto |
| Juno Senior Launcher | Prueba gratis y compra única dentro de la app | Modo kiosco, PIN y SOS; su sitio no menciona detección de estafas |
| Digabu | No verificado | Filtra llamadas de desconocidos y tiene control familiar, pero con servidor y panel web (OVH, Francia) |

Fossify Launcher y Simple Mobile Tools son la referencia técnica de código abierto, pero ninguno apunta a mayores. Los launchers de pago para mayores cobran más que US$2 y los gratuitos viven de anuncios. BIG Launcher sí tiene ayuda remota, pero es de pago, cerrada y con servidor.

Dónde se diferencia Nonno:

- Anti-estafa pensada para Chile y Latinoamérica, incluido el scareware de «se quedará sin memoria» que se ve en Facebook.
- Aprobación del familiar antes de dejar visible una app nueva, aunque haya llegado desde Play.
- Código auditable y un «limpiador» honesto: mostrar el espacio real y abrir Ajustes, sin inventar amenazas.
- Precio de unos US$2 (neto para JC) sin anuncios, sin suscripción y sin servidor en el MVP.

## 4. Funcionalidades (MVP frente a más adelante)

MVP = versión 1.0 de pago (semanas 1 a 12), sin servidor. v1.1 = los dos o tres meses siguientes, todavía en el teléfono. Fase 2 = asistencia remota en vivo, backend y Device Owner.

En Android 16, durante una llamada con un contacto desconocido se bloquea instalar una app por primera vez desde el navegador o la mensajería, se bloquea otorgar permisos de accesibilidad y no se puede desactivar Play Protect. Eso no cubre el caso de Facebook, que ocurre sin estar en una llamada. El launcher debe complementar esas protecciones, no duplicarlas.

### Anti-scammers

| Funcionalidad | Fase | Nota |
| --- | --- | --- |
| Llamadas de desconocidos: siempre suenan, con aviso suave y puntaje local (`CallScreeningService`) | MVP | Nunca se rechazan por defecto. El servicio no recibe números ocultos |
| Modo «solo contactos»: apagado por defecto, solo con opt-in explícito del familiar y un aviso de falsos positivos | MVP | No recomendado: un médico o un repartidor pueden no estar en contactos |
| Ventana «espero una entrega»: 1 a 4 horas, la activa la persona o el familiar con un enlace firmado | MVP | Baja el puntaje; no hace falta para que la llamada suene, porque ya suena por defecto |
| Contactos de confianza con foto y nombre grande | MVP | Dificultad baja |
| Mensaje en llamadas de desconocidos: «no des claves ni códigos» | MVP | Notificación de alta prioridad. La llamada siempre suena. Pantalla completa solo si se concede el permiso (Android 14 o más) |
| Avisar al familiar solo en riesgo alto, o si la persona dice «me pidieron algo» | MVP | Después de la llamada; por intent con mensaje prellenado, sin servidor |
| Pedir confirmación (PIN o código del familiar) antes de marcar un número que no está en contactos | MVP | Solo si se llama desde el launcher y la app Teléfono queda bajo PIN |
| Palabra secreta familiar para verificar al «nieto en apuros» | v1.1 | Sin permisos sensibles; es un flujo de la app |
| Lista de números sospechosos empaquetada en la app (actualizable con la app) | v1.1 | Sin servidor; la lista viaja en las actualizaciones |
| Silenciar por puntaje o modo calma (No molestar, cubre números ocultos): solo con opt-in explícito del familiar | v1.1 | Apagado por defecto. Aviso claro: puede silenciar a un médico o a un repartidor. La política de Play para No molestar no está verificada |
| Pausa de 30 s al abrir una app bancaria si hay llamada con un desconocido | v1.1 | Medio; Android ya lo hace con bancos participantes en pantalla compartida |
| Advertencia de enlaces en SMS y WhatsApp | Fase 2 | Alto: SMS restringido por Google Play |
| Detectar números ocultos y avisar dentro de la pantalla de llamada (`ROLE_DIALER` o `InCallService`) | Fase 2 | Alto: hay que ser la app de teléfono |

### Anti-apps maliciosas

| Funcionalidad | Fase | Nota |
| --- | --- | --- |
| Lista blanca: en el inicio solo se ven apps aprobadas | MVP | Bajo; no impide que una app nueva se ejecute sola |
| Play Store, navegador, Facebook, Archivos y Ajustes detrás de un PIN del familiar | MVP | Bajo; no bloquea si otra app abre Play o Chrome por su cuenta |
| Al instalarse una app nueva, no mostrarla, pedir aprobación y ofrecer desinstalarla | MVP | `LauncherApps.Callback` + `InstallSourceInfo`; el sistema ya la instaló |
| Aviso al familiar por WhatsApp o SMS, con código de aprobación o PIN | MVP | Sin servidor; el familiar responde con un código o dicta el PIN |
| Pantalla educativa al abrir Facebook, el navegador o Play desde el launcher | MVP | No aparece si el anuncio se abre dentro de Facebook |
| Pantalla honesta de almacenamiento, con el espacio real y un enlace a Ajustes | MVP | No es un «limpiador de RAM»; Android ya gestiona la memoria |
| Guía de configuración: desactivar «instalar apps desconocidas» en Chrome, Facebook y Archivos | MVP | Abre la pantalla del sistema; el familiar debe pulsar el interruptor |
| Chequeo de salud: servicios de accesibilidad, lectura de notificaciones y administradores activos | MVP (adelantado el 2026-12-08, ver `DECISIONS.md`) | Medio |
| Chequeo de salud: Play Protect y apps con overlay | v1.1 | Medio; Play Protect necesita Google Play services, y el overlay, ver todas las apps (`QUERY_ALL_PACKAGES`) |
| Bloqueo duro de instalaciones (Device Owner) | Fase 2 | Alto: provisión inicial y política de Play por confirmar |

### Accesibilidad

| Funcionalidad | Fase | Nota |
| --- | --- | --- |
| Íconos y texto grandes, alto contraste, escala de fuente | MVP | Bajo |
| Modo bloqueado: no se pueden mover ni borrar íconos | MVP | Bajo |
| Compatibilidad con TalkBack, lectura en voz alta y vibración al tocar | MVP | Bajo |
| Tolerancia a temblor (ignorar toques repetidos, toque largo) | v1.1 | Medio |
| Recordatorios de medicamentos | v1.1 | Bajo |
| Voz en español de Chile: «llama a mi hija» | Fase 2 | Alto |

### Familiar (sin servidor)

| Funcionalidad | Fase | Nota |
| --- | --- | --- |
| Emparejamiento presencial con código QR, secreto compartido y consentimiento | MVP | Los dos teléfonos deben estar juntos una vez |
| Misma app en «modo familiar» para generar códigos de aprobación sin internet | MVP | Opcional; el PIN local basta si no se instala |
| Botón SOS: abre SMS o WhatsApp con un enlace de mapa y, si se quiere, una llamada | MVP | Intent `ACTION_SENDTO` o enlace `wa.me`; la persona debe pulsar Enviar |
| Aviso diario «estoy bien» por WhatsApp o SMS | v1.1 | Recordatorio local más un intent; no hay confirmación automática de llegada |
| Configurar contactos y apps a distancia | Fase 2 | Hace falta un canal persistente o un servidor |
| Asistencia remota en vivo: ver pantalla y puntero | Fase 2 | MediaProjection, WebRTC y un relay o servidor de señalización |
| Control remoto con toques (`AccessibilityService`) | Fase 2 | Muy alto; política de Play |

## 5. Caso: anuncios de «se quedará sin memoria»

Es un problema real: los papás de JC ven en Facebook avisos del tipo «TU TELÉFONO SE QUEDARÁ SIN MEMORIA EN 2 MIN» y terminan instalando un «limpiador». En 2022, McAfee documentó adware disfrazado de limpiadores y optimizadores, promocionado con anuncios de Facebook que enlazaban a Google Play; las apps se ejecutaban solas, servían anuncios y cambiaban de nombre e ícono (a veces fingiendo ser Play o Ajustes). Google retiró las que se reportaron, pero el formato del anuncio se sigue copiando.

Un detalle que el anuncio mezcla a propósito: el **almacenamiento** es donde están fotos y archivos; la **memoria (RAM)** es donde corren las apps, y Android la libera solo cuando hace falta. No hace falta, en general, cerrar apps ni instalar un «limpiador de RAM».

**Límite central:** el anuncio vive dentro de Facebook. Un launcher no puede leer ese WebView ni frenar el instalador del sistema. Si el enlace abre Play, la app se instala como una app «oficial». La defensa del MVP es preparar el teléfono, reaccionar en cuanto aparece una app nueva y quitarle fuerza al susto mostrando el espacio real.

| Medida en el MVP | Qué logra | Qué no logra |
| --- | --- | --- |
| Guía al configurar: desactivar «instalar apps desconocidas» para Chrome, Facebook y Archivos | Dificulta el sideload de un APK. Desde Android 8 esa autorización es por app. El launcher abre `Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES` y el familiar apaga el interruptor | No se puede cambiar el interruptor por código sin ser Device Owner. No impide instalar desde Play |
| Play, Facebook, el navegador y Archivos bajo PIN, y solo apps aprobadas en el inicio | Evita que se abran esas apps por error desde el launcher | Facebook o un enlace puede abrir Play por su cuenta. El PIN del launcher no cubre ese atajo |
| Pantalla educativa al abrir Facebook, el navegador o Play desde el launcher | Un aviso claro, una sola vez o cada cierto tiempo: «Si un anuncio dice que el teléfono se va a llenar en minutos, es una estafa. No instales nada. Pide ayuda.» | No aparece si la persona ya está dentro de Facebook y pulsa el anuncio |
| Al detectar una app nueva (`LauncherApps.Callback`): no mostrarla, decir de dónde vino, pedir aprobación y ofrecer desinstalar | Cubre Play y el sideload. `InstallSourceInfo` puede indicar tienda, archivo descargado o archivo local (Android 13+). Un toque abre el desinstalador del sistema | La app ya quedó instalada y puede ejecutarse sola. Un launcher no puede forzar el cierre de otra app |
| Aviso al familiar por WhatsApp o SMS, con PIN o código de aprobación | El familiar se entera y puede decir «sí» o «bórrala» sin servidor | Hace falta que mire el mensaje. El launcher no recibe la respuesta por SMS (`RECEIVE_SMS` está restringido). El código se escribe en el teléfono del adulto mayor, o el familiar lo genera en el modo familiar |
| Pantalla honesta de almacenamiento en el inicio | Muestra el espacio libre real (por ejemplo con `StatFs`) y un botón a Ajustes > Almacenamiento | No «libera RAM» ni promete limpiar basura mágica |

No incluir en el MVP un bloqueo de notificaciones del navegador con `NotificationListenerService` (lee todas las notificaciones; Play lo trata como permiso sensible). El anuncio de Facebook no llega como notificación de Chrome: está en el feed.

Tampoco basta con filtrar solo las instalaciones «de fuera de la tienda». En el caso de McAfee, la víctima pulsaba un enlace a Play y confiaba porque era la tienda oficial. Por eso **toda app nueva, incluida la de Play, queda en cuarentena** hasta que el familiar la aprueba.

## 6. Lógica de llamadas

JC confirmó que el riesgo de rechazar una llamada importante (medicinas, médicos) es mayor que el de dejar pasar spam, y que hay ambos escenarios: repartidores que llaman con número visible y llamadas que aparecen como privadas. Los repartidores **probablemente** llaman con un número visible, pero no es seguro al 100 %.

Por eso el diseño **nunca rechaza por defecto**. El teléfono siempre suena; el aviso es suave; silenciar exige un opt-in explícito del familiar, apagado por defecto. El riesgo principal de diseño son los **falsos positivos**, no el spam que se cuela. En el código: **nunca** usar `setRejectCall` en el valor por defecto.

Un repartidor o un consultorio pueden llamar varias veces, desde números que rotan o en un horario tardío: las mismas señales que usa el puntaje. Si se silencia o se manda al buzón, se pierde una entrega o una cita.

### Niveles (verde / amarillo / naranja / rojo)

| Nivel | Cuándo | Qué hace el teléfono | Qué ve la persona |
| --- | --- | --- | --- |
| Verde | Hay una ventana de entrega activa y no hay señales graves | Suena normal | «Llamada esperada: tu ventana de entrega termina a las 14:00» |
| Amarillo | Número visible que no está en contactos y sin señales de riesgo | Suena normal y sale una notificación de alta prioridad | «Número que no tienes guardado. Puede ser un repartidor. Nunca des claves ni códigos.» Botones: «Es un repartidor» y «No lo conozco» |
| Naranja | Puntaje de 2 o 3 | Por defecto suena igual que el amarillo. Solo si el familiar activó, de forma explícita, «silenciar llamadas con señales de riesgo» se usa `setSilenceCall` | Aviso más claro sobre señales de estafa. Siguen los botones «Es un repartidor» y «No lo conozco» |
| Rojo | Puntaje de 4 o más | En el MVP no se rechaza (`setRejectCall` no se usa). Suena, o se silencia solo con el mismo opt-in del naranja | Aviso más fuerte y, después de la llamada: «¿Te pidieron claves, dinero o instalar algo? Avisa a Ana» |

### Señales y puntaje (propuesta de diseño, no validada con datos)

El esqueleto actual tiene un `CallRiskScorer` más simple (contactos, número corto, premium 1-900/1-976, internacional, fallo STIR/SHAKEN). **No implementa todavía esta tabla.** Al construir el filtro de verdad, seguir esta propuesta y ajustar con pruebas en familias reales.

| Señal | Puntos | De dónde sale |
| --- | --- | --- |
| Código de país distinto al del teléfono | +2 | Análisis del número con libphonenumber (Apache 2.0) |
| El mismo número llama 3 o más veces en 30 minutos | +2 | Historial local de lo que ve el servicio; no usa `READ_CALL_LOG` |
| Varios números distintos con los mismos 7 primeros dígitos en una hora | +2 | Historial local |
| Llamada entre las 22:00 y las 08:00 | +1 | Hora del teléfono |
| El número está en la lista de sospechosos empaquetada (v1.1) | +3 | Lista dentro de la app |
| La verificación del número falló (STIR/SHAKEN) | +3 | `Call.Details.getCallerNumberVerificationStatus()` desde Android 11, si el operador la entrega; no se verificó el soporte en Chile |
| La persona marcó antes este número como «Es un repartidor» | −3 | Se guarda en el teléfono y vence a las 24 horas, salvo que el familiar lo confirme |
| Ventana de entrega activa | −2 | Estado local; no rebaja nada si el número está en la lista de sospechosos |

El `CallRiskScorer` del esqueleto usa por defecto el código de país `1` (EE. UU.), coherente con que los papás de JC viven allí. Eso habrá que hacerlo configurable.

### Ventana «espero una entrega»

1. **La activa la persona.** Un botón grande «Espero una entrega» en el inicio; elige 1, 2 o 4 horas, o el resto de hoy. El familiar puede apagar esta opción o dejarla detrás del PIN.
2. **La activa el familiar a distancia, sin servidor.** Le manda por WhatsApp un enlace que abre el launcher con la duración, la hora de vencimiento y una firma calculada con el secreto del QR. El launcher descarta enlaces vencidos o con firma inválida.
3. **Termina sola.** Avisa 10 minutos antes de acabar y se cierra con el PIN del familiar si hace falta antes.
4. **No baja la guardia.** Durante la ventana los desconocidos pasan en verde, pero el aviso sigue: «Aunque esperes un pedido, un repartidor nunca pide claves ni códigos».

### Frases guía en pantalla

- «Número que no tienes guardado. Puede ser un repartidor, pero también un estafador.»
- «Ningún banco, empresa ni familiar te pide claves ni códigos por teléfono. Si te lo piden, corta.»
- «Si te llega un código por mensaje y alguien lo pide por teléfono, corta.»
- «Si dicen ser tu hijo o tu nieto en problemas, corta y llama tú al número que tienes guardado.»
- «Un repartidor solo necesita saber dónde estás. No necesita tu clave ni tu tarjeta.»

Tono: cercano, frases de unas doce palabras o menos, tuteo por defecto y «usted» como opción. Las frases para EE. UU. (Medicare, IRS, etc.) deben calcarse de las páginas oficiales vigentes, con revisión legal, antes de publicar. En esta investigación varias URL de consumer.ftc.gov y Medicare.gov devolvieron 404.

### Límites técnicos y de políticas

| Límite | Qué dice la fuente | Qué hacemos |
| --- | --- | --- |
| Números ocultos | Las llamadas con presentación restringida, desconocida, no disponible o de teléfono público **no se entregan** al `CallScreeningService` | No se pueden puntuar. En v1.1, modo calma opcional con No molestar; en la fase 2, ser la app de teléfono |
| Contactos | Sin `READ_CONTACTS`, el sistema puede no entregar al servicio las llamadas de contactos | Nonno pide ese permiso solo para no silenciar a alguien guardado. Si se niega, la llamada igual suena y no se silencia a nadie |
| Cinco segundos | El servicio debe responder en 5 s; el teléfono no suena hasta que lo hace | Solo consultas locales, sin red |
| Pantalla de aviso | Quien da identificación de llamadas debe lanzar una actividad desde `onScreenCall`. En Android 14 o más, la pantalla completa se concede sola solo a apps de llamadas o alarmas | Notificación de alta prioridad; la pantalla completa solo si la persona concede el permiso. No pedir `SYSTEM_ALERT_WINDOW` |
| Una sola app | Telecom se vincula a una única app elegida por el usuario | No está verificado qué pasa con la identificación de spam que ya trae el teléfono; probarlo en equipos reales (Google Phone y Samsung Phone) |
| Historial | Sin `READ_CALL_LOG` no se sabe si contestó ni cuánto duró; ese permiso está restringido en Play | Contar timbres, no duración |
| Aviso al familiar | `SEND_SMS` está restringido y no hay servidor | Intent con mensaje prellenado; la persona pulsa Enviar. Solo en rojo o si dice «me pidieron algo» |
| Android 16 | En una llamada con un contacto desconocido se bloquea instalar una app por primera vez y otorgar accesibilidad | Complementa estas reglas; no las duplica |

## 7. Identidad visual y tono

Dirección: cálida, clara y sin condescendencia. Debe verse como una herramienta confiable, no como «app para viejos». El color nunca es la única señal: cada estado lleva texto y un ícono, y el SOS y las alertas no dependen del rojo.

Tipografía: **Atkinson Hyperlegible Next** (Braille Institute, SIL OFL 1.1; ya va en el APK con `third_party/atkinson-hyperlegible-next/OFL.txt`). Íconos: Material Symbols (Apache 2.0, confirmar en el repo antes de incluirlos), siempre con texto debajo, nunca solos.

### Paleta

Los ratios se calcularon con WCAG 2.2: AA pide 4,5:1 en texto normal y AAA 7:1.

| Rol | Hex | Contraste |
| --- | --- | --- |
| Fondo | `#FFFCF5` | Base |
| Texto principal | `#14213D` | 15,59:1 sobre el fondo (AAA) |
| Superficie de tarjetas (plan) | `#F3EFE6` | 13,92:1 con el texto principal (AAA). El esqueleto usa un derivado `#F3ECDC` en `Color.kt`; al pulir la UI, alinear con esta paleta |
| Texto secundario | `#43506B` | 7,89:1 sobre el fondo (AAA) |
| Primario: botones, títulos | `#0B4F6C` | 8,94:1 con texto blanco (AAA); 8,72:1 sobre el fondo |
| Acción: llamar, confirmar | `#0A6B3F` | 6,59:1 con texto blanco (AA; AAA solo en texto grande) |
| Peligro: SOS, estafa | `#A61B1B` | 7,52:1 con texto blanco (AAA) |
| Aviso | `#FFD166` | 11,08:1 con el texto principal (AAA) |
| Bordes de botones y campos | `#6B7280` | 4,72:1 sobre el fondo (supera los 3:1 de WCAG para componentes) |
| Modo oscuro: fondo | `#0F1B2E` | 16,85:1 con `#FFFCF5` |

### Tamaños mínimos (propuesta de diseño; WCAG no fija un tamaño mínimo de letra)

| Elemento | Mínimo | Nota |
| --- | --- | --- |
| Texto de cuerpo | 20 sp | Atkinson Hyperlegible Next, peso regular |
| Botones principales | 22 sp, semibold; alto de 56 dp | Android recomienda al menos 48 dp con 8 dp de separación; WCAG 2.2 AAA, 44 px |
| Títulos de pantalla | 30 sp | Una frase corta |
| Texto de ayuda | 18 sp | Nunca menos |
| Escala de fuente | Hasta 200% sin recortar | Probar con la escala más alta del sistema |

### Reglas de UI

1. Una acción por pantalla: cada pantalla responde una sola pregunta.
2. Todo botón lleva texto: «Llamar a Ana», no solo un teléfono.
3. Sin gestos ocultos: nada depende de deslizar, pellizcar o mantener pulsado.
4. Las acciones difíciles de deshacer piden confirmación con «Cancelar» igual de grande que «Aceptar».
5. Tocar da respuesta inmediata: vibración corta y, si se activa, voz.
6. Máximo 6 mosaicos por pantalla, con foto y nombre en los contactos.

### Tono

| En vez de | Decir |
| --- | --- |
| «¡PELIGRO! Posible amenaza detectada» | «Esto parece una estafa. Está bien no hacer nada.» |
| «Se ha detectado una aplicación sospechosa» | «Se instaló algo nuevo. ¿Lo conoces? Pregúntale a Ana.» |
| «Acceso denegado» | «Para esto necesitas a Ana. Puedes llamarla.» |

Cercano, tuteo por defecto, sin tecnicismos ni miedo, sin culpar a la persona si ya cayó.

### Logo

Por ahora se usa la **variante del escudo**: la segunda «n» de Nonno lleva un escudo en el hueco (juego «no-no»). JC no quiere gastar más esfuerzo en el logo ahora. Más adelante podría probarse una «n» cursiva con forma de escudo, incluso como ícono solo.

Los bocetos raster (generados, no arte final; el texto puede salir mal escrito) están en `design/`. Habría que redibujarlos en vector y probarlos a 48 dp. El ícono actual del esqueleto es un escudo placeholder. Ver `design/README.md`.

## 8. Contexto para EE. UU.

Los papás de JC viven en Estados Unidos y usan tanto la app Teléfono de Google como la de Samsung. El mercado inicial, entonces, no es solo Chile: hay que diseñar avisos, reportes y el trato con los filtros de la operadora y del teléfono para ese país.

### Estafas típicas por teléfono

- Impostores de Medicare, la Seguridad Social u otra agencia: piden números, pagos o datos con amenaza de corte o de una nueva tarjeta. La orientación habitual es colgar y llamar al número oficial que uno ya tiene.
- Soporte técnico falso: dicen ser Microsoft, Google o el fabricante, piden control remoto, tarjetas de regalo o datos bancarios.
- Familiar en apuros (nieto, hijo): piden dinero urgente y que no avise a nadie. La contraseña familiar (v1.1) y la consigna «cuelga y llama tú al número que tienes guardado» apuntan a este caso.
- Banco, tarjeta o paquete: el identificador puede estar falsificado (spoofing). El FCC exige a las operadoras de voz el marco STIR/SHAKEN en sus redes IP, pero no elimina todas las llamadas falsas.

### Filtros de las operadoras

| Sistema | Qué implica para Nonno |
| --- | --- |
| STIR/SHAKEN (FCC) | Si Android entrega `getCallerNumberVerificationStatus()`, se suma al puntaje. No está verificado qué tan a menudo lo informan AT&T, Verizon o T-Mobile en teléfonos reales. |
| AT&T ActiveArmor | Gratis con el plan, puede bloquear o mandar al buzón. La propia AT&T advierte falsos positivos. Revisar la configuración con la familia para no sumar un segundo bloqueo silencioso. |
| Verizon Call Filter | La versión gratuita detecta spam y manda al buzón las de alto riesgo (app Verizon Protect, Android 10+). Mismo criterio: no duplicar un rechazo automático. Tener médicos y farmacias en contactos. |
| T-Mobile Scam Shield | Incluye la etiqueta «Scam Likely» y «Scam Block» (#662# o app T-Life). Si la familia activa Scam Block, un repartidor mal etiquetado podría no llegar a Nonno. Dejarlo revisado en la configuración inicial. |

### App Teléfono de Google y de Samsung

Android vincula el `CallScreeningService` a una sola app, la que el usuario elige para el rol `ROLE_CALL_SCREENING`. El filtrado de llamadas y la app de teléfono predeterminada (`ROLE_DIALER`) son roles distintos. **No se probó** en un Pixel ni en un Galaxy qué ocurre con el filtro de spam de Google o con Smart Call cuando Nonno toma el rol de filtro: hay que probarlo en los dos teléfonos de los papás antes de lanzar.

- **Teléfono de Google:** la ayuda oficial describe «Caller ID and spam» (encendido por defecto) y filtrar llamadas de spam. En Pixel, el Call Screen automático es otra función. No está confirmado si esa protección exige ser la app de teléfono predeterminada, ni si deja de actuar cuando otra app tiene `ROLE_CALL_SCREENING`.
- **Teléfono de Samsung (Smart Call):** se puede activar «Caller ID and spam protection» y bloquear todo el spam o solo el de alto riesgo. También existe «Block calls from unknown numbers», que **no debe recomendarse aquí**: dejaría fuera a un repartidor o a un médico cuyo número no esté guardado, y tampoco cubre bien el caso de número privado. No está confirmado cómo convive Smart Call con un `CallScreeningService` de terceros. En Galaxy con Android 16 y One UI 8.5 o superior Samsung describe además «AI Scam detection».

### Cómo reportar y marco legal de EE. UU.

- Reportes (mostrar en una pantalla de ayuda; el MVP no envía el reporte por su cuenta): ReportFraud.ftc.gov (FTC); IC3 del FBI, elder fraud en ic3.gov; National Elder Fraud Hotline 833-372-8311.
- **CCPA** (California, con reformas de la CPRA): no aplica a cualquier app. Según la fiscalía de California, alcanza a negocios con fines de lucro que hacen negocios en California y cumplen al menos un umbral (ingresos brutos anuales por encima del monto ajustado, o comprar/vender/compartir información personal de 100.000 o más residentes o hogares de California, o obtener el 50% o más de los ingresos de vender o compartir esa información). La CPPA publicó el 17 de diciembre de 2024 un umbral de ingresos de US$26.625.000, vigente desde el 1 de enero de 2025; se ajusta cada año impar y **no se confirmó un ajuste de 2027**. Una app de US$2 que no vende datos, al inicio, probablemente no cumpla esos umbrales, pero hay que revisarlos cada año. Esto no es asesoría legal.
- **COPPA:** rige, en términos generales, a servicios dirigidos a niños menores de 13 años o a quien tenga conocimiento efectivo de que recoge información personal de un menor de 13. Un launcher para adultos mayores no está dirigido a niños. Conviene confirmarlo con un abogado y no recoger datos de menores.
- **Grabación de llamadas:** el MVP no graba. Si alguna vez se planteara, las reglas cambian por estado (p. ej. California, consentimiento de todas las partes, Código Penal § 632).

## 9. Arquitectura (sin servidor en el MVP)

```
Teléfono del adulto mayor (Kotlin + Compose)
        │ emparejar una vez
        ▼
   QR presencial (secreto y consentimiento)
        │ secreto compartido
        ▼
Misma app en modo familiar (códigos de aprobación, sin red)
        │
        ├── WhatsApp o SMS (intents; la persona pulsa Enviar) ← SOS y avisos
        └── Fase 2 (más adelante): backend, WebRTC, control remoto
```

Stack del esqueleto actual (y del MVP): Kotlin, Jetpack Compose, Material 3, Navigation 3, ViewModel + StateFlow, DI manual (`AppContainer`). Sin permiso de Internet ni analítica. Variantes de build `play` y `foss` (dimensión `distribution`), mismas funciones, sin candados de pago en el código. `minSdk` 26, `targetSdk` 37 (opcional bajarlo a 36; Play solo exige 36 hasta ~agosto de 2027).

| Pieza | MVP (solo el teléfono) | Fase 2 o alternativa |
| --- | --- | --- |
| Lenguaje y UI | Kotlin y Jetpack Compose | Vistas XML si Compose pesa en teléfonos viejos |
| Pantalla de inicio | Actividad HOME; pedir `ROLE_HOME`; listar apps con `LauncherApps` | — |
| Filtro de llamadas | `CallScreeningService` con `ROLE_CALL_SCREENING`; avisar en menos de 5 s. Nunca rechazar por defecto | Más adelante, app de teléfono (`ROLE_DIALER`) |
| Apps nuevas | `LauncherApps.Callback` + `InstallSourceInfo`; cuarentena, aviso y desinstalación con el diálogo del sistema | Device Owner |
| Ayuda del familiar | QR presencial, PIN, modo familiar para códigos, WhatsApp (`wa.me`) y SMS (`ACTION_SENDTO`) | Servidor de avisos, configuración remota, asistencia en vivo |
| SOS | Ubicación solo al pulsar el botón; el mensaje lleva un enlace de mapa; hay que pulsar Enviar | Excepción de Play para `SEND_SMS` en alertas de emergencia, o un servidor |
| Asistencia remota | Fuera del MVP | `MediaProjection` + WebRTC, consentimiento en cada sesión; control con `AccessibilityService` después, si Play lo acepta |
| Backend | Ninguno | Relay mínimo, push y señalización; licencia AGPL-3.0 si se publica el código |
| Cifrado | El secreto del QR no sale del teléfono; los avisos van en claro por WhatsApp o SMS (solo lo necesario) | Cifrado de extremo a extremo cuando haya un relay |

Qué es viable en el MVP sin servidor propio:

| Flujo | ¿Viable sin servidor? | Condición |
| --- | --- | --- |
| Emparejar familiar con QR y consentimiento | Sí | Los dos teléfonos juntos una vez |
| Lista blanca, PIN y modo bloqueado | Sí | Todo local |
| SOS y avisos por WhatsApp o SMS | Sí | Hay que pulsar Enviar; no hay acuse de recibo automático |
| Aprobar una app o un número desconocido con PIN o código | Sí | El familiar dicta el PIN, o el modo familiar genera un código a partir del secreto del QR |
| Detectar el origen de una app instalada | Parcial | Se ve si vino de una tienda o de un archivo; saber si el archivo salió de Facebook exige un permiso que un launcher no tiene (`INSTALL_PACKAGES`) |
| Impedir la instalación antes de que ocurra | No | Hace falta Device Owner o Profile Owner |
| Leer o bloquear el anuncio dentro de Facebook | No | Sin `AccessibilityService`, y eso choca con la política de Play |
| Push al teléfono del familiar o ver la pantalla en vivo | No | Fase 2: servidor, UnifiedPush o un relay |

Procesar todo en el dispositivo: no grabar audio, no subir contactos ni mensajes. Probar en Samsung, Xiaomi y Motorola: los fabricantes cambian los roles y el ahorro de batería, y eso rompe launchers.

Esquema modular previsto (aún no está en el repo; hoy todo vive en `:app`):

```
nonno-launcher/
├── app/                  # Launcher Android; incluye modo familiar
│   └── src/{main,play,foss}/
├── core/                 # Modelos, secreto del QR, códigos de aprobación
├── feature-callscreen/   # CallScreeningService
├── feature-family/       # QR, PIN, SOS, avisos por intent
├── feature-appsafety/    # Lista blanca, origen de instalación, pantalla de almacenamiento
├── docs/
├── design/
├── store-listing/        # Textos para Play (en-US, es-419, pt-BR)
├── LICENSE               # GPL-3.0-or-later
├── TRADEMARK.md
└── CONTRIBUTING.md       # Incluye DCO
```

El directorio `server/` no forma parte del MVP. `PRIVACY.md` y `SECURITY.md` existen; la política se publica en `cocuylabs.xyz/nonno/privacy-policy/` (en, es, pt-BR). Nunca subir el keystore ni las claves de firma.

Idiomas: nativo en inglés (`values/`), con español (`values-es/`) y portugués de Brasil (`values-pt-rBR/`). Nada de strings hardcodeados.

## 10. Políticas de Google Play

Evitar en el MVP `AccessibilityService` y los permisos de SMS y registro de llamadas.

| Tema | Qué exige Google | Mitigación en el MVP |
| --- | --- | --- |
| AccessibilityService | Prohíbe usarlo para saltarse controles, grabar audio de llamadas o actuar de forma autónoma. Quien no es herramienta de accesibilidad necesita aviso destacado, consentimiento, declaración en Play Console y mencionarlo en la ficha | No usarlo en el MVP, ni para leer Facebook ni para el control remoto |
| SMS y registro de llamadas | Solo se permiten si la app es el manejador predeterminado de SMS o teléfono, con excepciones declaradas | El MVP usa `CallScreeningService` e intents (`ACTION_SENDTO`, `wa.me`), sin `READ_CALL_LOG` ni `SEND_SMS` |
| Ubicación | Permiso sensible: debe ser necesario para una función central, con divulgación destacada | Pedirla solo al pulsar SOS, en primer plano, y usarla sólo para el enlace del mapa |
| Acceso a notificaciones | Permiso especial: tiene que ser una función central declarada | No pedirlo en el MVP |
| Pantalla compartida y control remoto | `MediaProjection` exige consentimiento del sistema en cada sesión | Fuera del MVP; fase 2 |
| Apps de seguridad y datos | Formulario de seguridad de datos, política de privacidad y divulgación destacada | Minimizar datos, publicar el código y una política en español |
| Device Owner | No se verificó la política aplicable a un uso de consumo | Dejarlo para la fase 2 y consultar a Google Play antes |

El 29 de octubre de 2026 Google anunció cambios de políticas con al menos 30 días para adaptarse, entre ellos una aclaración sobre `isAccessibilityTool`. Desde el 27 de enero de 2027 la verificación de cuentas por llamada deja de ser un uso permitido de `READ_CALL_LOG`.

Desde el 30 de septiembre de 2026 Google exige apps de desarrolladores verificados en Play y seis tiendas de fabricantes en Brasil, Indonesia, Singapur y Tailandia, y planea extenderlo a **todos los dispositivos certificados desde enero de 2027**. Si se distribuye en Play, el registro es automático, pero F-Droid firma con su propia clave salvo que el build sea reproducible, y solo el desarrollador puede registrar el nombre del paquete. Hay que resolverlo antes de publicar en F-Droid. Los APK en GitHub Releases también deberán estar firmados con la clave registrada cuando se amplíe esa verificación.

## 11. Licencia, distribución y precios

**Cambió el 2026-12-24:** Nonno pasa a gratis con una prueba de 7 días y una compra única dentro de la app (plan 020, `SCOPE.md`). Lo que sigue es el plan original.

Modelo confirmado: el código es gratis en GitHub y se cobra solo por la versión de Google Play. Esa combinación ya existe (OsmAnd). La GPL no puede impedir que otros compilen y regalen el código; lo que se vende es comodidad, actualizaciones automáticas, soporte y confianza en el build oficial.

- App: **GPL-3.0-or-later**.
- Un backend futuro: **AGPL-3.0**.
- Nombre y logo fuera de la licencia: `TRADEMARK.md` (los forks deben cambiar nombre, ícono y paquete; mención descriptiva permitida; autorizar a F-Droid a usar el nombre). Registro de marca pendiente.
- Contribuciones: DCO (`git commit -s`), no CLA.
- Variantes `play` y `foss`, mismas funciones, sin candados de pago en el código.
- Con Play App Signing, la clave de `foss` será distinta a la de Play; un usuario no puede actualizar de una a otra sin desinstalar. Decirlo en el README.
- **Por ahora todo es de pago** en todos los países. Una versión gratis con donaciones queda diferida. Si una app se publica como gratis, Play no permite volver a convertirla en de pago; habría que crear otra ficha con otro paquete.

### Precios (objetivo: US$2 netos por venta)

Ese neto es después de la comisión de Google y del IVA o sales tax de la transacción, y **antes** del impuesto a la renta en Chile (no verificado; consultarlo con el contador). Play redondea a patrones locales y convierte a la moneda del país: hay que fijar el precio país por país en Play Console.

Fórmulas, con P = precio que ve el comprador en la ficha (o la base, en EE. UU.), f = comisión total de Google, t = IVA incluido en el precio, y N = US$2:

| Caso | Fórmula |
| --- | --- |
| Precio de ficha sin impuesto (EE. UU.) | P = N / (1 − f) |
| Precio con IVA incluido y Google entera el IVA (p. ej. UE y Reino Unido) | P = N × (1 + t) / (1 − f). Supuesto, no literal de la página de comisiones: la comisión se aplica al precio sin IVA. Si Play la aplicara sobre el precio con IVA, P tendría que ser más alto; hay que confirmarlo en un cargo de prueba. |
| Chile, clientes en Chile, JC registrado en IVA | P = N × (1 + t) / (1 − f), con t = 19%. En este caso Google entrega el IVA al desarrollador y calcula la comisión sobre el precio neto (sin IVA). Eso sí está dicho de forma explícita. |
| Chile, clientes en Chile, JC no registrado en IVA | P = N × (1 + t) / (1 − f × 1,19). Google aplica además un 19% de IVA sobre su comisión. |

| Región y supuesto | f | Impuesto en la ficha | P para que queden US$2 |
| --- | --- | --- | --- |
| EE. UU., primer millón del año (tarifa vigente desde el 30 de junio de 2026): 10% de servicio + 5% de facturación en la compra inicial de una app de pago | 15% | No va en la ficha; el sales tax, si corresponde, se suma en el checkout | ~US$2,35 |
| EE. UU., después del primer millón, instalación nueva (20% + 5%) | 25% | Igual | ~US$2,67 |
| Reino Unido o un país de la UE con IVA de ejemplo al 20%, primer millón (10% + 5%) | 15% | Incluido en P (ejemplo al 20%; no es un dato verificado país por país) | ~US$2,82 |
| Chile, JC registrado en IVA, primer millón al 15% (inscribirse en el tramo del 15%; rige hasta el 30 de septiembre de 2027 o hasta que se despliegue la tarifa nueva) | 15% | IVA 19% incluido en P; JC lo entera | ~US$2,80 |
| Chile, JC no registrado en IVA (15% + IVA 19% sobre la comisión) | 15% + 2,85% sobre el neto | IVA 19% incluido en P; más 19% sobre la comisión de Google | ~US$2,90 |

Cálculos: 2 / 0,85 ≈ 2,35; 2 / 0,75 ≈ 2,67; 2 × 1,20 / 0,85 ≈ 2,82; 2 × 1,19 / 0,85 = 2,80; 2 × 1,19 / (1 − 0,15 × 1,19) ≈ 2,90. Con un neto de US$2, hacen falta 500 ventas para llegar a US$1.000, antes de renta e IVA propio no recuperable.

Recomendación: dejar la app de pago en todos los países, inscribirse en el tramo del 15% y fijar precios locales para un neto de US$2. Google paga a desarrolladores chilenos en USD. El impuesto a la renta en Chile y si conviene registrarse en IVA los define el contador.

Marca en INAPI (referencia, no pagada aún): 3 UTM por clase (1 al presentar y 2 al aceptar), más la publicación en el Diario Oficial. Con la UTM de diciembre de 2026 ($72.802): $218.406 por clase. Clase 9 (software descargable) y, si más adelante hay backend, clase 42: unos $436.812. Renovación a 10 años por 6 UTM por clase.

## 12. Privacidad y legal

| Norma | Estado | Qué implica |
| --- | --- | --- |
| Ley 19.628 | Vigente hoy | Régimen actual de protección de la vida privada en Chile |
| Ley 21.719 | Entra en vigencia el **15 de octubre de 2027**, por la Ley 21.855 publicada el 23 de noviembre de 2026 | Crea la Agencia de Protección de Datos Personales; no cambia derechos, obligaciones ni multas respecto del texto original |
| GDPR | Aplica si se ofrece la app a personas en la UE | Base legal, minimización, derechos y aviso de privacidad |

Principios:

- El consentimiento debe ser libre, informado y específico por finalidad; para datos sensibles, como los de salud, debe ser expreso.
- Un adulto mayor con capacidad debe consentir por sí mismo: el familiar no puede decidir por él salvo impedimento legal. El emparejamiento debe pedir el consentimiento en el teléfono del adulto mayor, con texto simple y un botón claro.
- El familiar recibe avisos solo si el adulto mayor lo aceptó: cada tipo (app nueva, llamada desconocida, SOS, ubicación) se activa por separado y se puede apagar.
- Los avisos del MVP viajan en claro por WhatsApp o SMS. El texto debe ser mínimo y no incluir ubicación salvo en el SOS.
- Derechos de acceso, rectificación, supresión, oposición, portabilidad y bloqueo: un botón para borrar el emparejamiento, el secreto y los datos locales.
- Al no haber servidor, se reduce lo que hay que custodiar, pero WhatsApp o el operador sí ven el mensaje.
- Descargo claro: la app reduce riesgos, pero no garantiza que una llamada, un mensaje o una alerta llegue, ni que una app maliciosa no se ejecute después de instalarse.

Esto es un resumen informativo y no reemplaza la asesoría de un abogado, sobre todo para el texto de consentimiento y los términos de uso. El marco de EE. UU. (CCPA, COPPA, grabación) está en la sección 8.

## 13. Roadmap

**Historia.** El roadmap vigente es [`ROADMAP.md`](ROADMAP.md) (desde el 2026-12-24) y el estado, [`STATUS.md`](STATUS.md). Esta sección se deja como estaba el 3 de diciembre de 2026 (America/Santiago). Las fechas son **estimaciones** según el ritmo del primer día y dependen del tiempo de JC y de poder probar en los teléfonos de los papás (viven en EE. UU.). No son compromisos.

| Fase | Fechas estimadas | Entregable |
| --- | --- | --- |
| 0. Fundamentos | Listo | Nombre, licencia, repo público en `github.com/cocuylabs/nonno-launcher`, `TRADEMARK.md`, `CONTRIBUTING.md`. Cada push siguiente espera el okay de JC |
| 1. Launcher base | Listo | Rol HOME, inicio Básico en dos columnas con logo (el familiar puede reordenar y ocultar botones), PIN con hash y código de recuperación, ícono adaptativo, tipografía y paleta |
| 2. Anti-estafa y familiar local | Listo en su primera versión (3 dic) | Aviso de llamadas sin rechazar, ventana «espero una entrega», emparejamiento presencial, cuarentena de apps, pantalla de almacenamiento real, textos de la ficha de Play en en/es/pt-BR |
| 3. Personalización y Opciones del familiar | 4 al 20 dic | Pantalla de Opciones detrás del PIN: lista de apps permitidas con interruptor, mosaicos del modo Básico configurables, modo Clásico con íconos, foto de fondo fija, tema Sistema/Claro/Oscuro, estado de permisos, números que se avisan o silencian, apps por defecto. Todo sin gestos y en en/es/pt-BR |
| 4. Pruebas y cierre de pendientes | 21 dic al 15 ene | Probar el filtro y la convivencia con Google Phone y Samsung Phone en los teléfonos de los papás y en 3 marcas más; `PRIVACY.md` y `SECURITY.md`; marca y conflicto con ButApps resueltos; push de la versión final de textos; verificación de desarrollador de Google (vence en enero de 2027) |
| 5. Prueba cerrada y lanzamiento 1.0 | 16 ene a fines de enero o principios de febrero | Prueba cerrada en Play (si la cuenta lo exige, ver abajo), ficha, datos de seguridad, precios, publicación del 1.0 de pago y variante `foss` en GitHub |
| v1.1 | Febrero a abril | Rotación de fotos de fondo, respaldo y restauración de configuración sin backend, chequeo de salud del teléfono, palabra secreta, lista de números empaquetada, modo calma con No molestar, aviso «estoy bien», evaluar `ROLE_DIALER` con botones grandes de Contestar y Colgar |
| Fase 2 | Después | Backend mínimo, asistencia remota en vivo, control remoto, Device Owner, números ocultos con `ROLE_DIALER` |

### Lo que puede mover las fechas

- **Prueba cerrada de Play:** no verifiqué cuántos testers ni cuántos días exige tu cuenta. Depende de si la cuenta es personal u organización (pendiente: ¿a nombre de Cocuy Labs o de JC?). Hay que mirarlo en Play Console antes de fijar el lanzamiento.
- **Teléfonos de los papás:** sin pruebas allí no se puede cerrar el filtro de llamadas. Hay que coordinar cuándo.
- **Marca y ButApps:** si aparece un conflicto serio, cambiar el nombre después de publicar es mucho más caro que antes.
- **Alcance:** el modo Clásico en el 1.0 y las Opciones agregaron trabajo respecto del plan original de 12 semanas.

### Estado al 3 de diciembre de 2026

Hecho: los puntos 1 a 8 de [`NEXT.md`](NEXT.md) (layout, PIN con hash, ícono adaptativo, rol de filtro y aviso, emparejamiento, cuarentena, ventana de entrega, textos de la ficha). El repo ya está en `cocuylabs` y el primer push se hizo; del punto 9 quedan los push siguientes (solo con okay de JC), las alertas de dependencias, `SECURITY.md` y `PRIVACY.md`. El punto 10 (bajar `targetSdk`) sigue opcional.

Pendiente:

- [ ] Fase 3 restante (JC, 2026-12-04): tokens de diseño y orden visual de todas las pantallas entran en el 1.0 (ver `DECISIONS.md`); puede sumar unos días a esta fase. Además: el máximo de mosaicos (propuesta de 6 a 8) lo confirma JC. Ya están el modo Clásico, la foto de fondo fija, la lista de apps permitidas, los botones del inicio configurables, el tema, los números a silenciar con duración y salvaguardas, los permisos y las apps por defecto.
- [ ] Revisar TMview, TSDR y el buscador oficial de INAPI; aclarar el conflicto con ButApps.
- [x] `PRIVACY.md` y `SECURITY.md` (2026-12-07).
- [ ] Probar `CallScreeningService` en los teléfonos de los papás (Google Phone y Samsung Phone), incluida una llamada oculta, y en 3 marcas más.
- [ ] Probar `LauncherApps.Callback` e `InstallSourceInfo` instalando una app desde Play y otra desde un APK.
- [ ] Inscribirse en el tramo de comisión del 15% y cargar datos fiscales de Chile. Los precios ya están fijados (2026-12-07, ver `DECISIONS.md`).
- [ ] Confirmar en una compra de prueba de Play cómo se desglosan comisión e IVA en Chile, EE. UU. y un país de la UE.
- [ ] Consultar con un abogado el texto de consentimiento y el de la pantalla educativa.
- [ ] Verificación de desarrollador de Google (enero de 2027).

## 14. Preguntas abiertas

Para JC:

1. ¿Revisamos el «Nonno Launcher Tablet DEMO» de ButApps en Play / APKPure antes de fijar el nombre?
2. El repo va en `cocuylabs` (decidido el 2026-12-03). Cada push sigue necesitando el okay de JC.
3. ¿El canal principal para el SOS y para pedir aprobación debe ser WhatsApp, SMS o ambos? En Chile casi todos usan WhatsApp; en EE. UU., donde viven los papás, el SMS suele ser más fiable. En los dos casos hay que pulsar Enviar.
4. ¿La marca y la cuenta de Play irán a nombre de Cocuy Labs o de JC como persona?
5. ¿Confirmas fijar precios locales para un neto de US$2 (unos US$2,35 en EE. UU. y unos US$2,80 en Chile si estás en IVA), y que el contador revise el IVA y la renta en Chile?
6. El PIN ya está: lo elige quien abre los Ajustes de Nonno (desde 0.3.0 Ayuda no pide PIN), hash local y código de 8 dígitos. El layout de una columna se revisó el 2026-12-03. Si un número que el familiar marca se rechaza o solo se silencia sigue abierto: hoy solo se silencia.

## 15. Lo que no está verificado

- Marcas en TSDR, TESS, TMview y el buscador oficial de INAPI para «Nonno Launcher» y «Nonno» en clases 9 y 42.
- Si «Nonno Launcher Tablet DEMO» de ButApps sigue en Google Play o solo en tiendas de terceros.
- Si, cuando Google es el comerciante y entera el IVA (UE, Reino Unido), la comisión se calcula sobre el precio sin IVA.
- Tasas de IVA país por país en Play Console y el redondeo real de los precios locales.
- Tratamiento tributario en renta de las ventas de Play para Cocuy Labs, y si JC debe registrarse en IVA en Chile.
- Connotaciones de «nonno» en portugués más allá de los diccionarios consultados.
- Si AT&T, Verizon y T-Mobile entregan en el teléfono la verificación STIR/SHAKEN que usa `getCallerNumberVerificationStatus`.
- Qué ocurre en un Pixel y en un Galaxy de los papás con el filtro de spam de Google y con Smart Call cuando Nonno toma `ROLE_CALL_SCREENING`, y si se puede abrir una actividad de aviso desde el servicio en Android 14 o 15 sin permiso extra.
- Política de Play para pedir acceso a No molestar.
- Las fichas vigentes de consumer.ftc.gov y Medicare.gov para redactar los avisos (varias URL devolvieron 404).
- Un ajuste 2027 del umbral de ingresos de la CCPA; el último publicado que se vio es el de 2025 (US$26.625.000).
- Política vigente de Google Play para apps de consumo que usan Device Owner.
- Estado actual de Scam Detection de Google en español y en Chile.
- Cómo informa `InstallSourceInfo` en un teléfono real cuando el APK se descarga desde el navegador interno de Facebook.
- Si, en los teléfonos más usados en Chile, Facebook todavía puede pedir «instalar apps desconocidas» o si hoy empuja solo a Play.

## 16. Fuentes

- [Permisos y APIs que acceden a información sensible](https://support.google.com/googleplay/android-developer/answer/16558241?hl=en) — Play Console Help
- [Uso de la API AccessibilityService](https://support.google.com/googleplay/android-developer/answer/10964491) — Play Console Help
- [Uso de SMS y registro de llamadas](https://support.google.com/googleplay/android-developer/answer/10208820) — Play Console Help
- [Anuncio de políticas, 29 de octubre de 2026](https://support.google.com/googleplay/android-developer/answer/18100766?hl=en) — Play Console Help
- [Comisiones de servicio de Google Play](https://support.google.com/googleplay/android-developer/answer/112622?hl=en)
- [IVA y tasas impositivas (Chile)](https://support.google.com/googleplay/android-developer/answer/138000?hl=es-419)
- [Configurar los precios de la app](https://support.google.com/googleplay/android-developer/answer/6334373?hl=en)
- [Las comisiones más bajas de Google Play](https://support.google.com/googleplay/android-developer/answer/16954621?hl=en)
- [CallScreeningService](https://developer.android.com/reference/android/telecom/CallScreeningService)
- [InstallSourceInfo](https://developer.android.com/reference/android/content/pm/InstallSourceInfo)
- [PackageInstaller](https://developer.android.com/reference/android/content/pm/PackageInstaller)
- [Intents comunes (SMS)](https://developer.android.com/guide/components/intents-common)
- [Requisitos de servicios en primer plano y pantalla completa](https://support.google.com/googleplay/android-developer/answer/13392821)
- [Cómo usar Click to Chat](https://faq.whatsapp.com/5913398998672934) — WhatsApp
- [Liberar almacenamiento en Android](https://support.google.com/android/answer/7431795?hl=en)
- [Hacer más segura la instalación de apps en Android 8](https://android-developers.googleblog.com/2017/08/making-it-safer-to-get-apps-on-android-o.html)
- [Bloquear apps de fuentes desconocidas (Device Owner)](https://developer.android.com/work/dpc/security)
- [Novedades de seguridad de Android 2025](https://blog.google/security/whats-new-in-android-security-privacy-2025/)
- [Verificación de desarrolladores de Android](https://developer.android.com/developer-verification/guides)
- [HiddenAds en limpiadores de Play](https://www.mcafee.com/blogs/other-blogs/mcafee-labs/new-hiddenads-malware-that-runs-automatically-and-hides-on-google-play-1m-users-affected/) — McAfee
- [Anuncios de Facebook impulsan adware en Play](https://www.bleepingcomputer.com/news/security/facebook-ads-push-android-adware-with-7-million-installs-on-google-play/) — BleepingComputer
- [Ley 21.855](https://www.bcn.cl/leychile/navegar?idNorma=1230520) y [Ley 21.719](https://www.bcn.cl/leychile/navegar?idLey=21719) — BCN
- [Tasas de registro de marcas](https://www.inapi.cl/preguntas-frecuentes/marcas) — INAPI
- [Registros de marcas (datos abiertos)](https://datos.gob.cl/dataset/89c07955-e3a6-4519-b4cf-49e5d63fb95c) — INAPI en datos.gob.cl
- [Autenticación del identificador (STIR/SHAKEN)](https://www.fcc.gov/call-authentication) — FCC
- [AT&T ActiveArmor](https://www.att.com/wireless/what-is-activearmor-security/)
- [Verizon Call Filter: preguntas frecuentes](https://www.verizon.com/support/call-filter-faqs/)
- [T-Mobile Scam Shield](https://www.t-mobile.com/benefits/scam-shield)
- [Usar identificación de llamadas y protección contra spam](https://support.google.com/phoneapp/answer/3459196?hl=en) — Phone app Help
- [Bloquear llamadas de spam con Smart Call](https://www.samsung.com/us/support/answer/ANS10003438/) — Samsung EE. UU.
- [Umbrales monetarios de la CCPA](https://cppa.ca.gov/regulations/cpi_adjustment.html) — CPPA
- [California Consumer Privacy Act](https://oag.ca.gov/privacy/ccpa) — Fiscalía de California
- [ReportFraud](https://reportfraud.ftc.gov) — FTC
- [Elder Fraud](https://www.ic3.gov/Crimeinfo/ElderFraud) — IC3
- [WCAG 2.2](https://www.w3.org/TR/WCAG22/)
- [Tamaño de los objetivos táctiles](https://support.google.com/accessibility/android/answer/7101858?hl=en)
- [Atkinson Hyperlegible Next](https://github.com/googlefonts/atkinson-hyperlegible-next/) y [Braille Institute](https://www.brailleinstitute.org/freefont/)
- [Precios de BIG Launcher](https://biglauncher.com/pricing/en/)
- [Fossify Launcher](https://github.com/FossifyOrg/Launcher/)
- [OsmAnd: licencia](http://www.osmand.net/docs/legal/license/)
- [Easy Phone: Senior Launcher](https://play.google.com/store/apps/details?id=com.detectivestudio.kolaytelefon)
- [Nonno para famílias](https://www.appbrain.com/app/nonno-para-fam%C3%ADlias/com.nonno.nonnoapp)
