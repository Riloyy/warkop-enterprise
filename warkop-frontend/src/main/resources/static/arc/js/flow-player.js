import { h, createPane } from './dom.js';
import { renderSourceCode } from './code.js';
import { FLOWS, STATE_KEYS, stateAt, findNeedleRow } from './scenarios.js';

const STEP_MS = 2300;
export const MARK = { fail: '✗', wait: '…' };

export function mountFlowPlayer(app, container, [flowArg, stepArg], { windowId, stageName, centerWidth, stage }) {
  const data = app.data;
  const flow = FLOWS.find((f) => f.id === flowArg) || FLOWS[0];

  const listPane = createPane('flows');
  const stagePane = createPane(stageName);
  const codePane = createPane('code');
  const infoPane = createPane('step');

  container.style.gridTemplateColumns = `minmax(230px, 0.42fr) ${centerWidth || 'minmax(0, 1.45fr)'} minmax(300px, 1fr)`;

  const col1 = h('div', { class: 'col' }, listPane.root);
  const col2 = h('div', { class: 'col' }, stagePane.root);
  const col3 = h('div', { class: 'col', style: 'grid-template-rows: 56% 44%;' }, codePane.root, infoPane.root);
  container.replaceChildren(col1, col2, col3);

  let step = stepArg !== undefined ? Math.min(flow.steps.length - 1, Math.max(-1, Number(stepArg) - 1)) : 0;
  if (Number.isNaN(step)) step = 0;
  let timer = null;

  const btnPrev = h('button', { class: 'ctrl-btn', title: 'Langkah sebelumnya (p / ←)', onclick: () => go(step - 1) }, '← prev');
  const btnPlay = h('button', { class: 'ctrl-btn', title: 'Putar / Jeda otomatis (Space)', onclick: () => togglePlay() }, '▶ play');
  const btnNext = h('button', { class: 'ctrl-btn', title: 'Langkah berikutnya (n / →)', onclick: () => go(step + 1) }, 'next →');
  const btnReset = h('button', { class: 'ctrl-btn', title: 'Ulang dari awal (0)', onclick: () => { stopPlay(); go(0); } }, '↺');
  stagePane.ctrl.append(btnPrev, btnPlay, btnNext, btnReset);

  function drawList() {
    let group = null;
    const items = [];
    FLOWS.forEach((f) => {
      if (f.group !== group) {
        group = f.group;
        items.push(h('li', { class: 'group' }, `-- ${group}`));
      }
      const hasFail = f.steps.some((st) => st.outcome === 'fail');
      items.push(
        h('li', {
          class: f.id === flow.id ? 'sel' : '',
          onclick: () => app.go(windowId, f.id, '1'),
        }, hasFail ? h('span', { class: 'badge-fail' }, '✗ ') : '', f.title)
      );
    });
    listPane.body.replaceChildren(h('ul', { class: 'list' }, ...items));
    listPane.setExtra(`${FLOWS.length} skenario`);
  }

  const stateEl = h('div', { class: 'state' });
  const stageEl = h('div', { class: `stage ${windowId}` });
  stagePane.body.classList.add(`${windowId}-body`);
  stagePane.body.replaceChildren(
    h('div', { class: 'flow-head' },
      h('div', { class: 'flow-title' }, flow.title),
      h('div', { class: 'flow-summary' }, flow.summary),
      flow.breaks && h('div', { class: 'flow-meta' }, h('span', { class: 'o-fail' }, 'breaks at  '), flow.breaks),
      flow.recovery && h('div', { class: 'flow-meta' }, h('span', { class: 'o-ok' }, 'recovery   '), flow.recovery),
      stateEl),
    stageEl
  );

  const stageView = stage({ app, data, flow, el: stageEl, pane: stagePane, go: (i) => { stopPlay(); go(i); } });

  function paintState() {
    const now = stateAt(flow, step);
    const before = stateAt(flow, step - 1);
    stateEl.replaceChildren(
      ...STATE_KEYS.map((k) => {
        const val = now[k] ?? '-';
        const changed = step >= 0 && val !== (before[k] ?? '-');
        const isFail = String(val).includes('400');
        return h('span', { class: `chip${changed ? (isFail ? ' fail' : ' changed') : ''}` },
          h('span', { class: 'dim' }, `${k} `), val);
      })
    );
  }

  function paintCode(st) {
    const node = app.nodeById.get(st.node);
    if (!node || !node.file) {
      codePane.setExtra(st.node);
      codePane.body.replaceChildren(h('div', { class: 'info dim' }, `Simbol ${st.node} tidak terpetakan ke file.`));
      return;
    }
    const text = data.sources[node.file] || '';
    const row = findNeedleRow(node, text, st.line);
    const lang = node.file.split('.').pop();
    codePane.setExtra(`${node.file}:${row + 1}`);
    renderSourceCode(codePane.body, {
      text,
      lang,
      focusRange: [node.row, node.endRow],
      cursorRow: row,
      needle: st.line,
      isFail: st.outcome === 'fail',
    });
  }

  function paintInfo(st) {
    const node = app.nodeById.get(st.node);
    infoPane.body.replaceChildren(
      h('div', { class: 'info' },
        h('h3', {}, `Langkah ${step + 1}/${flow.steps.length}  ·  ${st.from} -> ${st.to}`),
        h('div', { class: `step-lbl${st.outcome ? ` o-${st.outcome}` : ''}` },
          `${MARK[st.outcome] ? `${MARK[st.outcome]} ` : ''}${st.label}`),
        h('section', {}, h('div', { class: 'why' }, st.text)),
        st.sees && h('section', {},
          h('div', { class: 'h' }, '-- yang dilihat kasir / user'),
          h('div', { class: 'why sees' }, st.sees)),
        h('section', {},
          h('div', { class: 'h' }, '-- lokasi di kode asli'),
          h('table', {},
            h('tr', {}, h('td', {}, 'simbol'), h('td', {}, node ? node.name : st.node)),
            node?.signature && h('tr', {}, h('td', {}, 'signature'), h('td', { class: 'dim' }, node.signature)),
            node?.file && h('tr', {}, h('td', {}, 'buka file'), h('td', {},
              h('a', { href: `#/code/${encodeURIComponent(node.file)}/${(findNeedleRow(node, data.sources[node.file], st.line)) + 1}` },
                `${node.file}:${findNeedleRow(node, data.sources[node.file], st.line) + 1}`))),
            h('tr', {}, h('td', {}, 'tampilan'), h('td', {},
              h('a', { href: `#/${windowId === 'flows' ? 'iso' : 'flows'}/${flow.id}/${step + 1}` },
                windowId === 'flows' ? 'buka di 3D Isometric (2:iso)' : 'buka di Sequence Diagram (1:flows)'))))))
    );
  }

  function paintStep() {
    stageView.paint(step);
    paintState();
    const st = flow.steps[step];
    if (st) {
      paintInfo(st);
      paintCode(st);
      app.setStatus({
        mode: windowId,
        b: `${flow.id} [${step + 1}/${flow.steps.length}]`,
        c: `${st.from} -> ${st.to}  ${st.label}`,
        y: timer ? 'PLAYING' : 'PAUSED',
      });
    } else {
      infoPane.body.replaceChildren(
        h('div', { class: 'info' },
          h('h3', {}, flow.title),
          h('section', {}, h('div', { class: 'why' }, flow.summary)),
          h('section', {}, h('div', { class: 'dim' }, 'Tekan Space untuk putar otomatis, n / → untuk langkah berikutnya, p / ← untuk sebelumnya, atau klik baris langkah langsung.')))
      );
      codePane.setExtra('pilih langkah');
      codePane.body.replaceChildren(h('div', { class: 'info dim' }, 'Klik langkah di panel tengah atau tekan Space / n untuk melihat kode aslinya.'));
      app.setStatus({ mode: windowId, b: flow.id, c: 'siap diputar (Space / n)', y: 'READY' });
    }
    app.replace(windowId, flow.id, String(step + 1));
  }

  function go(next) {
    step = Math.min(flow.steps.length - 1, Math.max(-1, next));
    paintStep();
  }

  function stopPlay() {
    if (timer) {
      clearInterval(timer);
      timer = null;
      btnPlay.textContent = '▶ play';
      btnPlay.classList.remove('playing');
    }
  }

  function togglePlay() {
    if (timer) {
      stopPlay();
      paintStep();
      return;
    }
    if (step >= flow.steps.length - 1) step = -1;
    btnPlay.textContent = '❚❚ pause';
    btnPlay.classList.add('playing');
    go(step + 1);
    timer = setInterval(() => {
      if (step >= flow.steps.length - 1) {
        stopPlay();
        paintStep();
      } else {
        go(step + 1);
      }
    }, STEP_MS);
  }

  drawList();
  paintStep();

  return {
    destroy() {
      stopPlay();
      stageView.destroy?.();
    },
    key(e) {
      if (e.key === ' ') { togglePlay(); return true; }
      if (e.key === 'n' || e.key === 'j' || e.key === 'ArrowRight' || e.key === 'ArrowDown') { stopPlay(); go(step + 1); return true; }
      if (e.key === 'p' || e.key === 'k' || e.key === 'ArrowLeft' || e.key === 'ArrowUp') { stopPlay(); go(step - 1); return true; }
      if (e.key === '0') { stopPlay(); go(0); return true; }
      if (e.key === 'J') {
        const idx = (FLOWS.indexOf(flow) + 1) % FLOWS.length;
        app.go(windowId, FLOWS[idx].id, '1');
        return true;
      }
      if (e.key === 'K') {
        const idx = (FLOWS.indexOf(flow) - 1 + FLOWS.length) % FLOWS.length;
        app.go(windowId, FLOWS[idx].id, '1');
        return true;
      }
      return false;
    },
  };
}
