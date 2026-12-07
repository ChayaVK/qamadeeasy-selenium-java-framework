// Shared helpers for every shop page.
(function () {
  const QS = {};
  QS.esc = (s) => String(s ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  QS.money = (n) => '₹' + Number(n).toLocaleString('en-IN');
  QS.api = async (path, opts = {}) => {
    const init = { method: opts.method || 'GET', headers: {}, credentials: 'same-origin' };
    if (opts.body !== undefined) {
      if (opts.body instanceof FormData) init.body = opts.body;
      else { init.headers['Content-Type'] = 'application/json'; init.body = JSON.stringify(opts.body); }
    }
    const res = await fetch(path, init);
    let data = null; const text = await res.text();
    try { data = text ? JSON.parse(text) : null; } catch { data = text; }
    return { ok: res.ok, status: res.status, data };
  };
  let meCache;
  QS.me = async () => {
    if (meCache !== undefined) return meCache;
    const r = await QS.api('/api/auth/session');
    meCache = r.ok ? r.data.user : null;
    if (!meCache) localStorage.removeItem('qms_user');
    return meCache;
  };
  QS.requireLogin = async () => {
    const u = await QS.me();
    if (!u) { location.href = '/login?next=' + encodeURIComponent(location.pathname + location.search); return null; }
    return u;
  };
  QS.toast = (msg, type) => {
    let area = document.querySelector('.toast-area');
    if (!area) { area = document.createElement('div'); area.className = 'toast-area'; document.body.appendChild(area); }
    const t = document.createElement('div'); t.className = 'toast' + (type === 'error' ? ' error' : ''); t.setAttribute('role', 'status'); t.dataset.testid = 'toast'; t.textContent = msg;
    area.appendChild(t); setTimeout(() => t.remove(), 3000);
  };
  QS.refreshCartCount = async () => {
    const el = document.querySelector('[data-testid="cart-count"]'); if (!el) return;
    const u = await QS.me(); if (!u) { el.textContent = '0'; return; }
    const r = await QS.api('/api/cart'); el.textContent = r.ok ? String(r.data.count) : '0';
  };
  QS.showErrors = (form, errors) => {
    form.querySelectorAll('.error').forEach((e) => (e.textContent = ''));
    form.querySelectorAll('.invalid').forEach((e) => { e.classList.remove('invalid'); e.removeAttribute('aria-invalid'); });
    for (const [k, msg] of Object.entries(errors || {})) {
      const input = form.querySelector(`[name="${k}"]`); const box = form.querySelector(`[data-error-for="${k}"]`);
      if (input) { input.classList.add('invalid'); input.setAttribute('aria-invalid', 'true'); }
      if (box) box.textContent = msg;
    }
  };
  QS.logout = async () => { await QS.api('/api/auth/logout', { method: 'POST' }); localStorage.removeItem('qms_user'); location.href = '/login'; };

  async function header() {
    const slot = document.getElementById('site-header'); if (!slot) return;
    const active = document.body.dataset.page || '';
    const u = await QS.me();
    const nav = [['/products', 'Products', 'products'], ['/playground', 'Playground', 'playground'], ['/api-docs', 'API Docs', 'api-docs']];
    slot.outerHTML = `
<header class="site-header">
  <div class="bar">
    <a class="brand" href="/" aria-label="QAMadeEasy Shop home"><span class="qa">QA</span>MadeEasy Shop</a>
    <nav aria-label="Main">${nav.map(([h, t, k]) => `<a href="${h}"${active === k ? ' aria-current="page"' : ''}>${t}</a>`).join('')}</nav>
    <form class="header-search" role="search" action="/products">
      <input type="search" name="search" placeholder="Search products" aria-label="Search products" data-testid="header-search" value="${QS.esc(new URLSearchParams(location.search).get('search') || '')}">
      <button type="submit">Search</button>
    </form>
    <a class="cart-link" href="/cart" data-testid="cart-link">Cart<span class="cart-count" data-testid="cart-count">0</span></a>
    ${u ? `<div class="user-menu">
      <button type="button" aria-haspopup="true" data-testid="user-menu">Hi, ${QS.esc(u.name.split(' ')[0])} ▾</button>
      <div class="menu" role="menu">
        <a role="menuitem" href="/profile">My profile</a>
        <a role="menuitem" href="/orders">My orders</a>
        ${u.role === 'admin' ? '<a role="menuitem" href="/admin">Admin panel</a>' : ''}
        <button role="menuitem" type="button" data-testid="logout">Log out</button>
      </div></div>` : `<a class="btn btn-gold btn-sm" href="/login" data-testid="login-link">Log in</a>`}
  </div>
</header>`;
    const lo = document.querySelector('[data-testid="logout"]'); if (lo) lo.addEventListener('click', QS.logout);
    QS.refreshCartCount();
  }
  function footer() {
    const slot = document.getElementById('site-footer'); if (!slot) return;
    slot.outerHTML = `<footer class="site-footer">QAMadeEasy Shop is a practice website for learning test automation. Orders and payments here are for practice only.
      · <a href="/playground">Playground</a> · <a href="/api-docs">API docs</a></footer>`;
  }
  QS.ready = (async () => { await header(); footer(); })();
  window.QS = QS;
})();
