# QAMadeEasy Shop

A practice website for learning test automation with tools like Selenium and Playwright. It runs on your own laptop, so it is always available and always the same.

It has three parts:

- **The shop**: log in, search, filter, sort, product pages, cart, coupons, checkout, orders, invoice PDF, profile picture upload, and an admin panel with product and user tables.
- **The playground** (`/playground`): one page for each tricky thing, such as frames, dialogs, new tabs, hover, drag and drop, upload, download, dropdowns, waiting, Shadow DOM, web tables, keyboard, mouse, network, cookies, time, charts, visual and accessibility checks.
- **The REST API** (`/api-docs`): login with a token, products, cart, orders, users and profile, plus endpoints that fail or answer slowly on purpose.

## Start it

You need Node.js 18 or newer. There is nothing to install.

```
cd qamadeeasy-shop
npm start
```

Open http://localhost:3000. Keep this window open while you practise. Press `Ctrl+C` to stop it.

To use another port (for example 4000):

- Windows PowerShell: `$env:PORT=4000; npm start`
- Mac or Linux: `PORT=4000 npm start`

### Or run it with Docker

```
docker build -t qamadeeasy-shop .
docker run -p 3000:3000 qamadeeasy-shop
```

## Test users

| Email | Password | What it does |
|---|---|---|
| customer@qamadeeasy.shop | Customer@123 | A normal customer |
| customer2@qamadeeasy.shop | Customer@123 | A second customer |
| admin@qamadeeasy.shop | Admin@123 | Can open the admin panel |
| locked@qamadeeasy.shop | Locked@123 | Account is locked |
| slow@qamadeeasy.shop | Slow@123 | Every request takes 2.5 seconds |
| glitch@qamadeeasy.shop | Glitch@123 | Has hidden bugs to find |

## Coupons

| Code | What it does |
|---|---|
| QA10 | 10% off |
| WELCOME100 | ₹100 off on orders of ₹999 or more |
| FLAT500 | ₹500 off on orders of ₹4,999 or more |
| EXPIRED20 | Always fails with "This coupon has expired" |

## Starting data

All data is kept in memory. Every time you start the server, or send `POST /api/reset`, the shop goes back to the same starting data: 30 products, 40 users and no orders. Call the reset before each test, or once before a test run, so every run starts clean.

Orders and payments are for practice only. No payment details are ever asked for.
