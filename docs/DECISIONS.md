# Decisiones de Nonno Launcher

Registro de decisiones tomadas por JC Mujica en el chat de planificación con Grok Bot (2–3 de diciembre de 2026, zona America/Santiago). El plan completo está en [`PLAN.md`](PLAN.md). Lo que sigue ahora, en [`NEXT.md`](NEXT.md).

No cambies estas decisiones por tu cuenta. Si una implementación las contradice, para y pregunta.

## 2026-12-03 — Nombre, paquete y eslogan

- **Decisión:** el producto se llama **Nonno Launcher**. Paquete `xyz.cocuylabs.nonno`. Nombre del repo `nonno-launcher`.
- **Eslogan:** «Nonno says no.» / «Nonno dice que no.» / «O Nonno diz não.»
- **Razón:** «nonno/nono» significa abuelo en italiano y en varios países de Latinoamérica (incluido Chile) y ya suena a «no, no» en inglés, español y portugués, sin condescendencia. Golden Launcher y Senior Launcher se descartaron por conflicto en Play o por ser un término genérico. Nonno Bunker queda solo como idea de eslogan o mascota, no como marca.
- **Cuidado:** no está cerrada la confusión posible con «Nonno Launcher Tablet DEMO» de ButApps (visto en APKPure; estado en Google Play desconocido). USPTO y EUIPO no se consultaron de forma oficial. «Nonno para famílias» sigue en Play, en otro rubro.

## 2026-12-03 — Código libre, build oficial de pago en Play

- **Decisión:** el código es gratis en GitHub. El build oficial de pago sale solo en Google Play. Por ahora **todo es de pago** en todos los países. Una versión gratis con donaciones queda diferida; no desarrollarla ahora.
- **Razón:** vender comodidad, actualizaciones y un build de confianza (modelo tipo OsmAnd), no poner candados en el código abierto. Si una app se publica como gratis, Play no permite volver a convertirla en de pago.
- **Precio objetivo:** US$2 netos por venta después de la comisión de Google y del IVA/sales tax, antes del impuesto a la renta en Chile. Fórmulas y cifras orientativas en `PLAN.md` (~US$2,35 en EE. UU.; ~US$2,80 en Chile si hay registro de IVA, ~US$2,90 si no; ~US$2,82 en UE/UK con IVA de ejemplo al 20%).

## 2026-12-03 — Idiomas

- **Decisión:** la app es nativa en inglés, con español y portugués (pt-BR).
- **Razón:** mercado inicial incluye EE. UU. (donde viven los papás de JC) y Chile / Latinoamérica; el portugués cubre Brasil. Los strings van en `values/` (fuente), `values-es/` y `values-pt-rBR/`, nunca hardcodeados.

## 2026-12-03 — Sin backend en el MVP

- **Decisión:** no hay servidor en el MVP. El familiar se empareja en persona con un QR, aprueba con PIN o código, y recibe avisos por WhatsApp o SMS prellenados. La asistencia remota en vivo es **fase 2**.
- **Razón:** un backend atrasaría el 1.0 y no es necesario para el caso de los papás (emparejamiento presencial, avisos por la mensajería que ya usan). Un servidor futuro iría con licencia AGPL-3.0.

## 2026-12-03 — Nunca rechazar llamadas por defecto

- **Decisión:** las llamadas **nunca** se rechazan por defecto. No usar `setRejectCall` en el valor por defecto. El teléfono siempre suena. El aviso es por niveles verde / amarillo / naranja / rojo. El naranja (y el rojo) solo se silencia (`setSilenceCall`) si el familiar activó, de forma explícita, esa opción (apagada por defecto). La ventana «espero una entrega» (1, 2 o 4 horas, o el resto de hoy hasta la medianoche del teléfono) baja el puntaje; no es un requisito para que la llamada suene.
- **Razón:** perder una llamada de medicinas o de un médico es peor que dejar pasar spam. El riesgo principal de diseño son los falsos positivos. Los repartidores de medicinas **probablemente** llaman con un número visible, pero no es seguro al 100 %. JC confirmó ambos escenarios (número visible y «Privado»).
- **Límite técnico:** los números ocultos o privados **no llegan** a `CallScreeningService`. No hay que afirmar que el filtro los cubre. Los papás viven en EE. UU. y usan Google Phone y Samsung Phone; hay que probar la convivencia del rol `ROLE_CALL_SCREENING` con esos filtros antes de lanzar.

## 2026-12-03 — Logo

- **Decisión:** por ahora, la variante del **escudo** (la segunda «n» de Nonno lleva un escudo; juego «no-no»). JC podría más adelante probar una «n» cursiva con forma de escudo, incluso como ícono, pero **no hay que gastar más esfuerzo en el logo ahora**.
- **Razón:** es la wordmark que mejor se lee «Nonno» a primera vista y aguanta mejor a 48 dp que la mano. Los bocetos raster están en `design/`; no son arte final.

## 2026-12-03 — Dónde va el repo en GitHub (reemplazada)

- **Decisión parcial (ya no rige):** el repo se publicaría en GitHub, en la cuenta personal de JC o en la organización `cocuylabs`. **Reemplazada el mismo día** por la entrada «El repo va en la organización `cocuylabs`», más abajo.
- **Razón de entonces:** el paquete `xyz.cocuylabs.nonno` está atado al dominio, no al usuario de GitHub, así se puede transferir el repo después sin cambiar el id.

## 2026-12-03 — Licencia, marca y builds

- **Decisión:** la app es GPL-3.0-or-later. Un backend futuro sería AGPL-3.0. `TRADEMARK.md` reserva nombre y logo para los forks (deben cambiar nombre, ícono y paquete). Contribuciones con DCO (`git commit -s`). Sabores de build `play` y `foss`, mismas funciones, sin funcionalidad de pago escondida en el código.
- **Razón:** quien publique un fork debe liberar su código; Apache 2.0 permitiría cerrarlo y competir en Play. La marca no va en la GPL. Un CLA no hace falta en un proyecto solo, a menos que se quiera relicenciar.

## 2026-12-03 — Visual y accesibilidad

- **Decisión:** tipografía Atkinson Hyperlegible Next. Paleta: crema `#FFFCF5`, navy `#14213D`, secundario `#43506B`, primario `#0B4F6C`, acción `#0A6B3F`, peligro `#A61B1B`, aviso `#FFD166`, fondo oscuro `#0F1B2E`. Cuerpo mínimo 20 sp, botones mínimos 56 dp. Una acción por pantalla, sin gestos ocultos, contraste WCAG AA o mejor. En Opciones el familiar elige el tamaño del texto (normal, grande, más grande, el más grande). Vale para íconos, menús y todas las pantallas, y se suma al tamaño de texto del teléfono.
- **Razón:** tiene que verse como una herramienta confiable, no como «app para viejos». El color nunca es la única señal.

## 2026-12-03 — Cuarentena de apps y scareware

- **Decisión:** toda app nueva (incluida la de Play) queda en cuarentena hasta que el familiar la aprueba. Play Store y Facebook (y el navegador, Archivos y Ajustes) van detrás de un PIN. Hay una pantalla educativa contra los anuncios falsos de «se va a quedar sin memoria». La información de almacenamiento es real (espacio libre + enlace a Ajustes), **no** un limpiador de RAM falso.
- **Razón:** el caso de más peso es el de los papás de JC: anuncios en Facebook que empujan a instalar un «limpiador», a menudo desde la propia Play Store. Un launcher no puede leer el anuncio dentro de Facebook ni impedir la instalación del sistema; sí puede no mostrar la app, pedir aprobación y quitarle fuerza al susto.

## 2026-12-03 — Política de Play en el MVP

- **Decisión:** no usar `AccessibilityService` ni pedir permisos de SMS o de registro de llamadas en el MVP.
- **Razón:** Google Play los restringe de forma dura. El filtro de llamadas va con `CallScreeningService`; los avisos, con intents prellenados (`ACTION_SENDTO`, `wa.me`).

## 2026-12-03 — Dos modos de pantalla de inicio (propuesto por JC)

- **Decisión:** la pantalla de inicio tendrá dos modos, elegibles por configuración (detrás del PIN): **Simple** (el actual: una columna de mosaicos grandes con texto) y **Clásico** (más parecido a un launcher normal y más bonito, con íconos). **Simple es el modo por defecto.**
- **Reglas que valen en los dos modos:** botones de al menos 56 dp, cuerpo de al menos 20 sp, etiqueta de texto siempre visible junto al ícono (nunca solo ícono), contraste WCAG AA, sin gestos ocultos. La cuarentena de apps nuevas y el PIN para Play Store, Facebook, navegador, Archivos y Ajustes aplican igual en Clásico.
- **Razón:** el modo Simple es el ideal para los papás de JC, pero un launcher más reconocible con íconos sirve a adultos mayores con más soltura y hace el producto más atractivo en la ficha de Play. Un solo código de base, solo cambia la presentación.
- **Pendiente:** definir quién cambia el modo (familiar con PIN, según `NEXT.md`) y cuántos íconos/apps muestra Clásico (¿solo las aprobadas?). Prioridad: después del PIN real.

## 2026-12-03 — El repo va en la organización `cocuylabs`

- **Decisión:** el repositorio vive en GitHub en `github.com/cocuylabs/nonno-launcher` (organización `cocuylabs`, público), no en la cuenta personal de JC. Reemplaza la decisión parcial de más arriba. El primer push ya se hizo; cada push siguiente sigue necesitando el okay de JC.
- **Razón:** la marca y el paquete `xyz.cocuylabs.nonno` ya son de Cocuy Labs; así el proyecto no depende de una cuenta personal.

## 2026-12-03 — Sin gestos tampoco al contestar llamadas (aporte de JC, alcance por decidir)

- **Observación de JC:** a muchos adultos mayores les cuestan los gestos, por ejemplo deslizar para contestar una llamada.
- **Decisión:** la regla «sin gestos» se extiende a todo lo que Nonno dibuja: nada depende de deslizar, arrastrar, pellizcar ni mantener pulsado, incluido el PIN y el aviso de llamada riesgosa (solo toques sobre botones grandes).
- **Límite técnico:** la pantalla de llamada entrante la dibuja la app de teléfono del sistema (Google Phone o Samsung Phone), no Nonno. Con solo `ROLE_CALL_SCREENING` no se puede cambiar ese deslizar. Hacerlo exige ser la app de teléfono (`ROLE_DIALER` + `InCallService`), hoy fase 2 en `PLAN.md`.
- **Pendiente (JC decide):** (a) si `ROLE_DIALER` con botones grandes de Contestar y Colgar sube de la fase 2 a v1.1 o antes del 1.0; (b) mientras tanto, una guía en Ayuda para activar opciones del sistema que evitan el gesto (por ejemplo contestar con una tecla). **No verificado** en el Pixel ni en el Galaxy de los papás qué opciones existen en cada uno.

## 2026-12-03 — Modo oscuro según el ajuste del teléfono

- **Decisión:** Nonno sigue el tema claro u oscuro del sistema (sin interruptor propio en el MVP). Fondo oscuro `#0F1B2E`; mismas reglas de contraste WCAG AA, tamaños y texto en ambos temas.
- **Razón:** pedido de JC; menos configuración para la persona mayor y es lo que ya espera de otras apps.

## 2026-12-03 — Pantalla de Opciones del familiar, detrás del PIN

- **Decisión:** Nonno tendrá una pantalla de Opciones, pensada para el familiar (el hijo), y **todo entra detrás del PIN**. Contenido propuesto por JC: (1) modo de inicio Simple / Clásico; (2) lista de números que maneja el familiar; (3) tema Sistema / Claro / Oscuro; (4) permisos que Nonno necesita y el estado de cada uno, con acceso directo al ajuste del sistema; (5) apps por defecto (qué app de teléfono, filtro de llamadas y launcher están activos: Nonno, Google o Samsung); (6) otros ajustes por definir.
- **Ajuste a lo pedido sobre la lista de números:** se llama «números que Nonno avisa o silencia», no «bloqueados». Por la regla de producto, por defecto ningún número se rechaza; marcar un número como silenciado es opción explícita del familiar y nunca usa `setRejectCall`. Los números de contactos y los de la lista blanca siempre suenan.
- **Cambia una decisión previa:** el tema deja de ser solo «según el sistema»: la opción por defecto sigue siendo Sistema, pero el familiar puede forzar Claro u Oscuro.
- **Límite técnico:** mientras Nonno no sea la app de teléfono (`ROLE_DIALER`, fase 2), la fila de «app de teléfono» solo muestra cuál es la actual y abre el ajuste del sistema; no puede cambiarla sola.
- **Pendiente (JC decide):** si el familiar y la persona mayor usan el mismo PIN o uno distinto; cómo se recupera si se pierde (ya hay un código de recuperación en el PIN actual).

## 2026-12-03 — Respaldo y recuperación sin backend (propuesto, JC por confirmar)

- **Propuesta:** (1) código de recuperación del PIN, ya implementado; (2) exportar e importar un archivo de configuración cifrado, compartido por el familiar con el menú de compartir de Android, sin permisos ni servidor; (3) Android Auto Backup solo para ajustes, si JC lo aprueba, con aviso en `PRIVACY.md`.
- **Regla:** el hash del PIN y el código de recuperación **nunca** van en una copia (exportada ni automática); en el teléfono nuevo se elige un PIN nuevo. Razón: un PIN corto se descubre por fuerza bruta offline a partir del hash.
- **Límite:** la recuperación por mail con enlace de verificación requiere un servidor y queda para la fase 2.

## 2026-12-03 — Respaldo y recuperación: se difiere a v1.1

- **Decisión:** el respaldo (archivo de configuración cifrado y Auto Backup de ajustes) pasa a **v1.1**. Para el 1.0 queda solo el código de recuperación del PIN. Las reglas de la propuesta anterior siguen valiendo para cuando se haga: el hash del PIN y el código de recuperación nunca van en una copia.

## 2026-12-03 — Foto de fondo personalizada (propuesto, JC por decidir la versión)

- **Propuesta:** el familiar puede poner una foto (nietos, mascota, flores) como fondo de la pantalla de inicio, desde Opciones (detrás del PIN), con el selector de fotos de Android (sin permisos de almacenamiento). Nonno guarda una copia reducida en su carpeta privada; nada sale del teléfono.
- **Regla de accesibilidad:** el texto nunca se apoya directamente sobre la foto. Reloj y mosaicos van sobre superficies sólidas del tema (claro u oscuro) para mantener contraste WCAG AA con cualquier foto. Sin foto, queda el fondo liso actual.
- **Alcance sugerido:** foto fija en 1.0 si el costo es bajo; rotación (por ejemplo una por semana) en v1.1.

## 2026-12-03 — Foto de fondo fija entra en el 1.0

- **Decisión:** la foto de fondo fija (propuesta anterior) va en el **1.0**. La rotación de fotos queda para v1.1. Las reglas de accesibilidad y privacidad de la propuesta siguen valiendo.

## 2026-12-03 — Lista de apps permitidas en Opciones

- **Decisión:** en Opciones (detrás del PIN) hay una lista de todas las apps instaladas con un interruptor «Permitida» por app. Permitida significa que aparece en la pantalla de inicio (y en el modo Clásico). Es la cara visible de la cuarentena: toda app nueva entra apagada hasta que el familiar la enciende.
- **Diseño:** las apps nuevas o sin aprobar salen primero, con la fuente de instalación (Play u otra) cuando `InstallSourceInfo` la dé. Teléfono, Mensajes, Cámara y Fotos vienen permitidas de fábrica. Play Store, Facebook, navegador, Archivos y Ajustes siguen detrás del PIN aunque estén permitidas (marca «Pide PIN»). Interruptores de al menos 56 dp, etiqueta de texto, búsqueda por nombre, sin gestos. El estado se guarda solo en el teléfono; se incluirá en el respaldo de v1.1.
- **Límite que hay que decir con honestidad:** un launcher solo oculta la app de su propia pantalla. No impide que se abra desde una notificación, un enlace u otra app, ni impide instalar. El bloqueo duro necesita Device Owner (fase 2).

## 2026-12-03 — Modo Clásico en el 1.0 y botones del modo Básico configurables

- **Decisión:** el modo Clásico (con íconos) sale en el **1.0**, no en v1.1. Resuelve la pregunta abierta anterior. Aumenta el alcance del 1.0, así que hay que revisar los plazos de `PLAN.md` §13.
- **Decisión:** los botones del modo Básico los elige el familiar en Opciones (detrás del PIN): qué mosaicos se muestran y en qué orden, tomados de las apps permitidas (ver la lista de apps permitidas) y, cuando existan, de contactos favoritos (un botón por persona, por ejemplo «Llamar a Ana»).
- **Reglas propuestas (JC confirma):** Teléfono y Ayuda no se pueden quitar. Máximo de unos 6 a 8 mosaicos para no obligar a desplazar. Mismos tamaños (56 dp, 20 sp), texto visible y solo toques; al reordenar se usan botones «subir» y «bajar», no arrastrar, por la regla sin gestos. Por defecto: Teléfono, Mensajes, Cámara, Fotos, Familia, como hoy.

## 2026-12-03 — Roadmap reordenado con el alcance nuevo

- **Decisión:** `PLAN.md` §13 se reescribió con la fase 3 (Personalización y Opciones del familiar) y fechas estimadas: 1.0 entre fines de enero y principios de febrero de 2027, v1.1 entre febrero y abril. Las fechas son estimaciones, no compromisos.
- **Razón:** Clásico en el 1.0, Opciones, apps permitidas, mosaicos configurables y foto de fondo ampliaron el alcance respecto de las 12 semanas originales.

## 2026-12-03 — Posicionamiento: control del familiar, no un escudo que filtra todo

- **Decisión (JC):** Nonno no promete filtrar todo. Promete que **el familiar tiene el control**: decide qué entra (apps permitidas, números) y puede quitar lo que ya entró. Es la base de la ficha de Play, la web y el tono de la app.
- **Qué puede hacer Nonno de verdad:** apps nuevas entran apagadas hasta que el familiar las permite; el familiar puede ocultar una app ya instalada y pedir su desinstalación (Android muestra su propia confirmación, el launcher no desinstala solo); avisar sobre llamadas de riesgo y, solo si el familiar lo activa, silenciar números concretos.
- **Qué no puede hacer (decirlo claro en la ficha y en la app):** no impide instalar, no cierra otras apps, no lee SMS ni WhatsApp, no cubre números ocultos, no rechaza llamadas por defecto, y no bloquea que una app oculta se abra desde un enlace o notificación. El bloqueo duro necesita Device Owner (fase 2).
- **Regla de redacción:** en textos de marketing, nada de «protege», «bloquea todas las estafas» ni «100 %». Usar «tú decides qué entra» y «avisa». Evita también promesas que Play pueda marcar como engañosas.
- **Pendiente (JC decide):** si un número que el familiar banea explícitamente se **rechaza** o solo se **silencia**. Propuesta: solo silenciar por defecto (queda en el registro de perdidas), y rechazar como opción aparte, apagada, con aviso de riesgo.

## 2026-12-03 — Salvaguardas contra banear un número por error

- **Decisión:** banear un número es siempre una acción del familiar, detrás del PIN, y nunca desde la pantalla de la persona mayor. Se aplican estas salvaguardas:
  1. **Silenciar, no rechazar** por defecto: la llamada queda en el registro de perdidas del teléfono y la persona mayor puede devolverla. No se oculta la notificación de perdida.
  2. **Los contactos y la lista blanca nunca se silencian**, aunque estén baneados. Los números de emergencia no pasan por el filtro.
  3. **Confirmación antes de banear:** muestra el número completo y, si coincide con un contacto, el nombre.
  4. **Lista de baneados visible y reversible:** cada número con fecha, cuántas llamadas se silenciaron y un botón «Quitar». Deshacer no puede depender de un aviso que desaparece.
  5. **Aviso al familiar:** cuando se silencia una llamada de un número baneado, queda en un registro local de «Llamadas silenciadas» (sin guardar más que número, fecha y nivel), para que el familiar note un error.
  6. **Caducidad opcional:** el familiar puede poner a los baneos una duración (por ejemplo 30 días) en vez de que sean para siempre.
- **Razón:** la regla de producto es que perder una llamada de medicinas o de un médico es peor que dejar pasar spam. Un error del familiar debe ser barato de ver y de revertir.
- **Límite:** Nonno no puede saber si una persona mayor quería hablar con ese número. Si no hay contacto ni historial, el registro y el botón «Quitar» son la red de seguridad.

## 2026-12-03 — Arreglar cosas a distancia sin backend (propuesto)

- **Hecho:** sin servidor ni canal push permanente no se puede cambiar la configuración de la persona mayor en vivo desde otro país (el caso de JC en Chile y sus papás en EE. UU.). Eso es la fase 2.
- **Propuesta para v1.1, «paquete de cambios firmado»:** el familiar, desde su teléfono emparejado, genera un enlace o archivo pequeño con un cambio (por ejemplo «quitar el baneo del número X» o «permitir la app Y»), firmado con el secreto compartido durante el emparejamiento por QR y con un contador contra repeticiones. Lo manda por WhatsApp o SMS. La persona mayor lo abre con Nonno, la app verifica la firma y aplica el cambio tras tocar un botón grande «Aceptar». No hay servidor ni permiso de Internet; el paso manual de la persona mayor se puede guiar por teléfono.
- **Para el 1.0 (sin remoto):** (a) los baneos caducan por defecto, propuesta 30 días, para que un error se corrija solo; (b) el familiar puede guiar por llamada o videollamada a la persona mayor con la pantalla de Opciones; (c) la persona mayor puede devolver una llamada silenciada porque queda en perdidas.
- **Pendiente (JC decide):** caducidad de baneos por defecto (sí/no, cuántos días) y si el paquete firmado entra en v1.1.

## 2026-12-03 — Baneos: caducan a los 30 días por defecto, con opción «para siempre»

- **Decisión (JC):** al banear un número, la duración por defecto es de **30 días**. El familiar puede elegir **«Para siempre»** en el mismo paso, o otra duración. Se confirma la propuesta anterior sobre el paquete de cambios firmado: va en **v1.1**.
- **Razón:** JC y sus papás viven en países distintos y solo puede banear estando físicamente con ellos; para él un baneo permanente tiene sentido. La caducidad por defecto protege a los demás familiares de un error que no pueden corregir a distancia.
- **Reglas que siguen valiendo:** solo silenciar (no rechazar) salvo que el familiar active rechazar de forma explícita; contactos y lista blanca nunca se silencian; lista de baneados con «Quitar» y registro de llamadas silenciadas.

## 2026-12-03 — Riesgo de llamadas cuando el familiar no está presente

- **Hecho:** el puntaje de riesgo corre entero en el teléfono de la persona mayor; no necesita al familiar ni conexión. Lo que cambia con la distancia es quién corrige los ajustes.
- **Qué se decide en persona al instalar (JC):** código de país, si se activa «silenciar llamadas con señales de riesgo» (naranja y rojo; apagado por defecto), números baneados y lista blanca. Después, la persona mayor sigue viendo el aviso por niveles y los botones «Es un repartidor» y «No lo conozco». En rojo, después de la llamada, puede mandar a un familiar un mensaje prellenado por WhatsApp o SMS (pulsa Enviar ella).
- **Recomendación para los papás de JC:** instalar con silenciar **apagado**, para no perder llamadas de medicinas ni médicos mientras no hay datos reales, y revisar el registro en la siguiente visita o por videollamada.
- **Propuesto para v1.1 («resumen semanal»):** el teléfono prepara un mensaje con conteos de la semana (cuántas llamadas amarillas, naranjas y rojas, cuántas se silenciaron) y la persona o el familiar guiado lo envía con un toque. Solo conteos por defecto, nunca números sin consentimiento. Con eso, y con el paquete de cambios firmado, el familiar puede ajustar a distancia sin servidor.
- **Límite:** sin backend el familiar no ve nada en vivo ni cambia ajustes sin que la persona mayor toque algo.

## 2026-12-03 — El modo Básico va en dos columnas, con logo

- **Decisión (JC):** el modo Básico muestra dos botones por fila, con el logo de la app (Teléfono, Mensajes, Cámara, Fotos y las apps permitidas) o una marca de Nonno (ayuda, entrega, familia, espacio, apps nuevas). El texto se parte en líneas enteras, sin cortar una palabra a la mitad. El reloj sigue a lo ancho.
- **Razón:** una sola columna alargaba el inicio. La cuadrícula anterior cortaba las palabras; esta deja el rótulo completo debajo del logo.

## 2026-12-03 — El hijo elige las apps, y una instalación accidental queda fuera

- **Decisión (JC):** el hijo (el familiar, detrás del PIN) decide qué apps entran al inicio, en Básico y en Clásico. Facebook y las demás apps que los padres ya usan se agregan desde «Botones del inicio». Una app que el padre instala después no aparece en el inicio: queda en Opciones, en «Apps nuevas», para permitirla o quitarla. Permitir la pone en los dos modos. Quitar abre el desinstalador del teléfono.
- **Dentro de lo posible:** Nonno no la muestra ni la abre. No puede cerrarla ni impedir que se abra desde una notificación o desde otra app. Eso sigue dicho en la lista.
- **Reordenar el Básico:** en «Botones del inicio» se arrastra la fila. El inicio que usa el padre no se arrastra. TalkBack puede subir y bajar esa fila. Teléfono no se oculta. Ayuda sigue abajo.
- **Clásico:** cuadrícula de íconos reales de las apps, más grandes que en un teléfono normal, con el nombre debajo. SOS, la entrega, el espacio y Ayuda quedan abajo, con texto. El color no es la única señal.
- **Sigue valiendo:** abrir Play, Facebook, el navegador, Archivos o Ajustes desde Nonno pide el PIN y muestra el aviso.

## 2026-12-03 — El clásico tiene pantallas, apps fijas y un bloqueo del arrastre

- **Decisión (JC):** el modo Clásico puede tener varias pantallas, como un teléfono. El familiar las agrega o quita en «Botones del inicio», detrás del PIN. Hay hasta 5. Quitar la última mueve sus íconos a la anterior.
- **Apps fijas:** en el inicio clásico se arrastra un ícono hasta la zona fija y se queda en todas las pantallas. En Opciones el familiar elige la forma: una fila de 4 (por defecto), dos filas de 2, dos filas de 4 u una fila de 2. Si elige una más chica, los íconos que sobran vuelven a una pantalla. Teléfono se puede mover. ~~No se puede ocultar~~ (reemplazado el 2026-12-04: el familiar puede quitarlo; ver «Revisión del PM del 1.0»).
- **Solo dos lugares:** un botón está en una pantalla o queda fijo. No hay una tercera fila. El familiar decide cuáles van, en «Botones del inicio», y cualquiera se puede apagar, también Teléfono y Ayuda (JC, 2026-12-04). Si necesita más de cuatro fijos, elige dos filas (caben ocho). Si Ayuda no está en el inicio, queda un botón para abrirla: si no, no hay vuelta a los ajustes.
- **Pantalla del clásico:** ~~la misma elección que las apps fijas (por defecto, dos filas de 4); al achicarla, los íconos que sobran pasan a la siguiente~~ (reemplazado el 2026-12-06: se elige el número de columnas, 4 por defecto, y la pantalla lleva las filas que quepan). Esa elección es el máximo de columnas. Si el texto grande no deja el nombre entero, se muestran menos (ver «El texto grande no puede romper la grilla del Clásico»). El nombre usa hasta dos líneas, sin partir una palabra ni puntos suspensivos. En Opciones, la pantalla se elige como una fila de columnas y las apps fijas como un dibujo de la grilla, con el nombre debajo. La elegida tiene el borde más grueso y los cuadrados rellenos.
- **Arrastrar:** con el bloqueo apagado, se arrastra un ícono para reubicarlo. Llevarlo al borde cambia de pantalla; pasada la última, se crea otra. Soltarlo en la fila de abajo lo deja fijo. Una pantalla se va cuando se va su último ícono. El modo Básico no se arrastra.
- **Pulsación larga:** en una parte vacía del inicio clásico se abre el menú de esa pantalla: agregar una, o quitar la que se está viendo (sus íconos pasan a la anterior). No hay un botón fijo de «Agregar una pantalla» en el inicio. Los puntos de página se tocan para cambiar. TalkBack puede agregar, quitar, fijar y mover sin el gesto.
- **Bloqueo:** en Opciones, «Bloquear íconos del clásico» nace apagado. Encendido, nada se mueve y la pulsación larga no abre el menú.
- **Sigue valiendo:** abrir Play, Facebook, el navegador, Archivos o Ajustes desde Nonno pide el PIN.

## 2026-12-03 — Reglas críticas de la app

- **Decisión (JC):** existe una lista de reglas críticas que ninguna función puede romper, empezando por «priorizar la seguridad de la persona» y «nunca quedar en un callejón sin salida». Quedó en [`CRITICAL.md`](CRITICAL.md) con 14 reglas y su forma de comprobarlas; el PM agregó las que faltaban (falla abierta, emergencias, reversibilidad, actualizaciones, idiomas).
- **Confirmado por JC:** la lista y el enlace desde `CLAUDE.md`.

## 2026-12-04 — Gestos típicos de launcher en el modo Clásico, configurables por el familiar

- **Decisión (JC):** el modo Clásico tendrá la interactividad habitual de un launcher (por ejemplo deslizar para abrir el cajón de apps o las notificaciones, doble toque, pellizco). Antes se dijo «sin gestos»; esa regla sigue valiendo para el modo Simple y para contestar llamadas (límite de `ROLE_DIALER`, fase 2). En el Clásico, el familiar decide qué gestos están activos, detrás del PIN.
- **Condiciones (PM, para que Cursor las respete):**
  1. Cada gesto tiene una alternativa por toque a la vista (botón o menú); ninguna función depende solo de un gesto (reglas 2, 4 y 12 de `CRITICAL.md`; TalkBack debe poder hacerlo todo).
  2. Los gestos nacen apagados salvo los inofensivos; el familiar activa los demás en Opciones, uno por uno. Ningún gesto abre Ajustes, Play ni apps con «Pide PIN» sin pasar por el PIN.
  3. Teléfono y Ayuda siguen a un toque, y un gesto accidental nunca puede ocultarlos ni moverlos con el bloqueo de íconos encendido.
- **Pendiente de JC:** qué gestos entran en 1.0 y cuáles nacen encendidos (propuesta PM: encendido solo deslizar a otra pantalla; el resto apagado).

## 2026-12-04 — Revisión del PM: Fijas con varias cuadrículas y paridad con un launcher típico

- **Observado (Cursor, sin commit):** `FixedLayout` agrega cuatro cuadrículas para las apps fijas (4×1, 2×2, 4×2, 2×1; por defecto 4×1). La decisión del 3 de diciembre decía «hasta 4». **Pendiente de JC:** confirmar que el familiar puede elegir 2×2, 4×2 o 2×1. Propuesta PM: sí, pero Teléfono y Ayuda siguen a un toque en cualquier cuadrícula.
- **No hay cajón de apps en Nonno, a propósito:** el inicio ya es la lista de apps permitidas, así que «deslizar hacia arriba para abrir el cajón» no aplica. Los gestos que sí tienen sentido en el Clásico: deslizar entre pantallas (ya está), bajar las notificaciones (lo hace el sistema) y quizá un buscador entre las apps permitidas.
- **No se hará (por Play y por honestidad):** insignias de mensajes sin leer (requiere `NotificationListenerService`) ni de llamadas perdidas (`READ_CALL_LOG` es restringido en Play), ni doble toque para apagar la pantalla (requiere un servicio de accesibilidad).

## 2026-12-04 — Revisión del PM: tamaño del texto propio de Nonno

- **Observado (Cursor, sin commit):** Opciones tiene «Tamaño del texto» con cuatro niveles (1×, 1,25×, 1,5×, 1,75×) que se multiplican por el tamaño de letra del teléfono (`Theme.kt`).
- **Riesgo:** con el teléfono al 200 % y el nivel más grande, la letra llega a 3,5×. Los botones, el PIN y Teléfono/Ayuda podrían salirse de la pantalla o quedar cortados, lo que rompe las reglas 2, 4 y 12 de `CRITICAL.md`.
- **Propuesta PM:** limitar el producto final (por ejemplo a 2× el tamaño base) y probar PIN, Ayuda, SOS y el inicio en pantalla chica con el máximo. Pendiente de JC.

## 2026-12-04 — Revisión del PM del 1.0 (compila; faltan decisiones)

- **Verificado por el PM:** `./gradlew testPlayDebugUnitTest lintPlayDebug assemblePlayRelease assembleFossRelease` termina en `BUILD SUCCESSFUL` sobre el commit `436ec9c`. No se probó en un teléfono real ni se recorrió TalkBack; eso falta antes de llamarlo listo.
- **Contradicción a resolver (JC, 2026-12-04, según Cursor):** el familiar puede quitar Teléfono y Ayuda del inicio. Eso cambió la regla 4 de `CRITICAL.md` y dejó una línea vieja en esta misma bitácora («Teléfono se puede mover; no se puede ocultar»). Riesgo: una persona mayor sin botón Teléfono no puede marcar desde Nonno, y la regla 1 (seguridad primero) gana a la 4. **Propuesta PM:** permitirlo solo tras un aviso claro detrás del PIN («sin Teléfono, desde Nonno no se puede llamar ni a emergencias»), y dejar siempre un acceso a «Llamada de emergencia» (marcador del sistema con 911/112 prellenado).
- **Tope del texto:** sigue sin tope al producto del tamaño del teléfono por el de Nonno (hasta 3,5×). Pendiente.
- **Pedidos de JC aún sin código (4 dic):** reloj y fecha en el Clásico, buscador entre las apps permitidas, y los gestos configurables del Clásico (solo hay pantallas deslizables, arrastre y pulsación larga).
- **No existen todavía:** `PRIVACY.md`, `SECURITY.md`, la ficha con capturas, el cierre del conflicto ButApps y la marca. Sin `PRIVACY.md` no se puede publicar en Play.
- **Sin probar en la realidad:** el enlace `nonno://delivery` en un chat real de WhatsApp, la convivencia de `ROLE_CALL_SCREENING` con el teléfono de Samsung o Google, el tema oscuro en todas las pantallas y TalkBack en el Clásico.

## 2026-12-04 — Dirección de UX/UI: más orden y tokens, sin perder simplicidad

- **Pedido (JC):** que Nonno se vea más premium y ordenado, con tokens de diseño, sin perder simplicidad.
- **Punto de partida (PM, leyendo el código):** hay `Color.kt`, `Type.kt` y `Theme.kt`, pero no hay escala de espaciado, radios ni elevaciones. Los valores están sueltos en las pantallas (`16.dp` 21 veces, `12.dp` 19, `8.dp` 19, y otros como 6, 20, 24, 28, 32, 36, 48, 64 y 72).
- **Propuesta de tokens (pendiente de JC):**
  1. Espaciado en una escala corta: 4, 8, 12, 16, 24, 32 y 48. Nada fuera de esa lista.
  2. Radios: uno para botones y tarjetas, uno más chico para campos y uno para íconos del inicio.
  3. Elevación: dos niveles como máximo (plano y levantado); en oscuro se usa un tono de superficie, no sombra.
  4. Tipografía: una escala fija de seis estilos (reloj, título, cuerpo, botón, etiqueta, ayuda), todos de 20 sp o más salvo la etiqueta bajo un ícono, que se decide aparte.
  5. Color por rol (superficie, texto, acción, peligro, aviso, contorno) y no por valor; el color nunca es la única señal.
  6. Componentes únicos: botón, tarjeta, fila con interruptor, encabezado de pantalla y diálogo, para que todas las pantallas de Opciones, Ayuda, PIN y avisos se vean iguales.
- **Límites que no cambian:** botones de al menos 56 dp, texto de al menos 20 sp, contraste WCAG AA, al 200 % de fuente sin cortarse, claro y oscuro, y las reglas 2, 4 y 12 de `CRITICAL.md`. Premium aquí significa menos cosas por pantalla, más aire y una jerarquía clara, no más adornos.
- **Antes de implementarlo:** JC manda sus ideas de UX/UI y se elige el tono (por ejemplo cálido y editorial, o limpio y neutro). Cursor no debe tocar los valores de color de la marca sin decisión.

## 2026-12-04 — Decisiones de JC tras la revisión del PM

- **Teléfono y Ayuda:** se quedan como están, el familiar puede quitarlos sin aviso extra ni acceso fijo a emergencias (JC; el PM había propuesto un aviso con PIN y un acceso fijo, y JC lo descartó). Sigue valiendo lo ya hecho: si Ayuda no está en el inicio, queda un botón para abrir los ajustes, y un número de emergencia que llama no se silencia. La regla 4 de `CRITICAL.md` queda como la dejó Cursor. Riesgo aceptado por JC: sin el botón Teléfono, desde Nonno no se marca.
- **Tamaño del texto:** tope de 2× al producto del tamaño del teléfono por el de Nonno. Hay que probar PIN, Ayuda, SOS y ambos inicios con el máximo, en pantalla chica. Quedó en `cappedFontScale`: el producto no pasa de 2.
- **Reloj y fecha en el Clásico:** entran en el 1.0, grandes y legibles. Es el mismo reloj del Básico (`HomeClock`): hora, día y fecha en líneas separadas, sobre un fondo sólido si hay foto.
- **Gestos extra del Clásico (y el buscador):** después del 1.0. En el 1.0 solo está deslizar entre pantallas, el arrastre y la pulsación larga. Esto reemplaza el «Pendiente de JC» de la entrada de gestos del 2026-12-04; las tres condiciones del PM siguen valiendo para cuando se hagan.

## 2026-12-04 — La capa de UX/UI con tokens entra en el 1.0

- **Decisión (JC):** el orden visual y los tokens de diseño (ver «Dirección de UX/UI» arriba) entran en el 1.0, no después.
- **Alcance para el 1.0 (propuesta PM, JC la ajusta):** escala de espaciado, radios, elevación, escala tipográfica y color por rol en `ui/theme`, más los componentes comunes (botón, tarjeta, fila con interruptor, encabezado de pantalla, diálogo) aplicados a todas las pantallas. Se conserva la paleta de marca y no cambia el comportamiento de ninguna función.
- **Orden:** primero el tope de texto y el reloj del Clásico; después los tokens, en un solo cambio por pantalla y con pruebas de capturas en 100 % y 200 % de fuente, claro y oscuro, en es, en y pt-BR.
- **Efecto en el plan:** suma unos días a la fase 3 (termina hacia el 20 de dic). Si se corre, la fase 4 (pruebas) se mueve esa misma cantidad; las fechas del 1.0 siguen siendo estimaciones.
- **Pendiente de JC:** sus ideas concretas de UX/UI y el tono visual. Mientras tanto Cursor aplica el tono actual (crema y navy, cálido y legible) y no inventa estilos nuevos.

## 2026-12-04 — Opciones del familiar: visual, agrupada, con ejemplos y avisos

- **Pedido (JC):** el menú de Opciones debe ser más visual y explicativo, con un token de superficie para agrupar, componentes reutilizables por escenario, superficies con degradados ligeros si hacen falta, ejemplos y explicaciones en cada elemento, avisos para que no demanden, y un interruptor por sección para navegar mejor.
- **Punto de partida (PM, leyendo `OptionsScreen.kt`):** una sola lista larga de unas once secciones, casi todas con `WideButton` iguales. No se distingue lo que se prende de lo que abre otra pantalla ni de lo peligroso, y casi no hay explicación.
- **Secciones plegables:** cada sección es un encabezado tocable (ícono, título, una línea de resumen del estado actual como «Simple · texto normal», y flecha). Se abre una a la vez; al entrar, todas cerradas salvo la que se acaba de usar. Mínimo 56 dp, TalkBack anuncia «expandido/contraído», y nada importante (avisos, permisos que faltan) queda escondido: si algo falla, el resumen de la sección lo muestra con una marca visible. Agrupación propuesta para el 1.0: **Inicio y apariencia** (modo, pantallas, apps fijas, botones, foto, tema, tamaño del texto), **Apps** (permitidas, nuevas, que piden PIN, orígenes desconocidos), **Llamadas** (silenciar, números, siempre suenan, registro), **Entrega**, **Familia y PIN**, **Permisos y estado** (permisos, apps por defecto, avisos legales).
- **Tokens de superficie (se suman a los de la entrada de UX/UI):**
  1. `surface`: fondo de la pantalla.
  2. `surface-group`: tarjeta que agrupa las opciones de una sección; puede llevar un degradado vertical muy leve (cambio de luminosidad de pocos puntos, siempre dentro del contraste AA); en oscuro, un tono de superficie plano sin degradado.
  3. `surface-selected`: opción elegida (borde más grueso y relleno, nunca solo color).
  4. `surface-info`: bloque de explicación y ejemplo, tinte azul suave.
  5. `surface-warning`: aviso y descargo, tinte del color de aviso `#FFD166` con ícono y texto, no solo color.
  6. `surface-danger`: acciones destructivas (quitar emparejamiento, borrar foto, terminar la ventana).
  7. `surface-raised`: diálogos y hojas, con la elevación más alta.
- **Componentes reutilizables (uno por escenario):** `OptionsSection` (encabezado plegable), `OptionGroup` (usa `surface-group`), `SwitchRow` (título, una línea de qué hace, interruptor), `ChoiceCards` (selector visual con un dibujo pequeño: Simple y Clásico, cuadrículas, tema), `ValueRow` (etiqueta, valor actual y flecha, abre otra pantalla), `ActionRow` (acción puntual), `InfoNote` (explicación más «Ejemplo:»), `DisclaimerNote` (aviso), `DangerAction`, `StatusChip` (permiso: concedido, falta, no disponible). Todas respetan 56 dp, 20 sp, 200 % de fuente, claro y oscuro, TalkBack, es/en/pt-BR.
- **Cada elemento tiene tres cosas:** qué hace en una frase, un ejemplo concreto («Ejemplo: si activas esto, una llamada naranja suena sin sonido, pero queda en perdidas») y, si corresponde, su límite. Los ejemplos no usan números reales. Redacción simple, sin tecnicismos, sin prometer más de lo que Nonno hace (regla 11 de `CRITICAL.md`).
- **Avisos (la redacción final la revisa un abogado antes de publicar; el PM no da asesoría legal):**
  1. **General, en «Avisos legales» de Opciones y en el consentimiento del emparejamiento:** Nonno es una herramienta de ayuda y no garantiza detectar, silenciar ni bloquear estafas, llamadas o apps; no reemplaza el cuidado de la familia ni a los servicios de emergencia; el software se entrega «tal cual» y sin garantía, como dice la licencia GPL-3.0 (en la versión de Play, según los términos de Play).
  2. **Llamadas:** el puntaje puede equivocarse. Una llamada legítima puede avisarse o silenciarse, y una fraudulenta puede sonar. Contactos, números «siempre suenan» y emergencias no se silencian. Los números ocultos no se ven.
  3. **Apps:** un launcher solo oculta; no impide instalar ni cierra otras apps. Quitar usa el desinstalador de Android.
  4. **Ubicación y mensajes:** solo al pedir ayuda, aproximada, y la persona pulsa Enviar; Nonno no envía nada solo.
  5. **Ventana de entrega:** baja el puntaje; no garantiza que la llamada sea de un repartidor, y un repartidor nunca pide claves.
  6. **PIN y recuperación:** si se pierden el PIN y el código, la única salida es borrar los datos de Nonno.
  7. **Quitar Teléfono o Ayuda del inicio:** aviso breve de que, sin ese botón, desde Nonno no se marca (JC decidió no pedir confirmación extra; el aviso es informativo, no un paso más).
- **Lo que se mantiene:** el orden, nombres y comportamiento de cada función; solo cambia cómo se presentan y se agrupan. Nada de esto abre la puerta a gestos ni a funciones nuevas.
- **Pendiente de JC:** el correo de contacto para `PRIVACY.md` y `SECURITY.md`, y quién revisa los avisos (abogado) antes de publicar. Hasta entonces los textos son borradores.

## 2026-12-04 — El texto grande no puede romper la grilla del Clásico (corrige una línea anterior)

- **Problema (capturas de JC en el emulador, 4 columnas con texto grande):** los nombres se parten a media palabra («Phon / e», «Phot / os», «Mes / sag…»), se cortan con «…» y la fila de arriba queda con texto y sin íconos. Se ve roto y rompe las reglas 2 y 12 de `CRITICAL.md` y la decisión de «líneas enteras, sin cortar palabras».
- **Causa:** `ClassicHome.kt` calcula las columnas solo con la elección del familiar (`fixedLayout.columns`, `pageLayout.columns`) y se decidió que «el tamaño del texto no cambia la grilla». Eso queda **reemplazado**.
- **Decisión (JC, 2026-12-04):** las columnas que se muestran son el menor de la elección del familiar y las que caben sin partir palabras. Se calcula con el ancho disponible, el `fontScale` efectivo y el nombre más largo. Si no caben 4, se muestran 3, 2 o 1; si hacen falta más filas, se desplaza. La elección del familiar no se borra: se respeta cuando cabe.
- **Reglas del nombre:** nunca se parte una palabra a media palabra; hasta dos líneas; si una palabra sola no cabe en el ancho de la celda, se reduce a una columna menos y no el tamaño de letra (el mínimo es 20 sp). Nunca «…» en el nombre de una app: si no cabe, menos columnas.
- **Íconos:** el ícono siempre se ve. Si la celda es muy angosta, el ícono se achica hasta 48 dp antes de quitar columnas.
- **Mismo criterio** para la zona de apps fijas y para el Básico (dos botones por fila: a texto grande pasa a uno).
- **Prueba obligatoria:** capturas del inicio Clásico y Básico con fuente 100 %, 150 % y 200 %, tamaño de Nonno normal y máximo (tope 2×), en pantalla chica (≈ 360 dp de ancho), en en, es y pt-BR. Nombres de prueba: «Phone», «Messages», «Photos», «Mensajes», «Fotografias», «Configurações». Sin palabras partidas ni «…».

## 2026-12-04 — Tokens y Opciones, cómo quedaron en el código

- **Tono:** se aplicó el tono actual (crema y navy). No se inventó una paleta nueva. Las ideas visuales concretas de JC siguen pendientes; esto no las cierra.
- **Escala de espaciado:** 4, 8, 12, 16, 24, 32 y 48, solo para huecos y relleno. Quedan fuera, con nombre propio, porque una regla del producto ya los pide o porque no son un hueco: el toque de 56 dp, el ícono de 64 dp (el mínimo de 48 dp sí está en la escala), la tecla del PIN y la fila de botones del inicio de 72 dp, el mosaico mínimo de 112 dp, el QR de 240 dp, y el trazo de 2 dp. El dibujo de la cuadrícula usa 6 dp y 22 dp, y la marca de arrastre 3 dp: son el dibujo, no un margen.
- **Ajustes al pasar a la escala:** el relleno de pantalla que era 20 dp pasó a 24. El dibujo del logo que era 36 dp pasó a 32. La esquina de la hoja que era 28 dp pasó a 24. Una estimación interna de desplazamiento que era 10 dp pasó a 12. El comportamiento de cada función no cambia.
- **Radios:** 24 para botones y tarjetas, 12 para campos y notas, 16 para el ícono del inicio. **Elevación:** plana, o 4 dp y solo en claro. En oscuro una superficie levantada cambia de tono y no dibuja sombra.
- **Superficies:** el grupo en claro es un degradado vertical muy leve (crema hacia un crema más bajo). En oscuro es un tono plano. Selección, info, aviso, peligro y levantada tienen color propio y el texto sigue en navy o crema para mantener contraste.
- **Opciones:** seis secciones, una abierta a la vez. Al entrar están todas cerradas. Si se abre otra pantalla (números, apps, botones), esa sección sigue abierta al volver. TalkBack anuncia expandido o contraído. Si hay apps nuevas esperando, o falta un permiso o un rol, el resumen de la sección cerrada dice que hay que mirarla, con texto y no solo color.
- **Teléfono y Ayuda** siguen pudiendo quitarse. El aviso es informativo. No hay confirmación extra, ni gestos nuevos, ni buscador, ni `setRejectCall(true)`, ni permiso de Internet, ni analítica.
- **Avisos y ejemplos:** borrador en `docs/TEXTOS-REVISION.md`, en español, para JC y un abogado. Los campos «JC to confirm» de `PRIVACY.md` y `SECURITY.md` no se tocaron.

## 2026-12-04 — Revisión del PM: entrega de Cursor (grilla, tokens, Opciones)

Revisado sobre `0b3edf7` (commits `3b3515c`, `90a1c70`, `71f173c`, `9658172`, `0b3edf7` después de `436ec9c`). Cambios sin commitear: solo `docs/PLAN.md` (una línea del PM). No se hizo push.

**Verificado (leído en el código o corrido por el PM):**

- **Build:** `./gradlew testPlayDebugUnitTest lintPlayDebug assemblePlayRelease assembleFossRelease` termina en BUILD SUCCESSFUL. 93 tests, 0 fallos, 0 omitidos (el resultado de tests salió de la caché de Gradle: mismas entradas que la corrida de Cursor). Lint: «No issues found». Los dos APK release se generan sin firmar (`app-play-release-unsigned.apk`, `app-foss-release-unsigned.apk`).
- **Grilla:** `ClassicHome.kt` ya no usa `fixedLayout.columns` directo. `visibleColumns()` (`home/GridColumns.kt`) toma el menor entre la elección del familiar y las columnas que caben sin partir palabras, con el ícono encogiendo de 64 a 48 dp antes de quitar columnas. Se usa en la zona fija y en las páginas del Clásico, y en el Básico (`TileGrid`, hasta 2 columnas, 24 sp). El nombre va a 2 líneas, `maxLines = 2`, sin guiones y con salto que no parte palabras; `overflow = Clip`, sin «…». La elección del familiar no se borra.
- **Tope 2×:** `FontScale.kt` (`cappedFontScale`, tope `MAX_FONT_SCALE = 2f`) y `Theme.kt` (`NonnoThemeFrom` lo aplica con `LocalDensity`). Hay `FontScaleTest`.
- **Reloj y fecha en el Clásico:** `HomeClock` se usa en el Básico y en el Clásico (`HomeScreen.kt`).
- **Tokens y superficies:** `ui/theme/Tokens.kt` (espaciado 4–48, radios, elevación plana/4 dp, trazo), `Surfaces.kt` (claro con degradado, oscuro plano), `Type.kt`, `Color.kt`. Casi sin valores sueltos: los `dp`/`sp` fuera de los tokens son 56 dp, 72 dp (tecla PIN y fila del editor), 112 dp (mosaico), 240 dp (QR), 6/22 dp en el dibujo de la cuadrícula de Opciones, 3/6 dp en la marca de arrastre y 6 dp de relleno sobre foto. No hay `Color(0x…)` fuera de `theme/`.
- **Componentes:** `ui/NonnoComponents.kt` tiene OptionsSection, OptionGroup, SwitchRow, ChoiceCards, ValueRow, ActionRow, InfoNote, DisclaimerNote, DangerAction y StatusChip.
- **Opciones:** seis secciones colapsables, una abierta a la vez (`openSection`), con resumen. Textos en en, es y pt-BR: 359 / 358 / 358 `<string>`; la única diferencia es `app_name` (`translatable="false"`). Son 7 avisos `notice_*` en los tres idiomas y los ejemplos usan el prefijo `example_prefix` en los tres.
- **Reglas:** el manifiesto no tiene INTERNET ni Accessibility, NotificationListener ni READ_CALL_LOG (permisos: notificaciones, arranque, ubicación aproximada, contactos). `NonnoCallScreeningService` usa `setRejectCall(false)` y `setDisallowCall(false)`; silenciar solo con opt-in. Phone y Help se quitan sin confirmación extra. `PRIVACY.md` y `SECURITY.md` existen con `[… JC to confirm]` en el contacto.

**Observado (riesgos, nada bloquea compilar):**

1. **Las columnas se calculan con un modelo, no con medida real.** `visibleColumns` estima el ancho del texto como largo × tamaño × escala × 0,51 (medido sobre Atkinson: «Messages» ≈ 0,53, «delivery» ≈ 0,40). El 0,55 con 4 dp de margen bajaba una fila de 4 a 3 en un teléfono de 411 dp, después del relleno. Un nombre de una sola palabra más ancho que una columna sola sigue dejando `visibleColumns` en 1 y el texto se recorta (`Clip`) en vez de partirse: con 200 % en 320 dp es posible. La fila fija acepta tantos lugares como dibuja, no los de la opción si la pantalla entra menos.
2. **Las pruebas de la grilla cubren «Phone», «Messages», «Fotografias» y «Configurações»** a 320/360/411 dp y 100/150/200 %. Faltan «Photos» y «Mensajes» del pedido. Son pruebas de la fórmula; no hay prueba de pantalla ni capturas en el repo (no hay PNG nuevos). Cursor dice haber mirado el emulador y lo anotó en `NEXT.md`, pero no dejó rutas de capturas.
3. ~~**`HomeTilesScreen.kt` (editor de botones del inicio) sigue con `maxLines` 1–2 y `Ellipsis`** en cuatro textos (líneas ~305, 327, 347, 387). Es una pantalla del familiar, no del mayor, pero rompe «sin “…”» si se interpreta para toda la app. Lo mismo `NonnoScreen.kt:118` (título del encabezado, 1 línea con «…»).~~ _(Desfasado, 2026-12-06: `HomeTilesScreen.kt` ya no tiene `Ellipsis`. Queda uno en `NonnoScreen.kt:~129`, la etiqueta de botón, y `maxLines = 1` en `NonnoComponents.kt:~533`. Ver la revisión del design system.)_
4. **Copy con afirmaciones fuertes** (ver lista abajo): «un repartidor nunca pide claves» (absoluto) y «una llamada naranja suena sin sonido, pero queda en perdidas» (depende del teléfono; sigue sin probarse en un teléfono real, ver PLAN §13).
5. **No se probó:** teléfono físico, llamada real, contraste con medidor, Opciones en oscuro y en pt-BR, cada sección abierta en los tres idiomas, TalkBack con gestos. Esto lo dice Cursor y el PM lo confirma: no hay evidencia en contra ni a favor.

**Copy nuevo para que JC (y un abogado) revise antes de publicar** (todo en `strings.xml` de los tres idiomas; borrador en `docs/TEXTOS-REVISION.md`): `notice_general`, `notice_calls`, `notice_apps`, `notice_location`, `notice_delivery`, `notice_pin`, `notice_home_buttons`, más los `example_*` y los textos de `PRIVACY.md` y `SECURITY.md`. Puntos concretos: (a) `notice_delivery` «un repartidor nunca pide claves» → suavizar a «normalmente no»; (b) `notice_calls` en es: «los números de siempre suenan» se lee raro, mejor «los números marcados para que siempre suenen»; (c) `example_silence` promete que la llamada «queda en perdidas»; (d) `notice_general` dice «tal cual, sin garantía, bajo GPL-3.0» y que la versión Play sigue los términos de Play: validar con un abogado.

**Pendiente que requiere a JC:** correo de contacto de `PRIVACY.md` y `SECURITY.md`; revisión legal de los avisos; tono visual (se dejó crema y navy); probar en el teléfono de los papás con 100/150/200 % y nombres largos; confirmar si se commitea la línea del PM en `PLAN.md`; push (nadie lo ha hecho).

**Documentación desfasada (anotado, no reescrito):** `NEXT.md` § «Estado actual» sigue diciendo «2026-12-03, último commit `ca281cf`» (hoy `0b3edf7`); `PLAN.md` línea ~410 dice que `PRIVACY.md` y `SECURITY.md` «todavía no existen» y la línea ~521 los deja sin marcar, y ya existen como borrador; `PLAN.md` §13 (Roadmap) no refleja los tokens ni Opciones como hechos en código.

## 2026-12-06 — Observado (Cursor): design system y otros cambios, sin registrar por él

Cursor no tocó `DECISIONS.md` en esta ronda. Todo lo siguiente está **sin commitear** (último commit sigue siendo `0b3edf7`, 2026-12-04 13:28 hora de Chile) y fue visto por el PM en el código; ninguna decisión de JC lo respalda todavía, salvo lo que dice cada punto.

- **Design system, carpeta nueva `Nonno Launcher Design System/` en la raíz del repo (sin commitear):** 178 archivos, 1,7 MB. Kit en HTML/JSX con `tokens/*.css`, `guidelines/*.html`, `components/*` (ScreenHeader, Button, BackButton, HelpDoor, Note, Chip, Sheet, Field, Choice, SwitchRow, Section, ValueRow, ListRow, Keypad, PinMask, Code, QrBlock, Clock, Tile, HomeIcon, Dock, Slot, PageDots, Backdrop, Screen, Notification, Glyph, AppMark), `ui_kits/nonno-app/index.html` (teléfono navegable con las 19 pantallas S-), `readme.md`, `SKILL.md`, `BUILD_PROMPT.md`, la fuente y su OFL, íconos y `uploads/` (el brief en PDF y una captura). Es una propuesta de diseño, no código de la app. No es una galería Compose: en el código no hay `@Preview`.
- **Brief de UX:** `design/nonno-ux-brief.pdf` y `design/build_ux_brief.py` (nuevos) y `docs/UX-RECOMPOSITION.md` (nuevo): tabla por pantalla S- de qué se queda, cambia, se funde o es nuevo.
- **Reglas nuevas en el kit, no decididas por JC:** «etiquetas de botón en una línea»; los ejemplos empiezan por «Por ejemplo,» (la app sigue con «Ejemplo:»); Teléfono en verde de acción (en el código ya: `TileTone.ACTION`); reloj 72 y fecha 28 en el Básico; el color nunca es la única señal.
- **Dos flags apagados, `UxFlags.kt`:** `quietHomeRows` (filas tranquilas con Entrega, Espacio y Ayuda bajo la grilla) y `deliveryConfirm` (elegir la duración y confirmar). Cambian una regla roja; siguen apagados hasta que JC los confirme.
- **Entrega abierta como banner ancho en el Básico (activo, sin flag):** `BasicHomeLayout.kt` (`placeBasicHome`), con `BasicHomeLayoutTest`. Nuevo comportamiento visible: cuando la ventana de entrega está abierta, el botón sale de la grilla y se vuelve una fila ámbar arriba.
- **Componentes y tokens:** `NonnoComponents.kt` pasó de 443 a 858 líneas; `Tokens.kt` suma `Measure` (touch 56, key 72, icon 64, iconMin 48, logoPlate 48, tileMin 112, row 72, mark 32, qr 240) y `Radius.label` 8; `Type.kt` suma `NonnoType` (clock, clockCompact, date, title, label, button, body, help, iconName, code: 10 roles, no 6); `Color.kt` suma `ScrimLight` y `ScrimDark`.
- **Comportamiento del launcher (`MainActivity.kt`, `AndroidManifest.xml`, `NonnoNavHost.kt`):** si Nonno no es la raíz de la tarea se cierra (`finishAndRemoveTask`); `clearTaskOnLaunch` y `excludeFromRecents` en la actividad; `onNewIntent` con HOME vuelve a la grilla; `BackHandler` traga el Atrás en el inicio. Motivo en el código: la pantalla «elegir app de inicio» dejaba un segundo Nonno apilado.
- **Arrastre del Clásico (`HomeTiles.resolveDrop`):** si el dedo está dentro de la banda fija gana la banda, incluidos sus huecos; con prueba nueva en `HomeTilesTest` (+52 líneas).
- **Copy:** unas 100 claves nuevas o cambiadas en los tres idiomas (423 / 422 / 422; la única diferencia es `app_name`). Textos más cortos; avisos de llamada con título por nivel («Esperada», «Aviso», «Alerta», «Riesgo»); notificación de app con el nombre; «Muestra un aviso al abrirse» en vez de «Al abrirla pide el PIN» (coincide con la decisión: el aviso no bloquea ni pide PIN); «Esto no llama a emergencias.» en SOS.
- **Copy marcado en `TEXTOS-REVISION.md` que NO se resolvió:** `notice_delivery` («un repartidor nunca pide claves»), `notice_calls` es («los números de siempre suenan»), `example_silence` («queda en perdidas»), y el nuevo `ban_summary` repite «Queda en las perdidas». `call_warning_green` también dice «Un repartidor nunca pide claves ni códigos».

## 2026-12-06 — Revisión del PM: design system (2026-12-06)

Estado: ~~`HEAD` = `0b3edf7`; 36 archivos modificados y 7 nuevos **sin commitear**~~ _(desfasado el 2026-12-07: todo quedó en el commit `c1efbde`)_; texto original: `HEAD` = `0b3edf7`; 36 archivos modificados y 7 nuevos **sin commitear** (código, strings, manifiesto, el kit, `UX-RECOMPOSITION.md`, el brief). Mis docs (`DECISIONS.md`, `NEXT.md`, `PLAN.md`) siguen sin commitear e intactos; `PRIVACY.md`, `SECURITY.md` y `TEXTOS-REVISION.md` están commiteados y sin cambios. No hay push.

**Verificado:**

- **Build:** `./gradlew testPlayDebugUnitTest lintPlayDebug assemblePlayRelease assembleFossRelease --rerun-tasks` → BUILD SUCCESSFUL en 1 min 25 s, 136 tareas ejecutadas (ninguna de caché). 99 tests, 0 fallos, 0 errores, 0 omitidos (eran 93; sube por `BasicHomeLayoutTest` y el test nuevo de `HomeTilesTest`). Lint: «No issues found». APK release play y foss sin firmar. Log: `/tmp/nonno_check3.log`.
- **Manifiesto:** sin INTERNET; permisos: notificaciones, arranque, ubicación aproximada, contactos. Sin Accessibility, NotificationListener ni READ_CALL_LOG.
- **Llamadas:** el servicio sigue con `setRejectCall(false)`; los cambios de llamadas son solo de texto de la notificación (título por nivel).
- **Strings:** en 423, es 422, pt-BR 422; solo falta `app_name`, que no se traduce. Plurales 1/1/1.
- **Tokens frente a lo acordado:** espaciado 4/8/12/16/24/32/48 (`Space`), radios 24/12/16/8, 2 elevaciones (plana y 4 dp), 7 superficies en `Surfaces.kt` (screen, group con degradado suave en claro y plano en oscuro, selected, info, warning, danger, raised), color por rol en `Color.kt` y `Theme.kt`, 56 dp (`Measure.touch`), texto mínimo 20 sp (`Type.kt`), tope 2× (`FontScale.kt`, sin cambios).
- **Grilla:** `GridColumns.kt` sin cambios; nombres del Clásico en 2 líneas con `Clip`. Ya no hay `Ellipsis` en `HomeTilesScreen.kt`.
- **Phone y Help** siguen removibles; el editor muestra una nota informativa, sin confirmación extra: coincide con la decisión de JC.

**Observado (desvíos y riesgos):**

1. **Valores sueltos que quedan fuera de los tokens.** `20.dp` (`NonnoComponents.kt:433,702,740`, `NonnoScreen.kt:105`), `10.dp` y `40.dp` (`NonnoComponents.kt:707,846`), `6.dp` (`NonnoScreen.kt:107`, `OptionsScreen.kt:1084-1095`), `14.dp` (`ClassicHome.kt:376`), `28.dp` y `RowMark = 40.dp` (`HomeScreen.kt:82,448`), `2.dp` (`HomeScreen.kt:816`), `3.dp`/`6.dp` (`HomeTilesScreen.kt:326`). No hay `Color(0x…)` fuera de `theme/`. No medí contraste con una herramienta.
2. **Más de 6 estilos de texto.** `NonnoType` tiene 10 roles; el kit habla de seis; la decisión original era una escala de 6. No es un fallo, pero la cifra está desfasada.
3. **Etiqueta de botón con «…».** `NonnoScreen.kt:~129` (`maxLines = 1`, `softWrap = false`, `Ellipsis`): a 200 % un botón largo puede cortarse con «…». Es el único `Ellipsis` que queda. `StatusChip` (`NonnoComponents.kt:~533`) usa `maxLines = 1` sin `Ellipsis`, y ahí el texto podría recortarse. Sin prueba de pantalla.
4. **Comportamiento del launcher.** `BackHandler` que traga el Atrás en el inicio, `excludeFromRecents`, `clearTaskOnLaunch` y `finishAndRemoveTask()` cuando no es la raíz de la tarea. Sin tests y sin verificar en teléfono ni emulador. CRITICAL 3: el cambio de launcher desde Ajustes de Android no depende de esto, pero hay que probar que Nonno no se cierre solo.
5. **Copy:** el de `TEXTOS-REVISION.md` (entrega, llamadas es, silenciar) no se resolvió. `ban_summary` suma «Queda en las perdidas». `sos_no_helper_body` dice «Mientras tanto, usa Teléfono para llamar»: si el familiar quitó Teléfono del inicio, la frase queda falsa (CRITICAL 11, honestidad).
6. **Kit y app divergen.** El kit propone «Por ejemplo,» y la app dice «Ejemplo:». El kit dice «sin degradados» pero el grupo de Opciones los usa (decisión de JC: ligero en claro). El kit es HTML; no hay galería ni `@Preview` en Compose.
7. **La carpeta `Nonno Launcher Design System/`** (nombre con espacios, 178 archivos, con un PDF del brief y una captura en `uploads/`) está en la raíz de un repo GPL público y sin ignorar. Decidir dónde vive antes de commitear. _(Decidido el 2026-12-07: `design/system/`, ver la entrada «Kit de diseño en `design/system/`».)_
8. **No se probó:** nada de esta ronda corriendo la app (ni emulador ni teléfono), ni contraste, ni oscuro, ni pt-BR, ni cada pantalla a 200 %. No comparé las 19 pantallas S- una a una con el código.

**Decisiones de JC pendientes por esto:** `quietHomeRows` y `deliveryConfirm` (hoy apagados); banner de entrega abierta en el Básico (hoy activo); verde de acción solo para Teléfono; ~~dónde vive el kit~~ _(decidido el 2026-12-07: `design/system/`)_; «Ejemplo:» frente a «Por ejemplo,».

## 2026-12-07 — Observado (Cursor): commit `c1efbde` y cambios de la ronda

Cursor y JC no registraron estos puntos en `DECISIONS.md` (sí actualizaron dos líneas existentes: la de «Pantalla del clásico», tachada con nota, y mi punto 1 de la revisión del 2026-12-04, que ahora cita 0,51).

- **Todo se commiteó en un solo commit**, `c1efbde` (2026-12-07 09:00, hora de Chile, firmado `-s`, co-autor Cursor): «feat: recompose screens so the home and the helper read at a glance». Mezcla código, strings, docs, el kit (`Nonno Launcher Design System/`, 178 archivos, con `uploads/` y el PDF del brief), `design/nonno-ux-brief.pdf` y `design/build_ux_brief.py`. No se separó `feat:` de `docs:` ni se sacó el kit. Sin push.
- **Pantalla del clásico: columnas en vez de forma.** `PageColumns` (`FamilySettings.setPageLayout(PageColumns)`): el familiar elige el número de columnas, hasta 4, y cada pantalla lleva las filas que quepan; ya no es una `FixedLayout`. El valor guardado se lee con `PageColumns.fromStored` (si queda un valor viejo, no lo verifiqué). Nuevo: `discardEmptyTail` y `classic_pages_full` («Ya tienes el máximo de pantallas…»).
- **Fijas dibujan solo los lugares que caben.** `FamilySettings.noteClassicPlaces` y `HomeTiles.releaseExtraPins`: si la fila fija dibuja menos lugares que la opción, las apps fijas de más vuelven a una pantalla. Es una escritura en los datos del familiar disparada por el ancho de pantalla o la escala de texto; hay que mirar que no quite íconos de la fija al rotar o cambiar el texto.
- **Arrastre del Clásico:** al soltar sobre la banda fija gana la banda (ya observado); el borde izquierdo o derecho de una fila gira la página (`ClassicEdge`, `ClassicPageEdgeTest`: borde, hueco sobre el muelle, bajo la fila levantada, el muelle y el medio no giran). Es un gesto de arrastre, solo con el bloqueo apagado.
- **`LABEL_EM` baja de 0,55 a 0,51 y `LABEL_SAFETY_DP` de 4 a 0** (`GridColumns.kt`): con 360 dp y 100 %, «Messages» pasa de 3 a 4 columnas; con 1,5× en 411 dp, «Messages» pasa de 2 a 3 y «Configurações» de 1 a 2. `GridColumnsTest` se actualizó a esos valores y suma «Messages», «Phone», «Photos» a 363 dp. El comentario del código dice que 0,51 «sigue por encima» de «Messages» (≈ 0,53), lo que no es cierto: 0,51 < 0,53. Es un promedio por letra; no medí el ancho real.
- **`CLAUDE.md` reescrito y sin commitear** (se ve en `git status`): títulos de arquitectura, notas de lint (`MissingTranslation` y `HardcodedText` son errores, `allWarningsAsErrors`), `minSdk` 26, «Current behavior (keep consistent)», y menciona el kit y `UxFlags`.
- **Sin cambio desde el 2026-12-06:** `MainActivity`/manifiesto, `sos_no_helper_body`, `NonnoType` (10 roles), los dp sueltos, el copy de `TEXTOS-REVISION.md` (salvo una línea de la grilla) y el `Ellipsis` de `NonnoScreen.kt:129`.

## 2026-12-07 — Revisión del PM: ronda 2026-12-07

**Build (log `/tmp/nonno_check4.log`; `/tmp/nonno_check4b.log` para las dos release):**

- `./gradlew cleanTestPlayDebugUnitTest testPlayDebugUnitTest lintPlayDebug assemblePlayRelease assembleFossRelease` → **BUILD FAILED en 1 min 4 s**, en `:app:lintPlayDebug`, con 3 errores.
- Tests: 110, 0 fallos, 0 errores, 0 omitidos (eran 99).
- Lint, 3 errores: (1) `ClassicHome.kt:102` `ModifierParameter` (el `modifier` debe ser el primer parámetro opcional, hoy va tras `onDiscardEmptyTail` y `onPlaces`); (2) `values-es/strings.xml:269` y (3) `values-pt-rBR/strings.xml:269` `MissingQuantity`: el plural `classic_page_columns` no define `many`. El plural de en es correcto con `one` y `other`.
- Como lint abortó, corrí `./gradlew assemblePlayRelease assembleFossRelease` aparte: BUILD SUCCESSFUL, APK release sin firmar de play y foss. Es decir, lo único roto es lint (y CI corre lint, así que el commit `c1efbde` fallaría en CI). No corrí `lintFossDebug`.
- Árbol: limpio salvo `CLAUDE.md`. Mis entradas siguen en `c1efbde`, sin pérdidas; dos líneas de ellas las ajustó Cursor o JC (ver arriba).

**Resuelto frente a la ronda anterior:**

- Todo está commiteado (aunque en un solo commit).
- La línea de «Pantalla del clásico» en `DECISIONS.md` ya no contradice el código.
- Tests para «Messages», «Phone» y «Photos» a 363 dp. Faltan «Mensajes» y «Fotografias» a 363 dp.

**No resuelto:**

1. `MainActivity.kt` (`finishAndRemoveTask()`), `AndroidManifest.xml` (`clearTaskOnLaunch`, `excludeFromRecents`) y el `BackHandler` de `NonnoNavHost.kt`: sin cambios ni pruebas. Riesgo que queda: que Nonno se cierre solo, que el recientes no lo muestre y que el Atrás en el inicio no haga nada. `CLAUDE.md` ahora lo documenta como comportamiento («Back there does nothing»), no como excepción.
2. `sos_no_helper_body` (en/es/pt-BR, `SosScreen.kt:43`): sigue diciendo «usa Teléfono para llamar»; falso si Teléfono está quitado (CRITICAL 11).
3. ~~El kit sigue en la raíz, ahora commiteado, con `uploads/nonno-ux-brief.pdf`, `uploads/nonno-wordmark-n-escudo.jpg` y `uploads/pasted-1796599433557-0.png`, en un repo público.~~ _(resuelto el 2026-12-07 en `d9f9b65`)_
4. `NonnoType` sigue con 10 roles (`Type.kt`) frente a los 6 acordados.
5. dp sueltos que quedan: `NonnoComponents.kt:433,702,707,740,850`, `NonnoScreen.kt:105,107`, `HomeTilesScreen.kt:312-313`, `HomeScreen.kt:82,456,714,824`, `OptionsScreen.kt:1074-1130` (6 y 22 dp), `ClassicHome.kt` (0 dp). `RowHeight`/`KeyHeight` 72 dp tienen su `Measure.row`/`Measure.key` sin usar.
6. Copy de `TEXTOS-REVISION.md`: `notice_delivery`, `notice_calls` es, `example_silence`, `ban_summary` y `call_warning_green` sin cambiar.
7. Puntos suspensivos: `Ellipsis` en `NonnoScreen.kt:129` (etiqueta de botón, una línea). `StatusChip` (`NonnoComponents.kt:533`) y `HomeScreen.kt:463` con `maxLines = 1` y `softWrap = false` sin `Ellipsis`: se pueden recortar. En el editor de botones del familiar no queda ninguno.

**Contra CRITICAL y decisiones fijas:** manifiesto sin INTERNET y sin Accessibility, NotificationListener ni READ_CALL_LOG (permisos: notificaciones, arranque, ubicación aproximada, contactos). `setRejectCall(false)`. Tope 2× en `FontScale.kt` sin cambios. Strings: en 413, es 412, pt-BR 412 (solo falta `app_name`, que no se traduce), pero el plural de es y pt-BR está incompleto para lint. La grilla sigue sin cortar palabras en teoría, con el riesgo de 0,51 descrito arriba.

**Riesgos nuevos:** (a) ~~lint rojo en el commit~~ _(resuelto el 2026-12-07 en `de005ac`: lint pasa; ver la revisión posterior);_ (b) `LABEL_EM` 0,51 por debajo de lo medido para «Messages», sin prueba en pantalla; (c) `releaseExtraPins` toca los datos del familiar según el ancho; (d) un commit grande que mezcla kit, docs y código, difícil de revertir por partes; (e) el kit, con PDF y captura, ya está en el historial local; sacarlo ahora implica reescribir historia, que no hago sin okay de JC.

**Pendiente de JC:** ~~autorizar el arreglo de lint (plural con `many`, orden del `modifier`),~~ _(hecho en `de005ac`)_  ~~decidir lo del kit (si va al repo o se saca antes del push),~~ _(va al repo en `design/system/`, `d9f9b65`)_ `quietHomeRows`, `deliveryConfirm`, banner de entrega abierta, verde de Teléfono, «Ejemplo:» frente a «Por ejemplo,», dejar o no el botón a 1 línea, corregir `sos_no_helper_body`, revisión legal del copy, y probar en teléfono con 100/150/200 %.

## 2026-12-07 — Observado (Cursor): arreglo de lint y cierre de huecos de seguridad (`de005ac`)

Commits después de `c1efbde`, ambos el 2026-12-07 09:17 (hora de Chile), firmados `-s`, co-autor Claude Opus 5.5. Sin push. Mis entradas de la ronda anterior en `DECISIONS.md` y `NEXT.md` siguen sin commitear.

- **`d7477e8` `docs:`** se commiteó la reescritura de `CLAUDE.md` (arquitectura, lint y warnings como error, `minSdk` 26, kit y `UxFlags`).
- **`de005ac` `fix: close safety gaps found in the code review`:** además del lint, cierra huecos que no estaban en `DECISIONS.md` con este detalle:

  1. **Llamadas, falla abierta (CRITICAL 5 y 6).** Si fallan el puntaje, el baneo, la agenda o el aviso, el servicio igual responde y la llamada suena (`runCatching` + `QuietChoice(RING)`). El aviso no se muestra a un contacto guardado, un número de «siempre suena» ni una emergencia (`warnsAbout`, con `CallWarningsTest`). Residual: si esa consulta falla, el código usa `getOrDefault(shown.first.warns)`, así que un contacto guardado podría recibir aviso. `setRejectCall(false)` no cambia.
  2. **PIN y código de recuperación: 5 fallos y espera creciente (CRITICAL 9, ahora en código).** `PinAttempts.kt` guarda los intentos aparte del hash (`nonno_pin_attempts`). Tras 5 fallos, 1 minuto; cada bloqueo siguiente duplica, hasta 30 minutos. El mismo candado vale para el PIN y para el recupero: durante la espera, el código de recuperación tampoco abre (el botón «Olvidé mi PIN» sigue visible; al enviarlo, si sigue bloqueado, vuelve el aviso `locked_until`). Un valor corrupto se lee como cero fallos. Texto nuevo `locked_until` en en/es/pt-BR (reemplaza `apps_locked`).
  3. **Apps nuevas.** El código de aprobación queda atado a cada app (`remember(packageName)`). El candado se refresca solo al vencer. Una app reinstalada vuelve a la cola (`known = present` en `reconcileApps`). El código de 6 dígitos acepta la ventana actual, la anterior y la siguiente (reloj del familiar adelantado). Tests en `AppSafetyTest` y `PairingCodesTest`.
  4. **Entrega.** «Abrir» usa la hora del toque, no la de componer la pantalla (`DeliveryScreens.kt`). Un enlace `nonno://delivery` solo alarga la ventana; uno más corto no la recorta (`DeliveryLinkActivity.kt`).
  5. **Lint.** `modifier` es el primer parámetro opcional en `ClassicHome.kt`. El plural `classic_page_columns` tiene `many` en es y pt-BR.

## 2026-12-07 — Revisión del PM: estado tras arreglo de lint (2026-12-07)

Revisado sobre `de005ac` (después de `c1efbde` y `d7477e8`). Sin commitear: solo `docs/DECISIONS.md` y `docs/NEXT.md` (mis entradas). Sin push.

**Build** (log `/tmp/nonno_check5.log`): `./gradlew cleanTestPlayDebugUnitTest testPlayDebugUnitTest lintPlayDebug assemblePlayRelease assembleFossRelease` → **BUILD SUCCESSFUL en 44 s**. 137 tareas (39 ejecutadas, 12 de caché, 86 al día). Tests: 118, 0 fallos, 0 errores, 0 omitidos (eran 110; la tarea de tests salió `FROM-CACHE`, el recuento incluye los tests nuevos de esta ronda). Lint playDebug: «No issues found» (0 errores, 0 avisos). APK release sin firmar de play y foss. No corrí `lintFossDebug`.

**Lint de la ronda anterior: resuelto.** `ClassicHome.kt`: `modifier` va antes de `onDiscardEmptyTail` y `onPlaces`. `classic_page_columns` define `one`, `many` y `other` en es y pt-BR.

**Pendientes abiertos, sin cambio en esta ronda:**

1. `MainActivity.kt` (`finishAndRemoveTask()`), `AndroidManifest.xml` (`clearTaskOnLaunch`, `excludeFromRecents`) y el `BackHandler` de `NonnoNavHost.kt`: sin pruebas en teléfono.
2. `sos_no_helper_body` (en/es/pt-BR, `SosScreen.kt:43`): sigue diciendo «usa Teléfono para llamar».
3. ~~El kit `Nonno Launcher Design System/` sigue en la raíz, commiteado, con `uploads/` (PDF del brief y una captura).~~ _(resuelto el 2026-12-07 en `d9f9b65`)_
4. Copy de `TEXTOS-REVISION.md` sin cambiar: `notice_delivery`, `notice_calls` es, `example_silence`, `ban_summary`, `call_warning_green`.
5. dp sueltos (mismos archivos que el 12-06 / ronda anterior).
6. `LABEL_EM` 0,51 en `GridColumns.kt` frente a «Messages» ≈ 0,53; el comentario sigue siendo incorrecto.
7. `NonnoType` con 10 roles; `Ellipsis` en `NonnoScreen.kt:129`.
8. `UxFlags.quietHomeRows` y `deliveryConfirm` siguen apagados.

**Contra CRITICAL y decisiones fijas:** manifiesto sin INTERNET ni Accessibility, NotificationListener o READ_CALL_LOG. `setRejectCall(false)`. Tope 2× sin cambios. Strings: en 413, es 412, pt-BR 412 (solo falta `app_name`, que no se traduce); los plurales de es y pt-BR ya incluyen `many`. La grilla sigue sin cortar palabras en teoría, con el riesgo de 0,51.

**Riesgos nuevos de `de005ac`:** (a) si falla la consulta de contactos o de lista blanca, un contacto guardado podría recibir aviso (`getOrDefault(shown.first.warns)`); (b) ~~el recupero del PIN no funciona mientras dura el bloqueo, hasta 30 minutos (CRITICAL 7: la salida definitiva sigue siendo borrar los datos de la app);~~ _(resuelto el 2026-12-07: el código de recuperación lleva su propio contador y su propia espera, y acertarlo quita el bloqueo del PIN)_; (c) ~~el código de aprobación vale 30 minutos (tres ventanas de 10).~~ _(resuelto el 2026-12-07: la ventana siguiente solo vale en el último minuto antes de que empiece; un código dura como mucho unos 21 minutos y siempre al menos 10, como dice la app)_ No se probó en teléfono.

**Estado del 1.0 (resumen, según código y docs; el detalle está en `NEXT.md`):** en código están el inicio Básico y Clásico, tokens, Opciones, filtro de llamadas que nunca rechaza, PIN con recupero y ahora candado, emparejamiento, cuarentena, ventana de entrega, foto fija, strings en tres idiomas y sabores play/foss. Para publicar falta: pruebas en teléfonos reales (papás, varias marcas, 100/150/200 %, oscuro), revisión legal del copy, correo de contacto en `PRIVACY.md` y `SECURITY.md` (hoy «JC to confirm»; los archivos existen, aunque `PLAN.md` ~410 y ~521 aún los marca como pendientes), capturas de la ficha (`store-listing/` ya tiene borradores en en-US, es-419 y pt-BR), marca (ButApps, TMview, TSDR, INAPI), titular de la cuenta de Play, comisión del 15 % y precios para un neto de US$2, y el okay de JC para el push. Flags y copy abiertos, arriba.

## 2026-12-07 — Kit de diseño en `design/system/`

Decisión de JC. Commit `d9f9b65`, sin push.

- El kit se queda en el repo, pero se movió de `Nonno Launcher Design System/` (en la raíz, con espacios en el nombre) a `design/system/`, junto a los bocetos y el brief. Es una referencia visual: no se compila en la app.
- Se borró `uploads/` porque solo tenía copias: el brief (idéntico a `design/nonno-ux-brief.pdf`), la wordmark (idéntica a `design/system/assets/brand/`) y una captura suelta. El `readme.md` y el `BUILD_PROMPT.md` del kit, y `CLAUDE.md`, ya apuntan a los archivos que quedan.
- Si el kit se vuelve a exportar desde la herramienta de diseño, debe ir a `design/system/` para no recrear la carpeta vieja.
- No se convierte en skill de Claude Code: su readme pide textos nuevos en español, y la app tiene el inglés como idioma base.

## 2026-12-07 — País del teléfono desde la SIM

Decisión de JC. Sustituye el código de país fijo en `+1` (EE. UU.).

- `HomeRegion` lee el país de la SIM y, si no hay, el de la red (`TelephonyManager`, sin permisos). Guarda el último valor bueno para que quitar la SIM o el modo avión no lo pierdan.
- Puntaje: el +2 de «número internacional» compara con el código de ese país. Si el país no se conoce, ese +2 no se suma. Así una llamada local en Brasil ya no sale naranja.
- Números de emergencia: se reconocen con el país del teléfono (por ejemplo, 190 en Brasil). 911, 112, 988 y 999 siguen sonando siempre.
- Un número escrito sin código de país (familiar o silenciar) usa el país del teléfono, y EE. UU. si nunca se supo. El texto de ayuda `pair_number_hint` cambió en en, es y pt-BR: ya no dice que 10 dígitos se guardan como número de EE. UU. Conviene sumarlo a `TEXTOS-REVISION.md`.
- No hay opción en Opciones para cambiar el país a mano; queda para más adelante si hace falta.

## 2026-12-07 — Marca final: escudo con la «n» calada

Llega desde diseño (handoff en `design/brand/`). Sustituye la marca de «Logo» (2026-12-03) y el escudo liso del ícono.

- La tercera letra de «Nonno» es un escudo sólido con la **n calada**. El escudo solo es el ícono de la app y el de las notificaciones.
- Ícono adaptativo (`res/drawable/ic_launcher_*`, `mipmap-anydpi/ic_launcher*.xml`) y notificación (`ic_stat_nonno`, antes `ic_stat_shield`) copiados tal cual del handoff. El manifiesto usa `ic_launcher_round` como `roundIcon`.
- Sin PNG heredados: `minSdk` es 26 y el ícono adaptativo basta. Por la misma razón, `mipmap-anydpi/` y no `-v26/` (lint lo marcaría como obsoleto).
- Ícono de la ficha de Play: `store-listing/play-icon-512.png`. README con la wordmark (navy, crema en modo oscuro).
- Wordmark en la app (pedido de JC): `res/drawable/nonno_wordmark.xml`, al pie de Ayuda, sobre la versión, a 160 dp de ancho. Es un solo VectorDrawable pintado con `onBackground` (navy en claro, crema en oscuro), así sigue también el tema que elige el familiar en Opciones; un `drawable-night` no lo haría. El trazado se copió sin tocar: lint `VectorPath` se ignora en ese archivo porque la «o» y su hueco deben ir en el mismo path.
- Reglas: no redibujar ni recolorear, la n siempre calada, la wordmark nunca como ícono, mínimos 96 px de ancho (wordmark) y 16 px de alto (marca sola).
- **Pendiente de diseño (no inventar):** gráfico destacado de Play (1024 × 500) y capturas de la ficha.

## 2026-12-07 — Precios en Play Console

Decisión de JC. Guardado en Play Console (Cocuy Labs, Nonno Launcher, app de pago). La app sigue en borrador: nadie puede comprarla todavía.

- Base de **US$2,35** convertida por Play a 177 países (el cálculo de `PLAN.md` §11 para un neto de US$2 con 15 % de comisión). Play redondea a precios locales y suma el IVA donde va incluido.
- Ejemplos: EE. UU. US$2,39 (el sales tax se suma al pagar), Alemania EUR 2,59 (19 % incluido), Brasil BRL 12,99.
- **Chile a mano: CLP 2.690.** La conversión de Play daba CLP 2.400, que deja menos de US$2 netos. Play marca Chile como «Sin IVA»: no cobra ni entera el IVA. Si Cocuy Labs está registrada en IVA, el 19 % sale de ese precio. Confirmarlo con el contador.
- Sin RevenueCat ni compras dentro de la app: el cobro es la compra de la app en Play, sin código (ver la entrada del 2026-12-03). RevenueCat necesitaría internet, y Nonno no tiene ese permiso.

**Pendiente de JC en Play Console** (Administrar cuenta → Configuración de las apps de Play): el perfil de pagos no se pudo ver («Requisitos que faltan para acceder a esta página»). Revisar que esté activo con los datos fiscales de Chile; confirmar la inscripción en el tramo del 15 % (si no, la comisión es 30 % y el neto baja de US$2); agregar la cuenta de JC en «Prueba de licencias» para una compra de prueba con el primer build de prueba interna.

## 2026-12-07 — Observado (Claude): commits `d9f9b65` a `5de1303` (9 commits, sin push)

Commits locales de Claude Code, todos de 2026-12-07 entre 09:22 y 10:07 (hora de Chile), firmados `-s`. **Ninguno está en GitHub**: `origin/main` sigue en `c1efbde`. Decisiones y cambios que el PM vio en el código o en sus propias entradas, y que no estaban registrados por el PM:

- **Kit en `design/system/` (`d9f9b65`):** la carpeta con espacios se movió y `uploads/` se borró (eran copias). Ya registrado por Claude arriba. Pero `c1efbde` está en GitHub con el kit viejo, incluido `uploads/pasted-1796599433557-0.png` (una captura del kit, sin datos personales) y `uploads/nonno-ux-brief.pdf`: borrar los archivos en un commit nuevo no los saca del historial público.
- **Recuperación del PIN (`9d8ec0e`):** el código de recuperación tiene su propio contador y espera creciente; un código correcto limpia el bloqueo del PIN. Corrige el riesgo (b) que dejé en la revisión anterior (CRITICAL 7) en el código; falta probarlo en teléfono.
- **Código de aprobación (`833d7c0`):** la ventana siguiente solo vale en el último minuto antes de empezar (`MAX_SKEW_MILLIS = 60 s`); un código dura unos 21 minutos como máximo y nunca menos de 10. Corrige el riesgo (c) de mi revisión anterior (30 minutos).
- **País del teléfono desde la SIM (`d02622c`):** `HomeRegion` (SIM, luego red, último valor bueno). Sustituye el `+1` fijo. Si el país no se sabe, el puntaje no suma «número internacional». Las emergencias usan el país del teléfono (`190` en Brasil, por ejemplo). Texto `pair_number_hint` cambió en los tres idiomas.
- **Marca final (`39b76e7`, `441b91c`):** escudo con la «n» calada; ícono adaptativo y de notificación (`ic_stat_nonno`); wordmark al pie de Ayuda; README con wordmark.
- **Precios en Play (`4cecf64`):** base US$2,35; Chile CLP 2.690 a mano; app aún en borrador. Falta el perfil de pagos (JC no pudo verlo) y la inscripción al 15 %.
- **Imágenes de la ficha (`5de1303`):** `design/brand/store/` y `fastlane/metadata/android/{en-US,es-419,pt-BR}/images/` (gráfico destacado, ícono, 4 capturas). `.gitignore` bloquea llaves de cuenta de servicio de fastlane.

## 2026-12-07 — Revisión del PM: publicación y cambios (2026-12-07)

Revisado a las 10:24–10:35 (hora de Chile), sobre `5de1303`. Árbol limpio (0 archivos modificados). Claude Code y `cursor-agent` tenían procesos abiertos en la Mac; no había `.git/index.lock` ni build de Gradle activo (solo el daemon ocioso), por eso corrí el build. Nada modifica el árbol salvo `build/`, que git ignora.

**Qué significa «publicando» (solo lecturas: `git ls-remote`, `gh repo view`, `gh run list`, `gh release list`, `gh api`):**

- El repo `github.com/cocuylabs/nonno-launcher` es **público**, licencia GPL-3.0. `origin/main` = `c1efbde`. El último push fue el 2026-12-07 09:00:31 (hora de Chile): subió `c1efbde` («recompose screens…», el commit que mezclaba kit, docs y código). No hay tags ni releases.
- Los 9 commits posteriores (`d9f9b65` a `5de1303`) y `de005ac`, `d7477e8` **siguen solo en local**: 11 commits adelante de `origin/main`. Es decir, hoy no se publicó nada después de las 09:00.
- **CI del push `c1efbde`: falló** (job `build`, paso Lint: los 3 errores de lint que `de005ac` arregló, `lintFossDebug`). El CI anterior (`436ec9c`, 2026-12-04) pasó. Mientras no se haga push de `de005ac` en adelante, GitHub mostrará `main` en rojo.
- «Publicando» también puede ser Play: hay precios guardados en Play Console y capturas para fastlane, pero **no hay AAB ni keystore** en el árbol (`keystore.properties.example` es solo la plantilla) y la app sigue en borrador en Play. No hay fastlane con clave ni `Appfile`: solo `metadata/.../images`. No hay evidencia de subida a Play.

**Sensible expuesto:**

- No hay keystore, `.jks`, `.aab`, `google-services.json` ni llaves de cuenta de servicio en el árbol ni en el historial (busqué por nombre). `.gitignore` ya bloquea las de fastlane.
- No hay teléfonos ni nombres de los padres de JC en código, tests ni imágenes. Los números de prueba son ficticios (`+13055550100`, `+56912345678`; `+16502530000` es un número genérico de EE. UU.). `docs/PLAN.md` dice «los papás de JC viven en EE. UU. y usan Google Phone y Samsung Phone»: dato personal ligero, ya público en GitHub.
- **Sí está público el kit viejo con `uploads/` y el PDF** en `c1efbde` (historial). Contenido revisado: una captura de tarjetas del kit y el brief de UX; nada personal. Quitarlos del historial exige reescribir historia y push forzado: no lo hago sin okay de JC. Mi recomendación: dejarlo, porque no contiene datos sensibles.
- Las 4 capturas de la ficha son composiciones de diseño (sin datos reales). Son **idénticas en en-US, es-419 y pt-BR** (mismo hash) y están en español (por ejemplo «Botones grandes. Solo lo que tu familiar eligió.»): la ficha en inglés y en portugués mostraría capturas en español. Y la captura 1 dice «Jueves 4 de diciembre», una fecha pasada.
- Las firmas de commit llevan `jcmujica@gmail.com` (público en el historial). No lo cambié.

**Build** (`/tmp/nonno_check6.log`): `./gradlew cleanTestPlayDebugUnitTest testPlayDebugUnitTest lintPlayDebug assemblePlayRelease assembleFossRelease` → **BUILD SUCCESSFUL en 56 s**, 137 tareas (48 ejecutadas, 9 de caché, 80 al día). Tests: **128**, 0 fallos, 0 errores, 0 omitidos (eran 118). Lint playDebug: «No issues found». APK release sin firmar de play y foss. No corrí `lintFossDebug`.

**Cambios principales desde `de005ac`:** marca final y wordmark; país por SIM (`HomeRegion.kt`, puntaje y emergencias); recuperación del PIN con su propio contador; ventana de aprobación acotada; kit movido a `design/system/`; README con wordmark; precios de Play; imágenes de ficha y fastlane. Tests nuevos: `HomeRegionTest` y más casos de PIN, aprobación y puntaje.

**Contra CRITICAL y decisiones fijas:** manifiesto sin INTERNET ni permisos prohibidos (notificaciones, arranque, ubicación aproximada, contactos); `setRejectCall(false)`; tope 2× sin cambios; GPL-3.0 (GitHub lo detecta); paquete `xyz.cocuylabs.nonno` sin cambios; strings 413 / 412 / 412 antes y sin cambios de claves ahora (no volví a contar). No hay build de pago fuera de Play ni nada que cobre en la app. La grilla no cambió.

**Pendientes: resueltos**

1. Kit en la raíz: movido a `design/system/` (`d9f9b65`), con la salvedad del historial público.
2. CI/lint: ya pasa en local (`de005ac`); falta el push para verlo en GitHub.
3. Riesgos (b) y (c) de mi revisión anterior: recupero del PIN y ventana del código, corregidos en código.
4. País fijo `+1`: reemplazado por la SIM.
5. Marca final y wordmark en la app.
6. Precios en Play guardados.

**Pendientes: siguen abiertos (con archivo)**

1. `MainActivity.kt:22` (`finishAndRemoveTask()`), `AndroidManifest.xml:74-75` (`clearTaskOnLaunch`, `excludeFromRecents`), `NonnoNavHost.kt` (`BackHandler`): sin cambios ni pruebas en teléfono.
2. `sos_no_helper_body` (`values*/strings.xml:385`, `SosScreen.kt:43`): sigue diciendo «usa Teléfono para llamar».
3. Copy de `TEXTOS-REVISION.md` sin tocar: `notice_delivery`, `notice_calls` es, `example_silence`, `ban_summary`, `call_warning_green`; además `pair_number_hint` cambió y Claude pide sumarlo.
4. `LABEL_EM` 0,51 en `GridColumns.kt:21`: el comentario sigue diciendo que está «por encima» de «Messages» ≈ 0,53, lo que es falso.
5. dp sueltos: 27 ocurrencias de `N.dp` fuera de `ui/theme/` (`NonnoComponents.kt`, `NonnoScreen.kt`, `HomeScreen.kt`, `HomeTilesScreen.kt`, `ClassicHome.kt`, `OptionsScreen.kt`, `PinScreen.kt`).
6. `Ellipsis` en `NonnoScreen.kt:129` (etiqueta de botón); `NonnoType` con 9 roles frente a los 6 acordados.
7. Contactos de `PRIVACY.md:50` y `SECURITY.md:12`: siguen «JC to confirm».
8. `PLAN.md:410` aún dice que `PRIVACY.md` y `SECURITY.md` no existen; `PLAN.md:493` y `:513` siguen en «3 de diciembre» (§13). El README ya tiene la wordmark, pero no menciona privacidad ni seguridad.
9. Capturas de la ficha: idénticas en tres idiomas y en español (ver arriba).
10. `UxFlags.quietHomeRows` y `deliveryConfirm` apagados; sin decisión de JC.
11. Faltan pruebas en teléfono (papás, 3 marcas más, 100/150/200 %, oscuro, pt-BR).

**Estado del 1.0:** el código está completo según el alcance; el build y los 128 tests están verdes en local. No se puede publicar todavía: faltan pruebas en teléfonos reales, revisión legal del copy, contactos de PRIVACY y SECURITY, capturas de ficha por idioma, perfil de pagos e inscripción al 15 % en Play, marca (ButApps, TMview, TSDR, INAPI) y el push de los 11 commits (el CI de GitHub está en rojo hasta entonces).

**Decisiones de JC:** si hace push de los 11 commits; si deja el kit viejo en el historial público; si las capturas se rehacen por idioma; correo de contacto; `quietHomeRows` y `deliveryConfirm`; texto de SOS; revisión legal; perfil de pagos de Play.

## 2026-12-07 — Play Console: ficha y declaraciones

Hecho en Play Console (Cocuy Labs, `xyz.cocuylabs.nonno`), todo en borrador, sin publicar. Configuración inicial completa (14 de 14).

- Ficha: títulos y descripciones breves con palabras de búsqueda (en-US «Nonno: Easy Phone for Seniors», es-419 «Nonno: celular fácil y seguro», pt-BR «Nonno: celular fácil e seguro»). Ícono, gráfico destacado navy y 4 capturas en en-US; es-419 y pt-BR las heredan. Recursos de IA: sin etiquetar (decisión de JC).
- Tienda: categoría Personalización; contacto público `hello@cocuylabs.xyz` (el mismo de It's a Trash).
- Declaraciones: privacidad (`PRIVACY.md` en GitHub), sin anuncios, sin ID de publicidad, público 18+, seguridad de los datos «no recopila ni comparte», no es app gubernamental, sin funciones financieras ni de salud, comerciante (heredado de la cuenta).
- Detalles de acceso: sin usuario ni contraseña; nota en inglés para el revisor sobre el PIN que se elige al abrir Ayuda. Compartir con socios de Google: apagado.
- Cuenta de servicio `nonno-play-publisher` con acceso solo a Nonno (presencia en Play Store). Clave fuera del repo en `~/.config/nonno/`. `fastlane supply` no sube imágenes hasta que haya un primer build.

- Clasificación del contenido (IARC, aceptada por indicación de JC): «el resto de los tipos de app», todo «No» (sin contenido sensible, sin interacción entre usuarios, sin contenido en línea, sin compras, no comparte ubicación precisa: la ubicación es aproximada y la envía la persona). Resultado: todas las edades (ESRB Everyone, ClassInd L).

**Pendiente de JC:** crear la clave de subida y `keystore.properties` para el primer AAB; quitar la línea de borrador de `PRIVACY.md` cuando la apruebe.

## 2026-12-07 — Inicio clásico editable en el lugar, bloqueado por defecto

Decisión de JC. Commits `0f94cbf` y el siguiente.

- Con el inicio desbloqueado, al levantar un ícono aparecen arriba «Quitar del inicio» y «Desinstalar». Quitar lo oculta (se recupera en Opciones). Desinstalar abre la confirmación de Android y solo se ofrece para apps que el familiar aprobó, no para botones de Nonno ni apps de fábrica. La pulsación larga en el fondo suma «Cambiar la foto de fondo» y «Quitar la foto de fondo». TalkBack tiene las mismas acciones.
- «Bloquear íconos del clásico» **nace encendido** (antes nacía apagado): nada de esto está disponible hasta que el familiar lo apaga en Opciones, detrás del PIN. `CRITICAL.md` regla 12 actualizada.
- Permiso nuevo `REQUEST_DELETE_PACKAGES` (normal, sin diálogo): Android lo exige desde la versión 9 para pedir una desinstalación. El «Quitar» de apps nuevas ya lo necesitaba.
- Probado en emulador: el menú de fondo y el selector de fotos. El arrastre a las zonas no se pudo automatizar (los gestos sintéticos de adb no levantan íconos); falta probarlo con el dedo.

## 2026-12-07 — 0.1.0 enviada a revisión de Google (producción)

Decisión de JC, después de probarla en su teléfono.

- Build: AAB firmado con la clave de subida (`~/.config/nonno/`, fuera del repo), desde `c5d5cd6` (etiqueta `v0.1.0`), código de versión 1. Sin los cambios sin commitear de otra sesión.
- Prueba interna activa con la lista «Nonno - prueba interna» (3 cuentas). Enlace: https://play.google.com/apps/internaltest/4701266924238069270
- Producción: 177 países (los mismos con precio), notas en en/es/pt, publicación **automática** al aprobarse (publicación administrada desactivada). Enviada a revisión el 2026-12-07.
- JC aceptó publicar con pendientes: revisión del abogado, marca frente a ButApps, tramo del 15 %, capturas en inglés y portugués, `phone-3.png` con el ícono viejo. Se corrigen con actualizaciones.

## 2026-12-08 — Opciones del clásico alineadas con lo que cabe

Decisión de JC. La opción decía «4 columnas» o «Dos filas de 4» y el teléfono mostraba 3 (los nombres se miden con la fuente real para no partirse).

- Fila fija: ahora es «Una fila» o «Dos filas», cada una «hasta 4 por fila». Las columnas son las que caben. Las opciones viejas de 2 columnas pasan a una o dos filas.
- El inicio mide cuántos caben (en el dock y en las pantallas) y Opciones lo muestra: el dibujo de cada opción pinta lo que se ve y en punteado lo que no cabe, y una frase dice «En este teléfono, con este tamaño de letra, caben N». Una cantidad de columnas que no cabe queda apagada con el motivo en texto; la elegida antes sigue visible.
- La segunda fila del dock aparece cuando hay más fijos de los que caben en una.

## 2026-12-08 — Observado (Claude/Cursor): commits `d504f80` y anteriores desde `5de1303`

Cambios que el PM vio entre `5de1303` y `d504f80` (12 commits, 7 dic 10:32–20:09, hora de Chile). Lo que figura aquí lo registró Claude en sus propias entradas o se ve en el código; el PM no lo decidió.

- **Inicio clásico editable en el lugar, bloqueado por defecto (`0f94cbf`, `c5d5cd6`, decisión de JC):** «Bloquear íconos del clásico» **nace encendido**. Desbloqueado (detrás del PIN), se puede quitar del inicio, pedir la desinstalación (confirmación de Android; solo apps que el familiar aprobó, `canUninstall = packageOf(id) in extras`) y cambiar o quitar la foto. `CRITICAL.md` regla 12 reescrita. Permiso nuevo `REQUEST_DELETE_PACKAGES`. **Contraste:** compatible con la regla 4 (riesgo aceptado: Teléfono y Ayuda se pueden quitar), pero el arrastre sigue sin probarse con el dedo (Claude lo dice).
- **Dock del familiar y nombres enteros (`9abb4ac`):** `HomeTiles.fitDock` solo ajusta lo que se ve; la elección guardada no cambia. `wordWidthDp` mide el ancho real de la palabra con `TextMeasurer`, en vez del `LABEL_EM` fijo.
- **SOS sin «usa Teléfono» (`b760e4d`):** `sos_no_helper_body_no_phone` en en/es/pt-BR; se usa cuando Teléfono está oculto del inicio. Cierra la regla 4 en ese texto.
- **Política de privacidad (`70d8d79`, `b6ee82c`, `923507d`):** `PRIVACY.md` aprobada, fecha vigente 7 dic 2026, publicada en `cocuylabs.xyz/nonno/privacy-policy/` (en/es/pt). Enlace desde Ayuda: abre el navegador; Nonno sigue sin permiso de Internet. Contacto: `hello@cocuylabs.xyz` (también en `SECURITY.md`).
- **Play Console (`dc61414`, `c2df241`, `499d26d`):** ficha con palabras de búsqueda, declaraciones, clasificación IARC (todas las edades), configuración inicial 14/14. Cuenta de servicio con la clave fuera del repo.
- **0.1.0 enviada a revisión de producción (`d504f80`, decisión de JC):** AAB firmado, `versionCode 1`, desde `c5d5cd6` (etiqueta `v0.1.0`, solo local). 177 países, **publicación automática al aprobarse**. JC aceptó publicar con pendientes: abogado, ButApps, tramo del 15 %, capturas en inglés y portugués, `phone-3.png` con el ícono viejo.
- **Cambios sin commitear de otra sesión (visto 08:16, hora de Chile):** `HomeScreen.kt` (reloj en una línea que se ajusta al ancho con `clockThatFits`; fecha con día de la semana en una línea) y `Type.kt` (`displayLarge` de 72 a 96 sp). No estaban en el AAB (Claude lo anotó). **Contraste:** el reloj usa un tamaño mayor que el piso de 20 sp, sin problema; falta probarlo al 200 % de fuente.

## 2026-12-08 — Revisión del PM: estado 2026-12-08

Revisado a las 08:15–08:30 (hora de Chile), sobre `d504f80` más 2 archivos de código sin commitear de otra sesión. Solo lecturas y un build; no hice push, commit ni mensajes. No había `.git/index.lock` ni Gradle ni git en curso antes del build; Claude y Cursor tenían procesos abiertos.

**Push y CI (`git ls-remote`, `gh run list`, `gh api`):**
- `origin/main` = `c5d5cd6` (19:33 del 7 dic). Local `d504f80` va **1 commit adelante** (solo docs). Los 11 commits locales de ayer **ya se subieron**, en varios pushes entre las 10:32 y las 19:33. `v0.1.0` existe solo en local: GitHub no tiene tags ni releases.
- **CI en verde** en los 8 últimos pushes, incluido `c5d5cd6` (job `build`, 5 min 27 s). El rojo de `c1efbde` quedó atrás.
- **Sensible:** no hay keystore, `.jks`, `.aab`, claves de cuenta de servicio ni contraseñas en el árbol ni en el historial (por nombre y por contenido; `build.gradle.kts` y `keystore.properties.example` solo traen las llaves y «change-me»). Los correos del repo son `hello@cocuylabs.xyz` (público a propósito) y `jcmujica@gmail.com` en las firmas de commit (ya anotado). Sigue público el kit viejo con `uploads/` en el historial de `c1efbde`: sin decidir.

**Play:** 0.1.0 en revisión de producción desde el 7 dic, con publicación automática. Prueba interna activa. No pude abrir Play Console: lo anterior sale de los docs. Capturas de la ficha: las 4 de `es-419` son idénticas (md5) a las de `en-US` (en español, no por idioma); `phone-3.png` con ícono viejo (JC lo aceptó).

**Builds** (`/tmp/nonno_check7.log`, 08:17): `BUILD SUCCESSFUL in 59s`; `lintPlayDebug`: «No issues found»; `assemblePlayRelease` y `assembleFossRelease` bien. Pruebas `testPlayDebugUnitTest`: 131, 0 fallas, 0 omitidas, pero esa tarea salió **FROM-CACHE**, no se volvió a ejecutar. Ayer eran 128. Los APK de release de este build no son el AAB subido.

**Pendientes:**
- Resueltos: SOS «usa Teléfono» (`SosScreen.kt`, 3 idiomas); contactos de `PRIVACY.md` y `SECURITY.md`; `PLAN.md` §10 («existen PRIVACY y SECURITY») y casilla de la lista.
- Abiertos: `finishAndRemoveTask` / recientes (`MainActivity.kt:22`, `AndroidManifest.xml:76-77`; JC probó 0.1.0 en su teléfono, pero no hay constancia escrita); copy de `docs/TEXTOS-REVISION.md` (sin cambios desde `c1efbde`; `notice_delivery`, `notice_calls`, `example_silence`, `ban_summary`, `call_warning_green` siguen igual); `LABEL_EM` 0,51 (`GridColumns.kt`; el valor no cambió, pero ahora el ancho se mide con `wordWidthDp`, que lo hace menos crítico); capturas por idioma; `README.md:15` dice «nothing on Play yet»; `PLAN.md` §13 sigue con la fase 5 «16 ene a fines de enero» y «Prueba cerrada y lanzamiento 1.0», cuando 0.1.0 ya está en revisión; ButApps/TMview/TSDR/INAPI; abogado; tramo del 15 %.
- Valores dp sueltos y `NonnoType` con más de 6 roles: no los revisé de nuevo.

**Estado del 1.0:** 0.1.0 está en revisión de Google y se publicará sola al aprobarse. Antes de la aprobación hay que revisar: abogado, marca, prueba en los teléfonos de los papás, filtro de llamadas.

**JC decide:** (1) si pausa la publicación automática hasta cerrar el abogado y la marca (JC aceptó publicar con pendientes; este punto solo lo recuerda); (2) hacer push de `d504f80` y de la etiqueta `v0.1.0`; (3) commitear o descartar `HomeScreen.kt`/`Type.kt`; (4) `UxFlags` (`quietHomeRows`, `deliveryConfirm`); (5) reescribir el historial para quitar `uploads/`; (6) capturas por idioma.

## 2026-12-08 — Seguridad: control remoto, acceso especial, lista de protección y estado del teléfono

Decisiones de JC del 2026-12-08. Commits `73b27ad` a `c10ea50` y el siguiente. Lo implementó Claude.

- **SMS al familiar en otro país:** el borrador de SMS conserva el `+`. Antes, `smsto:56…` enviado desde EE. UU. no llegaba a Chile. `wa.me` sigue solo con dígitos.
- **Apps de control remoto:** aviso fuerte en la notificación, en la ficha de la app nueva y en la lista del familiar. Lista comprobada el 2026-12-08: AnyDesk, TeamViewer QuickSupport y Host (y sus complementos), AirDroid, AirDroid Remote Support, AirDroid Business Daemon, Splashtop SOS, Zoho Assist (app del cliente) y RustDesk (no está en Play; el id sale de su código y de F-Droid). Las apps que solo controlan otros equipos quedan fuera. En la ficha de estas apps, **Quitar es el botón principal**; Permitir queda abajo, más chico, y sigue pidiendo el PIN o el código.
- **La notificación de app nueva abre la ficha**, como dice `NEXT.md` (punto 6). Desde `141900b` abría el inicio y la ficha no se alcanzaba.
- **Apps con acceso especial** (accesibilidad, lectura de notificaciones, administrador del dispositivo): esta parte del chequeo de salud de `PLAN.md` pasa de v1.1 al 1.0. Sin permisos nuevos; `<queries>` por acción de servicio, sin `QUERY_ALL_PACKAGES`. Solo se marcan las apps que no vienen con el teléfono. **Si Nonno no puede saber de dónde viene una app, la marca igual** (más seguro; el familiar pulsa «Confiar» si es una falsa alarma). El familiar ve la lista en Opciones › Seguridad del teléfono. La persona ve un aviso al volver al inicio; solo cuenta como visto cuando lo cierra.
- **Lista de protección** para el familiar: spam en Mensajes, app de la compañía, Play Protect, Chrome, instalar apps desconocidas y el número con código de país. Las marcas son notas locales; Nonno no comprueba esos ajustes.
- **«Enviar el estado del teléfono a mi familia»:** en Ayuda y también en Familia, **sin PIN**. Sin números ni ubicación; la persona pulsa Enviar.
- **Play (criterio de Claude, a confirmar si Play pregunta):** no hace falta declarar los `<queries>` nuevos ni el uso de accesibilidad, porque Nonno no declara un `AccessibilityService`: solo lee la lista. La sección de seguridad de los datos no cambia: Nonno no envía nada; el estado lo manda la persona desde WhatsApp o Mensajes.
- **Textos:** Claude los revisó por honestidad (no es asesoría legal); siguen pendientes de abogado en `TEXTOS-REVISION.md`. Los avisos de estafa excluyen a la familia («si alguien que no es de tu familia…»), porque JC puede pedir instalar AnyDesk para ayudar.

## 2026-12-08 — Flags de UX encendidos, 0.2.0 y publicación de 0.1.0

Decisiones de JC del 2026-12-08.

- **`UxFlags.quietHomeRows` encendido:** en el inicio Básico, Entrega, Espacio del teléfono y Ayuda van en filas tranquilas bajo la grilla. El familiar ya no puede poner esos tres dentro de la grilla; el resto se ordena igual.
- **`UxFlags.deliveryConfirm` encendido:** la ventana de entrega se abre en dos pasos: elegir la duración (2 horas marcada) y pulsar «Abrir la ventana». La llamada sigue sonando.
- **0.2.0 (código 2)** con notas de versión en en-US, es-419 y pt-BR (`fastlane/.../changelogs/2.txt`). JC arma, firma y sube el AAB.
- **0.1.0 se publica sola** al aprobarse, aunque falten el abogado y la marca (ButApps). Se corrige con actualizaciones.
- La etiqueta `v0.1.0` ya estaba en GitHub (apunta a `c5d5cd6`).

## 2026-12-08 — Observado (Claude/Cursor): commits `a737ab2` a `6e9aad3` (tarde y noche)

Lo que el PM vio entre `d504f80` y `6e9aad3` (20 commits, 08:27–20:37, hora de Chile). Todo está en GitHub. Lo decidido o implementado ya figura en las entradas de Claude de arriba; esto resume lo que el PM contrastó con `CRITICAL.md` y las decisiones fijas.

- **Opciones del clásico y arrastre (`a737ab2`, `69e839d`, `4297677`):** opciones con barras a todo el ancho; zonas de «Quitar» y «Desinstalar» sobre la fila fija; etiquetas largas se parten en vez de cortarse (`171299d`). No queda `TextOverflow.Ellipsis` en `app/src/main` (había 1 en `NonnoScreen.kt`).
- **Seguridad (`8b556f5`, `1a292cf`, `41f145e`, `d61bc86`, `c10ea50`, `262aef1`):** avisos de control remoto (AnyDesk, TeamViewer, RustDesk…), lista de apps con acceso especial, lista de protección y «Enviar el estado del teléfono» sin PIN. Manifiesto: solo 3 `<queries>` nuevas (acciones de servicio); sin permisos nuevos, sin `INTERNET`, sin `QUERY_ALL_PACKAGES`, sin `READ_CALL_LOG`, sin servicio de accesibilidad ni de notificaciones declarado.
- **SMS con `+` (`73b27ad`)** y **notificación de app nueva abre la ficha (`9952fe3`, `315c5f7`, `4cefb19`).**
- **Reloj grande en una línea (`68cca26`):** los cambios que ayer estaban sin commitear en `HomeScreen.kt` y `Type.kt` quedaron commiteados. `displayLarge` 96 sp.
- **`UxFlags` encendidos (`6e9aad3`, decisión de JC):** `quietHomeRows` y `deliveryConfirm` en `true`. Cierra la decisión que estaba abierta. Falta probar la entrega en dos pasos en el teléfono.
- **0.2.0, código 2 (`369fed4`):** notas de versión en en-US, es-419 y pt-BR. El AAB lo arma JC; no vi ningún AAB.
- **Docs en el repo público (`c0bd080`):** Claude subió mis revisiones del PM del 2026-12-07 y de la mañana del 08 a `DECISIONS.md` y `NEXT.md`. Quedan públicas en GitHub, con `jcmujica@gmail.com` solo en la firma y sin llaves ni datos de los papás. Observado, no decidido por el PM.
- **Contraste con las reglas fijas:** `setRejectCall(false)` y `setDisallowCall(false)` siguen (`NonnoCallScreeningService.kt:160-161`); `MAX_FONT_SCALE = 2f` (`FontScale.kt`); es y pt-BR con las mismas llaves que en-US (476 contra 477, la que falta es `app_name`, como antes). «Estado del teléfono» sin PIN es decisión de JC y la persona pulsa Enviar. Riesgo para JC: Nonno ya marca como sospechosas apps que JC puede pedirle instalar (AnyDesk); el texto excluye a la familia.

## 2026-12-08 — Revisión del PM: estado 2026-12-08 noche

Revisado a las 20:40–20:45 (hora de Chile), sobre `6e9aad3`. Árbol limpio (0 archivos). No había `.git/index.lock` ni Gradle ni git en curso; `claude` y `cmux` tenían procesos abiertos. Solo lecturas y un build; no hice push, commit ni mensajes.

**Push y CI:**
- `origin/main` = `HEAD` = `6e9aad3` (20:37). Los 20 commits desde `d504f80` están en GitHub, incluido `d504f80`. `v0.1.0` (anotada, apunta a `c5d5cd6`) ya está en GitHub. No hay releases.
- CI: `c0bd080` (docs) verde; `4cefb19`/`c10ea50` (22:35 UTC) verde. `262aef1` y `369fed4` salieron **cancelados** (el push siguiente los reemplazó). El de `6e9aad3` seguía **en curso** a las 20:43, así que no sé su resultado.
- Sensible: en el diff desde `d504f80` no hay llaves, keystore, `.aab` ni contraseñas. Los números son de prueba (`+12025550143`, `+56912345678`, etc.). `uploads/` sigue en el historial de `c1efbde` (3 archivos); ya no está en el árbol.

**Play:** los docs no dicen nada nuevo sobre el resultado de la revisión de 0.1.0 (solo «se publica sola al aprobarse» y que 0.2.0 la arma y sube JC). No pude abrir Play Console, así que no sé si Google ya aprobó, rechazó o sigue revisando. `README.md:15` ahora dice «submitted… not public yet».

**Build** (`/tmp/nonno_check8.log`, 20:40, con `--no-build-cache`): `BUILD SUCCESSFUL in 1m 8s`. `cleanTestPlayDebugUnitTest` y `testPlayDebugUnitTest` se ejecutaron de verdad: **156 pruebas en 32 clases, 0 fallas, 0 errores, 0 omitidas** (131 en la mañana). `lintPlayDebug`: «No issues found». `assemblePlayRelease` y `assembleFossRelease` bien. No hay AAB.

**Pendientes:**
- Resueltos: `UxFlags` (encendidos); `README.md:15`; push de `d504f80` y de `v0.1.0`; el reloj sin commitear; `Ellipsis` en `NonnoScreen.kt`.
- Abiertos: `finishAndRemoveTask` / recientes (`MainActivity.kt:22`, `AndroidManifest.xml:77`; sin constancia escrita de la prueba); `docs/TEXTOS-REVISION.md` (ahora más largo, con los textos de seguridad; sigue sin abogado); `LABEL_EM = 0.51f` (`GridColumns.kt:21`, sin cambios); capturas por idioma (las 3 carpetas de `fastlane/metadata/android/*/images/phoneScreenshots/` siguen idénticas; `phone-3.png` con ícono viejo); `PLAN.md` §13 (fases 3–5 con fechas del 3 dic, solo cambió una fila de la tabla de funciones); ButApps/TMview/TSDR/INAPI; abogado; tramo del 15 %; prueba en los teléfonos de los papás; arrastre del clásico con el dedo y entrega en dos pasos en teléfono; `uploads/` en el historial.

## 2026-12-08 — Nombre «Nonno»: abogado y registro

Decisión de JC del 2026-12-08, tras una búsqueda de Claude en fuentes públicas (no es asesoría legal).

- **ButApps:** «Nonno Launcher Tablet DEMO» (`com.butapps.dedalauncher.free`) aparece como ficha de Play en italiano: launcher sencillo para mayores, sobre todo tablets, con versión PRO. Desde EE. UU. la ficha da «no encontrada» (puede ser solo de Italia o estar despublicada). Mismo nombre, mismo tipo de app y mismo público.
- **Marcas:** no apareció una marca «NONNO» para software. EE. UU.: «NONNO JOE'S» (pasta) y «NONINO» (otra grafía, sí cubre software). Chile: «IL MIO NONNO» en clases 40 y 43 (servicios). UE: no se pudo consultar (las herramientas oficiales piden navegador). Todo sale de sitios de terceros.
- **Decisión:** un abogado hace las búsquedas oficiales (USPTO, EUIPO, INAPI) y registra «Nonno» en la clase 9, primero en Chile y después en EE. UU. Se mantiene el nombre mientras tanto.

## 2026-12-09 — Placas de la foto al 85 %

Decisión de JC. Reemplaza la parte de «superficies sólidas» de «Foto de fondo personalizada» (2026-12-03).

- Con foto, el reloj, los nombres del clásico, la barra fija y el botón de Ayuda (cuando queda fuera de la grilla) usan el color del tema al 85 %: crema en claro, noche en oscuro. El texto sigue opaco, así que la foto se ve a través de la placa.
- El contraste deja de estar garantizado con cualquier foto. JC lo acepta.
- Sin foto, esas piezas siguen sólidas. Los botones de color del modo Básico también.

## 2026-12-09 — Observado (Claude/Cursor): commits `55cf06a` a `a63fd0c` y trabajo sin commitear

- **Capturas por idioma (`55cf06a`, 20:55):** 5 capturas por idioma en `fastlane/metadata/android/{en-US,es-419,pt-BR}/images/phoneScreenshots/`, hechas con `design/brand/store/compose.py` desde pantallas reales de 0.2.0. Los md5 son distintos en los tres idiomas. Subida a Play pendiente de JC (`fastlane supply`). No abrí las imágenes.
- **Nombre «Nonno» (`544d4f1`, decisión de JC):** Claude buscó en fuentes públicas (no es asesoría legal). ButApps: «Nonno Launcher Tablet DEMO» aparece como ficha de Play en italiano. Un abogado hace las búsquedas oficiales y registra «Nonno» en la clase 9, primero en Chile y luego en EE. UU. Se mantiene el nombre mientras tanto.
- **Pendientes de JC (`a63fd0c`):** comisión del 15 %, armar y subir el AAB 0.2.0, subir capturas, abogado y textos, pruebas en los teléfonos de los papás.
- **Sin commitear (visto 07:32, hora de Chile; Claude trabajando):** pantalla de lanzamiento con wordmark (`LaunchWordmark.kt`, `SplashWordmarkDrawable.kt`, `splash_window.xml`, temas claro y oscuro, `MainActivity.kt` con 700 ms de espera en arranque en frío, `NonnoApp.instance`, regla de proguard) y placas de la foto al 85 % (`Color.kt`: `PHOTO_PLATE_ALPHA`; `HomeScreen.kt`, `ClassicHome.kt`; entrada de Claude «Placas de la foto al 85 %»). Textos `photo_body` y `example_photo` cambiados en en/es/pt-BR; `TEXTOS-REVISION.md` ajustado.
- **Contraste con las reglas fijas:** la placa al 85 % deja el contraste sin garantizar con cualquier foto; JC lo acepta (entrada de Claude). `CRITICAL.md` regla 6 y 12 no cambiaron. Falta probar legibilidad con foto, tema oscuro y 200 % de fuente. La espera de 700 ms solo ocurre en arranque en frío; no hay gesto nuevo.

## 2026-12-09 — Revisión del PM: estado 2026-12-09

Revisado a las 07:31–07:35 (hora de Chile). Solo lecturas y un build; no hice push, commit ni mensajes. `git fetch` sin novedades. No había `.git/index.lock` ni Gradle ni git en curso; `claude` tenía procesos abiertos y 23 archivos con cambios sin commitear (16 modificados, 7 nuevos), así que el build refleja el árbol de trabajo en ese momento, no un commit.

**Push y CI:**
- `origin/main` = `HEAD` = `a63fd0c` (20:58 del 8 dic). 3 commits desde `6e9aad3`: `55cf06a` (capturas), `544d4f1` (nombre) y `a63fd0c` (pendientes de JC). Etiqueta `v0.1.0` en GitHub; sin releases. No hubo push desde las 20:58.
- CI de los 10 últimos: `a63fd0c`, `55cf06a` y `6e9aad3` verdes; `369fed4` y `262aef1` cancelados por el push siguiente; el resto verde.
- Sensible: los 3 commits solo traen imágenes de la ficha, `compose.py` y docs; no hay llaves, keystore ni `.aab`.

**Play:** los docs no dicen nada nuevo sobre el resultado de 0.1.0 ni sobre la subida de 0.2.0; ambas siguen como pendiente de JC. No pude ver Play Console.

**Pantalla de bloqueo:** nada nuevo la toca. En `app/src/main` no hay `showWhenLocked`, `turnScreenOn`, `FLAG_*KEYGUARD*`, `KeyguardManager`, `lockNow` ni `SYSTEM_ALERT_WINDOW`. Lo único con administración de dispositivo es `DeviceStatus.kt:149` (`DevicePolicyManager`, solo lista administradores activos, de ayer). El manifiesto no declara `INTERNET` ni permisos nuevos.

**Reglas fijas:** `setRejectCall(false)`; `MAX_FONT_SCALE = 2f`; no hay `TextOverflow.Ellipsis`; `LABEL_EM` sigue en 0,51; en/es/pt-BR siguen con las mismas llaves, y solo los 3 textos de foto cambiaron en los tres idiomas.

**Build** (`/tmp/nonno_check9.log`, 07:32, con `--no-build-cache`): `BUILD SUCCESSFUL in 54s`. Pruebas ejecutadas de verdad: **156 en 32 clases, 0 fallas, 0 errores, 0 omitidas**. `lintPlayDebug`: «No issues found». `assemblePlayRelease` y `assembleFossRelease` bien. No hay AAB.

**Pendientes:**
- Resuelto: capturas por idioma (en el repo; falta subirlas a Play).
- Abiertos: `finishAndRemoveTask`/recientes (`MainActivity.kt`, `AndroidManifest.xml`; sin constancia de prueba, y `MainActivity.kt` tiene cambios sin commitear); `docs/TEXTOS-REVISION.md` y abogado; `LABEL_EM = 0.51f` (`GridColumns.kt:21`); `PLAN.md` §13 sin cambios; `uploads/` en el historial de `c1efbde`; ButApps/marca (decisión: abogado registra «Nonno»); tramo del 15 %; pruebas en los teléfonos de los papás.

## 2026-12-13 — Play: comisión del 15 %, 0.2.0 en prueba interna y j4

Decisiones de JC del 2026-12-13.

- **Comisión del 15 %:** grupo de cuentas «Cocuy Labs SpA» con Cocuy Labs (principal) y j4, inscrito en el programa del 15 %. Para unir j4 se borró el grupo propio de j4 (solo tenía a j4). JC autorizó a Claude a aceptar las condiciones.
- **j4 se queda en el grupo** aunque no se usa: las condiciones del 15 % piden incluir todas las cuentas propias, y sacarla mientras siga siendo de JC rompería esa regla. El aviso de «condición de comerciante» de j4 se deja pendiente mientras j4 no publique apps. Si algún día se cierra j4, recién ahí sale del grupo.
- **0.2.0 en prueba interna**, subida desde Play Console (la cuenta de servicio de fastlane no tiene permiso para publicar versiones). Los papás ya están en la lista «Nonno - prueba interna».
- **0.1.0 sigue en revisión de producción** (desde el 7 dic) y no se reemplaza por 0.2.0: 0.2.0 pasa a producción después de la prueba en los teléfonos de los papás. Las capturas nuevas se suben recién entonces.

## 2026-12-14 — 0.1.0 publicada en Google Play

Google aprobó 0.1.0 y se publicó sola el 2026-12-14 (publicación automática). Ficha: «Nonno: Easy Phone for Seniors», de Cocuy Labs, US$2,39 en EE. UU., clasificación «Everyone». La ficha todavía muestra las capturas viejas en español; las nuevas se suben cuando 0.2.0 pase a producción. 0.2.0 sigue en prueba interna, a la espera de la prueba en los teléfonos de los papás.

## 2026-12-14 — 0.2.0 enviada a producción

Decisión de JC del 2026-12-14: pasar 0.2.0 (código 2) a producción ya, sin esperar la prueba en los teléfonos de los papás (cambia lo decidido el 2026-12-13). Se promovió desde la prueba interna en Play Console: lanzamiento al 100 %, todos los países, notas en en-US, es-419 y pt-BR. Se envió a revisión el mismo día; con la publicación automática, sale sola al aprobarse.

- Riesgo aceptado: 0.2.0 solo se probó en emulador. La prueba en teléfono real sigue pendiente y, si falla algo, se corrige con 0.2.1.
- Las capturas nuevas se suben cuando 0.2.0 esté publicada, no antes.

## 2026-12-14 — Sin abogado; política de privacidad al día con 0.2.0

Decisión de JC del 2026-12-14: no hay abogado, así que se descartan la revisión legal de `TEXTOS-REVISION.md` y el registro de «Nonno» (reemplaza lo del 2026-12-08). Lo que protege a JC es que los textos no prometan de más (regla 11), el aviso «se entrega tal cual, sin garantía» (GPL-3.0 y `notice_general`), «no reemplaza a los servicios de emergencia» y una política de privacidad que coincida con lo que hace la app.

- `PRIVACY.md` y las páginas en cocuylabs.xyz (en, es, pt) se actualizaron para 0.2.0: Nonno lee qué apps tienen acceso especial (solo el nombre), guarda notas de seguridad en el teléfono y puede preparar el mensaje con el estado del teléfono. Vigente desde el 14 de diciembre de 2026.
- Riesgo de marca aceptado: ButApps usa «Nonno Launcher» en Italia. Si alguien reclama, se cambia el nombre.

## 2026-12-14 — Corrección: la app de ButApps ya no está en Play

Revisado el 2026-12-14 en la tienda de Italia: la ficha de «Nonno Launcher Tablet DEMO» (`com.butapps.dedalauncher.free`) y la página del desarrollador ButApps dan «no encontrada». Buscar «nonno launcher» en Play Italia no muestra ninguna app con «Nonno» en el nombre. Lo visto el 2026-12-08 era una entrada vieja del índice de Google, no una ficha publicada. Hoy no hay conflicto en Play con el nombre; nadie lo tiene registrado como marca para software, tampoco Cocuy Labs.

## 2026-12-14 — Ayuda sin PIN, llamar primero, mensajes en Familia

Decisiones de JC del 2026-12-14, con el lienzo de diseño «Nonno · Help & Settings redesign».

- **Ayuda para la persona, sin PIN:** «Llamar a mi familiar», «Escribir a mi familiar», «Qué hace Nonno», el aviso de llamadas y «Esto no llama a emergencias». Los ajustes siguen detrás del PIN (botón «Ajustes» al final).
- **Llamar primero.** «Necesito ayuda» llama al familiar con un toque (permiso nuevo `CALL_PHONE`; si se niega, abre el marcador con el número). «Llamar a mi familiar» en Ayuda y «Llamar» en Familia abren el marcador. El número va con `+` y código de país, igual que el SMS.
- **Mensajes en el botón Familia:** llamar, escribir, enviar el estado y «Incluir dónde estoy» (solo ese mensaje, aproximado). El estado ya no está en Ayuda. En los avisos queda solo un «Avisar a mi familiar» discreto.
- **Llamar al familiar nunca se bloquea (JC, 2026-12-14):** «si tuviera 90 años y un teléfono y no pudiera llamar, me molestaría». Aunque Teléfono no esté en el inicio, «Necesito ayuda», Ayuda y Familia muestran «Llamar a mi familiar». Sin Teléfono solo se bloquea marcar otros números. La regla 4 de `CRITICAL.md` se actualizó así.
- **El botón Teléfono se puede ocultar (JC, 2026-12-14):** como en cualquier launcher, es decisión del familiar. No se fija en el inicio.
- **Más adelante:** la lista de protección suma «compartir ubicación en Google Maps» y «contestar tocando»; la app de teléfono propia queda en fase 2.
- No probado: la ubicación en el mensaje de estado (el emulador no tiene posición aproximada guardada); falta probarlo en un teléfono real.

## 2026-12-15 — Rechazar números, contactos favoritos y app de teléfono propia

Decisiones de JC del 2026-12-15. Cambian lo pendiente del 2026-12-03 (rechazar o solo silenciar) y adelantan `ROLE_DIALER` desde la fase 2. Orden: rechazar, después favoritos, después la app de teléfono; cada una sale en su propia versión y se prueba antes de seguir.

- **Rechazar números (JC):** «se deben poder rechazar números, también volverlos a aceptar en caso de bloquearlos erróneamente», con una pantalla clara para anotar por qué se rechazó o quién es.
  - Solo el familiar, con PIN, desde los Ajustes de Nonno (regla 9). La persona no rechaza desde el aviso.
  - Nunca se rechazan los números de emergencia ni el familiar emparejado (regla 5). Un contacto guardado se puede rechazar, pero la pantalla avisa que está en la agenda.
  - Por defecto nada se rechaza (regla 1 de producto): cada número rechazado lo agrega el familiar a mano.
  - Volver a aceptar está en la misma lista, a un toque (regla 8). Cada número muestra cuántas veces llamó y cuándo fue la última, para notar un error.
- **Contactos favoritos (JC):** «deberían ser su propia pantalla al presionar el botón del home, así no nos arriesgamos a que se vea feo». Un botón del inicio abre una pantalla con los favoritos; no van sueltos en el inicio. Los elige el familiar con PIN.
  - Se pueden llamar aunque el botón Teléfono esté oculto, porque los eligió el familiar. Cambia el texto de la regla 4 de `CRITICAL.md`.
- **App de teléfono de Nonno (JC):** «queremos hacer la app de teléfono de Nonno». Primera versión: llamada entrante con botones grandes de Contestar y Colgar (sin deslizar), pantalla en llamada (altavoz, silencio, teclado, colgar), teclado para marcar, favoritos y lista de recientes.
  - La lista de recientes pide `READ_CALL_LOG`, que Play solo permite a la app de teléfono predeterminada y con el formulario de declaración. Cambia la regla «sin permisos de registro de llamadas en el MVP» de `CLAUDE.md` cuando se haga.
  - Riesgo principal (reglas 3 y 5): si la pantalla de llamada de Nonno falla, la persona no puede contestar. Antes de publicarla hay que probarla en un teléfono real, también una llamada de emergencia de prueba sin marcarla de verdad y la vuelta a la app de teléfono del sistema.

## 2026-12-16 — Observado (Claude/Cursor): commits `66ab21c` a `c186cee`

Lo que el PM vio entre `a63fd0c` y `c186cee` (23 commits, 11 dic 10:09 a 15 dic 13:28, hora de Chile). Todo está en GitHub. Las decisiones ya figuran en las entradas de Claude de arriba; esto es lo que el PM contrastó con `CRITICAL.md` y las decisiones fijas.

- **Splash y placas (`66ab21c`, `69a1ee8`, 11 dic):** lo que el 9 dic estaba sin commitear quedó commiteado: wordmark completo en la pantalla de lanzamiento y placas de la foto al 85 %.
- **Play (`cd1641c` a `36c6928`, solo docs):** comisión del 15 % hecha el 13 dic (grupo «Cocuy Labs SpA»); 0.2.0 en prueba interna el 13 dic; 0.1.0 publicada el 14 dic; 0.2.0 enviada a producción el 14 dic sin esperar la prueba en los teléfonos de los papás (riesgo aceptado por JC); 0.3.0 publicada el 14 dic; capturas nuevas y descripción enviadas a revisión el 15 dic (todo según los docs, no verificado en Play Console). `README.md:15` dice «0.3.0 is on Google Play since 2026-12-14».
- **Sin abogado (`b03fe5e`, decisión de JC del 14 dic):** se descartan la revisión legal de `TEXTOS-REVISION.md` y el registro de «Nonno». ButApps ya no está en Play (`516b2d9`, corrección de Claude).
- **Términos (`d497ab4`):** `TERMS.md`, publicado en cocuylabs.xyz/nonno/terms (en/es/pt-BR), enlace desde Ayuda.
- **Ayuda sin PIN, llamar primero (`840429c`, `9217bab`):** nuevo permiso `CALL_PHONE` (se pide al primer uso; si se niega, abre el marcador). `telephony` marcado no requerido. Llamar al familiar emparejado nunca se bloquea; regla 4 de `CRITICAL.md` reescrita. Sin `INTERNET` ni permisos prohibidos nuevos.
- **Ajustes en páginas (`db0456e`, `03c804d`):** el PIN abre Ajustes; Ayuda ya no pide PIN. Notas de una línea; dos puntos nuevos en la lista de protección.
- **Contraste y nombres (`c9576f9`, `dd7a54e`):** bordes de 2 dp y `outlineVariant` más contrastado; textos dicen «Help, then Nonno settings».
- **Decisiones nuevas (`fd7e2f5`, JC, 15 dic):** rechazar números (solo el familiar con PIN, a mano, nunca emergencias ni el familiar emparejado, volver a aceptar), contactos favoritos, app de teléfono propia (`ROLE_DIALER`, con `READ_CALL_LOG` para recientes). Orden: rechazar, favoritos, app de teléfono, cada uno en su versión. Sin código todavía.
- **Cuarentena de apps nuevas (`c186cee`):** faltaba la consulta `MAIN/LAUNCHER`; una app nueva que no coincidía con ninguna consulta no llegaba a la cola. Se agrega la consulta (no `QUERY_ALL_PACKAGES`) y una re-siembra única al actualizar.
- **Dependabot:** dos PR abiertos desde el 10 dic (#1 `zxing` 3.5.3→3.5.4, #2 `libphonenumber` 8.13.55→9.0.45). No revisados por el PM.

## 2026-12-16 — Revisión del PM: estado 2026-12-16

Revisado a las 12:20–12:25 (hora de Chile), sobre `c186cee`. Árbol limpio (0 archivos, sin archivos nuevos). `git fetch` trajo solo dos ramas de Dependabot. No había `.git/index.lock` ni Gradle en curso; `claude` tenía procesos abiertos. Solo lecturas y un build; no hice push, commit ni mensajes.

**GitHub y CI:**
- `HEAD` local = `origin/main` = `c186cee` (15 dic 13:28). Sin commits locales sin subir. Etiqueta `v0.1.0` en GitHub; sin releases. Sin tags para 0.2.0 ni 0.3.0.
- CI de los últimos 12: todos verdes salvo `db0456e` y `d497ab4` (cancelados por el push siguiente). El último, `c186cee`, verde.
- Sensible: no hay keystore, `.jks`, `.aab`, claves de servicio ni llaves privadas en el árbol ni en el historial (por nombre y por contenido). Correos: `hello@cocuylabs.xyz` y `jcmujica@gmail.com` (firma). Números agregados: de prueba. `uploads/` sigue solo en el historial de `c1efbde` (3 archivos), no en el árbol.

**Pantalla de bloqueo:** nada la toca. En `app/src/main` no hay `showWhenLocked`, `turnScreenOn`, keyguard, `lockNow`, `SYSTEM_ALERT_WINDOW` ni `fullScreenIntent`.

**Reglas fijas:** `setRejectCall(false)` y `setDisallowCall(false)` siguen; `MAX_FONT_SCALE = 2f`; no hay `TextOverflow.Ellipsis`; `LABEL_EM = 0.51f` sin cambios; es y pt-BR con las mismas llaves que en (500 contra 501, falta `app_name`, como antes). «Nunca rechazar por defecto» sigue en el código; la decisión del 15 dic permite rechazar números que el familiar agrega a mano, sin implementar.

**Build** (`/tmp/nonno_check10.log`, 12:20, con `--no-build-cache`): `BUILD SUCCESSFUL in 1m 30s`. Pruebas ejecutadas de verdad: **158 en 32 clases, 0 fallas, 0 errores, 0 omitidas** (156 el 9 dic). `lintPlayDebug`: «No issues found». `assemblePlayRelease` y `assembleFossRelease` bien (APK del 16 dic 12:21–12:22). Los APK de release llevan firma solo si existe `keystore.properties`; no lo comprobé. No hay AAB.

**Pendientes de la ronda del 9 dic:**
- Resueltos: commit del splash y las placas (`66ab21c`, `69a1ee8`); AAB 0.2.0 (docs: prueba interna el 13 dic, producción el 14 dic); tramo del 15 % (13 dic); subir capturas a Play (docs: enviadas a revisión el 15 dic); abogado (`TEXTOS-REVISION.md` y registro de «Nonno» descartados por JC el 14 dic); ButApps (ya no está en Play, según docs).
- Abiertos: `finishAndRemoveTask`/recientes (`MainActivity.kt:33`, `AndroidManifest.xml:95-96`; sigue sin constancia escrita de la prueba); `docs/TEXTOS-REVISION.md` (creció con los textos de 0.3.0; ahora sin revisión de abogado por decisión de JC); `LABEL_EM = 0.51f` (`GridColumns.kt:21`); `PLAN.md` §13 (sigue «Actualizado el 3 de diciembre»); `uploads/` en el historial; pruebas en los teléfonos de los papás (incluida la ubicación en el estado del teléfono); legibilidad de la placa al 85 % (sin constancia de prueba).
- Nuevos: dependabot #1 y #2 sin revisar; plan de rechazar números, favoritos y app de teléfono propia (JC, 15 dic), sin código.

**Desfasado en secciones anteriores (no lo reescribo):** en «Estado actual, 2026-12-09 07:35» de `NEXT.md`, «splash y placas sin commitear», «0.2.0 sin AAB», «tramo del 15 %», «subir capturas» y «abogado» ya no valen; ver esta entrada.

## 2026-12-24 — Documentación de producto: métrica, foco, rumbo y planes

Decisiones de JC del 2026-12-24, al armar la documentación de producto con la misma forma que waitless e It's a Trash.

- **Métrica principal: instalaciones activas** en Play Console. La acompañan las ventas, el rating, las reseñas y las desinstalaciones. Sin analítica nueva (regla 10).
- **Seguir o cambiar de rumbo:** el 2027-06-30, unas 100 instalaciones activas y un rating de 4,0 o más. Si no se cumple, se revisan precio, ficha y foco antes de sumar funciones.
- **Mercado foco: EE. UU., en inglés y español:** hijos adultos que configuran el teléfono de sus papás, incluidas las familias latinas. La ficha sigue en 177 países y tres idiomas.
- **`STATUS.md` nuevo** con la foto de hoy, y se lee primero. `NEXT.md` queda como bitácora.
- **Carpeta `plans/`** con un archivo por entrega: 001 rechazar números, 002 contactos favoritos, 003 app de teléfono.
- **Rechazar números (plan 001):** al agregar un número, el familiar elige «Silenciar» (preseleccionado) o «Rechazar», número por número, con aviso del riesgo al rechazar. Cierra lo pendiente del 2026-12-03.
- Docs nuevos: `SCOPE.md`, `STATUS.md`, `ROADMAP.md` (reemplaza `PLAN.md` §13), `VOICE.md`, `PUBLISHING.md` y `plans/`.

## 2026-12-24 — Nonno es un regalo: sin servidores, un cobro y código abierto

Decisión de JC del 2026-12-24: «Nonno es un regalo para el mundo, por eso evitamos mantener servers, un cobro y listo, por eso es open source. Se mantiene sin tener que mantener servers ni nada (a menos que pensemos en un Nonno Pro).»

- Nonno nunca depende de un servidor, una cuenta ni un costo mensual. Una vez publicado, funciona sin mantenimiento.
- Lo que necesite servidor (asistencia remota en vivo, configurar a distancia) deja de ser la «fase 2» de Nonno y pasa a un posible **Nonno Pro**, aparte, sin decidir. Su forma, su precio y su licencia se deciden en su propia entrada, y no le quitan nada a Nonno.
- Reflejado en `SCOPE.md` (Qué es Nonno, Distribución, Lo que no se hace, Reglas) y `ROADMAP.md`.

## 2026-12-24 — Lo primero es pulir Nonno; Nonno Pro es tentativo

Decisión de JC del 2026-12-24: «Nonno Pro es una idea tentativa. Lo que primero queremos es pulir y hacer verdaderamente útil Nonno para nuestros adultos mayores.»

- Nonno Pro no es un plan ni una etapa del roadmap. No se trabaja en él mientras Nonno no esté pulido.
- La prioridad es que lo que ya existe le sirva de verdad a la persona mayor, probado en su teléfono. Reflejado en `SCOPE.md` (Lo primero) y `ROADMAP.md`.
- **Orden (JC):** rechazar números, favoritos y la app de teléfono **son** el pulido; el orden no cambia. Cada entrega se prueba con los papás de JC en sus teléfonos, y lo que se trabe (también en lo ya publicado) entra en la versión siguiente.

## 2026-12-24 — Entran 22 ideas sin servidor; integradas y fáciles de configurar

Decisiones de JC del 2026-12-24, sobre una lista de 22 ideas que no necesitan servidor: «metamos todas, pero todas deben ir con una buena UI para que se sienta bien integrado, no un mess (esto es crítico y es el producto) y deben ser configurables de manera fácil. Todo esto es nuestro producto.»

- **Entran las 22**, agrupadas en 14 planes nuevos (004 a 017). Absorben lo que estaba en la lista de v1.1, salvo la rotación de fotos de fondo.
- **Regla crítica 15, «se siente un solo producto»**, en `CRITICAL.md`, y su contrato en `docs/INTEGRATION.md`: un lugar en el inicio (una sola banda de aviso a la vez, por prioridad), una fila en su página de Ajustes, las mismas piezas y tokens, el valor por defecto escrito en el plan, el diseño en el kit de `design/system/` revisado por JC antes del código, y una lista antes de salir.
- **Orden intercalado** (JC): 001, 004, 005, 002, 006, 007, 003, y después 008 a 017 (este último tramo, propuesto). Ver `ROADMAP.md` y `plans/README.md`.
- Cada plan deja en «Abierto» lo que JC decide en el camino (valores por defecto, umbrales, la fuente de la lista de números).

## 2026-12-24 — La base de integración va primero (plan 018)

JC, 2026-12-24: «cómo nos aseguramos que cada feature salga con su UI consistente con nuestro design system, que cada feature considere dónde está su espacio y el espacio de las demás, y que encender el flag que habilita la feature sea intuitivo y fácil con un ejemplo visual de qué hace. Eso en sí mismo es lo que estamos vendiendo.»

- **Lo que vendemos es la experiencia integrada** (`SCOPE.md` → Lo que vendemos).
- **Plan 018, base de integración, va antes que todo, también antes del 001** (JC). Lleva:
  - el catálogo de funciones, que es de donde salen las filas de Ajustes, con una prueba contra los choques;
  - el mapa del espacio, `docs/FEATURES.md`, que la prueba genera;
  - «Así se ve» junto a cada interruptor, una miniatura hecha con los componentes reales;
  - `HomeBanner` con prioridad fija;
  - un guardia en CI.
- **Capturas con Roborazzi y Robolectric** (JC): dependencias nuevas, solo de prueba, aprobadas.
- `docs/FEATURES.md` se escribe a mano hasta que el plan 018 lo genere.

## 2026-12-24 — Design system: Tonal y color principal configurable (plan 019)

JC, 2026-12-24, sobre el design system: «me gusta, es accesible y básico», pero quiere el color primario configurable y un aspecto «un poco más premium sin perder lo accesible y básico». La exploración está en el lienzo «Nonno · Pasada al design system» (https://claude.ai/artifact/GZ3pnDxNeZaUjxrxfCApsm).

- **Dirección Tonal** (JC), elegida entre Papel, Tonal y Medallón:
  - los botones de cada día en un tono suave del color, con borde de 2 dp;
  - Teléfono y Necesito ayuda siguen sólidos;
  - el reloj va en SemiBold;
  - las filas tranquilas solo llevan borde.
- **Seis colores principales, Petróleo por defecto** (JC): Petróleo, Marino, Índigo, Ciruela, Cacao y Grafito.
  - Los elige el familiar en Ajustes → Inicio y apariencia → Color.
  - Todos pasan AAA en claro y en oscuro.
  - El verde, el rojo y el ámbar quedan fijos.
  - Es una lista medida, no un selector libre.
- **Plan 019 antes del 018** (JC): primero el kit, que revisa JC, y después el código. Así las capturas de referencia del 018 nacen con el aspecto nuevo.

## 2026-12-24 — Tonal profundo, la foto de la nieta y la prueba gratis

Decisiones de JC del 2026-12-24.

- **Tonal profundo reemplaza al Tonal pálido** (plan 019). La mesa de revisión vio que el tono al 14 % pierde el bloque de color que la persona reconoce, sobre todo con cataratas; el lienzo tiene una simulación aproximada. Queda así:
  - el tono sube al 34 %;
  - el nombre va en una tinta oscura del mismo color (7,1:1 o más);
  - el borde va en el color pleno.
- **La foto de la nieta** (JC: «la abuela siempre quiere tener en su celular la foto de la nieta»). El lienzo dibuja tres maneras:
  - F1: detrás de todo, como hoy; los botones la tapan.
  - F2: arriba, en su marco, con el reloj encima; caben 4 botones.
  - F3: en un círculo junto al reloj.
  - En las tres se puede ofrecer poner la misma foto en la pantalla de bloqueo.
  - **JC eligió las tres como opción**, más poner la foto en la pantalla de bloqueo (plan 021). Por defecto va junto al reloj (F3); quien ya tiene una foto de fondo se queda con F1.
- **Prueba gratis de 7 días y compra única** (plan 020): JC quiere que las familias lo prueben, «dejando muy claro que vence, porque un hijo descuidado puede dejar a su mamá sin celular».
  - Al vencer, **lo que protege nunca se apaga**: solo se bloquea cambiar ajustes, salvo lo que deshace algo.
  - Aviso en el teléfono de la persona: **una banda que aparece cada tanto, se descarta y avisa al familiar** (idea de JC). Es la banda del inicio, con prioridad baja, y nunca pide dinero a la persona: dice «Nonno nunca te va a pedir que pagues tú». La compra está solo en Ajustes, con PIN.
  - Reemplaza «de pago en Play, sin compras dentro de la app» (`DECISIONS.md`, 2026-12-03 y 2026-12-07; `SCOPE.md`).
  - Pasar a gratis es irreversible.
  - Riesgo abierto: la librería de pagos de Play podría agregar el permiso de Internet. Se comprueba antes de seguir (plan 020, paso 2).

## 2026-12-24 — El ajuste «Color» y el inicio centrado

Decisiones de JC del 2026-12-24, al pasar el kit a Tonal profundo (plan 019, paso 1).

- **El ajuste se llama «Color»**, con la ayuda «Por ejemplo, los botones del inicio.» Era lo único abierto del plan 019. «Color principal» era más largo, y «Color de los botones» no era exacto: también cambian el interruptor, lo elegido y el botón principal.
- **El reloj y los botones de cada día van centrados.** JC, al ver el kit: «está feo que no vayan centradas las cosas». El medallón y el nombre van al centro del botón, y el reloj al centro de la pantalla. Corrige «nombre a la izquierda» de la dirección Tonal profundo (D1). Las filas tranquilas (Espacio, Ayuda) y la banda del inicio siguen como filas: el ícono y el nombre a la izquierda, con el chevron.
- **Medido, para que JC decida:** Teléfono (crema sobre el verde `#0A6B3F`) da 6,4:1. Pasa AAA como texto grande, pero no el 7:1 que pide D4 para los seis colores. El verde es fijo (D3), así que no se cambió.
- **Texto grande sin desbordes y con menos interlineado.** JC: «en 1.75x se desborda el texto», y «los textos que caen en 2 líneas ocupan mucho espacio».
  - El interlineado baja: unos 1,15 en filas y botones, 1,35 en el cuerpo y 1,4 en la ayuda.
  - El título y las filas crecen menos que el cuerpo con el tamaño de texto de Nonno, como la escala no lineal de Android 14.
  - El reloj se achica al ancho de la pantalla.
  - El inicio pasa a una columna cuando un nombre no cabe.
  - Las filas bajan el control debajo del título.
  - Un botón puede ir en dos líneas entre palabras. Cambia la regla del brief «etiquetas de botón en una línea», porque gana la regla 12. Una palabra nunca se parte.

## 2026-12-24 — La foto en grande y el carrusel de fotos (plan 021)

Decisiones de JC del 2026-12-24.

- **En el marco (F2) y junto al reloj (F3), un toque abre la foto en grande**, en su propia pantalla, con Volver fijo arriba. Con la foto de fondo (F1) no hay toque, porque la foto está detrás de los botones.
- **La foto puede ser un carrusel de fotos que elige el familiar**, en las tres maneras. En la vista grande hay botones «Anterior» y «Siguiente», con el número de la foto en texto; deslizar no es obligatorio (regla 12).
  - Absorbe la «rotación de fotos de fondo» que estaba en `ROADMAP.md` → Después.
  - Siguen abiertos el máximo de fotos (propuesta: 10) y la frecuencia por defecto (propuesta: «Cada día»).

## 2026-12-24 — 0.4.0: Tonal profundo y el color configurable (plan 019)

- **El verde de acción se oscurece** de `#0A6B3F` a `#09623A` (JC: «oscurécelos»). La crema sobre él pasa de 6,4:1 a 7,3:1, así que todo texto de Nonno pasa 7:1. El rojo ya pasaba (7,3:1).
- **0.4.0 (`versionCode` 4) queda lista para publicar.** Pasó las 15 reglas y la lista de `INTEGRATION.md` §4; el resultado está en el plan 019. Sin permisos nuevos, sin cambio en los datos que se tocan (el color se guarda en las preferencias privadas), así que `PRIVACY.md` no cambia.
- **Riesgos que quedan:** TalkBack en la fila «Color» sin probar, y la prueba en los teléfonos de los papás pendiente, como en 0.2.0 y 0.3.0.

## 2026-12-24 — 0.5.0: la base de integración (plan 018)

- **El catálogo de funciones manda.** Cada función configurable se declara en `ui/features/FeatureCatalog.kt`; las páginas de Ajustes salen de ahí, y `docs/FEATURES.md` lo escribe `FeatureCatalogTest`. Una función nueva no tiene otra forma de entrar a Ajustes.
- **«Así se ve»** está siempre a la vista y usa el tamaño de letra de la persona: eran las dos propuestas del Abierto del plan, tomadas por defecto porque JC pidió no parar. JC las confirma al revisar.
- **La banda del inicio es una pieza** (`HomeBanner`), con la prioridad fija de `BannerSlot`: los planes 004, 010, 015, 020 y 006 ya tienen su lugar reservado y no pueden chocar.
- **Las capturas corren en Robolectric con el SDK 34**, porque el 36 pide Java 21 y el proyecto compila con 17. Subir el JDK queda para cuando haga falta.
- Roborazzi 1.81.0 y Robolectric 4.18.1, solo en las pruebas (aprobadas en el plan).

## 2026-12-24 — 0.6.0: la versión puente de la prueba gratis (plan 020)

- **0.6.0 marca como comprado a quien ya pagó** (plan 020, paso 1). Mientras Nonno se vende por adelantado (`PAID_UPFRONT`), cada instalación queda como comprada. Nada cambia en el teléfono.
- **La librería de pagos no entra todavía.** Podría traer el permiso de Internet (regla 10, `SCOPE.md`); se prueba primero en un teléfono real (paso 2). Hasta entonces, el plan 020 queda bloqueado después del puente.
- **Ante la duda, comprado** (`TrialRules`): sin fecha de inicio, con el reloj antes del inicio o con un valor corrupto, nada se bloquea.

## 2026-12-24 — 0.7.0: rechazar números (plan 001)

- **Nonno puede rechazar una llamada, solo si el familiar agregó ese número a mano y eligió «Rechazar».** Silenciar viene elegido. Emergencias y el familiar emparejado siempre suenan; el opt-in de riesgo solo silencia. Reemplaza «A call is never rejected» en `PRIVACY.md`, en la ficha y en los textos de Ayuda, que pasan a «nunca rechaza si tu familiar no lo pidió».
- **Un número de la lista aplica aunque sea un contacto y aunque falte el permiso de contactos** (D4 del plan, JC, 2026-12-15). El permiso se sigue pidiendo para avisar al familiar que el número está en la agenda.
- **Sin notificación al rechazar, y la nota con 80 caracteres como máximo:** las propuestas del Abierto, tomadas por defecto.
- **Pendiente de JC:** si rechazar un contacto necesita además la confirmación de la persona en su pantalla.

## 2026-12-24 — 0.8.0: el estado del teléfono en el inicio (plan 004)

- **La banda del inicio avisa de modo avión, silencio o No molestar, y batería baja**, una a la vez y con el botón que lo arregla. Los tres nacen encendidos.
- **«Sin señal» es solo el modo avión:** no se mide la señal (regla 11). **Batería: 15 %, sin cargar.** Las dos, propuestas del plan tomadas por defecto.
- **«Sin datos ni Wi-Fi» espera a JC:** pide el permiso `ACCESS_NETWORK_STATE`.
- **Nonno no cambia el modo avión ni No molestar:** abre sus ajustes. Solo vuelve a poner el timbre, si Android lo deja.

## 2026-12-24 — 0.9.0: la foto de la familia (plan 021, sin el carrusel)

- **Tres maneras y la foto en grande**, como decidió JC. **Con la foto en su marco, «Necesito ayuda» siempre queda entre los 4 botones** (regla 1): una decisión tomada al hacerlo, para que el marco nunca esconda la ayuda.
- **La pantalla de bloqueo usa `SET_WALLPAPER`**, nombrado en el plan. Apagarla o quitar la foto vuelve al fondo de fábrica, porque Nonno no puede leer el fondo anterior sin un permiso delicado. `PRIVACY.md` lo dice.
- **El carrusel espera** las preguntas del Abierto (máximo de fotos, frecuencia por defecto).

## 2026-12-24 — 0.10.0: el asistente de la primera configuración (plan 005)

- **El asistente arranca desde Ayuda, después de elegir el PIN por primera vez**, nunca al tocar el inicio (la propuesta del Abierto). Cada paso abre lo que ya está en Ajustes y se puede saltar; lo saltado queda en «Para revisar».
- **La información de emergencia de Android entra a la lista de protección.**

## 2026-12-24 — 0.11.0: contactos favoritos (plan 002) y una corrección grave

- **Favoritos:** hasta 8, el botón empieza oculto, siempre suenan, sin foto. Son las propuestas del Abierto, tomadas por defecto.
- **`sameDigits` daba «iguales» a dos números distintos del mismo largo.** Un número de la lista silenciaba cualquier llamada que llegara en el mismo formato. Venía desde 0.2.0. Corregido con prueba. JC decide si sale antes como 0.3.1.

## 2026-12-24 — 0.12.0: «¿Esto es una estafa?» y la tarjeta de la semana (plan 006)

- Un «Sí» basta, y el resultado nunca dice «es seguro» (regla 11).
- Las preguntas siempre están en Ayuda, sin PIN; el botón del inicio empieza oculto, como Favoritos (`HomeTiles.OPTIONAL`).
- La tarjeta de la semana nace encendida (propuesta del Abierto) y es la banda de prioridad más baja.
- 12 tarjetas, no 20 a 30: las más comunes en EE. UU., con fuente en `docs/ESTAFAS.md`.

## 2026-12-24 — 0.13.0: compartir un mensaje con Nonno (plan 007)

- Solo lo que la persona comparte, en memoria, sin permisos nuevos. Verde nunca es «seguro».
- Rojo solo con un enlace que imita una marca o es una IP, con un pedido de código o clave, o con dos señales. Un mensaje que solo **trae** un código (el de verificación de siempre) no cuenta.
- «Enviar a mi familiar» usa SMS, que siempre está; WhatsApp no siempre.
- Apagar «Revisar mensajes compartidos» apaga el componente: Nonno desaparece del menú Compartir.

## 2026-12-24 — El 003 y el 008 esperan a JC; 0.14.0: leer en voz alta (parte del plan 009)

- **El 003 (app de teléfono) no se empezó:** JC pidió preguntar antes si Recientes (`READ_CALL_LOG`) va en otra versión y si la llamada entrante se muestra sobre la pantalla de bloqueo. Sin lo segundo no se puede contestar con el teléfono bloqueado (regla 3). El 008 depende del 003. Se siguió con los planes que no dependen de él.
- **Leer en voz alta:** apagado por defecto; con TalkBack, Nonno no lee solo; «Escuchar» va debajo del resultado de las pantallas de la persona, no en la banda del inicio.

## 2026-12-24 — 0.15.0: recordatorios de medicamentos (plan 010)

- Dos alarmas inexactas por recordatorio (ventana de 10 minutos y otra en reposo), sin `SCHEDULE_EXACT_ALARM`: la de reposo sola puede llegar una hora tarde.
- La banda dura una hora; después se va sola. Horas comunes como interruptores, sin selector de reloj.
- Quitar algo de una lista pide confirmación con `ConfirmRemove`; Favoritos también.

## 2026-12-24 — 0.16.0: el momento del día y la linterna (parte del plan 011)

- «Jueves por la tarde» en la línea del día, no en una línea aparte; nace encendido.
- La linterna es un botón opcional que empieza oculto y se apaga sola a los 10 minutos.
- La lupa espera: CameraX no está aprobada.

## 2026-12-24 — 0.17.0: tolerancia al temblor (plan 012)

- Un solo reloj de toques para todo Nonno, no uno por botón: el toque repetido de un temblor suele caer en el botón de al lado.
- El filtro vive en las piezas comunes de `ui/` y en los botones del inicio; con TalkBack la ventana es 0.

## 2026-12-24 — El 013 espera la fuente de datos; 0.18.0: palabra secreta (plan 014)

- **El 013 no se empezó:** las dos listas necesitan datos de afuera (descargar los reportes de la FTC, y marcar apps como «se usan en estafas»). Sin ellas no hay nada útil que publicar.
- **La palabra secreta no va en el aviso de llamada**, solo el recordatorio de pedirla: el aviso se ve con el teléfono bloqueado. En Familia se ve sin PIN.
- El inglés usa comillas inglesas, no «».

## 2026-12-24 — 0.19.0: «Estoy bien» y resumen semanal (plan 015)

- La persona siempre toca Enviar; el resumen lleva solo conteos.
- El resumen comparte la banda del aviso diario y sale a la misma hora (o a las 10).
- Las opciones del catálogo pueden llevar un texto con valor (`FeatureOption.text`), para mostrar horas en el formato del teléfono.

## 2026-12-24 — 0.20.0: cambios firmados a distancia (plan 016)

- El contador contra repeticiones es la hora en que se armó el enlace; el teléfono de la persona guarda el último aceptado.
- El enlace dura una semana. Los campos se codifican antes de firmar.
- Primera lista: números (aceptar, silenciar, rechazar), favoritos (agregar, quitar) y permitir una app. Ocultar una app queda para después.
- Pendiente de comprobar: si WhatsApp deja tocar un enlace `nonno://` (también afecta al de la entrega).

## 2026-12-24 — 0.21.0: respaldo de la configuración (plan 017)

- AES-GCM con una clave PBKDF2-SHA256 de 210 000 vueltas sobre un código de 8 símbolos (40 bits): cada intento cuesta.
- Entra lo que el familiar configuró; no entra el PIN, la recuperación, el emparejamiento, la prueba ni lo propio de este teléfono. De las apps, solo las permitidas.
- Restaurar reinicia Nonno, para no dejar stores con valores viejos en memoria.

## 2026-12-25 — Herramientas: lo puntual sale del núcleo (plan 022)

- **Contexto (JC):** la ventana de entrega y el «tu teléfono está lleno» eran ejemplos de dolores y quedaron en el núcleo. La ventana solo evita algo cuando el familiar encendió «silenciar naranja y rojo» (apagado de fábrica); si no, la llamada ya suena.
- **Página nueva de Ajustes, «Herramientas»** (la octava): Entrega, Espacio, Necesito ayuda, Favoritos, «¿Esto es una estafa?», Linterna, Medicamentos, «Estoy bien», resumen semanal, palabra secreta, tarjeta de la semana, cambios a distancia y respaldo. Cada herramienta con botón tiene «Mostrar en el inicio».
- **«Necesito ayuda»** sigue en el inicio de fábrica y se quita desde Herramientas.
- **Entrega y Espacio** empiezan ocultos solo en instalaciones nuevas; a quien actualiza no se le mueve el inicio.
- **«Es un repartidor»** sale en el aviso solo con el silencio de naranja y rojo encendido.
- **La tarjeta de la semana** nace apagada, para todos.
- **No hacer:** volver a poner una herramienta en el inicio de fábrica sin pasar por aquí (2026-12-25).

## 2026-12-25 — Respuestas de JC a las preguntas abiertas

- **App de teléfono (003):** Recientes en una versión aparte; la pantalla de llamada (solo ella) sobre la pantalla de bloqueo; la activa el familiar, apagada; emergencias probadas con pruebas y en el emulador sin red; una frase para los números ocultos.
- **Prueba gratis (020):** JC evalúa quedarse de pago upfront; se itera después en una sesión BMAD (party mode). Nada de la librería de pagos hasta entonces.
- **Rechazar a un contacto (001):** sin confirmación de la persona; la pantalla del familiar dice que es un contacto guardado.
- **Sin internet (004):** entra, con la prioridad más baja de los avisos del teléfono; el texto se revisa (foco EE. UU., sin nombrar WhatsApp).
- **Carrusel (021):** hasta 10 fotos, cada día, y tocar la foto abre el carrusel.
- **Lupa (011):** CameraX aprobada. **Momento del día:** apagado por defecto.
- **Listas (013):** bajar los reportes de la FTC; apps solo con fuente pública y texto suave.
- **0.3.1:** la corrección de `sameDigits` sale sola, antes.
- **Enlaces `nonno://`:** JC los prueba en WhatsApp en la ronda de pruebas en teléfonos reales; si no se tocan, App Links.
- **«Así se ve»:** plegado, se abre con «Ver cómo se ve».
- **`SCOPE.md`:** Claude lo edita (Núcleo y herramientas; registro de llamadas en versión aparte; números ocultos).
- **Ficha de Play:** se reescribe con el núcleo arriba y las herramientas en una lista.

## 2026-12-25 — Nonno tiene su propia sección en cocuylabs.xyz (plan 023)

- **JC:** una página principal del producto, una ruta aparte con la guía completa de uso, y términos, privacidad y lo demás en la misma sección, en los tres idiomas. Se hace en el repo del sitio (`cocuy-labs`). Las rutas de hoy (`/nonno/privacy-policy`, `/nonno/terms`) no cambian de dirección.
- **Respuestas (2026-12-25):** la guía en `/nonno/guide` en los tres idiomas; capturas generadas en el emulador por idioma, con datos de ejemplo; un capítulo para cada teléfono (el de la persona y el del familiar); los App Links, si hacen falta, en `/nonno/open/…` con `assetlinks.json` en la raíz.

## 2026-12-27 — 0.3.1, la corrección de `sameDigits` sobre 0.3.0

- **Rama `release/0.3.1`** desde `6147903` (0.3.0): la corrección (`51950c5`, la misma de `0585b5f`) y la versión (`1b7e066`). La prueba va en `CallPolicyTest`, porque `RejectNumbersTest` no existe en 0.3.0; falla sin la corrección. También cubre «Siempre suenan», que tenía el mismo error.
- **`versionCode` 4**, el mismo de 0.4.0 en `main`. 0.4.0 nunca se subió a Play y `main` sale después con un código mayor, así que solo el AAB de 0.4.0 deja de poder subirse. `fastlane/.../changelogs/4.txt` en `main` sigue siendo el de 0.4.0; el de 0.3.1 vive en la rama.
- Comprobado en la rama: spotless, pruebas (158), lint y release de los dos sabores; AAB firmado. La rama y la etiqueta `v0.3.1` se subieron el 2026-12-27 con el okay de JC.

## 2026-12-27 — 0.23.0, los ajustes chicos sobre 0.22.0

- **«Sin internet» (004):** `ACCESS_NETWORK_STATE` (permiso normal, sin diálogo; Nonno sigue sin `INTERNET`). Avisa solo cuando Android no tiene ninguna red con internet; una red que está pero no funciona no avisa (regla 11). El modo avión le gana. Encendido, con interruptor en Ajustes → Este teléfono. «Ver el Wi-Fi» abre el panel de internet de Android (10+) o los ajustes de Wi-Fi.
- **Su lugar en la banda, decidido al hacerlo:** debajo de la entrega y de «Estoy bien», encima de la prueba gratis y la tarjeta. Las llamadas siguen funcionando sin internet, y quien no tiene datos fuera de casa lo vería todo el día tapando esos avisos. Los demás avisos del teléfono siguen arriba de la entrega. JC confirma.
- **Encontrado en emulador:** justo después de perder el Wi-Fi, Android todavía da esa red como activa, y el aviso no salía una de cada tres veces. La red que se acaba de perder cuenta como perdida; 5 de 5 después del arreglo.
- **Momento del día (011):** nace apagado. Quien instaló 0.16.0 a 0.22.0 y nunca lo tocó también lo ve apagado (ninguna de esas versiones salió a Play).
- **«Así se ve»:** plegado detrás de «Ver cómo se ve» / «Ocultar cómo se ve». El botón hace de título; TalkBack sigue leyendo «Así se ve» con el ejemplo. Las capturas de referencia lo dibujan abierto.
- **Contacto guardado (001):** el aviso ya existía; ahora dice la frase de JC, «Este número está en sus contactos como {nombre}».
- **Ficha de Play:** reescrita en los tres idiomas (`store-listing/`), con lo que Nonno hace siempre arriba, las herramientas en una lista y lo que no hace al final. Los nombres son los de la app. Título y descripción breve sin cambios.

## 2026-12-28 — 0.24.0, la lupa (plan 011)

- **CameraX 1.7.0** (`camera-camera2`, `camera-lifecycle`, `camera-view`), aprobada por JC el 2026-12-25. `camera-view` y no `camera-compose`: deja copiar la imagen de la pantalla para «Congelar» sin tomar una foto. El manifiesto final no tiene `INTERNET`.
- **Una Activity propia,** no una ruta del inicio: la cámara sigue el ciclo de esa pantalla y se cierra al salir (comprobado en emulador). El botón la abre directo, como la Linterna se enciende directo.
- **Permiso `CAMERA`, con la cámara como función no obligatoria,** para que Play no esconda Nonno de teléfonos y tablets sin cámara.
- **Decidido al hacerlo:** zoom en pasos de 1×, 2×, 3×, 4×, 6× y 8× (más allá, la imagen se ve borrosa); con la imagen congelada, Acercar y Alejar se apagan; con solo cámara delantera, la lupa usa esa. JC confirma.

## 2026-12-28 — Nonno sigue de pago por adelantado; la prueba gratis queda en pausa (plan 020)

Decisión de JC, en una sesión de party mode (al estilo BMAD) sobre el plan 020.

- **Nonno sigue de pago por adelantado en Play** (base US$2,35). Reemplaza «gratis con prueba de 7 días» en `SCOPE.md` (2026-12-24). La librería de pagos no entra.
- **Razón:** el cambio a gratis es irreversible, y seguir de pago deja la puerta abierta. La prueba gratis depende de que la compra funcione sin el permiso de Internet (paso 2), algo que nadie comprobó. Con D3 (lo que protege nunca se apaga), la prueba se vuelve en la práctica «gratis, y se paga para cambiar ajustes», y eso es mucho código delicado para cobrar US$2.
- **Lo que pesa más:** las instalaciones activas. JC: Nonno es «un regalo para el mundo», y a US$2 el cobro también es un regalo.
- **Punto de partida:** 0 instalaciones y 0 ventas (2026-12-28, según JC).
- **Disparador para volver a decidir:** se revisa el plan 020 si **al 31 de marzo de 2027 hay menos de unas 30 instalaciones activas**, o en la revisión del 30 de junio de 2027 (`SCOPE.md`). También cuentan las reseñas que digan que no sabían si les iba a servir antes de comprarlo.
- **Lo que se queda:** la puente (0.6.0, marca como comprado a quien paga), `TrialRules` y `AfterTrial` siguen en el código detrás de `PAID_UPFRONT = true`, listos por si se activa la prueba.
- **Mientras tanto:** las instalaciones se buscan sin cambiar el modelo, con códigos de promoción de Play para familias y reseñas, y con el sabor `foss` gratis.
- **Para julio de 2027:** comprobar el paso 2 (si la compra funciona sin `INTERNET`) en una rama aparte, para que la prueba gratis quede lista si se activa (plan 020).

## 2026-12-28 — 0.25.0, el carrusel de fotos (plan 021)

- **Hasta 10 fotos, una distinta cada día, y tocar la foto abre el carrusel** (JC, 2026-12-25).
- **Decidido al hacerlo:** sin la opción de frecuencia (cada hora, al encender la pantalla): solo cada día, como dijo JC. Agregar una foto no cambia la de hoy. El Clásico cambia o quita la foto que está a la vista. La pantalla de bloqueo no cambia sola cada día. JC confirma.
- **Solo la foto de hoy en memoria;** las demás se abren al mirarlas. La foto de antes del carrusel queda primera, sin moverla de archivo (regla 13).

## 2026-12-28 — 0.26.0, Nonno como app de teléfono (plan 003)

- **Telecom sigue haciendo sonar el teléfono;** Nonno solo dibuja la pantalla (`IN_CALL_SERVICE_UI`, sin `IN_CALL_SERVICE_RINGING`). Así el timbre, el silencio del filtro y el modo No molestar siguen siendo los de Android.
- **El marcador de Nonno está apagado mientras Nonno no es la app de teléfono,** para que un número tocado en otra app no ofrezca Nonno a quien no la activó.
- **«Contestar» y «Colgar» van fijos abajo, separados;** en llamada, «Colgar» también fijo abajo. Encontrado en emulador: con el teclado abierto, Colgar quedaba fuera de la pantalla.
- **Las llamadas salientes no pasan por el puntaje del filtro.** Con el rol de app de teléfono, Android también las manda al filtro; antes se trataban como entrantes.
- **Comprobado en emulador:** si Nonno muere en una llamada, la llamada sigue y Telecom usa la pantalla del sistema; una llamada al 911 hecha desde Nonno pasa a la pantalla de emergencia de Android.
- **No se publica sin la prueba de JC en un teléfono real** (D3). Recientes (`READ_CALL_LOG`) va en otra versión.

## 2026-12-28 — Las primeras instalaciones (plan 024)

Decisiones de JC, en la segunda ronda del party mode.

- **Una sola versión a producción** con lo que hay en `main` (0.4.0 a 0.26.0), en vez de una por entrega. En Play sigue la 0.3.0, y la ficha nueva describe herramientas que no tiene. Reemplaza en `ROADMAP.md` la regla de publicar cada entrega por separado; las entregas siguen numeradas en `main`.
- **La historia se cuenta en público** («lo hice para mis papás»), sin sus nombres, números ni fotos.
- **No hay una ronda a mano con conocidos:** JC no tiene esa red y sus papás están lejos. Las primeras instalaciones salen de posts públicos (Show HN, Reddit, grupos de familias latinas en EE. UU.), con códigos de promoción a cambio de una opinión, nunca de una reseña.
- **Se mide con enlaces UTM y Play Console**, sin tocar el código (regla 10).
- **`foss` en IzzyOnDroid o F-Droid queda para después.**
- **La prueba antes de publicar es en el Android de JC**, con la lista del plan 024 e instalando desde la prueba interna de Play. La de sus papás, cuando se pueda, no frena la publicación. Reemplaza, para esta versión, «la probaron los papás de JC» de `ROADMAP.md`.

## 2026-12-28 — La versión de producción del plan 024: 0.26.0, lista para la prueba de JC

- **La versión que sube es la 0.26.0 (`versionCode` 26),** sin una versión nueva: `main` no cambió en código desde el commit `14aedb7`. AAB firmado con la clave de subida de siempre (la misma huella que el de 0.3.1), fuera del repo.
- **Las notas de `changelogs/26.txt` ahora resumen todo lo nuevo desde la 0.3.0,** no solo la app de teléfono, porque son las que se pegan en producción (462 a 475 caracteres).
- **Las reglas de `CRITICAL.md` se pasaron versión por versión** (sus entradas, de 0.4.0 a 0.26.0). Permisos nuevos desde la 0.3.0: `ACCESS_NETWORK_STATE` (0.23.0), `CAMERA` (0.24.0), `SET_WALLPAPER` (0.9.0) y `USE_FULL_SCREEN_INTENT` (0.26.0). Sigue sin `INTERNET` ni `READ_CALL_LOG`. Play Console pide la declaración de `USE_FULL_SCREEN_INTENT` y revisar «Seguridad de los datos» **(JC)**.
- **Capturas nuevas en los tres idiomas,** de pantallas reales de la 0.26.0 en emulador: inicio, aviso de llamada, app de control remoto, batería baja, «Necesito ayuda» y «¿Esto es una estafa?». Seis en vez de cinco; sale la del aviso de Google Play, que está detrás del PIN. Números ficticios y una app vacía hecha en local para el aviso de control remoto.
- **La ficha nombra la app de teléfono** y aclara que el número oculto no pasa por el filtro (con la app de teléfono, la llamada oculta sí llega a la pantalla de Nonno). **Si la app de teléfono no pasa el punto 11 de la prueba de JC,** se sacan esa línea de la ficha y la última viñeta de las notas antes de publicar.
- **Borradores de los posts** en `store-listing/en-US/posts.md` y `store-listing/es-419/posts.md`, con un enlace UTM por canal. Lo personal queda entre corchetes para JC; nada se inventa. Los publica JC.
- **La 0.3.1 no se sube a Play (JC, 2026-12-28):** se va directo con la 0.26.0, que también trae la corrección de `sameDigits`. La rama `release/0.3.1` y la etiqueta `v0.3.1` quedan en GitHub como historia. Hasta que salga la 0.26.0, la 0.3.0 en Play sigue con ese error.

## 2026-12-28 — 0.27.0, el aviso de copias de WhatsApp (plan 013)

- **Los datos de la FTC no se bajan todavía (JC).** La lista de números del plan 013 espera.
- **Las apps de cuidado se reconocen por el nombre, no por una lista de ids (JC):** no apareció una fuente pública firme con ids de paquete, y esas apps cambian de id. Se avisa de una app que se llama WhatsApp (con un prefijo corto o un sufijo conocido) y no es de WhatsApp; la fuente es el centro de ayuda de WhatsApp. Falsos limpiadores y VPN dudosas quedan fuera.
- **Un solo lugar, `AppWarning`, decide la nota de peligro** de una app nueva; el control remoto va primero.
- **Para el plan 024:** la 0.26.0 sigue siendo la versión preparada para producción. Si JC prefiere subir la 0.27.0, hay que rehacer el AAB y juntar sus notas con las de la 0.26.0.

## 2026-12-28 — 0.28.0, el Dynamic Header y la ventana de entrega como herramienta menor

- **Encontrado en un Xiaomi real (0.2.0 actualizado a 0.27.0, inicio Clásico):** con el aviso de silencio bajo el reloj, la página no entraba; Ayuda y Cámara quedaban abajo, visibles solo desplazando, sin nada que lo indicara (regla 5). Pasaba con cualquier aviso desde la 0.5.0.
- **El Dynamic Header (nombre de JC):** arriba de los dos inicios, de un solo alto. El reloj, o un aviso en su lugar, con la hora en una línea («1:18 p. m. · Lunes»). El reloj y el aviso más alto se acomodan sin verse en el mismo lugar, así la grilla nunca se mueve. El aviso muestra su frase y su botón; la segunda frase la lee TalkBack. Reemplaza a la banda del inicio (`HomeBanner`, `BannerSlot` pasan a `DynamicHeader`, `HeaderSlot`). Se descartaron una segunda página y achicar los íconos: cambiaban el diseño según hubiera aviso o no.
- **La ventana de entrega baja de nivel, sin borrarse (JC: «bastante inútil en la vida real»):** el aviso de llamada amarillo deja de decir «Puede ser un repartidor» (ahora «Si te piden dinero o códigos, cuelga.»); con la ventana abierta su botón queda en su lugar y dice hasta cuándo, sin aviso en el Dynamic Header; sale de la ficha de Play. Sigue apagada y oculta de fábrica, con su enlace firmado, y el filtro sigue bajando el nivel solo mientras está abierta.
- **Inventario de avisos:** los que hay y cinco que faltan, en `INTEGRATION.md` §1. El más importante: avisar cuando Nonno pierde el filtro de llamadas o las notificaciones. JC decide cuáles entran.
- **Para el plan 024:** esta versión arregla algo visto en un teléfono real. Conviene que la de producción sea la 0.28.0 en vez de la 0.26.0.

## 2026-12-28 — 0.29.0, los cinco avisos nuevos del Dynamic Header

JC: «hazlos todos, configurables de cuál se muestra».

- **Nonno no puede avisar de las llamadas** (prioridad 2): Android le quitó el filtro (rol de filtro de llamadas, Android 10 y después) o sus notificaciones están apagadas. Se vuelve a leer cada vez que el inicio vuelve al frente. El botón «Avisar a mi familiar» abre un mensaje, solo con un familiar emparejado; sin él, la frase dice que lo pida.
- **Se instaló una app peligrosa** (5): una app en espera con nota de peligro (`AppWarning`). «Ver» abre la pantalla de apps nuevas. Se va cuando el familiar la permite o la quita.
- **Después de una llamada con señales de estafa** (6): media hora después de una llamada naranja o roja, «No devuelvas esa llamada». Solo en memoria (`LastScreened`): se va si Nonno se cierra (regla 10).
- **Una app puede ver lo que hay en tu teléfono** (8): reemplaza la pantalla entera que salía al abrir Nonno; «Ver» la abre y al cerrarla queda vista, como antes.
- **El teléfono casi lleno** (11): menos de 1 GB o del 5 % libre (`StorageSnapshot.almostFull`), con «Ver el espacio».
- **Cada uno tiene su interruptor**, encendido de fábrica, en la página donde vive lo que avisa: Este teléfono (filtro y espacio), Apps, Llamadas y Seguridad.
- **El Dynamic Header reserva el alto del más alto de los avisos de texto fijo** (los del teléfono y el de la llamada). Encontrado en el emulador: con solo el de silencio reservado, el de la llamada, de tres líneas, bajaba la grilla 90 px.
- **Comprobado en emulador:** la llamada riesgosa y «OK»; la app peligrosa (la app vacía «GBWhatsApp»); el filtro quitado y devuelto con `cmd role`; el disco lleno a propósito y vaciado. La grilla no se movió en ningún caso. **Comprobado en un Xiaomi real (Android 13, MIUI, inicio Clásico):** con el aviso de silencio se ven los 8 botones, también Ayuda; «Activar el sonido» abre el panel de volumen de MIUI (MIUI no deja que Nonno lo active solo), y al subir el tono el aviso se va; aparece el de acceso especial (Nova Launcher), «Ver» abre la explicación y «Cerrar» lo deja visto. La grilla queda en el mismo lugar con los tres estados.

## 2026-12-28 — La versión de producción del plan 024 pasa a ser la 0.29.0

- **JC:** sube la 0.29.0 en vez de la 0.26.0, porque trae el Dynamic Header, que arregla Ayuda escondida en el Clásico (visto en un Xiaomi real).
- **`changelogs/29.txt` resume todo desde la 0.3.0** (489 a 498 caracteres); `26.txt` vuelve a sus notas de la app de teléfono.
- **AAB firmado y verificado,** con la misma clave de subida, fuera del repo.
- **Capturas sacadas de nuevo** de la 0.29.0 en los tres idiomas: cambiaron el inicio y el aviso de batería, que ahora va en el Dynamic Header.

## 2026-12-28 — Producción con todo junto, más adelante

- **JC:** «prefiero salir con todo cuando estemos más avanzados, así que no hace falta compilar a cada rato». El plan 024 queda en espera; JC decide cuándo se sale.
- **Hasta entonces, ni AAB ni versión nueva por cada cambio.** Se trabaja en `main` y se comprueba con lo de siempre (guardia de UI, spotless, pruebas, capturas, lint y los release de los dos sabores). El `versionCode`, el `versionName`, las notas de Play y el AAB se arman una sola vez, el día de la salida. Reemplaza «cada plan en su propia versión» de las instrucciones de esta tanda.
- **La corrección del contacto como riesgo (`5e4b123`) queda en `main`** sin versión propia; sale con todo.

## 2026-12-28 — La app de teléfono sin deslizar, contra el toque accidental

- **JC aprobó el permiso `WAKE_LOCK`** para apagar la pantalla de llamada cuando el sensor de proximidad está tapado.
- **Contestar y rechazar se mantienen apretados medio segundo** (barra que se llena), y la pantalla no responde el primer medio segundo. Con TalkBack, el doble toque actúa al instante.
- **Detalle en el plan 003**, «Contra el toque accidental».


## 2026-12-29 — La lista de números de la FTC, solo en EE. UU. y sin internet

- **Decisión:** Nonno trae dentro del APK una lista de números reportados a la FTC (Do Not Call): los reportados 3 veces o más, desde al menos 2 estados, en el último mes. Solo avisa; nunca silencia ni rechaza (regla 1), tampoco con «Silenciar riesgo» encendido: una llamada que es naranja solo por la lista sigue sonando, porque la FTC no verifica y un número falsificado puede ser el de una farmacia (JC). Un contacto, un favorito, el familiar, una emergencia o «Siempre suena» le ganan siempre. El interruptor en Ajustes → Llamadas solo aparece en un teléfono de EE. UU. (la región que ya lee Nonno), y allí nace encendido; en otro país no aparece y nada cambia.
- **Sin internet (JC):** la lista se arma de nuestro lado y viaja con cada versión. Bajarla desde el teléfono pediría el permiso de internet y un servidor, que `SCOPE.md` no deja. Por eso «Nonno no se conecta a nada» sigue siendo cierto.
- **Una vez al mes, en el Mac de JC (JC):** `scripts/ftc-numbers.py` lee la API de la FTC (`api.ftc.gov`, con una clave de api.data.gov que JC saca y guarda en `~/.config/nonno/ftc-api-key`, fuera del repo) y rearma la lista antes de publicar. Nada corre en GitHub: JC no quiere ocuparse de cobros de Actions. La página de la FTC bloquea los scripts; la API no (probado el 2026-12-29). De cada reporte se usa solo el número y el estado; el resto (ciudad, código de área de quien reportó) no se guarda.
- **Contra una lista envenenada:** la FTC no verifica los reportes. Con 2 estados o más, una sola persona no puede meter un número. La lista va dentro del APK firmado, en el repo, así cada cambio se ve en el diff; las pruebas revisan su forma.
- **Primera lista:** 6.088 números, del 2026-11-23 al 2026-12-22 (22 archivos diarios, 256.597 reportes, 208.749 números distintos), armada desde el navegador porque la página de la FTC rechaza `curl`.
- **No:** la clave de la API no es un respaldo de la FTC; Nonno dice «reportados a la FTC», nunca que la FTC lo aprueba (regla 11).

## 2026-12-29 — La página «Hoy», «Noticias» y el aspecto limpio del clásico (plan 025)

- **Decisión:** el inicio clásico suma una página «Hoy» a la izquierda de la primera, que se abre deslizando a la derecha o tocando su punto: fotos de la familia, la tarjeta de la semana, los recordatorios del día y una tarjeta «Noticias». En el básico son dos botones opcionales. «Noticias» abre la app que elige el familiar, con Brave sugerido por su bloqueo de anuncios. Y el clásico suma la opción «Aspecto limpio»: íconos y letra de tamaño normal, sin bandeja marcada.
- **Razón (JC):** a su papá le encanta el feed de otros launchers y le gusta la vista limpia de un launcher normal; se maneja bien con el teléfono. Deslizar a la derecha no es un gesto escondido en el clásico: es el mismo de sus páginas, con el punto a la vista.
- **Sin internet:** Nonno no muestra titulares; la tarjeta abre otra app. El aspecto limpio es una opción del clásico, no un tercer modo (JC), y no toca los mínimos de toque ni de contraste.
- **Los nombres en 18 (JC):** en el aspecto limpio, los nombres de los íconos van en 18, por debajo de los 20 que pide la regla 5 de producto para el texto. Es la única excepción, y solo en una opción del familiar, apagada de fábrica. Los blancos de toque siguen en 56 y el contraste no cambia.
- **Los puntos de página (JC):** rellenos y juntos, como en un launcher común; lo que se toca es una parte igual de la fila por página, muy por encima de 56.

## 2026-12-29 — Instalar una app sin perderse (plan 026)

- **Decisión:** arriba en Ajustes → Apps, «Instalar una app» abre Google Play directo, sin el aviso de la persona. Al volver a Nonno, la app recién instalada abre su ficha sola, con «Usarla para Noticias» si es un navegador o de noticias.
- **El PIN se pide igual (JC):** la regla 9 no cambia. La ficha llega con el campo listo; una ventana sin PIN es lo que aprovecharía quien guía a la persona por teléfono.
- **Razón (JC):** instalar Brave no fue intuitivo: Play escondido entre las apps cuidadosas, un aviso pensado para la persona y la aprobación en otro lugar.

## 2026-12-29 — Después de permitir una app, una confirmación

- **Corregido:** al permitir una app nueva, la ficha de la siguiente en espera aparecía en el mismo lugar, con el mismo botón. Sin ninguna señal de que la primera había quedado permitida, JC volvió a tocar y permitió otra app sin querer (en su Xiaomi). Ahora sale «Brave quedó permitida», «Ya está en el inicio» y «Listo» abajo, donde estaba «Permitir»; las otras apps en espera, con un botón aparte. El PIN seguía pidiéndose para cada app.

## 2026-12-29 — Apps recomendadas (plan 027)

- **Decisión:** una lista corta de apps que Nonno recomienda, armada a mano por JC y dentro del APK, cada una con para qué sirve, por qué (hechos con su fuente y fecha) y un botón a su ficha oficial en Google Play. Empieza con Brave (bloquea anuncios y rastreadores).
- **Sin responsabilidad para Cocuy Labs (JC):** cada ficha dice que la app es de otra empresa, que Nonno no está afiliado ni recibe nada, que no controla lo que la app hace y que instalarla es decisión del familiar; va también en `TERMS.md`. Sin enlaces de referido. La app instalada espera la aprobación con el PIN como cualquier otra.

## 2026-12-29 — Una pasada por la UI con JC (plan 028)

- **Decisión:** JC y Claude recorren la UI pantalla por pantalla en un teléfono real, anotan cada problema en una tabla con su gravedad y lo arreglan por tandas (lo visual, por el kit). La evaluación de los desplazamientos, que estaba en el ROADMAP, entra en este plan.
- **Razón (JC):** «vi muchas malas UX». Las capturas de referencia dibujan piezas sueltas y no vieron lo que JC encontró usando su Xiaomi.
- **Los CSV, no la API (JC, 2026-12-29):** la lista mensual se arma desde los CSV de la página de la FTC, leídos en Chrome (`scripts/ftc-browser.js`) y escritos con `scripts/ftc-numbers.py import`. La API iba una semana atrás (dio 10 días con datos de 21) y frenaba cerca de 1.000 páginas por hora; queda de respaldo.
