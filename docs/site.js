'use strict';
// Set this for a custom domain. Standard github.io project sites need no configuration.
const customRepo = '';
const owner = location.hostname.match(/^([a-z0-9-]+)\.github\.io$/i)?.[1];
const slug = location.pathname.split('/').filter(Boolean)[0];
const project = !slug || slug === 'index.html' ? location.hostname : slug;
const remote = customRepo || (owner ? 'https://github.com/' + owner + '/' + project : '');
const source = path => remote ? remote + '/blob/main/' + path : '../' + path;
const $ = s => document.querySelector(s);
document.querySelectorAll('[data-source]').forEach(a => a.href = source(a.dataset.source));
if (remote) {
  $('#project').href = remote;
  document.querySelectorAll('[data-download]').forEach(a => {
    a.href = remote + '/releases/download/v0.1.1/' + a.dataset.download;
  });
}
let selected = '全部', expanded = false;
const search = $('#query'), more = $('#more'), results = $('#results');
function draw() {
  const terms = search.value.toLowerCase().trim().split(/\s+/);
  const matches = catalog.filter(x => (selected === '全部' || selected === x.group) &&
    terms.every(t => [x.name, x.zh, x.route].join(' ').toLowerCase().includes(t)));
  results.replaceChildren();
  $('#summary').textContent = matches.length ? '共 ' + matches.length + ' 个演示入口' : '没有找到组件，请换个关键词或分类。';
  more.hidden = matches.length <= 9;
  more.textContent = expanded ? '收起列表' : '查看全部 ' + matches.length + ' 项';
  for (const item of matches.slice(0, expanded ? matches.length : 9)) {
    const row = document.createElement('article'), name = document.createElement('strong');
    const detail = document.createElement('span'), links = document.createElement('div');
    name.textContent = item.name + ' · ' + item.zh;
    detail.textContent = item.route;
    for (const [field,label] of [['impl','Kotlin 源码'],['demo','示例'],['contract','契约']]) {
      const a = document.createElement('a');
      a.href = source(item[field]); a.textContent = label + ' ↗';
      a.setAttribute('aria-label', item.name + ' ' + label); links.append(a);
    }
    row.append(name, detail, links); results.append(row);
  }
}
for (const group of new Set(['全部', ...catalog.map(x => x.group)])) {
  const b = document.createElement('button');
  b.type = 'button'; b.textContent = group;
  b.setAttribute('aria-pressed', String(selected === group));
  b.onclick = () => {
    $('#filters [aria-pressed=true]').setAttribute('aria-pressed', 'false');
    b.setAttribute('aria-pressed', 'true'); selected = group; expanded = false; draw();
  };
  $('#filters').append(b);
}
more.onclick = () => { expanded = !expanded; draw(); if (!expanded) $('#components').scrollIntoView(); };
search.oninput = () => { expanded = false; draw(); };
draw();
const copy = $('#copy');
let timer;
document.querySelectorAll('[data-file]').forEach(b => b.onclick = () => {
  document.querySelectorAll('[data-file]').forEach(x => x.setAttribute('aria-pressed', String(x === b)));
  document.querySelectorAll('.editor pre').forEach(p => p.hidden = p.id !== b.dataset.file);
  copy.textContent = '复制';
});
copy.onclick = async () => {
  const code = $('.editor pre:not([hidden]) code');
  try { await navigator.clipboard.writeText(code.textContent); copy.textContent = '已复制'; }
  catch {
    const r = document.createRange(); r.selectNodeContents(code);
    getSelection().removeAllRanges(); getSelection().addRange(r); copy.textContent = '已选中';
  }
  clearTimeout(timer); timer = setTimeout(() => copy.textContent = '复制', 1800);
};
