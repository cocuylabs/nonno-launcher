# Plan 004 — El estado del teléfono en el inicio

**Estado: LISTO PARA PUBLICAR** como 0.8.0 (`versionCode` 8), 2026-12-24. Falta lo de JC (ver «Resultado»). Va segundo, después del plan 001 (`docs/ROADMAP.md`). Junta las ideas 1 (en silencio), 11 (sin señal) y 12 (batería baja) del 2026-12-24.

## Por qué

«No me funciona el teléfono» casi siempre es una de tres cosas: quedó en silencio o en No molestar, está en modo avión o sin señal, o se apagó por la batería. La persona no lo nota y pierde llamadas, incluida la del familiar. Nonno puede verlo y decirlo en el inicio, con el botón que lo arregla.

Pasa `SCOPE.md` por la regla 2 (una llamada perdida es un riesgo real) y la 1.

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | Entra, con una UI integrada y fácil de configurar | JC, 2026-12-24 |
| D2 | **Los tres van en la misma banda del inicio**, una a la vez, por prioridad: sin señal o modo avión → en silencio → batería baja (`docs/INTEGRATION.md` §1) | Propuesta del plan |
| D3 | Nacen **encendidos**: avisan de un problema (`INTEGRATION.md`, valores por defecto) | Propuesta del plan |

## Cómo se integra

- **Inicio:** la banda ancha que hoy usa la entrega abierta, en el Básico y en el Clásico. Texto y marca de aviso, nunca solo color. Ejemplos: «Tu teléfono está en silencio. No vas a escuchar las llamadas.» + «Activar el sonido»; «Estás en modo avión. No entran llamadas.» + «Quitar el modo avión»; «Queda poca batería. Conecta el cargador.» (sin botón).
- **Ajustes → Este teléfono:** una fila «Avisos del teléfono en el inicio» con tres interruptores (silencio, señal, batería), todos encendidos. El resumen de la página dice cuál está avisando ahora.
- **Para revisar:** si un aviso lleva más de un día, aparece también ahí para el familiar.
- **Mensaje de estado** (Familia → enviar el estado): suma la batería y el sonido.

## Cómo está hoy

- `home/BasicHomeLayout.kt` y `HomeScreen.kt`: la entrega abierta sale de la grilla y ocupa la banda ancha (`placeBasicHome`). No hay otra banda.
- `family/PhoneStatus.kt`: el estado lleva versión, Android, si Nonno es el inicio, el filtro de llamadas, las notificaciones, el espacio libre y las apps con acceso especial. No lleva batería ni sonido.
- `family/DeviceStatus.kt`: lecturas que fallan por separado y dan la respuesta segura (regla 6).

## Pasos

1. **Lecturas** en un `PhoneHealth` puro y probado, con lecturas que fallan solas:
   - Silencio: `AudioManager.ringerMode`, el volumen del timbre y el filtro de interrupciones de `NotificationManager` (No molestar). Escucha `RINGER_MODE_CHANGED_ACTION` y `ACTION_INTERRUPTION_FILTER_CHANGED`.
   - Modo avión: `Settings.Global.AIRPLANE_MODE_ON` y `ACTION_AIRPLANE_MODE_CHANGED`. Sin señal: verificar qué lectura no pide un permiso peligroso (`TelephonyManager.signalStrength` en Android 9+; `ServiceState` pide `READ_PHONE_STATE`). Si ninguna sirve sin permiso, solo modo avión.
   - Batería: el broadcast pegajoso `ACTION_BATTERY_CHANGED`, sin permiso. Umbral propuesto: 15 %, y nada si está cargando.
2. **La banda del inicio:** usa `HomeBanner` y sus `BannerSlot` del plan 018 (prioridades 1, 2 y 4). Una sola a la vez.
3. **Arreglar:** «Activar el sonido» sube el volumen del timbre si Android lo deja; si hay No molestar o no se puede, abre los ajustes de sonido (`Settings.Panel.ACTION_VOLUME` en Android 10+, o `ACTION_SOUND_SETTINGS`). «Quitar el modo avión» abre `ACTION_AIRPLANE_MODE_SETTINGS`. Nonno no cambia el modo avión ni No molestar por su cuenta.
4. **Ajustes** y **Para revisar** como arriba.
5. **Estado del teléfono:** batería y sonido en `PhoneStatus`, con sus textos.
6. **Diseño en el kit** antes del código (`INTEGRATION.md` §3): la banda en Básico y Clásico, con y sin foto, claro y oscuro.
7. **Textos** en en, es y pt-BR, con la [voz](../docs/VOICE.md).
8. **Pruebas** de `PhoneHealth` (cada lectura que falla, la prioridad entre los tres y la entrega).

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 6 | Una lectura que falla deja el inicio en blanco o con un aviso falso | Cada lectura falla sola y entonces no avisa |
| 11 | Decir «sin señal» cuando hay señal | Solo se avisa lo que Android confirma |
| 12 | El aviso tapa los botones al 200 % | La banda es una fila ancha, el resto de la grilla sigue igual |
| 15 | Tres avisos apilados | Uno a la vez, por prioridad |

## Verificación

- Pruebas, lint y los release de los dos sabores.
- En emulador: silencio, vibración, No molestar, modo avión, batería al 10 % sin cargar (`adb shell dumpsys battery`), y la entrega abierta a la vez que un aviso.
- Lista de `INTEGRATION.md` §4.
- Con los papás de JC (`ROADMAP.md`): ¿entienden el aviso y lo arreglan solos?

## Resultado (0.8.0, 2026-12-24)

**Hecho:**
- `home/PhoneHealth.kt`: `PhoneReading` (cada lectura falla sola y queda en «no se sabe», que nunca avisa), `PhoneHealth.problems` (pura y probada) y `rememberPhoneReading`, que vuelve a leer con el timbre, el volumen, No molestar, el modo avión, la batería y el cargador.
- La banda del inicio (`HomeBanner`, con `BannerSlot` 1, 2 y 4) en el Básico, arriba de la grilla, y en el Clásico, bajo el reloj (ahí también la entrega abierta). Una sola a la vez; un problema le gana a la entrega. `HomeBanner` suma el botón que arregla, y una banda sin arreglo (la batería) no es un botón.
- Arreglar: «Activar el sonido» vuelve a poner el timbre si Android lo deja; si no, abre el panel de volumen. «Quitar el modo avión» y «No molestar» abren sus ajustes: Nonno no los cambia solo.
- Ajustes → Este teléfono: tres interruptores en el catálogo, encendidos, con «Así se ve» (la banda real).
- El estado que se manda al familiar suma la batería y el sonido.
- Kit: el estado «En silencio» del inicio Básico.
- Pruebas: `PhoneHealthTest` y el mensaje de estado. 196 pruebas, 44 capturas.

**Decidido al hacerlo (JC confirma al final):**
- **«Sin señal» es solo el modo avión.** Medir la señal sin permiso no es confiable en todos los teléfonos, y decir «sin señal» con señal rompería la regla 11. La fila lo dice: «Nonno ve el modo avión. No mide la señal.»
- **El umbral de batería es 15 %, sin cargar** (la propuesta del Abierto).
- **«Sin datos ni Wi-Fi» no entra:** pide `ACCESS_NETWORK_STATE`, un permiso que el plan no tiene aprobado. Queda como pregunta.

**No hecho:** «Para revisar» cuando un aviso lleva más de un día (necesita guardar desde cuándo; va en una versión siguiente).

**Comprobado en emulador:** modo avión, batería al 9 % sin cargar y No molestar muestran su banda, y se van al arreglarse; el modo avión le gana a la batería. El timbre en silencio no se pudo poner desde la consola del emulador: probado solo con las pruebas.

**Las 15 reglas:** 1, 4 y 5 sin cambios (los avisos no tocan las llamadas); 2 (los ajustes que abre tienen su Volver del sistema); 6 (una lectura que falla no avisa; prueba); 10 (sin permisos nuevos); 11 (solo lo que Android confirma); 12 (la banda es una fila ancha, palabras y marca, no solo color; capturas al 200 %); 14 (tres idiomas); 15 (una banda, la de `HomeBanner`). 3, 7, 8, 9 y 13: no los toca (los interruptores van detrás del PIN y nacen encendidos para quien actualiza).

**Le toca a JC:**
1. Decidir si entra «Sin datos ni Wi-Fi» (permiso `ACCESS_NETWORK_STATE`).
2. Probar en los teléfonos de tus papás: poner el teléfono en silencio y ver si lo arreglan solos con «Activar el sonido».
3. El AAB de 0.8.0 y las notas de `changelogs/8.txt`.

## Abierto

- El umbral de batería (propuesta: 15 %).
- Si «sin datos ni Wi-Fi» (WhatsApp no funciona) entra como cuarto aviso. Pide `ACCESS_NETWORK_STATE`, un permiso normal que no da acceso a Internet. Propuesta: sí, con la prioridad más baja de los cuatro.

## Respuestas de JC (2026-12-25)

- **Entra el aviso «sin internet»** (`ACCESS_NETWORK_STATE`), con la prioridad más baja de los avisos del teléfono, encendido y con su interruptor. El modo avión le gana: sin modo avión y sin datos ni Wi-Fi, sale este.
- **Hecho en 0.23.0 (2026-12-27):** el aviso, su interruptor, `PhoneHealthTest`; va debajo de la entrega y de «Estoy bien» (ver `DECISIONS.md`).
- **Texto propuesto, para revisar** (JC lo encontró «muy para mamá latina» con WhatsApp; el foco es EE. UU.): «No hay internet ahora. Las llamadas y los mensajes de texto siguen funcionando.» + «Ver el Wi-Fi», que abre el panel de internet de Android. Va a `TEXTOS-REVISION.md`.
