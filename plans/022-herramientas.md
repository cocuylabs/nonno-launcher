# Plan 022 — Herramientas: lo puntual sale del núcleo

**Estado: LISTO PARA PUBLICAR** como 0.22.0 (`versionCode` 22), 2026-12-25. Falta lo de JC (ver «Resultado»).

## Por qué

JC (2026-12-25): la ventana de entrega y el «tu teléfono está lleno» eran ejemplos de dolores, y se metieron en el núcleo de la app. El núcleo es lo que protege siempre (inicio simple, aviso de llamadas, cuarentena, Ayuda, PIN, avisos del teléfono). Lo que resuelve un dolor puntual es una herramienta: se enciende en un solo lugar y no ocupa el inicio de todos.

Pasa `SCOPE.md` por la regla 1 y la experiencia (una sola manera de encender cada cosa, `INTEGRATION.md`).

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | **Una página nueva en Ajustes, «Herramientas»,** junta Entrega, Espacio, Necesito ayuda, Favoritos, «¿Esto es una estafa?», Linterna, Medicamentos, «Estoy bien», resumen semanal, palabra secreta, tarjeta de la semana, cambios a distancia y respaldo. Cada una con su fila y «Así se ve»; si tiene botón, «Mostrar en el inicio» | JC, 2026-12-25 |
| D2 | **«Necesito ayuda» sigue en el inicio de fábrica,** para todos, y se puede quitar desde su fila en Herramientas. «Llamar a mi familiar» sigue siempre en Ayuda (regla 4) | JC, 2026-12-25 (cambió la respuesta de «solo con familiar emparejado») |
| D3 | **Entrega y Espacio empiezan ocultos solo en instalaciones nuevas.** A quien actualiza no se le mueve el inicio (regla 13) | JC, 2026-12-25 |
| D4 | **«Es un repartidor» sale en el aviso de llamada solo con «silenciar naranja y rojo» encendido.** La fila de silenciar dice que la ventana de entrega evita que se silencie | JC, 2026-12-25 |
| D5 | **La tarjeta de la semana nace apagada,** también para quien actualiza; se enciende en Herramientas | JC, 2026-12-25 |

## Pasos

1. `SettingsPage.TOOLS` y su fila en el centro de Ajustes. Mover ahí las funciones de D1 en el catálogo.
2. Filas nuevas en el catálogo para los botones que no tenían una (Necesito ayuda, Espacio, Linterna), con «Así se ve».
3. «Mostrar en el inicio» en cada herramienta con botón, con el mismo código que «Botones del inicio».
4. `HomeTiles`: Entrega y Espacio pasan a `OPTIONAL`; una migración pura y probada los deja como estaban para quien actualiza.
5. D4 en `CallWarningNotifier` y en la fila de silenciar. D5 en `FamilySettings` y el catálogo.
6. Textos en los tres idiomas, `FEATURES.md`, capturas, `INTEGRATION.md` (ocho páginas), `DECISIONS.md`, `STATUS.md`.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 4 | Quitar «Necesito ayuda» deja a la persona sin llamar al familiar | «Llamar a mi familiar» sigue en Ayuda, siempre |
| 13 | El inicio de quien actualiza cambia | D3 y la migración, con prueba |
| 15 | Dos lugares para encender lo mismo | Las filas viejas se mueven, no se copian; «Botones del inicio» y «Mostrar en el inicio» usan el mismo código |

## Resultado (0.22.0, 2026-12-25)

**Hecho:**
- `SettingsPage.TOOLS`, «Herramientas», con su fila en el centro de Ajustes, entre Seguridad y Familia. Las trece herramientas de D1 se movieron ahí en el catálogo; ninguna quedó copiada en su página vieja. «Mandar un cambio» (teléfono del familiar) quedó junto a «Recibir cambios».
- Filas nuevas con «Así se ve» para los botones que no tenían una: «Necesito ayuda» (encendido), «Espacio del teléfono» y Linterna. Entrega, Favoritos y «¿Esto es una estafa?» suman «Mostrar en el inicio». Todas usan el mismo mostrar y ocultar que «Botones del inicio».
- `HomeTiles`: Entrega y Espacio pasan a `OPTIONAL`. `keepAfterUpdate`, pura y probada, deja el inicio como estaba en un teléfono que actualiza: Android pone la misma hora de instalación y de actualización en una instalación nueva. Corre una sola vez.
- D4: «Es un repartidor» sale en el aviso solo con «silenciar naranja y rojo» encendido. Esa fila suma «¿Esperas una entrega? Abre la ventana de entrega para que esa llamada no se silencie.».
- D5: la tarjeta de la semana nace apagada para todos.
- `docs/FEATURES.md` sin funciones hechas en «Lo que proponen los planes»; las opciones con hora tienen nombre legible en el mapa (`FeatureOption.docLabel`).

**Comprobado en emulador (un teléfono que actualiza):** Entrega y Espacio siguen en el inicio, «Necesito ayuda» también, y la tarjeta de la semana ya no sale.

**No comprobado:** la página Herramientas en pantalla (está detrás del PIN; la cubren las capturas de «Así se ve» y la prueba del catálogo) y una instalación nueva en un teléfono (la cubre la prueba).

**Las 15 reglas:** 4 («Llamar a mi familiar» sigue en Ayuda aunque se oculte «Necesito ayuda»); 6 (si no se puede leer la hora de instalación, cuenta como instalación nueva: no agrega nada); 9 (todo detrás del PIN); 13 (D3 y la migración); 14 (tres idiomas); 15 (una sola manera de encender cada herramienta).

**Le toca a JC:**
1. Ver la página Herramientas en un teléfono y decir si el orden te sirve.
2. La ficha de Play todavía presenta la ventana de entrega como función principal (`store-listing/`): decidir si se baja.
3. El AAB de 0.22.0 y `changelogs/22.txt`.

## Respuestas de JC (2026-12-25)

- **La ficha de Play se reescribe** con el núcleo arriba y las herramientas en una lista («Herramientas que el familiar enciende»), en los tres idiomas. Hecho en 0.23.0 (2026-12-27); JC la pega en Play Console.
- **`SCOPE.md`** suma «Núcleo y herramientas»; lo editó Claude con el okay de JC.
