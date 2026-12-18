import { h, createPane } from './dom.js';
import { renderSourceCode } from './code.js';

export function mountCode(app, container, [fileArg, lineArg]) {
  const data = app.data;
  const files = data.files;
  let currentFile = files.find((f) => f.path === fileArg)?.path || 'src/main/java/com/warkop/service/PesananDineInService.java';
  if (!data.sources[currentFile] && files.length) currentFile = files[0].path;
  let cursorLine = Math.max(1, Number(lineArg || 1));

  const filesPane = createPane('files');
  const codePane = createPane('buffer');
  container.style.gridTemplateColumns = 'minmax(260px, 0.45fr) minmax(0, 1.55fr)';
  container.replaceChildren(
    h('div', { class: 'col' }, filesPane.root),
    h('div', { class: 'col' }, codePane.root)
  );

  const filterInput = h('input', { class: 'file-filter', placeholder: '/ cari file java / html / js / sql...', autocomplete: 'off' });
  const listWrap = h('div', {});
  filesPane.body.replaceChildren(filterInput, listWrap);

  function drawFiles() {
    const q = filterInput.value.trim().toLowerCase();
    const filtered = files.filter((f) => !q || f.path.toLowerCase().includes(q));
    let layer = null;
    const rows = [];
    for (const f of filtered) {
      if (f.layer !== layer) {
        layer = f.layer;
        rows.push(h('li', { class: 'group' }, `-- ${layer}`));
      }
      const short = f.path.replace(/^src\/main\/java\/com\/warkop\//, '')
        .replace(/^warkop-frontend\/src\/main\/java\/com\/warkop\/frontend\//, '')
        .replace(/^warkop-frontend\/src\/main\/resources\//, '');
      rows.push(h('li', {
        class: f.path === currentFile ? 'sel' : '',
        title: f.path,
        onclick: () => {
          currentFile = f.path;
          cursorLine = 1;
          app.replace('code', currentFile, '1');
          drawFiles();
          drawCode();
        },
      }, short));
    }
    listWrap.replaceChildren(h('ul', { class: 'list' }, ...rows));
    filesPane.setExtra(`${filtered.length}/${files.length}`);
  }

  function drawCode() {
    const text = data.sources[currentFile] || '';
    const lang = currentFile.split('.').pop();
    codePane.setExtra(`${currentFile}:${cursorLine}`);
    renderSourceCode(codePane.body, {
      text,
      lang,
      cursorRow: cursorLine - 1,
    });
    app.setStatus({
      mode: 'code',
      b: currentFile,
      c: `baris ${cursorLine} · ${(text.split('\n')).length} lines`,
      y: lang.toUpperCase(),
    });
  }

  filterInput.addEventListener('input', drawFiles);
  drawFiles();
  drawCode();

  return {
    key(e) {
      if (e.key === '/') { filterInput.focus(); return true; }
      return false;
    },
  };
}
