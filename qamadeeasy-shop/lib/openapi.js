// API description (OpenAPI 3.0). The /api-docs page is built from this.
'use strict';
const A = 'bearer'; // needs login
const ADMIN = 'admin';
// [method, path, tag, summary, auth, body example, success status, notes]
const E = [
  ['get', '/api/health', 'Utility', 'Check that the server is running', null, null, 200],
  ['post', '/api/reset', 'Utility', 'Reset all data to the starting data', null, null, 200, 'Use it before a test run so every run starts clean.'],
  ['post', '/api/auth/login', 'Auth', 'Log in and get a token', null, { email: 'customer@qamadeeasy.shop', password: 'Customer@123' }, 200, 'Returns { token, user } and also sets the qms_session cookie. Wrong password: 401. Locked account: 403.'],
  ['post', '/api/auth/logout', 'Auth', 'Log out (ends the token or the session cookie)', A, null, 200],
  ['get', '/api/auth/session', 'Auth', 'Check if anyone is logged in (never 401)', null, null, 200, 'Returns { loggedIn, user }. user is null when nobody is logged in.'],
  ['get', '/api/auth/me', 'Auth', 'Get the user who is logged in', A, null, 200],
  ['post', '/api/auth/register', 'Auth', 'Create a new customer account', null, { name: 'Test User', email: 'test.user@example.com', password: 'Test@1234', phone: '9876543210' }, 201, 'Password needs 8+ characters with an uppercase letter, a lowercase letter and a number. Duplicate email: 400.'],
  ['get', '/api/categories', 'Products', 'List product categories', null, null, 200],
  ['get', '/api/products', 'Products', 'List products (search, filter, sort, pages)', null, null, 200, 'Query: search, category, minPrice, maxPrice, inStock=true, sort (featured, price-asc, price-desc, name-asc, name-desc, rating), page, limit (1 to 50, default 9).'],
  ['get', '/api/products/{id}', 'Products', 'Get one product', null, null, 200, 'Unknown id: 404.'],
  ['post', '/api/products', 'Products', 'Add a product (admin)', ADMIN, { name: 'Test Phone', brand: 'Nova', category: 'Phones', price: 9999, stock: 5 }, 201, 'Customer token: 403. Missing or wrong fields: 400 with an errors object.'],
  ['put', '/api/products/{id}', 'Products', 'Replace a product (admin)', ADMIN, { name: 'Test Phone 2', category: 'Phones', price: 10999 }, 200],
  ['patch', '/api/products/{id}', 'Products', 'Change some fields of a product (admin)', ADMIN, { price: 8999 }, 200],
  ['delete', '/api/products/{id}', 'Products', 'Delete a product (admin)', ADMIN, null, 204],
  ['get', '/api/cart', 'Cart', 'Get my cart', A, null, 200],
  ['post', '/api/cart/items', 'Cart', 'Add a product to my cart', A, { productId: 1, qty: 2 }, 201, 'Out of stock or more than 10: 409.'],
  ['patch', '/api/cart/items/{productId}', 'Cart', 'Change the quantity (0 removes it)', A, { qty: 3 }, 200],
  ['delete', '/api/cart/items/{productId}', 'Cart', 'Remove one product from my cart', A, null, 200],
  ['delete', '/api/cart', 'Cart', 'Empty my cart', A, null, 200],
  ['post', '/api/cart/coupon', 'Cart', 'Check a coupon against my cart', A, { code: 'QA10' }, 200, 'Coupons: QA10 (10% off), WELCOME100 (Rs. 100 off on Rs. 999+), FLAT500 (Rs. 500 off on Rs. 4999+), EXPIRED20 (always fails).'],
  ['post', '/api/orders', 'Orders', 'Place an order from my cart', A, { address: { fullName: 'Asha Rao', line1: 'Lake View Street 4', city: 'Mysuru', pincode: '570001', phone: '9000000002' }, payment: 'cod', coupon: 'QA10' }, 201, 'payment: cod, upi or card. Empty cart or bad fields: 400.'],
  ['get', '/api/orders', 'Orders', 'List my orders (admin sees all)', A, null, 200],
  ['get', '/api/orders/{id}', 'Orders', 'Get one order', A, null, 200, "Someone else's order: 404."],
  ['get', '/api/orders/{id}/invoice', 'Orders', 'Download the invoice PDF', A, null, 200],
  ['patch', '/api/orders/{id}/cancel', 'Orders', 'Cancel an order', A, null, 200, 'Already cancelled: 409.'],
  ['get', '/api/users', 'Users', 'List users (admin)', ADMIN, null, 200, 'Query: search, role, sort (id, name, email, role, status, createdAt), order (asc, desc), page, limit.'],
  ['get', '/api/users/{id}', 'Users', 'Get one user (admin)', ADMIN, null, 200],
  ['patch', '/api/users/{id}', 'Users', 'Change role, status or name (admin)', ADMIN, { status: 'locked' }, 200],
  ['delete', '/api/users/{id}', 'Users', 'Delete a user (admin)', ADMIN, null, 204],
  ['get', '/api/profile', 'Profile', 'Get my profile', A, null, 200],
  ['patch', '/api/profile', 'Profile', 'Update my profile', A, { name: 'Asha R', phone: '9000000099', address: { city: 'Mysuru' } }, 200],
  ['post', '/api/profile/avatar', 'Profile', 'Upload my profile picture (multipart, field "avatar")', A, null, 200, 'PNG or JPG only (else 415), 2 MB at most (else 413).'],
  ['post', '/api/upload', 'Practice', 'Upload any files (multipart)', null, null, 200, 'Returns the name, type and size of each file.'],
  ['get', '/api/test/status/{code}', 'Practice', 'Answer with any status code, for example 500', null, null, 200],
  ['get', '/api/test/slow', 'Practice', 'Answer after a delay (query ms, up to 15000)', null, null, 200],
  ['get', '/api/test/flaky', 'Practice', 'Fails with 500 about half the time', null, null, 200],
  ['get', '/api/test/random-delay', 'Practice', 'Answers after a random 0 to 4 second delay', null, null, 200],
  ['get', '/api/test/echo', 'Practice', 'Sends back your query and headers', null, null, 200],
  ['post', '/api/test/echo', 'Practice', 'Sends back your JSON body, query and headers', null, { hello: 'world' }, 200],
];

const paths = {};
for (const [method, p, tag, summary, auth, body, status, notes] of E) {
  const op = { tags: [tag], summary, responses: { [status]: { description: 'Success' } } };
  if (notes) op.description = notes;
  if (auth) { op.security = [{ bearerAuth: [] }]; op['x-access'] = auth === 'admin' ? 'admin' : 'logged-in user'; op.responses[401] = { description: 'Not logged in' }; }
  if (auth === 'admin') op.responses[403] = { description: 'Logged in, but not an admin' };
  const params = [...p.matchAll(/\{(\w+)\}/g)].map((m) => ({ name: m[1], in: 'path', required: true, schema: { type: 'integer' } }));
  if (params.length) op.parameters = params;
  if (body) op.requestBody = { required: true, content: { 'application/json': { example: body } } };
  (paths[p] = paths[p] || {})[method] = op;
}

module.exports = {
  openapi: '3.0.3',
  info: { title: 'QAMadeEasy Shop API', version: '1.0.0', description: 'Practice REST API for the QAMadeEasy Shop. Errors always look like { "error", "message" } and, for form errors, an "errors" object per field.' },
  servers: [{ url: '/' }],
  components: { securitySchemes: { bearerAuth: { type: 'http', scheme: 'bearer' } } },
  paths,
};
