# Qué sigue — Nonno Launcher

Brief para retomar hoy en Cursor o Claude. Antes de escribir código, lee también [`DECISIONS.md`](DECISIONS.md) y [`PLAN.md`](PLAN.md). No contradigas esas decisiones (sobre todo: nunca rechazar una llamada por defecto, sin backend en el MVP, sin `AccessibilityService` ni SMS/call-log en el MVP).

Trabajo en `/Users/jcmujica/Code/jc/nonno-launcher`, rama `main`, commits con Conventional Commits y `git commit -s`. **No hagas push** hasta que JC elija si el repo de GitHub va a su cuenta personal o a la org `cocuylabs`.

## Estado actual del esqueleto (commit `a13dd3e` y docs de este export)

Ya está y compila (tests unitarios, lint, APK debug y release con R8 para `play` y `foss`):

- Módulo único `:app`, Kotlin + Jetpack Compose (Material 3), Navigation 3, ViewModel + StateFlow, `AppContainer` (DI manual). Sin permiso de Internet.
- Pantalla de inicio en **una columna a lo ancho**: reloj + mosaicos Teléfono, Mensajes, Cámara, Fotos y Familia. Familia muestra un diálogo de «próximamente». El botón Ayuda pide un PIN y abre una pantalla con un botón para poner Nonno como inicio, más la nota de que Nonno no bloquea llamadas.
- `CallScreeningService` declarado; `CallRiskScorer` puro con tests; el servicio **siempre permite** la llamada (nunca rechaza ni silencia) y solo registra el nivel de riesgo, no el número.
- Sabores `play` y `foss`, CI en GitHub Actions, strings en `values/` (inglés), `values-es/` y `values-pt-rBR/`.
- Tipografía Atkinson Hyperlegible Next y la paleta de marca. El ícono es un escudo placeholder.
- **PIN:** lo elige quien abre Ayuda por primera vez y se guarda solo como hash en el teléfono. Ya no existe el placeholder `0000`.

El `CallRiskScorer` actual es más simple que la tabla de puntaje de `PLAN.md` (aún no hay libphonenumber, historial de repeticiones, ventana de entrega ni lista de sospechosos). Al implementar el filtro de verdad, sigue el plan, no tomes el stub como diseño final. El código de país por defecto es `1` (EE. UU.), coherente con los papás de JC.

Una versión anterior de la cuadrícula en dos columnas cortaba las palabras a la mitad; se pasó a una columna. Esa corrección **compila, pero no se volvió a abrir en el emulador**.

## Orden de trabajo sugerido

### 1. Revisar el layout de una columna en un emulador — hecho (2026-12-03)

Revisado en el emulador Pixel 9 (API 36) con `assemblePlayDebug`, en inglés, español y portugués, a escala de fuente 100 % y 200 %, y también en una ventana más baja (1080×1920). El reloj y los mosaicos se leen enteros; los botones siguen por encima de 56 dp. A 200 % la fecha en una sola línea dejaba el número del día solo. Quedó en dos líneas: día de la semana y fecha. En la ventana baja con fuente grande hay que desplazar para ver Familia y Ayuda; el desplazamiento muestra las palabras completas.

### 2. Reemplazar el PIN placeholder `0000` — hecho (2026-12-03)

Propuesta local, sin servidor. JC puede cambiarla:

- Quien abre Ayuda por primera vez elige un PIN de 4 dígitos y lo escribe otra vez. El texto pide hacerlo con el familiar. No hay PIN por defecto: `0000` no abre nada.
- Solo se guarda un hash PBKDF2-HMAC-SHA256 con sal (120.000 iteraciones), en preferencias privadas. El PIN no queda en claro ni sale del teléfono.
- Tras confirmar, se muestra una sola vez un código de 8 dígitos. No se guarda nada hasta pulsar «Ya lo anoté». «Olvidé mi PIN» pide ese código y deja elegir otro, con un código nuevo.
- Si se pierden el PIN y el código, la única salida es borrar el almacenamiento de Nonno en los ajustes de Android. No hay un botón en la pantalla del PIN que lo borre.
- Cambiar el PIN está en Ayuda, que ya pidió el PIN.
- Probado en el emulador Pixel API 34: alta, PIN que no coincide, `0000` rechazado y el PIN elegido abre Ayuda. A escala de fuente 200 % el botón Continuar queda fijo abajo.

`PlaceholderPinVerifier` ya no está en el código.

### 3. Ícono adaptativo de verdad

El logo elegido por ahora es la wordmark con **escudo en la segunda n**. Los bocetos raster están en `design/` (ver `design/README.md`). Redibujar en vector y generar el ícono adaptativo (foreground / background / monochrome) a tamaños reales, sobre todo 48 dp. No gastes un ciclo largo en esto: JC dijo que el escudo basta por ahora y que una «n» cursiva con forma de escudo puede explorarse más adelante.

Si `design/` estuviera vacío, los originales quedaron en la box del bot en `/workspace/launcher-name/logos/`.

### 4. Pedir el rol de filtro de llamadas y construir la UI de aviso

- Pedir `ROLE_CALL_SCREENING` (hoy el servicio está en el manifiesto, pero la app no solicita el rol).
- Implementar el puntaje de `PLAN.md` §6 (niveles verde / amarillo / naranja / rojo) y la notificación de alta prioridad: «no des claves ni códigos», botones «Es un repartidor» / «No lo conozco».
- Reponer los strings de riesgo de llamada que se quitaron para que lint pasara (warnings as errors); agrégalos en `values/`, `values-es/` y `values-pt-rBR/` y úsalos.
- Seguir sin `setRejectCall`. Sin `setSilenceCall` hasta que exista el opt-in del familiar (eso puede ir en v1.1 o detrás de un flag apagado).
- No afirmar que se cubren números ocultos: no llegan al servicio.

### 5. Emparejamiento presencial con el familiar

QR en persona, secreto compartido, consentimiento en el teléfono del adulto mayor. Aprobación por PIN o por un código que genera la misma app en «modo familiar». Avisos y SOS con WhatsApp (`wa.me`) o SMS (`ACTION_SENDTO`) prellenados; la persona pulsa Enviar. Sin servidor y sin `SEND_SMS` / `RECEIVE_SMS`.

El mosaico Familia deja de ser un placeholder cuando este flujo exista.

### 6. Cuarentena de instalaciones y scareware

- Al instalarse una app nueva (`LauncherApps.Callback` + `InstallSourceInfo`), no mostrarla en el inicio, decir de dónde vino, pedir aprobación y ofrecer desinstalar.
- Poner Play Store y Facebook (también navegador, Archivos y Ajustes) detrás del PIN.
- Pantalla educativa al abrirlos desde el launcher: si un anuncio dice que el teléfono se va a llenar en minutos, es una estafa.
- Pantalla honesta de almacenamiento (espacio real, p. ej. `StatFs`, y un enlace a Ajustes). Nada de «limpiador de RAM».
- Guía para que el familiar apague «instalar apps desconocidas» en Chrome, Facebook y Archivos.

### 7. Ventana «espero una entrega»

Botón grande en el inicio: 1, 2 o 4 horas. Baja el puntaje; no hace falta para que la llamada suene. El familiar puede activarla a distancia con un enlace firmado con el secreto del QR (descartar firmas inválidas o vencidas). Aviso 10 minutos antes de que termine. El texto sigue recordando que un repartidor nunca pide claves.

### 8. Textos de la ficha de Play

Borradores en `store-listing/en-US/`, `store-listing/es-419/` y `store-listing/pt-BR/` (hoy solo tienen `.gitkeep`). Eslogan y tono según `PLAN.md`. No es asesoría legal; el texto de consentimiento y el de la pantalla educativa conviene que los revise un abogado antes de publicar.

### 9. Crear el repo en GitHub y hacer push

Solo cuando JC elija cuenta personal u org `cocuylabs`. El repo local ya tiene historial en `main`; no reescribir commits publicados. Tras el primer push: alertas de dependencias, y más adelante `SECURITY.md` y `PRIVACY.md` (aún no existen).

### 10. Opcional: bajar `targetSdk` de 37 a 36

Play solo exige 36 hasta ~agosto de 2027. El esqueleto apunta a 37 (`compileSdk` 37.2). Bajarlo puede evitar sorpresas de comportamiento en APIs nuevas si no se están usando. Decídelo con JC; no es urgente.

## Preguntas abiertas para JC (no las resuelvas tú en silencio)

- ¿Revisamos el posible conflicto de nombre con ButApps («Nonno Launcher Tablet DEMO») antes de publicar?
- ¿GitHub personal o `cocuylabs`?
- PIN: propuesta local ya implementada (punto 2). JC puede pedir otro modo de recupero.
- Layout de una columna: lo revisó el agente en el emulador el 2026-12-03 (ver el punto 1).
- ¿Canal principal de avisos y SOS: WhatsApp, SMS o ambos? (Chile vs EE. UU.)
- ¿La cuenta de Play y la marca van a nombre de Cocuy Labs o de JC?

## Cómo trabajar aquí

- Solo dev: se puede commitear en `main`. Conventional commits + `-s` (DCO).
- Tests sobre lógica delicada (puntaje de llamadas, emparejamiento/QR, aprobación, PIN).
- Lint y el compilador van con warnings as errors; `./gradlew testPlayDebugUnitTest` y `./gradlew lintPlayDebug`.
- No agregues permiso de Internet, analítica, `AccessibilityService`, `READ_CALL_LOG` ni `SEND_SMS` en el MVP.
