# Plan 004 — El estado del teléfono en el inicio

**Estado: POR HACER.** Va segundo, después del plan 001 (`docs/ROADMAP.md`). Junta las ideas 1 (en silencio), 11 (sin señal) y 12 (batería baja) del 2026-12-24.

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

## Abierto

- El umbral de batería (propuesta: 15 %).
- Si «sin datos ni Wi-Fi» (WhatsApp no funciona) entra como cuarto aviso. Pide `ACCESS_NETWORK_STATE`, un permiso normal que no da acceso a Internet. Propuesta: sí, con la prioridad más baja de los cuatro.
