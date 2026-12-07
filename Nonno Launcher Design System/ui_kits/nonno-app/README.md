# UI kit · Nonno app

Teléfono navegable (360 × 800 dp) con las 19 superficies del brief, recompuestas con los componentes del sistema.

- `index.html` — barra izquierda: lista de S-, claro/oscuro, escala de texto. Centro: el teléfono (toques reales: Ayuda → PIN → Ayuda y ajustes → Opciones…; «Atrás» y «Inicio» del sistema abajo). Derecha: estados de la pantalla, piezas (se queda / cambia / se funde / nueva), reglas rojas, e ideas que tocan una regla (recuadro rojo, por confirmar).
- `notes.js` — las notas de cada S- (datos).
- `HomeScreens.jsx` — S-HOME-BASIC, S-HOME-CLASSIC, S-OVERLAY.
- `PersonScreens.jsx` — S-EDU, S-STORAGE, S-FAMILY, S-SOS, S-SEND, S-DELIVERY, S-NOTIF-CALL, S-NOTIF-APP.
- `HelperScreens.jsx` — S-PIN, S-HELP, S-OPTIONS, S-TILES, S-ALLOWED, S-NEWAPP, S-PAIR, S-SILENCE.
- `Shell.jsx` — marco, navegación, panel de notas.
- `ds-fallback.js` — solo para previsualizar si el bundle compilado aún no existe.

Es una **propuesta** sobre la estructura actual, no una copia de la app: el brief pide recomponer cada pantalla. Los íconos de apps del sistema se ven como letra (la app muestra el ícono real). El QR es un marcador de 240.

PIN de prueba: cualquiera de 4 dígitos salvo 0000. Código de aprobación válido: 582913.
