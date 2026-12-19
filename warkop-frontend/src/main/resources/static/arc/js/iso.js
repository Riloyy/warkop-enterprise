import { h, s, textWidth } from './dom.js';
import { mountFlowPlayer, MARK } from './flow-player.js';

const W = 38;
const SQRT2 = Math.SQRT2;
const TONES = {
  blue: '#6b99e8',
  yellow: '#f0c674',
  green: '#00d700',
  sage: '#a7b879',
  orange: '#ffaf00',
  magenta: '#d75fd7',
};
const KIND_COLOR = {
  route: '#f0c674',
  http: '#6b99e8',
  call: '#00d700',
  db: '#a7b879',
  ui: '#d75fd7',
};
const FAIL = '#ff5f5f';
const METAL = { top: '#4a4a4a', left: '#2c2c2c', right: '#1c1c1c' };

// Isometric projection
const P = (gx, gy, z = 0) => [(gx - gy) * W, ((gx + gy) * W) / 2 - z];
const pts = (list) => list.map((p) => p.join(',')).join(' ');

function mix(hex, other, t) {
  const a = hex.match(/\w\w/g).map((x) => parseInt(x, 16));
  const b = other.match(/\w\w/g).map((x) => parseInt(x, 16));
  return '#' + a.map((v, i) => Math.round(v + (b[i] - v) * t).toString(16).padStart(2, '0')).join('');
}
const shades = (hex) => ({ top: mix(hex, '#ffffff', 0.16), left: mix(hex, '#000000', 0.35), right: mix(hex, '#000000', 0.6) });

// Warkop Nusantara Isometric Topology
const NODES = [
  { id: 'browser',  label: 'KASIR / BROWSER', sub: 'html5 + cart + qris',      shape: 'person',   at: [0.5, 5.5], tone: 'blue',   labelAt: [-0.2, 7.1] },
  { id: 'postman',  label: 'POSTMAN',         sub: '40 api test requests',     shape: 'terminal', at: [0.5, 1.0], tone: 'orange', labelAt: [-0.1, 2.5] },
  { id: 'frontend', label: 'FRONTEND',        sub: 'thymeleaf :8080',          shape: 'window',   at: [5.5, 5.5], tone: 'yellow', labelAt: [4.9, 7.1] },
  { id: 'backend',  label: 'BACKEND',         sub: 'spring rest :8090',        shape: 'racks',    at: [10.0, 5.5], tone: 'green', labelAt: [9.8, 7.1] },
  { id: 'mysql',    label: 'MYSQL',           sub: 'db_warkop (7 tabel)',      shape: 'db',       at: [14.0, 5.5], tone: 'sage',  labelAt: [13.4, 7.1] },
];

const EDGES = [
  { id: 'browser-frontend', from: 'browser',  to: 'frontend', path: [[0.5, 5.5], [5.5, 5.5]], label: 'HTTP GET / POST' },
  { id: 'frontend-backend', from: 'frontend', to: 'backend',  path: [[5.5, 5.5], [10.0, 5.5]], label: 'RESTTEMPLATE JSON' },
  { id: 'backend-mysql',    from: 'backend',  to: 'mysql',    path: [[10.0, 5.5], [14.0, 5.5]], label: 'JPA / JDBC :3306' },
  { id: 'postman-backend',  from: 'postman',  to: 'backend',  path: [[0.5, 1.0], [10.0, 1.0], [10.0, 5.5]], label: 'DIRECT REST API :8090', labelOn: 0 },
];

const ZONES = [
  { id: 'client', label: 'CLIENT & TESTING', from: [-1.2, -0.4], to: [2.4, 7.8], tone: 'zone-client', labelSide: 'left' },
  { id: 'stack',  label: 'WARKOP NUSANTARA FULL-STACK (LOCALHOST)', from: [3.8, 2.4], to: [15.8, 7.8], tone: 'zone-stack', labelSide: 'front' },
];

const byId = new Map(NODES.map((n) => [n.id, n]));

function findRoute(from, to) {
  if (from === to) return [];
  const prev = new Map([[from, null]]);
  const q = [from];
  while (q.length) {
    const at = q.shift();
    if (at === to) break;
    for (const e of EDGES) {
      const next = e.from === at ? e.to : e.to === at ? e.from : null;
      if (next && !prev.has(next)) {
        prev.set(next, { edge: e, reversed: e.to === at });
        q.push(next);
      }
    }
  }
  if (!prev.has(to)) return [];
  const hops = [];
  for (let at = to; prev.get(at); ) {
    const hop = prev.get(at);
    hops.unshift(hop);
    at = hop.reversed ? hop.edge.to : hop.edge.from;
  }
  return hops;
}

function routePoints(hops) {
  const out = [];
  for (const { edge, reversed } of hops) {
    const path = reversed ? [...edge.path].reverse() : edge.path;
    for (const p of path) {
      if (!out.length || out[out.length - 1][0] !== p[0] || out[out.length - 1][1] !== p[1]) out.push(p);
    }
  }
  return out;
}

function prism(cx, cy, w, d, height, colors, z0 = 0) {
  const [x0, x1, y0, y1] = [cx - w / 2, cx + w / 2, cy - d / 2, cy + d / 2];
  const z1 = z0 + height;
  return s('g', {},
    s('polygon', { points: pts([P(x0, y1, z0), P(x1, y1, z0), P(x1, y1, z1), P(x0, y1, z1)]), fill: colors.left }),
    s('polygon', { points: pts([P(x1, y0, z0), P(x1, y1, z0), P(x1, y1, z1), P(x1, y0, z1)]), fill: colors.right }),
    s('polygon', { points: pts([P(x0, y0, z1), P(x1, y0, z1), P(x1, y1, z1), P(x0, y1, z1)]), fill: colors.top }));
}

const leftFace = (x0, x1, gy, z0, z1, attrs) =>
  s('polygon', { points: pts([P(x0, gy, z0), P(x1, gy, z0), P(x1, gy, z1), P(x0, gy, z1)]), ...attrs });
const leftLine = (x0, x1, gy, z, attrs) => {
  const [a, b] = [P(x0, gy, z), P(x1, gy, z)];
  return s('line', { x1: a[0], y1: a[1], x2: b[0], y2: b[1], ...attrs });
};

function rack(cx, cy, height, tone) {
  const t = TONES[tone];
  const y1 = cy + 0.4;
  const slots = [];
  for (let z = 10; z < height - 6; z += 9) {
    slots.push(leftLine(cx - 0.32, cx + 0.32, y1, z, { stroke: '#141414', 'stroke-width': 3 }));
    const [lx, ly] = P(cx + 0.28, y1, z + 4);
    slots.push(s('circle', { cx: lx, cy: ly, r: 1.7, fill: t, class: 'led' }));
  }
  return s('g', {},
    prism(cx, cy, 0.8, 0.8, height, METAL),
    ...slots,
    s('polygon', {
      points: pts([P(cx - 0.4, cy - 0.4, height), P(cx + 0.4, cy - 0.4, height), P(cx + 0.4, cy + 0.4, height), P(cx - 0.4, cy + 0.4, height)]),
      fill: t, opacity: 0.25,
    }));
}

function cylinder(cx, cy, r, z0, height, colors) {
  const [x, yb] = P(cx, cy, z0);
  const yt = yb - height;
  const rx = SQRT2 * r * W;
  const ry = rx / 2;
  return s('g', {},
    s('ellipse', { cx: x, cy: yb, rx, ry, fill: colors.right }),
    s('rect', { x: x - rx, y: yt, width: rx, height, fill: colors.left }),
    s('rect', { x, y: yt, width: rx, height, fill: colors.right }),
    s('ellipse', { cx: x, cy: yt, rx, ry, fill: colors.top }));
}

const SHAPES = {
  racks: (n) => s('g', {},
    rack(n.at[0] - 0.5, n.at[1] - 0.5, 76, n.tone),
    rack(n.at[0] + 0.5, n.at[1] - 0.5, 66, n.tone),
    rack(n.at[0], n.at[1] + 0.5, 58, n.tone)),
  window(n) {
    const [cx, cy] = n.at;
    const t = TONES[n.tone];
    const gy = cy + 0.06;
    const rows = [0.64, 0.50, 0.36].map((f, i) =>
      leftFace(cx - 0.55, cx - 0.55 + 1.1 * f, gy, 50 - i * 11, 55 - i * 11, { fill: '#3a3a3a' }));
    return s('g', {},
      prism(cx, cy + 0.15, 0.5, 0.5, 6, METAL),
      prism(cx, cy, 1.4, 0.12, 76, METAL, 6),
      leftFace(cx - 0.62, cx + 0.62, gy, 12, 78, { fill: '#0d0d0d' }),
      leftFace(cx - 0.62, cx + 0.62, gy, 70, 78, { fill: t }),
      ...rows,
      leftFace(cx + 0.1, cx + 0.55, gy, 18, 32, { fill: t, opacity: 0.85 }));
  },
  terminal(n) {
    const [cx, cy] = n.at;
    const t = TONES[n.tone];
    return s('g', {},
      prism(cx, cy, 1.1, 0.8, 22, METAL),
      prism(cx - 0.1, cy - 0.2, 0.8, 0.1, 34, METAL, 22),
      leftFace(cx - 0.45, cx + 0.25, cy - 0.14, 27, 52, { fill: t, opacity: 0.9 }),
      leftFace(cx - 0.38, cx + 0.1, cy - 0.14, 44, 48, { fill: '#000', opacity: 0.55 }),
      prism(cx + 0.3, cy + 0.15, 0.36, 0.22, 3, shades('#d0d0d0'), 22));
  },
  db(n) {
    const [cx, cy] = n.at;
    const c = shades(TONES[n.tone]);
    return s('g', {}, ...[0, 1, 2].map((i) => cylinder(cx, cy, 0.55, i * 19, 15, c)));
  },
  person(n) {
    const [cx, cy] = n.at;
    const c = shades(TONES[n.tone]);
    const [hx, hy] = P(cx - 0.35, cy - 0.1, 44);
    return s('g', {},
      cylinder(cx - 0.35, cy - 0.1, 0.2, 0, 34, c),
      s('circle', { cx: hx, cy: hy, r: 8, fill: '#d8d8d8' }),
      prism(cx + 0.45, cy + 0.2, 0.7, 0.5, 24, METAL),
      prism(cx + 0.45, cy + 0.2, 0.6, 0.4, 2, shades('#9a9a9a'), 24),
      leftFace(cx + 0.18, cx + 0.72, cy - 0.02, 26, 44, { fill: '#2c2c2c' }),
      leftFace(cx + 0.22, cx + 0.68, cy - 0.02, 28, 42, { fill: c.top, opacity: 0.85 }));
  },
};

const HEIGHT = { racks: 76, window: 82, terminal: 56, db: 55, person: 54 };

function floorText(gx, gy, text, cls, alongGy = false, dy = 0) {
  const [x, y] = P(gx, gy);
  const m = alongGy ? `matrix(0.894,-0.447,0.894,0.447,${x},${y})` : `matrix(0.894,0.447,-0.894,0.447,${x},${y})`;
  return s('text', { transform: m, class: cls, y: dy }, text);
}

function zoneSlab(z) {
  const [x0, y0] = z.from;
  const [x1, y1] = z.to;
  const grid = [];
  if (z.id === 'stack') {
    for (let gx = Math.ceil(x0); gx <= x1; gx++) {
      grid.push(s('line', { class: 'grid', x1: P(gx, y0)[0], y1: P(gx, y0)[1], x2: P(gx, y1)[0], y2: P(gx, y1)[1] }));
    }
    for (let gy = Math.ceil(y0); gy <= y1; gy++) {
      grid.push(s('line', { class: 'grid', x1: P(x0, gy)[0], y1: P(x0, gy)[1], x2: P(x1, gy)[0], y2: P(x1, gy)[1] }));
    }
  }
  const d = 7;
  let lbl = null;
  if (z.label) {
    if (z.labelSide === 'left') {
      lbl = floorText(x0 + 0.45, y1 - 0.3, z.label, 'zone-label', true);
    } else {
      lbl = floorText(x1 - 0.35, y1 - 0.3, z.label, 'zone-label');
      lbl.setAttribute('text-anchor', 'end');
    }
  }
  return s('g', { class: `zone ${z.tone}` },
    s('polygon', { class: 'side l', points: pts([P(x0, y1), P(x1, y1), P(x1, y1, -d), P(x0, y1, -d)]) }),
    s('polygon', { class: 'side r', points: pts([P(x1, y0), P(x1, y1), P(x1, y1, -d), P(x1, y0, -d)]) }),
    s('polygon', { class: 'top', points: pts([P(x0, y0), P(x1, y0), P(x1, y1), P(x0, y1)]) }),
    ...grid,
    lbl);
}

const screenPath = (points) => points.map((p, i) => `${i ? 'L' : 'M'}${P(...p).join(',')}`).join(' ');

function edgeLabel(e) {
  const i = e.labelOn ?? 0;
  const [a, b] = [e.path[i], e.path[i + 1]];
  const alongGy = a[0] === b[0];
  const mid = [(a[0] + b[0]) / 2, (a[1] + b[1]) / 2];
  const t = floorText(alongGy ? mid[0] + 0.42 : mid[0], alongGy ? mid[1] : mid[1] + 0.42, e.label, 'edge-label', alongGy);
  t.setAttribute('text-anchor', 'middle');
  return t;
}

function bounds() {
  const xs = [];
  const ys = [];
  for (const z of ZONES) {
    for (const [gx, gy] of [z.from, z.to, [z.from[0], z.to[1]], [z.to[0], z.from[1]]]) {
      const [x, y] = P(gx, gy);
      xs.push(x); ys.push(y);
    }
  }
  for (const n of NODES) {
    const [x, y] = P(...n.at, HEIGHT[n.shape] + 44);
    xs.push(x); ys.push(y);
  }
  const pad = 36;
  return [Math.min(...xs) - pad, Math.min(...ys) - pad, Math.max(...xs) - Math.min(...xs) + pad * 2, Math.max(...ys) - Math.min(...ys) + pad * 2 + 16];
}

function isoStage({ flow, el, pane }) {
  const svg = s('svg', { class: 'iso', viewBox: bounds().join(' '), preserveAspectRatio: 'xMidYMid meet' });
  const edgeEls = new Map();
  const nodeEls = new Map();

  const floor = s('g', {}, ...ZONES.map(zoneSlab));
  for (const e of EDGES) {
    const p = s('path', { class: 'net-edge', d: screenPath(e.path) });
    edgeEls.set(e.id, p);
    floor.append(p);
  }
  floor.append(...EDGES.map(edgeLabel));

  for (const n of NODES) {
    const [lx, ly] = n.labelAt || [n.at[0] - 0.5, n.at[1] + 1.3];
    const [sx, sy] = P(n.at[0] + 0.15, n.at[1] + 0.15);
    const sr = SQRT2 * (n.shape === 'racks' ? 0.9 : 0.6) * W;
    floor.append(s('ellipse', { class: 'shadow', cx: sx, cy: sy, rx: sr, ry: sr / 2 }));

    const ring = s('ellipse', {
      class: 'ring',
      cx: P(...n.at)[0], cy: P(...n.at)[1],
      rx: SQRT2 * 0.9 * W, ry: (SQRT2 * 0.9 * W) / 2,
      stroke: TONES[n.tone],
    });
    floor.append(
      ring,
      floorText(lx, ly, n.label, 'node-label'),
      floorText(lx, ly, n.sub, 'node-sub', false, 14)
    );
    nodeEls.set(n.id, { ring });
  }

  const trail = s('g', { class: 'trail' });
  const objects = s('g', {},
    ...[...NODES].sort((a, b) => (a.at[0] + a.at[1]) - (b.at[0] + b.at[1])).map((n) =>
      s('g', { class: 'obj', 'data-node': n.id },
        s('title', {}, `${n.label}: ${n.sub}`),
        SHAPES[n.shape](n))));
  const fx = s('g', {});

  svg.append(floor, trail, objects, fx);
  el.append(svg);

  pane.setExtra('arsitektur 3D  ',
    h('span', {},
      ...Object.entries(KIND_COLOR).map(([k, c]) => h('span', { style: `color:${c}` }, `● ${k}  `)),
      h('span', { class: 'o-fail' }, '✗ error')));

  const routes = flow.steps.map((st) => findRoute(st.from, st.to));
  let raf = 0;

  function floatingTag(nodeId, text, color, fail) {
    const n = byId.get(nodeId);
    if (!n) return null;
    const [x, y] = P(...n.at, HEIGHT[n.shape] + 28);
    const shortTxt = text.length > 44 ? text.slice(0, 42) + '…' : text;
    const w = textWidth(shortTxt) + 18;
    return s('g', { class: `tag${fail ? ' fail' : ''}` },
      s('line', { x1: x, y1: y + 11, x2: x, y2: y + 24, stroke: color }),
      s('rect', { x: x - w / 2, y: y - 11, width: w, height: 22, stroke: color }),
      s('text', { x, y, 'text-anchor': 'middle' }, shortTxt));
  }

  function animatePacket(points, color, fail) {
    const screen = points.map((p) => P(...p));
    const lengths = screen.slice(1).map((p, i) => Math.hypot(p[0] - screen[i][0], p[1] - screen[i][1]));
    const total = lengths.reduce((a, b) => a + b, 0);
    if (total <= 0) return;

    const dot = s('g', { class: 'packet' },
      s('circle', { r: 12, fill: color, opacity: 0.26 }),
      s('circle', { r: 5.5, fill: color }));
    fx.append(dot);

    const duration = Math.max(550, Math.min(1300, total * 2.4));
    const start = performance.now();
    const frame = (now) => {
      const t = Math.min(1, (now - start) / duration);
      const eased = t < 0.5 ? 2 * t * t : 1 - ((-2 * t + 2) ** 2) / 2;
      let left = eased * (fail ? 0.78 : 1) * total;
      let i = 0;
      while (i < lengths.length - 1 && left > lengths[i]) left -= lengths[i++];
      const f = lengths[i] ? left / lengths[i] : 0;
      const [ax, ay] = screen[i];
      const [bx, by] = screen[i + 1] || screen[i];
      dot.setAttribute('transform', `translate(${ax + (bx - ax) * f},${ay + (by - ay) * f})`);
      if (t < 1) {
        raf = requestAnimationFrame(frame);
      } else if (fail) {
        dot.replaceChildren(s('text', { class: 'cross', 'text-anchor': 'middle', 'dominant-baseline': 'middle' }, '✗'));
      }
    };
    raf = requestAnimationFrame(frame);
  }

  return {
    destroy() {
      if (raf) cancelAnimationFrame(raf);
    },
    paint(step) {
      if (raf) cancelAnimationFrame(raf);
      trail.replaceChildren();
      fx.replaceChildren();

      const usedEdges = new Set();
      const activeNodes = new Set();

      for (let i = 0; i <= step && i < flow.steps.length; i++) {
        for (const hop of routes[i]) usedEdges.add(hop.edge.id);
        activeNodes.add(flow.steps[i].from);
        activeNodes.add(flow.steps[i].to);
      }

      for (const [id, p] of edgeEls) {
        p.classList.toggle('used', usedEdges.has(id));
      }

      const st = flow.steps[step];
      const isFail = st?.outcome === 'fail';
      const color = isFail ? FAIL : (KIND_COLOR[st?.kind] || '#6b99e8');

      for (const [id, info] of nodeEls) {
        const isTarget = st && (id === st.from || id === st.to);
        info.ring.classList.toggle('on', Boolean(isTarget && !isFail));
        info.ring.classList.toggle('down', Boolean(st && id === st.to && isFail));
      }

      for (const obj of objects.querySelectorAll('.obj')) {
        const id = obj.dataset.node;
        obj.classList.toggle('idle', Boolean(st && !activeNodes.has(id)));
      }

      if (!st) return;

      const hops = routes[step];
      const points = routePoints(hops);
      if (points.length >= 2) {
        trail.append(s('path', {
          class: `route${isFail ? ' fail' : ''}`,
          d: screenPath(points),
          stroke: color,
        }));
        animatePacket(points, color, isFail);
      } else {
        // Self-processing pulse on the node
        const n = byId.get(st.to);
        if (n) {
          const [cx, cy] = P(...n.at);
          fx.append(s('ellipse', {
            class: 'pulse', cx, cy,
            rx: SQRT2 * 0.9 * W, ry: (SQRT2 * 0.9 * W) / 2,
            stroke: color,
          }));
        }
      }

      const tagEl = floatingTag(st.to, `${MARK[st.outcome] ? `${MARK[st.outcome]} ` : ''}${st.label}`, color, isFail);
      if (tagEl) fx.append(tagEl);
    },
  };
}

export const mountIso = (app, container, args) =>
  mountFlowPlayer(app, container, args, {
    windowId: 'iso',
    stageName: 'isometric',
    centerWidth: 'minmax(0, 1.65fr)',
    stage: isoStage,
  });
