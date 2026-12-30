# Plan 013 — Listas que viajan con la app: números de estafa y apps de cuidado

**Estado: EN CURSO.** Las copias de WhatsApp, LISTO PARA PUBLICAR como 0.27.0. La lista de números espera: JC prefirió no bajar todavía los datos de la FTC (2026-12-28).

## Por qué

Hay números y apps que ya se sabe que son de estafa. Sin servidor, Nonno puede traer esa lista dentro de la app y actualizarla con cada versión de Play: el aviso de llamada sube de nivel, y una app nueva de la lista se marca al entrar en cuarentena.

Pasa `SCOPE.md` por la regla 2.

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | Entra, con una UI integrada y fácil de configurar | JC, 2026-12-24 |
| D2 | **Un número de la lista nunca se rechaza ni se silencia solo:** sube el nivel del aviso (regla 5) | Regla 5 |
| D3 | **Solo fuentes cuya licencia lo permita**, citadas en `third_party/` y en `docs/` | Propuesta del plan |
| D4 | Las listas se actualizan **con la app**, nunca por internet | `SCOPE.md` |

## Cómo se integra

- **Llamadas:** el aviso que ya existe, con una razón más: «Este número tiene reportes de estafa.» Ninguna pantalla nueva.
- **Apps nuevas:** la pantalla de app nueva que ya existe, con una nota de peligro si la app está en la lista («Esta app se usa en estafas»), igual que la de apps de control remoto.
- **Ajustes → Llamadas:** «Usar la lista de números con reportes» (encendido) y la fecha de la lista. **Apps:** la misma nota en la lista de apps permitidas.

## Cómo está hoy

- `callscreening/CallRiskScorer.kt`: puntaje puro y probado con señales locales.
- `apps/RemoteControlApps.kt`: ids verificados a mano el 2026-12-08, con nota en la pantalla de app nueva.

## Pasos

1. **Fuente de números:** revisar los datos públicos de reportes de llamadas de la FTC (Do Not Call) y su licencia. Un script en `scripts/` arma un archivo compacto (números normalizados en E.164) dentro de `res/raw`.
2. **Señal nueva** en `CallRiskScorer` («número con reportes»), con su peso y sus pruebas. Leerla no puede pasar de los 5 segundos del servicio: el archivo se carga una vez y se consulta en memoria (regla 5).
3. **Apps de cuidado:** falsos limpiadores, VPN dudosas, copias de WhatsApp, cada id verificado en Play como en `RemoteControlApps`, con la fecha.
4. **Textos** en en, es y pt-BR.
5. **`PUBLISHING.md`:** un paso para actualizar las listas antes de cada versión.
6. **Pruebas** del puntaje con un número de la lista, y del archivo corrupto o ausente (la lista se ignora, la llamada suena; regla 6).

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 5 | Una lista grande que demora el filtro | Carga única en memoria; si tarda, la señal se ignora |
| 6 | Un archivo corrupto | Se ignora la lista |
| 11 | Decir que un número es de estafa con certeza | «Tiene reportes», no «es estafa» |

## Verificación

- Pruebas, lint y los release de los dos sabores; el tamaño del APK antes y después.
- En emulador: llamada simulada desde un número de la lista; instalar una app de la lista de cuidado.
- Lista de `INTEGRATION.md` §4.

## Abierto

- **La fuente de números.** Si la de la FTC no sirve por licencia o por calidad, esta mitad del plan espera.

## Respuestas de JC (2026-12-25)

- **Números:** se bajan los reportes públicos de la FTC (Do Not Call) desde ftc.gov; JC dio el okay para descargarlos. Se revisa la licencia y la calidad antes de armar la lista.
- **Apps:** solo ids con fuente pública (FTC, Google, fabricantes de antivirus), cada uno con su fuente y fecha en `docs/`. El aviso dice «Apps como esta se usan en estafas», nunca «esta app es una estafa» (regla 11).

## Respuestas de JC (2026-12-28)

- **Los datos de la FTC no se bajan todavía.** Son CSV diarios en ftc.gov, sin cuenta ni clave, de 0,3 a 2,3 MB cada uno. La FTC dice que no verifica los reportes, no dice nada de números falsificados, y la página no nombra una licencia. La lista de números espera el okay de JC para la descarga.
- **Las apps, sin lista: se avisa de las copias de WhatsApp por el nombre.** No apareció una fuente pública firme con ids de paquete: Kaspersky (2021) nombra FMWhatsApp sin dar el id, la tabla de McAfee de falsos limpiadores no cargó, y esas apps cambian de id seguido. El centro de ayuda de WhatsApp (faq.whatsapp.com/1217634902127718, leído el 2026-12-28) nombra GB WhatsApp y FM WhatsApp como apps no oficiales que pueden traer malware y hacer que bloqueen la cuenta. Reemplaza el paso 3 (falsos limpiadores, VPN dudosas, copias de WhatsApp con ids verificados).

## Resultado (0.27.0, 2026-12-28)

**Hecho:**
- `apps/WhatsAppCopies.kt`: una app nueva cuyo nombre es WhatsApp, con un prefijo de hasta 3 letras o un sufijo conocido («GBWhatsApp», «FM WhatsApp», «WhatsApp Plus», «WhatsApp+», «WhatsApp Aero»), y que no es WhatsApp ni WhatsApp Business (`com.whatsapp`, `com.whatsapp.w4b`). Las apps que solo nombran WhatsApp («Status Saver for WhatsApp», stickers) no entran.
- `apps/AppWarning.kt`: un solo lugar decide la nota de peligro de una app nueva (control remoto primero, después copia de WhatsApp). La usan la notificación (`AppWatch`), la pantalla de app nueva y la lista de Ajustes → Apps.
- **Sin pantalla nueva ni fila nueva** (`INTEGRATION.md`): la nota sale donde ya salía la de control remoto, con «Quitar esta app» como botón principal. Mismos componentes; sin diseño nuevo en el kit.
- Textos en tres idiomas: «%1$s no es el WhatsApp de verdad» y «Apps como esta se usan en estafas. Pueden robar tus datos, y WhatsApp puede bloquear la cuenta. Si alguien te pidió instalarla, llama a tu familia.» Dice «apps como esta», nunca «es una estafa» (regla 11).
- `WhatsAppCopiesTest`.

**Comprobado en emulador:** una app vacía hecha en local, «GBWhatsApp» (`com.gbwhatsapp`): sale la notificación con la nota, y la pantalla de app nueva muestra la nota de peligro y «Quitar esta app».

**Las 15 reglas:** 1 y 4 (no toca llamadas ni emergencias); 6 (sin nombre, no hay nota; nada falla); 9 (permitirla sigue pidiendo el PIN o el código); 10 (nada sale del teléfono; sin lista que bajar); 11 («apps como esta», con la fuente de WhatsApp); 14 (tres idiomas).

**La lista de números (JC, 2026-12-29):** solo para teléfonos de EE. UU., sin internet, rearmada cada mes por la API de la FTC (decisión del 2026-12-29 en `DECISIONS.md`). Primera lista: 6.088 números (3 reportes o más, de 2 estados o más, del 2026-11-23 al 2026-12-22).

**Hecho en código (2026-12-29):**

- `res/raw/ftc_numbers.txt`: la lista, un número por línea y ordenada, con su fuente arriba. `ReportedNumbers` la carga una vez y busca por búsqueda binaria; un número de Norteamérica se lee igual con o sin «+1». Cualquier error es «no reportado».
- El filtro de llamadas marca `onSuspectList` solo en un teléfono de EE. UU. con el interruptor encendido. El aviso usa el puntaje completo (naranja como mínimo) y dice «Otras personas reportaron este número»; «Silenciar riesgo» decide con `CallRiskScorer.quietLevel`, el mismo puntaje sin la lista, así una llamada que es naranja solo por la lista suena.
- `REPORTED_NUMBERS` en el catálogo (Llamadas, encendido de fábrica, con «Así se ve»); Opciones lo dibuja solo si la región del teléfono es EE. UU.
- `scripts/ftc-numbers.py`, sin dependencias: `fetch` baja los días que faltan y guarda por día solo el número, sus reportes y los estados; `build` arma la lista de los últimos 30 días. Probado con una página real de la API y un caché de ejemplo.
- Pruebas: `ReportedNumbersTest` (la lectura de un número, la región, la lista y la forma del archivo que va en el APK) y `CallRiskScorerTest` (la lista avisa pero no decide un silencio).

**Sin GitHub (JC, 2026-12-29):** el script corre en el Mac de JC una vez al mes, antes de publicar (`PUBLISHING.md`). `fetch` retoma donde quedó. Un mes son unas 5.000 páginas. La respuesta dice que la clave tiene 20.000 consultas por hora, pero la API corta cerca de las 1.000 y después pide esperar hasta una hora; por eso el script va a una página cada 3,6 segundos y una corrida tarda unas 4 horas, de fondo (2026-12-29). El caché queda en `build/ftc-cache`, fuera del repo.

**La clave** quedó en `~/.config/nonno/ftc-api-key` (2026-12-29), fuera del repo.

**Falta:** la primera corrida del script; probar una llamada de un número de la lista en un teléfono con la región en EE. UU. (en el emulador ya avisó).

**Primera corrida por la API (2026-12-29):** 21 días pedidos, solo 10 con datos (del 8 al 21 de diciembre). La API va al menos una semana atrás de los CSV de la página (el 22 de diciembre ya tiene archivo en la página y ninguna fila en la API), y los fines de semana vienen en el día hábil siguiente. Con eso la lista daba 2.017 números; se queda la de 6.088, armada de los CSV. El script ya no guarda un día vacío (lo vuelve a pedir) y reintenta una conexión cortada. Para la corrida mensual: correrla unos días después de terminar el mes, o volver a armarla desde los CSV con el navegador, que traen más días y más nuevos.

**El camino mensual (JC, 2026-12-29): los CSV.** `scripts/ftc-browser.js` corre en la página de la FTC en Chrome y baja la lista armada; `scripts/ftc-numbers.py import` la revisa y la escribe en la app (probado: los mismos 6.088 números). La API queda de respaldo.

