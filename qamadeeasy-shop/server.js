// QAMadeEasy Shop: a practice website for SDETs.
// Zero dependencies: needs only Node.js 18 or newer. Start with:  node server.js
'use strict';
const http = require('node:http');
const fs = require('node:fs');
const path = require('node:path');
const crypto = require('node:crypto');
const { seed, COUPONS } = require('./data/seed');
const { invoicePdf, samplePdf } = require('./lib/pdf');
const { parseMultipart } = require('./lib/multipart');
const openapi = require('./lib/openapi');

const PORT = Number(process.env.PORT) || 3000;
const PUBLIC = path.join(__dirname, 'public');
const SLOW_MS = 2500;

// ---------------- in-memory data (reset on every start, or with POST /api/reset) ----------------
let db;
function resetData() {
  db = seed();
  db.sessions = new Map();   // token -> userId
  db.carts = new Map();      // userId -> Map(productId -> qty)
  db.avatars = new Map();    // userId -> { type, data }
  db.orders = [];
  db.nextOrderId = 1001;
}
resetData();

// ---------------- helpers ----------------
const send = (res, status, body, headers = {}) => {
  const isBuf = Buffer.isBuffer(body);
  const payload = isBuf ? body : typeof body === 'string' ? body : JSON.stringify(body, null, 2);
  res.writeHead(status, {
    'Content-Type': isBuf || typeof body === 'string' ? 'text/plain; charset=utf-8' : 'application/json; charset=utf-8',
    'Cache-Control': 'no-store',
    ...headers,
  });
  res.end(payload);
};
const err = (res, status, error, message, extra = {}) => send(res, status, { error, message, ...extra });
const publicUser = (u) => u && ({
  id: u.id, name: u.name, email: u.email, role: u.role, status: u.status, phone: u.phone,
  address: u.address, avatarUrl: db.avatars.has(u.id) ? `/avatars/${u.id}?v=${db.avatars.get(u.id).v}` : null, createdAt: u.createdAt,
});
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

function readBody(req, limit = 6 * 1024 * 1024) {
  return new Promise((resolve, reject) => {
    const chunks = []; let size = 0;
    req.on('data', (c) => { size += c.length; if (size > limit) { reject(Object.assign(new Error('too large'), { code: 413 })); req.destroy(); } else chunks.push(c); });
    req.on('end', () => resolve(Buffer.concat(chunks)));
    req.on('error', reject);
  });
}
async function readJson(req) {
  const buf = await readBody(req, 1024 * 1024);
  if (!buf.length) return {};
  try { return JSON.parse(buf.toString('utf8')); } catch { throw Object.assign(new Error('Body is not valid JSON'), { code: 400 }); }
}
function cookies(req) {
  const out = {};
  (req.headers.cookie || '').split(';').forEach((p) => { const i = p.indexOf('='); if (i > 0) out[p.slice(0, i).trim()] = decodeURIComponent(p.slice(i + 1).trim()); });
  return out;
}
function currentUser(req) {
  const auth = req.headers.authorization || '';
  const token = auth.startsWith('Bearer ') ? auth.slice(7).trim() : cookies(req).qms_session;
  if (!token || !db.sessions.has(token)) return null;
  return db.users.find((u) => u.id === db.sessions.get(token)) || null;
}
function requireUser(req, res) {
  const u = currentUser(req);
  if (!u) { err(res, 401, 'Unauthorized', 'Log in first. Send "Authorization: Bearer <token>" or use the session cookie.'); return null; }
  return u;
}
function requireAdmin(req, res) {
  const u = requireUser(req, res); if (!u) return null;
  if (u.role !== 'admin') { err(res, 403, 'Forbidden', 'Only an admin can do this.'); return null; }
  return u;
}
const toInt = (v, d) => { const n = parseInt(v, 10); return Number.isFinite(n) ? n : d; };

function validateProduct(b, partial) {
  const errors = {};
  const need = (k) => !partial || b[k] !== undefined;
  if (need('name') && (typeof b.name !== 'string' || b.name.trim().length < 3)) errors.name = 'Name must be at least 3 characters';
  if (need('price') && (!Number.isInteger(b.price) || b.price <= 0)) errors.price = 'Price must be a whole number above 0';
  if (need('category') && !db.categories.includes(b.category)) errors.category = `Category must be one of: ${db.categories.join(', ')}`;
  if (b.stock !== undefined && (!Number.isInteger(b.stock) || b.stock < 0)) errors.stock = 'Stock must be a whole number, 0 or more';
  return errors;
}

function cartView(user) {
  const cart = db.carts.get(user.id) || new Map();
  const items = [...cart.entries()].map(([pid, qty]) => {
    const p = db.products.find((x) => x.id === pid);
    return p && { productId: p.id, name: p.name, price: p.price, qty, image: p.image, lineTotal: p.price * qty, stock: p.stock };
  }).filter(Boolean);
  const subtotal = items.reduce((s, i) => s + i.lineTotal, 0);
  return { items, count: items.reduce((s, i) => s + i.qty, 0), subtotal };
}
function priceOrder(subtotal, couponCode) {
  let discount = 0, coupon = null;
  if (couponCode) {
    const c = COUPONS[String(couponCode).trim().toUpperCase()];
    if (!c) throw Object.assign(new Error('Coupon code is not valid'), { code: 400, field: 'coupon' });
    if (c.expired) throw Object.assign(new Error('This coupon has expired'), { code: 400, field: 'coupon' });
    if (subtotal < c.min) throw Object.assign(new Error(`This coupon needs a cart of Rs. ${c.min} or more`), { code: 400, field: 'coupon' });
    discount = c.percent ? Math.round(subtotal * c.percent / 100) : c.flat;
    coupon = String(couponCode).trim().toUpperCase();
  }
  const shipping = subtotal - discount >= 999 || subtotal === 0 ? 0 : 49;
  return { subtotal, discount, shipping, total: subtotal - discount + shipping, coupon };
}

// ---------------- API routes ----------------
const routes = [];
const route = (method, pattern, handler) => {
  const keys = []; const rx = new RegExp('^' + pattern.replace(/:(\w+)/g, (_, k) => { keys.push(k); return '([^/]+)'; }) + '/?$');
  routes.push({ method, rx, keys, handler });
};

route('GET', '/api/health', (req, res) => send(res, 200, { status: 'ok', uptimeSeconds: Math.round(process.uptime()) }));
route('POST', '/api/reset', (req, res) => { resetData(); send(res, 200, { message: 'All data was reset to the starting data' }); });
route('GET', '/api/openapi.json', (req, res) => send(res, 200, openapi));

// --- auth
route('POST', '/api/auth/login', async (req, res) => {
  const b = await readJson(req);
  const errors = {};
  if (!b.email) errors.email = 'Email is required';
  if (!b.password) errors.password = 'Password is required';
  if (Object.keys(errors).length) return err(res, 400, 'Bad Request', 'Email and password are required', { errors });
  const u = db.users.find((x) => x.email.toLowerCase() === String(b.email).toLowerCase().trim());
  if (!u || u.password !== b.password) return err(res, 401, 'Unauthorized', 'Email or password is incorrect');
  if (u.status === 'locked') return err(res, 403, 'Forbidden', 'This account is locked. Please contact support.');
  if (u.behavior === 'slow') await sleep(SLOW_MS);
  const token = crypto.randomBytes(24).toString('hex');
  db.sessions.set(token, u.id);
  send(res, 200, { token, user: publicUser(u) }, { 'Set-Cookie': `qms_session=${token}; Path=/; HttpOnly; SameSite=Lax` });
});
route('POST', '/api/auth/logout', (req, res) => {
  const auth = req.headers.authorization || '';
  const token = auth.startsWith('Bearer ') ? auth.slice(7).trim() : cookies(req).qms_session;
  if (token) db.sessions.delete(token);
  send(res, 200, { message: 'Logged out' }, { 'Set-Cookie': 'qms_session=; Path=/; HttpOnly; SameSite=Lax; Max-Age=0' });
});
route('GET', '/api/auth/session', (req, res, { user }) => send(res, 200, { loggedIn: !!user, user: publicUser(user) }));
route('GET', '/api/auth/me', (req, res) => { const u = requireUser(req, res); if (u) send(res, 200, publicUser(u)); });
route('POST', '/api/auth/register', async (req, res) => {
  const b = await readJson(req);
  const errors = {};
  if (!b.name || String(b.name).trim().length < 2) errors.name = 'Name must be at least 2 characters';
  if (!b.email || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(b.email)) errors.email = 'Enter a valid email address';
  else if (db.users.some((u) => u.email.toLowerCase() === b.email.toLowerCase())) errors.email = 'An account with this email already exists';
  if (!b.password || !/^(?=.*[A-Z])(?=.*[a-z])(?=.*\d).{8,}$/.test(b.password)) errors.password = 'Password needs 8+ characters with an uppercase letter, a lowercase letter and a number';
  if (b.phone && !/^\d{10}$/.test(b.phone)) errors.phone = 'Phone number must be 10 digits';
  if (Object.keys(errors).length) return err(res, 400, 'Bad Request', 'Please fix the highlighted fields', { errors });
  const u = { id: db.nextUserId++, name: b.name.trim(), email: b.email.trim(), password: b.password, role: 'customer', status: 'active', behavior: null,
    phone: b.phone || '', address: { line1: '', city: '', pincode: '' }, createdAt: new Date().toISOString() };
  db.users.push(u);
  send(res, 201, publicUser(u));
});

// --- products
route('GET', '/api/categories', (req, res) => send(res, 200, db.categories));
route('GET', '/api/products', (req, res, { query, user }) => {
  let list = db.products.slice();
  const q = (query.get('search') || '').trim().toLowerCase();
  if (q) list = list.filter((p) => p.name.toLowerCase().includes(q) || p.brand.toLowerCase().includes(q) || p.category.toLowerCase().includes(q));
  const cat = query.get('category'); if (cat) list = list.filter((p) => p.category.toLowerCase() === cat.toLowerCase());
  const min = toInt(query.get('minPrice'), null), max = toInt(query.get('maxPrice'), null);
  if (min !== null) list = list.filter((p) => p.price >= min);
  if (max !== null) list = list.filter((p) => p.price <= max);
  if (query.get('inStock') === 'true') list = list.filter((p) => p.stock > 0);
  const sort = query.get('sort') || 'featured';
  const sorters = {
    featured: (a, b) => a.id - b.id, 'price-asc': (a, b) => a.price - b.price, 'price-desc': (a, b) => b.price - a.price,
    'name-asc': (a, b) => a.name.localeCompare(b.name), 'name-desc': (a, b) => b.name.localeCompare(a.name), rating: (a, b) => b.rating - a.rating || a.id - b.id,
  };
  if (!sorters[sort]) return err(res, 400, 'Bad Request', `sort must be one of: ${Object.keys(sorters).join(', ')}`);
  // Glitch user: sorting by price is silently ignored (a bug to find).
  if (!(user && user.behavior === 'glitch' && sort.startsWith('price'))) list.sort(sorters[sort]);
  const limit = Math.min(Math.max(toInt(query.get('limit'), 9), 1), 50);
  const total = list.length; const pages = Math.max(1, Math.ceil(total / limit));
  const page = Math.min(Math.max(toInt(query.get('page'), 1), 1), pages);
  let items = list.slice((page - 1) * limit, page * limit);
  if (user && user.behavior === 'glitch') items = items.map((p) => ({ ...p, image: '/images/products/1.svg' }));
  send(res, 200, { items, page, limit, total, pages });
});
route('GET', '/api/products/:id', (req, res, { params }) => {
  const p = db.products.find((x) => x.id === toInt(params.id, -1));
  if (!p) return err(res, 404, 'Not Found', `No product with id ${params.id}`);
  send(res, 200, p);
});
route('POST', '/api/products', async (req, res) => {
  if (!requireAdmin(req, res)) return;
  const b = await readJson(req); const errors = validateProduct(b, false);
  if (Object.keys(errors).length) return err(res, 400, 'Bad Request', 'Please fix the highlighted fields', { errors });
  const id = db.nextProductId++;
  const p = { id, name: b.name.trim(), brand: b.brand || 'Generic', category: b.category, price: b.price, mrp: b.mrp && b.mrp >= b.price ? b.mrp : b.price,
    rating: 0, reviews: 0, stock: b.stock ?? 10, description: b.description || '', specs: b.specs || {}, image: `/images/products/${b.category.toLowerCase()}.svg`, createdAt: new Date().toISOString() };
  db.products.push(p); send(res, 201, p);
});
for (const m of ['PUT', 'PATCH']) {
  route(m, '/api/products/:id', async (req, res, { params }) => {
    if (!requireAdmin(req, res)) return;
    const p = db.products.find((x) => x.id === toInt(params.id, -1));
    if (!p) return err(res, 404, 'Not Found', `No product with id ${params.id}`);
    const b = await readJson(req); const errors = validateProduct(b, m === 'PATCH');
    if (Object.keys(errors).length) return err(res, 400, 'Bad Request', 'Please fix the highlighted fields', { errors });
    for (const k of ['name', 'brand', 'category', 'price', 'mrp', 'stock', 'description', 'specs']) if (b[k] !== undefined) p[k] = typeof b[k] === 'string' ? b[k].trim() : b[k];
    send(res, 200, p);
  });
}
route('DELETE', '/api/products/:id', (req, res, { params }) => {
  if (!requireAdmin(req, res)) return;
  const i = db.products.findIndex((x) => x.id === toInt(params.id, -1));
  if (i < 0) return err(res, 404, 'Not Found', `No product with id ${params.id}`);
  db.products.splice(i, 1); for (const c of db.carts.values()) c.delete(toInt(params.id, -1));
  res.writeHead(204); res.end();
});

// --- cart
route('GET', '/api/cart', (req, res) => { const u = requireUser(req, res); if (u) send(res, 200, cartView(u)); });
route('POST', '/api/cart/items', async (req, res) => {
  const u = requireUser(req, res); if (!u) return;
  const b = await readJson(req); const qty = b.qty === undefined ? 1 : b.qty;
  const p = db.products.find((x) => x.id === b.productId);
  if (!p) return err(res, 404, 'Not Found', `No product with id ${b.productId}`);
  if (!Number.isInteger(qty) || qty < 1) return err(res, 400, 'Bad Request', 'qty must be a whole number, 1 or more');
  if (p.stock === 0) return err(res, 409, 'Conflict', `${p.name} is out of stock`);
  const cart = db.carts.get(u.id) || new Map(); db.carts.set(u.id, cart);
  const next = (cart.get(p.id) || 0) + qty;
  if (next > Math.min(10, p.stock)) return err(res, 409, 'Conflict', `You can add at most ${Math.min(10, p.stock)} of this item`);
  cart.set(p.id, next); send(res, 201, cartView(u));
});
route('PATCH', '/api/cart/items/:productId', async (req, res, { params }) => {
  const u = requireUser(req, res); if (!u) return;
  const cart = db.carts.get(u.id) || new Map(); const pid = toInt(params.productId, -1);
  if (!cart.has(pid)) return err(res, 404, 'Not Found', 'This product is not in your cart');
  const b = await readJson(req); const p = db.products.find((x) => x.id === pid);
  if (!Number.isInteger(b.qty) || b.qty < 0) return err(res, 400, 'Bad Request', 'qty must be a whole number, 0 or more');
  if (b.qty > Math.min(10, p.stock)) return err(res, 409, 'Conflict', `You can add at most ${Math.min(10, p.stock)} of this item`);
  if (b.qty === 0) cart.delete(pid); else cart.set(pid, b.qty);
  send(res, 200, cartView(u));
});
route('DELETE', '/api/cart/items/:productId', (req, res, { params }) => {
  const u = requireUser(req, res); if (!u) return;
  const cart = db.carts.get(u.id) || new Map(); const pid = toInt(params.productId, -1);
  if (!cart.has(pid)) return err(res, 404, 'Not Found', 'This product is not in your cart');
  cart.delete(pid); send(res, 200, cartView(u));
});
route('DELETE', '/api/cart', (req, res) => { const u = requireUser(req, res); if (!u) return; db.carts.delete(u.id); send(res, 200, cartView(u)); });
route('POST', '/api/cart/coupon', async (req, res) => {
  const u = requireUser(req, res); if (!u) return;
  const b = await readJson(req); const view = cartView(u);
  try { send(res, 200, priceOrder(view.subtotal, b.code)); } catch (e) { err(res, e.code || 400, 'Bad Request', e.message); }
});

// --- orders
route('POST', '/api/orders', async (req, res) => {
  const u = requireUser(req, res); if (!u) return;
  const b = await readJson(req); const view = cartView(u);
  if (!view.items.length) return err(res, 400, 'Bad Request', 'Your cart is empty');
  const a = b.address || {}; const errors = {};
  if (!a.fullName || a.fullName.trim().length < 2) errors.fullName = 'Full name is required';
  if (!a.line1 || a.line1.trim().length < 5) errors.line1 = 'Address must be at least 5 characters';
  if (!a.city || a.city.trim().length < 2) errors.city = 'City is required';
  if (!/^\d{6}$/.test(a.pincode || '')) errors.pincode = 'PIN code must be 6 digits';
  if (!/^\d{10}$/.test(a.phone || '')) errors.phone = 'Phone number must be 10 digits';
  if (!['cod', 'upi', 'card'].includes(b.payment)) errors.payment = 'Choose a payment method: cod, upi or card';
  if (Object.keys(errors).length) return err(res, 400, 'Bad Request', 'Please fix the highlighted fields', { errors });
  let price; try { price = priceOrder(view.subtotal, b.coupon); } catch (e) { return err(res, 400, 'Bad Request', e.message, { errors: { coupon: e.message } }); }
  for (const i of view.items) { const p = db.products.find((x) => x.id === i.productId); if (p.stock < i.qty) return err(res, 409, 'Conflict', `Only ${p.stock} left of ${p.name}`); }
  for (const i of view.items) db.products.find((x) => x.id === i.productId).stock -= i.qty;
  const order = { id: db.nextOrderId++, userId: u.id, items: view.items.map(({ productId, name, price: pr, qty, lineTotal }) => ({ productId, name, price: pr, qty, lineTotal })),
    ...price, address: { fullName: a.fullName.trim(), line1: a.line1.trim(), city: a.city.trim(), pincode: a.pincode, phone: a.phone },
    payment: b.payment, status: 'Placed', createdAt: new Date().toISOString() };
  db.orders.push(order); db.carts.delete(u.id);
  send(res, 201, order);
});
route('GET', '/api/orders', (req, res) => {
  const u = requireUser(req, res); if (!u) return;
  send(res, 200, db.orders.filter((o) => u.role === 'admin' || o.userId === u.id).slice().reverse());
});
const findOrder = (req, res, params) => {
  const u = requireUser(req, res); if (!u) return null;
  const o = db.orders.find((x) => x.id === toInt(params.id, -1));
  if (!o || (u.role !== 'admin' && o.userId !== u.id)) { err(res, 404, 'Not Found', `No order with id ${params.id}`); return null; }
  return o;
};
route('GET', '/api/orders/:id', (req, res, { params }) => { const o = findOrder(req, res, params); if (o) send(res, 200, o); });
route('GET', '/api/orders/:id/invoice', (req, res, { params }) => {
  const o = findOrder(req, res, params); if (!o) return;
  send(res, 200, invoicePdf(o), { 'Content-Type': 'application/pdf', 'Content-Disposition': `attachment; filename="invoice-${o.id}.pdf"` });
});
route('PATCH', '/api/orders/:id/cancel', (req, res, { params }) => {
  const o = findOrder(req, res, params); if (!o) return;
  if (o.status !== 'Placed') return err(res, 409, 'Conflict', `An order that is ${o.status} cannot be cancelled`);
  o.status = 'Cancelled'; for (const i of o.items) { const p = db.products.find((x) => x.id === i.productId); if (p) p.stock += i.qty; }
  send(res, 200, o);
});

// --- users (admin)
route('GET', '/api/users', (req, res, { query }) => {
  if (!requireAdmin(req, res)) return;
  let list = db.users.map(publicUser);
  const q = (query.get('search') || '').trim().toLowerCase();
  if (q) list = list.filter((u) => u.name.toLowerCase().includes(q) || u.email.toLowerCase().includes(q));
  const role = query.get('role'); if (role) list = list.filter((u) => u.role === role);
  const sortKey = query.get('sort') || 'id'; const dir = query.get('order') === 'desc' ? -1 : 1;
  if (!['id', 'name', 'email', 'role', 'status', 'createdAt'].includes(sortKey)) return err(res, 400, 'Bad Request', 'sort must be one of: id, name, email, role, status, createdAt');
  list.sort((a, b) => (a[sortKey] > b[sortKey] ? 1 : a[sortKey] < b[sortKey] ? -1 : 0) * dir);
  const limit = Math.min(Math.max(toInt(query.get('limit'), 10), 1), 50); const total = list.length; const pages = Math.max(1, Math.ceil(total / limit));
  const page = Math.min(Math.max(toInt(query.get('page'), 1), 1), pages);
  send(res, 200, { items: list.slice((page - 1) * limit, page * limit), page, limit, total, pages });
});
route('GET', '/api/users/:id', (req, res, { params }) => {
  if (!requireAdmin(req, res)) return;
  const u = db.users.find((x) => x.id === toInt(params.id, -1));
  if (!u) return err(res, 404, 'Not Found', `No user with id ${params.id}`); send(res, 200, publicUser(u));
});
route('PATCH', '/api/users/:id', async (req, res, { params }) => {
  const admin = requireAdmin(req, res); if (!admin) return;
  const u = db.users.find((x) => x.id === toInt(params.id, -1));
  if (!u) return err(res, 404, 'Not Found', `No user with id ${params.id}`);
  const b = await readJson(req);
  if (b.role !== undefined && !['customer', 'admin'].includes(b.role)) return err(res, 400, 'Bad Request', 'role must be customer or admin');
  if (b.status !== undefined && !['active', 'locked'].includes(b.status)) return err(res, 400, 'Bad Request', 'status must be active or locked');
  if (b.role !== undefined) u.role = b.role; if (b.status !== undefined) u.status = b.status; if (b.name) u.name = String(b.name).trim();
  send(res, 200, publicUser(u));
});
route('DELETE', '/api/users/:id', (req, res, { params }) => {
  const admin = requireAdmin(req, res); if (!admin) return;
  const id = toInt(params.id, -1);
  if (id === admin.id) return err(res, 409, 'Conflict', 'You cannot delete your own account');
  const i = db.users.findIndex((x) => x.id === id); if (i < 0) return err(res, 404, 'Not Found', `No user with id ${params.id}`);
  db.users.splice(i, 1); for (const [t, uid] of db.sessions) if (uid === id) db.sessions.delete(t);
  res.writeHead(204); res.end();
});

// --- profile
route('GET', '/api/profile', (req, res) => { const u = requireUser(req, res); if (u) send(res, 200, publicUser(u)); });
route('PATCH', '/api/profile', async (req, res) => {
  const u = requireUser(req, res); if (!u) return;
  const b = await readJson(req); const errors = {};
  if (b.name !== undefined && String(b.name).trim().length < 2) errors.name = 'Name must be at least 2 characters';
  if (b.phone !== undefined && b.phone !== '' && !/^\d{10}$/.test(b.phone)) errors.phone = 'Phone number must be 10 digits';
  if (b.address && b.address.pincode && !/^\d{6}$/.test(b.address.pincode)) errors.pincode = 'PIN code must be 6 digits';
  if (Object.keys(errors).length) return err(res, 400, 'Bad Request', 'Please fix the highlighted fields', { errors });
  if (b.name !== undefined) u.name = String(b.name).trim(); if (b.phone !== undefined) u.phone = b.phone;
  if (b.address) u.address = { ...u.address, ...b.address };
  send(res, 200, publicUser(u));
});
route('POST', '/api/profile/avatar', async (req, res) => {
  const u = requireUser(req, res); if (!u) return;
  const parts = parseMultipart(await readBody(req), req.headers['content-type']);
  const f = parts.find((p) => p.filename);
  if (!f) return err(res, 400, 'Bad Request', 'Send the picture as multipart form data in a field named "avatar"');
  if (!['image/png', 'image/jpeg'].includes(f.type)) return err(res, 415, 'Unsupported Media Type', 'Only PNG or JPG pictures are allowed');
  if (f.data.length > 2 * 1024 * 1024) return err(res, 413, 'Payload Too Large', 'The picture must be 2 MB or smaller');
  const prev = db.avatars.get(u.id); db.avatars.set(u.id, { type: f.type, data: f.data, v: (prev ? prev.v : 0) + 1 });
  send(res, 200, publicUser(u));
});

// --- practice helpers
route('POST', '/api/upload', async (req, res) => {
  const parts = parseMultipart(await readBody(req), req.headers['content-type']);
  const files = parts.filter((p) => p.filename);
  if (!files.length) return err(res, 400, 'Bad Request', 'No file was sent. Use multipart form data.');
  send(res, 200, { uploaded: files.map((f) => ({ field: f.name, name: f.filename, type: f.type, size: f.data.length })) });
});
route('GET', '/api/test/status/:code', (req, res, { params }) => {
  const code = toInt(params.code, 0);
  if (code < 200 || code > 599) return err(res, 400, 'Bad Request', 'code must be between 200 and 599');
  if (code === 204) { res.writeHead(204); return res.end(); }
  send(res, code, { status: code, message: http.STATUS_CODES[code] || 'Custom status' });
});
route('GET', '/api/test/slow', async (req, res, { query }) => {
  const ms = Math.min(Math.max(toInt(query.get('ms'), 3000), 0), 15000); await sleep(ms); send(res, 200, { message: `Answered after ${ms} ms`, ms });
});
route('GET', '/api/test/flaky', (req, res) => (Math.random() < 0.5 ? send(res, 200, { message: 'Lucky this time' }) : err(res, 500, 'Internal Server Error', 'Failed at random (this endpoint fails about half the time)')));
route('GET', '/api/test/echo', (req, res, { query }) => send(res, 200, { method: req.method, query: Object.fromEntries(query), headers: req.headers }));
route('POST', '/api/test/echo', async (req, res, { query }) => send(res, 200, { method: req.method, query: Object.fromEntries(query), body: await readJson(req), headers: req.headers }));
route('GET', '/api/test/random-delay', async (req, res) => { const ms = Math.floor(Math.random() * 4000); await sleep(ms); send(res, 200, { message: 'Loaded', ms }); });

// ---------------- static files and pages ----------------
const MIME = { '.html': 'text/html; charset=utf-8', '.js': 'text/javascript; charset=utf-8', '.css': 'text/css; charset=utf-8', '.svg': 'image/svg+xml',
  '.png': 'image/png', '.jpg': 'image/jpeg', '.json': 'application/json', '.txt': 'text/plain; charset=utf-8', '.csv': 'text/csv; charset=utf-8', '.ico': 'image/x-icon', '.pdf': 'application/pdf' };
const PAGES = [
  [/^\/$/, 'index.html'], [/^\/products\/?$/, 'products.html'], [/^\/products\/\d+\/?$/, 'product.html'], [/^\/login\/?$/, 'login.html'],
  [/^\/register\/?$/, 'register.html'], [/^\/cart\/?$/, 'cart.html'], [/^\/checkout\/?$/, 'checkout.html'], [/^\/orders\/?$/, 'orders.html'],
  [/^\/orders\/\d+\/?$/, 'order.html'], [/^\/profile\/?$/, 'profile.html'], [/^\/admin\/?$/, 'admin.html'], [/^\/admin\/products\/?$/, 'admin-products.html'],
  [/^\/admin\/users\/?$/, 'admin-users.html'], [/^\/api-docs\/?$/, 'api-docs.html'], [/^\/playground\/?$/, 'playground/index.html'],
];
function serveFile(res, file, status = 200) {
  fs.readFile(file, (e, data) => {
    if (e) return serveFile(res, path.join(PUBLIC, '404.html'), 404);
    res.writeHead(status, { 'Content-Type': MIME[path.extname(file)] || 'application/octet-stream' }); res.end(data);
  });
}

const server = http.createServer(async (req, res) => {
  const url = new URL(req.url, `http://${req.headers.host || 'localhost'}`);
  const p = decodeURIComponent(url.pathname);
  try {
    if (p.startsWith('/api/')) {
      const user = currentUser(req);
      if (user && user.behavior === 'slow' && p !== '/api/auth/login') await sleep(SLOW_MS);
      for (const r of routes) {
        if (r.method !== req.method) continue;
        const m = r.rx.exec(p); if (!m) continue;
        const params = Object.fromEntries(r.keys.map((k, i) => [k, m[i + 1]]));
        return await r.handler(req, res, { params, query: url.searchParams, user });
      }
      const known = routes.some((r) => r.rx.test(p));
      return known ? err(res, 405, 'Method Not Allowed', `${req.method} is not supported on ${p}`) : err(res, 404, 'Not Found', `No API endpoint at ${p}`);
    }
    if (p.startsWith('/avatars/')) {
      const a = db.avatars.get(toInt(p.split('/')[2], -1));
      if (!a) return err(res, 404, 'Not Found', 'No picture'); res.writeHead(200, { 'Content-Type': a.type, 'Cache-Control': 'no-store' }); return res.end(a.data);
    }
    if (p === '/downloads/delayed-report.csv') { await sleep(2000); return send(res, 200, 'id,name,price\n1,Nova X1 Phone,24999\n2,Orbit Pro 14 Laptop,72999\n', { 'Content-Type': 'text/csv; charset=utf-8', 'Content-Disposition': 'attachment; filename="delayed-report.csv"' }); }
    if (p === '/downloads/sample.pdf') return send(res, 200, samplePdf(), { 'Content-Type': 'application/pdf', 'Content-Disposition': 'attachment; filename="sample.pdf"' });
    if (p.startsWith('/downloads/')) {
      const f = path.join(PUBLIC, 'downloads', path.basename(p));
      if (!fs.existsSync(f)) return err(res, 404, 'Not Found', 'No such file');
      res.writeHead(200, { 'Content-Type': MIME[path.extname(f)] || 'application/octet-stream', 'Content-Disposition': `attachment; filename="${path.basename(f)}"` });
      return fs.createReadStream(f).pipe(res);
    }
    for (const [rx, file] of PAGES) if (rx.test(p)) return serveFile(res, path.join(PUBLIC, file));
    const m = /^\/playground\/([a-z0-9-]+)\/?$/.exec(p);
    if (m) return serveFile(res, path.join(PUBLIC, 'playground', m[1] + '.html'));
    const file = path.normalize(path.join(PUBLIC, p));
    if (!file.startsWith(PUBLIC)) return err(res, 400, 'Bad Request', 'Bad path');
    return serveFile(res, file);
  } catch (e) {
    if (e.code && Number.isInteger(e.code)) return err(res, e.code, e.code === 413 ? 'Payload Too Large' : 'Bad Request', e.message);
    console.error(e); return err(res, 500, 'Internal Server Error', 'Something went wrong on the server');
  }
});

if (require.main === module) {
  server.on('error', (e) => {
    if (e.code === 'EADDRINUSE') {
      console.error(`
  Port ${PORT} is already in use.
  The shop may already be running in another terminal.
  Use that one, stop it with Ctrl+C, or start the shop on another port.`);
      process.exit(1);
    }
    throw e;
  });
  server.listen(PORT, () => {
    console.log(`
  QAMadeEasy Shop is running:  http://localhost:${PORT}

  Practice playground:  http://localhost:${PORT}/playground
  API docs:             http://localhost:${PORT}/api-docs

  Test users (email / password):
    customer@qamadeeasy.shop   Customer@123   customer
    customer2@qamadeeasy.shop  Customer@123   customer
    admin@qamadeeasy.shop      Admin@123      admin
    locked@qamadeeasy.shop     Locked@123     locked account
    slow@qamadeeasy.shop       Slow@123       every request is slow
    glitch@qamadeeasy.shop     Glitch@123     has hidden bugs to find

  Press Ctrl+C to stop.`);
  });
}
module.exports = { server, resetData };
