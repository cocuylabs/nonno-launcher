# Publicar una versión de Nonno

Los pasos para sacar una versión a Google Play, en orden. Salen de cómo se publicaron 0.1.0 a 0.3.0 (`DECISIONS.md`, 2026-12-07 a 2026-12-14). Lo que solo JC puede hacer está marcado **(JC)**.

## 1. Antes del build

1. **Pasar las 15 reglas de [`CRITICAL.md`](CRITICAL.md)** sobre lo que cambió, y anotar el resultado en la entrada de la versión en `DECISIONS.md`.
2. **Revisar el manifiesto:** sin `INTERNET`. Cualquier permiso nuevo lleva su entrada en `DECISIONS.md` y, si Play lo pide, su declaración.
3. **Si cambió qué datos toca la app** (un permiso, algo que se guarda, algo que se envía): actualizar `PRIVACY.md` y las páginas de cocuylabs.xyz en los tres idiomas, y la sección «Seguridad de los datos» en Play Console **(JC)**.
4. **Textos:** los tres idiomas con las mismas llaves (regla 14), y la [voz](VOICE.md) respetada. Los textos nuevos de Ajustes van a [`TEXTOS-REVISION.md`](TEXTOS-REVISION.md).
5. **La lista de la FTC, una vez al mes, desde los CSV (JC, 2026-12-29):** en Chrome, abrir la página de datos de la FTC (`ftc.gov/DNCData`) y correr `scripts/ftc-browser.js` en la consola; baja `nonno-ftc-numbers-<día>.txt` (unos minutos). Después `python3 scripts/ftc-numbers.py import ~/Downloads/nonno-ftc-numbers-*.txt`, que lo revisa y escribe `app/src/main/res/raw/ftc_numbers.txt`. Revisar el diff (un salto grande en la cantidad se mira antes de seguir) y correr las pruebas: `ReportedNumbersTest` revisa la forma. **Respaldo:** la API (`fetch` y `build`, clave en `~/.config/nonno/ftc-api-key`), que va una semana atrás y tarda unas 4 horas. Si nada funciona, sale la lista anterior.

## 2. Versión y notas

1. Subir `versionCode` (+1) y `versionName` en `app/build.gradle.kts`.
2. Escribir las notas en `fastlane/metadata/android/{en-US,es-419,pt-BR}/changelogs/<versionCode>.txt`. Máximo 500 caracteres cada una. Le hablan al familiar y no prometen de más (regla 11).
3. Commit `chore: release X.Y.Z` (con `-s`).

## 3. Comprobar

```
./gradlew spotlessCheck
./gradlew testPlayDebugUnitTest testFossDebugUnitTest
./gradlew lintPlayDebug lintFossDebug
./gradlew assemblePlayRelease assembleFossRelease
```

Todo verde, igual que en CI. Probar el APK de release en un emulador: inicio, Ayuda, un PIN equivocado, una llamada entrante de prueba.

## 4. AAB firmado

1. `keystore.properties` apunta a la clave de subida en `~/.config/nonno/`, fuera del repo **(JC)**. Sin ese archivo el build sale sin firma.
2. `./gradlew bundlePlayRelease` → `app/build/outputs/bundle/playRelease/app-play-release.aab`.
3. Nunca commitear el AAB, la clave ni `keystore.properties`.

## 5. Play Console **(JC)**

La cuenta de servicio de fastlane no tiene permiso para publicar versiones («The caller does not have permission»), así que el AAB se sube a mano.

1. Producción → Crear versión → subir el AAB.
2. Notas: pegar los tres changelogs del paso 2.
3. Lanzamiento al 100 %, todos los países. La publicación es automática al aprobarse.
4. Enviar a revisión.

Cuando haya que probar antes de producción, el AAB va primero a la prueba interna («Nonno - prueba interna»; los papás de JC están en la lista) y después se promueve.

## 6. Capturas (solo si cambiaron las pantallas de la ficha)

Las capturas salen de pantallas reales en un emulador, armadas con `design/brand/store/compose.py` (ver `design/brand/README.md`). Se suben **cuando la versión que muestran ya está en producción**, solo imágenes:

```
fastlane supply --skip_upload_apk --skip_upload_aab --skip_upload_metadata --skip_upload_changelogs --package_name xyz.cocuylabs.nonno --json_key <clave.json>
```

## 7. Después

1. Etiqueta `vX.Y.Z` sobre el commit del AAB. El push de la etiqueta espera el okay de JC.
2. Entrada en `DECISIONS.md`: versión, commit, fecha de envío y de publicación, riesgos aceptados.
3. Reescribir [`STATUS.md`](STATUS.md) → Ahora.
4. Si la versión cierra una entrega del [`ROADMAP.md`](ROADMAP.md), marcar su plan como hecho en [`plans/README.md`](../plans/README.md).
