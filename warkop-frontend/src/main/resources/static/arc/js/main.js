import { h } from './dom.js';
import { mountFlows } from './flows.js';
import { mountIso } from './iso.js';
import { mountMap } from './map.js';
import { mountCode } from './code-view.js';

const WINDOWS = [
  { id: 'flows', title: 'flows', mount: mountFlows },
  { id: 'iso',   title: 'iso',   mount: mountIso },
  { id: 'map',   title: 'map',   mount: mountMap },
  { id: 'code',  title: 'code',  mount: mountCode },
];

const root = document.getElementById('app');
const tmuxBar = h('div', { class: 'tmux' });
const panesEl = h('div', { class: 'panes' });
const lualine = h('div', { class: 'lualine' });
const cmdline = h('div', { class: 'cmdline' });
root.replaceChildren(tmuxBar, panesEl, lualine, cmdline);

const app = {
  data: null,
  nodeById: new Map(),
  view: null,
  route: { window: 'flows', args: [] },
  popupOpen: false,
  status: {},
  go(windowId, ...args) {
    const hash = `#/${[windowId, ...args.map((a) => encodeURIComponent(a))].join('/')}`;
    if (location.hash === hash) render();
    else location.hash = hash;
  },
  replace(windowId, ...args) {
    history.replaceState(null, '', `#/${[windowId, ...args.map((a) => encodeURIComponent(a))].join('/')}`);
    app.route = parseHash();
    drawTmux();
  },
  setStatus(patch) {
    Object.assign(app.status, patch);
    drawLualine();
  },
  message(text, isError = false) {
    cmdline.replaceChildren(h('span', { class: `msg${isError ? ' err' : ''}` }, text));
  },
};

function parseHash() {
  const parts = location.hash.replace(/^#\/?/, '').split('/').filter(Boolean).map(decodeURIComponent);
  const win = WINDOWS.some((w) => w.id === parts[0]) ? parts[0] : 'flows';
  return { window: win, args: parts.slice(1) };
}

function drawTmux() {
  const d = app.data;
  tmuxBar.replaceChildren(
    h('span', { class: 'session' }, 'warkop-nusantara'),
    ...WINDOWS.map((w, i) =>
      h('a', {
        class: `win${app.route.window === w.id ? ' on' : ''}`,
        href: `#/${w.id}`,
      }, `${i + 1}:${w.title}${app.route.window === w.id ? '*' : ''}`)),
    h('span', { class: 'fill' }),
    d && h('span', { class: 'right' }, `${d.commit}  ${d.stats.files} files  ${d.stats.lines.toLocaleString('id-ID')} lines`),
    h('a', { class: 'back-app', href: '/' }, '↗ buka app :8080')
  );
}

function drawLualine() {
  const s = app.status;
  lualine.replaceChildren(
    ...[
      h('span', { class: `a ${app.route.window}` }, (s.mode || app.route.window).toUpperCase()),
      s.b && h('span', { class: 'b' }, s.b),
      h('span', { class: 'c' }, s.c || ''),
      s.y && h('span', { class: 'y' }, s.y),
      h('span', { class: 'z' }, app.data ? app.data.commit : '…'),
    ].filter(Boolean)
  );
}

function openHelp() {
  if (app.popupOpen) return;
  app.popupOpen = true;
  const close = () => { app.popupOpen = false; backdrop.remove(); };
  const backdrop = h('div', { class: 'popup-backdrop', onclick: (e) => { if (e.target === backdrop) close(); } },
    h('div', { class: 'popup' },
      h('div', { class: 'title' }, 'warkop-nusantara code graph — shortcut keyboard'),
      h('table', {},
        h('tr', {}, h('td', { colspan: 2, class: 'sect' }, '-- jendela (tmux)')),
        h('tr', {}, h('td', {}, '1 / 2 / 3 / 4'), h('td', {}, 'Pindah tab: flows / iso (3D) / map / code')),
        h('tr', {}, h('td', {}, ':'), h('td', {}, 'Command line (:flows, :iso, :map, :code, :help)')),
        h('tr', {}, h('td', { colspan: 2, class: 'sect' }, '-- kontrol alur (flows & iso)')),
        h('tr', {}, h('td', {}, 'Space'), h('td', {}, 'Putar / jeda animasi otomatis')),
        h('tr', {}, h('td', {}, 'n / → / j'), h('td', {}, 'Langkah berikutnya')),
        h('tr', {}, h('td', {}, 'p / ← / k'), h('td', {}, 'Langkah sebelumnya')),
        h('tr', {}, h('td', {}, 'J / K'), h('td', {}, 'Ganti skenario berikutnya / sebelumnya')),
        h('tr', {}, h('td', {}, '0'), h('td', {}, 'Ulang skenario dari langkah 1')),
        h('tr', {}, h('td', {}, 'Esc / ?'), h('td', {}, 'Tutup / buka bantuan ini')))));
  document.body.append(backdrop);
}

function openCommandLine() {
  const input = h('input', { spellcheck: 'false', autocomplete: 'off', placeholder: 'flows | iso | map | code | help' });
  cmdline.replaceChildren(h('span', { style: 'color:var(--fg)' }, ':'), input);
  input.focus();
  input.addEventListener('keydown', (e) => {
    e.stopPropagation();
    if (e.key === 'Escape') cmdline.replaceChildren();
    if (e.key === 'Enter') {
      const [cmd, ...rest] = input.value.trim().split(/\s+/);
      cmdline.replaceChildren();
      if (cmd === '1' || cmd === 'flows') return app.go('flows', ...rest);
      if (cmd === '2' || cmd === 'iso') return app.go('iso', ...rest);
      if (cmd === '3' || cmd === 'map') return app.go('map');
      if (cmd === '4' || cmd === 'code') return app.go('code', ...rest);
      if (cmd === 'help' || cmd === 'h') return openHelp();
      app.message(`E492: perintah tidak dikenal "${cmd}"`, true);
    }
  });
  input.addEventListener('blur', () => { if (cmdline.contains(input)) cmdline.replaceChildren(); });
}

function render() {
  if (!app.data) return;
  app.route = parseHash();
  drawTmux();
  app.view?.destroy?.();
  app.status = {};
  const win = WINDOWS.find((w) => w.id === app.route.window) || WINDOWS[0];
  panesEl.replaceChildren();
  app.view = win.mount(app, panesEl, app.route.args);
  drawLualine();
}

window.addEventListener('keydown', (e) => {
  if (e.target instanceof HTMLInputElement) return;
  if (e.key === 'Escape' && app.popupOpen) {
    document.querySelector('.popup-backdrop')?.remove();
    app.popupOpen = false;
    return;
  }
  if (app.popupOpen || !app.data || e.metaKey || e.altKey) return;
  if (/^[1-4]$/.test(e.key) && !e.ctrlKey) return app.go(WINDOWS[Number(e.key) - 1].id);
  if (e.key === ':') { e.preventDefault(); return openCommandLine(); }
  if (e.key === '?') return openHelp();
  if (app.view?.key?.(e)) e.preventDefault();
});

window.addEventListener('hashchange', render);

drawTmux();
drawLualine();
app.message('memuat data/code-graph.json …');

fetch('data/code-graph.json')
  .then((r) => (r.ok ? r.json() : Promise.reject(new Error(`code-graph.json HTTP ${r.status}`))))
  .then((data) => {
    app.data = data;
    app.nodeById = new Map(data.nodes.map((n) => [n.id, n]));
    app.message(`warkop-nusantara: ${data.stats.files} files, ${data.stats.lines} lines, ${data.stats.nodes} symbols · tekan ? untuk shortcut`);
    render();
  })
  .catch((err) => app.message(err.message, true));
