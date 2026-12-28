C-HEADER, the Dynamic Header: the top of both homes at one fixed height. Without a notice it is the clock; with one, the notice takes the clock's place (title and its button) and the time shrinks to a short line, so the grid below never moves. Only a notice taller than the clock (very large text) makes it grow; text is never cut.
```jsx
<DynamicHeader />
<DynamicHeader size="medium" notice={{ title: 'Tu teléfono está en silencio: no vas a escuchar las llamadas.', action: 'Activar el sonido' }} />
<DynamicHeader size="medium" timeAt="side" notice={{ title: 'No hay internet ahora.', action: 'Ver el Wi-Fi' }} />
```
