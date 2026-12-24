# Qué sigue — Nonno Launcher

Brief para retomar hoy en Cursor o Claude. Antes de escribir código, lee también [`DECISIONS.md`](DECISIONS.md) y [`PLAN.md`](PLAN.md). No contradigas esas decisiones (sobre todo: nunca rechazar una llamada por defecto, sin backend en el MVP, sin `AccessibilityService` ni SMS/call-log en el MVP).

Trabajo en `/Users/jcmujica/Code/jc/nonno-launcher`, rama `main`, commits con Conventional Commits y `git commit -s`. El repo es de `cocuylabs`. **No hagas push** hasta que JC lo pida para ese push.

## ~~Estado actual (2026-12-03, último commit `ca281cf`)~~ _(desfasado; el estado al 2026-12-07 está al final de este archivo; HEAD es `de005ac`)_

Ya está y compila (tests unitarios, lint, APK debug y release con R8 para `play` y `foss`). El repo público es `github.com/cocuylabs/nonno-launcher` (`origin`, rama `main`). **No hagas push** hasta que JC lo pida para ese push.

- Módulo único `:app`, Kotlin + Jetpack Compose (Material 3), Navigation 3, ViewModel + StateFlow, `AppContainer` (DI manual). Sin permiso de Internet.
- Pantalla de inicio en **modo Básico**: dos botones por fila, con el logo de la app o una marca de Nonno, y el texto en líneas enteras (commit `35eff5e`). El reloj sigue a lo ancho. El familiar puede reordenar y ocultar botones en Opciones (Teléfono no se oculta; Ayuda sigue abajo). Familia abre el familiar emparejado, o explica que el emparejamiento está en Ayuda. El botón Ayuda pide un PIN.
- `CallScreeningService` con el rol `ROLE_CALL_SCREENING`; `CallRiskScorer` sigue la tabla de `PLAN.md` §6 (libphonenumber, repeticiones, ventana de entrega) y tiene tests. El servicio **siempre permite** la llamada (nunca la rechaza). Silenciar solo si el familiar lo activó en Opciones. El aviso no muestra el número. La lista de sospechosos queda para v1.1. El código de país por defecto es `1` (EE. UU.), coherente con los papás de JC.
- Sabores `play` y `foss`, CI en GitHub Actions, strings en `values/` (inglés), `values-es/` y `values-pt-rBR/`.
- Tipografía Atkinson Hyperlegible Next y la paleta de marca. El ícono es el escudo con la «n» calada, adaptativo (fondo navy, escudo crema, más una versión monocromo); ver «Marca final» en `DECISIONS.md`.
- **PIN:** lo elige quien abre por primera vez los Ajustes de Nonno (desde Ayuda, que desde 0.3.0 no pide PIN) y se guarda solo como hash en el teléfono. Ya no existe el placeholder `0000`.
- En commits de este mismo día también están el emparejamiento presencial, la cuarentena de apps, la ventana de entrega y los borradores de la ficha de Play (puntos 5 a 8). El modo Clásico (lista con el nombre al lado del ícono) y la foto de fondo fija están en el commit `ca281cf` y se describen en «Añadido el 2026-12-03».

## Orden de trabajo sugerido

### 1. Revisar el layout de una columna en un emulador — hecho (2026-12-03)

Revisado en el emulador Pixel 9 (API 36) con `assemblePlayDebug`, en inglés, español y portugués, a escala de fuente 100 % y 200 %, y también en una ventana más baja (1080×1920). El reloj y los mosaicos se leen enteros; los botones siguen por encima de 56 dp. A 200 % la fecha en una sola línea dejaba el número del día solo. Quedó en dos líneas: día de la semana y fecha. En la ventana baja con fuente grande hay que desplazar para ver Familia y Ayuda; el desplazamiento muestra las palabras completas.

### 2. Reemplazar el PIN placeholder `0000` — hecho (2026-12-03)

Propuesta local, sin servidor. JC puede cambiarla:

- Quien abre por primera vez los Ajustes de Nonno elige un PIN de 4 dígitos y lo escribe otra vez. El texto pide hacerlo con el familiar. No hay PIN por defecto: `0000` no abre nada.
- Solo se guarda un hash PBKDF2-HMAC-SHA256 con sal (120.000 iteraciones), en preferencias privadas. El PIN no queda en claro ni sale del teléfono.
- Tras confirmar, se muestra una sola vez un código de 8 dígitos. No se guarda nada hasta pulsar «Ya lo anoté». «Olvidé mi PIN» pide ese código y deja elegir otro, con un código nuevo.
- Si se pierden el PIN y el código, la única salida es borrar el almacenamiento de Nonno en los ajustes de Android. No hay un botón en la pantalla del PIN que lo borre.
- Cambiar el PIN está en Ajustes › Familia y PIN, que ya pidió el PIN.
- Probado en el emulador Pixel API 34: alta, PIN que no coincide, `0000` rechazado y el PIN elegido abre Ayuda. A escala de fuente 200 % el botón Continuar queda fijo abajo.

`PlaceholderPinVerifier` ya no está en el código.

### 3. Ícono adaptativo de verdad — hecho (2026-12-03)

El ícono del launcher es el escudo en vector, dentro de la zona segura del ícono adaptativo: fondo navy, escudo crema, y la misma silueta en monocromo. Se revisó a 48 px y recortado en círculo: se lee como escudo. La wordmark con la «n» y el escudo teal sigue en `design/` como boceto; a 48 dp no se leería, y JC no quiere más ciclo de logo ahora. Una «n» cursiva queda para más adelante.

### 4. Pedir el rol de filtro de llamadas y construir la UI de aviso — hecho (2026-12-03)

- Ayuda tiene «Revisar mis llamadas». Pide `ROLE_CALL_SCREENING` en Android 10 o más, y el permiso de notificaciones para poder avisar. En versiones anteriores el texto dice que ese rol no existe.
- La llamada siempre se permite: `setRejectCall(false)` y `setSilenceCall(false)`. Silenciar sigue apagado hasta un opt-in explícito del familiar.
- El puntaje sigue la tabla de `PLAN.md` §6. País distinto +2 (libphonenumber), el mismo número 3 veces en 30 minutos +2, varios números con los mismos 7 primeros dígitos en una hora +2, entre las 22:00 y las 08:00 +1, verificación fallida +3, «Es un repartidor» −3 durante 24 horas. La lista de sospechosos es v1.1: no se embarca, pero un número de esa lista no recibiría el descuento de la ventana.
- Verde si hay ventana de entrega y no hay señales graves. Amarillo si no hay señales, o si solo es de noche (1 punto). Naranja con 2 o 3, o si falló la verificación. Rojo con 4 o más. La ventana en sí (el botón de 1, 2 o 4 horas) es el punto 7; el puntaje ya la acepta.
- Notificación de alta prioridad, sin mostrar el número. Botones «Es un repartidor» y «No lo conozco». «No lo conozco» solo cierra el aviso: avisar al familiar espera al emparejamiento.
- Los números ocultos no se puntúan. Ayuda lo dice en los tres idiomas.

### 5. Emparejamiento presencial con el familiar — hecho (2026-12-03)

Propuesta local, sin servidor. JC puede cambiar el canal principal; hoy están los dos.

- En Opciones (detrás del PIN): consentimiento en el teléfono del adulto mayor, luego el número del familiar y un QR con el mismo código escrito en letras grandes. El familiar lo escribe en «Soy el familiar». No hay permiso de cámara. Un número de 10 dígitos se guarda como de Estados Unidos (`+1`).
- El secreto es de 128 bits. El modo familiar muestra un código de 6 dígitos, válido 10 minutos (el anterior también), calculado con HMAC. Nonno no lo envía. En el otro teléfono se puede comprobar.
- El mosaico Familia deja de decir «próximamente». Si hay familiar, abre un mensaje prellenado. «Necesito ayuda» pide la ubicación solo al pulsar; si se niega, el mensaje sale igual, sin mapa. WhatsApp (`wa.me`) o SMS (`ACTION_SENDTO`); la persona pulsa Enviar. Sin `SEND_SMS`.
- «No lo conozco» abre ese mismo borrador. La notificación sigue sin mostrar el número.
- Silenciar llamadas naranja y rojas, o números elegidos, está en Opciones y apagado. Nunca se rechaza una llamada. Un contacto guardado no se silencia: hace falta el permiso de contactos y, si se niega, esa opción no silencia a nadie. El tema puede ser el del teléfono, claro u oscuro.
- El texto del consentimiento es un borrador, no asesoría legal.

### 6. Cuarentena de instalaciones y scareware — hecho (2026-12-03)

- La primera lectura, cuando Nonno es la pantalla de inicio, solo recuerda lo ya instalado. No pone el teléfono en cuarentena. Después, una app nueva (también de Play) queda fuera del inicio hasta que el familiar la enciende. Si Nonno no es la pantalla de inicio, la lista está incompleta a propósito: no se usa `QUERY_ALL_PACKAGES`. Una app sin ícono de inicio puede no verse.
- En Opciones, «Apps en la pantalla de inicio»: interruptor por app, nuevas primero, búsqueda por nombre. Teléfono, Mensajes, Cámara y Fotos siguen siempre en el inicio. Play, Facebook, navegador, Archivos y Ajustes dicen «pide el PIN» y, cada vez que se abren desde Nonno, muestran el aviso del anuncio que llena el teléfono.
- El aviso del inicio y la notificación (si hay permiso) llevan a la ficha: de dónde vino, quitar con el desinstalador del sistema, o avisar al familiar con un borrador. Permitir pide el PIN o el código de 6 dígitos. El código de recupero no sirve. Cinco fallos bloquean un minuto.
- Nonno no puede cerrar otras apps ni impedir la instalación. El interruptor de orígenes desconocidos lo toca el familiar; Nonno solo abre el ajuste de Chrome, Facebook o Archivos si esa app está instalada.
- «Espacio del teléfono» usa `StatFs` y abre el almacenamiento del sistema. No hay limpiador de memoria.
- El texto del aviso es un borrador. Conviene que lo revise un abogado antes de publicar (punto 8).
- Revisado en el emulador Pixel API 34: espacio real (4,5 GB libres de 5,8 GB), lista con Chrome marcado «pide el PIN», Calendar encendido aparece en el inicio y se abre, y al apagarlo sale. Play no está en esa imagen: el aviso lo dice y no abre nada.

### 7. Ventana «espero una entrega» — hecho (2026-12-03)

- Botón grande en el inicio: 1, 2 o 4 horas, o Hoy (hasta la medianoche del teléfono). La llamada sigue sonando. El puntaje baja 2, salvo señales graves. El aviso verde dice la hora en que termina y que un repartidor nunca pide claves.
- En Opciones el familiar elige: cualquiera puede abrirla, solo con PIN, o apagada. Apagada también rechaza el enlace. Terminarla antes pide el PIN. Si no hay PIN, termina sola.
- El teléfono del familiar arma un enlace `nonno://delivery` firmado con el secreto del QR (duración y vencimiento). Una firma mala, vencida o más larga que las horas elegidas no cambia nada. El familiar pulsa Enviar. WhatsApp puede no volver tocable un enlace `nonno://`; eso no se probó en un chat real.
- Diez minutos antes avisa. Si el teléfono se reinicia, la alarma se vuelve a programar. Sin permiso de notificaciones, el botón del inicio sigue mostrando la hora.
- Revisado en el emulador Pixel API 34: 1 hora mostró «Delivery until 5:00 PM», el PIN la cerró, un enlace firmado la abrió hasta las 5:01 PM y un enlace malo no la reemplazó.

### 8. Textos de la ficha de Play — hecho (2026-12-03)

Borradores en `store-listing/en-US/listing.md`, `store-listing/es-419/listing.md` y `store-listing/pt-BR/listing.md`. Eslogan: «Nonno says no.» / «Nonno dice que no.» / «O Nonno diz não.» La descripción breve cabe en 80 caracteres y la completa en 4000. Dicen que las llamadas suenan, que una app nueva queda fuera del inicio, que no hay servidor y que Nonno no lee Facebook ni los mensajes. No es asesoría legal. El consentimiento de la app y la pantalla educativa conviene que los revise un abogado antes de publicar. Falta el dueño de la cuenta de Play y la revisión del nombre frente a ButApps.

### 9. Push, alertas de dependencias, SECURITY.md y PRIVACY.md

El repo ya está en `github.com/cocuylabs/nonno-launcher` (público, organización `cocuylabs`). El primer push ya se hizo. **No hagas push** hasta que JC lo pida para ese push. No reescribir commits publicados. Después: alertas de dependencias, y más adelante `SECURITY.md` y `PRIVACY.md` (aún no existen).

### 10. Opcional: bajar `targetSdk` de 37 a 36

Play solo exige 36 hasta ~agosto de 2027. El esqueleto apunta a 37 (`compileSdk` 37.2). Bajarlo puede evitar sorpresas de comportamiento en APIs nuevas si no se están usando. Decídelo con JC; no es urgente.

## Preguntas abiertas para JC (no las resuelvas tú en silencio)

- ¿Revisamos el posible conflicto de nombre con ButApps («Nonno Launcher Tablet DEMO») antes de publicar?
- El repo ya está en `cocuylabs` (decidido el 2026-12-03). Cada push sigue necesitando el okay de JC.
- PIN: propuesta local ya implementada (punto 2). JC puede pedir otro modo de recupero.
- Layout de una columna: lo revisó el agente en el emulador el 2026-12-03 (ver el punto 1).
- ¿Canal principal de avisos y SOS: WhatsApp, SMS o ambos? (Chile vs EE. UU.)
- ¿La cuenta de Play y la marca van a nombre de Cocuy Labs o de JC?

## Cómo trabajar aquí

- Solo dev: se puede commitear en `main`. Conventional commits + `-s` (DCO).
- Tests sobre lógica delicada (puntaje de llamadas, emparejamiento/QR, aprobación, PIN).
- Lint y el compilador van con warnings as errors; `./gradlew testPlayDebugUnitTest` y `./gradlew lintPlayDebug`.
- No agregues permiso de Internet, analítica, `AccessibilityService`, `READ_CALL_LOG` ni `SEND_SMS` en el MVP.

## Añadido el 2026-12-03

- **Modo de pantalla de inicio Simple / Clásico** — hecho (2026-12-03). Básico por defecto: dos botones por fila. Clásico: íconos reales de las apps, más grandes que en un teléfono normal, con el nombre debajo. SOS, la entrega, el espacio y Ayuda quedan abajo, con texto. El familiar lo cambia en Opciones, detrás del PIN. Mismas apps, mismos avisos y el mismo PIN.
- El repo ya está en `cocuylabs`: el punto 9 (crear repo y push) solo requiere el okay de JC para cada push.

- **Sin gestos al contestar llamadas** (ver `DECISIONS.md`): revisar que todo lo de Nonno (PIN, aviso de llamada) funcione solo con toques. La pantalla de llamada entrante es del sistema; cambiarla exige `ROLE_DIALER` (fase 2). Pendiente que JC decida si se adelanta. No implementar `ROLE_DIALER` sin su okay.

- **Modo oscuro según el sistema** (ver `DECISIONS.md`): `Theme.kt` ya usa `isSystemInDarkTheme()` con `darkColorScheme`. Revisado el 2026-12-15 en emulador Android 16: es y pt al 200 % y en al 100 %, en inicio Básico y Clásico, Ayuda, PIN, código de recuperación, Ajustes y sus 7 páginas, Familia, Necesito ayuda, entrega, espacio y el aviso de llamada. Todos los pares de color del tema oscuro pasan AA (la mayoría AAA). Arreglado: el borde de los botones con contorno (Volver, teclado del PIN, botones secundarios) usaba el `outlineVariant` de Material, por debajo de 2:1 en los dos temas; ahora usa el contorno de la paleta. Arreglado: la pista al elegir el PIN decía que abre Ayuda; ahora dice Ajustes. Sin revisar: la pantalla de app nueva (necesita instalar una app; usa los mismos componentes). El ícono de Ayuda en el Clásico queda tenue a propósito (tono tranquilo, igual en claro).

- **Pantalla de Opciones del familiar** — hecha (2026-12-03). Detrás del PIN, en este orden: Inicio, Llamadas, Ventana de entrega, Familiar, Apps que pueden instalar cosas, Apps desconocidas, Permisos y Aplicaciones por defecto. Lo que se prende y se apaga es un interruptor (nombre a la izquierda, interruptor a la derecha), no un botón con «sí» o «no» adentro. Tema, modo de inicio y entrega siguen siendo una sola opción entre varias, con la línea «Ahora:». Nonno como inicio, el filtro de llamadas, avisos, lugar y contactos se prenden desde aquí; apagarlos abre el ajuste del teléfono, porque la app no puede quitarse el permiso sola. El filtro de llamadas aparece una sola vez. La app de teléfono muestra el nombre y abre los ajustes; no se pide `ROLE_DIALER`. Las instalaciones desconocidas muestran el estado y abren el ajuste: Nonno no lo cambia solo. La foto del inicio es un interruptor; si ya hay foto, «Elegir una foto» la cambia. Textos en en/es/pt-BR, solo toques.

- **Volver fijo** — hecho (2026-12-03). En cada pantalla que ya tenía salida, Volver queda arriba y no se va al desplazar. El inicio no tiene Volver. Donde la única salida es Cerrar, ese botón se queda.

- **Respaldo sin backend** (ver `DECISIONS.md`, propuesto): exportar/importar archivo de configuración cifrado sin el hash del PIN; excluir `nonno_pin.xml` de Auto Backup (`backup_rules` / `data_extraction_rules`). **Decidido: v1.1.** No implementar para el 1.0.

- **Foto de fondo** (ver `DECISIONS.md`): foto fija hecha. Rotación en v1.1, no implementar.

- **Lista de apps permitidas** (ver `DECISIONS.md`): hecha en el punto 6. Interruptor en Opciones, nuevas apagadas, marca «pide el PIN» en Play, Facebook, navegador, Archivos y Ajustes.

- **Inicio básico en dos columnas con logo** (pedido de JC, 2026-12-03): cada fila lleva dos botones, con el ícono de la app o una marca de Nonno, y el texto se parte en líneas enteras. El reloj sigue a lo ancho. La cuadrícula vieja cortaba palabras; esta no usa guiones.

- **Foto de fondo fija** — hecha (2026-12-03). En Opciones, el interruptor «Foto del inicio» abre el selector de Android, sin permiso de almacenamiento. Nonno guarda una copia JPEG reducida (lado largo de 1080) en su carpeta privada. El reloj y los botones siguen sobre color sólido; la foto solo se ve en los huecos. Sin foto, el inicio queda como ahora. Apagar el interruptor la borra; si ya hay foto, «Elegir una foto» la cambia. La rotación sigue en v1.1.

- **Mosaicos del modo Básico configurables** — hecho (2026-12-03). En Opciones, «Botones del inicio»: se arrastra la fila para cambiar el orden. El inicio del padre no se arrastra. Teléfono no se puede ocultar. Ayuda sigue abajo, fuera de la lista. SOS, la entrega y el espacio del teléfono tampoco se mueven. El hijo agrega las apps que los padres usan (Facebook y las demás) y quedan en Básico y en Clásico. No hay máximo: la propuesta de 6 a 8 sigue pendiente de JC. Los contactos favoritos como botones siguen pendientes. Nonno lee contactos solo para no silenciar a alguien guardado.

- **App instalada por accidente** — hecho (2026-12-03). No entra al inicio. En Opciones, «Apps nuevas»: Permitir la pone en los dos modos, o Quitar abre el desinstalador del teléfono. Nonno no puede cerrarla si otra cosa la abre. El aviso se lo dice al familiar.

- **Tamaño del texto** — hecho (2026-12-04). En Opciones: normal, grande, más grande o el más grande. Cambia íconos, menús y el resto de las pantallas, encima del tamaño del teléfono. Cada pantalla del clásico elige cuántas columnas (4, 3, 2 o 1; por defecto 4) y lleva las filas que quepan. No hay una tercera fila: Ayuda, SOS, la entrega y el espacio son botones del inicio, en una pantalla o fijos. Cualquiera se puede apagar, también Teléfono y Ayuda. Si Ayuda no está, queda un botón para abrirla. En Opciones se elige la forma con un dibujo. Esa forma es el máximo: si el texto grande no deja el nombre entero, se muestran menos columnas.
- **Pantallas del clásico, apps fijas y bloqueo del arrastre** — hecho (2026-12-03). En el inicio clásico se arrastra un ícono para moverlo. Al borde cambia de pantalla y, pasada la última, crea otra (hasta 5). La zona fija, en Opciones, puede ser una fila de 4, dos filas de 2, dos filas de 4 o una fila de 2. Una pantalla vacía desaparece. Mantener pulsada una parte vacía agrega o quita la pantalla actual. El bloqueo en Opciones nace apagado. El modo Básico no se arrastra.

- **Revisar redacción** — hecho (2026-12-03). El `README` y la ficha ya no dicen que Nonno protege o que le dice no a las estafas. El eslogan «Nonno says no.» se queda. La descripción breve dice que tú decides qué entra y que Nonno avisa. En la lista de apps, el interruptor oculta y «Quitar esta app» abre el desinstalador de Android. Teléfono, Mensajes, Cámara y Fotos no tienen ese botón.

- **Rechazar un número** que el familiar marque sigue pendiente de JC (`DECISIONS.md`). Hoy solo se silencia. No usar `setRejectCall` hasta que lo decida.

- **Salvaguardas de baneo y duración** — hecho (2026-12-03). Detrás del PIN: el número completo, 7, 30 (elegido), 90 días o para siempre, y un botón para quitar. La llamada queda en perdidas. Un contacto, un número de «Siempre suenan», una emergencia (911, 112, 988, 999) o un permiso de contactos negado sigue sonando. Sin ese permiso no se puede guardar un silencio. El registro local guarda número, fecha y nivel, como máximo 100. No se usa `setRejectCall`.

- **Corrección a distancia sin backend** (ver `DECISIONS.md`): el paquete de cambios firmado queda para v1.1. No implementar aún.

- **Riesgo de llamadas con el familiar lejos** (ver `DECISIONS.md`): el puntaje es 100 % local. Instalar con silenciar apagado. Resumen semanal por mensaje prellenado: propuesto para v1.1, no implementar aún.

- **Reglas críticas** (`CRITICAL.md`): leerlas antes de cada función y recorrerlas antes de cada versión. El enlace desde `CLAUDE.md` ya está (confirmado por JC en `DECISIONS.md`).

- **Gestos del modo Clásico** (ver `DECISIONS.md`, 2026-12-04): JC decidió el 2026-12-04 que los gestos extra y el buscador quedan para después del 1.0. En el 1.0 solo está deslizar entre pantallas, el arrastre y la pulsación larga. Las tres condiciones del PM siguen valiendo para cuando se hagan.

## Revisión del PM, 2026-12-04: ¿estamos al nivel de un launcher típico?

Conclusión: en lo esencial (inicio con varias pantallas, arrastrar, apps fijas, fondo propio, reloj en el Básico, alta y baja de apps automática, tema claro/oscuro) sí. Faltan cosas que un launcher normal tiene y que sí valen la pena:

1. **Reloj y fecha en el Clásico.** El Básico los muestra; en `ClassicHome.kt` no encontré nada. Es lo más básico de cualquier launcher. Propuesto para 1.0, grande y legible.
2. **Buscador entre las apps permitidas** (opcional, apagado por defecto; solo apps permitidas). Propuesto para 1.0 si Cursor tiene tiempo, si no 1.1.
3. **Accesos directos al mantener pulsado un ícono** (`LauncherApps` shortcuts, p. ej. «llamar a mamá» en Teléfono): v1.1. Choca con la pulsación larga que hoy sirve para arrastrar, así que hay que diseñarlo.
4. **Widgets:** v1.1 como pronto; el familiar los elegiría detrás del PIN. Riesgo: un widget de terceros puede abrir cosas sin pasar por el PIN.
5. **Carpetas:** no. Las pantallas y las apps fijas cumplen ese papel para esta audiencia.
6. **Insignias de no leídos, doble toque para apagar la pantalla:** no se hacen (ver `DECISIONS.md`).

Otras cosas que revisé en lo que Cursor lleva sin commit (14 archivos, `ClassicHome.kt` reescrito casi entero, 522 líneas):
- Las cuadrículas de apps fijas (`FixedLayout`) no están decididas; ver `DECISIONS.md`.
- Cuando se pida un gesto nuevo, comprobar que no se dispare solo dentro del arrastre (la pulsación larga y el arrastre usan el mismo gesto en `ClassicHome.kt`).
- Antes de commitear: correr `HomeTilesTest`, recorrer el Clásico con TalkBack y con fuente al 200 %, y probar el bloqueo de íconos encendido (regla 12 de `CRITICAL.md`).
- El commit incluye mis cambios en `docs/` y `CLAUDE.md`; conviene dividirlo en `feat:` y `docs:`.

- **Revisión del PM, tamaño del texto** (2026-12-04): Cursor lo agregó (ver `DECISIONS.md`). Antes de commitear, poner un tope al producto del tamaño del teléfono por el de Nonno y recorrer PIN, Ayuda, SOS y ambos inicios con el máximo, en pantalla chica.
- **Estado de lo pedido hoy:** los gestos del Clásico y el reloj/fecha en el Clásico todavía no están en el código (`ClassicHome.kt` solo tiene pantallas deslizables, arrastre y pulsación larga).

## Revisión del PM del 1.0, 2026-12-04

Compilación, tests, lint y los APK release `play` y `foss` pasan en `436ec9c`. Pero «1.0 listo» todavía no se puede decir. Falta, en este orden:

1. **Regla 4:** JC decidió dejar Teléfono y Ayuda removibles, sin aviso extra ni acceso fijo a emergencias. Ver `DECISIONS.md`.
2. **Tope del tamaño de texto:** hecho, y recorrido en pantalla chica (ver «Recorrido en emulador»).
3. **Reloj y fecha en el Clásico:** hecho. El buscador y los gestos extra quedan para después del 1.0.
4. **Probar en un teléfono real** (el de los papás o uno equivalente): rol de llamadas, aviso, silenciar, cuarentena, ventana de entrega, enlace `nonno://delivery` por WhatsApp, TalkBack y modo oscuro.
5. **`PRIVACY.md` y `SECURITY.md`** (sin política de privacidad no se publica en Play), capturas de la ficha y revisar el aviso legal.
6. **Decisiones de JC:** ButApps y marca, Play a nombre de Cocuy Labs o de JC, WhatsApp o SMS, y el primer push de estos commits.
7. **Dirección de UX/UI con tokens:** el tono actual ya está en el código. Las ideas concretas de JC siguen pendientes. Ver «Tokens y Opciones, 2026-12-04».

## Para Cursor, decidido por JC el 2026-12-04

1. **Tope de 2× al texto:** hecho. `cappedFontScale` limita el tamaño del teléfono por el nivel de Nonno a 2×. El test está en `FontScaleTest`.
2. **Reloj y fecha en el Clásico** (1.0): hecho. Arriba, el mismo `HomeClock` del Básico. El día y la fecha van en líneas separadas.
3. **Teléfono y Ayuda:** no se cambió; siguen pudiendo quitarse (ver `DECISIONS.md`).
4. **Gestos extra y buscador:** no se implementaron. En el 1.0 solo hay deslizar entre pantallas, arrastre y pulsación larga.
5. **Tokens y Opciones:** hecho en código (ver «Tokens y Opciones, 2026-12-04»). Los borradores `PRIVACY.md` y `SECURITY.md` están en el repo; el correo de contacto sigue como «JC to confirm». Falta probar en un teléfono real.

## Recorrido en emulador, 2026-12-04

Pixel API 34, ventana 720×1280 a 320 dpi (pantalla chica), fuente del sistema al 200 % y texto de Nonno en el más grande (el tope lo deja en 2×), tema oscuro, bloqueo de íconos encendido. Luego se devolvió el emulador a 1080×2400, fuente 100 %, tema claro, texto normal y bloqueo apagado. No se borraron los datos.

- **Clásico:** el reloj y la fecha se leen enteros, en dos líneas para el día y la fecha. Con foto de fondo el reloj queda sobre color sólido, en oscuro y en claro. Los íconos y el botón de Ayuda (cuando Ayuda no está en la grilla) se ven enteros al desplazar. En ese recorrido el nombre todavía se cortaba con puntos suspensivos; el arreglo está en la nota de la grilla, más abajo. Un arrastre no movió íconos ni abrió el menú de pantallas.
- **Básico:** mismas condiciones. Los mosaicos se ven enteros al desplazar. En ese recorrido «Messages» se partía a mitad de palabra; el arreglo está en la nota de la grilla. El botón no queda cortado.
- **PIN:** Continuar queda abajo. Los números, Borrar y «I forgot my PIN» se ven enteros al desplazar el teclado. El PIN del emulador abrió Ayuda.
- **Ayuda y SOS:** Volver queda arriba. Los botones se ven enteros. En SOS, «Write the help message» y en Ayuda «Use Nonno as home» quedan en una línea con puntos suspensivos.
- **TalkBack:** se encendió sobre el clásico con el bloqueo activo. El inicio anuncia «Screen 1 of 1» y «Fixed». No se recorrió cada control con los gestos de TalkBack, ni con el bloqueo apagado, así que no se activaron las acciones de agregar, quitar o fijar.
- **No se probó:** una llamada real de emergencia (el test `safeguardsRing` comprueba que 911 sigue sonando con un silencio y con el aviso rojo), un teléfono físico, el enlace de entrega en WhatsApp, ni el tema oscuro en todas las pantallas fuera de inicio, PIN, Ayuda y SOS.

- **Tokens y Opciones:** hechos. El detalle y lo que se pudo probar está en «Tokens y Opciones, 2026-12-04». Las ideas visuales concretas de JC siguen pendientes; se aplicó el tono actual.

## Grilla con texto grande, 2026-12-04

Hecho. La elección del familiar sigue guardada y es el máximo. Si el nombre no cabe entero, el inicio muestra menos columnas (4, 3, 2 o 1) y el resto se desplaza. El nombre usa hasta dos líneas, sin partir una palabra y sin «…». El ícono no baja de 48 dp. El Básico pasa de dos botones por fila a uno cuando el texto no cabe. La fila de arriba se cortaba porque el paginador centraba la página y la altura mínima de la fila se comía el ícono; ahora la página se alinea arriba y, si no entra, se desplaza.

Recorrido en el emulador (Pixel API 34, 720×1280 a 320 dpi, unos 360 dp de ancho), inicio Clásico y Básico, fuente del sistema al 100 %, 150 % y 200 %, texto de Nonno normal y el más grande, en en, es y pt-BR. Al 200 % el tope deja igual el texto normal y el más grande. En las 36 capturas los nombres se leen enteros («Family», «I need help», «I expect a delivery», «Necesito ayuda», «Espero una entrega», «Preciso de ajuda», «Espaço do telefone», «Mensagens», «Teléfono») y no aparece «…». Con texto grande hay menos columnas y lo que no entra en la pantalla se ve al desplazar, con el ícono. El cálculo de columnas, con «Phone», «Messages», «Fotografias» y «Configurações», está en `GridColumnsTest`. Después se devolvió el emulador a 1080×2400, fuente 100 %, tema claro, texto normal y el inicio clásico de antes. No se borraron los datos.

## Tokens y Opciones, 2026-12-04

Hecho en código. El tope de 2× ya estaba (`cappedFontScale`, `FontScaleTest`) y el tema lo usa. El reloj del Clásico ya estaba (`HomeClock`, día y fecha en líneas separadas). Se agregaron los tokens de espaciado, radio, elevación, tipo y superficie, los componentes comunes, y Opciones en seis secciones. Una abierta a la vez. El borrador en español para JC y un abogado está en `docs/TEXTOS-REVISION.md`. No se tocó el correo «JC to confirm» de `PRIVACY.md` ni de `SECURITY.md`.

En una pantalla chica el muelle del Clásico reservaba solo 56 dp y cortaba el nombre. Si hay apps fijas y la pantalla mide menos de 720 dp de alto, el inicio se desplaza para que el nombre entre entero. En una pantalla más alta el muelle sigue abajo.

Recorrido en el emulador Pixel API 34, 720×1280 a 320 dpi:

- **Clásico, 100 % y 200 %, claro y oscuro, en:** el reloj y la fecha se leen; a 200 % la fecha va en dos líneas y los nombres quedan enteros en una columna («I need help», «I expect a delivery»). En oscuro el reloj es crema sobre navy. Lo que no entra se ve al desplazar, con el ícono.
- **Básico, 100 % y 200 %, claro, en:** a 100 % hay dos botones por fila; la última fila empieza abajo y se ve entera al desplazar. A 200 % hay un botón por fila, con el nombre entero.
- **es a 200 %, Clásico:** «Familia», «Necesito ayuda», «Espero una entrega», «Espacio del teléfono» y «Ayuda» se leen enteros.
- **pt-BR a 100 %, Básico, después de desplazar:** «Mensagens», «Telefone», «Fotos», «Família», «Preciso de ajuda», «Espero uma entrega», «Espaço do telefone» y «Ajuda» se leen enteros.
- **PIN a 100 % y a 200 % en es:** las teclas miden 72 dp. El PIN del emulador abre Ayuda. El aviso del PIN se ve. A 200 % hay que desplazar para llegar al teclado.
- **Ayuda y SOS a 100 %:** Volver queda arriba. SOS muestra el aviso de ubicación y el botón de escribir el mensaje. No se recorrió Ayuda ni SOS en pt-BR ni en oscuro.
- **Opciones a 100 % en y a 200 % en es:** seis secciones con resumen, cerradas al entrar. Se abrió «Home and look» y se vio la nota con «Example:». A 200 % el resumen ocupa varias líneas porque no cabe en una; no parte palabras. No se abrió una sección con un permiso faltando, así que no se vio la marca «hay que mirarla» en un resumen cerrado.
- **TalkBack:** se encendió sobre Opciones. El encabezado es un botón. El volcado de la pantalla no trae el texto «expandido/contraído», y el registro de TalkBack no mostró la frase. El código pone `stateDescription`. No se hizo el recorrido de gestos.

Después se devolvió el emulador a 1080×2400, densidad 420, fuente 100 %, tema claro, idioma de la app sin forzar, TalkBack apagado y las preferencias de antes. No se borraron los datos.

**No se probó:** teléfono físico, llamada real, contraste medido con una herramienta (los colores de superficie están elegidos para AA, sin un medidor), Opciones en oscuro y en pt-BR, ni cada sección abierta en los tres idiomas.

## Revisión del PM de la entrega de Cursor, 2026-12-04

Detalle en `DECISIONS.md` («Revisión del PM: entrega de Cursor»). Resumen:

**Cumplido (verificado en código y en build):** grilla del Clásico y Básico sin partir palabras (`GridColumns.kt`); tope 2× (`FontScale.kt`); reloj y fecha en el Clásico; tokens y superficies; componentes reutilizables; Opciones con 6 secciones colapsables, ejemplos y 7 avisos en en/es/pt-BR; `PRIVACY.md` y `SECURITY.md` (borradores); commits separados `feat:`/`docs:`. Build, 93 tests y lint en verde; APK release play y foss sin firmar.

**Pendiente concreto:**

1. Probar en un teléfono físico, 100/150/200 %, es/pt-BR/en, con «Photos», «Mensajes», «Fotografias», «Configurações» y nombres largos de apps; guardar capturas en el repo (hoy no hay). Si algún nombre de una palabra no cabe en una columna a 200 %, hoy se recorta (`GridColumns.kt`, `visibleColumns` devuelve 1): decidir si se reduce la letra o se acepta.
2. Añadir «Photos» y «Mensajes» a `GridColumnsTest.kt`.
3. Decidir si el «…» de `HomeTilesScreen.kt` (~líneas 305, 327, 347, 387) y de `NonnoScreen.kt:118` queda (son pantallas del familiar).
4. Revisar con JC y un abogado `notice_delivery` («nunca pide claves»), `notice_calls` es («los números de siempre suenan»), `example_silence` («queda en perdidas») y `notice_general`.
5. Correo de contacto en `PRIVACY.md` y `SECURITY.md` (hoy «JC to confirm»).
6. Opciones en oscuro y en pt-BR, cada sección abierta, y TalkBack con gestos (Cursor no lo hizo).
7. Actualizar cabeceras: `NEXT.md` «Estado actual» (dice `ca281cf`), `PLAN.md` línea ~410 y ~521 (PRIVACY/SECURITY ya existen como borrador) y §13.
8. Commit de la línea del PM en `docs/PLAN.md` (sin commitear) y de esta entrada, cuando JC lo diga. No hay push.

## Revisión del PM: design system, 2026-12-06

Detalle en `DECISIONS.md` («Observado (Cursor)» y «Revisión del PM: design system»). Nada de esto está commiteado (HEAD sigue en `0b3edf7`).

**Cumplido:** build verde con `--rerun-tasks` (99 tests, lint sin avisos, APK release play y foss); tokens y 7 superficies; componentes; sin `Ellipsis` en el editor de botones (`HomeTilesScreen.kt`); manifiesto sin INTERNET ni permisos prohibidos; strings en 3 idiomas completos; llamadas nunca rechazadas; Phone y Help removibles con nota informativa; tope 2× y grilla sin cambios.

**Pendiente concreto:**

1. Sustituir los valores sueltos por tokens o `Measure`: `NonnoComponents.kt:433,702,707,740,846`, `NonnoScreen.kt:105,107`, `OptionsScreen.kt:1084-1095`, `ClassicHome.kt:376`, `HomeScreen.kt:82,448,706,816`, `HomeTilesScreen.kt:326-327`.
2. `NonnoScreen.kt:~129`: la etiqueta de botón usa `Ellipsis`. Decidir (JC): dejarla a 1 línea o permitir 2 líneas a 200 %.
3. Probar en emulador o teléfono el cambio de `MainActivity`/manifiesto (Atrás en el inicio, recientes, elegir app de inicio, forzar cierre) y añadir una prueba si se puede. CRITICAL 3.
4. Corregir `sos_no_helper_body` (en/es/pt-BR) para el caso «Teléfono fuera del inicio».
5. Resolver el copy de `TEXTOS-REVISION.md`: `notice_delivery`, `notice_calls` es, `example_silence`, `ban_summary`, `call_warning_green`. Con JC y un abogado.
6. Decidir con JC: `quietHomeRows`, `deliveryConfirm`, banner de entrega abierta, verde de Teléfono, «Ejemplo:» frente a «Por ejemplo,», ~~y dónde va `Nonno Launcher Design System/`~~ _(decidido el 2026-12-07: `design/system/`, commit `d9f9b65`)_.
7. Recorrer con 200 % y en oscuro las pantallas S- nuevas (Opciones, PIN, Entrega, Espacio, SOS) y guardar capturas; hoy no hay.
8. Cuando JC lo diga: commits separados `feat:`/`docs:` (la carpeta del kit aparte). Sigue sin haber push.
9. Actualizar cabeceras desfasadas: `NEXT.md` «Estado actual» (dice `ca281cf`), `PLAN.md` ~410 y ~521 (PRIVACY/SECURITY existen), `PLAN.md` §13, y `CLAUDE.md` «Where things are» (no menciona `docs/UX-RECOMPOSITION.md` ni el kit).

## Ronda 2026-12-07 (PM)

Detalle en `DECISIONS.md` («Observado (Cursor): commit `c1efbde`» y «Revisión del PM: ronda 2026-12-07»).

**Resuelto:** commit `c1efbde` con todo lo anterior (sin push); línea de «Pantalla del clásico» corregida; tests de grilla con «Messages», «Phone» y «Photos» a 363 dp; 110 tests en verde; APK release play y foss se generan.

**Pendiente (el build completo falla en lint):**

1. **Lint, 3 errores:** `ClassicHome.kt:102` (`modifier` debe ser el primer parámetro opcional) y el plural `classic_page_columns` sin `many` en `values-es/strings.xml:269` y `values-pt-rBR/strings.xml:269`. CI corre lint: hoy `c1efbde` fallaría.
2. `GridColumns.kt`: `LABEL_EM` 0,51 queda bajo el 0,53 medido de «Messages»; el comentario es incorrecto. Probar en teléfono con nombres largos y 100/150/200 %; añadir «Mensajes» y «Fotografias» a 363 dp.
3. `HomeTiles.releaseExtraPins` / `FamilySettings.noteClassicPlaces`: confirmar que girar el teléfono o cambiar el texto no quita íconos de la fila fija.
4. `MainActivity.kt`, `AndroidManifest.xml`, `NonnoNavHost.kt`: probar `finishAndRemoveTask`, `clearTaskOnLaunch`, `excludeFromRecents` y el Atrás tragado (CRITICAL 3).
5. `sos_no_helper_body` (3 idiomas, `SosScreen.kt:43`): ya no decir «usa Teléfono» si Teléfono está quitado.
6. ~~Kit `Nonno Launcher Design System/` (con `uploads/` y PDF) está commiteado en un repo público: JC decide antes de cualquier push.~~ _(resuelto el 2026-12-07 en `d9f9b65`: el kit vive en `design/system/` y `uploads/` se borró; eran copias)_
7. `NonnoType` 10 roles frente a 6; dp sueltos (`NonnoComponents.kt:433,702,707,740,850`, `NonnoScreen.kt:105,107`, `HomeTilesScreen.kt:312-313`, `HomeScreen.kt:82,456,714,824`, `OptionsScreen.kt:1074-1130`).
8. `NonnoScreen.kt:129` `Ellipsis`; `NonnoComponents.kt:533` y `HomeScreen.kt:463` con 1 línea sin `Ellipsis`.
9. Copy de `TEXTOS-REVISION.md` sin resolver (entrega, llamadas es, silenciar, `ban_summary`, `call_warning_green`).
10. `CLAUDE.md` tiene cambios sin commitear (reescritura de Cursor): JC decide si los commitea.
11. Decisiones de JC aún abiertas: `quietHomeRows`, `deliveryConfirm`, banner de entrega, verde de Teléfono, «Ejemplo:» vs «Por ejemplo,».
12. Cabeceras desfasadas: `NEXT.md` «Estado actual» (dice `ca281cf`), `PLAN.md` ~410 y ~521 (PRIVACY/SECURITY ya existen), `PLAN.md` §13.

## Estado actual, 2026-12-07 (HEAD `de005ac`)

Para alinear a JC y al PM. Detalle de esta ronda en `DECISIONS.md` («Observado (Cursor): arreglo de lint…» y «Revisión del PM: estado tras arreglo de lint»).

**Repo:** `c1efbde` (recomposición), `d7477e8` (`CLAUDE.md`) y `de005ac` (huecos de seguridad y lint). Sin push. Sin commitear: solo estas notas en `DECISIONS.md` y `NEXT.md`.

**Build de hoy:** verde. 118 tests, lint playDebug sin avisos, APK release play y foss sin firmar. Log `/tmp/nonno_check5.log`.

### Hecho en código para el 1.0

- Inicio Básico (dos botones por fila; banner ámbar si la entrega está abierta) y Clásico (páginas, zona fija, arrastre con bloqueo, columnas que elige el familiar, reloj y fecha).
- Tope de texto 2×; grilla que no parte palabras (con el riesgo de `LABEL_EM` 0,51).
- Teléfono y Ayuda se pueden quitar, con nota informativa, sin confirmación extra.
- Filtro de llamadas: nunca rechaza; silenciar solo con opt-in; falla abierta si algo se cae; no avisa a contactos, «siempre suenan» ni emergencias.
- PIN con hash y código de recuperación; 5 fallos y espera creciente hasta 30 minutos (también en el recupero).
- Emparejamiento presencial, Familia, SOS y mensajes (el envío lo hace la persona).
- Cuarentena de apps nuevas, lista permitida, aviso al abrir Play y similares, espacio del teléfono.
- Ventana de entrega (un toque la abre; un enlace solo la alarga).
- Opciones en 6 secciones, tokens, superficies y componentes; strings en en, es y pt-BR; sabores `play` y `foss`.
- Borradores: `PRIVACY.md`, `SECURITY.md`, `docs/TEXTOS-REVISION.md`, ficha en `store-listing/` (en-US, es-419, pt-BR). Kit de diseño en `design/system/`.

### Falta para cerrar el 1.0 y para publicar en Play

1. Probar en teléfono (papás: Google Phone y Samsung Phone, llamada oculta; 3 marcas más; 100/150/200 %; oscuro; pt-BR). Guardar capturas. Hoy no hay pruebas físicas de esta ronda.
2. Probar el comportamiento del launcher: `finishAndRemoveTask`, `clearTaskOnLaunch`, `excludeFromRecents`, Atrás en el inicio (CRITICAL 3).
3. Probar `LABEL_EM` 0,51 con nombres largos; `releaseExtraPins` al girar o cambiar el texto.
4. Corregir `sos_no_helper_body` (no decir «usa Teléfono» si está quitado).
5. Revisión legal del copy (`TEXTOS-REVISION.md`, avisos, consentimiento, pantalla educativa).
6. Correo de contacto en `PRIVACY.md` y `SECURITY.md` (hoy «JC to confirm»). `PLAN.md` ~410 y ~521 aún dicen que no existen: ya hay borrador.
7. Capturas de la ficha de Play (hay textos en `store-listing/`, no vi capturas nuevas en el repo).
8. Marca: TMview, TSDR, INAPI; conflicto con ButApps; titular de la cuenta (Cocuy Labs o JC).
9. Comisión del 15 %, datos fiscales de Chile, precios para un neto de US$2; IVA en una compra de prueba.
10. Decidir: kit en la raíz (con PDF y captura) antes de cualquier push; `quietHomeRows` y `deliveryConfirm`; banner de entrega; verde de Teléfono; «Ejemplo:» vs «Por ejemplo,»; botón a 1 línea con «…».
11. Cabeceras desfasadas: esta sección reemplaza el «Estado actual» de 2026-12-03; `PLAN.md` §13 sigue en «3 de diciembre».
12. Okay de JC para commitear estas notas y, cuando lo pida, para el push.

**Fuera del 1.0 (ya decidido):** gestos extra y buscador, rotación de fotos, respaldo sin backend, `ROLE_DIALER` y números ocultos, backend.

## Estado actual, 2026-12-07 10:35 (HEAD `5de1303`) — PM

Reemplaza el resumen de las 09:30 («HEAD `de005ac`»). Detalle en `DECISIONS.md` («Observado (Claude)» y «Revisión del PM: publicación y cambios»). Claude Code editó este archivo antes; no toqué lo suyo.

**Publicado:** GitHub (`cocuylabs/nonno-launcher`, público, GPL-3.0) está en `c1efbde`, subido a las 09:00:31. CI de ese push **en rojo** (lint, arreglado en local). Sin tags ni releases. **Local, sin push:** 11 commits (`d7477e8`, `de005ac`, `d9f9b65`, `1810cd5`, `9d8ec0e`, `833d7c0`, `d02622c`, `39b76e7`, `441b91c`, `4cecf64`, `5de1303`). Play: precios guardados; app en borrador; sin AAB ni keystore en el repo.

**Build de las 10:30:** verde. 128 tests, lint playDebug sin avisos, APK release play y foss sin firmar (`/tmp/nonno_check6.log`). Árbol limpio.

**Resuelto en esta tanda:** kit en `design/system/`; recupero del PIN con su propio contador; ventana de aprobación acotada (~21 min); país por SIM; marca final y wordmark; precios de Play; imágenes de ficha y fastlane.

**Abierto (hecho en el repo / falta):**

1. **Push:** JC decide si sube los 11 commits (arregla el CI rojo).
2. **Pruebas físicas:** teléfonos de los papás, 3 marcas más, 100/150/200 %, oscuro, pt-BR; recientes y Atrás (`MainActivity.kt:22`, `AndroidManifest.xml:74-75`, `NonnoNavHost.kt`); recupero del PIN con bloqueo.
3. `sos_no_helper_body` (`values*/strings.xml:385`): quitar «usa Teléfono».
4. Copy legal: `TEXTOS-REVISION.md` (entrega, llamadas es, silenciar, `ban_summary`, `call_warning_green`, `pair_number_hint`).
5. `GridColumns.kt:21`: `LABEL_EM` 0,51 y su comentario.
6. Valores sueltos (27 `N.dp`), `NonnoScreen.kt:129` `Ellipsis`, `NonnoType` 9 roles.
7. `PRIVACY.md:50` y `SECURITY.md:12`: correos.
8. Capturas de ficha: iguales en los 3 idiomas, en español, con fecha del 4 de diciembre (`fastlane/metadata/android/*/images/phoneScreenshots/`); rehacer por idioma.
9. Play Console: perfil de pagos, inscripción al 15 %, licencia de prueba; subir el primer build interno (necesita keystore y firma).
10. Marca: ButApps, TMview, TSDR, INAPI; titular de la cuenta (Cocuy Labs, según Play Console).
11. `PLAN.md:410`, `:493`, `:513`, §13: desfasados (PRIVACY/SECURITY, «3 de diciembre»). El PM no los reescribe.
12. `UxFlags.quietHomeRows` y `deliveryConfirm`, banner de entrega, verde de Teléfono, «Ejemplo:» vs «Por ejemplo,».
13. Historial público de `c1efbde` con `uploads/` y PDF: sin datos sensibles; solo borrar si JC lo pide (reescribe historia).

## Estado actual, 2026-12-08 08:30 (HEAD `d504f80`) — PM

- **GitHub:** `origin/main` = `c5d5cd6`; local va 1 commit adelante (solo docs). CI en verde. `v0.1.0` solo local. Sin tags ni releases en GitHub.
- **Play:** 0.1.0 (`versionCode 1`) enviada a revisión de producción el 7 dic, publicación automática. Prueba interna activa. Origen: `DECISIONS.md` (no verificado en Play Console).
- **Build (08:17):** `BUILD SUCCESSFUL`; lint sin problemas; 131 pruebas sin fallas (`testPlayDebugUnitTest` salió de caché).
- **Árbol sin commitear:** `HomeScreen.kt` (reloj en una línea) y `Type.kt` (`displayLarge` 96 sp) de otra sesión; no están en el AAB.
- **Resuelto:** SOS sin «usa Teléfono»; contactos de PRIVACY/SECURITY; CI en rojo; política de privacidad publicada; PLAN §10.
- **Abierto:** prueba de recientes/`finishAndRemoveTask` (documentar el resultado); `TEXTOS-REVISION.md` con abogado; capturas por idioma (`fastlane/metadata/android/*/images/`); `README.md:15` y `PLAN.md` §13 desfasados; ButApps/TMview/TSDR/INAPI; tramo del 15 %; probar en los teléfonos de los papás; arrastre del clásico con el dedo; historial con `uploads/`.
- **JC decide:** pausar o no la publicación automática; push de `d504f80` y `v0.1.0`; qué hacer con los cambios sin commitear; `UxFlags`.

## Estado actual, 2026-12-08 20:45 (HEAD `6e9aad3`) — PM

- **GitHub:** `origin/main` = `HEAD` = `6e9aad3`; `v0.1.0` subida. CI: el último push (`6e9aad3`) seguía en curso a las 20:43; los anteriores, verdes o cancelados por un push posterior.
- **Play:** 0.1.0 en revisión desde el 7 dic, publicación automática. Sin novedades en los docs; no verificado en Play Console. 0.2.0 (código 2) lista en el repo; JC arma, firma y sube el AAB.
- **Build (20:40, sin caché):** `BUILD SUCCESSFUL`; lint sin problemas; 156 pruebas sin fallas.
- **Hecho hoy (Claude):** avisos de control remoto, apps con acceso especial, lista de protección, estado del teléfono, SMS con `+`, reloj en una línea, `UxFlags` encendidos, opciones del clásico.
- **Abierto:** recientes/`finishAndRemoveTask` (documentar prueba); `TEXTOS-REVISION.md` con abogado; capturas por idioma; `PLAN.md` §13 desfasado; ButApps y marca; tramo del 15 %; pruebas en los teléfonos de los papás (filtro de llamadas, entrega en dos pasos, arrastre del clásico); `uploads/` en el historial.
- **JC decide:** qué hacer si Google aprueba 0.1.0 antes del abogado y la marca; cuándo subir 0.2.0; capturas por idioma; reescribir el historial.

## Pendientes de JC, 2026-12-08 (Claude)

Lo que solo JC puede hacer. El resto de lo de hoy está hecho y subido.

1. ~~**Comisión del 15 %**~~ — hecho el 2026-12-13. Grupo de cuentas «Cocuy Labs SpA» (Cocuy Labs, principal, y j4; el grupo propio de j4 se borró para unirlo) inscrito en el programa del 15 %. JC autorizó a Claude a aceptar las condiciones.
2. ~~**0.2.0**~~ — en prueba interna desde el 2026-12-13 (AAB firmado desde `cd1641c`, notas en 3 idiomas), subido desde Play Console: la cuenta de servicio no tiene permiso para publicar versiones («The caller does not have permission»). Enviada a revisión de producción el 2026-12-14 (decisión de JC, antes de la prueba en teléfono real; ver `DECISIONS.md`).
3. ~~**Capturas nuevas**~~ — enviadas a revisión el 2026-12-15 desde Play Console (5 por idioma, con la descripción completa de 0.3.0: «Necesito ayuda» llama con un toque). Se comparó el inicio con 0.3.0 en emulador; las otras 4 pantallas no cambiaron desde la captura. Declaración de IA: sin etiquetar (JC). Antes: subirlas con `fastlane supply` (solo imágenes; ver `design/brand/README.md`) **cuando 0.2.0 llegue a producción**: muestran el aviso de control remoto, que 0.1.0 no tiene. Son 5 por idioma.
4. ~~**Abogado**~~ — descartado el 2026-12-14: JC no tiene abogado. Ver `DECISIONS.md`.
5. **Prueba en los teléfonos de los papás:** TalkBack, tema oscuro, un SMS real a Chile, AnyDesk instalado de verdad desde Play.

## Estado actual, 2026-12-09 07:35 (HEAD `a63fd0c`) — PM

- **GitHub:** `origin/main` = `HEAD` = `a63fd0c`; `v0.1.0` subida; CI verde en los 3 últimos. Sin push desde las 20:58 del 8 dic.
- **Sin commitear (Claude, en curso):** pantalla de lanzamiento con wordmark y placas de la foto al 85 % (decisión de JC del 9 dic). No está en GitHub ni en ningún AAB.
- **Play:** 0.1.0 en revisión, 0.2.0 sin AAB. Los docs no traen novedades; Play Console no verificado.
- **Build (07:32, sin caché, árbol con esos cambios):** `BUILD SUCCESSFUL`; lint sin problemas; 156 pruebas, 0 fallas.
- **Pantalla de bloqueo:** nada nuevo la toca.
- **Resuelto:** capturas por idioma en el repo (5 por idioma).
- **Abierto:** subir capturas con `fastlane supply`; recientes/`finishAndRemoveTask`; `TEXTOS-REVISION.md` y registro de «Nonno» con abogado; `PLAN.md` §13; `uploads/` en el historial; tramo del 15 %; AAB 0.2.0; pruebas en los teléfonos de los papás; legibilidad con foto al 85 %.
- **JC decide:** cuándo commitear lo de la pantalla de lanzamiento y las placas; cuándo subir 0.2.0 y las capturas.
6. ~~**0.2.1**~~ — el enlace a las condiciones de uso en Ayuda salió con 0.3.0.

## 0.3.0 (2026-12-14)

- Hecho: `versionCode` 3, `versionName` 0.3.0; política de privacidad 0.3.0 desplegada en cocuylabs.xyz (en, es, pt) y en `PRIVACY.md`: permiso Llamadas y lugar en el estado del teléfono.
- 0.2.0 ya estaba publicada en producción el 2026-12-14. 0.3.0 (código 3) enviada a revisión de producción el mismo día (JC: «update the submission»), lanzamiento completo, publicación automática al aprobarse. AAB firmado desde `6147903`, subido desde Play Console.
- 0.3.0 publicada en producción el 2026-12-14 (aviso de Play Console).
- Avisos de Play sobre la pantalla de borde a borde (revisado el 2026-12-15): las llamadas que marca (`Window.setStatusBarColor`, `setNavigationBarColor`, `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES`) están dentro de `androidx.activity` (`EdgeToEdgeApi26/29/35`, sacado del mapping de R8), o sea, dentro del mismo `enableEdgeToEdge()` que Play pide usar, y solo corren en Android 14 o anterior. Las 4 actividades ya lo llaman antes de `super.onCreate`. En emulador Android 16 con 3 botones, claro y oscuro, el inicio y Ayuda no quedan debajo de las barras y los botones de navegación se leen. `activity` 1.13.0 es la última estable. No hay cambio que hacer; volver a mirarlo cuando salga una versión estable nueva de `androidx.activity`.
- Falta: probar en un teléfono real la ubicación en el estado del teléfono (el emulador no tenía posición).

## Estado actual, 2026-12-16 12:25 (HEAD `c186cee`) — PM

- **GitHub:** `HEAD` = `origin/main` = `c186cee`; 23 commits nuevos desde `a63fd0c`, todos subidos. CI verde (2 cancelados por el push siguiente). Solo `v0.1.0` como etiqueta. Árbol limpio. Dos PR de Dependabot abiertos (#1, #2).
- **Play (según docs, no verificado en Play Console):** 0.1.0 publicada el 14 dic; 0.2.0 en producción el 14 dic; 0.3.0 (código 3) publicada el 14 dic; capturas nuevas y descripción enviadas a revisión el 15 dic. Tramo del 15 % hecho el 13 dic.
- **Build (12:20, sin caché):** `BUILD SUCCESSFUL in 1m 30s`; lint sin problemas; 158 pruebas, 0 fallas; ambos APK.
- **Hecho desde el 9 dic:** splash y placas commiteados; términos de uso; Ayuda sin PIN y «llamar primero» (`CALL_PHONE`); Ajustes en páginas; contraste de bordes; arreglo de la cola de apps nuevas.
- **Abierto:** recientes/`finishAndRemoveTask` sin constancia; `TEXTOS-REVISION.md` (sin abogado por decisión de JC); `LABEL_EM` 0,51; `PLAN.md` §13; `uploads/` en el historial; pruebas en los teléfonos de los papás y ubicación en el estado; legibilidad de la placa al 85 %; revisar Dependabot.
- **Próximo (JC, 15 dic):** rechazar números, luego contactos favoritos, luego app de teléfono propia.
