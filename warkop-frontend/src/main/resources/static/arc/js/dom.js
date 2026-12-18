export function h(tag, attrs = {}, ...children) {
  const el = document.createElement(tag);
  for (const [k, v] of Object.entries(attrs || {})) {
    if (v == null || v === false) continue;
    if (k === 'class') el.className = v;
    else if (k.startsWith('on') && typeof v === 'function') el.addEventListener(k.slice(2).toLowerCase(), v);
    else el.setAttribute(k, v === true ? '' : String(v));
  }
  for (const ch of children.flat(Infinity)) {
    if (ch == null || ch === false) continue;
    el.append(typeof ch === 'string' || typeof ch === 'number' ? document.createTextNode(String(ch)) : ch);
  }
  return el;
}

const SVG_NS = 'http://www.w3.org/2000/svg';

export function s(tag, attrs = {}, ...children) {
  const el = document.createElementNS(SVG_NS, tag);
  for (const [k, v] of Object.entries(attrs || {})) {
    if (v == null || v === false) continue;
    el.setAttribute(k, String(v));
  }
  for (const ch of children.flat(Infinity)) {
    if (ch == null || ch === false) continue;
    el.append(typeof ch === 'string' || typeof ch === 'number' ? document.createTextNode(String(ch)) : ch);
  }
  return el;
}

export function textWidth(text, pxPerChar = 6.8) {
  return Math.max(40, String(text || '').length * pxPerChar);
}

export function createPane(name) {
  const nameEl = h('span', { class: 'name' }, name);
  const extraEl = h('span', { class: 'extra' });
  const ctrlEl = h('span', { class: 'ctrl-bar' });
  const head = h('div', { class: 'pane-head' }, nameEl, extraEl, ctrlEl);
  const body = h('div', { class: 'pane-body' });
  const root = h('div', { class: 'pane' }, head, body);
  return {
    root, head, body, ctrl: ctrlEl,
    setExtra(...items) { extraEl.replaceChildren(...items); },
  };
}
