# Debugging Lab

A small Spring Boot order service for practising debugging in IntelliJ IDEA.
It works, mostly. Customers have reported some problems (see **Bug reports** below).
Your job is to find the cause of each one **with the debugger**, not by guessing.

## What it does

| Endpoint | What it does |
|---|---|
| `GET /api/products` | List products |
| `GET /api/products/{id}` | One product (cached) |
| `PATCH /api/products/{id}/price` | Change a product's price |
| `POST /api/orders` | Place an order (optional discount code) |
| `GET /api/orders`, `GET /api/orders/{id}` | View orders |
| `POST /api/orders/{id}/cancel` | Cancel an order and put the stock back |
| `GET /api/reports/revenue` | Revenue from all non-cancelled orders |

Seed data loads on startup: 5 products, 3 discount codes (`SAVE10`, `WELCOME25`, `BLACKFRIDAY50`), 20 historic orders.

| id | Product | Price (KES) | Stock |
|---|---|---|---|
| 1 | Mechanical Keyboard | 4,500 | 10 |
| 2 | Wireless Mouse | 1,500 | 25 |
| 3 | 27-inch Monitor | 32,000 | 3 |
| 4 | USB-C Hub | 2,800 | 1 |
| 5 | HDMI Cable | 600 | 50 |

## Setup

You need **JDK 17+** and IntelliJ IDEA. Docker is optional.

1. In IntelliJ, choose **File → Open**, then pick this folder. Trust the project and let Gradle finish importing.
2. Choose the **DebuggingLab (H2)** run configuration at the top right, then click the **bug icon** (Debug), not the green play button.
3. Open `requests.http` and send request 1. You should see 5 products.

The app runs on **http://localhost:8088**.

### Optional: a real Postgres database

```bash
docker compose up -d                 # Postgres 16 on localhost:5440 (db/user/password: debuglab)
```
Then debug with the **DebuggingLab (Postgres)** run configuration. To start over with fresh data, run `docker compose down -v`.

## curl equivalents (if your IntelliJ has no HTTP client)

```bash
curl localhost:8088/api/products
curl localhost:8088/api/products/1
curl -X PATCH localhost:8088/api/products/1/price -H 'Content-Type: application/json' -d '{"price":5000.00}'
curl -X POST localhost:8088/api/orders -H 'Content-Type: application/json' \
  -d '{"customerEmail":"amina@example.com","items":[{"productId":2,"quantity":2},{"productId":5,"quantity":1}],"discountCode":"SAVE10"}'
curl -X POST localhost:8088/api/orders -H 'Content-Type: application/json' \
  -d '{"customerEmail":"brian@example.com","items":[{"productId":1,"quantity":1}]}'
curl localhost:8088/api/reports/revenue
```

## Bug reports

1. **"My SAVE10 code did nothing."** A customer used `SAVE10` on a 3,600 KES order and was charged 3,600.
2. **"Checkout crashes when I don't have a code."** Ordering without a discount code returns a 500.
3. **"I can't buy the last one."** The USB-C Hub shows 1 in stock, but ordering 1 says there is not enough stock.
4. **"The price didn't change."** After an admin changed the keyboard's price, the product page still shows the old price, but new orders use the new price.
5. **"Finance says the revenue report is way too low."** The report doesn't match the order totals.
6. **The build has a failing test.** `DiscountServiceTest` fails. Find out why by debugging the test itself.

## Ground rules

- Reproduce first, then set a breakpoint, then form a hypothesis, then confirm it in the debugger, and only then fix it.
- No `System.out.println`. If you want output, use a logging breakpoint.
