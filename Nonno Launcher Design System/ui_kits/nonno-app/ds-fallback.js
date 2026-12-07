// Preview-only: if the compiled _ds_bundle.js is not there yet, build the same namespace from the component sources.
(function () {
  var NS = 'NonnoLauncherDesignSystem_71753f';
  if (window[NS]) return;
  var base = document.currentScript.getAttribute('data-base') || '../..';
  var files = ['core/Glyph', 'core/AppMark', 'text/ScreenHeader', 'text/Body', 'text/Help', 'actions/Button', 'actions/BackButton', 'actions/HelpDoor', 'feedback/Note', 'feedback/Chip', 'feedback/Sheet', 'forms/Field', 'forms/Choice', 'forms/SwitchRow', 'forms/Section', 'forms/ValueRow', 'forms/ListRow', 'pin/Keypad', 'pin/PinMask', 'pin/Code', 'pin/QrBlock', 'home/Clock', 'home/Tile', 'home/HomeIcon', 'home/Dock', 'home/Slot', 'home/PageDots', 'home/Backdrop', 'shells/Screen', 'shells/Notification'];
  var src = '', all = [];
  files.forEach(function (f) {
    var x = new XMLHttpRequest();
    x.open('GET', base + '/components/' + f + '.jsx', false);
    x.send();
    var t = x.responseText;
    var names = [];
    t.replace(/export function (\w+)/g, function (_, n) { names.push(n); });
    all = all.concat(names);
    t = t.replace(/^import .*$/mg, '').replace(/export function/g, 'function');
    src += 'const {' + names.join(',') + '} = (function(){' + t + '\nreturn {' + names.join(',') + '};})();\n';
  });
  src += 'window.' + NS + ' = {' + all.join(',') + '};';
  (0, eval)(Babel.transform(src, { presets: ['react'] }).code);
})();
