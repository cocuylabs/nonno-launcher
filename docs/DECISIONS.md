# Decisiones de Nonno Launcher

Registro de decisiones tomadas por JC Mujica en el chat de planificación con Grok Bot (2–3 de diciembre de 2026, zona America/Santiago). El plan completo está en [`PLAN.md`](PLAN.md). Lo que sigue ahora, en [`NEXT.md`](NEXT.md).

No cambies estas decisiones por tu cuenta. Si una implementación las contradice, para y pregunta.

## 2026-12-03 — Nombre, paquete y eslogan

- **Decisión:** el producto se llama **Nonno Launcher**. Paquete `xyz.cocuylabs.nonno`. Nombre del repo `nonno-launcher`.
- **Eslogan:** «Nonno says no.» / «Nonno dice que no.» / «O Nonno diz não.»
- **Razón:** «nonno/nono» significa abuelo en italiano y en varios países de Latinoamérica (incluido Chile) y ya suena a «no, no» en inglés, español y portugués, sin condescendencia. Golden Launcher y Senior Launcher se descartaron por conflicto en Play o por ser un término genérico. Nonno Bunker queda solo como idea de eslogan o mascota, no como marca.
- **Cuidado:** no está cerrada la confusión posible con «Nonno Launcher Tablet DEMO» de ButApps (visto en APKPure; estado en Google Play desconocido). USPTO y EUIPO no se consultaron de forma oficial. «Nonno para famílias» sigue en Play, en otro rubro.

## 2026-12-03 — Código libre, build oficial de pago en Play

- **Decisión:** el código es gratis en GitHub. El build oficial de pago sale solo en Google Play. Por ahora **todo es de pago** en todos los países. Una versión gratis con donaciones queda diferida; no desarrollarla ahora.
- **Razón:** vender comodidad, actualizaciones y un build de confianza (modelo tipo OsmAnd), no poner candados en el código abierto. Si una app se publica como gratis, Play no permite volver a convertirla en de pago.
- **Precio objetivo:** US$2 netos por venta después de la comisión de Google y del IVA/sales tax, antes del impuesto a la renta en Chile. Fórmulas y cifras orientativas en `PLAN.md` (~US$2,35 en EE. UU.; ~US$2,80 en Chile si hay registro de IVA, ~US$2,90 si no; ~US$2,82 en UE/UK con IVA de ejemplo al 20%).

## 2026-12-03 — Idiomas

- **Decisión:** la app es nativa en inglés, con español y portugués (pt-BR).
- **Razón:** mercado inicial incluye EE. UU. (donde viven los papás de JC) y Chile / Latinoamérica; el portugués cubre Brasil. Los strings van en `values/` (fuente), `values-es/` y `values-pt-rBR/`, nunca hardcodeados.

## 2026-12-03 — Sin backend en el MVP

- **Decisión:** no hay servidor en el MVP. El familiar se empareja en persona con un QR, aprueba con PIN o código, y recibe avisos por WhatsApp o SMS prellenados. La asistencia remota en vivo es **fase 2**.
- **Razón:** un backend atrasaría el 1.0 y no es necesario para el caso de los papás (emparejamiento presencial, avisos por la mensajería que ya usan). Un servidor futuro iría con licencia AGPL-3.0.

## 2026-12-03 — Nunca rechazar llamadas por defecto

- **Decisión:** las llamadas **nunca** se rechazan por defecto. No usar `setRejectCall` en el valor por defecto. El teléfono siempre suena. El aviso es por niveles verde / amarillo / naranja / rojo. El naranja (y el rojo) solo se silencia (`setSilenceCall`) si el familiar activó, de forma explícita, esa opción (apagada por defecto). La ventana «espero una entrega» (1, 2 o 4 horas) baja el puntaje; no es un requisito para que la llamada suene.
- **Razón:** perder una llamada de medicinas o de un médico es peor que dejar pasar spam. El riesgo principal de diseño son los falsos positivos. Los repartidores de medicinas **probablemente** llaman con un número visible, pero no es seguro al 100 %. JC confirmó ambos escenarios (número visible y «Privado»).
- **Límite técnico:** los números ocultos o privados **no llegan** a `CallScreeningService`. No hay que afirmar que el filtro los cubre. Los papás viven en EE. UU. y usan Google Phone y Samsung Phone; hay que probar la convivencia del rol `ROLE_CALL_SCREENING` con esos filtros antes de lanzar.

## 2026-12-03 — Logo

- **Decisión:** por ahora, la variante del **escudo** (la segunda «n» de Nonno lleva un escudo; juego «no-no»). JC podría más adelante probar una «n» cursiva con forma de escudo, incluso como ícono, pero **no hay que gastar más esfuerzo en el logo ahora**.
- **Razón:** es la wordmark que mejor se lee «Nonno» a primera vista y aguanta mejor a 48 dp que la mano. Los bocetos raster están en `design/`; no son arte final.

## 2026-12-03 — Dónde va el repo en GitHub (pendiente)

- **Decisión parcial:** el repo se publicará en GitHub, en la cuenta personal de JC o en la organización `cocuylabs` (ya existe). **JC todavía no eligió.** No hacer push hasta que lo decida.
- **Razón:** el paquete `xyz.cocuylabs.nonno` está atado al dominio, no al usuario de GitHub, así se puede transferir el repo después sin cambiar el id.

## 2026-12-03 — Licencia, marca y builds

- **Decisión:** la app es GPL-3.0-or-later. Un backend futuro sería AGPL-3.0. `TRADEMARK.md` reserva nombre y logo para los forks (deben cambiar nombre, ícono y paquete). Contribuciones con DCO (`git commit -s`). Sabores de build `play` y `foss`, mismas funciones, sin funcionalidad de pago escondida en el código.
- **Razón:** quien publique un fork debe liberar su código; Apache 2.0 permitiría cerrarlo y competir en Play. La marca no va en la GPL. Un CLA no hace falta en un proyecto solo, a menos que se quiera relicenciar.

## 2026-12-03 — Visual y accesibilidad

- **Decisión:** tipografía Atkinson Hyperlegible Next. Paleta: crema `#FFFCF5`, navy `#14213D`, secundario `#43506B`, primario `#0B4F6C`, acción `#0A6B3F`, peligro `#A61B1B`, aviso `#FFD166`, fondo oscuro `#0F1B2E`. Cuerpo mínimo 20 sp, botones mínimos 56 dp. Una acción por pantalla, sin gestos ocultos, contraste WCAG AA o mejor.
- **Razón:** tiene que verse como una herramienta confiable, no como «app para viejos». El color nunca es la única señal.

## 2026-12-03 — Cuarentena de apps y scareware

- **Decisión:** toda app nueva (incluida la de Play) queda en cuarentena hasta que el familiar la aprueba. Play Store y Facebook (y el navegador, Archivos y Ajustes) van detrás de un PIN. Hay una pantalla educativa contra los anuncios falsos de «se va a quedar sin memoria». La información de almacenamiento es real (espacio libre + enlace a Ajustes), **no** un limpiador de RAM falso.
- **Razón:** el caso de más peso es el de los papás de JC: anuncios en Facebook que empujan a instalar un «limpiador», a menudo desde la propia Play Store. Un launcher no puede leer el anuncio dentro de Facebook ni impedir la instalación del sistema; sí puede no mostrar la app, pedir aprobación y quitarle fuerza al susto.

## 2026-12-03 — Política de Play en el MVP

- **Decisión:** no usar `AccessibilityService` ni pedir permisos de SMS o de registro de llamadas en el MVP.
- **Razón:** Google Play los restringe de forma dura. El filtro de llamadas va con `CallScreeningService`; los avisos, con intents prellenados (`ACTION_SENDTO`, `wa.me`).
