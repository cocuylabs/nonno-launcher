# Plan 026 — Instalar una app sin perderse

**Estado: HECHO EN CÓDIGO** (2026-12-29), sin publicar. Falta: que JC lo pruebe en su Xiaomi instalando una app desde el botón.

## Por qué

JC (2026-12-29), al instalar Brave en su Xiaomi para «Noticias»: «no es muy intuitivo». Hoy instalar una app pide saber tres cosas que no se ven:

1. Que Google Play está en Ajustes → Apps, entre las «apps cuidadosas». No hay nada que diga «Instalar».
2. Que al abrirlo sale el aviso contra estafas, pensado para la persona, aunque el familiar ya puso su PIN.
3. Que después hay que buscar la app nueva en una notificación o en «Apps nuevas», y poner el PIN otra vez.

Pasa `SCOPE.md` por la regla 1: es el familiar quien configura el teléfono, y si no encuentra cómo, deja de hacerlo.

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | **Arriba en Ajustes → Apps, un botón «Instalar una app»**, con una frase: «Se abre Google Play. Lo que instales espera a que lo permitas.» Abre Play directo, sin el aviso de estafas: el familiar ya pasó el PIN para estar ahí | JC, 2026-12-29 |
| D2 | **Al volver a Nonno, la app recién instalada aparece sola**, en pantalla y no solo en una notificación: «Instalaste Brave. ¿La permites?». Solo para lo que se instaló después de tocar «Instalar una app», en esa misma vuelta | JC, 2026-12-29 |
| D3 | **Permitirla sigue pidiendo el PIN** (regla 9 de `CRITICAL.md`): la ficha llega con el campo listo, nada más. Una ventana sin PIN es justo lo que aprovecharía alguien que guía a la persona por teléfono | JC, 2026-12-29 |
| D4 | **Si la app es un navegador o de noticias, la ficha ofrece «Usarla para Noticias»** (plan 025), que reemplaza la elección automática (Brave, si no el navegador) | JC, 2026-12-29 |
| D5 | Lo que instala la persona sola sigue como hoy: no se abre ninguna ficha para ella; espera en «Apps nuevas» y en la notificación | `CRITICAL.md` regla 9 |

## Integración

- **Inicio:** nada nuevo.
- **Ajustes:** el botón arriba de la página Apps; la fila «Google Play» de las apps cuidadosas queda para abrirlo sin instalar. «Noticias» (Herramientas) muestra qué app abre y deja cambiarla.
- **Por defecto:** el botón siempre está; la ficha sola solo después de usarlo.

## Pasos

1. **Kit (JC revisa):** S-OPTIONS, página Apps con el botón arriba; S-NEWAPP, la ficha «Instalaste…» con el PIN listo y «Usarla para Noticias»; Herramientas → Noticias con la app elegida.
2. **«Instalar una app»:** abre la ficha de Play (o Play) y guarda la hora en que se tocó. Sin el aviso de la persona.
3. **La ficha sola:** cuando `AppWatch` ve una app nueva poco después de esa hora (30 minutos, en el mismo arranque de Nonno) y el familiar vuelve a Nonno, se abre su ficha. Si son varias, la lista.
4. **«Usarla para Noticias»:** un paquete elegido en `FamilySettings`, que `AppDirectory.newsPackage` usa primero si está permitido.
5. Pruebas de la regla del tiempo y de la elección de noticias, capturas, textos en los tres idiomas.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 9 | Permitir una app sin el PIN | El PIN sigue en la ficha (D3) |
| 2 | La ficha se abre sola y la persona no sabe qué es | Solo después de «Instalar una app», que está detrás del PIN; lo de la persona no abre nada (D5) |
| 11 | Prometer que Play es seguro | La frase dice lo que pasa («espera a que lo permitas»), nada más |

## Verificación

- JC instala una app desde el botón y la permite sin buscar nada.
- Una app que instala la persona sola no abre ninguna ficha.

## Resultado (2026-12-29)

- **«Instalar una app»** (`INSTALL_APP`, arriba de Ajustes → Apps): un botón y su frase. Abre Google Play directo (`AppDirectory.launch(PLAY_STORE)`), sin el aviso de la persona.
- **`InstallSession`**: guarda la hora y lo que ya esperaba. Durante 30 minutos, en el mismo arranque de Nonno, lo que llega abre su ficha al volver (`InstalledAppKey`); lo que ya esperaba antes no salta. Una app que instala la persona sola no abre nada. Pruebas: `InstallSessionTest`.
- **La ficha**: «Instalaste Brave», «Permitir y ponerla en el inicio», y para un navegador o una app de noticias (`AppDirectory.isNewsCandidate`) «Usarla para Noticias», encendido. El PIN se pide igual.
- **«Noticias»** abre primero la app elegida, después Brave, después el navegador (`pickNews`, con `PickNewsTest`), siempre que esté y no espere al familiar.
- Después de permitir, la confirmación (el arreglo del mismo día): «Brave quedó permitida».

