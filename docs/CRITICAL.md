# Reglas críticas de Nonno Launcher

Son invariantes: si una función las rompe, la función no sale. Cada una tiene una forma de comprobarla antes de cada versión. Origen: JC, 2026-12-03, completado por el PM. Las decisiones relacionadas están en [`DECISIONS.md`](DECISIONS.md).

| # | Regla | Cómo se comprueba |
| --- | --- | --- |
| 1 | **La seguridad de la persona va primero.** Ante la duda, gana la opción más segura para ella, aunque sea menos cómoda para el familiar. | Revisión en cada función nueva: ¿qué pasa si se usa mal o por error? |
| 2 | **Nunca hay un callejón sin salida.** Toda pantalla tiene una salida visible (volver o inicio). Ninguna pantalla queda sin botón, sin PIN posible o sin forma de cerrar. Volver queda fijo arriba cuando la pantalla se desplaza. El inicio no tiene Volver. | Recorrer todas las pantallas con el botón atrás y con un PIN equivocado. Desplazar una lista larga y comprobar que Volver sigue a la vista. |
| 3 | **Nonno nunca atrapa el teléfono.** La persona siempre puede cambiar de launcher desde los ajustes de Android. Un fallo de Nonno no puede dejar el teléfono inservible. | Probar tras forzar un cierre, un reinicio y un borrado de datos. |
| 4 | **Una emergencia que llama, suena.** El familiar puede quitar Teléfono y Ayuda del inicio. Si Ayuda no está, el inicio deja un botón para abrirla y no perder los ajustes. Sin el botón Teléfono, desde Nonno no se marca a otros números, pero llamar al familiar emparejado nunca se bloquea (JC, 2026-12-14), y los contactos favoritos que eligió el familiar se pueden llamar (JC, 2026-12-15). | Quitar Teléfono y Ayuda, comprobar que Ayuda sigue alcanzable, y que un número de emergencia que llama no se silencia. |
| 5 | **Nunca se pierde una llamada por culpa de Nonno.** No se rechaza por defecto. Si el filtro falla, se demora o se cae, la llamada suena (falla abierta). Los números de emergencia no pasan por el filtro. | Test unitario del filtro con error y con tiempo agotado. |
| 6 | **Si algo falla, el teléfono sigue funcionando.** Un error en el filtro, la cuarentena, la foto de fondo o los ajustes nunca produce una pantalla en blanco ni un cierre en bucle. | Probar con ajustes corruptos y con la foto borrada. |
| 7 | **Olvidar el PIN tiene salida.** Código de recuperación, y si también se pierde, borrar los datos de la app. La persona mayor nunca queda sin Teléfono, Mensajes ni Cámara por un PIN perdido. | Probar el flujo de recuperación completo. |
| 8 | **Todo es reversible.** Banear tiene «Quitar» y caducidad, ocultar una app no la desinstala, y nada destructivo ocurre sin confirmación con el detalle de lo que se va a hacer. | Revisar cada acción de Opciones: ¿cómo se deshace? |
| 9 | **Solo el familiar cambia lo importante, y con PIN.** La persona mayor no puede cambiar por accidente apps permitidas, baneos ni ajustes. El PIN limita intentos con espera creciente. | Probar el PIN con intentos repetidos. |
| 10 | **Nada sale del teléfono sin consentimiento.** Sin permiso de Internet, sin analítica, sin números en los registros ni copias. | Revisar el manifiesto y los registros en cada versión. |
| 11 | **Honestidad.** Nunca prometer más de lo que Nonno hace: nada de «protege de todo», ni limpiadores de memoria falsos, ni afirmar que cubre números ocultos. | Revisar textos de la app, la ficha y la web con `DECISIONS.md`. |
| 12 | **Accesible siempre.** Sin gestos en lo que usa la persona mayor en el modo Básico, botones de al menos 56 dp, texto de al menos 20 sp, funciona al 200 % de fuente, con TalkBack y en modo claro y oscuro. El color nunca es la única señal. El arrastre del familiar, detrás del PIN, ordena los botones del inicio, y TalkBack puede subir y bajar esa fila. En el modo Clásico los íconos se arrastran como en un launcher: al borde cambian de pantalla, la pulsación larga en el fondo agrega o quita pantallas, y los puntos de página se tocan. TalkBack tiene las mismas acciones. «Bloquear íconos del clásico» nace encendido y deja todo quieto. Apagado (decisión del familiar, detrás del PIN), se mueven íconos, se quitan del inicio, se pide desinstalar con la confirmación de Android y se cambia la foto. | Recorrer en emulador con fuente al 200 %, TalkBack y tema oscuro. Recién instalado, el inicio clásico no se arrastra ni abre el menú de pantallas. |
| 13 | **Una actualización no rompe nada.** Los ajustes, el PIN y las apps permitidas sobreviven a una actualización, a un reinicio, a girar la pantalla y a cambiar el idioma. | Probar actualizando sobre la versión anterior. |
| 14 | **Los idiomas nunca dejan huecos.** Sin textos fijos en el código; si falta una traducción, se muestra el inglés, nunca un texto vacío. | Lint de recursos y revisión de en, es y pt-BR. |

## Cómo usar esta lista

- Antes de publicar cada versión se recorren las 14 reglas y se anota el resultado.
- Una función nueva debe decir qué regla podría romper y cómo se evita.
- Si dos reglas chocan, gana la de número menor.
