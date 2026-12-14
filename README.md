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

## Example requests and responses

These are the responses a **working** app should return, starting from fresh seed data.
While the bugs are still in the code, some responses will not match. When that happens, you've found something to debug.
Money is in KES. Errors come back as `application/problem+json`.

### List products: `GET /api/products`

```json
[
  { "id": 1, "sku": "KB-001", "name": "Mechanical Keyboard", "price": 4500.00, "stock": 10 },
  { "id": 2, "sku": "MS-002", "name": "Wireless Mouse", "price": 1500.00, "stock": 25 },
  { "id": 3, "sku": "MN-003", "name": "27-inch Monitor", "price": 32000.00, "stock": 3 },
  { "id": 4, "sku": "HB-004", "name": "USB-C Hub", "price": 2800.00, "stock": 1 },
  { "id": 5, "sku": "CB-005", "name": "HDMI Cable", "price": 600.00, "stock": 50 }
]
```

`GET /api/products/1` returns just the keyboard object. An unknown id returns `404`.

### Change a price: `PATCH /api/products/1/price`

Request:
```json
{ "price": 5000.00 }
```
Response `200`:
```json
{ "id": 1, "sku": "KB-001", "name": "Mechanical Keyboard", "price": 5000.00, "stock": 10 }
```
After this, `GET /api/products/1` should also show `5000.00`.

### Place an order: `POST /api/orders`

`discountCode` is optional. Codes are case-insensitive, and surrounding spaces are ignored.

Request:
```json
{
  "customerEmail": "amina@example.com",
  "items": [
    { "productId": 2, "quantity": 2 },
    { "productId": 5, "quantity": 1 }
  ],
  "discountCode": "SAVE10"
}
```
Response `201 Created`:
```json
{
  "id": 21,
  "customerEmail": "amina@example.com",
  "status": "PLACED",
  "createdAt": "2026-12-15T08:30:00Z",
  "items": [
    { "productName": "Wireless Mouse", "unitPrice": 1500.00, "quantity": 2, "lineTotal": 3000.00 },
    { "productName": "HDMI Cable", "unitPrice": 600.00, "quantity": 1, "lineTotal": 600.00 }
  ],
  "subtotal": 3600.00,
  "discountCode": "SAVE10",
  "discount": 360.00,
  "total": 3240.00
}
```
Placing the order reduces each product's stock by the quantity ordered. Buying the last unit in stock is allowed.
Without a code, the order gets `"discountCode": null`, `"discount": 0`, and `total` equals `subtotal`.

### View orders: `GET /api/orders` and `GET /api/orders/{id}`

`GET /api/orders` returns every order, sorted by id, in the same shape as above. `GET /api/orders/1` returns:
```json
{
  "id": 1,
  "customerEmail": "customer1@example.com",
  "status": "PLACED",
  "createdAt": "2026-11-02T08:00:00Z",
  "items": [
    { "productName": "Wireless Mouse", "unitPrice": 1500.00, "quantity": 2, "lineTotal": 3000.00 }
  ],
  "subtotal": 3000.00,
  "discountCode": null,
  "discount": 0.00,
  "total": 3000.00
}
```

### Cancel an order: `POST /api/orders/{id}/cancel`

Returns the order with `"status": "CANCELLED"`. Every item's quantity goes back into stock.
Cancelling an order that is already cancelled (orders 7 and 14 in the seed data) returns `409`.

### Revenue report: `GET /api/reports/revenue`

Revenue is the sum of `total` across all `PLACED` orders. For the untouched seed data:
```json
{
  "placedOrders": 18,
  "totalRevenue": 460200.00,
  "unitsSoldByProduct": {
    "27-inch Monitor": 11,
    "HDMI Cable": 9,
    "Mechanical Keyboard": 13,
    "USB-C Hub": 11,
    "Wireless Mouse": 9
  }
}
```

### Error responses

| Situation | Status | `detail` |
|---|---|---|
| Unknown product or order | `404` | `Product 99 not found` / `Order 99 not found` |
| Not enough stock | `409` | `Not enough stock for '27-inch Monitor': available=3, requested=99` |
| Expired code (`BLACKFRIDAY50`) | `400` | `Discount code BLACKFRIDAY50 has expired` |
| Unknown code | `400` | `Unknown discount code: NOPE` |
| Order already cancelled | `409` | `Order 7 is already cancelled` |
| Invalid body | `400` | `customerEmail must be a well-formed email address; items must not be empty` (order may vary) |

Example `409`:
```json
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "Not enough stock for '27-inch Monitor': available=3, requested=99",
  "instance": "/api/orders"
}
```
A failed order changes no stock, including stock for lines that were checked before the failing one.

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
