SH-OVERLAY piece: C-PAGEMENU (bottom sheet) and C-DIALOG (centered) drawn the same way, always ending in a visible close button.
```jsx
<Sheet title="Esta pantalla" onClose={close} actions={<Button variant="secondary">Agregar una pantalla</Button>}>Agrega una pantalla, o quita esta.</Sheet>
<Sheet kind="dialog" title="No se encontró la aplicación" closeLabel="Aceptar" onClose={close}>Pídele ayuda a tu familiar.</Sheet>
```
