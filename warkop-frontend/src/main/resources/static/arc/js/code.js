const JAVA_KW = new Set([
  'package', 'import', 'public', 'private', 'protected', 'class', 'interface', 'extends', 'implements',
  'return', 'if', 'else', 'for', 'while', 'try', 'catch', 'throw', 'throws', 'new', 'void', 'final',
  'static', 'null', 'true', 'false', 'this', 'super', 'int', 'double', 'long', 'boolean', 'var',
]);

const JS_KW = new Set([
  'const', 'let', 'var', 'function', 'return', 'if', 'else', 'for', 'while', 'new', 'true', 'false',
  'null', 'typeof', 'document', 'window', 'async', 'await', 'try', 'catch',
]);

const SQL_KW = new Set([
  'USE', 'SET', 'TRUNCATE', 'TABLE', 'INSERT', 'INTO', 'VALUES', 'SELECT', 'FROM', 'WHERE',
  'UPDATE', 'DELETE', 'ALTER', 'ADD', 'COLUMN', 'NOT', 'NULL', 'DEFAULT',
]);

function esc(str) {
  return str.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
}

function highlightLine(line, lang) {
  if (lang === 'html') {
    return esc(line)
      .replace(/(&lt;!--.*?--&gt;)/g, '<span class="tok-com">$1</span>')
      .replace(/(&lt;\/?[\w:-]+)/g, '<span class="tok-tag">$1</span>')
      .replace(/(th:[\w-]+|data-[\w-]+)/g, '<span class="tok-ann">$1</span>')
      .replace(/(&quot;[^&]*?&quot;|"[^"]*?")/g, '<span class="tok-str">$1</span>');
  }

  const trimmed = line.trimStart();
  if (trimmed.startsWith('//') || trimmed.startsWith('--') || trimmed.startsWith('*') || trimmed.startsWith('/*')) {
    return `<span class="tok-com">${esc(line)}</span>`;
  }

  const tokens = [];
  let i = 0;
  while (i < line.length) {
    const ch = line[i];
    if (ch === '"' || ch === "'") {
      const q = ch;
      let j = i + 1;
      while (j < line.length && (line[j] !== q || line[j - 1] === '\\')) j++;
      const lit = line.slice(i, j + 1);
      tokens.push(`<span class="tok-str">${esc(lit)}</span>`);
      i = j + 1;
      continue;
    }
    if (ch === '@' && lang === 'java') {
      let j = i + 1;
      while (j < line.length && /\w/.test(line[j])) j++;
      tokens.push(`<span class="tok-ann">${esc(line.slice(i, j))}</span>`);
      i = j;
      continue;
    }
    if (/[A-Za-z_]/.test(ch)) {
      let j = i + 1;
      while (j < line.length && /[\w]/.test(line[j])) j++;
      const word = line.slice(i, j);
      if ((lang === 'java' && JAVA_KW.has(word)) || (lang === 'js' && JS_KW.has(word)) || (lang === 'sql' && SQL_KW.has(word.toUpperCase()))) {
        tokens.push(`<span class="tok-kw">${esc(word)}</span>`);
      } else if (lang === 'java' && /^[A-Z]/.test(word)) {
        tokens.push(`<span class="tok-type">${esc(word)}</span>`);
      } else {
        tokens.push(esc(word));
      }
      i = j;
      continue;
    }
    if (/[0-9]/.test(ch)) {
      let j = i + 1;
      while (j < line.length && /[0-9._]/.test(line[j])) j++;
      tokens.push(`<span class="tok-num">${esc(line.slice(i, j))}</span>`);
      i = j;
      continue;
    }
    tokens.push(esc(ch));
    i++;
  }
  return tokens.join('');
}

export function renderSourceCode(container, { text, lang, focusRange, cursorRow, needle, isFail }) {
  const lines = (text || '').split('\n');
  const wrap = document.createElement('div');
  wrap.className = 'code-wrap';

  lines.forEach((raw, idx) => {
    const rowEl = document.createElement('div');
    const inFocus = !focusRange || (idx >= focusRange[0] && idx <= focusRange[1]);
    const isCursor = idx === cursorRow;
    rowEl.className = `code-line${inFocus ? '' : ' dim-line'}${isCursor ? ' cursor' : ''}${isCursor && isFail ? ' fail' : ''}`;
    rowEl.dataset.row = String(idx);

    const ln = document.createElement('span');
    ln.className = 'ln';
    ln.textContent = String(idx + 1);

    const src = document.createElement('span');
    src.className = 'src';
    let html = highlightLine(raw, lang);
    if (isCursor && needle && raw.includes(needle)) {
      const escapedNeedle = esc(needle);
      if (html.includes(escapedNeedle)) {
        html = html.replace(escapedNeedle, `<span class="tok-hi${isFail ? ' fail' : ''}">${escapedNeedle}</span>`);
      }
    }
    src.innerHTML = html || ' ';

    rowEl.append(ln, src);
    wrap.append(rowEl);
  });

  container.replaceChildren(wrap);
  const target = wrap.querySelector('.code-line.cursor') || (focusRange && wrap.querySelector(`[data-row="${focusRange[0]}"]`));
  if (target) {
    requestAnimationFrame(() => target.scrollIntoView({ block: 'center', behavior: 'instant' }));
  }
}
