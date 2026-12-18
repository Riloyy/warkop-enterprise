import { h, s } from './dom.js';
import { lanesOf } from './scenarios.js';
import { mountFlowPlayer, MARK } from './flow-player.js';

const ROW_H = 42;

const LANE_TITLES = {
  browser: 'BROWSER (KASIR)',
  postman: 'POSTMAN',
  frontend: 'FRONTEND :8080',
  backend: 'BACKEND :8090',
  mysql: 'MYSQL db_warkop',
};

function sequenceStage({ app, flow, el, pane, go }) {
  const lanes = lanesOf(flow);
  const gap = 165;
  const laneX = (lane) => 95 + lanes.indexOf(lane) * gap;
  const width = Math.max(540, laneX(lanes[lanes.length - 1]) + 210);
  const top = 50;
  const height = top + flow.steps.length * ROW_H + 22;

  const svg = s('svg', { class: 'seq flow', width, height });
  svg.append(
    s('defs', {},
      s('marker', {
        id: 'farrow', viewBox: '0 0 8 8', refX: 7, refY: 4,
        markerUnits: 'userSpaceOnUse', markerWidth: 9, markerHeight: 9, orient: 'auto-start-reverse',
      }, s('path', { d: 'M0,0 L8,4 L0,8 z', fill: 'context-stroke' })))
  );

  for (const lane of lanes) {
    svg.append(s('text', { x: laneX(lane), y: 20, 'text-anchor': 'middle', class: 'lane-head' }, LANE_TITLES[lane] || lane.toUpperCase()));
    svg.append(s('line', { x1: laneX(lane), x2: laneX(lane), y1: 32, y2: height - 10, class: 'life' }));
  }

  flow.steps.forEach((st, i) => {
    const y = top + i * ROW_H;
    const x1 = laneX(st.from);
    const x2 = laneX(st.to);
    const self = x1 === x2;
    const cls = `edge k-${st.kind}${st.outcome ? ` o-${st.outcome}` : ''}`;
    const labelX = self ? x1 + 36 : Math.min(x1, x2) + 10;
    const node = app.nodeById.get(st.node);
    const byName = node ? node.name : st.node;

    const g = s('g', { class: `row${st.outcome === 'fail' ? ' is-fail' : ''}`, 'data-step': i },
      s('rect', { class: 'row-bg', x: 0, y: y - ROW_H / 2, width, height: ROW_H }),
      s('text', { x: 10, y: y + 1, class: 'nr' }, String(i + 1)),
      self
        ? s('path', { class: cls, d: `M${x1},${y - 8} h28 v16 h-28`, 'marker-end': 'url(#farrow)', style: 'fill:none' })
        : s('line', { class: cls, x1, x2: x2 + (x2 > x1 ? -5 : 5), y1: y, y2: y, 'marker-end': 'url(#farrow)' }),
      s('text', { x: labelX, y: y - 9, class: `lbl${st.outcome ? ` o-${st.outcome}` : ''}` },
        `${MARK[st.outcome] ? `${MARK[st.outcome]} ` : ''}${st.label}`),
      s('text', { x: labelX, y: y + 12, class: 'by' }, byName)
    );
    g.addEventListener('click', () => go(i));
    svg.append(g);
  });

  el.append(svg);
  pane.setExtra(`${flow.steps.length} langkah  `,
    h('span', { class: 'dim' },
      h('span', { style: 'color:var(--yellow)' }, '● route  '),
      h('span', { style: 'color:var(--blue)' }, '● rest  '),
      h('span', { style: 'color:var(--sage)' }, '● mysql  '),
      h('span', { class: 'o-fail' }, '✗ error')));

  return {
    paint(step) {
      for (const g of svg.querySelectorAll('.row')) {
        const i = Number(g.dataset.step);
        g.classList.toggle('now', i === step);
        g.classList.toggle('done', i < step);
        g.classList.toggle('later', step >= 0 && i > step);
      }
      svg.querySelector('.row.now')?.scrollIntoView({ block: 'nearest' });
    },
  };
}

export const mountFlows = (app, container, args) =>
  mountFlowPlayer(app, container, args, { windowId: 'flows', stageName: 'sequence', stage: sequenceStage });
