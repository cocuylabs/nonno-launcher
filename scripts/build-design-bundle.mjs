// Rebuilds design/system/_ds_bundle.js from the component sources, in the format-4 layout the Claude Design
// export produced (the published design system and the canvases load it as is).
// Usage: ESBUILD=/path/to/node_modules/esbuild node scripts/build-design-bundle.mjs design/system
// esbuild is not a dependency of this repo: point ESBUILD at any local install.
import { readdirSync, readFileSync, writeFileSync } from 'node:fs';
import { createHash } from 'node:crypto';
import { createRequire } from 'node:module';
import path from 'node:path';
const require = createRequire(import.meta.url);
const esbuild = require(process.env.ESBUILD);
const root = process.argv[2];
const old = readFileSync(path.join(root, '_ds_bundle.js'), 'utf8');
const header = JSON.parse(old.slice(old.indexOf('@ds-bundle: ') + 12, old.indexOf(' */')));
const order = [...old.matchAll(/^\/\/ ((?:components|ui_kits)\/\S+\.(?:jsx|js))$/gm)].map((m) => m[1]);
// A component added since the last build goes after the existing ones and before the UI kit.
const known = new Set(order);
const walk = (dir) => readdirSync(path.join(root, dir), { withFileTypes: true }).flatMap((e) => (e.isDirectory() ? walk(`${dir}/${e.name}`) : [`${dir}/${e.name}`]));
const added = walk('components').filter((p) => p.endsWith('.jsx') && !known.has(p)).sort();
const firstKit = order.findIndex((p) => p.startsWith('ui_kits/'));
order.splice(firstKit < 0 ? order.length : firstKit, 0, ...added);
for (const p of added) {
  const name = path.basename(p, '.jsx');
  if (!header.components.some((c) => c.name === name)) header.components.push({ name, sourcePath: p });
}
const NS = header.namespace;
const hash = (s) => createHash('sha256').update(s).digest('hex').slice(0, 12);
const exportsOf = {};
for (const p of order) if (p.startsWith('components/')) exportsOf[p] = [...readFileSync(path.join(root, p), 'utf8').matchAll(/export function (\w+)/g)].map((m) => m[1]);
let body = '';
const hashes = {};
for (const p of order) {
  const src = readFileSync(path.join(root, p), 'utf8');
  hashes[p] = hash(src);
  let code = src;
  const define = {};
  const isComp = p.startsWith('components/');
  if (isComp) {
    code = code.replace(/^import React from 'react';\s*$/m, '');
    code = code.replace(/^import \{([^}]+)\} from '[^']+';\s*$/gm, (_, names) => {
      for (const n of names.split(',').map((s) => s.trim()).filter(Boolean)) define[n] = '__ds_scope.' + n;
      return '';
    });
    code = code.replace(/export function/g, 'function');
  }
  const out = esbuild.transformSync(code, { loader: p.endsWith('.jsx') ? 'jsx' : 'js', jsx: 'transform', jsxFactory: 'React.createElement', jsxFragment: 'React.Fragment', define, target: 'es2019', legalComments: 'inline' }).code;
  body += `// ${p}\ntry { (() => {\n${out}${isComp ? `Object.assign(__ds_scope, { ${exportsOf[p].join(', ')} });\n` : ''}})(); } catch (e) { __ds_ns.__errors.push({ path: ${JSON.stringify(p)}, error: String((e && e.message) || e) }); }\n\n`;
}
header.sourceHashes = hashes;
const tail = header.components.map((c) => `__ds_ns.${c.name} = __ds_scope.${c.name};\n`).join('\n');
const outText = `/* @ds-bundle: ${JSON.stringify(header)} */\n(() => {\n\nconst __ds_ns = (window.${NS} = window.${NS} || {});\n\nconst __ds_scope = {};\n\n(__ds_ns.__errors = __ds_ns.__errors || []);\n\n${body}${tail}\n})();\n`;
writeFileSync(path.join(root, '_ds_bundle.js'), outText);
console.log('modules', order.length, 'bytes', outText.length);
