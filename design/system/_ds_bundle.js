/* @ds-bundle: {"format":4,"namespace":"NonnoLauncherDesignSystem_71753f","components":[{"name":"BackButton","sourcePath":"components/actions/BackButton.jsx"},{"name":"Button","sourcePath":"components/actions/Button.jsx"},{"name":"HelpDoor","sourcePath":"components/actions/HelpDoor.jsx"},{"name":"AppMark","sourcePath":"components/core/AppMark.jsx"},{"name":"Glyph","sourcePath":"components/core/Glyph.jsx"},{"name":"Chip","sourcePath":"components/feedback/Chip.jsx"},{"name":"Note","sourcePath":"components/feedback/Note.jsx"},{"name":"Sheet","sourcePath":"components/feedback/Sheet.jsx"},{"name":"Choice","sourcePath":"components/forms/Choice.jsx"},{"name":"Field","sourcePath":"components/forms/Field.jsx"},{"name":"ListRow","sourcePath":"components/forms/ListRow.jsx"},{"name":"Section","sourcePath":"components/forms/Section.jsx"},{"name":"SwitchRow","sourcePath":"components/forms/SwitchRow.jsx"},{"name":"ValueRow","sourcePath":"components/forms/ValueRow.jsx"},{"name":"Backdrop","sourcePath":"components/home/Backdrop.jsx"},{"name":"Clock","sourcePath":"components/home/Clock.jsx"},{"name":"Dock","sourcePath":"components/home/Dock.jsx"},{"name":"HomeIcon","sourcePath":"components/home/HomeIcon.jsx"},{"name":"PageDots","sourcePath":"components/home/PageDots.jsx"},{"name":"Slot","sourcePath":"components/home/Slot.jsx"},{"name":"Tile","sourcePath":"components/home/Tile.jsx"},{"name":"Code","sourcePath":"components/pin/Code.jsx"},{"name":"Keypad","sourcePath":"components/pin/Keypad.jsx"},{"name":"PinMask","sourcePath":"components/pin/PinMask.jsx"},{"name":"QrBlock","sourcePath":"components/pin/QrBlock.jsx"},{"name":"Notification","sourcePath":"components/shells/Notification.jsx"},{"name":"Screen","sourcePath":"components/shells/Screen.jsx"},{"name":"Body","sourcePath":"components/text/Body.jsx"},{"name":"Help","sourcePath":"components/text/Help.jsx"},{"name":"ScreenHeader","sourcePath":"components/text/ScreenHeader.jsx"},{"name":"FeatureToggle","sourcePath":"components/forms/FeatureToggle.jsx"},{"name":"DynamicHeader","sourcePath":"components/home/DynamicHeader.jsx"},{"name":"Badge","sourcePath":"components/feedback/Badge.jsx"}],"sourceHashes":{"components/core/Glyph.jsx":"7eab34192534","components/actions/BackButton.jsx":"ecb525ba1b1d","components/actions/Button.jsx":"adb075c22175","components/actions/HelpDoor.jsx":"2439712158a5","components/core/AppMark.jsx":"e067490a141d","components/feedback/Chip.jsx":"8e49183c72ca","components/feedback/Note.jsx":"54e0218cad91","components/feedback/Sheet.jsx":"baea987092b2","components/forms/Choice.jsx":"88cf971baf88","components/forms/Field.jsx":"3d8f9b209a2c","components/forms/ListRow.jsx":"fd4f327f3a5b","components/forms/Section.jsx":"b37234205c06","components/forms/SwitchRow.jsx":"22ef5111bde9","components/forms/ValueRow.jsx":"7cc8f8bc5289","components/home/Backdrop.jsx":"7b2c2f9621e4","components/home/Clock.jsx":"2aa6409620bf","components/home/Dock.jsx":"5be6225af91c","components/home/HomeIcon.jsx":"fa2e0f3d43fc","components/home/PageDots.jsx":"a2803532768c","components/home/Slot.jsx":"da51a1c7b3d2","components/home/Tile.jsx":"7e4c76f5f0e1","components/pin/Code.jsx":"562e4ebc58fc","components/pin/Keypad.jsx":"c8b5edb17d23","components/pin/PinMask.jsx":"09670265d325","components/pin/QrBlock.jsx":"d8855e49c5a3","components/shells/Notification.jsx":"66d58b57d85d","components/shells/Screen.jsx":"df78e9e3432f","components/text/Body.jsx":"215ce67ea2dc","components/text/Help.jsx":"44adab8559aa","components/text/ScreenHeader.jsx":"567dc4153e0f","components/forms/FeatureToggle.jsx":"78dc92091674","components/home/DynamicHeader.jsx":"a51f786adad5","components/feedback/Badge.jsx":"c157a3691fcd","ui_kits/nonno-app/HelperScreens.jsx":"364c9f77bdfb","ui_kits/nonno-app/HomeScreens.jsx":"24aff9d85a0b","ui_kits/nonno-app/PersonScreens.jsx":"ce7914ff91c6","ui_kits/nonno-app/Shell.jsx":"9bb50068739a","ui_kits/nonno-app/ds-fallback.js":"7692e95773ce","ui_kits/nonno-app/notes.js":"2d7c2fec8084"},"inlinedExternals":[],"unexposedExports":[]} */
(() => {

const __ds_ns = (window.NonnoLauncherDesignSystem_71753f = window.NonnoLauncherDesignSystem_71753f || {});

const __ds_scope = {};

(__ds_ns.__errors = __ds_ns.__errors || []);

// components/core/Glyph.jsx
try { (() => {
const PATHS = {
  family: "M9,12c1.93,0 3.5,-1.57 3.5,-3.5S10.93,5 9,5 5.5,6.57 5.5,8.5 7.07,12 9,12zM16,12c1.93,0 3.5,-1.57 3.5,-3.5S17.93,5 16,5s-3.5,1.57 -3.5,3.5S14.07,12 16,12zM9,14c-2.67,0 -8,1.34 -8,4v2h16v-2c0,-2.66 -5.330,-4 -8,-4zM16,14c-0.35,0 -0.75,0.03 -1.17,0.08 1.39,0.96 2.17,2.18 2.17,3.42V20h6v-2c0,-2.66 -4.67,-4 -7,-4z",
  help: "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM13,18h-2v-2h2v2zM13.1,14.2h-2.1c0,-2.4 2.2,-2.2 2.2,-4.2 0,-1.1 -0.9,-2 -2,-2s-2,0.9 -2,2H7c0,-2.2 1.8,-4 4,-4s4,1.8 4,4c0,2.5 -2.2,2.9 -2.9,4.2z",
  sos: "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM11,6h2v8h-2zM11,16h2v2h-2z",
  storage: "M4,14h4v6H4zM10,8h4v12h-4zM16,4h4v16h-4z",
  delivery: "M12,2L3,7v10l9,5 9,-5V7L12,2zM12,4.2l6.2,3.4L12,11 5.8,7.6 12,4.2zM5,9.2l6,3.3v6.8l-6,-3.3V9.2zM13,19.3v-6.8l6,-3.3v6.8l-6,3.3z",
  shield: "M4.08,2.32c5.28,-0.88 10.56,-0.88 15.84,0v9.24c0,2.50595 -0.7929,4.61545 -2.09647,6.37554v-6.34428c0,-1.00439 -0.13551,-1.85334 -0.40654,-2.54684c-0.27103,-0.69351 -0.70148,-1.21563 -1.29136,-1.56637c-0.58988,-0.35074 -1.37107,-0.52611 -2.34357,-0.52611c-0.58988,0 -1.13193,0.09964 -1.62615,0.29893c-0.49422,0.19928 -0.91272,0.44639 -1.25549,0.74133c-0.34277,0.29494 -0.60184,0.57792 -0.7772,0.84895l-0.43045,-1.5305h-3.51536l0,10.62616c-1.30413,-1.76035 -2.09741,-3.87026 -2.09741,-6.37682zM12,22.56c-1.79788,-0.89894 -3.44883,-2.01827 -4.77275,-3.388h2.89598v-6.02633c0,-1.03627 0.15943,-1.82544 0.47828,-2.36749c0.31885,-0.54205 0.84496,-0.81308 1.57832,-0.81308c0.39857,0 0.72141,0.08768 0.96852,0.26305c0.24711,0.17537 0.43045,0.44241 0.55002,0.80112c0.11957,0.35871 0.17936,0.81706 0.17936,1.37505v6.76766h2.89503c-1.32392,1.36973 -2.97487,2.48906 -4.77275,3.388z",
  // System-app stand-ins: Material Icons (filled, Apache 2.0) — same family as the res/drawable marks. The phone shows the real app icon.
  phone: "M6.62 10.79c1.44 2.83 3.76 5.14 6.59 6.59l2.2-2.2c.27-.27.67-.36 1.02-.24 1.12.37 2.33.57 3.57.57.55 0 1 .45 1 1V20c0 .55-.45 1-1 1-9.39 0-17-7.61-17-17 0-.55.45-1 1-1h3.5c.55 0 1 .45 1 1 0 1.25.2 2.45.57 3.57.11.35.03.74-.25 1.02l-2.2 2.2z",
  messages: "M20 2H4c-1.1 0-1.99.9-1.99 2L2 22l4-4h14c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zM6 9h12v2H6V9zm8 5H6v-2h8v2zm4-6H6V6h12v2z",
  camera: "M9 2 7.17 4H4c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2h-3.17L15 2H9zm3 15c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5z",
  photos: "M21 19V5c0-1.1-.9-2-2-2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2zM8.5 13.5l2.5 3.01L14.5 12l4.5 6H5l3.5-4.5z",
  store: "M16 6V4c0-1.11-.89-2-2-2h-4c-1.11 0-2 .89-2 2v2H2v13c0 1.11.89 2 2 2h16c1.11 0 2-.89 2-2V6h-6zm-6-2h4v2h-4V4zM9 18V9l7.5 4L9 18z",
  browser: "M11.99 2C6.47 2 2 6.48 2 12s4.47 10 9.99 10C17.52 22 22 17.52 22 12S17.52 2 11.99 2zm6.93 6h-2.95a15.65 15.65 0 0 0-1.38-3.56A8.03 8.03 0 0 1 18.92 8zM12 4.04c.83 1.2 1.48 2.53 1.91 3.96h-3.82c.43-1.43 1.08-2.76 1.91-3.96zM4.26 14C4.1 13.36 4 12.69 4 12s.1-1.36.26-2h3.38c-.08.66-.14 1.32-.14 2 0 .68.06 1.34.14 2H4.26zm.82 2h2.95c.32 1.25.78 2.45 1.38 3.56A7.987 7.987 0 0 1 5.08 16zm2.95-8H5.08a7.987 7.987 0 0 1 4.33-3.56A15.65 15.65 0 0 0 8.03 8zM12 19.96c-.83-1.2-1.48-2.53-1.91-3.96h3.82c-.43 1.43-1.08 2.76-1.91 3.96zM14.34 14H9.66c-.09-.66-.16-1.32-.16-2 0-.68.07-1.35.16-2h4.68c.09.65.16 1.32.16 2 0 .68-.07 1.34-.16 2zm.25 5.56c.6-1.11 1.06-2.31 1.38-3.56h2.95a8.03 8.03 0 0 1-4.33 3.56zM16.36 14c.08-.66.14-1.32.14-2 0-.68-.06-1.34-.14-2h3.38c.16.64.26 1.31.26 2s-.1 1.36-.26 2h-3.38z",
  files: "M10 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V8c0-1.1-.9-2-2-2h-8l-2-2z",
  settings: "M19.14 12.94c.04-.3.06-.61.06-.94 0-.32-.02-.64-.07-.94l2.03-1.58a.49.49 0 0 0 .12-.61l-1.92-3.32a.488.488 0 0 0-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94l-.36-2.54a.484.484 0 0 0-.48-.41h-3.84c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96c-.22-.08-.47 0-.59.22L2.74 8.87c-.12.21-.08.47.12.61l2.03 1.58c-.05.3-.09.63-.09.94s.02.64.07.94l-2.03 1.58a.49.49 0 0 0-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32c.12-.22.07-.47-.12-.61l-2.01-1.58zM12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z",
  calculator: "M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-5.97 4.06L14.09 6l1.41 1.41L16.91 6l1.06 1.06-1.41 1.41 1.41 1.41-1.06 1.06-1.41-1.4-1.41 1.41-1.06-1.06 1.41-1.41-1.41-1.42zm-6.78.66h5v1.5h-5v-1.5zM11.5 16h-2v2H8v-2H6v-1.5h2v-2h1.5v2h2V16zm6.5 1.25h-5v-1.5h5v1.5zm0-2.5h-5v-1.5h5v1.5z",
  radio: "M3.24 6.15C2.51 6.43 2 7.17 2 8v12a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V8c0-1.11-.89-2-2-2H8.3l8.26-3.34L15.88 1 3.24 6.15zM7 20c-1.66 0-3-1.34-3-3s1.34-3 3-3 3 1.34 3 3-1.34 3-3 3zm13-8h-2v-2h-2v2H4V8h16v4z",
  game: "m21.58 16.09-1.09-7.66A3.996 3.996 0 0 0 16.53 5H7.47C5.48 5 3.79 6.46 3.51 8.43l-1.09 7.66a2.545 2.545 0 0 0 4.32 2.16L9 16h6l2.25 2.25c.48.48 1.13.75 1.8.75 1.56 0 2.75-1.37 2.53-2.91zM11 11H9v2H8v-2H6v-1h2V8h1v2h2v1zm4-1c-.55 0-1-.45-1-1s.45-1 1-1 1 .45 1 1-.45 1-1 1zm2 3c-.55 0-1-.45-1-1s.45-1 1-1 1 .45 1 1-.45 1-1 1z",
  music: "M12 3v10.55c-.59-.34-1.27-.55-2-.55-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4V7h4V3h-6z",
  // Call screen (plan 003): Material Icons call_end, volume_up, mic, mic_off, dialpad (filled, Apache 2.0).
  "call-end": "M12 9c-1.6 0-3.15.25-4.6.72v3.1c0 .39-.23.74-.56.9-.98.49-1.87 1.12-2.66 1.85-.18.18-.43.28-.7.28-.28 0-.53-.11-.71-.29L.29 13.08a.956.956 0 0 1-.29-.7c0-.28.11-.53.29-.71C3.34 8.78 7.46 7 12 7s8.66 1.78 11.71 4.67c.18.18.29.43.29.71 0 .28-.11.53-.29.71l-2.48 2.48c-.18.18-.43.29-.71.29-.27 0-.52-.11-.7-.28a11.27 11.27 0 0 0-2.67-1.85.996.996 0 0 1-.56-.9v-3.1C15.15 9.25 13.6 9 12 9z",
  speaker: "M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02zM14 3.23v2.06c2.89.86 5 3.54 5 6.71s-2.11 5.85-5 6.71v2.06c4.01-.91 7-4.49 7-8.77s-2.99-7.86-7-8.77z",
  mic: "M12 14c1.66 0 2.99-1.34 2.99-3L15 5c0-1.66-1.34-3-3-3S9 3.34 9 5v6c0 1.66 1.34 3 3 3zm5.3-3c0 3-2.54 5.1-5.3 5.1S6.7 14 6.7 11H5c0 3.41 2.72 6.23 6 6.72V21h2v-3.28c3.28-.48 6-3.3 6-6.72h-1.7z",
  "mic-off": "M19 11h-1.7c0 .74-.16 1.43-.43 2.05l1.23 1.23c.56-.98.9-2.09.9-3.28zm-4.02.17c0-.06.02-.11.02-.17V5c0-1.66-1.34-3-3-3S9 3.34 9 5v.18l5.98 5.99zM4.27 3 3 4.27l6.01 6.01V11c0 1.66 1.33 3 2.99 3 .22 0 .44-.03.65-.08l1.66 1.66c-.71.33-1.5.52-2.31.52-2.76 0-5.3-2.1-5.3-5.1H5c0 3.41 2.72 6.23 6 6.72V21h2v-3.28c.91-.13 1.77-.45 2.54-.9L19.73 21 21 19.73 4.27 3z",
  dialpad: "M12 19c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zM6 1c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm0 6c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm0 6c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm12-8c1.1 0 2-.9 2-2s-.9-2-2-2-2 .9-2 2 .9 2 2 2zm-6 8c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm6 0c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm0-6c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm-6 0c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm0-6c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2z",
  video: "M17 10.5V7c0-.55-.45-1-1-1H4c-.55 0-1 .45-1 1v10c0 .55.45 1 1 1h12c.55 0 1-.45 1-1v-3.5l4 4v-11l-4 4z",
  // Plan 025: «Hoy», «Noticias» and a day's medicine. Material Icons (filled, Apache 2.0): wb_sunny, newspaper, medication.
  today: "M6.76 4.84l-1.8-1.79-1.41 1.41 1.79 1.79 1.42-1.41zM4 10.5H1v2h3v-2zm9-9.95h-2V3.5h2V.55zm7.45 3.91l-1.41-1.41-1.79 1.79 1.41 1.41 1.79-1.79zm-3.21 13.7l1.79 1.8 1.41-1.41-1.8-1.79-1.4 1.4zM20 10.5v2h3v-2h-3zm-8-5c-3.31 0-6 2.69-6 6s2.69 6 6 6 6-2.69 6-6-2.69-6-6-6zm-1 16.95h2V19.5h-2v2.95zm-7.45-3.91l1.41 1.41 1.79-1.8-1.41-1.41-1.79 1.8z",
  news: "M22 3l-1.67 1.67L18.67 3 17 4.67 15.33 3l-1.66 1.67L12 3l-1.67 1.67L8.67 3 7 4.67 5.33 3 3.67 4.67 2 3v16c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V3zM11 19H4v-6h7v6zm9 0h-7v-2h7v2zm0-4h-7v-2h7v2zm0-4H4V8h16v3z",
  medicine: "M6 3h12v2H6zm11 3H7c-1.1 0-2 .9-2 2v11c0 1.1.9 2 2 2h10c1.1 0 2-.9 2-2V8c0-1.1-.9-2-2-2zm-1 9h-2.5v2.5h-3V15H8v-3h2.5V9.5h3V12H16v3z"
};
const CHEVRONS = { "chevron-right": "9,6 15,12 9,18", "chevron-left": "15,6 9,12 15,18", "chevron-down": "6,9 12,15 18,9", "chevron-up": "6,15 12,9 18,15" };
function Glyph({ name, size = 24, color = "currentColor", label, style }) {
  const a11y = label ? { role: "img", "aria-label": label } : { "aria-hidden": true };
  const box = { width: size, height: size, display: "block", flex: "none", ...style };
  if (CHEVRONS[name]) {
    return /* @__PURE__ */ React.createElement("svg", { viewBox: "0 0 24 24", style: box, ...a11y }, /* @__PURE__ */ React.createElement("polyline", { points: CHEVRONS[name], fill: "none", stroke: color, strokeWidth: "2.25", strokeLinecap: "round", strokeLinejoin: "round" }));
  }
  const d = PATHS[name];
  if (!d) return null;
  return /* @__PURE__ */ React.createElement("svg", { viewBox: "0 0 24 24", style: box, ...a11y }, /* @__PURE__ */ React.createElement("path", { d, fill: color }));
}
Object.assign(__ds_scope, { Glyph });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/core/Glyph.jsx", error: String((e && e.message) || e) }); }

// components/actions/BackButton.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function usePress() {
  const [p, setP] = React.useState(false);
  return [p, { onPointerDown: () => setP(true), onPointerUp: () => setP(false), onPointerLeave: () => setP(false), onPointerCancel: () => setP(false) }];
}
function BackButton({ onClick, label = "Volver" }) {
  const [pressed, press] = usePress();
  return /* @__PURE__ */ React.createElement(
    "button",
    {
      type: "button",
      onClick,
      ...press,
      style: { alignSelf: "flex-start", minHeight: "var(--nn-touch)", padding: "8px 20px 8px 12px", borderRadius: "var(--nn-radius-pill)", border: "2px solid var(--nn-outline)", background: pressed ? "var(--nn-container)" : "transparent", color: "var(--nn-fg)", display: "inline-flex", alignItems: "center", gap: 6, cursor: "pointer", WebkitTapHighlightColor: "transparent" }
    },
    /* @__PURE__ */ React.createElement(__ds_scope.Glyph, { name: "chevron-left", size: 24 }),
    /* @__PURE__ */ React.createElement("span", { style: { ...T("button"), whiteSpace: "nowrap" } }, label)
  );
}
Object.assign(__ds_scope, { BackButton });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/actions/BackButton.jsx", error: String((e && e.message) || e) }); }

// components/actions/Button.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function usePress() {
  const [p, setP] = React.useState(false);
  return [p, { onPointerDown: () => setP(true), onPointerUp: () => setP(false), onPointerLeave: () => setP(false), onPointerCancel: () => setP(false) }];
}
function Button({ variant = "primary", children, onClick, disabled = false, glyph, sublabel, width = "full", type = "button" }) {
  const [pressed, press] = usePress();
  const v = {
    primary: { background: "var(--nn-fill-primary)", color: "var(--nn-on-primary)", border: "2px solid transparent" },
    secondary: { background: "transparent", color: "var(--nn-on-tone-soft)", border: "2px solid var(--nn-tone-edge)" },
    danger: { background: "var(--nn-fill-danger)", color: "var(--nn-on-danger)", border: "2px solid transparent" },
    action: { background: "var(--nn-fill-action)", color: "var(--nn-on-action)", border: "2px solid transparent" }
  }[variant];
  return /* @__PURE__ */ React.createElement(
    "button",
    {
      type,
      onClick: disabled ? void 0 : onClick,
      disabled,
      ...press,
      style: { ...v, width: width === "full" ? "100%" : "auto", minHeight: "var(--nn-touch)", borderRadius: "var(--nn-radius-card)", padding: "8px 16px", display: "flex", flexDirection: "column", alignItems: "center", justifyContent: "center", gap: 2, cursor: disabled ? "default" : "pointer", opacity: disabled ? 0.45 : 1, boxShadow: pressed && !disabled ? "inset 0 0 0 999px rgba(20,33,61,.14)" : "none", transition: "box-shadow var(--nn-dur-fast) var(--nn-ease)", WebkitTapHighlightColor: "transparent" }
    },
    /* @__PURE__ */ React.createElement("span", { style: { ...T("button"), display: "flex", alignItems: "center", justifyContent: "center", gap: 10, textAlign: "center", textWrap: "balance", hyphens: "none", wordBreak: "keep-all", overflowWrap: "normal" } }, glyph && /* @__PURE__ */ React.createElement(__ds_scope.Glyph, { name: glyph, size: 28 }), children),
    sublabel && /* @__PURE__ */ React.createElement("span", { style: { ...T("help"), fontWeight: 400, opacity: 0.92, textAlign: "center" } }, sublabel)
  );
}
Object.assign(__ds_scope, { Button });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/actions/Button.jsx", error: String((e && e.message) || e) }); }

// components/actions/HelpDoor.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function HelpDoor({ onClick, label = "Ayuda" }) {
  return /* @__PURE__ */ React.createElement(
    "button",
    {
      type: "button",
      onClick,
      style: { width: "100%", minHeight: "var(--nn-quiet-row)", borderRadius: "var(--nn-radius-row)", border: "2px solid var(--nn-edge)", background: "var(--nn-bg)", color: "var(--nn-fg)", display: "flex", alignItems: "center", gap: 16, cursor: "pointer", padding: "8px 16px", textAlign: "left" }
    },
    /* @__PURE__ */ React.createElement("span", { style: { color: "var(--nn-accent)", display: "inline-flex" } }, /* @__PURE__ */ React.createElement(__ds_scope.Glyph, { name: "help", size: 28 })),
    /* @__PURE__ */ React.createElement("span", { style: { ...T("button"), fontWeight: 600, flex: 1, minWidth: 0, hyphens: "none", wordBreak: "keep-all" } }, label),
    /* @__PURE__ */ React.createElement("span", { style: { color: "var(--nn-fg-secondary)", display: "inline-flex" } }, /* @__PURE__ */ React.createElement(__ds_scope.Glyph, { name: "chevron-right", size: 24 }))
  );
}
Object.assign(__ds_scope, { HelpDoor });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/actions/HelpDoor.jsx", error: String((e && e.message) || e) }); }

// components/core/AppMark.jsx
try { (() => {
function AppMark({ glyph, letter, src, size = 48, round = false, tone, outlined = false }) {
  const tones = {
    primary: ["var(--nn-fill-primary)", "var(--nn-on-primary)"],
    action: ["var(--nn-fill-action)", "var(--nn-on-action)"],
    danger: ["var(--nn-fill-danger)", "var(--nn-on-danger)"],
    warning: ["var(--nn-fill-warning)", "var(--nn-on-warning-fill)"],
    quiet: ["var(--nn-fill-quiet)", "var(--nn-on-quiet)"],
    medal: ["var(--nn-medal)", "var(--nn-on-medal)"],
    "on-action": ["var(--nn-on-action)", "var(--nn-fill-action)"],
    "on-danger": ["var(--nn-on-danger)", "var(--nn-fill-danger)"]
  };
  const [bg, ink] = tone ? tones[tone] : ["var(--nn-logo-plate)", "var(--nn-logo-ink)"];
  const inner = Math.round(size * (round ? src ? 32 / 48 : 28 / 48 : 32 / 48));
  return /* @__PURE__ */ React.createElement("span", { "aria-hidden": "true", style: { width: size, height: size, flex: "none", display: "inline-flex", alignItems: "center", justifyContent: "center", background: src ? "var(--nn-logo-plate)" : bg, color: ink, borderRadius: round ? "50%" : "var(--nn-radius-icon)", overflow: "hidden", boxSizing: "border-box", border: outlined ? "2px solid var(--nn-container)" : 0 } }, src ? /* @__PURE__ */ React.createElement("img", { src, alt: "", style: { width: inner, height: inner, objectFit: "contain" } }) : glyph ? /* @__PURE__ */ React.createElement(__ds_scope.Glyph, { name: glyph, size: inner }) : /* @__PURE__ */ React.createElement("span", { style: { fontFamily: "var(--nn-font)", fontWeight: 700, fontSize: Math.round(size * 0.5), lineHeight: 1 } }, (letter || "?").slice(0, 1).toUpperCase()));
}
Object.assign(__ds_scope, { AppMark });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/core/AppMark.jsx", error: String((e && e.message) || e) }); }

// components/feedback/Chip.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function Chip({ state = "on", children }) {
  const s = {
    on: { bg: "var(--nn-tone-soft)", fg: "var(--nn-on-tone-soft)", border: "2px solid transparent", label: "En orden", mark: null },
    missing: { bg: "var(--nn-note-warn-bg)", fg: "var(--nn-note-warn-fg)", border: "2px solid var(--nn-edge)", label: "Falta", mark: "!" },
    unavailable: { bg: "transparent", fg: "var(--nn-fg-secondary)", border: "2px dashed var(--nn-outline)", label: "No disponible", mark: null },
    waiting: { bg: "var(--nn-note-warn-bg)", fg: "var(--nn-note-warn-fg)", border: "2px solid var(--nn-edge)", label: "Esperando", mark: "!" },
    neutral: { bg: "var(--nn-page)", fg: "var(--nn-fg)", border: "2px solid transparent", label: "", mark: null }
  }[state];
  return /* @__PURE__ */ React.createElement("span", { style: { ...T("help"), display: "inline-flex", alignItems: "center", gap: 6, padding: "2px 12px", borderRadius: "var(--nn-radius-pill)", background: s.bg, color: s.fg, border: s.border, fontWeight: 600, maxWidth: "100%", boxSizing: "border-box", hyphens: "none" } }, s.mark && /* @__PURE__ */ React.createElement("span", { "aria-hidden": "true", style: { fontWeight: 800 } }, s.mark), children || s.label);
}
Object.assign(__ds_scope, { Chip });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/feedback/Chip.jsx", error: String((e && e.message) || e) }); }

// components/feedback/Note.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
const InCard = React.createContext(false);
function Note({ tone = "info", title, children, example, limit, size = "regular", band = false, action, onAction }) {
  const c = {
    info: ["var(--nn-note-info-bg)", "var(--nn-note-info-fg)", "transparent"],
    warn: ["var(--nn-note-warn-bg)", "var(--nn-note-warn-fg)", "var(--nn-edge)"],
    danger: ["var(--nn-note-danger-bg)", "var(--nn-note-danger-fg)", "transparent"]
  }[band ? "warn" : tone];
  const big = size === "large" || band;
  const line = { ...T(big ? "body" : "help"), margin: 0, color: c[1], textWrap: "pretty", hyphens: "none" };
  const mark = band || tone !== "info";
  const warnLike = band || tone === "warn";
  const nested = React.useContext(InCard);
  const markEl = mark && /* @__PURE__ */ React.createElement("span", { "aria-hidden": "true", style: { width: "var(--nn-mark)", height: "var(--nn-mark)", flex: "none", borderRadius: "50%", background: warnLike ? "var(--nn-note-warn-mark)" : "var(--nn-fill-danger)", color: warnLike ? "var(--nn-navy)" : "var(--nn-on-danger)", display: "inline-flex", alignItems: "center", justifyContent: "center", fontFamily: "var(--nn-font)", fontWeight: 800, fontSize: 20, lineHeight: 1 } }, "!");
  const rest = /* @__PURE__ */ React.createElement(React.Fragment, null, children && /* @__PURE__ */ React.createElement("p", { style: line }, children), example && /* @__PURE__ */ React.createElement("p", { style: line }, "Por ejemplo, ", example), limit && /* @__PURE__ */ React.createElement("p", { style: { ...line, fontWeight: 600 } }, limit));
  return /* @__PURE__ */ React.createElement("div", { role: tone === "info" && !band ? void 0 : "note", style: { background: c[0], color: c[1], border: "2px solid " + c[2], borderRadius: big ? "var(--nn-radius-card)" : "var(--nn-radius-field)", padding: nested ? 12 : big ? 16 : 14, display: "flex", flexDirection: "column", gap: 12 } }, title ? (
    // With a title, the mark rides on its line and everything below takes the note's full width.
    /* @__PURE__ */ React.createElement("div", { style: { display: "flex", flexDirection: "column", gap: 8, minWidth: 0 } }, /* @__PURE__ */ React.createElement("div", { style: { display: "flex", gap: 10, alignItems: "flex-start" } }, markEl, /* @__PURE__ */ React.createElement("p", { style: { ...line, ...band ? T("button") : {}, fontWeight: 700 } }, title)), rest)
  ) : /* @__PURE__ */ React.createElement("div", { style: { display: "flex", gap: 12, alignItems: "flex-start" } }, markEl, /* @__PURE__ */ React.createElement("div", { style: { display: "flex", flexDirection: "column", gap: 8, minWidth: 0 } }, rest)), action && /* @__PURE__ */ React.createElement(
    "button",
    {
      type: "button",
      onClick: onAction,
      style: { ...T("button"), alignSelf: "flex-start", minHeight: "var(--nn-touch)", padding: "8px 20px", borderRadius: "var(--nn-radius-pill)", border: 0, background: "var(--nn-fill-primary)", color: "var(--nn-on-primary)", cursor: "pointer", maxWidth: "100%", textAlign: "left", hyphens: "none", wordBreak: "keep-all" }
    },
    action
  ));
}
Note.InCard = InCard;
Object.assign(__ds_scope, { Note });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/feedback/Note.jsx", error: String((e && e.message) || e) }); }

// components/feedback/Sheet.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function Sheet({ kind = "sheet", title, children, actions, closeLabel = "Cerrar", onClose, closeOnScrim = kind === "sheet" }) {
  const panel = kind === "sheet" ? { position: "absolute", left: 0, right: 0, bottom: 0, borderRadius: "24px 24px 0 0", padding: "12px 24px 24px" } : { position: "absolute", left: 24, right: 24, top: "50%", transform: "translateY(-50%)", borderRadius: "var(--nn-radius-card)", padding: 24 };
  return /* @__PURE__ */ React.createElement("div", { style: { position: "absolute", inset: 0, zIndex: 50 } }, /* @__PURE__ */ React.createElement("div", { onClick: closeOnScrim ? onClose : void 0, style: { position: "absolute", inset: 0, background: "var(--nn-scrim)" } }), /* @__PURE__ */ React.createElement(
    "div",
    {
      role: "dialog",
      "aria-modal": "true",
      "aria-label": typeof title === "string" ? title : void 0,
      style: { ...panel, background: "var(--nn-raised)", color: "var(--nn-on-raised)", boxShadow: "var(--nn-elevation-raised)", display: "flex", flexDirection: "column", gap: 16 }
    },
    kind === "sheet" && /* @__PURE__ */ React.createElement("span", { "aria-hidden": "true", style: { alignSelf: "center", width: 40, height: 4, borderRadius: 2, background: "var(--nn-outline)", opacity: 0.5 } }),
    title && /* @__PURE__ */ React.createElement("h2", { style: { ...T("title"), margin: 0 } }, title),
    children && /* @__PURE__ */ React.createElement("div", { style: { ...T("body"), display: "flex", flexDirection: "column", gap: 12 } }, children),
    /* @__PURE__ */ React.createElement("div", { style: { display: "flex", flexDirection: "column", gap: 12 } }, actions, /* @__PURE__ */ React.createElement("button", { type: "button", onClick: onClose, style: { width: "100%", minHeight: "var(--nn-touch)", borderRadius: "var(--nn-radius-card)", border: "2px solid var(--nn-outline)", background: "transparent", color: "inherit", cursor: "pointer", ...T("button") } }, closeLabel))
  ));
}
Object.assign(__ds_scope, { Sheet });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/feedback/Sheet.jsx", error: String((e && e.message) || e) }); }

// components/forms/Choice.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function Choice({ options = [], value, onChange, columns = 2, name }) {
  return /* @__PURE__ */ React.createElement("div", { role: "radiogroup", "aria-label": name, style: { display: "grid", gridTemplateColumns: columns === 1 ? "minmax(0,1fr)" : "repeat(auto-fill, minmax(min(100%, max(calc((100% - 12px) / 2), calc(132px * var(--nn-text-scale)))), 1fr))", gap: 12 } }, options.map((o) => {
    const sel = o.value === value;
    return /* @__PURE__ */ React.createElement(
      "button",
      {
        key: o.value,
        type: "button",
        role: "radio",
        "aria-checked": sel,
        onClick: () => onChange && onChange(o.value),
        style: { minHeight: "var(--nn-touch)", borderRadius: "var(--nn-radius-card)", border: (sel ? "var(--nn-stroke-selected)" : "var(--nn-stroke)") + " solid " + (sel ? "var(--nn-tone-edge)" : "var(--nn-edge)"), padding: sel ? 10 : 12, background: sel ? "var(--nn-selected)" : "var(--nn-card)", color: "var(--nn-fg)", display: "flex", flexDirection: "column", alignItems: "center", justifyContent: "center", gap: 4, cursor: "pointer", textAlign: "center" }
      },
      o.drawing,
      /* @__PURE__ */ React.createElement("span", { style: { ...T("body"), fontWeight: sel ? 700 : 400, hyphens: "none" } }, o.label),
      o.hint && /* @__PURE__ */ React.createElement("span", { style: { ...T("help"), color: "var(--nn-fg-secondary)" } }, o.hint),
      /* @__PURE__ */ React.createElement("span", { style: { ...T("help"), fontWeight: 700, color: "var(--nn-on-tone-soft)", visibility: sel ? "visible" : "hidden" } }, "Elegido")
    );
  }));
}
Object.assign(__ds_scope, { Choice });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/forms/Choice.jsx", error: String((e && e.message) || e) }); }

// components/forms/Field.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function Field({ label, value = "", onChange, placeholder, code = false, error, help, inputMode, type = "text", id }) {
  const [focus, setFocus] = React.useState(false);
  const fid = id || React.useId();
  const border = error ? "var(--nn-text-danger)" : focus ? "var(--nn-fill-primary)" : "var(--nn-outline)";
  return /* @__PURE__ */ React.createElement("div", { style: { display: "flex", flexDirection: "column", gap: 8 } }, label && /* @__PURE__ */ React.createElement("label", { htmlFor: fid, style: { ...T("help"), fontWeight: 600, color: "var(--nn-fg)" } }, label), /* @__PURE__ */ React.createElement(
    "input",
    {
      id: fid,
      type,
      value,
      placeholder,
      inputMode: inputMode || (code ? "numeric" : void 0),
      "aria-invalid": !!error,
      onChange: (e) => onChange && onChange(e.target.value),
      onFocus: () => setFocus(true),
      onBlur: () => setFocus(false),
      style: { ...code ? { fontFamily: "var(--nn-font)", fontSize: "var(--nn-code-size)", lineHeight: "var(--nn-code-line)", fontWeight: 700, letterSpacing: ".18em", textAlign: "center" } : T("body"), minHeight: "var(--nn-touch)", width: "100%", boxSizing: "border-box", padding: "8px 16px", borderRadius: "var(--nn-radius-field)", border: "2px solid " + border, boxShadow: focus || error ? "inset 0 0 0 2px " + border : "none", background: "var(--nn-bg)", color: "var(--nn-fg)", outline: "none", fontVariantNumeric: "tabular-nums" }
    }
  ), error && /* @__PURE__ */ React.createElement("p", { role: "alert", style: { ...T("help"), margin: 0, color: "var(--nn-text-danger)", fontWeight: 600 } }, error), help && !error && /* @__PURE__ */ React.createElement("p", { style: { ...T("help"), margin: 0, color: "var(--nn-fg-secondary)" } }, help));
}
Object.assign(__ds_scope, { Field });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/forms/Field.jsx", error: String((e && e.message) || e) }); }

// components/forms/ListRow.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function ListRow({ title, detail, status, mark, trailing, actions, divider = true }) {
  return /* @__PURE__ */ React.createElement("div", { style: { display: "flex", flexDirection: "column", gap: 10, padding: "12px 0", borderBottom: divider ? "2px solid var(--nn-container)" : 0 } }, /* @__PURE__ */ React.createElement("div", { style: { display: "flex", flexWrap: "wrap", alignItems: "center", gap: 12 } }, mark, /* @__PURE__ */ React.createElement("div", { style: { flex: "1 1 calc(130px * var(--nn-text-scale))", minWidth: 0, display: "flex", flexDirection: "column", gap: 4 } }, /* @__PURE__ */ React.createElement("span", { style: { ...T("label"), color: "var(--nn-fg)", hyphens: "none" } }, title), detail && /* @__PURE__ */ React.createElement("span", { style: { ...T("help"), color: "var(--nn-fg-secondary)" } }, detail), status && /* @__PURE__ */ React.createElement("span", { style: { display: "flex", flexWrap: "wrap", gap: 6 } }, status)), trailing && /* @__PURE__ */ React.createElement("div", { style: { marginLeft: "auto", flex: "none" } }, trailing)), actions && actions.length > 0 && /* @__PURE__ */ React.createElement("div", { style: { display: "flex", flexWrap: "wrap", gap: 8 } }, actions.map((a) => /* @__PURE__ */ React.createElement(
    "button",
    {
      key: a.label,
      type: "button",
      onClick: a.onClick,
      disabled: a.disabled,
      style: { ...T("help"), fontWeight: 700, minHeight: "var(--nn-touch)", padding: "8px 16px", borderRadius: "var(--nn-radius-pill)", border: "2px solid " + (a.danger ? "var(--nn-text-danger)" : "var(--nn-tone-edge)"), background: "transparent", color: a.danger ? "var(--nn-text-danger)" : "var(--nn-on-tone-soft)", cursor: a.disabled ? "default" : "pointer", opacity: a.disabled ? 0.4 : 1, textAlign: "center", hyphens: "none", wordBreak: "keep-all" }
    },
    a.label
  ))));
}
Object.assign(__ds_scope, { ListRow });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/forms/ListRow.jsx", error: String((e && e.message) || e) }); }

// components/forms/Section.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function Section({ title, summary, needsLook = false, open = false, onToggle, children }) {
  return /* @__PURE__ */ React.createElement("div", { style: { flex: "none", borderRadius: "var(--nn-radius-card)", background: "var(--nn-card)", border: "2px solid " + (needsLook ? "var(--nn-text-danger)" : "transparent"), overflow: "hidden" } }, /* @__PURE__ */ React.createElement(
    "button",
    {
      type: "button",
      "aria-expanded": open,
      onClick: onToggle,
      style: { width: "100%", minHeight: "var(--nn-quiet-row)", display: "flex", alignItems: "center", gap: 12, padding: "12px 16px", border: 0, background: "transparent", color: "var(--nn-fg)", textAlign: "left", cursor: "pointer" }
    },
    /* @__PURE__ */ React.createElement("span", { style: { flex: 1, minWidth: 0, display: "flex", flexDirection: "column", gap: 2 } }, /* @__PURE__ */ React.createElement("span", { style: { ...T("label"), hyphens: "none" } }, title), summary && /* @__PURE__ */ React.createElement("span", { style: { ...T("help"), color: "var(--nn-fg-secondary)" } }, summary), needsLook && /* @__PURE__ */ React.createElement("span", { style: { ...T("help"), color: "var(--nn-text-danger)", fontWeight: 700 } }, "! Mira esto")),
    /* @__PURE__ */ React.createElement("span", { style: { color: "var(--nn-accent)", display: "inline-flex" } }, /* @__PURE__ */ React.createElement(__ds_scope.Glyph, { name: open ? "chevron-up" : "chevron-down", size: 24 }))
  ), open && /* @__PURE__ */ React.createElement("div", { style: { padding: "4px 16px 16px", display: "flex", flexDirection: "column", gap: 12, borderTop: "2px solid var(--nn-page)" } }, /* @__PURE__ */ React.createElement(__ds_scope.Note.InCard.Provider, { value: true }, children)));
}
Object.assign(__ds_scope, { Section });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/forms/Section.jsx", error: String((e && e.message) || e) }); }

// components/forms/SwitchRow.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function SwitchRow({ title, help, checked = false, onChange, disabled = false, stateWords = ["Apagado", "Encendido"] }) {
  return /* @__PURE__ */ React.createElement(
    "button",
    {
      type: "button",
      role: "switch",
      "aria-checked": checked,
      disabled,
      onClick: () => !disabled && onChange && onChange(!checked),
      style: { width: "100%", minHeight: "var(--nn-touch)", display: "flex", flexWrap: "wrap", alignItems: "center", gap: 12, padding: "6px 0", background: "transparent", border: 0, color: "var(--nn-fg)", textAlign: "left", cursor: disabled ? "default" : "pointer", opacity: disabled ? 0.55 : 1 }
    },
    /* @__PURE__ */ React.createElement("span", { style: { flex: "1 1 calc(150px * var(--nn-text-scale))", minWidth: 0, display: "flex", flexDirection: "column", gap: 4 } }, /* @__PURE__ */ React.createElement("span", { style: { ...T("label"), hyphens: "none" } }, title), help && /* @__PURE__ */ React.createElement("span", { style: { ...T("help"), color: "var(--nn-fg-secondary)" } }, help)),
    /* @__PURE__ */ React.createElement("span", { style: { display: "flex", flexDirection: "column", alignItems: "center", gap: 2, flex: "none", marginLeft: "auto" } }, /* @__PURE__ */ React.createElement("span", { "aria-hidden": "true", style: { width: 60, height: 34, borderRadius: 999, boxSizing: "border-box", padding: 3, display: "flex", alignItems: "center", justifyContent: checked ? "flex-end" : "flex-start", border: "2px solid " + (checked ? "var(--nn-fill-primary)" : "var(--nn-outline)"), background: checked ? "var(--nn-fill-primary)" : "transparent", transition: "background var(--nn-dur) var(--nn-ease)" } }, /* @__PURE__ */ React.createElement("span", { style: { width: 24, height: 24, borderRadius: "50%", background: checked ? "var(--nn-on-primary)" : "var(--nn-outline)" } })), /* @__PURE__ */ React.createElement("span", { style: { fontFamily: "var(--nn-font)", fontSize: "var(--nn-help-size)", lineHeight: "calc(24px*var(--nn-text-scale))", fontWeight: 600, color: "var(--nn-fg)" } }, checked ? stateWords[1] : stateWords[0]))
  );
}
Object.assign(__ds_scope, { SwitchRow });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/forms/SwitchRow.jsx", error: String((e && e.message) || e) }); }

// components/forms/ValueRow.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function ValueRow({ title, value, onClick, status }) {
  return /* @__PURE__ */ React.createElement(
    "button",
    {
      type: "button",
      onClick,
      style: { width: "100%", minHeight: "var(--nn-touch)", display: "flex", flexWrap: "wrap", alignItems: "center", gap: 12, padding: "6px 0", background: "transparent", border: 0, color: "var(--nn-fg)", textAlign: "left", cursor: "pointer" }
    },
    /* @__PURE__ */ React.createElement("span", { style: { flex: "1 1 calc(150px * var(--nn-text-scale))", minWidth: 0, display: "flex", flexDirection: "column", gap: 2 } }, /* @__PURE__ */ React.createElement("span", { style: { ...T("label"), hyphens: "none" } }, title), value && /* @__PURE__ */ React.createElement("span", { style: { ...T("help"), color: "var(--nn-fg-secondary)" } }, value)),
    /* @__PURE__ */ React.createElement("span", { style: { marginLeft: "auto", display: "flex", alignItems: "center", gap: 12, flex: "none" } }, status, /* @__PURE__ */ React.createElement("span", { style: { color: "var(--nn-accent)", display: "inline-flex" } }, /* @__PURE__ */ React.createElement(__ds_scope.Glyph, { name: "chevron-right", size: 24 })))
  );
}
Object.assign(__ds_scope, { ValueRow });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/forms/ValueRow.jsx", error: String((e && e.message) || e) }); }

// components/home/Backdrop.jsx
try { (() => {
function Backdrop({ src, placeholder = false }) {
  if (src) return /* @__PURE__ */ React.createElement("img", { src, alt: "", style: { position: "absolute", inset: 0, width: "100%", height: "100%", objectFit: "cover" } });
  if (placeholder) {
    return /* @__PURE__ */ React.createElement("div", { "aria-hidden": "true", style: { position: "absolute", inset: 0, background: "repeating-linear-gradient(135deg, #8A9A8C 0 14px, #829385 14px 28px)", display: "flex", alignItems: "flex-end", justifyContent: "flex-end", padding: 8 } }, /* @__PURE__ */ React.createElement("span", { style: { fontFamily: "ui-monospace, monospace", fontSize: 11, color: "#FFFCF5", background: "rgba(15,27,46,.55)", padding: "2px 6px", borderRadius: 4 } }, "foto local del familiar"));
  }
  return /* @__PURE__ */ React.createElement("div", { "aria-hidden": "true", style: { position: "absolute", inset: 0, background: "var(--nn-bg)" } });
}
Object.assign(__ds_scope, { Backdrop });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/home/Backdrop.jsx", error: String((e && e.message) || e) }); }

// components/home/Clock.jsx
try { (() => {
function Clock({ time = "10:42", weekday = "Jueves", date = "24 de diciembre", onPhoto = false, size = "large", status }) {
  const big = size === "large";
  const timeSize = `min(${big ? "var(--nn-clock-size)" : "calc(56px*var(--nn-text-scale))"}, ${big ? 30 : 22}cqi)`;
  const inner = /* @__PURE__ */ React.createElement("div", { style: { display: "flex", flexDirection: "column", alignItems: "center", textAlign: "center", padding: onPhoto ? 0 : "8px 8px 4px" } }, /* @__PURE__ */ React.createElement("span", { style: { fontFamily: "var(--nn-font)", fontWeight: "var(--nn-clock-weight)", fontSize: timeSize, lineHeight: 1.05, color: "var(--nn-fg)", fontVariantNumeric: "tabular-nums", letterSpacing: "var(--nn-clock-tracking)", whiteSpace: "nowrap" } }, time), /* @__PURE__ */ React.createElement("span", { style: { fontFamily: "var(--nn-font)", fontWeight: "var(--nn-weekday-weight)", fontSize: "var(--nn-weekday-size)", lineHeight: "var(--nn-weekday-line)", color: "var(--nn-accent)" } }, weekday), /* @__PURE__ */ React.createElement("span", { style: { fontFamily: "var(--nn-font)", fontWeight: "var(--nn-date-weight)", fontSize: "var(--nn-date-size)", lineHeight: "var(--nn-date-line)", color: "var(--nn-fg-secondary)" } }, date), status);
  return /* @__PURE__ */ React.createElement("div", { style: { containerType: "inline-size", width: "100%", display: "flex", justifyContent: "center" } }, onPhoto ? /* @__PURE__ */ React.createElement("div", { style: { background: "var(--nn-bg)", borderRadius: "var(--nn-radius-card)", padding: "8px 16px", maxWidth: "100%", boxSizing: "border-box" } }, inner) : inner);
}
Object.assign(__ds_scope, { Clock });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/home/Clock.jsx", error: String((e && e.message) || e) }); }

// components/home/Dock.jsx
try { (() => {
function Dock({ children, columns = 4, dragging = false, onPhoto = false, clean = false }) {
  return /* @__PURE__ */ React.createElement(
    "div",
    {
      role: "group",
      "aria-label": "Fijas",
      style: { display: "grid", gridTemplateColumns: `repeat(${columns}, minmax(0,1fr))`, gap: 8, padding: 8, borderRadius: "var(--nn-radius-card)", background: clean && !dragging ? "transparent" : onPhoto ? "var(--nn-bg)" : "var(--nn-container)", border: "2px " + (dragging ? "dashed var(--nn-fill-primary)" : "solid transparent"), transition: "border-color var(--nn-dur) var(--nn-ease)" }
    },
    children
  );
}
Object.assign(__ds_scope, { Dock });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/home/Dock.jsx", error: String((e && e.message) || e) }); }

// components/home/HomeIcon.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function HomeIcon({ label, glyph, letter, src, tone = "primary", size = 64, onPhoto = false, lifted = false, ghost = false, badge = 0, badgeLabel, clean = false, onClick, onPointerDown }) {
  const markSize = clean ? 52 : size;
  return /* @__PURE__ */ React.createElement(
    "button",
    {
      type: "button",
      onClick,
      onPointerDown,
      "aria-label": badge > 0 && badgeLabel ? label + ", " + badgeLabel : void 0,
      style: { minHeight: "var(--nn-touch)", width: "100%", padding: "4px 0", background: "transparent", border: 0, display: "flex", flexDirection: "column", alignItems: "center", gap: 4, cursor: "pointer", color: "var(--nn-fg)", opacity: ghost ? 0.25 : 1, transform: lifted ? "scale(1.08) translateY(-4px)" : "none", filter: lifted ? "drop-shadow(0 8px 12px rgba(20,33,61,.28))" : "none", transition: "transform var(--nn-dur) var(--nn-ease)", touchAction: "none", WebkitTapHighlightColor: "transparent" }
    },
    /* @__PURE__ */ React.createElement("span", { style: { position: "relative", display: "inline-flex" } }, /* @__PURE__ */ React.createElement(__ds_scope.AppMark, { glyph, letter: letter || label, src, size: markSize, round: true, tone: glyph && tone !== "quiet" && tone !== "plain" ? tone : void 0, outlined: !glyph || tone === "quiet" || tone === "plain" }), /* @__PURE__ */ React.createElement(__ds_scope.Badge, { count: badge, style: { position: "absolute", top: -4, right: -10 } })),
    /* @__PURE__ */ React.createElement("span", { style: { ...T("iconname"), ...clean ? { fontSize: "calc(18px*var(--nn-text-scale))", lineHeight: 1.2, fontWeight: 600 } : {}, textAlign: "center", hyphens: "none", wordBreak: "keep-all", overflowWrap: "normal", ...onPhoto ? { background: "var(--nn-bg)", borderRadius: "var(--nn-radius-label)", padding: "2px 6px" } : {} } }, label)
  );
}
Object.assign(__ds_scope, { HomeIcon });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/home/HomeIcon.jsx", error: String((e && e.message) || e) }); }

// components/home/PageDots.jsx
try { (() => {
function PageDots({ count = 1, active = 0, onSelect, marks = {} }) {
  if (count < 2) return null;
  const pages = Array.from({ length: count });
  return /* @__PURE__ */ React.createElement("div", { style: { position: "relative", height: "var(--nn-touch)" } }, /* @__PURE__ */ React.createElement("div", { style: { position: "absolute", inset: 0, display: "grid", gridTemplateColumns: `repeat(${count}, 1fr)` } }, pages.map((_, i) => /* @__PURE__ */ React.createElement(
    "button",
    {
      key: i,
      type: "button",
      "aria-label": marks[i] ? marks[i].label : `Pantalla ${i + 1} de ${count}`,
      "aria-current": i === active ? "page" : void 0,
      onClick: () => onSelect && onSelect(i),
      style: { background: "transparent", border: 0, cursor: "pointer", minWidth: "var(--nn-touch)" }
    }
  ))), /* @__PURE__ */ React.createElement("div", { "aria-hidden": "true", style: { position: "absolute", inset: 0, display: "flex", alignItems: "center", justifyContent: "center", gap: 12, pointerEvents: "none" } }, pages.map((_, i) => marks[i] ? /* @__PURE__ */ React.createElement("span", { key: i, style: { display: "inline-flex", color: i === active ? "var(--nn-fg)" : "var(--nn-fg-secondary)" } }, /* @__PURE__ */ React.createElement(__ds_scope.Glyph, { name: marks[i].glyph, size: 16 })) : /* @__PURE__ */ React.createElement("span", { key: i, style: { width: i === active ? 24 : 8, height: 8, borderRadius: 4, background: i === active ? "var(--nn-fg)" : "var(--nn-fg-secondary)", transition: "width var(--nn-dur) var(--nn-ease), background var(--nn-dur) var(--nn-ease)" } }))));
}
Object.assign(__ds_scope, { PageDots });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/home/PageDots.jsx", error: String((e && e.message) || e) }); }

// components/home/Slot.jsx
try { (() => {
function Slot({ height = 96, active = false, label }) {
  return /* @__PURE__ */ React.createElement("div", { "aria-label": label || "Lugar vac\xEDo", style: { height, borderRadius: "var(--nn-radius-icon)", border: "2px dashed " + (active ? "var(--nn-fill-primary)" : "var(--nn-outline)"), background: active ? "var(--nn-selected)" : "transparent", boxSizing: "border-box" } });
}
Object.assign(__ds_scope, { Slot });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/home/Slot.jsx", error: String((e && e.message) || e) }); }

// components/home/Tile.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function usePress() {
  const [p, setP] = React.useState(false);
  return [p, { onPointerDown: () => setP(true), onPointerUp: () => setP(false), onPointerLeave: () => setP(false), onPointerCancel: () => setP(false) }];
}
function Tile({ label, tone = "primary", size = "half", glyph, letter, src, status, badge = 0, badgeLabel, onClick }) {
  const spoken = badge > 0 && badgeLabel ? label + ", " + badgeLabel : void 0;
  const [pressed, press] = usePress();
  const quiet = tone === "quiet";
  const look = {
    primary: { bg: "var(--nn-tone)", fg: "var(--nn-on-tone)", edge: "var(--nn-tone-edge)", mark: "medal" },
    action: { bg: "var(--nn-fill-action)", fg: "var(--nn-on-action)", edge: "var(--nn-fill-action)", mark: "on-action" },
    danger: { bg: "var(--nn-fill-danger)", fg: "var(--nn-on-danger)", edge: "var(--nn-fill-danger)", mark: "on-danger" },
    warning: { bg: "var(--nn-note-warn-bg)", fg: "var(--nn-note-warn-fg)", edge: "var(--nn-edge)", mark: "warning" },
    quiet: { bg: "var(--nn-bg)", fg: "var(--nn-fg)", edge: "var(--nn-edge)", mark: null }
  }[tone];
  const row = size !== "half";
  const compact = size === "row" || quiet;
  const pressLayer = pressed ? "inset 0 0 0 999px rgba(20,33,61,.16)" : "none";
  if (compact) {
    return /* @__PURE__ */ React.createElement(
      "button",
      {
        type: "button",
        onClick,
        ...press,
        "aria-label": spoken,
        style: { gridColumn: "1 / -1", width: "100%", minHeight: "var(--nn-quiet-row)", borderRadius: "var(--nn-radius-row)", background: look.bg, color: look.fg, border: "2px solid " + look.edge, padding: "8px 16px", display: "flex", alignItems: "center", gap: 16, cursor: "pointer", textAlign: "left", boxShadow: pressLayer, transition: "box-shadow var(--nn-dur-fast) var(--nn-ease)", WebkitTapHighlightColor: "transparent" }
      },
      quiet ? /* @__PURE__ */ React.createElement("span", { style: { color: "var(--nn-accent)", display: "inline-flex" } }, /* @__PURE__ */ React.createElement(__ds_scope.Glyph, { name: glyph || "help", size: 28 })) : /* @__PURE__ */ React.createElement(__ds_scope.AppMark, { glyph, letter: letter || label, src, size: 40, round: true, tone: look.mark }),
      /* @__PURE__ */ React.createElement("span", { style: { flex: 1, minWidth: 0, display: "flex", flexDirection: "column", gap: 2 } }, /* @__PURE__ */ React.createElement("span", { style: { ...T("button"), fontWeight: 600, hyphens: "none", overflowWrap: "normal", wordBreak: "keep-all" } }, label), status && /* @__PURE__ */ React.createElement("span", { style: { ...T("help"), color: "var(--nn-fg-secondary)" } }, status)),
      /* @__PURE__ */ React.createElement(__ds_scope.Badge, { count: badge }),
      /* @__PURE__ */ React.createElement("span", { style: { color: "var(--nn-fg-secondary)", display: "inline-flex" } }, /* @__PURE__ */ React.createElement(__ds_scope.Glyph, { name: "chevron-right", size: 24 }))
    );
  }
  return /* @__PURE__ */ React.createElement(
    "button",
    {
      type: "button",
      onClick,
      ...press,
      "aria-label": spoken,
      style: { gridColumn: row ? "1 / -1" : void 0, minHeight: row ? 96 : "var(--nn-tile-min)", width: "100%", borderRadius: "var(--nn-radius-tile)", background: look.bg, color: look.fg, border: "2px solid " + look.edge, padding: 16, display: "flex", flexDirection: row ? "row" : "column", alignItems: "center", justifyContent: row ? "flex-start" : "center", gap: row ? 16 : 12, cursor: "pointer", textAlign: row ? "left" : "center", boxShadow: pressLayer, transition: "box-shadow var(--nn-dur-fast) var(--nn-ease)", WebkitTapHighlightColor: "transparent" }
    },
    /* @__PURE__ */ React.createElement("span", { style: { position: "relative", display: "inline-flex" } }, /* @__PURE__ */ React.createElement(__ds_scope.AppMark, { glyph, letter: letter || label, src, size: 48, round: true, tone: look.mark }), /* @__PURE__ */ React.createElement(__ds_scope.Badge, { count: badge, style: { position: "absolute", top: -8, right: -14 } })),
    /* @__PURE__ */ React.createElement("span", { style: { display: "flex", flexDirection: "column", gap: 2, minWidth: 0 } }, /* @__PURE__ */ React.createElement("span", { style: { ...T("button"), hyphens: "none", overflowWrap: "normal", wordBreak: "keep-all", textWrap: "balance" } }, label), status && /* @__PURE__ */ React.createElement("span", { style: { ...T("help"), fontWeight: 600 } }, status))
  );
}
Object.assign(__ds_scope, { Tile });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/home/Tile.jsx", error: String((e && e.message) || e) }); }

// components/pin/Code.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function Code({ value = "", groupSize = 4, label, framed = true }) {
  const clean = value.replace(/\s+/g, "");
  const groups = clean.match(new RegExp(".{1," + groupSize + "}", "g")) || [];
  return /* @__PURE__ */ React.createElement("figure", { "aria-label": (label ? label + ": " : "") + clean.split("").join(" "), style: { margin: 0, padding: framed ? "20px 16px" : 0, borderRadius: "var(--nn-radius-card)", background: framed ? "var(--nn-raised)" : "transparent", border: framed ? "2px dashed var(--nn-outline)" : 0, display: "flex", flexDirection: "column", alignItems: "center", gap: 8 } }, label && /* @__PURE__ */ React.createElement("figcaption", { style: { ...T("help"), color: "var(--nn-fg-secondary)" } }, label), groups.map((g, i) => /* @__PURE__ */ React.createElement("span", { key: i, "aria-hidden": "true", style: { fontFamily: "var(--nn-font)", fontSize: "var(--nn-code-size)", lineHeight: "var(--nn-code-line)", fontWeight: 700, letterSpacing: "var(--nn-code-tracking)", fontVariantNumeric: "tabular-nums", color: "var(--nn-fg)", whiteSpace: "nowrap" } }, g)));
}
Object.assign(__ds_scope, { Code });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/pin/Code.jsx", error: String((e && e.message) || e) }); }

// components/pin/Keypad.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function Keypad({ onDigit, onDelete, disabled = false }) {
  const key = (label, onClick, wide, aria) => /* @__PURE__ */ React.createElement(
    "button",
    {
      key: label,
      type: "button",
      "aria-label": aria || label,
      disabled,
      onClick,
      style: { gridColumn: wide ? "span 1" : void 0, height: "var(--nn-key)", borderRadius: "var(--nn-radius-icon)", border: "2px solid var(--nn-outline)", background: "var(--nn-bg)", color: "var(--nn-fg)", cursor: "pointer", fontFamily: "var(--nn-font)", fontWeight: 700, fontSize: /\d/.test(label) ? "var(--nn-key-size)" : "min(var(--nn-button-size), 26px)", fontVariantNumeric: "tabular-nums", WebkitTapHighlightColor: "transparent" },
      onPointerDown: (e) => e.currentTarget.style.background = "var(--nn-container)",
      onPointerUp: (e) => e.currentTarget.style.background = "var(--nn-bg)",
      onPointerLeave: (e) => e.currentTarget.style.background = "var(--nn-bg)"
    },
    label
  );
  const d = (n) => key(String(n), () => onDigit && onDigit(String(n)));
  return /* @__PURE__ */ React.createElement("div", { style: { display: "grid", gridTemplateColumns: "repeat(3, minmax(0,1fr))", gap: 8 } }, [1, 2, 3, 4, 5, 6, 7, 8, 9].map(d), key("Borrar", onDelete, false, "Borrar un d\xEDgito"), d(0), /* @__PURE__ */ React.createElement("span", null));
}
Object.assign(__ds_scope, { Keypad });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/pin/Keypad.jsx", error: String((e && e.message) || e) }); }

// components/pin/PinMask.jsx
try { (() => {
function PinMask({ length = 4, filled = 0, error = false }) {
  return /* @__PURE__ */ React.createElement("div", { role: "status", "aria-live": "polite", "aria-label": `D\xEDgitos ingresados: ${filled} de ${length}`, style: { display: "flex", justifyContent: "center", gap: 16 } }, Array.from({ length }).map((_, i) => {
    const on = i < filled;
    return /* @__PURE__ */ React.createElement("span", { key: i, "aria-hidden": "true", style: { width: 56, height: 56, borderRadius: "var(--nn-radius-field)", border: "2px solid " + (error ? "var(--nn-text-danger)" : on ? "var(--nn-fg)" : "var(--nn-outline)"), display: "inline-flex", alignItems: "center", justifyContent: "center", background: on ? "var(--nn-container)" : "transparent" } }, /* @__PURE__ */ React.createElement("span", { style: { width: 20, height: 20, borderRadius: "50%", background: on ? "var(--nn-fg)" : "transparent", border: on ? 0 : "2px dashed var(--nn-outline)" } }));
  }));
}
Object.assign(__ds_scope, { PinMask });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/pin/PinMask.jsx", error: String((e && e.message) || e) }); }

// components/pin/QrBlock.jsx
try { (() => {
function QrBlock({ secret = "", qrSrc }) {
  return /* @__PURE__ */ React.createElement("div", { style: { display: "flex", flexDirection: "column", alignItems: "center", gap: 16 } }, /* @__PURE__ */ React.createElement(
    "div",
    {
      role: "img",
      "aria-label": "Cuadrado del emparejamiento. Las letras tambi\xE9n est\xE1n escritas abajo.",
      style: { width: "var(--nn-qr)", height: "var(--nn-qr)", boxSizing: "border-box", borderRadius: "var(--nn-radius-field)", background: "#FFFFFF", border: "2px solid var(--nn-outline)", display: "flex", alignItems: "center", justifyContent: "center", padding: 16 }
    },
    qrSrc ? /* @__PURE__ */ React.createElement("img", { src: qrSrc, alt: "", style: { width: "100%", height: "100%", imageRendering: "pixelated" } }) : /* @__PURE__ */ React.createElement("span", { style: { fontFamily: "var(--nn-font)", fontSize: 18, color: "#43506B", textAlign: "center" } }, "C\xF3digo QR", /* @__PURE__ */ React.createElement("br", null), "240 \xD7 240")
  ), /* @__PURE__ */ React.createElement(__ds_scope.Code, { value: secret, groupSize: 4, framed: false }));
}
Object.assign(__ds_scope, { QrBlock });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/pin/QrBlock.jsx", error: String((e && e.message) || e) }); }

// components/shells/Notification.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function Notification({ title, text, level, actions = [], time = "ahora", onClick }) {
  const lv = { verde: ["#DDF1E6", "#09623A", "Esperada"], amarillo: ["#FFF4D6", "#14213D", "Aviso"], naranja: ["#FFE3CC", "#7A3300", "Alerta"], rojo: ["#FBEAEA", "#A61B1B", "Riesgo"] }[level];
  return /* @__PURE__ */ React.createElement("div", { onClick, style: { background: "var(--nn-raised)", color: "var(--nn-on-raised)", borderRadius: 24, padding: 16, boxShadow: "var(--nn-elevation-raised)", display: "flex", flexDirection: "column", gap: 8, cursor: onClick ? "pointer" : "default" } }, /* @__PURE__ */ React.createElement("div", { style: { display: "flex", alignItems: "center", gap: 8, fontFamily: "var(--nn-font)", fontSize: 16, lineHeight: "20px", color: "var(--nn-fg-secondary)" } }, /* @__PURE__ */ React.createElement("span", { style: { width: 24, height: 24, borderRadius: "50%", background: "var(--nn-navy)", color: "var(--nn-cream)", display: "inline-flex", alignItems: "center", justifyContent: "center" } }, /* @__PURE__ */ React.createElement(__ds_scope.Glyph, { name: "shield", size: 14 })), /* @__PURE__ */ React.createElement("span", null, "Nonno \xB7 ", time), lv && /* @__PURE__ */ React.createElement("span", { style: { marginLeft: "auto", background: lv[0], color: lv[1], borderRadius: 8, padding: "2px 10px", fontWeight: 700 } }, lv[2])), /* @__PURE__ */ React.createElement("div", { style: { ...T("help"), fontWeight: 700, color: "var(--nn-on-raised)" } }, title), text && /* @__PURE__ */ React.createElement("div", { style: { ...T("help"), color: "var(--nn-on-raised)" } }, text), actions.length > 0 && /* @__PURE__ */ React.createElement("div", { style: { display: "flex", gap: 8, marginTop: 4 } }, actions.slice(0, 2).map((a, i) => /* @__PURE__ */ React.createElement(
    "button",
    {
      key: a.label,
      type: "button",
      onClick: (e) => {
        e.stopPropagation();
        a.onClick && a.onClick();
      },
      style: { flex: 1, minHeight: "var(--nn-touch)", borderRadius: "var(--nn-radius-pill)", border: "2px solid " + (i === 0 ? "transparent" : "var(--nn-outline)"), background: i === 0 ? "var(--nn-container)" : "transparent", color: "var(--nn-on-raised)", fontFamily: "var(--nn-font)", fontWeight: 700, fontSize: 18, lineHeight: "22px", cursor: "pointer", padding: "6px 10px", whiteSpace: "nowrap" }
    },
    a.label
  ))));
}
Object.assign(__ds_scope, { Notification });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/shells/Notification.jsx", error: String((e && e.message) || e) }); }

// components/shells/Screen.jsx
try { (() => {
function Screen({ onBack, backLabel, footer, children, gap = 16, ground = "bg" }) {
  const g = ground === "page" ? "var(--nn-page)" : "var(--nn-bg)";
  return /* @__PURE__ */ React.createElement("div", { style: { height: "100%", display: "flex", flexDirection: "column", background: g, color: "var(--nn-fg)", fontFamily: "var(--nn-font)" } }, onBack && /* @__PURE__ */ React.createElement("div", { style: { padding: "16px 16px 0", flex: "none" } }, /* @__PURE__ */ React.createElement(__ds_scope.BackButton, { onClick: onBack, label: backLabel })), /* @__PURE__ */ React.createElement("div", { style: { flex: 1, minHeight: 0, overflowY: "auto", padding: "16px 16px", display: "flex", flexDirection: "column", gap } }, children), footer && /* @__PURE__ */ React.createElement("div", { style: { flex: "none", padding: "12px 16px 16px", display: "flex", flexDirection: "column", gap: 12, borderTop: "2px solid var(--nn-container)", background: g } }, footer));
}
Object.assign(__ds_scope, { Screen });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/shells/Screen.jsx", error: String((e && e.message) || e) }); }

// components/text/Body.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function Body({ children, align = "start", strong = false }) {
  return /* @__PURE__ */ React.createElement("p", { style: { ...T("body"), fontWeight: strong ? 700 : 400, margin: 0, color: "var(--nn-fg)", textAlign: align === "center" ? "center" : "left", textWrap: "pretty", hyphens: "none" } }, children);
}
Object.assign(__ds_scope, { Body });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/text/Body.jsx", error: String((e && e.message) || e) }); }

// components/text/Help.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function Help({ children, tone = "secondary", align = "start" }) {
  const color = { secondary: "var(--nn-fg-secondary)", danger: "var(--nn-text-danger)", ok: "var(--nn-text-ok)", default: "var(--nn-fg)" }[tone];
  return /* @__PURE__ */ React.createElement("p", { style: { ...T("help"), margin: 0, color, textAlign: align === "center" ? "center" : "left", textWrap: "pretty", hyphens: "none" } }, children);
}
Object.assign(__ds_scope, { Help });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/text/Help.jsx", error: String((e && e.message) || e) }); }

// components/text/ScreenHeader.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function ScreenHeader({ children, align = "start", eyebrow }) {
  return /* @__PURE__ */ React.createElement("div", { style: { display: "flex", flexDirection: "column", gap: 4, textAlign: align === "center" ? "center" : "left" } }, eyebrow && /* @__PURE__ */ React.createElement("div", { style: { ...T("help"), color: "var(--nn-fg-secondary)" } }, eyebrow), /* @__PURE__ */ React.createElement("h1", { style: { ...T("title"), margin: 0, color: "var(--nn-fg)", textWrap: "balance", hyphens: "none" } }, children));
}
Object.assign(__ds_scope, { ScreenHeader });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/text/ScreenHeader.jsx", error: String((e && e.message) || e) }); }

// components/forms/FeatureToggle.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function FeatureToggle({ title, note, example, kind = "switch", checked = false, onChange, options = [], value, columns = 1, preview }) {
  const [shownOn, setShownOn] = React.useState(true);
  const frame = /* @__PURE__ */ React.createElement(React.Fragment, null, /* @__PURE__ */ React.createElement("span", { style: { ...T("help"), fontWeight: 700, color: "var(--nn-fg)" } }, "As\xED se ve"), /* @__PURE__ */ React.createElement("div", { role: "img", "aria-label": "As\xED se ve. " + (example || note || ""), style: { border: "2px solid var(--nn-outline)", borderRadius: "var(--nn-radius-card)", background: "var(--nn-bg)", padding: 16 } }, preview && preview(kind === "switch" ? shownOn : value)));
  return /* @__PURE__ */ React.createElement("div", { style: { display: "flex", flexDirection: "column", gap: 12 } }, kind === "switch" ? /* @__PURE__ */ React.createElement(__ds_scope.SwitchRow, { title, checked, onChange }) : title && /* @__PURE__ */ React.createElement("span", { style: { ...T("label"), color: "var(--nn-fg)" } }, title), note && /* @__PURE__ */ React.createElement(__ds_scope.Note, null, note), kind === "choice" && /* @__PURE__ */ React.createElement(__ds_scope.Choice, { options, value, onChange, columns }), frame, kind === "switch" && /* @__PURE__ */ React.createElement(__ds_scope.Choice, { options: [{ value: "on", label: "Encendido" }, { value: "off", label: "Apagado" }], value: shownOn ? "on" : "off", onChange: (v) => setShownOn(v === "on") }));
}
Object.assign(__ds_scope, { FeatureToggle });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/forms/FeatureToggle.jsx", error: String((e && e.message) || e) }); }

// components/home/DynamicHeader.jsx
try { (() => {
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
function DynamicHeader({ time = "10:42", weekday = "Jueves", date = "24 de diciembre", size = "large", onPhoto = false, notice, timeAt = "top", reserve = { title: "Tu tel\xE9fono est\xE1 en silencio.", action: "Activar el sonido" } }) {
  const cell = { gridArea: "1 / 1" };
  const clock = /* @__PURE__ */ React.createElement(__ds_scope.Clock, { time, weekday, date, size, onPhoto });
  const hidden = { ...cell, visibility: "hidden" };
  const withNotice = (n) => {
    const card = /* @__PURE__ */ React.createElement("div", { role: "note", style: { flex: 1, minWidth: 0, background: "var(--nn-note-warn-bg)", color: "var(--nn-note-warn-fg)", border: "2px solid var(--nn-edge)", borderRadius: "var(--nn-radius-card)", padding: 12, display: "flex", flexDirection: "column", gap: 8, boxSizing: "border-box" } }, /* @__PURE__ */ React.createElement("div", { style: { display: "flex", gap: 12, alignItems: "flex-start" } }, /* @__PURE__ */ React.createElement("span", { "aria-hidden": "true", style: { width: "var(--nn-mark)", height: "var(--nn-mark)", flex: "none", borderRadius: "50%", background: "var(--nn-note-warn-mark)", color: "var(--nn-navy)", display: "inline-flex", alignItems: "center", justifyContent: "center", fontFamily: "var(--nn-font)", fontWeight: 800, fontSize: 20, lineHeight: 1 } }, "!"), /* @__PURE__ */ React.createElement("p", { style: { ...T("button"), margin: 0, textWrap: "pretty", hyphens: "none" } }, n.title)), n.action && /* @__PURE__ */ React.createElement(
      "button",
      {
        type: "button",
        onClick: n.onAction,
        style: { ...T("button"), alignSelf: "stretch", minHeight: "var(--nn-touch)", padding: "8px 20px", borderRadius: "var(--nn-radius-pill)", border: 0, background: "var(--nn-fill-primary)", color: "var(--nn-on-primary)", cursor: "pointer", hyphens: "none", wordBreak: "keep-all" }
      },
      n.action
    ));
    const shortTime = /* @__PURE__ */ React.createElement("span", { style: { ...T("button"), color: "var(--nn-fg)", fontVariantNumeric: "tabular-nums", whiteSpace: "nowrap" } }, time, /* @__PURE__ */ React.createElement("span", { style: { color: "var(--nn-accent)", fontWeight: "var(--nn-weekday-weight)" } }, " \xB7 ", weekday));
    const sideTime = /* @__PURE__ */ React.createElement("div", { style: { flex: "none", display: "flex", flexDirection: "column", alignItems: "center", justifyContent: "center", minWidth: 84 } }, /* @__PURE__ */ React.createElement("span", { style: { fontFamily: "var(--nn-font)", fontWeight: "var(--nn-clock-weight)", fontSize: "calc(40px*var(--nn-text-scale))", lineHeight: 1.05, letterSpacing: "var(--nn-clock-tracking)", color: "var(--nn-fg)", fontVariantNumeric: "tabular-nums", whiteSpace: "nowrap" } }, time), /* @__PURE__ */ React.createElement("span", { style: { fontFamily: "var(--nn-font)", fontWeight: "var(--nn-weekday-weight)", fontSize: "var(--nn-date-size)", lineHeight: "var(--nn-date-line)", color: "var(--nn-accent)" } }, weekday));
    return timeAt === "side" ? /* @__PURE__ */ React.createElement("div", { style: { display: "flex", gap: 12, alignItems: "stretch" } }, sideTime, card) : /* @__PURE__ */ React.createElement("div", { style: { display: "flex", flexDirection: "column", alignItems: "center", gap: 4 } }, shortTime, card);
  };
  return /* @__PURE__ */ React.createElement("div", { style: { display: "grid", alignItems: "start" } }, /* @__PURE__ */ React.createElement("div", { style: notice ? hidden : cell, "aria-hidden": notice ? "true" : void 0 }, clock), /* @__PURE__ */ React.createElement("div", { style: hidden, "aria-hidden": "true" }, withNotice(reserve)), notice && /* @__PURE__ */ React.createElement("div", { style: cell }, withNotice(notice)));
}
Object.assign(__ds_scope, { DynamicHeader });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/home/DynamicHeader.jsx", error: String((e && e.message) || e) }); }

// components/feedback/Badge.jsx
try { (() => {
function Badge({ count, style }) {
  if (!count || count < 1) return null;
  return /* @__PURE__ */ React.createElement(
    "span",
    {
      "aria-hidden": "true",
      style: { minWidth: 30, height: 30, padding: "0 8px", boxSizing: "border-box", borderRadius: 15, background: "var(--nn-fill-danger)", color: "var(--nn-on-danger)", boxShadow: "0 0 0 3px var(--nn-bg)", display: "inline-flex", alignItems: "center", justifyContent: "center", fontFamily: "var(--nn-font)", fontWeight: 700, fontSize: 18, lineHeight: 1, fontVariantNumeric: "tabular-nums", flex: "none", ...style }
    },
    count > 9 ? "9+" : count
  );
}
Object.assign(__ds_scope, { Badge });
})(); } catch (e) { __ds_ns.__errors.push({ path: "components/feedback/Badge.jsx", error: String((e && e.message) || e) }); }

// ui_kits/nonno-app/HelperScreens.jsx
try { (() => {
const NNf = window.NonnoLauncherDesignSystem_71753f;
const F = { ...NNf };
const Label = ({ children }) => /* @__PURE__ */ React.createElement("div", { style: { font: "700 var(--nn-help-size)/var(--nn-help-line) var(--nn-font)", color: "var(--nn-fg)", marginTop: 8 } }, children);
function PinScreen({ v, setV, back, replace, go }) {
  const [pin, setPin] = React.useState("");
  const [code, setCode] = React.useState("");
  React.useEffect(() => {
    setPin("");
  }, [v]);
  const add = (d) => setPin((p) => (p + d).slice(0, 4));
  const del = () => setPin((p) => p.slice(0, -1));
  if (v === "recovery") {
    return /* @__PURE__ */ React.createElement(F.Screen, { onBack: back, footer: /* @__PURE__ */ React.createElement(F.Button, { onClick: () => replace("S-HELP") }, "Ya lo anot\xE9") }, /* @__PURE__ */ React.createElement(F.ScreenHeader, { align: "center" }, "Anota este c\xF3digo"), /* @__PURE__ */ React.createElement(F.Body, { align: "center" }, "Si olvidas el PIN, este c\xF3digo permite elegir otro. Se muestra una sola vez."), /* @__PURE__ */ React.createElement(F.Code, { label: "C\xF3digo de recuperaci\xF3n", value: "48210937" }), /* @__PURE__ */ React.createElement(F.Help, { align: "center" }, "Escr\xEDbelo en papel y gu\xE1rdalo con tu familiar. No le saques foto."));
  }
  if (v === "forgot") {
    return /* @__PURE__ */ React.createElement(F.Screen, { onBack: () => setV("enter"), footer: /* @__PURE__ */ React.createElement(F.Button, { onClick: () => setV("choose") }, "Continuar") }, /* @__PURE__ */ React.createElement(F.ScreenHeader, { align: "center" }, "Escribe el c\xF3digo de recuperaci\xF3n"), /* @__PURE__ */ React.createElement(F.Body, { align: "center" }, "Son los 8 d\xEDgitos que anotaste al elegir el PIN."), /* @__PURE__ */ React.createElement(F.Field, { code: true, value: code, onChange: setCode, label: "C\xF3digo de 8 d\xEDgitos" }), /* @__PURE__ */ React.createElement(F.Note, { tone: "info", limit: "Esta pantalla no borra nada." }, "Si tambi\xE9n lo perdiste: abre Ajustes de Android, luego Aplicaciones, Nonno, Almacenamiento, y borra el almacenamiento. Eso elimina los datos de Nonno en este tel\xE9fono."));
  }
  const t = {
    choose: ["Elige un PIN", "El\xEDgelo con tu familiar. Lo necesitas para abrir Ayuda."],
    confirm: ["Escribe el PIN otra vez", "Escribe el mismo PIN una vez m\xE1s."],
    mismatch: ["Elige un PIN", "Esos PIN no coinciden. Empieza de nuevo."],
    enter: ["Ingresa tu PIN", "Solo t\xFA y tu familiar de confianza lo conocen."],
    wrong: ["Ingresa tu PIN", "Ese PIN no es correcto. Espera 30 segundos y vuelve a probar."]
  }[v];
  const err = v === "mismatch" || v === "wrong";
  const next = () => {
    if (pin.length < 4) return;
    if (v === "choose" || v === "mismatch") return setV("confirm");
    if (v === "confirm") return setV("recovery");
    if (pin === "0000") return setV("wrong");
    replace("S-HELP");
  };
  const entering = v === "enter" || v === "wrong";
  return /* @__PURE__ */ React.createElement(F.Screen, { onBack: back, footer: /* @__PURE__ */ React.createElement(F.Button, { disabled: pin.length < 4, onClick: next }, "Continuar") }, /* @__PURE__ */ React.createElement(F.ScreenHeader, { align: "center" }, t[0]), err ? /* @__PURE__ */ React.createElement(F.Help, { tone: "danger", align: "center" }, t[1]) : /* @__PURE__ */ React.createElement(F.Body, { align: "center" }, t[1]), (v === "choose" || v === "mismatch") && /* @__PURE__ */ React.createElement(F.Note, { tone: "warn" }, "No hay PIN de f\xE1brica. Este PIN vive solo en este tel\xE9fono."), /* @__PURE__ */ React.createElement(F.PinMask, { filled: pin.length, error: err && pin.length === 0 }), /* @__PURE__ */ React.createElement(F.Keypad, { onDigit: add, onDelete: del }), entering && /* @__PURE__ */ React.createElement(F.Button, { variant: "secondary", onClick: () => setV("forgot") }, "Olvid\xE9 mi PIN"));
}
function HelpScreen({ v, back, go, say }) {
  return /* @__PURE__ */ React.createElement(F.Screen, { onBack: back }, /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "Ayuda y ajustes"), /* @__PURE__ */ React.createElement(F.Button, { onClick: () => go("S-OPTIONS", "closed") }, "Opciones"), /* @__PURE__ */ React.createElement(Label, null, "Este tel\xE9fono"), /* @__PURE__ */ React.createElement("div", null, /* @__PURE__ */ React.createElement(F.ValueRow, { title: "Nonno como inicio", value: v === "missing" ? "Ahora el inicio es otra app" : "Nonno es el inicio", status: /* @__PURE__ */ React.createElement(F.Chip, { state: v === "missing" ? "missing" : "on" }), onClick: () => say("Abre el ajuste de inicio del tel\xE9fono.") }), v === "noset" && /* @__PURE__ */ React.createElement(F.Help, { tone: "danger" }, "Este tel\xE9fono no tiene ese ajuste. B\xFAscalo en Ajustes, Apps, Apps predeterminadas."), /* @__PURE__ */ React.createElement(F.ValueRow, { title: "Revisar llamadas", value: v === "old" ? "Esta versi\xF3n de Android no lo permite" : "Nonno revisa y avisa", status: /* @__PURE__ */ React.createElement(F.Chip, { state: v === "old" ? "unavailable" : "on" }), onClick: v === "old" ? void 0 : () => say("Pide el rol de filtro de llamadas.") }), /* @__PURE__ */ React.createElement(F.ValueRow, { title: "Avisos", value: "Para avisar de llamadas y apps nuevas", status: /* @__PURE__ */ React.createElement(F.Chip, { state: "on" }), onClick: () => say("Pide el permiso de notificaciones.") })), /* @__PURE__ */ React.createElement(F.Note, { tone: "warn", title: "Nonno nunca rechaza una llamada." }, "Avisa cuando una parece riesgosa. Las llamadas que ocultan el n\xFAmero no llegan a Nonno y suenan igual."), /* @__PURE__ */ React.createElement(Label, null, "Para el familiar"), /* @__PURE__ */ React.createElement(F.Button, { variant: "secondary", onClick: () => go("S-PIN", "choose") }, "Cambiar el PIN"), /* @__PURE__ */ React.createElement(F.Help, null, "Versi\xF3n 0.1.0 (foss)"));
}
function OptionsScreen({ v, setV, back, go, say, palette, setPalette }) {
  const [mode, setMode] = React.useState("basic");
  const [lock, setLock] = React.useState(true);
  const [size, setSize] = React.useState("normal");
  const [theme, setTheme] = React.useState("system");
  const PALS = [["petroleo", "Petr\xF3leo"], ["marino", "Marino"], ["indigo", "\xCDndigo"], ["ciruela", "Ciruela"], ["cacao", "Cacao"], ["grafito", "Grafito"]];
  const swatch = (k) => /* @__PURE__ */ React.createElement("span", { "data-palette": k, "aria-hidden": "true", style: { display: "flex", alignItems: "center", gap: 6, padding: 6, borderRadius: 16, background: "var(--nn-tone)", border: "2px solid var(--nn-tone-edge)" } }, /* @__PURE__ */ React.createElement("span", { style: { width: 24, height: 24, borderRadius: 999, background: "var(--nn-medal)" } }), /* @__PURE__ */ React.createElement("span", { style: { width: 28, height: 6, borderRadius: 3, background: "var(--nn-on-tone)" } }));
  const [silence, setSilence] = React.useState(false);
  const [cleanLook, setCleanLook] = React.useState(false);
  const [todayPage, setTodayPage] = React.useState(false);
  const [ftc, setFtc] = React.useState(true);
  const [askAfter, setAskAfter] = React.useState(true);
  const [bankPause, setBankPause] = React.useState(true);
  const [dlv, setDlv] = React.useState("home");
  const tog = (k) => () => setV(v === k ? "closed" : k);
  return /* @__PURE__ */ React.createElement(F.Screen, { onBack: back, gap: 12, ground: "page" }, /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "Opciones"), /* @__PURE__ */ React.createElement("div", { style: { background: "var(--nn-note-warn-bg)", border: "2px solid var(--nn-edge)", borderRadius: 24, padding: "8px 16px" } }, /* @__PURE__ */ React.createElement(F.Help, { tone: "default" }, /* @__PURE__ */ React.createElement("b", null, "Para revisar")), /* @__PURE__ */ React.createElement(F.ValueRow, { title: "TikTok espera", value: "No est\xE1 en el inicio", onClick: () => go("S-NEWAPP", "card") }), /* @__PURE__ */ React.createElement(F.ValueRow, { title: "Falta Contactos", value: "Sin \xE9l no se silencia a nadie", onClick: () => setV("status") }), v === "calls-blocked" && /* @__PURE__ */ React.createElement(F.ValueRow, { title: "La pantalla de llamada no se abri\xF3 sola", value: "Se contest\xF3 desde la notificaci\xF3n", onClick: () => setV("calls-blocked") })), /* @__PURE__ */ React.createElement(F.Section, { title: "Inicio y apariencia", summary: "B\xE1sico \xB7 texto normal \xB7 " + (PALS.find(([k]) => k === palette) || PALS[0])[1], open: v === "home", onToggle: tog("home") }, /* @__PURE__ */ React.createElement(F.Choice, { value: mode, onChange: setMode, options: [{ value: "basic", label: "B\xE1sico", hint: "Botones grandes" }, { value: "classic", label: "Cl\xE1sico", hint: "\xCDconos y p\xE1ginas" }] }), /* @__PURE__ */ React.createElement(F.ValueRow, { title: "Botones del inicio", value: "9 botones \xB7 Ayuda visible", onClick: () => go("S-TILES") }), /* @__PURE__ */ React.createElement(F.SwitchRow, { title: "Bloquear \xEDconos del cl\xE1sico", help: "Encendido, los \xEDconos se quedan donde est\xE1n.", checked: lock, onChange: setLock }), mode === "classic" && /* @__PURE__ */ React.createElement(F.SwitchRow, { title: "Aspecto limpio", help: "\xCDconos y letra de tama\xF1o normal, sin bandeja, como un inicio com\xFAn. Lo que protege no cambia.", checked: cleanLook, onChange: setCleanLook }), mode === "classic" && /* @__PURE__ */ React.createElement(F.SwitchRow, { title: "P\xE1gina Hoy", help: "Una p\xE1gina a la izquierda, a un deslizar a la derecha: noticias, fotos de la familia, la tarjeta de la semana y los remedios del d\xEDa.", checked: todayPage, onChange: setTodayPage }), /* @__PURE__ */ React.createElement(F.ValueRow, { title: "Noticias", value: "Brave \xB7 bloquea anuncios", onClick: () => say("Elige la app de noticias entre las permitidas.") }), /* @__PURE__ */ React.createElement(Label, null, "Tama\xF1o del texto"), /* @__PURE__ */ React.createElement(F.Choice, { value: size, onChange: setSize, options: [{ value: "normal", label: "Normal" }, { value: "l", label: "Grande" }, { value: "xl", label: "M\xE1s grande" }, { value: "xxl", label: "El m\xE1s grande" }] }), /* @__PURE__ */ React.createElement(Label, null, "Tema"), /* @__PURE__ */ React.createElement(F.Choice, { value: theme, onChange: setTheme, options: [{ value: "system", label: "Del tel\xE9fono" }, { value: "light", label: "Claro" }, { value: "dark", label: "Oscuro" }] }), /* @__PURE__ */ React.createElement(Label, null, "Color"), /* @__PURE__ */ React.createElement(F.Help, null, "Por ejemplo, los botones del inicio. Tel\xE9fono sigue verde y Necesito ayuda sigue roja."), /* @__PURE__ */ React.createElement(F.Choice, { name: "Color", value: palette, onChange: setPalette, options: PALS.map(([k, l]) => ({ value: k, label: l, drawing: swatch(k) })) }), /* @__PURE__ */ React.createElement(F.ValueRow, { title: "Foto del inicio", value: "Sin foto. Se queda en este tel\xE9fono.", onClick: () => say("Abre el selector de fotos.") })), /* @__PURE__ */ React.createElement(F.Section, { title: "Apps", summary: "1 app nueva esperando", needsLook: true, open: v === "apps", onToggle: tog("apps") }, /* @__PURE__ */ React.createElement(F.Button, { onClick: () => go("S-NEWAPP", "installed") }, "Instalar una app"), /* @__PURE__ */ React.createElement(F.Help, null, "Se abre Google Play. Lo que instales espera a que lo permitas."), /* @__PURE__ */ React.createElement(F.ValueRow, { title: "Apps recomendadas", value: "1 app, con por qu\xE9", onClick: () => go("S-NEWAPP", "recommended") }), /* @__PURE__ */ React.createElement(F.ValueRow, { title: "Apps nuevas", value: "TikTok", status: /* @__PURE__ */ React.createElement(F.Chip, { state: "waiting" }), onClick: () => go("S-NEWAPP", "card") }), /* @__PURE__ */ React.createElement(F.ValueRow, { title: "Apps del inicio", value: "12 permitidas", onClick: () => go("S-ALLOWED") }), /* @__PURE__ */ React.createElement(F.ValueRow, { title: "Apps del banco", value: "Mi Banco", onClick: () => go("S-ALLOWED") }), /* @__PURE__ */ React.createElement(F.SwitchRow, { title: "Pausa al abrir el banco durante una llamada", help: "Si hay una llamada con un n\xFAmero que no est\xE1 guardado, abrir el banco desde Nonno espera 15 segundos y avisa. Abierto desde otro lado, Nonno no lo frena.", checked: bankPause, onChange: setBankPause }), /* @__PURE__ */ React.createElement(F.Help, null, "Play, Facebook, el navegador, Archivos y Ajustes muestran un aviso cada vez que se abren desde Nonno."), /* @__PURE__ */ React.createElement(F.ValueRow, { title: "Apps desconocidas", value: "Abre el ajuste del tel\xE9fono", onClick: () => say("Abre el ajuste de or\xEDgenes desconocidos.") })), /* @__PURE__ */ React.createElement(F.Section, { title: "Llamadas", summary: silence ? "Las llamadas de riesgo pueden quedar en silencio" : "Las llamadas de riesgo siguen sonando", open: v === "calls" || v === "calls-blocked" || v === "calls-us", onToggle: tog("calls") }, /* @__PURE__ */ React.createElement(F.SwitchRow, { title: "Silenciar riesgo", help: "Las llamadas naranja y rojas suenan sin sonido. No se rechazan.", checked: silence, onChange: setSilence }), /* @__PURE__ */ React.createElement(F.Note, { tone: "warn" }, "Puede callar a un m\xE9dico o a un repartidor. Los contactos, los que siempre suenan y las emergencias siguen sonando."), /* @__PURE__ */ React.createElement(F.ValueRow, { title: "N\xFAmeros para silenciar", value: "2 n\xFAmeros", onClick: () => go("S-SILENCE", "list") }), /* @__PURE__ */ React.createElement(F.ValueRow, { title: "Siempre suenan", value: "1 n\xFAmero", onClick: () => go("S-SILENCE", "list") }), /* @__PURE__ */ React.createElement(F.ValueRow, { title: "Llamadas quietas", value: "3 esta semana", onClick: () => go("S-SILENCE", "list") }), /* @__PURE__ */ React.createElement(F.SwitchRow, { title: "Preguntar al colgar con un desconocido", help: "Despu\xE9s de m\xE1s de un minuto con un n\xFAmero que no est\xE1 guardado: \xAB\xBFTe pidieron claves, c\xF3digos, dinero o tarjetas de regalo?\xBB.", checked: askAfter, onChange: setAskAfter }), v === "calls-us" && /* @__PURE__ */ React.createElement(F.SwitchRow, { title: "N\xFAmeros reportados en EE. UU.", help: "Avisa cuando llama un n\xFAmero que otras personas reportaron a la FTC por llamadas no deseadas. Solo avisa: la llamada suena igual. La lista viene con Nonno y se renueva con cada versi\xF3n.", checked: ftc, onChange: setFtc }), v === "calls-blocked" && /* @__PURE__ */ React.createElement(React.Fragment, null, /* @__PURE__ */ React.createElement(Label, null, "Nonno como app de tel\xE9fono"), /* @__PURE__ */ React.createElement(F.Help, { tone: "default" }, "Nonno es la app de tel\xE9fono de este tel\xE9fono."), /* @__PURE__ */ React.createElement(F.Note, { tone: "warn", title: "La pantalla de llamada no se abri\xF3 sola" }, "En la \xFAltima llamada, este tel\xE9fono no dej\xF3 que Nonno abriera su pantalla; se pudo contestar desde la notificaci\xF3n. Algunas marcas piden un permiso propio en los ajustes de la app, como \xABMostrar en pantalla de bloqueo\xBB, \xABVentanas emergentes en segundo plano\xBB o \xABInicio autom\xE1tico\xBB. Si no se arregla, vuelve al tel\xE9fono del sistema."), /* @__PURE__ */ React.createElement(F.Button, { onClick: () => say("Abre los ajustes de Nonno en Android (en un Xiaomi, sus permisos de MIUI).") }, "Abrir los ajustes de Nonno"), /* @__PURE__ */ React.createElement(F.Button, { variant: "secondary", onClick: () => say("Abre las apps predeterminadas de Android.") }, "Volver al tel\xE9fono del sistema"))), /* @__PURE__ */ React.createElement(F.Section, { title: "Entrega", summary: "Cualquiera la abre", open: v === "delivery", onToggle: tog("delivery") }, /* @__PURE__ */ React.createElement(F.Choice, { columns: 1, value: dlv, onChange: setDlv, options: [{ value: "home", label: "Cualquiera la abre" }, { value: "pin", label: "Pedir el PIN" }, { value: "off", label: "Apagada" }] }), /* @__PURE__ */ React.createElement(F.Help, null, "Apagada oculta el bot\xF3n y no acepta enlaces.")), /* @__PURE__ */ React.createElement(F.Section, { title: "Familia y PIN", summary: "Hay un familiar emparejado", open: v === "family", onToggle: tog("family") }, /* @__PURE__ */ React.createElement(F.Help, { tone: "default" }, "Familiar: +56 9 5555 0123"), /* @__PURE__ */ React.createElement(F.Button, { variant: "secondary", onClick: () => go("S-PAIR", "show") }, "Ver emparejamiento"), /* @__PURE__ */ React.createElement(F.Button, { variant: "secondary", onClick: () => go("S-PAIR", "check") }, "Comprobar c\xF3digo"), /* @__PURE__ */ React.createElement(F.Button, { variant: "secondary", onClick: () => go("S-PIN", "choose") }, "Cambiar el PIN"), /* @__PURE__ */ React.createElement(F.Button, { variant: "danger", onClick: () => go("S-PAIR", "unpair") }, "Desemparejar")), /* @__PURE__ */ React.createElement(F.Section, { title: "Permisos y estado", summary: "Falta: Contactos", needsLook: true, open: v === "status", onToggle: tog("status") }, /* @__PURE__ */ React.createElement(F.ValueRow, { title: "Avisos", status: /* @__PURE__ */ React.createElement(F.Chip, { state: "on" }), onClick: () => say("Abre el permiso.") }), /* @__PURE__ */ React.createElement(F.ValueRow, { title: "Ubicaci\xF3n", value: "Solo al pedir ayuda", status: /* @__PURE__ */ React.createElement(F.Chip, { state: "on" }), onClick: () => say("Abre el permiso.") }), /* @__PURE__ */ React.createElement(F.ValueRow, { title: "Contactos", value: "Para no silenciar a nadie guardado", status: /* @__PURE__ */ React.createElement(F.Chip, { state: "missing" }), onClick: () => say("Pide el permiso de contactos.") }), /* @__PURE__ */ React.createElement(F.ValueRow, { title: "Filtro de llamadas", status: /* @__PURE__ */ React.createElement(F.Chip, { state: "on" }), onClick: () => say("Abre el rol.") }), /* @__PURE__ */ React.createElement(F.ValueRow, { title: "Nonno como inicio", status: /* @__PURE__ */ React.createElement(F.Chip, { state: "on" }), onClick: () => say("Abre el ajuste.") }), /* @__PURE__ */ React.createElement(F.ValueRow, { title: "App de tel\xE9fono", value: "Tel\xE9fono", onClick: () => say("Abre el ajuste.") }), /* @__PURE__ */ React.createElement(F.ValueRow, { title: "Avisos legales", onClick: () => say("Abre los avisos legales.") })));
}
const TILE_LIST = ["Tel\xE9fono", "Mensajes", "C\xE1mara", "Fotos", "Familia", "Necesito ayuda", "Espero una entrega", "Espacio del tel\xE9fono", "Ayuda"];
function TilesScreen({ v, back, say }) {
  const [tab, setTab] = React.useState(v === "classic" ? "classic" : "order");
  React.useEffect(() => setTab(v === "classic" ? "classic" : "order"), [v]);
  const hidden = v === "hidden" ? ["Tel\xE9fono"] : [];
  const shown = TILE_LIST.filter((t) => !hidden.includes(t));
  const fixed = ["Tel\xE9fono", "Mensajes", "Necesito ayuda", "Ayuda"];
  return /* @__PURE__ */ React.createElement(F.Screen, { onBack: back, gap: 12 }, /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "Botones del inicio"), /* @__PURE__ */ React.createElement(F.Choice, { value: tab, onChange: setTab, options: [{ value: "order", label: "Orden" }, { value: "classic", label: "P\xE1gina y fijas" }] }), hidden.length > 0 && /* @__PURE__ */ React.createElement(F.Note, { tone: "warn", title: "Tel\xE9fono est\xE1 fuera del inicio." }, "Desde Nonno no se puede marcar. Las llamadas que entran siguen sonando."), /* @__PURE__ */ React.createElement("div", null, shown.map((t, i) => tab === "order" ? /* @__PURE__ */ React.createElement(F.ListRow, { key: t, title: t, actions: [{ label: "Subir", disabled: i === 0 }, { label: "Bajar", disabled: i === shown.length - 1 }, { label: "Ocultar", onClick: () => say(t + " sale del inicio. No se desinstala.") }] }) : /* @__PURE__ */ React.createElement(F.ListRow, { key: t, title: t, detail: fixed.includes(t) ? "Fija, en todas las pantallas" : "Pantalla 1", actions: fixed.includes(t) ? [{ label: "Quitar de fijas" }] : [{ label: "Fijar" }, { label: "Mover a pantalla 2" }] }))), /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "Fuera del inicio"), hidden.length ? hidden.map((t) => /* @__PURE__ */ React.createElement(F.ListRow, { key: t, title: t, actions: [{ label: "Mostrar" }] })) : /* @__PURE__ */ React.createElement(F.Help, null, "Todos los botones est\xE1n en el inicio."), /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "Agregar una app"), /* @__PURE__ */ React.createElement(F.ListRow, { title: "Facebook", status: /* @__PURE__ */ React.createElement(F.Chip, { state: "neutral" }, "Muestra un aviso al abrirse"), actions: [{ label: "Agregar" }] }), /* @__PURE__ */ React.createElement(F.ListRow, { title: "Calculadora", actions: [{ label: "Agregar" }], divider: false }));
}
const ALLOWED = [
  ["Tel\xE9fono", "De f\xE1brica", "factory"],
  ["Mensajes", "De f\xE1brica", "factory"],
  ["WhatsApp", "Vino de Google Play", "on"],
  ["Play Store", "Vino con el tel\xE9fono", "on", true],
  ["TikTok", "Vino de Google Play", "wait"],
  ["Calculadora", "Vino con el tel\xE9fono", "off"]
];
function AllowedScreen({ v, back, say }) {
  const [q, setQ] = React.useState(v === "empty" ? "zzz" : "");
  const [on, setOn] = React.useState({ WhatsApp: true, "Play Store": true });
  React.useEffect(() => setQ(v === "empty" ? "zzz" : ""), [v]);
  const rows = ALLOWED.filter((r) => r[0].toLowerCase().includes(q.toLowerCase()));
  return /* @__PURE__ */ React.createElement(F.Screen, { onBack: back, gap: 12 }, /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "Apps del inicio"), /* @__PURE__ */ React.createElement(F.Body, null, "Encendida, la app puede verse en el inicio. Encender no la abre."), /* @__PURE__ */ React.createElement(F.Field, { label: "Buscar por nombre", inputMode: "search", value: q, onChange: setQ }), rows.length === 0 && /* @__PURE__ */ React.createElement(F.Help, null, "Ninguna app tiene ese nombre."), rows.map(([n, origin, st, careful]) => {
    const checked = st === "factory" || !!on[n];
    const chip = st === "factory" ? /* @__PURE__ */ React.createElement(F.Chip, { state: "neutral" }, "De f\xE1brica") : st === "wait" && !on[n] ? /* @__PURE__ */ React.createElement(F.Chip, { state: "waiting" }, "Esperando") : checked ? /* @__PURE__ */ React.createElement(F.Chip, { state: "on" }, "En el inicio") : /* @__PURE__ */ React.createElement(F.Chip, { state: "unavailable" }, "Fuera del inicio");
    return /* @__PURE__ */ React.createElement("div", { key: n, style: { borderBottom: "2px solid var(--nn-container)", paddingBottom: 8, display: "flex", flexDirection: "column", gap: 6 } }, /* @__PURE__ */ React.createElement(F.SwitchRow, { title: n, help: origin, checked, disabled: st === "factory", onChange: (x) => setOn((o) => ({ ...o, [n]: x })) }), /* @__PURE__ */ React.createElement("div", { style: { display: "flex", flexWrap: "wrap", gap: 6, alignItems: "center" } }, chip, careful && /* @__PURE__ */ React.createElement(F.Chip, { state: "neutral" }, "Muestra un aviso"), st !== "factory" && /* @__PURE__ */ React.createElement("button", { onClick: () => say("Abre el desinstalador del tel\xE9fono, que pregunta."), style: { marginLeft: "auto", minHeight: 56, padding: "8px 16px", borderRadius: 999, border: "2px solid var(--nn-text-danger)", background: "transparent", color: "var(--nn-text-danger)", font: "700 var(--nn-help-size)/1 var(--nn-font)", cursor: "pointer" } }, "Quitar")));
  }), /* @__PURE__ */ React.createElement(F.Help, null, "Nonno no ve todas las apps del tel\xE9fono, a prop\xF3sito. Quitar abre la pantalla del tel\xE9fono, que pregunta antes de borrar."));
}
function NewAppScreen({ v, setV, back, go, say }) {
  const [code, setCode] = React.useState(v === "wrong" || v === "locked" ? "123456" : "");
  const [news, setNews] = React.useState(true);
  if (v === "list") {
    return /* @__PURE__ */ React.createElement(F.Screen, { onBack: back }, /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "Apps nuevas"), /* @__PURE__ */ React.createElement(F.Body, null, "Estas apps no est\xE1n en el inicio. Rev\xEDsalas de una en una."), ["TikTok", "Juego de cartas", "Radio FM"].map((n) => /* @__PURE__ */ React.createElement(F.Button, { key: n, onClick: () => setV("card") }, n)));
  }
  if (v === "recommended") {
    return /* @__PURE__ */ React.createElement(F.Screen, { onBack: back }, /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "Apps recomendadas"), /* @__PURE__ */ React.createElement("div", { style: { display: "flex", alignItems: "center", gap: 16 } }, /* @__PURE__ */ React.createElement(F.AppMark, { letter: "Brave", size: 64, outlined: true }), /* @__PURE__ */ React.createElement("div", null, /* @__PURE__ */ React.createElement(F.Body, null, /* @__PURE__ */ React.createElement("b", null, "Brave")), /* @__PURE__ */ React.createElement(F.Help, null, "Para leer noticias e internet"))), /* @__PURE__ */ React.createElement(F.Note, { tone: "info", title: "Por qu\xE9 la recomienda Nonno" }, "Bloquea de f\xE1brica los anuncios y rastreadores de terceros, y por esos anuncios entran muchas estafas. No bloquea los anuncios del propio sitio."), /* @__PURE__ */ React.createElement(F.Help, null, "Brave es de Brave Software. Nonno no est\xE1 afiliado ni recibe nada por recomendarla, y no controla lo que la app hace. Instalarla es tu decisi\xF3n."), /* @__PURE__ */ React.createElement(F.Button, { onClick: () => say("Abre la ficha de Brave en Google Play. Al volver, su ficha espera tu PIN.") }, "Instalar desde Google Play"));
  }
  if (v === "allowed") {
    return /* @__PURE__ */ React.createElement(F.Screen, { onBack: back, footer: /* @__PURE__ */ React.createElement(F.Button, { onClick: back }, "Listo") }, /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "Brave qued\xF3 permitida"), /* @__PURE__ */ React.createElement(F.Body, null, "Ya est\xE1 en el inicio."), /* @__PURE__ */ React.createElement(F.Note, { tone: "info" }, "Hay otras apps nuevas esperando. Rev\xEDsalas de una en una."), /* @__PURE__ */ React.createElement(F.Button, { variant: "secondary", onClick: () => setV("list") }, "Ver las otras apps"));
  }
  if (v === "installed") {
    return /* @__PURE__ */ React.createElement(F.Screen, { onBack: back, footer: /* @__PURE__ */ React.createElement(F.Button, { onClick: () => code.length >= 4 ? (say("Brave queda en el inicio" + (news ? " y se usa para Noticias." : ".")), back()) : setV("wrong") }, "Permitir y ponerla en el inicio") }, /* @__PURE__ */ React.createElement("div", { style: { display: "flex", alignItems: "center", gap: 16 } }, /* @__PURE__ */ React.createElement(F.AppMark, { letter: "Brave", size: 64, outlined: true }), /* @__PURE__ */ React.createElement("div", null, /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "Instalaste Brave"), /* @__PURE__ */ React.createElement(F.Help, null, "Vino de Google Play"))), /* @__PURE__ */ React.createElement(F.Note, { tone: "info", limit: "Nonno no puede cerrarla ni impedir que se abra." }, "Espera a que la permitas. Mientras, no est\xE1 en el inicio."), /* @__PURE__ */ React.createElement(F.SwitchRow, { title: "Usarla para Noticias", help: "La tarjeta \xABNoticias\xBB de \xABHoy\xBB abre esta app.", checked: news, onChange: setNews }), /* @__PURE__ */ React.createElement(F.Field, { code: true, label: "PIN o c\xF3digo del familiar", value: code, onChange: setCode, help: "El mismo PIN de los Ajustes." }));
  }
  if (v === "none") return /* @__PURE__ */ React.createElement(F.Screen, { onBack: back }, /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "Apps nuevas"), /* @__PURE__ */ React.createElement(F.Body, null, "No hay apps nuevas en espera."), /* @__PURE__ */ React.createElement(F.Help, null, "Cuando se instale una, aparece aqu\xED y en una notificaci\xF3n."));
  const err = v === "wrong" ? "Ese c\xF3digo no es correcto." : v === "locked" ? "Demasiados intentos. Espera un minuto y vuelve a probar." : null;
  return /* @__PURE__ */ React.createElement(F.Screen, { onBack: back, footer: /* @__PURE__ */ React.createElement(F.Button, { disabled: v === "nopin" || v === "locked", onClick: () => code.length >= 4 ? (say("TikTok queda permitida en el inicio."), back()) : setV("wrong") }, "Permitir esta app") }, /* @__PURE__ */ React.createElement("div", { style: { display: "flex", alignItems: "center", gap: 16 } }, /* @__PURE__ */ React.createElement(F.AppMark, { letter: "TikTok", size: 64, outlined: true }), /* @__PURE__ */ React.createElement("div", null, /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "TikTok"), /* @__PURE__ */ React.createElement(F.Help, null, "Vino de Google Play"))), /* @__PURE__ */ React.createElement(F.Note, { tone: "info", limit: "Nonno no puede cerrarla ni impedir que se abra." }, "No est\xE1 en el inicio. Puede abrirse sola desde otra app o una notificaci\xF3n."), /* @__PURE__ */ React.createElement(F.Button, { variant: "danger", onClick: () => say("Abre el desinstalador del tel\xE9fono.") }, "Quitar esta app"), /* @__PURE__ */ React.createElement(F.Button, { variant: "secondary", onClick: () => go("S-SEND", "family") }, "Avisar a mi familiar"), v === "nopin" ? /* @__PURE__ */ React.createElement(F.Note, { tone: "warn" }, "Primero hay que elegir un PIN en Ayuda. El c\xF3digo de recuperaci\xF3n no sirve aqu\xED.") : /* @__PURE__ */ React.createElement(F.Field, { code: true, label: "PIN o c\xF3digo del familiar", value: code, onChange: setCode, error: err, help: "El PIN, o el c\xF3digo de 6 d\xEDgitos del tel\xE9fono del familiar." }));
}
function PairScreen({ v, setV, back, say }) {
  const [num, setNum] = React.useState("");
  const [c, setC] = React.useState("");
  const step = (n) => /* @__PURE__ */ React.createElement(F.Help, null, "Paso ", n, " de 3");
  if (v === "consent") return /* @__PURE__ */ React.createElement(F.Screen, { onBack: back, footer: /* @__PURE__ */ React.createElement(F.Button, { onClick: () => setV("number") }, "Estoy de acuerdo") }, step(1), /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "Avisos con tu familiar"), /* @__PURE__ */ React.createElement(F.Body, null, "Tu familiar podr\xE1 crear c\xF3digos de aprobaci\xF3n para este tel\xE9fono."), /* @__PURE__ */ React.createElement(F.Note, { tone: "warn" }, "Nonno no env\xEDa mensajes solo. T\xFA pulsas Enviar en WhatsApp o en Mensajes. Nada se sube a un servidor."));
  if (v === "number") return /* @__PURE__ */ React.createElement(F.Screen, { onBack: () => setV("consent"), footer: /* @__PURE__ */ React.createElement(F.Button, { onClick: () => setV("show") }, "Continuar") }, step(2), /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "N\xFAmero de tu familiar"), /* @__PURE__ */ React.createElement(F.Field, { label: "Con el c\xF3digo de pa\xEDs", inputMode: "tel", value: num, onChange: setNum, placeholder: "+56 9 5555 0123", help: "Un n\xFAmero de 10 d\xEDgitos se guarda como de Estados Unidos." }));
  if (v === "show") return /* @__PURE__ */ React.createElement(F.Screen, { onBack: back, footer: /* @__PURE__ */ React.createElement(F.Button, { onClick: back }, "Ya tiene el c\xF3digo") }, step(3), /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "Mu\xE9strale esto a tu familiar"), /* @__PURE__ */ React.createElement(F.QrBlock, { secret: "K7QM2XWD" }), /* @__PURE__ */ React.createElement(F.Help, null, "Lo escribe en Nonno en su tel\xE9fono. Tambi\xE9n puede mirar el cuadrado."));
  if (v === "enter") return /* @__PURE__ */ React.createElement(F.Screen, { onBack: back, footer: /* @__PURE__ */ React.createElement(F.Button, { onClick: () => say("Tel\xE9fono emparejado como familiar.") }, "Emparejar este tel\xE9fono") }, /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "Escribe el c\xF3digo de emparejamiento"), /* @__PURE__ */ React.createElement(F.Field, { code: true, value: c, onChange: setC, label: "C\xF3digo del otro tel\xE9fono", error: c.length === 8 && c.toUpperCase() !== "K7QM2XWD" ? "Ese c\xF3digo no coincide. Revisa cada letra." : null }));
  if (v === "approval") return /* @__PURE__ */ React.createElement(F.Screen, { onBack: back }, /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "C\xF3digo de aprobaci\xF3n"), /* @__PURE__ */ React.createElement(F.Body, null, "L\xE9elo en voz alta, o escr\xEDbelo en el otro tel\xE9fono."), /* @__PURE__ */ React.createElement(F.Code, { value: "582913", groupSize: 3 }), /* @__PURE__ */ React.createElement(F.Help, { tone: "default" }, "Sirve 9 minutos m\xE1s. Nonno no lo env\xEDa."), /* @__PURE__ */ React.createElement(F.Button, { variant: "secondary", onClick: () => say("Nuevo c\xF3digo. El anterior tambi\xE9n vale.") }, "Crear otro c\xF3digo"));
  if (v === "check") {
    const done = c.length === 6;
    return /* @__PURE__ */ React.createElement(F.Screen, { onBack: back }, /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "Comprobar un c\xF3digo"), /* @__PURE__ */ React.createElement(F.Field, { code: true, label: "C\xF3digo de 6 d\xEDgitos del familiar", value: c, onChange: setC }), done && (c === "582913" ? /* @__PURE__ */ React.createElement(F.Note, { tone: "info", title: "Ese c\xF3digo es v\xE1lido." }, "Lo cre\xF3 el tel\xE9fono de tu familiar.") : /* @__PURE__ */ React.createElement(F.Note, { tone: "danger", title: "Ese c\xF3digo no es v\xE1lido." }, "P\xEDdele que cree otro.")));
  }
  return /* @__PURE__ */ React.createElement(F.Screen, { onBack: back, footer: /* @__PURE__ */ React.createElement(F.Button, { variant: "danger", onClick: () => say("Se quit\xF3 el emparejamiento.") }, "Desemparejar") }, /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "\xBFQuitar el emparejamiento?"), /* @__PURE__ */ React.createElement(F.Body, null, "Los c\xF3digos de aprobaci\xF3n de este emparejamiento dejar\xE1n de servir."), /* @__PURE__ */ React.createElement(F.Note, { tone: "warn" }, "Familia y Necesito ayuda ya no tendr\xE1n a qui\xE9n escribir hasta emparejar de nuevo."));
}
function SilenceScreen({ v, setV, back, say }) {
  const [d, setD] = React.useState("30");
  const [act, setAct] = React.useState("silence");
  const [note, setNote] = React.useState("");
  const until = { "7": "el 11 de diciembre", "30": "el 3 de enero", "90": "el 4 de marzo", "x": "que lo quites" }[d];
  const big = (n) => /* @__PURE__ */ React.createElement("div", { style: { font: "700 var(--nn-title-size)/var(--nn-title-line) var(--nn-font)", fontVariantNumeric: "tabular-nums", padding: "8px 0" } }, n);
  const reject = act === "reject";
  const summary = reject ? d === "x" ? "Este n\xFAmero se rechaza hasta que lo quites de la lista. No sonar\xE1 ni quedar\xE1 en perdidas." : `Este n\xFAmero se rechaza hasta ${until}. No sonar\xE1 ni quedar\xE1 en perdidas.` : `Este n\xFAmero sonar\xE1 en silencio hasta ${until}. Queda en las perdidas.`;
  if (v === "confirm" || v === "contact") return /* @__PURE__ */ React.createElement(F.Screen, { onBack: () => setV("list"), footer: /* @__PURE__ */ React.createElement(F.Button, { onClick: () => {
    say(reject ? "N\xFAmero rechazado." : "N\xFAmero silenciado.");
    setV("list");
  } }, "Guardar") }, /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "\xBFSilenciar o rechazar este n\xFAmero?"), big(v === "contact" ? "+56 2 2345 6789" : "+56 9 4444 1200"), v === "contact" && /* @__PURE__ */ React.createElement(F.Note, { tone: "warn" }, "Est\xE1 en tu agenda como Marta (farmacia)."), /* @__PURE__ */ React.createElement(F.Choice, { value: act, onChange: setAct, options: [{ value: "silence", label: "Silenciar" }, { value: "reject", label: "Rechazar" }] }), reject && /* @__PURE__ */ React.createElement(F.Note, { tone: "warn" }, "No sonar\xE1 y no quedar\xE1 en perdidas, as\xED que la persona no podr\xE1 devolver la llamada. Si es un error, qu\xEDtalo de esta lista."), /* @__PURE__ */ React.createElement(F.Choice, { value: d, onChange: setD, options: [{ value: "7", label: "7 d\xEDas" }, { value: "30", label: "30 d\xEDas" }, { value: "90", label: "90 d\xEDas" }, { value: "x", label: "Para siempre" }] }), /* @__PURE__ */ React.createElement(F.Field, { label: "Nota (opcional): por qu\xE9, o qui\xE9n es", value: note, onChange: setNote, placeholder: "Llama todos los d\xEDas diciendo que es del banco" }), /* @__PURE__ */ React.createElement(F.Body, { strong: true }, summary), /* @__PURE__ */ React.createElement(F.Help, null, "Los n\xFAmeros de emergencia, tu familiar emparejado y los que siempre suenan siguen sonando."));
  if (v === "emergency") return /* @__PURE__ */ React.createElement(F.Screen, { onBack: () => setV("list") }, /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "\xBFSilenciar o rechazar este n\xFAmero?"), big("131"), /* @__PURE__ */ React.createElement(F.Body, null, "Es un n\xFAmero de emergencia. Siempre suena."));
  if (v === "helper") return /* @__PURE__ */ React.createElement(F.Screen, { onBack: () => setV("list") }, /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "\xBFSilenciar o rechazar este n\xFAmero?"), big("+56 9 5555 0123"), /* @__PURE__ */ React.createElement(F.Body, null, "Es tu familiar emparejado. Siempre suena."));
  if (v === "nocontacts") return /* @__PURE__ */ React.createElement(F.Screen, { onBack: () => setV("list"), footer: /* @__PURE__ */ React.createElement(F.Button, { onClick: () => say("Pide el permiso de contactos.") }, "Permitir contactos") }, /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "Antes, los contactos"), /* @__PURE__ */ React.createElement(F.Body, null, "Nonno necesita ver los contactos primero, para decirte si este n\xFAmero es alguien que guardaste."));
  return /* @__PURE__ */ React.createElement(F.Screen, { onBack: back, gap: 12 }, /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "N\xFAmeros para silenciar o rechazar"), /* @__PURE__ */ React.createElement(F.Help, null, "Una silenciada suena sin sonido y queda en perdidas. Una rechazada no suena y no queda en perdidas."), /* @__PURE__ */ React.createElement(F.ListRow, { title: "+56 9 4444 1200", status: /* @__PURE__ */ React.createElement(F.Chip, { state: "neutral" }, "Rechazado"), detail: "Llama todos los d\xEDas diciendo que es del banco \xB7 desde el 2 de dic. \xB7 para siempre \xB7 detenidas: 3 \xB7 \xFAltima: 23 de dic.", actions: [{ label: "Volver a aceptar" }] }), /* @__PURE__ */ React.createElement(F.ListRow, { title: "+56 2 2987 0000", status: /* @__PURE__ */ React.createElement(F.Chip, { state: "neutral" }, "Silenciado"), detail: "Desde el 28 de nov. \xB7 hasta el 28 de dic. \xB7 detenidas: 1", actions: [{ label: "Volver a aceptar" }] }), /* @__PURE__ */ React.createElement(F.Button, { variant: "secondary", onClick: () => setV("confirm") }, "Agregar un n\xFAmero"), /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "Siempre suenan"), /* @__PURE__ */ React.createElement(F.ListRow, { title: "+56 2 2600 1000", detail: "Cl\xEDnica", actions: [{ label: "Quitar" }] }), /* @__PURE__ */ React.createElement(F.ScreenHeader, null, "Llamadas silenciadas y rechazadas"), /* @__PURE__ */ React.createElement(F.Help, null, "Solo el n\xFAmero, el d\xEDa, el nivel y qu\xE9 se hizo. Nada sale del tel\xE9fono."), /* @__PURE__ */ React.createElement(F.ListRow, { title: "+56 9 4444 1200", detail: "23 de diciembre", status: /* @__PURE__ */ React.createElement(React.Fragment, null, /* @__PURE__ */ React.createElement(F.Chip, { state: "neutral" }, "Rechazada"), /* @__PURE__ */ React.createElement(F.Chip, { state: "neutral" }, "Riesgo")) }), /* @__PURE__ */ React.createElement(F.ListRow, { title: "+56 2 2987 0000", detail: "1 de diciembre", status: /* @__PURE__ */ React.createElement(F.Chip, { state: "neutral" }, "Alerta"), divider: false }));
}
window.NONNO_SCREENS = Object.assign(window.NONNO_SCREENS || {}, {
  "S-PIN": PinScreen,
  "S-HELP": HelpScreen,
  "S-OPTIONS": OptionsScreen,
  "S-TILES": TilesScreen,
  "S-ALLOWED": AllowedScreen,
  "S-NEWAPP": NewAppScreen,
  "S-PAIR": PairScreen,
  "S-SILENCE": SilenceScreen
});
})(); } catch (e) { __ds_ns.__errors.push({ path: "ui_kits/nonno-app/HelperScreens.jsx", error: String((e && e.message) || e) }); }

// ui_kits/nonno-app/HomeScreens.jsx
try { (() => {
const NNh = window.NonnoLauncherDesignSystem_71753f;
const { DynamicHeader, Tile, HelpDoor, Backdrop, Sheet, HomeIcon, Dock, Slot, PageDots, Button, Help, Glyph, Note } = NNh;
const HEADER_NOTICES = {
  silent: { title: "Tu tel\xE9fono est\xE1 en silencio.", action: "Activar el sonido", say: "Sube el volumen del timbre." },
  internet: { title: "No hay internet ahora.", action: "Ver el Wi-Fi", say: "Abre el panel de Internet." },
  protection: { title: "Nonno ya no avisa de las llamadas.", action: "Avisar a mi familiar", say: "Abre un mensaje para el familiar." },
  danger: { title: "Remote Help puede dejar que alguien controle tu tel\xE9fono", action: "Ver", to: "S-NEWAPP" },
  risky: { title: "No devuelvas esa llamada: ten\xEDa se\xF1ales de estafa.", action: "Entendido", say: "El aviso se cierra." },
  access: { title: "Una app puede ver lo que hay en tu tel\xE9fono", action: "Ver", say: "Abre la explicaci\xF3n de la app." },
  storage: { title: "El tel\xE9fono est\xE1 casi lleno.", action: "Ver el espacio", to: "S-STORAGE" }
};
const headerNotice = (v, go, say) => {
  const n = HEADER_NOTICES[String(v).replace(/-side$/, "")];
  return n && { title: n.title, action: n.action, onAction: () => n.to ? go(n.to) : say(n.say) };
};
function HomeBasic({ v, go, say, setV }) {
  const photo = v === "photo", delivery = v === "delivery", nohelp = v === "nohelp", badges = v === "badges", today = v === "today";
  const sys = (n) => () => say("Abre " + n + " del tel\xE9fono.");
  return /* @__PURE__ */ React.createElement("div", { style: { position: "absolute", inset: 0 } }, /* @__PURE__ */ React.createElement(Backdrop, { placeholder: photo }), /* @__PURE__ */ React.createElement("div", { style: { position: "absolute", inset: 0, display: "flex", flexDirection: "column", padding: "8px 16px 0", gap: 12 } }, /* @__PURE__ */ React.createElement(DynamicHeader, { onPhoto: photo, time: "10:42", weekday: "Jueves", date: "24 de diciembre", notice: headerNotice(v, go, say), timeAt: String(v).endsWith("-side") ? "side" : "top" }), /* @__PURE__ */ React.createElement("div", { style: { flex: 1, minHeight: 0, overflowY: "auto", display: "flex", flexDirection: "column", gap: 16, paddingBottom: 16 } }, /* @__PURE__ */ React.createElement("div", { style: { display: "grid", gridTemplateColumns: "repeat(auto-fill, minmax(min(100%, max(calc((100% - 12px) / 2), calc(40px + 116px * var(--nn-text-scale)))), 1fr))", gap: 12 } }, /* @__PURE__ */ React.createElement(Tile, { label: "Tel\xE9fono", glyph: "phone", tone: "action", badge: badges ? 2 : 0, badgeLabel: "2 llamadas perdidas", onClick: badges ? () => say("Abre Tel\xE9fono: arriba dice \xABTe llamaron\xBB con las 2 llamadas, y la insignia se va.") : sys("Tel\xE9fono") }), /* @__PURE__ */ React.createElement(Tile, { label: "Mensajes", glyph: "messages", onClick: sys("Mensajes") }), /* @__PURE__ */ React.createElement(Tile, { label: "C\xE1mara", glyph: "camera", onClick: sys("C\xE1mara") }), /* @__PURE__ */ React.createElement(Tile, { label: "Fotos", glyph: "photos", onClick: sys("Fotos") }), /* @__PURE__ */ React.createElement(Tile, { label: "Familia", glyph: "family", onClick: () => go("S-FAMILY") }), /* @__PURE__ */ React.createElement(Tile, { label: "Necesito ayuda", tone: "danger", glyph: "sos", onClick: () => go("S-SOS") }), /* @__PURE__ */ React.createElement(Tile, { label: "WhatsApp", onClick: sys("WhatsApp") }), /* @__PURE__ */ React.createElement(Tile, { label: "Play Store", glyph: "store", onClick: () => go("S-EDU", "play") }), today && /* @__PURE__ */ React.createElement(Tile, { label: "Hoy", glyph: "today", onClick: () => say("Abre \xABHoy\xBB: noticias, fotos, la tarjeta y los remedios del d\xEDa.") }), today && /* @__PURE__ */ React.createElement(Tile, { label: "Noticias", glyph: "news", onClick: () => say("Abre Brave en su p\xE1gina de noticias. Antes, el aviso del navegador.") })), /* @__PURE__ */ React.createElement("div", { style: { display: "flex", flexDirection: "column", gap: 12 } }, /* @__PURE__ */ React.createElement(Tile, { label: delivery ? "Entrega hasta las 14:30" : "Espero una entrega", tone: "quiet", glyph: "delivery", size: "row", onClick: () => go("S-DELIVERY", delivery ? "open" : void 0) }), /* @__PURE__ */ React.createElement(Tile, { label: "Espacio del tel\xE9fono", tone: "quiet", glyph: "storage", size: "row", onClick: () => go("S-STORAGE") }), nohelp ? /* @__PURE__ */ React.createElement(HelpDoor, { onClick: () => go("S-PIN", "enter") }) : /* @__PURE__ */ React.createElement(Tile, { label: "Ayuda", tone: "quiet", glyph: "help", size: "row", badge: badges ? 1 : 0, badgeLabel: "1 cosa para tu familiar", onClick: () => go("S-PIN", "enter") })))), v === "missing" && /* @__PURE__ */ React.createElement(Sheet, { kind: "dialog", title: "No se encontr\xF3 la app", closeLabel: "Aceptar", closeOnScrim: false, onClose: () => setV("normal") }, "Este tel\xE9fono todav\xEDa no tiene una app para esto. P\xEDdele ayuda a tu familiar."));
}
const T = (r) => ({ fontFamily: "var(--nn-font)", fontSize: `var(--nn-${r}-size)`, lineHeight: `var(--nn-${r}-line)`, fontWeight: `var(--nn-${r}-weight)` });
const TODAY = "today";
function TodayPage({ say, photo }) {
  const ref = React.useRef(null);
  const [drop, setDrop] = React.useState(0);
  React.useLayoutEffect(() => {
    const box = ref.current && ref.current.parentElement;
    if (box && drop < 2 && box.scrollHeight > box.clientHeight + 1) setDrop(drop + 1);
  });
  const card = { width: "100%", boxSizing: "border-box", borderRadius: "var(--nn-radius-card)", border: "2px solid var(--nn-tone-edge)", background: photo ? "var(--nn-bg)" : "var(--nn-tone)", color: "var(--nn-on-tone)", padding: "12px 16px", display: "flex", alignItems: "center", gap: 14, textAlign: "left", cursor: "pointer" };
  return /* @__PURE__ */ React.createElement("div", { ref, style: { gridColumn: "1 / -1", display: "flex", flexDirection: "column", gap: 12 } }, /* @__PURE__ */ React.createElement("button", { type: "button", onClick: () => say("Abre Brave en su p\xE1gina de noticias. Antes, el aviso del navegador."), style: { ...card, minHeight: 80 } }, /* @__PURE__ */ React.createElement("span", { style: { width: 52, height: 52, borderRadius: 26, flex: "none", background: "var(--nn-medal)", color: "var(--nn-on-medal)", display: "inline-flex", alignItems: "center", justifyContent: "center" } }, /* @__PURE__ */ React.createElement(Glyph, { name: "news", size: 30 })), /* @__PURE__ */ React.createElement("span", { style: { flex: 1, minWidth: 0, display: "flex", flexDirection: "column", gap: 2 } }, /* @__PURE__ */ React.createElement("span", { style: { ...T("button") } }, "Noticias"), /* @__PURE__ */ React.createElement("span", { style: { ...T("help"), fontWeight: 600 } }, "Abre Brave")), /* @__PURE__ */ React.createElement(Glyph, { name: "chevron-right", size: 24 })), /* @__PURE__ */ React.createElement("div", { style: { ...card, cursor: "default", background: "transparent", color: "var(--nn-fg)" } }, /* @__PURE__ */ React.createElement("span", { style: { color: "var(--nn-accent)", display: "inline-flex" } }, /* @__PURE__ */ React.createElement(Glyph, { name: "medicine", size: 28 })), /* @__PURE__ */ React.createElement("span", { style: { flex: 1, display: "flex", flexDirection: "column", gap: 2 } }, /* @__PURE__ */ React.createElement("span", { style: { ...T("button"), fontWeight: 600 } }, "Pastilla de la presi\xF3n"), /* @__PURE__ */ React.createElement("span", { style: { ...T("help"), color: "var(--nn-fg-secondary)" } }, "Hoy a las 20:00"))), drop < 2 && /* @__PURE__ */ React.createElement("button", { type: "button", onClick: () => say("Abre las fotos de la familia, una por una."), style: { position: "relative", height: 76, borderRadius: "var(--nn-radius-card)", overflow: "hidden", border: 0, padding: 0, cursor: "pointer" } }, /* @__PURE__ */ React.createElement(Backdrop, { placeholder: true }), /* @__PURE__ */ React.createElement("span", { style: { position: "absolute", left: 12, bottom: 12, background: "var(--nn-bg)", color: "var(--nn-fg)", borderRadius: "var(--nn-radius-label)", padding: "4px 10px", ...T("help"), fontWeight: 700 } }, "Fotos de la familia")), drop < 1 && /* @__PURE__ */ React.createElement(Note, { tone: "info", title: "La tarjeta de la semana" }, "Tu banco nunca te pide la clave por tel\xE9fono."));
}
const CLASSIC_PAGES = [
  [{ l: "Mensajes", g: "messages" }, { l: "C\xE1mara", g: "camera" }, { l: "Fotos", g: "photos" }, { l: "Familia", g: "family" }, { l: "WhatsApp" }, { l: "Play Store", g: "store", edu: "play" }, { l: "Espacio del tel\xE9fono", g: "storage", to: "S-STORAGE" }, { l: "Espero una entrega", g: "delivery", tone: "warning", to: "S-DELIVERY" }],
  [{ l: "Facebook", edu: "facebook" }, { l: "Calculadora", g: "calculator" }]
];
const CLASSIC_DOCK = [{ l: "Tel\xE9fono", g: "phone", tone: "action", b: 2, bl: "2 llamadas perdidas" }, { l: "Necesito ayuda", g: "sos", tone: "danger", to: "S-SOS" }, { l: "Ayuda", g: "help", tone: "quiet", to: "S-PIN", tv: "enter", b: 1, bl: "1 cosa para tu familiar" }];
function HomeClassic({ v, go, say, setV, forceSheet }) {
  const [page, setPage] = React.useState(0);
  const photo = v === "photo" || v === "clean-photo", drag = v === "drag", hint = v === "hint", empty = v === "empty", badges = v === "badges";
  const clean = String(v).startsWith("clean");
  const withToday = v === "today" || clean;
  const sheet = forceSheet || (v === "menu" ? "menu" : null);
  const pages = empty ? [CLASSIC_PAGES[0], []] : withToday ? [TODAY, ...CLASSIC_PAGES] : CLASSIC_PAGES;
  React.useEffect(() => {
    setPage(v === "today" ? 0 : withToday ? 1 : 0);
  }, [v]);
  const p = Math.min(empty ? 1 : page, pages.length - 1);
  const open = (c) => () => {
    if (drag) return;
    if (c.edu) return go("S-EDU", c.edu);
    if (c.to) return go(c.to, c.tv);
    say("Abre " + c.l + ".");
  };
  const hold = React.useRef(null), sx = React.useRef(null);
  const down = (e) => {
    sx.current = e.clientX;
    if (e.target === e.currentTarget) hold.current = setTimeout(() => setV("menu"), 550);
  };
  const up = (e) => {
    var _a;
    clearTimeout(hold.current);
    const dx = e.clientX - ((_a = sx.current) != null ? _a : e.clientX);
    if (Math.abs(dx) > 50) setPage((x) => Math.max(0, Math.min(pages.length - 1, x + (dx < 0 ? 1 : -1))));
  };
  const icon = (c, i, extra = {}) => /* @__PURE__ */ React.createElement(HomeIcon, { key: c.l + i, label: c.l, glyph: c.g, tone: c.tone || "primary", onPhoto: photo, clean, badge: badges ? c.b || 0 : 0, badgeLabel: c.bl, onClick: open(c), ...extra });
  return /* @__PURE__ */ React.createElement("div", { style: { position: "absolute", inset: 0 } }, /* @__PURE__ */ React.createElement(Backdrop, { placeholder: photo }), /* @__PURE__ */ React.createElement("div", { style: { position: "absolute", inset: 0, display: "flex", flexDirection: "column", padding: "8px 16px 12px", gap: 8 } }, /* @__PURE__ */ React.createElement(DynamicHeader, { onPhoto: photo, size: "medium", time: "10:42", weekday: "Jueves", date: "24 de diciembre", notice: headerNotice(v, go, say), timeAt: String(v).endsWith("-side") ? "side" : "top" }), /* @__PURE__ */ React.createElement(
    "div",
    {
      onPointerDown: down,
      onPointerUp: up,
      onPointerLeave: () => clearTimeout(hold.current),
      style: { flex: 1, minHeight: 0, overflowY: drag ? "hidden" : "auto", borderRadius: 24, border: "2px " + (drag ? "dashed var(--nn-fill-primary)" : "solid transparent"), padding: 6, display: "grid", gridTemplateColumns: "repeat(3, minmax(0,1fr))", gridAutoRows: "min-content", gap: "12px 4px", alignContent: "start", touchAction: "pan-y" }
    },
    pages[p] === TODAY ? /* @__PURE__ */ React.createElement(TodayPage, { say, photo }) : pages[p].length === 0 ? /* @__PURE__ */ React.createElement("div", { style: { gridColumn: "1 / -1", paddingTop: 48 } }, /* @__PURE__ */ React.createElement(Help, { align: "center" }, "No hay nada en esta pantalla.")) : pages[p].map((c, i) => icon(c, i, drag && i === 2 ? { ghost: true } : {})),
    drag && /* @__PURE__ */ React.createElement(Slot, { height: 96, label: "Lugar vac\xEDo en la p\xE1gina" })
  ), hint && /* @__PURE__ */ React.createElement("div", { style: { alignSelf: "center", background: "var(--nn-note-info-bg)", color: "var(--nn-note-info-fg)", borderRadius: 12, padding: "6px 14px", font: "600 var(--nn-help-size)/var(--nn-help-line) var(--nn-font)", textAlign: "center" } }, "Mant\xE9n pulsado un \xEDcono para moverlo."), /* @__PURE__ */ React.createElement(PageDots, { count: pages.length, active: p, onSelect: setPage, marks: withToday ? { 0: { glyph: "today", label: "Hoy" } } : {} }), /* @__PURE__ */ React.createElement("div", { style: { position: "relative" } }, /* @__PURE__ */ React.createElement(Dock, { columns: 3, dragging: drag, onPhoto: photo, clean }, drag ? [icon(CLASSIC_DOCK[0], 0), icon(CLASSIC_DOCK[2], 2), /* @__PURE__ */ React.createElement(Slot, { key: "s1", active: true, height: 96, label: "Lugar vac\xEDo en fijas" })] : CLASSIC_DOCK.map((c, i) => icon(c, i))), drag && /* @__PURE__ */ React.createElement("div", { style: { position: "absolute", left: 222, top: -40, width: 84, pointerEvents: "none" } }, /* @__PURE__ */ React.createElement(HomeIcon, { label: "Fotos", glyph: "photos", lifted: true })))), sheet && /* @__PURE__ */ React.createElement(
    Sheet,
    {
      title: "Esta pantalla",
      onClose: () => setV(forceSheet ? v : "rest"),
      actions: /* @__PURE__ */ React.createElement(React.Fragment, null, sheet !== "last" && /* @__PURE__ */ React.createElement(Button, { variant: "secondary", onClick: () => say("Se agreg\xF3 la pantalla 3.") }, "Agregar una pantalla"), /* @__PURE__ */ React.createElement(Button, { variant: "secondary", onClick: () => say("Los \xEDconos pasan a la pantalla anterior.") }, "Quitar esta pantalla"))
    },
    sheet === "last" ? "Ya tienes el m\xE1ximo de pantallas. Puedes quitar esta; sus \xEDconos pasan a la anterior." : "Agrega una pantalla, o quita esta. Los \xEDconos de la que quitas pasan a la anterior."
  ));
}
function OverlayScreen(props) {
  if (props.v === "dialog") return /* @__PURE__ */ React.createElement(HomeBasic, { ...props, v: "missing", setV: () => props.say("Se cerr\xF3 el di\xE1logo.") });
  return /* @__PURE__ */ React.createElement(HomeClassic, { ...props, v: "rest", forceSheet: props.v, setV: () => props.say("Se cerr\xF3 el men\xFA.") });
}
window.NONNO_SCREENS = Object.assign(window.NONNO_SCREENS || {}, { "S-HOME-BASIC": HomeBasic, "S-HOME-CLASSIC": HomeClassic, "S-OVERLAY": OverlayScreen });
})(); } catch (e) { __ds_ns.__errors.push({ path: "ui_kits/nonno-app/HomeScreens.jsx", error: String((e && e.message) || e) }); }

// ui_kits/nonno-app/PersonScreens.jsx
try { (() => {
const NNp = window.NonnoLauncherDesignSystem_71753f;
const P = { ...NNp };
function EduScreen({ v, back, home, say }) {
  const [left, setLeft] = React.useState(15);
  React.useEffect(() => {
    if (v !== "bank") return void 0;
    setLeft(15);
    const t = setInterval(() => setLeft((x) => Math.max(0, x - 1)), 1e3);
    return () => clearInterval(t);
  }, [v]);
  if (v === "bank") {
    return /* @__PURE__ */ React.createElement(P.Screen, { onBack: back, footer: /* @__PURE__ */ React.createElement(React.Fragment, null, /* @__PURE__ */ React.createElement(P.Button, { variant: "secondary", onClick: home }, "Volver al inicio"), left === 0 ? /* @__PURE__ */ React.createElement(P.Button, { onClick: () => say("Abre la app del banco.") }, "Abrir Mi Banco") : /* @__PURE__ */ React.createElement(P.Help, { align: "center" }, "Puedes abrirla en ", left, " segundos.")) }, /* @__PURE__ */ React.createElement("div", { style: { height: 8 } }), /* @__PURE__ */ React.createElement(P.ScreenHeader, { eyebrow: "Vas a abrir" }, "Mi Banco"), /* @__PURE__ */ React.createElement(P.Note, { tone: "warn", size: "large", title: "Est\xE1s en una llamada con un n\xFAmero que no tienes guardado." }, "Tu banco nunca te pide abrir la app durante una llamada. Si alguien te lo pide, cuelga."));
  }
  const names = { play: "Play Store", facebook: "Facebook", browser: "Navegador", files: "Archivos", settings: "Ajustes", missing: "Play Store" };
  const name = names[v] || "Play Store";
  const missing = v === "missing";
  return /* @__PURE__ */ React.createElement(P.Screen, { onBack: back, footer: missing ? /* @__PURE__ */ React.createElement(P.Button, { variant: "secondary", onClick: home }, "Volver al inicio") : /* @__PURE__ */ React.createElement(P.Button, { onClick: () => say("Abre " + name + ".") }, "Abrir ", name) }, /* @__PURE__ */ React.createElement("div", { style: { height: 8 } }), /* @__PURE__ */ React.createElement(P.ScreenHeader, { eyebrow: "Vas a abrir" }, name), /* @__PURE__ */ React.createElement(P.Note, { tone: "warn", size: "large", title: "Si un anuncio dice que el tel\xE9fono se va a llenar en minutos, es una estafa." }, "No instales nada. Preg\xFAntale a tu familiar."), missing && /* @__PURE__ */ React.createElement(P.Note, { tone: "danger" }, "Este tel\xE9fono no tiene esa app."));
}
function StorageScreen({ v, back, say }) {
  const low = v === "low";
  const free = low ? 2 : 12, total = 64;
  return /* @__PURE__ */ React.createElement(P.Screen, { onBack: back, footer: /* @__PURE__ */ React.createElement(P.Button, { onClick: () => say("Abre Almacenamiento en Ajustes.") }, "Ver el espacio en Ajustes") }, /* @__PURE__ */ React.createElement(P.ScreenHeader, null, "Espacio del tel\xE9fono"), /* @__PURE__ */ React.createElement("div", { style: { display: "flex", flexDirection: "column", gap: 8, padding: "8px 0" } }, /* @__PURE__ */ React.createElement("span", { style: { font: "700 var(--nn-code-size)/var(--nn-code-line) var(--nn-font)", color: "var(--nn-fg)" } }, free, " GB libres"), /* @__PURE__ */ React.createElement("span", { style: { font: "600 var(--nn-date-size)/var(--nn-date-line) var(--nn-font)", color: "var(--nn-fg-secondary)" } }, "de ", total, " GB"), /* @__PURE__ */ React.createElement("div", { "aria-hidden": "true", style: { height: 16, borderRadius: 8, background: "var(--nn-container)", overflow: "hidden", marginTop: 8 } }, /* @__PURE__ */ React.createElement("div", { style: { width: (total - free) / total * 100 + "%", height: "100%", background: low ? "var(--nn-fill-warning)" : "var(--nn-fill-primary)" } })), low && /* @__PURE__ */ React.createElement(P.Help, { tone: "default" }, "Queda poco. Las fotos y los videos son lo que m\xE1s ocupa.")), /* @__PURE__ */ React.createElement(P.Body, null, "Nonno no borra archivos ni cierra apps. El tel\xE9fono limpia solo su memoria de trabajo."), /* @__PURE__ */ React.createElement(P.Note, { tone: "warn", title: "Si un anuncio dice que el tel\xE9fono se va a llenar en minutos, es una estafa." }, "No instales nada. Preg\xFAntale a tu familiar."));
}
function FamilyScreen({ v, back, go }) {
  if (v === "unpaired") {
    return /* @__PURE__ */ React.createElement(P.Screen, { onBack: back }, /* @__PURE__ */ React.createElement(P.ScreenHeader, null, "Familia"), /* @__PURE__ */ React.createElement(P.Body, { strong: true }, "Todav\xEDa no hay un familiar emparejado."), /* @__PURE__ */ React.createElement(P.Body, null, "P\xEDdele a quien te ayuda con el tel\xE9fono que abra Ayuda contigo. Lo hacen juntos, en el mismo lugar."));
  }
  return /* @__PURE__ */ React.createElement(P.Screen, { onBack: back, footer: /* @__PURE__ */ React.createElement(P.Button, { onClick: () => go("S-SEND", "family") }, "Escribir a mi familiar") }, /* @__PURE__ */ React.createElement(P.ScreenHeader, null, "Familia"), /* @__PURE__ */ React.createElement("div", { style: { background: "var(--nn-container)", borderRadius: 24, padding: 20, display: "flex", alignItems: "center", gap: 16 } }, /* @__PURE__ */ React.createElement(P.AppMark, { glyph: "family", size: 56 }), /* @__PURE__ */ React.createElement("div", { style: { display: "flex", flexDirection: "column", gap: 2 } }, /* @__PURE__ */ React.createElement(P.Help, null, "Tu familiar"), /* @__PURE__ */ React.createElement("span", { style: { font: "600 var(--nn-label-size)/var(--nn-label-line) var(--nn-font)", fontVariantNumeric: "tabular-nums" } }, "+56 9 5555 0123"))), /* @__PURE__ */ React.createElement(P.Body, null, "El mensaje se abre ya escrito. T\xFA lo env\xEDas."));
}
function SosScreen({ v, back, go }) {
  if (v === "unpaired") {
    return /* @__PURE__ */ React.createElement(P.Screen, { onBack: back }, /* @__PURE__ */ React.createElement(P.ScreenHeader, null, "Necesito ayuda"), /* @__PURE__ */ React.createElement(P.Body, { strong: true }, "Todav\xEDa no hay un familiar emparejado."), /* @__PURE__ */ React.createElement(P.Body, null, "P\xEDdele a quien te ayuda con el tel\xE9fono que lo empareje en Ayuda. Mientras tanto, usa Tel\xE9fono para llamar."), /* @__PURE__ */ React.createElement(P.Help, null, "Esto no llama a emergencias."));
  }
  return /* @__PURE__ */ React.createElement(P.Screen, { onBack: back, footer: /* @__PURE__ */ React.createElement(P.Button, { variant: "danger", onClick: () => go("S-SEND", "sos") }, "Escribir mensaje de ayuda") }, /* @__PURE__ */ React.createElement(P.ScreenHeader, null, "Necesito ayuda"), /* @__PURE__ */ React.createElement(P.Body, null, "Esto prepara un mensaje para tu familiar. T\xFA lo env\xEDas."), /* @__PURE__ */ React.createElement(P.Note, { tone: "warn" }, "Si lo permites, el mensaje lleva un mapa aproximado de d\xF3nde est\xE1s."), /* @__PURE__ */ React.createElement(P.Help, null, "Esto no llama a emergencias."));
}
function SendScreen({ v, back, say }) {
  const msg = { family: "Ll\xE1mame cuando puedas.", sos: "Necesito ayuda. Estoy aqu\xED: maps.google.com/?q=-33.45,-70.66", call: "Recib\xED una llamada de un n\xFAmero que no conozco. Por favor ll\xE1mame.", noapp: "Ll\xE1mame cuando puedas." }[v];
  return /* @__PURE__ */ React.createElement(P.Screen, { onBack: back }, /* @__PURE__ */ React.createElement(P.ScreenHeader, null, "Elige c\xF3mo enviarlo"), /* @__PURE__ */ React.createElement("div", { style: { border: "2px solid var(--nn-outline)", borderRadius: 24, padding: 16, display: "flex", flexDirection: "column", gap: 8, background: "var(--nn-raised)" } }, /* @__PURE__ */ React.createElement(P.Help, null, "Para: tu familiar \xB7 +56 9 5555 0123"), /* @__PURE__ */ React.createElement("span", { style: { font: "400 var(--nn-body-size)/var(--nn-body-line) var(--nn-font)", color: "var(--nn-fg)", overflowWrap: "anywhere" } }, "\xAB", msg, "\xBB"), /* @__PURE__ */ React.createElement(P.Help, null, "Esto se va a enviar")), v === "noapp" ? /* @__PURE__ */ React.createElement(P.Note, { tone: "danger" }, "Este tel\xE9fono no tiene WhatsApp ni Mensajes. P\xEDdele ayuda a tu familiar.") : /* @__PURE__ */ React.createElement(React.Fragment, null, /* @__PURE__ */ React.createElement(P.Button, { onClick: () => say("Abre WhatsApp con el mensaje escrito.") }, "WhatsApp"), /* @__PURE__ */ React.createElement(P.Button, { variant: "secondary", onClick: () => say("Abre Mensajes con el texto escrito.") }, "Mensaje de texto"), /* @__PURE__ */ React.createElement(P.Help, null, "T\xFA pulsas Enviar en la otra app. Nonno no lo env\xEDa por ti.")));
}
function DeliveryScreen({ v, setV, back, go, say }) {
  const [d, setD] = React.useState("2h");
  if (v === "open") {
    return /* @__PURE__ */ React.createElement(P.Screen, { onBack: back, footer: /* @__PURE__ */ React.createElement(P.Button, { variant: "secondary", onClick: () => go("S-PIN", "enter") }, "Terminarla ahora") }, /* @__PURE__ */ React.createElement(P.ScreenHeader, null, "Ventana de entrega"), /* @__PURE__ */ React.createElement("div", { style: { display: "flex", flexDirection: "column", gap: 4 } }, /* @__PURE__ */ React.createElement(P.Help, null, "Abierta hasta las"), /* @__PURE__ */ React.createElement("span", { style: { font: "700 var(--nn-code-size)/var(--nn-code-line) var(--nn-font)" } }, "14:30")), /* @__PURE__ */ React.createElement(P.Body, null, "Las llamadas siguen sonando."), /* @__PURE__ */ React.createElement(P.Note, { tone: "warn" }, "Un repartidor nunca pide claves ni c\xF3digos."), /* @__PURE__ */ React.createElement(P.Help, null, "Terminarla antes pide el PIN."));
  }
  if (v === "off") return /* @__PURE__ */ React.createElement(P.Screen, { onBack: back }, /* @__PURE__ */ React.createElement(P.ScreenHeader, null, "La ventana de entrega est\xE1 apagada"), /* @__PURE__ */ React.createElement(P.Body, null, "Tu familiar la apag\xF3 en Opciones. Las llamadas suenan como siempre."));
  if (v === "nopin") return /* @__PURE__ */ React.createElement(P.Screen, { onBack: back }, /* @__PURE__ */ React.createElement(P.ScreenHeader, null, "Espero una entrega"), /* @__PURE__ */ React.createElement(P.Body, null, "Para abrirla hace falta el PIN, y todav\xEDa no hay uno."), /* @__PURE__ */ React.createElement(P.Help, null, "P\xEDdele a tu familiar que elija un PIN en Ayuda."));
  if (v === "link") return /* @__PURE__ */ React.createElement(P.Screen, { onBack: back, footer: /* @__PURE__ */ React.createElement(P.Button, { onClick: back }, "Listo") }, /* @__PURE__ */ React.createElement(P.ScreenHeader, null, "Ventana de entrega"), /* @__PURE__ */ React.createElement(P.Body, { strong: true }, "La ventana de entrega est\xE1 abierta hasta las 14:30."), /* @__PURE__ */ React.createElement(P.Body, null, "Tu familiar la envi\xF3. Las llamadas siguen sonando."));
  const helper = v === "helper";
  const opts1 = [{ value: "1h", label: "1 hora", hint: "Hasta las 11:42" }, { value: "2h", label: "2 horas", hint: "Hasta las 12:42" }, { value: "4h", label: "4 horas", hint: "Hasta las 14:42" }];
  return /* @__PURE__ */ React.createElement(P.Screen, { onBack: back, footer: /* @__PURE__ */ React.createElement(P.Button, { onClick: () => helper ? say("Abre Compartir con el enlace nonno://delivery.") : setV("open") }, helper ? "Enviar la ventana" : "Abrir la ventana") }, /* @__PURE__ */ React.createElement(P.ScreenHeader, { eyebrow: helper ? "Para el tel\xE9fono de tu familiar" : void 0 }, "\xBFPor cu\xE1nto tiempo?"), /* @__PURE__ */ React.createElement(P.Note, { tone: "warn" }, "El tel\xE9fono sigue sonando. Un repartidor nunca pide claves ni c\xF3digos."), /* @__PURE__ */ React.createElement(P.Help, { tone: "default" }, "Un rato"), /* @__PURE__ */ React.createElement(P.Choice, { value: d, onChange: setD, options: opts1 }), /* @__PURE__ */ React.createElement(P.Help, { tone: "default" }, "Todo el d\xEDa"), /* @__PURE__ */ React.createElement(P.Choice, { columns: 1, value: d, onChange: setD, options: [{ value: "day", label: "Hasta la noche", hint: "Hasta las 23:59" }] }), helper && /* @__PURE__ */ React.createElement(P.Help, null, "Esto escribe un mensaje con un enlace. T\xFA pulsas Enviar. Solo funciona en el tel\xE9fono emparejado."));
}
function NotifStage({ children }) {
  return /* @__PURE__ */ React.createElement("div", { style: { position: "absolute", inset: 0 } }, /* @__PURE__ */ React.createElement("div", { style: { position: "absolute", inset: 0, opacity: 0.35, pointerEvents: "none" } }, /* @__PURE__ */ React.createElement(window.NONNO_SCREENS.S_HOME_PREVIEW, null)), /* @__PURE__ */ React.createElement("div", { style: { position: "absolute", inset: 0, background: "var(--nn-scrim)" } }), /* @__PURE__ */ React.createElement("div", { style: { position: "absolute", left: 12, right: 12, top: 12, display: "flex", flexDirection: "column", gap: 12 } }, children));
}
function NotifCall({ v, go, say }) {
  const t = {
    verde: ["Llamada esperada", "Tu entrega sigue abierta hasta las 14:30. Un repartidor nunca pide claves ni c\xF3digos."],
    amarillo: ["N\xFAmero que no tienes guardado", "Puede ser un repartidor. Nunca des claves ni c\xF3digos."],
    naranja: ["Esta llamada tiene se\xF1ales de estafa", "Nunca des claves ni c\xF3digos."],
    rojo: ["Esto parece una estafa", "Nunca des claves, c\xF3digos ni dinero."]
  }[v];
  return /* @__PURE__ */ React.createElement(NotifStage, null, /* @__PURE__ */ React.createElement(P.Notification, { level: v, title: t[0], text: t[1], actions: [{ label: "Es un repartidor", onClick: () => say("Ese n\xFAmero pesa menos durante la ventana.") }, { label: "No lo conozco", onClick: () => go("S-SEND", "call") }] }), /* @__PURE__ */ React.createElement("div", { style: { background: "var(--nn-raised)", borderRadius: 24, padding: 16, font: "400 18px/24px var(--nn-font)", color: "var(--nn-on-raised)", opacity: 0.9 } }, "La llamada sigue sonando en la pantalla del tel\xE9fono."));
}
function NotifApp({ v, go }) {
  return /* @__PURE__ */ React.createElement(NotifStage, null, v === "many" ? /* @__PURE__ */ React.createElement(P.Notification, { title: "Se instalaron 3 apps nuevas", text: "No est\xE1n en el inicio. Toca para revisarlas.", onClick: () => go("S-NEWAPP", "list") }) : /* @__PURE__ */ React.createElement(P.Notification, { title: "TikTok no est\xE1 en el inicio", text: "Se instal\xF3 hoy. Toca para decidir.", onClick: () => go("S-NEWAPP", "card") }));
}
window.NONNO_SCREENS = Object.assign(window.NONNO_SCREENS || {}, {
  "S-EDU": EduScreen,
  "S-STORAGE": StorageScreen,
  "S-FAMILY": FamilyScreen,
  "S-SOS": SosScreen,
  "S-SEND": SendScreen,
  "S-DELIVERY": DeliveryScreen,
  "S-NOTIF-CALL": NotifCall,
  "S-NOTIF-APP": NotifApp,
  S_HOME_PREVIEW: () => React.createElement(window.NONNO_SCREENS["S-HOME-BASIC"], { v: "normal", go() {
  }, say() {
  }, setV() {
  } })
});
})(); } catch (e) { __ds_ns.__errors.push({ path: "ui_kits/nonno-app/PersonScreens.jsx", error: String((e && e.message) || e) }); }

// ui_kits/nonno-app/Shell.jsx
try { (() => {
const { useState, useEffect } = React;
const kitTag = { queda: ["Se queda", "#E7E2D6", "#14213D"], cambia: ["Cambia", "#E7F3F8", "#0B4F6C"], funde: ["Se funde", "#FFF4D6", "#5A4300"], nueva: ["Nueva", "#DDF1E6", "#09623A"] };
const KIT_PALETTES = [["petroleo", "Petr\xF3leo", "#0B4F6C"], ["marino", "Marino", "#1F3A6B"], ["indigo", "\xCDndigo", "#3B3B8F"], ["ciruela", "Ciruela", "#5E2A5C"], ["cacao", "Cacao", "#6A3B22"], ["grafito", "Grafito", "#33404F"]];
function KitPhone({ theme, palette, scale, children, onHome, onBack, toast }) {
  return /* @__PURE__ */ React.createElement("div", { style: { width: 384, flex: "none", background: "#0B1220", borderRadius: 44, padding: 12, boxShadow: "0 24px 60px rgba(20,33,61,.28)" } }, /* @__PURE__ */ React.createElement("div", { "data-theme": theme, "data-palette": palette, "data-nn": true, style: { "--nn-text-scale": scale, width: 360, height: 800, borderRadius: 32, overflow: "hidden", display: "flex", flexDirection: "column", background: "var(--nn-bg)", position: "relative" } }, /* @__PURE__ */ React.createElement("div", { style: { height: 28, flex: "none", display: "flex", alignItems: "center", justifyContent: "space-between", padding: "0 20px", font: "600 14px/1 var(--nn-font)", color: "var(--nn-fg)", background: "var(--nn-bg)" } }, /* @__PURE__ */ React.createElement("span", null, "10:42"), /* @__PURE__ */ React.createElement("span", { style: { opacity: 0.7 } }, "4G \xB7 82 %")), /* @__PURE__ */ React.createElement("div", { style: { flex: 1, minHeight: 0, position: "relative" } }, children), /* @__PURE__ */ React.createElement("div", { style: { height: 36, flex: "none", display: "flex", alignItems: "center", justifyContent: "center", gap: 56, background: "var(--nn-bg)", borderTop: "1px solid var(--nn-container)" } }, /* @__PURE__ */ React.createElement("button", { onClick: onBack, title: "Atr\xE1s del sistema", style: kitNavBtn }, "\u25C1 Atr\xE1s"), /* @__PURE__ */ React.createElement("button", { onClick: onHome, title: "Inicio del tel\xE9fono", style: kitNavBtn }, "\u25CB Inicio")), toast && /* @__PURE__ */ React.createElement("div", { style: { position: "absolute", left: 24, right: 24, bottom: 52, background: "#14213D", color: "#FFFCF5", borderRadius: 16, padding: "12px 16px", font: "500 16px/22px var(--nn-font)", zIndex: 90, textAlign: "center" } }, toast)));
}
const kitNavBtn = { background: "transparent", border: 0, color: "var(--nn-fg-secondary)", font: "600 13px/1 var(--nn-font)", cursor: "pointer", padding: "8px 10px" };
function KitNotes({ id, v, setV, open, setOpen }) {
  const n = window.NONNO_NOTES[id];
  if (!n) return null;
  const h = { font: "700 12px/16px var(--nn-font)", letterSpacing: ".08em", textTransform: "uppercase", color: "#43506B", margin: "16px 0 6px" };
  return /* @__PURE__ */ React.createElement("div", { style: { flex: "1 1 280px", maxWidth: 460, font: "400 13px/19px var(--nn-font)", color: "#14213D" } }, /* @__PURE__ */ React.createElement("div", { style: { font: "600 13px/16px var(--nn-font)", color: "#43506B" } }, id, " \xB7 ", n.shell), /* @__PURE__ */ React.createElement("h2", { style: { font: "700 20px/26px var(--nn-font)", margin: "2px 0 6px" } }, n.title), /* @__PURE__ */ React.createElement("div", { style: { display: "grid", gridTemplateColumns: "auto 1fr", gap: "4px 12px" } }, /* @__PURE__ */ React.createElement("b", null, "Qui\xE9n"), /* @__PURE__ */ React.createElement("span", null, n.who), /* @__PURE__ */ React.createElement("b", null, "Acci\xF3n"), /* @__PURE__ */ React.createElement("span", null, n.main)), /* @__PURE__ */ React.createElement("div", { style: h }, "Estados"), /* @__PURE__ */ React.createElement("div", { style: { display: "flex", flexWrap: "wrap", gap: 6 } }, n.variants.map(([k, l]) => /* @__PURE__ */ React.createElement("button", { key: k, onClick: () => setV(k), style: { font: "600 12px/16px var(--nn-font)", padding: "5px 10px", borderRadius: 999, cursor: "pointer", border: "2px solid " + (v === k ? "#0B4F6C" : "#C9C2B2"), background: v === k ? "#0B4F6C" : "#FFFCF5", color: v === k ? "#FFFCF5" : "#14213D" } }, l))), /* @__PURE__ */ React.createElement("button", { onClick: () => setOpen(!open), style: { marginTop: 16, display: "flex", alignItems: "center", gap: 6, font: "700 12px/16px var(--nn-font)", padding: "6px 12px", borderRadius: 8, cursor: "pointer", border: "2px solid #14213D", background: open ? "#14213D" : "transparent", color: open ? "#FFFCF5" : "#14213D" } }, open ? "Ocultar notas" : "Ver notas", " \xB7 piezas, reglas", n.flags.length ? " \xB7 " + n.flags.length + " por confirmar" : ""), open && /* @__PURE__ */ React.createElement(React.Fragment, null, /* @__PURE__ */ React.createElement("div", { style: h }, "Piezas, de arriba abajo"), /* @__PURE__ */ React.createElement("div", { style: { display: "flex", flexDirection: "column", gap: 8 } }, n.pieces.map(([c, tag, t], i) => /* @__PURE__ */ React.createElement("div", { key: i, style: { display: "grid", gridTemplateColumns: "72px 1fr", gap: 8, alignItems: "start" } }, /* @__PURE__ */ React.createElement("span", { style: { font: "700 11px/14px var(--nn-font)", padding: "3px 6px", borderRadius: 6, background: kitTag[tag][1], color: kitTag[tag][2], textAlign: "center" } }, kitTag[tag][0]), /* @__PURE__ */ React.createElement("span", null, /* @__PURE__ */ React.createElement("b", null, c), t ? " \u2014 " + t : "")))), /* @__PURE__ */ React.createElement("div", { style: { ...h, color: "#A61B1B" } }, "No cambia (comportamiento del brief)"), /* @__PURE__ */ React.createElement("ul", { style: { margin: 0, paddingLeft: 18, color: "#A61B1B" } }, n.rules.map((r, i) => /* @__PURE__ */ React.createElement("li", { key: i }, r))), n.flags.length > 0 && /* @__PURE__ */ React.createElement(React.Fragment, null, /* @__PURE__ */ React.createElement("div", { style: { ...h, color: "#A61B1B" } }, "Toca una regla roja \xB7 por confirmar"), n.flags.map((f, i) => /* @__PURE__ */ React.createElement("div", { key: i, style: { border: "2px solid #A61B1B", background: "#FBEAEA", color: "#7A1414", borderRadius: 10, padding: "8px 10px", marginBottom: 8 } }, /* @__PURE__ */ React.createElement("b", null, "! "), f)))));
}
function KitApp() {
  const saved = (() => {
    try {
      return JSON.parse(localStorage.getItem("nonno-kit-v2") || "{}");
    } catch (e) {
      return {};
    }
  })();
  const [stack, setStack] = useState(saved.stack || [["S-HOME-BASIC", "normal"]]);
  const [theme, setTheme] = useState(saved.theme || "light");
  const [palette, setPalette] = useState(saved.palette || "petroleo");
  const [scale, setScale] = useState(1);
  const [notes, setNotes] = useState(!!saved.notes);
  const [toast, setToast] = useState(null);
  const [app, setApp] = useState({ paired: true });
  useEffect(() => {
    localStorage.setItem("nonno-kit-v2", JSON.stringify({ stack, theme, palette, notes }));
  }, [stack, theme, palette, notes]);
  const [id, v] = stack[stack.length - 1];
  const first = (s) => window.NONNO_NOTES[s].variants[0][0];
  const say = (t) => {
    setToast(t);
    clearTimeout(window.__kt);
    window.__kt = setTimeout(() => setToast(null), 2200);
  };
  const nav = {
    v,
    app,
    setApp,
    say,
    palette,
    setPalette,
    setV: (nv) => setStack((s) => [...s.slice(0, -1), [id, nv]]),
    go: (s, nv) => setStack((st) => [...st, [s, nv || first(s)]]),
    replace: (s, nv) => setStack((st) => [...st.slice(0, -1), [s, nv || first(s)]]),
    back: () => setStack((st) => st.length > 1 ? st.slice(0, -1) : st),
    home: () => setStack([[app.mode === "classic" ? "S-HOME-CLASSIC" : "S-HOME-BASIC", app.mode === "classic" ? "rest" : "normal"]])
  };
  const isHome = id.startsWith("S-HOME");
  const Comp = window.NONNO_SCREENS[id];
  const jump = (s) => setStack(s.startsWith("S-HOME") ? [[s, first(s)]] : [["S-HOME-BASIC", "normal"], [s, first(s)]]);
  return /* @__PURE__ */ React.createElement("div", { style: { display: "flex", flexWrap: "wrap", gap: 28, padding: 24, alignItems: "start", minHeight: "100vh", boxSizing: "border-box", background: "#EFE8D8" } }, /* @__PURE__ */ React.createElement("nav", { style: { width: 190, flex: "none", display: "flex", flexDirection: "column", gap: 4, font: "500 13px/17px var(--nn-font)", color: "#14213D" } }, /* @__PURE__ */ React.createElement("div", { style: { display: "flex", alignItems: "center", gap: 10, marginBottom: 12 } }, /* @__PURE__ */ React.createElement("img", { src: "../../assets/brand/nonno-icon.svg", alt: "", style: { width: 36, height: 36, borderRadius: 10 } }), /* @__PURE__ */ React.createElement("div", null, /* @__PURE__ */ React.createElement("div", { style: { font: "700 18px/22px var(--nn-font)" } }, "Nonno"), /* @__PURE__ */ React.createElement("div", { style: { fontSize: 13, color: "#43506B" } }, "Recomposici\xF3n de UX"))), window.NONNO_ORDER.map(([g, ids]) => /* @__PURE__ */ React.createElement("div", { key: g, style: { display: "flex", flexDirection: "column", gap: 2, marginBottom: 10 } }, /* @__PURE__ */ React.createElement("div", { style: { font: "700 11px/16px var(--nn-font)", letterSpacing: ".08em", textTransform: "uppercase", color: "#43506B", margin: "6px 0 4px" } }, g), ids.map((s) => /* @__PURE__ */ React.createElement("button", { key: s, onClick: () => jump(s), style: { textAlign: "left", border: 0, borderRadius: 10, padding: "4px 8px", cursor: "pointer", background: s === id ? "#14213D" : "transparent", color: s === id ? "#FFFCF5" : "#14213D", font: "inherit" } }, /* @__PURE__ */ React.createElement("span", { style: { opacity: 0.65, fontSize: 11, display: "block" } }, s), window.NONNO_NOTES[s].title)))), /* @__PURE__ */ React.createElement("div", { style: { font: "700 11px/16px var(--nn-font)", letterSpacing: ".08em", textTransform: "uppercase", color: "#43506B", margin: "6px 0 4px" } }, "Vista"), /* @__PURE__ */ React.createElement("div", { style: { display: "flex", gap: 4 } }, [["light", "Claro"], ["dark", "Oscuro"]].map(([k, l]) => /* @__PURE__ */ React.createElement("button", { key: k, onClick: () => setTheme(k), style: kitSeg(theme === k) }, l))), /* @__PURE__ */ React.createElement("div", { style: { display: "flex", gap: 4, marginTop: 4 } }, [1, 1.25, 1.5, 1.75].map((k) => /* @__PURE__ */ React.createElement("button", { key: k, onClick: () => setScale(k), style: kitSeg(scale === k) }, k === 1 ? "1\xD7" : k + "\xD7"))), /* @__PURE__ */ React.createElement("div", { style: { fontSize: 12, color: "#43506B", marginTop: 4 } }, "Tama\xF1o de texto de Nonno"), /* @__PURE__ */ React.createElement("div", { style: { font: "700 11px/16px var(--nn-font)", letterSpacing: ".08em", textTransform: "uppercase", color: "#43506B", margin: "10px 0 4px" } }, "Color"), /* @__PURE__ */ React.createElement("div", { style: { display: "grid", gridTemplateColumns: "1fr 1fr", gap: 4 } }, KIT_PALETTES.map(([k, l, hex]) => /* @__PURE__ */ React.createElement("button", { key: k, onClick: () => setPalette(k), "aria-pressed": palette === k, style: { ...kitSeg(palette === k), display: "flex", alignItems: "center", gap: 6, justifyContent: "flex-start" } }, /* @__PURE__ */ React.createElement("span", { "aria-hidden": "true", style: { width: 14, height: 14, borderRadius: 999, background: hex, border: "2px solid #FFFCF5", boxShadow: "0 0 0 1px #14213D", flex: "none" } }), l))), /* @__PURE__ */ React.createElement("div", { style: { fontSize: 12, color: "#43506B", marginTop: 4 } }, "Lo elige el familiar en Opciones \u2192 Inicio y apariencia \u2192 Color.")), /* @__PURE__ */ React.createElement("div", { style: { position: "sticky", top: 28, flex: "none" } }, /* @__PURE__ */ React.createElement(KitPhone, { theme, palette, scale, toast, onHome: nav.home, onBack: () => isHome ? say("Atr\xE1s no sale de Nonno.") : nav.back() }, Comp ? /* @__PURE__ */ React.createElement(Comp, { key: id, ...nav }) : null)), /* @__PURE__ */ React.createElement(KitNotes, { id, v, setV: nav.setV, open: notes, setOpen: setNotes }));
}
const kitSeg = (on) => ({ flex: 1, font: "600 13px/16px var(--nn-font)", padding: "7px 6px", borderRadius: 8, cursor: "pointer", border: "2px solid " + (on ? "#14213D" : "#C9C2B2"), background: on ? "#14213D" : "transparent", color: on ? "#FFFCF5" : "#14213D" });
Object.assign(window, { KitApp });
})(); } catch (e) { __ds_ns.__errors.push({ path: "ui_kits/nonno-app/Shell.jsx", error: String((e && e.message) || e) }); }

// ui_kits/nonno-app/ds-fallback.js
try { (() => {
(function() {
  var NS = "NonnoLauncherDesignSystem_71753f";
  if (window[NS]) return;
  var base = document.currentScript.getAttribute("data-base") || "../..";
  var files = ["core/Glyph", "core/AppMark", "text/ScreenHeader", "text/Body", "text/Help", "actions/Button", "actions/BackButton", "actions/HelpDoor", "feedback/Note", "feedback/Chip", "feedback/Sheet", "forms/Field", "forms/Choice", "forms/SwitchRow", "forms/Section", "forms/ValueRow", "forms/ListRow", "pin/Keypad", "pin/PinMask", "pin/Code", "pin/QrBlock", "home/Clock", "home/Tile", "home/HomeIcon", "home/Dock", "home/Slot", "home/PageDots", "home/Backdrop", "shells/Screen", "shells/Notification"];
  var src = "", all = [];
  files.forEach(function(f) {
    var x = new XMLHttpRequest();
    x.open("GET", base + "/components/" + f + ".jsx", false);
    x.send();
    var t = x.responseText;
    var names = [];
    t.replace(/export function (\w+)/g, function(_, n) {
      names.push(n);
    });
    all = all.concat(names);
    t = t.replace(/^import .*$/mg, "").replace(/export function/g, "function");
    src += "const {" + names.join(",") + "} = (function(){" + t + "\nreturn {" + names.join(",") + "};})();\n";
  });
  src += "window." + NS + " = {" + all.join(",") + "};";
  (0, eval)(Babel.transform(src, { presets: ["react"] }).code);
})();
})(); } catch (e) { __ds_ns.__errors.push({ path: "ui_kits/nonno-app/ds-fallback.js", error: String((e && e.message) || e) }); }

// ui_kits/nonno-app/notes.js
try { (() => {
window.NONNO_NOTES = {
  "S-HOME-BASIC": {
    title: "Inicio b\xE1sico",
    who: "Persona",
    shell: "SH-HOME-BASIC",
    main: "Abrir una app o una acci\xF3n con un toque.",
    variants: [["normal", "Sin foto"], ["photo", "Con foto"], ["silent", "Aviso: hora arriba"], ["silent-side", "Aviso: hora al lado"], ["internet", "Sin internet"], ["protection", "Sin filtro"], ["danger", "App peligrosa"], ["risky", "Despu\xE9s de una llamada"], ["access", "Acceso especial"], ["storage", "Casi lleno"], ["badges", "Insignias"], ["today", "Hoy y Noticias"], ["delivery", "Entrega abierta"], ["nohelp", "Ayuda oculta"], ["missing", "App ausente"]],
    pieces: [
      ["C-BACKDROP", "queda", "Crema, oscuro o foto local. Con foto, los botones ya son opacos: solo el reloj necesita pastilla."],
      ["C-HEADER (Dynamic Header)", "nueva", "Arriba, de un solo alto: el reloj, o un aviso en su lugar. Con un aviso, la hora queda en una l\xEDnea corta (\xAB10:42 \xB7 Jueves\xBB, arriba o al lado; JC elige) y el aviso muestra su frase y su bot\xF3n. El reloj se acomoda escondido en la misma celda, as\xED el Dynamic Header tiene siempre su alto y la grilla no se mueve. Solo con texto muy grande un aviso m\xE1s alto que el reloj la hace crecer; nunca se corta el texto. Reemplaza a la banda del inicio."],
      ["C-CLOCK", "cambia", "Tonal profundo (plan 019): hora 84/88 semibold con cifras tabulares, el d\xEDa en el color principal (26), la fecha en secundario (22), centrado. Vive dentro del Dynamic Header."],
      ["C-TILE", "cambia", "Tonal profundo: los de cada d\xEDa son un bloque de color (el color al 34 % sobre crema), borde de 2 en el color pleno, medall\xF3n de 48 y el nombre centrados, en la tinta del color. Radio 28, alto 132. Tel\xE9fono sigue en verde s\xF3lido y Necesito ayuda en rojo s\xF3lido. El color lo elige el familiar entre seis (barra izquierda \u2192 Color)."],
      ["Filas tranquilas", "cambia", "Sin relleno, borde neutro de 2, radio 20, alto 72, \xEDcono en el color y chevron: Espero una entrega, Espacio del tel\xE9fono, Ayuda."],
      ["C-TILE ancho", "funde", "Ya no hay bot\xF3n ancho: con la entrega abierta, su bot\xF3n queda en su lugar y dice hasta cu\xE1ndo (\xABEntrega hasta las 14:30\xBB). No es un aviso del Dynamic Header (JC, 2026-12-28)."],
      ["Banda del inicio", "funde", "Entra en el Dynamic Header: un aviso a la vez, el de mayor prioridad (HeaderSlot), en el lugar del reloj."],
      ["Avisos nuevos", "nueva", "Del inventario del 2026-12-28, cada uno con su interruptor: Nonno no puede avisar de las llamadas, app peligrosa instalada, despu\xE9s de una llamada con se\xF1ales de estafa, una app puede ver el tel\xE9fono (antes una pantalla entera al abrir) y tel\xE9fono casi lleno."],
      ["C-HELPDOOR", "cambia", "Dibujado igual que una fila tranquila, para que no parezca un error."],
      ["C-BADGE", "nueva", "Un n\xFAmero rojo en la esquina de un bot\xF3n, nunca un punto suelto: un punto no le dice nada a quien no conoce la convenci\xF3n. Solo lo que Nonno sabe por s\xED mismo: en Tel\xE9fono, las llamadas que se perdieron con Nonno como app de tel\xE9fono (se va al abrir Tel\xE9fono, que arriba dice \xABTe llamaron\xBB); en Ayuda, las cosas que esperan al familiar (una app nueva por aprobar, la pantalla de llamada que no se abri\xF3 sola, los permisos de MIUI). La de Ayuda se va cuando se resuelven, no al mirarlas. TalkBack lee \xABTel\xE9fono, 2 llamadas perdidas\xBB. No reemplaza un aviso del Dynamic Header ni se suma a \xE9l (idea de JC, 2026-12-29)."],
      ["C-DIALOG", "funde", "Pasa a la pieza \xFAnica de SH-OVERLAY (di\xE1logo centrado, bot\xF3n Aceptar)."]
    ],
    rules: ["No hay arrastre. Un toque abre.", "Sin Volver ni gesto escondido.", "Atr\xE1s del sistema no sale de Nonno.", "El bot\xF3n de inicio del tel\xE9fono vuelve a esta grilla.", "Si Ayuda no est\xE1, queda C-HELPDOOR.", "Fuente al 200 %: nombres enteros, se desplaza."],
    flags: ["Insignias de otras apps (WhatsApp, Mensajes sin leer) pedir\xEDan que Nonno lea las notificaciones, un acceso especial nuevo: por confirmar. Sin \xE9l, solo Tel\xE9fono y Ayuda.", "Las filas tranquilas fijan un grupo por tipo de bot\xF3n. Hoy el familiar ordena todo libremente; con esta idea ordena dentro de cada grupo. Toca \xABEl familiar reordena en Opciones\xBB: por confirmar."]
  },
  "S-HOME-CLASSIC": {
    title: "Inicio cl\xE1sico",
    who: "Persona, y quien ordena los \xEDconos",
    shell: "SH-HOME-CLASSIC",
    main: "Abrir una app con un toque. Mover \xEDconos es del familiar.",
    variants: [["rest", "Quieto"], ["today", "P\xE1gina Hoy"], ["clean", "Aspecto limpio"], ["clean-photo", "Limpio con foto"], ["badges", "Insignias"], ["silent", "Aviso: hora arriba"], ["silent-side", "Aviso: hora al lado"], ["drag", "Arrastrando"], ["hint", "Primera vez sin bloqueo"], ["menu", "Men\xFA de p\xE1ginas"], ["photo", "Con foto"], ["empty", "P\xE1gina vac\xEDa"]],
    pieces: [
      ["C-BACKDROP + C-HEADER", "cambia", "El Dynamic Header en tama\xF1o medio (reloj de 56). Un aviso ocupa su lugar y la p\xE1gina no se achica: antes, un aviso bajo el reloj empujaba los \xFAltimos \xEDconos (tambi\xE9n Ayuda) fuera de la vista, y solo se ve\xEDan desplazando (encontrado en un Xiaomi, 2026-12-28)."],
      ["C-ICON", "queda", "Marca de 64, nombre de 20 en hasta dos l\xEDneas, sin puntos suspensivos."],
      ["P\xE1gina Hoy", "nueva", "Plan 025: la primera p\xE1gina a la izquierda, a un deslizar a la derecha o un toque en su punto, que lleva un sol en vez del punto. Primero \xABNoticias\xBB, que abre la app que eligi\xF3 el familiar (Brave sugerido) despu\xE9s del aviso del navegador; luego el remedio del d\xEDa, si hay, las fotos de la familia y la tarjeta de la semana. Cabe sin desplazar: si no alcanza, sale primero la tarjeta (tambi\xE9n est\xE1 en el Dynamic Header y en Ayuda) y despu\xE9s las fotos; \xABNoticias\xBB y el remedio nunca salen. Sin internet: Nonno no muestra titulares. El Dynamic Header sigue arriba con sus avisos. Apagada de f\xE1brica (JC, 2026-12-29)."],
      ["Aspecto limpio", "nueva", "Plan 025, una opci\xF3n del cl\xE1sico: marcas de 52, nombres de 18 (por debajo de los 20 del texto, porque es una opci\xF3n del familiar, apagada; JC, 2026-12-29), la bandeja de las fijas sin fondo. Lo que protege no cambia y los blancos de toque siguen en 56. Para quien se maneja bien y quiere un inicio que se vea como uno normal (JC, 2026-12-29)."],
      ["C-DOTS", "queda", "Encima de la zona fija. El activo m\xE1s ancho. Cada punto es un blanco de 56."],
      ["C-DOCK", "cambia", "Bandeja visible en reposo (tono contenedor, radio 24). As\xED no se confunde con la \xFAltima fila. Al arrastrar, borde discontinuo; sin t\xEDtulo."],
      ["C-SLOT", "queda", "Discontinuo, del alto de la celda. Se ti\xF1e cuando el dedo est\xE1 encima."],
      ["Pista de mover", "nueva", "Una sola vez, cuando el familiar apaga el bloqueo: una l\xEDnea sobre los puntos \xABMant\xE9n pulsado un \xEDcono para moverlo\xBB. Desaparece con el primer movimiento. No es texto permanente."],
      ["C-PAGEMENU", "funde", "Es la misma hoja que C-DIALOG (SH-OVERLAY). Tocar fuera cierra."],
      ["C-HELPDOOR", "queda", "Si Ayuda no est\xE1, debajo de la zona fija."],
      ["C-BADGE", "nueva", "Un n\xFAmero rojo en la esquina de un bot\xF3n, nunca un punto suelto: un punto no le dice nada a quien no conoce la convenci\xF3n. Solo lo que Nonno sabe por s\xED mismo: en Tel\xE9fono, las llamadas que se perdieron con Nonno como app de tel\xE9fono (se va al abrir Tel\xE9fono, que arriba dice \xABTe llamaron\xBB); en Ayuda, las cosas que esperan al familiar (una app nueva por aprobar, la pantalla de llamada que no se abri\xF3 sola, los permisos de MIUI). La de Ayuda se va cuando se resuelven, no al mirarlas. TalkBack lee \xABTel\xE9fono, 2 llamadas perdidas\xBB. No reemplaza un aviso del Dynamic Header ni se suma a \xE9l (idea de JC, 2026-12-29)."]
    ],
    rules: ["El dedo es el punto donde cae el \xEDcono.", "La zona fija no se va al desplazar.", "Al borde horizontal se cambia de p\xE1gina.", "TalkBack: fijar, quitar, anterior, siguiente.", "Bloqueo encendido: no se arrastra ni abre el men\xFA; un toque abre.", "Los nombres no se cortan."],
    flags: []
  },
  "S-EDU": {
    title: "Aviso antes de una app cuidadosa",
    who: "Persona, cada vez",
    shell: "SH-FORM",
    main: "Leer una frase y abrir la app.",
    variants: [["play", "Play Store"], ["facebook", "Facebook"], ["browser", "Navegador"], ["files", "Archivos"], ["settings", "Ajustes"], ["bank", "El banco en una llamada"], ["missing", "La app no est\xE1"]],
    pieces: [
      ["C-BACK", "queda", "Arriba, fijo."],
      ["C-HEADER", "cambia", "\xABVas a abrir\xBB en 20 encima, y el nombre de la app como t\xEDtulo. La persona sabe d\xF3nde est\xE1 antes de leer el aviso."],
      ["C-NOTE-WARN", "cambia", "Tama\xF1o grande (22). Primera frase en negrita, la lecci\xF3n. Segunda, qu\xE9 hacer. Este es el patr\xF3n para todos los avisos de la persona."],
      ["C-BUTTON-PRIMARY", "cambia", "\xABAbrir Play Store\xBB, con el nombre. Fijo abajo (SH-FORM) para que no se pierda con fuente grande y el aviso quede antes en la lectura."],
      ["Pausa del banco", "nueva", "Plan 008: durante una llamada con un n\xFAmero que no est\xE1 guardado, abrir una app del banco desde Nonno muestra \xABEst\xE1s en una llamada con un n\xFAmero que no tienes guardado\xBB y que el banco nunca pide abrir la app en una llamada. \xABVolver al inicio\xBB enseguida; \xABAbrir Mi Banco\xBB reci\xE9n a los 15 segundos. Nunca bloquea; abierto desde otro lado, Nonno no lo frena (los textos lo dicen)."],
      ["Error", "cambia", "Si la app no est\xE1: C-NOTE de peligro con \xABEste tel\xE9fono no tiene esa app\xBB y el bot\xF3n pasa a \xABVolver al inicio\xBB, en vez de un Abrir que no hace nada."]
    ],
    rules: ["No bloquea.", "No pide PIN.", "No dice que Nonno impide la instalaci\xF3n.", "Se muestra cada vez. No hay \xABno volver a mostrar\xBB."],
    flags: []
  },
  "S-PIN": {
    title: "PIN",
    who: "Familiar; quien entra a Ayuda",
    shell: "SH-FORM + C-KEYPAD",
    main: "Escribir el PIN y seguir.",
    variants: [["choose", "Elegir"], ["confirm", "Confirmar"], ["mismatch", "No coinciden"], ["recovery", "Anotar c\xF3digo"], ["enter", "Ingresar"], ["wrong", "PIN incorrecto"], ["forgot", "Olvid\xE9 mi PIN"]],
    pieces: [
      ["C-BACK", "queda", ""],
      ["C-HEADER + C-BODY", "queda", "Centrados. Cambian con el paso."],
      ["C-NOTE-WARN", "cambia", "Solo al elegir: \xABNo hay PIN de f\xE1brica. Este PIN vive solo en este tel\xE9fono.\xBB Al ingresar no se repite."],
      ["C-MASK", "cambia", "Cuatro cajas de 56 con un punto. Se ve cu\xE1ntos faltan sin contar c\xEDrculos peque\xF1os."],
      ["C-KEYPAD", "queda", "Teclas de 72."],
      ["C-CODE", "cambia", "El c\xF3digo de 8 es su propio momento: papel discontinuo, dos l\xEDneas de 4, y \xABYa lo anot\xE9\xBB fijo. Parece algo que se copia, no un PIN m\xE1s."],
      ["C-BUTTON-SECONDARY", "queda", "\xABOlvid\xE9 mi PIN\xBB, solo al ingresar."],
      ["C-BUTTON-PRIMARY", "queda", "Fijo abajo: Continuar, o Ya lo anot\xE9."]
    ],
    rules: ["No hay PIN por defecto. 0000 no sirve.", "El PIN no se muestra ni sale del tel\xE9fono.", "El bot\xF3n de abajo no se pierde con fuente grande.", "Esta pantalla no borra datos.", "Varios fallos esperan cada vez m\xE1s."],
    flags: []
  },
  "S-HELP": {
    title: "Ayuda y ajustes",
    who: "Familiar, despu\xE9s del PIN",
    shell: "SH-SCREEN",
    main: "Ir a Opciones.",
    variants: [["ok", "Todo listo"], ["missing", "Falta el inicio"], ["old", "Android 9"], ["noset", "Sin ajuste de inicio"]],
    pieces: [
      ["C-BUTTON-PRIMARY Opciones", "cambia", "Arriba, la \xFAnica acci\xF3n principal."],
      ["Bloque \xABEste tel\xE9fono\xBB", "funde", "\xABNonno como inicio\xBB, filtro de llamadas y avisos pasan a filas C-VALUE con C-CHIP. El estado se lee sin un p\xE1rrafo."],
      ["C-BODY + C-NOTE-WARN + C-HELP", "funde", "Llamadas en una nota: qu\xE9 hace, que nunca rechaza y que los n\xFAmeros ocultos no se revisan."],
      ["C-BUTTON-SECONDARY Cambiar el PIN", "queda", "En el bloque del familiar."],
      ["Versi\xF3n", "queda", "Al final, en secundario."]
    ],
    rules: ["No decir que Nonno revisa n\xFAmeros ocultos.", "No rechazar llamadas desde aqu\xED.", "Android anterior a 10: se dice y no hay bot\xF3n in\xFAtil."],
    flags: []
  },
  "S-OPTIONS": {
    title: "Opciones",
    who: "Familiar",
    shell: "SH-SCREEN de C-SECTION",
    main: "Encontrar un grupo y cambiar algo.",
    variants: [["closed", "Todo cerrado"], ["home", "Inicio abierto"], ["apps", "Apps abierto"], ["calls", "Llamadas abierto"], ["calls-blocked", "Pantalla de llamada bloqueada"], ["calls-us", "Llamadas en EE. UU."], ["delivery", "Entrega abierto"], ["family", "Familia abierto"], ["status", "Permisos abierto"]],
    pieces: [
      ["Instalar una app", "nueva", "Plan 026: arriba de la p\xE1gina Apps, con una frase: se abre Google Play y lo que instales espera a que lo permitas. Abre Play directo, sin el aviso de la persona: el familiar ya pas\xF3 el PIN (JC, 2026-12-29)."],
      ["\xABPara revisar\xBB", "nueva", "Arriba, solo si hay algo pendiente: una C-VALUE por cosa, que abre su grupo. Lo urgente no queda en el quinto grupo."],
      ["N\xFAmeros reportados en EE. UU.", "nueva", "Solo en un tel\xE9fono de EE. UU. (la regi\xF3n del tel\xE9fono), y encendido de f\xE1brica: un interruptor en Llamadas. En otro pa\xEDs no aparece. La lista (reportados a la FTC 3 veces o m\xE1s, desde 2 estados o m\xE1s, en el \xFAltimo mes) viene con Nonno, sin internet, y se renueva cada mes con la versi\xF3n (JC, 2026-12-29)."],
      ["Pantalla de llamada bloqueada", "nueva", "Con Nonno como app de tel\xE9fono, en cualquier marca: si una llamada sigue sonando a los tres segundos sin la pantalla de Nonno al frente, el tel\xE9fono la bloque\xF3. Entra a \xABPara revisar\xBB y en Llamadas dice qu\xE9 pas\xF3, con \xABAbrir los ajustes de Nonno\xBB y \xABVolver al tel\xE9fono del sistema\xBB. Una llamada que abre la pantalla sola lo borra. En un Xiaomi sin sus dos permisos de MIUI se ve en cambio \xABEn los Xiaomi, un paso m\xE1s\xBB. Lo mismo que cuenta la insignia de Ayuda (C-BADGE)."],
      ["P\xE1gina", "cambia", "Tonal profundo: el fondo en el contenedor crema y cada grupo en una tarjeta crema de radio 24 (en oscuro, noche y tarjetas #1B2B45). Sin degradado ni sombra."],
      ["C-SECTION", "cambia", "Los seis siguen, cada uno en su tarjeta. Cerrado: t\xEDtulo, resumen de una l\xEDnea y chevron en el color. \xAB! Mira esto\xBB con borde de peligro."],
      ["Color", "nueva", "Plan 019: en Inicio y apariencia, \xABColor\xBB con C-CHOICE de seis (Petr\xF3leo por defecto, Marino, \xCDndigo, Ciruela, Cacao, Grafito), cada uno con su muestra. Cambia el tel\xE9fono al toque."],
      ["C-NOTE-INFO", "cambia", "Explicaci\xF3n, ejemplo y l\xEDmite dejan de ir juntos. Dentro de un grupo queda una l\xEDnea C-HELP por control. El l\xEDmite va en C-NOTE-WARN solo cuando cambia una llamada o una app."],
      ["C-VALUE", "queda", "Para las pantallas hijas: Botones del inicio, Apps del inicio, N\xFAmeros\u2026"],
      ["C-SWITCH / C-CHOICE", "cambia", "El interruptor con la pista en el color y la palabra del estado debajo, en 20. Lo elegido con borde de 4 en el color y el tono suave detr\xE1s."]
    ],
    rules: ["Silenciar nace apagado y dice que no se rechaza.", "Un contacto no se silencia. Sin contactos no calla a nadie.", "Or\xEDgenes desconocidos abre el ajuste del sistema.", "Quitar la foto no borra el inicio.", "La persona no llega aqu\xED sin PIN.", "Se recuerda qu\xE9 grupo estaba abierto."],
    flags: []
  },
  "S-TILES": {
    title: "Botones del inicio",
    who: "Familiar",
    shell: "SH-LIST",
    main: "Ordenar y ocultar botones.",
    variants: [["order", "Orden"], ["classic", "P\xE1gina y fijas"], ["hidden", "Tel\xE9fono oculto"]],
    pieces: [
      ["Selector Orden / Cl\xE1sico", "nueva", "C-CHOICE arriba. \xABOrden\xBB es la lista de siempre. \xABP\xE1gina y fijas\xBB solo pesa si el inicio es Cl\xE1sico."],
      ["C-ROW", "cambia", "En Orden: nombre y Subir, Bajar, Ocultar. En Cl\xE1sico: nombre, \xABPantalla 1\xBB o \xABFija\xBB, y Fijar / Mover. Una fila ya no mezcla las dos cosas."],
      ["C-NOTE-WARN", "cambia", "Aparece junto a Tel\xE9fono o Ayuda cuando est\xE1n ocultos, con la consecuencia. No pide confirmar."],
      ["Ocultos", "queda", "Secci\xF3n con Mostrar. Vac\xEDa: una frase."],
      ["Agregar app", "queda", "Las cuidadosas dicen \xABMuestra un aviso al abrirse\xBB."]
    ],
    rules: ["Ocultar no desinstala.", "Si Ayuda se oculta, C-HELPDOOR sigue.", "Sin Tel\xE9fono no se marca desde Nonno; se avisa sin confirmaci\xF3n extra.", "TalkBack puede subir y bajar la fila."],
    flags: []
  },
  "S-ALLOWED": {
    title: "Apps en la pantalla de inicio",
    who: "Familiar",
    shell: "SH-SCREEN con lista",
    main: "Encender o apagar una app.",
    variants: [["list", "Lista"], ["empty", "Sin resultados"]],
    pieces: [
      ["C-BODY", "cambia", "Una frase: \xABEncendida, la app puede verse en el inicio. Encender no la abre.\xBB El resto pasa a C-HELP al final."],
      ["C-FIELD b\xFAsqueda", "queda", ""],
      ["C-ROW", "cambia", "Marca, nombre, origen y un C-CHIP: \xABEn el inicio\xBB, \xABEsperando\xBB, \xABDe f\xE1brica\xBB. \xABMuestra un aviso\xBB como segundo chip. Interruptor a la derecha. Quitar como bot\xF3n de texto en peligro."],
      ["\xABNonno no ve todas\xBB", "queda", "Una l\xEDnea, a prop\xF3sito."]
    ],
    rules: ["Encender no abre la app.", "Quitar abre el desinstalador del sistema.", "Nonno no impide instalar.", "Tel\xE9fono, Mensajes, C\xE1mara y Fotos no se apagan.", "App nueva: apagada hasta que se enciende."],
    flags: []
  },
  "S-NEWAPP": {
    title: "App nueva",
    who: "Familiar",
    shell: "SH-FORM",
    main: "Permitir o no una app nueva.",
    variants: [["card", "Ficha"], ["installed", "Reci\xE9n instalada"], ["allowed", "Permitida"], ["recommended", "Apps recomendadas"], ["wrong", "C\xF3digo mal"], ["locked", "5 fallos"], ["nopin", "Sin PIN"], ["list", "Varias apps"], ["none", "Ninguna"]],
    pieces: [
      ["Nombre y origen", "cambia", "Primero, grandes: marca de 64, nombre como t\xEDtulo, \xABVino de Google Play\xBB."],
      ["Apps recomendadas", "nueva", "Plan 027: una lista corta que arma JC. Cada app con para qu\xE9, por qu\xE9 la recomienda Nonno (hechos con fuente, nunca \xABsegura\xBB), de qui\xE9n es, que Nonno no est\xE1 afiliado ni recibe nada y que instalarla es decisi\xF3n del familiar. \xABInstalar desde Google Play\xBB abre su ficha oficial, sin referidos; al volver espera el PIN. Fuente: docs/APPS-RECOMENDADAS.md."],
      ["Permitida", "nueva", "Despu\xE9s de \xABPermitir\xBB, una confirmaci\xF3n: \xABBrave qued\xF3 permitida\xBB, \xABYa est\xE1 en el inicio\xBB, y \xABListo\xBB abajo, donde estaba \xABPermitir\xBB, as\xED un segundo toque solo cierra. Las otras apps en espera, con un bot\xF3n aparte. Antes la ficha de la siguiente app aparec\xEDa en el mismo lugar y un segundo toque la permit\xEDa (visto en un Xiaomi, JC, 2026-12-29)."],
      ["Reci\xE9n instalada", "nueva", "Plan 026: al volver de \xABInstalar una app\xBB, la ficha se abre sola: \xABInstalaste Brave\xBB, que espera a que la permitas, y el PIN listo (regla 9: el PIN no se salta, JC). Si es un navegador o de noticias, \xABUsarla para Noticias\xBB. Lo que instala la persona sola no abre ninguna ficha."],
      ["C-NOTE-INFO", "funde", "Lo que pasa y el l\xEDmite en una nota: \xABNo est\xE1 en el inicio. Puede abrirse sola; Nonno no puede cerrarla.\xBB"],
      ["C-FIELD", "queda", "PIN o c\xF3digo de 6, en modo c\xF3digo."],
      ["C-BUTTON-PRIMARY Permitir", "queda", "Fijo abajo."],
      ["C-BUTTON-DANGER Quitar \xB7 SECONDARY Avisar", "queda", "Debajo de la nota, antes del campo. Quitar no pide PIN."]
    ],
    rules: ["Permitir pide un secreto. Quitar no.", "El aviso lleva nombre y origen de la app.", "Nonno no cierra la app.", "El c\xF3digo de recuperaci\xF3n no sirve aqu\xED.", "A los cinco fallos, un minuto de espera."],
    flags: []
  },
  "S-STORAGE": {
    title: "Espacio del tel\xE9fono",
    who: "Persona",
    shell: "SH-FORM",
    main: "Saber cu\xE1nto espacio queda.",
    variants: [["ok", "Hay espacio"], ["low", "Poco espacio"]],
    pieces: [
      ["Cifra", "cambia", "\xAB12 GB libres\xBB en 48 y \xABde 64 GB\xBB debajo. Una barra opcional con el texto al lado; la cifra sola ya se entiende."],
      ["C-BODY", "queda", "\xABNonno no borra archivos ni cierra apps.\xBB"],
      ["C-NOTE-WARN", "nueva", "El mismo aviso de S-EDU sobre anuncios de \xABel tel\xE9fono se llena\xBB. Es el patr\xF3n de aviso."],
      ["C-BUTTON-PRIMARY", "cambia", "\xABVer el espacio en Ajustes\xBB, por lo que la persona va a ver."]
    ],
    rules: ["No hay bot\xF3n de limpiar, optimizar ni acelerar."],
    flags: []
  },
  "S-FAMILY": {
    title: "Familia",
    who: "Persona",
    shell: "SH-FORM",
    main: "Escribirle al familiar.",
    variants: [["paired", "Con familiar"], ["unpaired", "Sin familiar"]],
    pieces: [
      ["N\xFAmero", "cambia", "En una tarjeta, en 26, con \xABTu familiar\xBB encima."],
      ["C-BUTTON-PRIMARY", "queda", "\xABEscribir a mi familiar\xBB, fijo abajo."],
      ["Estado vac\xEDo", "cambia", "Dice a qui\xE9n ped\xEDrselo: \xABP\xEDdele a quien te ayuda con el tel\xE9fono que abra Ayuda contigo.\xBB Sin bot\xF3n: aqu\xED no se empareja."]
    ],
    rules: ["Desde aqu\xED no se empareja ni se pide PIN.", "Emparejado o no: no hay tercer estado."],
    flags: []
  },
  "S-SOS": {
    title: "Necesito ayuda",
    who: "Persona",
    shell: "SH-FORM",
    main: "Preparar un mensaje de ayuda.",
    variants: [["paired", "Con familiar"], ["unpaired", "Sin familiar"]],
    pieces: [
      ["C-HEADER", "queda", ""],
      ["C-BODY", "cambia", "M\xE1s corto: \xABEsto prepara un mensaje para tu familiar. T\xFA lo env\xEDas.\xBB"],
      ["C-NOTE-WARN", "cambia", "Ubicaci\xF3n en una frase: \xABSi lo permites, el mensaje lleva un mapa aproximado.\xBB"],
      ["C-HELP", "nueva", "\xABEsto no llama a emergencias.\xBB Dicho, no escondido."],
      ["C-BUTTON-DANGER", "cambia", "Fijo abajo, la \xFAnica acci\xF3n. Ya no compite con el t\xEDtulo."]
    ],
    rules: ["No env\xEDa solo.", "No es una llamada de emergencia ni marca al 911.", "Sin permiso de ubicaci\xF3n, el borrador sale igual."],
    flags: []
  },
  "S-SEND": {
    title: "Elige c\xF3mo enviarlo",
    who: "Persona",
    shell: "SH-SCREEN",
    main: "Elegir WhatsApp o Mensajes.",
    variants: [["family", "Mensaje de familia"], ["sos", "Mensaje de ayuda"], ["call", "Llamada desconocida"], ["noapp", "Sin apps"]],
    pieces: [
      ["Para + mensaje", "cambia", "\xABPara: tu familiar\xBB y el texto en una tarjeta crema con borde: \xABEsto se va a enviar\xBB. Separado de los canales."],
      ["C-BUTTON-PRIMARY WhatsApp", "queda", ""],
      ["C-BUTTON-SECONDARY Mensajes", "queda", ""],
      ["C-HELP", "queda", "\xABT\xFA pulsas Enviar en la otra app.\xBB Debajo de los botones."]
    ],
    rules: ["Nonno no tiene permiso de SMS.", "No env\xEDa en silencio."],
    flags: []
  },
  "S-PAIR": {
    title: "Emparejar",
    who: "Familiar, en Opciones",
    shell: "SH-SCREEN / SH-FORM",
    main: "Un paso por pantalla.",
    variants: [["consent", "Consentimiento"], ["number", "N\xFAmero"], ["show", "Mostrar QR"], ["enter", "Escribir c\xF3digo"], ["approval", "C\xF3digo de aprobaci\xF3n"], ["check", "Comprobar"], ["unpair", "Desemparejar"]],
    pieces: [
      ["Paso N de 3", "nueva", "C-HELP arriba del t\xEDtulo en el flujo de la persona: consentimiento, n\xFAmero, mostrar."],
      ["C-QR", "cambia", "Momento \xABmostrar\xBB: QR de 240 y el secreto en dos l\xEDneas grandes. T\xEDtulo \xABMu\xE9strale esto a tu familiar\xBB."],
      ["C-CODE 6 d\xEDgitos", "cambia", "Momento \xABdictar\xBB: dos l\xEDneas de 3, cuenta de 10 minutos en texto, \xABCrear otro c\xF3digo\xBB. Hecho para leer en voz alta."],
      ["C-FIELD", "queda", "N\xFAmero y c\xF3digo. Error en texto."],
      ["Desemparejar", "queda", "Pantalla propia, qu\xE9 se pierde, C-BUTTON-DANGER."]
    ],
    rules: ["El secreto no se env\xEDa.", "No hay permiso de c\xE1mara.", "10 d\xEDgitos se guardan como n\xFAmero de EE. UU.", "El c\xF3digo anterior tambi\xE9n vale."],
    flags: []
  },
  "S-SILENCE": {
    title: "N\xFAmeros para silenciar o rechazar",
    who: "Familiar",
    shell: "SH-SCREEN / SH-FORM",
    main: "Decidir qu\xE9 n\xFAmeros silenciar o rechazar, y por cu\xE1nto (plan 001).",
    variants: [["list", "Listas"], ["confirm", "Confirmar"], ["contact", "Es un contacto"], ["emergency", "Emergencia"], ["helper", "Es el familiar"], ["nocontacts", "Sin permiso de contactos"]],
    pieces: [
      ["Confirmar", "cambia", "El n\xFAmero en 32; \xABSilenciar\xBB o \xABRechazar\xBB (silenciar elegido); al rechazar, un C-NOTE-WARN con el riesgo; la duraci\xF3n (30 d\xEDas elegido); una nota opcional; y una frase que resume."],
      ["C-NOTE-WARN", "nueva", "Si el n\xFAmero est\xE1 en la agenda: \xABEst\xE1 en tu agenda como Marta (farmacia).\xBB Se puede guardar igual (D4)."],
      ["C-BUTTON-PRIMARY", "cambia", "\xABGuardar\xBB, fijo."],
      ["Emergencia / familiar", "cambia", "Sin elecci\xF3n y sin bot\xF3n: solo la frase y Volver."],
      ["C-ROW", "cambia", "N\xFAmero, \xABSilenciado\xBB o \xABRechazado\xBB en palabras, la nota, desde, hasta, cu\xE1ntas detuvo, la \xFAltima y \xABVolver a aceptar\xBB."],
      ["Registro", "cambia", "Silenciadas y rechazadas, con \xABRechazada\xBB en palabras."]
    ],
    rules: ["Nada se rechaza por defecto: cada n\xFAmero lo agrega el familiar.", "Una emergencia y el familiar emparejado siempre suenan.", "Silenciar con riesgo solo silencia; nunca rechaza.", "Volver a aceptar es un toque.", "El registro no sale del tel\xE9fono."],
    flags: []
  },
  "S-DELIVERY": {
    title: "Espero una entrega",
    who: "Persona; familiar para pol\xEDtica y enlace",
    shell: "SH-FORM",
    main: "Abrir la ventana por un tiempo.",
    variants: [["pick", "Elegir"], ["open", "En curso"], ["off", "Apagada"], ["nopin", "Pide PIN y no hay"], ["helper", "Tel\xE9fono del familiar"], ["link", "Enlace abierto"]],
    pieces: [
      ["C-CHOICE", "cambia", "Las cuatro duraciones dejan de ser cuatro botones principales. Dos grupos: \xABUn rato\xBB (1, 2 y 4 horas) y \xABTodo el d\xEDa\xBB (hasta la noche). Cada una dice a qu\xE9 hora termina."],
      ["C-BUTTON-PRIMARY", "nueva", "\xABAbrir la ventana\xBB, fijo. Una sola acci\xF3n principal."],
      ["C-NOTE-WARN", "queda", "\xABEl tel\xE9fono sigue sonando. Un repartidor nunca pide claves.\xBB"],
      ["En curso", "cambia", "Hora de fin en 48. \xABTerminarla ahora\xBB secundario, pide PIN. El inicio muestra el mismo estado."]
    ],
    rules: ["La llamada sigue sonando.", "Terminar antes pide PIN; sin PIN, termina sola.", "Enlace mal firmado, vencido o largo no cambia nada.", "Apagada tambi\xE9n rechaza el enlace."],
    flags: ["Elegir y despu\xE9s confirmar suma un toque respecto de hoy (un toque abr\xEDa). No toca una regla roja, pero cambia la velocidad: confirmar con el familiar."]
  },
  "S-CALL": {
    title: "Llamada",
    who: "Persona, con Nonno como app de tel\xE9fono (plan 003)",
    shell: "SH-CALL (nueva)",
    main: "Contestar o colgar con un toque; en llamada, colgar siempre a la vista.",
    variants: [["ringing", "Suena: contacto"], ["risk", "Suena: se\xF1ales de estafa"], ["reported", "Suena: reportado a la FTC"], ["hidden", "Suena: n\xFAmero oculto"], ["dialing", "Llamando"], ["active", "En llamada"], ["keypad", "Con teclado"], ["failed", "No sali\xF3"], ["ended", "Termin\xF3"], ["ask", "Pregunta al colgar"], ["ask-yes", "Respondi\xF3 que s\xED"]],
    pieces: [
      ["SH-CALL", "nueva", "Una columna que llena la pantalla: el estado arriba en una l\xEDnea, la persona en el medio, las acciones fijas abajo. Antes quedaba un vac\xEDo grande entre el nombre y los botones (visto en un Xiaomi, 2026-12-28)."],
      ["Persona", "nueva", "C\xEDrculo con la inicial, el nombre grande (36) y el n\xFAmero debajo. Con n\xFAmero oculto, \xABN\xFAmero oculto\xBB."],
      ["Cabe por prioridad", "nueva", "Si el medio no cabe, la pantalla saca primero el c\xEDrculo con la inicial (un \xAB?\xBB con un n\xFAmero desconocido) despu\xE9s la l\xEDnea bajo el n\xFAmero y despu\xE9s la explicaci\xF3n del aviso (su t\xEDtulo ya lo dice). El n\xFAmero, el t\xEDtulo del aviso, la frase de mantener apretado y los botones nunca salen; solo si eso tampoco cabe el medio se desplaza, porque una persona mayor puede no encontrar lo que queda abajo (JC). Mide en cada tama\xF1o, sin casos por pantalla. Y el texto de esta pantalla llega como mucho al 150 %: ya empieza grande (nombre 36, botones 28), y m\xE1s arriba el n\xFAmero, el t\xEDtulo del aviso y los botones no caben juntos (JC, 2026-12-29)."],
      ["Contestar y Colgar", "cambia", "Verde y rojo profundos con letra crema en los dos temas, alto 96, con su \xEDcono, separados por 24. En el tema oscuro los pasteles parec\xEDan apagados."],
      ["Controles", "cambia", "Tres filas a lo ancho, iguales: el \xEDcono, qu\xE9 es y c\xF3mo est\xE1 ahora, dicho en positivo: Altavoz \xB7 Apagado/Encendido, Mi voz \xB7 Se oye/No se oye (en rojo, con el micr\xF3fono tachado), Teclado \xB7 Mostrar/Ocultar. Antes, \xABSilenciar mi voz \xB7 Apagado\xBB era una doble negaci\xF3n. El estado va siempre debajo del nombre, as\xED las tres filas tienen la misma forma con cualquier palabra y tama\xF1o de letra; las filas van con la persona en la zona que se desplaza y solo \xABColgar\xBB queda fijo abajo."],
      ["Mantener apretado", "nueva", "Mientras suena, Contestar y Colgar act\xFAan solo si se mantienen medio segundo: una barra crema se llena dentro del bot\xF3n, y arriba dice \xABMant\xE9n apretado medio segundo\xBB. Un toque r\xE1pido no hace nada. Con TalkBack, el doble toque act\xFAa al instante. Los botones no responden en el primer medio segundo despu\xE9s de que la llamada enciende la pantalla. En llamada, Colgar sigue siendo un toque: ah\xED protege el sensor de proximidad, que apaga la pantalla al tapar la parte de arriba (JC, 2026-12-28; probado en un Xiaomi)."],
      ["Reportado a la FTC", "nueva", "En un tel\xE9fono de EE. UU., si el n\xFAmero est\xE1 en la lista de la FTC: \xABOtras personas reportaron este n\xFAmero\xBB, que lo reportaron por llamadas no deseadas y \xABNunca des claves ni c\xF3digos\xBB. Dice qui\xE9n lo report\xF3, nunca que es una estafa (regla 11). La llamada suena igual. Un contacto nunca lleva este aviso."],
      ["Pregunta al colgar", "nueva", "Plan 008: despu\xE9s de m\xE1s de un minuto con un n\xFAmero que no est\xE1 guardado (ni familiar, ni favorito, ni \xABSiempre suena\xBB), la pantalla no se cierra sola: \xAB\xBFTe pidieron claves, c\xF3digos, dinero o tarjetas de regalo?\xBB, \xABS\xED\xBB (rojo) y \xABNo\xBB. \xABS\xED\xBB lleva a \xABNo es tu culpa. Avisa ahora\xBB, que el banco puede bloquear una clave o un c\xF3digo, y \xABLlamar a mi familiar\xBB o \xABEscribir a mi familiar\xBB. \xABNo\xBB vuelve al inicio."],
      ["No sali\xF3", "nueva", "Si la llamada no sale, la pantalla no se cierra sola: dice \xABLa llamada no sali\xF3\xBB, que puede ser la se\xF1al o el saldo, y ofrece \xABVolver a llamar\xBB y \xABVolver al inicio\xBB."],
      ["Notificaci\xF3n", "cambia", "Con el tel\xE9fono en uso, la notificaci\xF3n que suena no tapa la pantalla de Nonno: cuando la pantalla est\xE1 abierta, la notificaci\xF3n queda quieta."]
    ],
    rules: ["Sin deslizar: mantener apretado mientras suena.", "Colgar siempre a la vista, tambi\xE9n con el teclado abierto.", "El riesgo solo para llamadas entrantes y nunca para un contacto.", "Telecom sigue sonando; Nonno solo dibuja."],
    flags: []
  },
  "S-DIALER": {
    title: "Marcar",
    who: "Persona",
    shell: "SH-SCREEN",
    main: "Marcar un n\xFAmero y llamar.",
    variants: [["empty", "Vac\xEDo"], ["typed", "Con n\xFAmero"], ["only", "Solo favoritos"]],
    pieces: [
      ["N\xFAmero", "cambia", "Grande, en su propia caja, con el texto \xABMarca el n\xFAmero\xBB cuando est\xE1 vac\xEDo."],
      ["Teclas", "cambia", "M\xE1s altas (72) y en tono elevado, para que se vean como teclas."],
      ["Llamar", "cambia", "El mismo verde profundo de Contestar, con su \xEDcono, al lado de Borrar."],
      ["Bot\xF3n Tel\xE9fono del inicio", "cambia", "Con Nonno como app de tel\xE9fono, el bot\xF3n muestra el \xEDcono del tel\xE9fono, no el escudo de Nonno."]
    ],
    rules: ["Una emergencia sale siempre, sin PIN.", "Con Tel\xE9fono oculto, solo el familiar, los favoritos y las emergencias."],
    flags: []
  },
  "S-NOTIF-CALL": {
    title: "Aviso de llamada",
    who: "Persona, durante la llamada",
    shell: "SH-NOTIF",
    main: "Leer el nivel y seguir con la llamada.",
    variants: [["verde", "Verde"], ["amarillo", "Amarillo"], ["naranja", "Naranja"], ["rojo", "Rojo"]],
    pieces: [
      ["Nivel en palabras", "cambia", "Esperada, Aviso, Alerta o Riesgo, escrito en la cabecera. El color acompa\xF1a."],
      ["T\xEDtulo", "cambia", "Dice qu\xE9 es la llamada, no el n\xFAmero."],
      ["Acciones", "cambia", "\xABEs un repartidor\xBB en relleno tonal, \xABNo lo conozco\xBB con borde. Se distinguen por forma, no por color."]
    ],
    rules: ["La llamada ya est\xE1 permitida antes de tocar.", "Silenciar solo si el familiar lo encendi\xF3; nunca contacto ni emergencia.", "N\xFAmero oculto: no hay aviso.", "No muestra el n\xFAmero."],
    flags: []
  },
  "S-NOTIF-APP": {
    title: "App nueva instalada",
    who: "Familiar",
    shell: "SH-NOTIF",
    main: "Tocar para decidir.",
    variants: [["one", "Una app"], ["many", "Varias apps"]],
    pieces: [
      ["Texto", "cambia", "T\xEDtulo con el nombre de la app; texto \xABNo est\xE1 en el inicio. Toca para decidir.\xBB"],
      ["Varias", "queda", "Una notificaci\xF3n que abre la lista de S-NEWAPP."]
    ],
    rules: ["No instala ni desinstala desde la notificaci\xF3n.", "Sin permiso de notificaciones, la app igual queda fuera y se ve en Opciones."],
    flags: []
  },
  "S-OVERLAY": {
    title: "Men\xFA de p\xE1ginas y di\xE1logo",
    who: "Quien usa el cl\xE1sico; cualquiera si falta una app",
    shell: "SH-OVERLAY",
    main: "Una decisi\xF3n corta con cierre visible.",
    variants: [["menu", "Men\xFA de p\xE1ginas"], ["last", "M\xE1ximo de p\xE1ginas"], ["dialog", "App ausente"]],
    pieces: [
      ["Sheet", "funde", "C-PAGEMENU y C-DIALOG son la misma pieza: fondo atenuado, panel elevado, t\xEDtulo, texto, acciones y un bot\xF3n de cierre con borde al final."],
      ["Acciones", "queda", "Agregar se esconde al m\xE1ximo; Quitar se esconde con una sola pantalla."]
    ],
    rules: ["Se cierra con un bot\xF3n.", "Tocar fuera del men\xFA de p\xE1ginas tambi\xE9n cierra.", "No hay gesto secreto."],
    flags: []
  }
};
window.NONNO_ORDER = [
  ["Persona", ["S-HOME-BASIC", "S-HOME-CLASSIC", "S-EDU", "S-STORAGE", "S-FAMILY", "S-SOS", "S-SEND", "S-DELIVERY"]],
  ["App de tel\xE9fono", ["S-CALL", "S-DIALER"]],
  ["Familiar", ["S-PIN", "S-HELP", "S-OPTIONS", "S-TILES", "S-ALLOWED", "S-NEWAPP", "S-PAIR", "S-SILENCE"]],
  ["Fuera de pantalla", ["S-NOTIF-CALL", "S-NOTIF-APP", "S-OVERLAY"]]
];
})(); } catch (e) { __ds_ns.__errors.push({ path: "ui_kits/nonno-app/notes.js", error: String((e && e.message) || e) }); }

__ds_ns.BackButton = __ds_scope.BackButton;

__ds_ns.Button = __ds_scope.Button;

__ds_ns.HelpDoor = __ds_scope.HelpDoor;

__ds_ns.AppMark = __ds_scope.AppMark;

__ds_ns.Glyph = __ds_scope.Glyph;

__ds_ns.Chip = __ds_scope.Chip;

__ds_ns.Note = __ds_scope.Note;

__ds_ns.Sheet = __ds_scope.Sheet;

__ds_ns.Choice = __ds_scope.Choice;

__ds_ns.Field = __ds_scope.Field;

__ds_ns.ListRow = __ds_scope.ListRow;

__ds_ns.Section = __ds_scope.Section;

__ds_ns.SwitchRow = __ds_scope.SwitchRow;

__ds_ns.ValueRow = __ds_scope.ValueRow;

__ds_ns.Backdrop = __ds_scope.Backdrop;

__ds_ns.Clock = __ds_scope.Clock;

__ds_ns.Dock = __ds_scope.Dock;

__ds_ns.HomeIcon = __ds_scope.HomeIcon;

__ds_ns.PageDots = __ds_scope.PageDots;

__ds_ns.Slot = __ds_scope.Slot;

__ds_ns.Tile = __ds_scope.Tile;

__ds_ns.Code = __ds_scope.Code;

__ds_ns.Keypad = __ds_scope.Keypad;

__ds_ns.PinMask = __ds_scope.PinMask;

__ds_ns.QrBlock = __ds_scope.QrBlock;

__ds_ns.Notification = __ds_scope.Notification;

__ds_ns.Screen = __ds_scope.Screen;

__ds_ns.Body = __ds_scope.Body;

__ds_ns.Help = __ds_scope.Help;

__ds_ns.ScreenHeader = __ds_scope.ScreenHeader;

__ds_ns.FeatureToggle = __ds_scope.FeatureToggle;

__ds_ns.DynamicHeader = __ds_scope.DynamicHeader;

__ds_ns.Badge = __ds_scope.Badge;

})();
