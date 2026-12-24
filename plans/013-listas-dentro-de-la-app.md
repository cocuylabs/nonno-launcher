# Plan 013 — Listas que viajan con la app: números de estafa y apps de cuidado

**Estado: BLOQUEADO, espera a JC** (2026-12-24). Las dos listas necesitan datos de afuera: bajar los reportes de la FTC (descargar archivos pide el permiso de JC, y el Abierto pide confirmar la fuente) y decidir qué apps se marcan «se usan en estafas» (cada id verificado en Play, una afirmación delicada por la regla 11). Sin las listas, la infraestructura sola no le da nada a la persona, así que no se publicó a medias. Va después del 012 (`docs/ROADMAP.md`). Junta las ideas 3 (números de estafa) y 10 (más apps de cuidado) del 2026-12-24.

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
