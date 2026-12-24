# Plan 017 — Respaldo de la configuración

**Estado: LISTO PARA PUBLICAR** como 0.21.0 (`versionCode` 21), 2026-12-24. Falta lo de JC (ver «Resultado»). Va al final de la lista (`docs/ROADMAP.md`). Es la idea 21 del 2026-12-24 (estaba en v1.1, `DECISIONS.md`, 2026-12-03).

## Por qué

Cuando la persona cambia de teléfono, o hay que borrar los datos de Nonno, se pierde todo: el inicio, las apps permitidas, los números, los favoritos, los recordatorios. Rehacerlo pide al familiar en persona. Un archivo de respaldo cifrado, que se guarda donde el familiar elija, lo resuelve sin servidor.

Pasa `SCOPE.md` por la regla 1.

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | Entra, con una UI integrada y fácil de configurar | JC, 2026-12-24 |
| D2 | **El archivo sale del teléfono solo si el familiar elige dónde guardarlo** (el selector de archivos de Android), y va cifrado (regla 10) | Propuesta del plan |
| D3 | **El PIN no va en el respaldo.** En el teléfono nuevo se elige otra vez | Propuesta del plan |

## Cómo se integra

- **Ajustes → Este teléfono → «Respaldo»:** «Guardar un respaldo» (elige dónde, muestra un código de 8 para abrirlo, en el mismo «papel» que el código de recuperación) y «Restaurar un respaldo» (elige el archivo, pide el código, muestra qué se va a cambiar y pide confirmación; regla 8).
- **Asistente (plan 005):** en un teléfono nuevo, el primer paso pregunta «¿Tienes un respaldo de Nonno?».

## Cómo está hoy

- `AndroidManifest.xml`: `allowBackup="false"`, con reglas de respaldo propias. Nada se respalda hoy.
- Cada store usa sus propias `SharedPreferences` privadas.

## Pasos

1. **Qué entra:** inicio y botones, apps permitidas, números silenciados y rechazados, «Siempre suena», favoritos, recordatorios, palabra secreta, ajustes. **No entra:** el PIN, el código de recuperación ni el secreto del emparejamiento (se empareja otra vez).
2. **Formato** con versión, para que un respaldo viejo se lea en una versión nueva (regla 13). Cifrado con una clave derivada del código de 8.
3. **Guardar y restaurar** con `ACTION_CREATE_DOCUMENT` y `ACTION_OPEN_DOCUMENT`, sin permisos nuevos.
4. **Pantallas** sobre `NonnoForm`, con `PaperCode` para el código.
5. **Diseño en el kit** antes del código.
6. **Textos** en en, es y pt-BR. `PRIVACY.md`: qué lleva el respaldo y que solo sale si el familiar lo guarda fuera.
7. **Pruebas:** guardar y restaurar, código equivocado, archivo corrupto o de otra versión.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 10 | Datos que salen del teléfono | D2: cifrado y solo donde el familiar elige |
| 6 y 13 | Un respaldo corrupto o viejo rompe Nonno | Se valida todo antes de aplicar; si falla, no cambia nada |
| 9 | Restaurar sin el familiar | Detrás del PIN y con el código del respaldo |

## Verificación

- Pruebas, lint y los release de los dos sabores.
- En emulador: guardar, borrar los datos, restaurar; restaurar en otro emulador.
- Lista de `INTEGRATION.md` §4.

## Resultado (0.21.0, 2026-12-24)

**Hecho:**
- `backup/BackupCodec.kt`, puro y probado (`BackupCodecTest`): un archivo con versión (regla 13), cifrado con AES-GCM y una clave PBKDF2-SHA256 (210 000 vueltas) derivada de un código de 8 símbolos Crockford. El encabezado va autenticado. Ida y vuelta exacta de todos los tipos; un código equivocado, un archivo roto, ajeno o de una versión más nueva se rechazan sin cambiar nada. El código acepta minúsculas, guiones y las letras que se confunden.
- `backup/Backup.kt`: **qué entra** (el inicio y los ajustes, favoritos, medicamentos, palabra secreta, «Estoy bien», la lista de protección, y de las apps solo las permitidas). **No entra:** el PIN, la recuperación, el emparejamiento (D3), la prueba gratis, ni lo que solo sirve en este teléfono (registro de llamadas, entrega, asistente, región). Restaurar escribe archivo por archivo con `commit` y reinicia Nonno para que cada store lea lo nuevo.
- Ajustes → Este teléfono → Respaldo: «Guardar un respaldo» (el selector de Android elige dónde; muestra el código en `PaperCode`) y «Restaurar un respaldo» (elige el archivo, pide el código, muestra qué va a reemplazar y pide confirmación; regla 8). Sin permisos nuevos. El cifrado corre fuera del hilo de la pantalla.
- `PRIVACY.md`: qué lleva y que solo sale si el familiar lo guarda fuera.

**No hecho:**
- La pregunta «¿Tienes un respaldo de Nonno?» en el asistente (plan 005).
- **No se probó en emulador** guardar y restaurar de punta a punta (está detrás del PIN y del selector de archivos del sistema). Solo el formato tiene pruebas.
- El diseño en el kit.

**Las 15 reglas:** 6 y 13 (todo se valida antes de aplicar; un respaldo de otra versión lo dice); 8 (muestra qué cambia y pide confirmación); 9 (detrás del PIN y con el código); 10 (D2: cifrado y solo donde el familiar elige); 14 (tres idiomas).

**Le toca a JC:**
1. Guardar, borrar los datos de Nonno y restaurar en un teléfono real; restaurar en otro teléfono.
2. El AAB de 0.21.0 y `changelogs/21.txt`; la página de privacidad en cocuylabs.xyz.

