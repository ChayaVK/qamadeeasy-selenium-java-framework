// Starting data for QAMadeEasy Shop. Every restart (or POST /api/reset) brings the shop back to exactly this.
'use strict';

const CATEGORIES = ['Phones', 'Laptops', 'Audio', 'Wearables', 'Accessories'];

// [name, brand, category, price, mrp, rating, reviews, stock, description, specs]
const PRODUCTS = [
  ['Nova X1 Phone', 'Nova', 'Phones', 24999, 29999, 4.4, 1284, 25, 'A 6.5-inch phone with a bright display, a 50 MP camera and a battery that lasts all day.', { Display: '6.5 inch', Storage: '128 GB', Camera: '50 MP', Battery: '5000 mAh' }],
  ['Nova X1 Pro Phone', 'Nova', 'Phones', 34999, 39999, 4.6, 864, 12, 'The Pro model with a faster chip, 256 GB storage and a 3x zoom camera.', { Display: '6.7 inch', Storage: '256 GB', Camera: '50 MP + 3x zoom', Battery: '5000 mAh' }],
  ['Zen Lite Phone', 'Zen', 'Phones', 11999, 13999, 4.0, 2210, 40, 'A light, simple phone for everyday calls, chats and photos.', { Display: '6.1 inch', Storage: '64 GB', Camera: '13 MP', Battery: '4500 mAh' }],
  ['Pulse Fold Phone', 'Pulse', 'Phones', 89999, 99999, 4.3, 211, 5, 'A folding phone that opens into a small tablet.', { Display: '7.6 inch (open)', Storage: '512 GB', Camera: '50 MP', Battery: '4400 mAh' }],
  ['Aero 5G Phone', 'Aero', 'Phones', 17999, 19999, 4.1, 1530, 0, 'A 5G phone with a 120 Hz screen. Currently out of stock.', { Display: '6.6 inch', Storage: '128 GB', Camera: '64 MP', Battery: '5000 mAh' }],
  ['Kite Mini Phone', 'Kite', 'Phones', 9499, 10999, 3.8, 940, 30, 'A compact phone that fits in one hand.', { Display: '5.8 inch', Storage: '64 GB', Camera: '12 MP', Battery: '3800 mAh' }],
  ['Orbit Pro 14 Laptop', 'Orbit', 'Laptops', 72999, 84999, 4.5, 642, 10, 'A 14-inch laptop for developers, with 16 GB memory and a fast SSD.', { Screen: '14 inch', Memory: '16 GB', Storage: '512 GB SSD', Weight: '1.4 kg' }],
  ['Orbit Air 13 Laptop', 'Orbit', 'Laptops', 54999, 59999, 4.3, 980, 15, 'A thin and light laptop for travel and study.', { Screen: '13.3 inch', Memory: '8 GB', Storage: '256 GB SSD', Weight: '1.1 kg' }],
  ['Lumo Studio 16 Laptop', 'Lumo', 'Laptops', 124999, 139999, 4.7, 188, 4, 'A powerful 16-inch laptop for design and video work.', { Screen: '16 inch', Memory: '32 GB', Storage: '1 TB SSD', Weight: '2.0 kg' }],
  ['Zen Book 15 Laptop', 'Zen', 'Laptops', 41999, 46999, 4.0, 1322, 20, 'A 15-inch everyday laptop with a full keyboard and number pad.', { Screen: '15.6 inch', Memory: '8 GB', Storage: '512 GB SSD', Weight: '1.7 kg' }],
  ['Kite Chromebook 11', 'Kite', 'Laptops', 21999, 24999, 3.9, 455, 18, 'A simple, low-cost laptop for school and browsing.', { Screen: '11.6 inch', Memory: '4 GB', Storage: '64 GB', Weight: '1.2 kg' }],
  ['Pulse Buds Pro', 'Pulse', 'Audio', 6999, 8999, 4.4, 3120, 60, 'Wireless earbuds with noise cancelling and a pocket-size charging case.', { Battery: '30 hours with case', 'Noise cancelling': 'Yes', 'Water resistance': 'IPX4' }],
  ['Pulse Buds Lite', 'Pulse', 'Audio', 2499, 2999, 4.0, 5400, 80, 'Everyday wireless earbuds with clear sound.', { Battery: '20 hours with case', 'Noise cancelling': 'No', 'Water resistance': 'IPX4' }],
  ['Aero Over-Ear Headphones', 'Aero', 'Audio', 9999, 12999, 4.5, 1210, 22, 'Comfortable over-ear headphones with deep bass and long battery life.', { Battery: '40 hours', 'Noise cancelling': 'Yes', Weight: '250 g' }],
  ['Lumo Soundbar 2.1', 'Lumo', 'Audio', 14999, 17999, 4.2, 402, 9, 'A soundbar with a wireless subwoofer for movies and music.', { Power: '160 W', Channels: '2.1', Connection: 'HDMI, Bluetooth' }],
  ['Zen Mini Speaker', 'Zen', 'Audio', 1999, 2499, 4.1, 2890, 45, 'A small Bluetooth speaker you can take anywhere.', { Battery: '12 hours', 'Water resistance': 'IPX7', Weight: '300 g' }],
  ['Kite Party Speaker', 'Kite', 'Audio', 7999, 9999, 3.9, 610, 14, 'A loud speaker with lights for parties.', { Battery: '15 hours', Power: '40 W', Weight: '1.8 kg' }],
  ['Nova Watch 3', 'Nova', 'Wearables', 12999, 15999, 4.3, 1530, 25, 'A smartwatch with heart-rate, sleep and step tracking.', { Display: '1.4 inch AMOLED', Battery: '7 days', 'Water resistance': '5 ATM' }],
  ['Nova Watch 3 Sport', 'Nova', 'Wearables', 14999, 16999, 4.4, 720, 16, 'The sport model with built-in GPS for runs and rides.', { Display: '1.4 inch AMOLED', Battery: '6 days', GPS: 'Yes' }],
  ['Pulse Fit Band', 'Pulse', 'Wearables', 2999, 3499, 3.9, 4100, 70, 'A slim fitness band that counts steps and tracks sleep.', { Display: '1.1 inch', Battery: '14 days', 'Water resistance': '5 ATM' }],
  ['Aero Ring Tracker', 'Aero', 'Wearables', 19999, 21999, 4.1, 132, 7, 'A smart ring that tracks sleep and heart rate.', { Battery: '6 days', Sizes: '6 to 13', 'Water resistance': '10 ATM' }],
  ['Lumo Kids Watch', 'Lumo', 'Wearables', 4999, 5999, 4.0, 365, 30, 'A sturdy watch for kids with calling and location sharing.', { Display: '1.3 inch', Battery: '3 days', Calling: 'Yes' }],
  ['Zen 65W Fast Charger', 'Zen', 'Accessories', 1999, 2499, 4.5, 3800, 100, 'A small charger that powers a phone and a laptop together.', { Power: '65 W', Ports: '2 x USB-C, 1 x USB-A' }],
  ['Kite USB-C Cable 2m', 'Kite', 'Accessories', 499, 699, 4.2, 9100, 200, 'A strong braided USB-C to USB-C cable, 2 meters long.', { Length: '2 m', Power: '100 W' }],
  ['Orbit Laptop Sleeve 14', 'Orbit', 'Accessories', 1299, 1599, 4.3, 1440, 50, 'A padded sleeve for 13 and 14 inch laptops.', { Fits: '13 to 14 inch', Material: 'Neoprene' }],
  ['Nova Power Bank 20000', 'Nova', 'Accessories', 2999, 3499, 4.4, 5200, 3, 'A 20000 mAh power bank that charges a phone about four times. Only a few left.', { Capacity: '20000 mAh', Ports: '2 x USB-C, 1 x USB-A' }],
  ['Aero Wireless Mouse', 'Aero', 'Accessories', 1499, 1799, 4.2, 2700, 60, 'A quiet wireless mouse with a long battery life.', { Connection: 'Bluetooth + USB receiver', Battery: '12 months' }],
  ['Lumo Mechanical Keyboard', 'Lumo', 'Accessories', 4999, 5999, 4.6, 980, 21, 'A mechanical keyboard with soft lighting and quiet switches.', { Layout: 'Full size', Connection: 'USB-C + Bluetooth' }],
  ['Pulse Phone Case', 'Pulse', 'Accessories', 799, 999, 4.0, 3300, 150, 'A clear, shock-proof case for the Nova X1 phones.', { Fits: 'Nova X1, Nova X1 Pro', Material: 'TPU' }],
  ['Zen Webcam HD', 'Zen', 'Accessories', 3499, 3999, 4.1, 870, 0, 'A full HD webcam with a built-in microphone. Currently out of stock.', { Resolution: '1080p', Microphone: 'Yes' }],
];

const SEED_USERS = [
  ['Admin User', 'admin@qamadeeasy.shop', 'Admin@123', 'admin', 'active', null, '9000000001', 'MG Road 12', 'Bengaluru', '560001'],
  ['Asha Rao', 'customer@qamadeeasy.shop', 'Customer@123', 'customer', 'active', null, '9000000002', 'Lake View Street 4', 'Mysuru', '570001'],
  ['Ravi Kumar', 'customer2@qamadeeasy.shop', 'Customer@123', 'customer', 'active', null, '9000000003', 'Park Lane 7', 'Hyderabad', '500001'],
  ['Locked User', 'locked@qamadeeasy.shop', 'Locked@123', 'customer', 'locked', null, '9000000004', '', '', ''],
  ['Slow User', 'slow@qamadeeasy.shop', 'Slow@123', 'customer', 'active', 'slow', '9000000005', 'Hill Road 9', 'Pune', '411001'],
  ['Glitch User', 'glitch@qamadeeasy.shop', 'Glitch@123', 'customer', 'active', 'glitch', '9000000006', 'River Side 3', 'Chennai', '600001'],
];
const FIRST = ['Aarav', 'Diya', 'Kabir', 'Meera', 'Rohan', 'Sara', 'Arjun', 'Isha', 'Vikram', 'Neha', 'Karan', 'Pooja', 'Aditya', 'Riya', 'Nikhil', 'Ananya', 'Sameer', 'Kavya', 'Rahul', 'Tara', 'Dev', 'Lakshmi', 'Imran', 'Fatima', 'John', 'Maria', 'Harish', 'Sneha', 'Varun', 'Nisha', 'Manoj', 'Divya', 'Suresh', 'Anjali'];
const LAST = ['Sharma', 'Iyer', 'Khan', 'Reddy', 'Nair', 'Patel', 'Singh', 'Menon', 'Das', 'Gupta', 'Joshi', 'Pillai', 'Shetty', 'Verma', 'Bose', 'Kapoor', 'Mehta'];
const CITIES = [['Bengaluru', '560034'], ['Mumbai', '400001'], ['Delhi', '110001'], ['Kolkata', '700001'], ['Kochi', '682001'], ['Jaipur', '302001'], ['Ahmedabad', '380001']];

const COUPONS = {
  QA10: { percent: 10, min: 0 },
  FLAT500: { flat: 500, min: 4999 },
  WELCOME100: { flat: 100, min: 999 },
  EXPIRED20: { percent: 20, min: 0, expired: true },
};

function seed() {
  const start = Date.UTC(2026, 0, 5, 10, 0, 0);
  const products = PRODUCTS.map(([name, brand, category, price, mrp, rating, reviews, stock, description, specs], i) => ({
    id: i + 1, name, brand, category, price, mrp, rating, reviews, stock, description, specs,
    image: `/images/products/${i + 1}.svg`, createdAt: new Date(start + i * 86400000).toISOString(),
  }));
  const users = SEED_USERS.map(([name, email, password, role, status, behavior, phone, line1, city, pincode], i) => ({
    id: i + 1, name, email, password, role, status, behavior, phone, address: { line1, city, pincode }, createdAt: new Date(start + i * 3600000).toISOString(),
  }));
  // 34 more customers, so the admin users table has several pages to practise paging and sorting.
  for (let i = 0; i < FIRST.length; i++) {
    const name = `${FIRST[i]} ${LAST[(i * 7) % LAST.length]}`;
    const [city, pincode] = CITIES[i % CITIES.length];
    users.push({ id: users.length + 1, name, email: `${FIRST[i].toLowerCase()}.${LAST[(i * 7) % LAST.length].toLowerCase()}@example.com`, password: 'Customer@123',
      role: i % 11 === 5 ? 'admin' : 'customer', status: i % 9 === 4 ? 'locked' : 'active', behavior: null, phone: String(9100000000 + i * 137),
      address: { line1: `House ${10 + i}, Main Street`, city, pincode }, createdAt: new Date(start + (i + 10) * 86400000 * 2).toISOString() });
  }
  return { categories: CATEGORIES.slice(), products, users, nextProductId: products.length + 1, nextUserId: users.length + 1 };
}

module.exports = { seed, COUPONS, PRODUCTS, CATEGORIES };
