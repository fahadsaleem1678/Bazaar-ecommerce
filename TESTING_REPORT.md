# Bazaar E-Commerce Platform — Testing Report

This document satisfies requirements **(b)** black-box test design, **(c)** white-box testing with coverage criteria, **(d)** defect logging with status, and **(e)** execution evidence.

---

## (b) Black-box test design

Black-box tests treat the system as opaque: inputs and expected outputs drive cases. Below, **EP** = equivalence partitioning, **BVA** = boundary value analysis, **EG** = error guessing.

### Feature: Authentication — Register (`POST /api/auth/register`)

| TC-ID | Technique | Partition / boundary | Input summary | Expected result |
|-------|-----------|----------------------|---------------|-----------------|
| AUTH-R-01 | EP | Valid BUYER registration | Unique username/email, password, role `BUYER`, full name | `success: true`, user object + token |
| AUTH-R-02 | EP | Valid SELLER / ADMIN | Same with role `SELLER` or `ADMIN` | `success: true` |
| AUTH-R-03 | EP | Missing mandatory field | Omit `password` (others valid) | `success: false`, message indicates required fields |
| AUTH-R-04 | EP | Invalid role string | role `SHOPPER` | `success: false`, invalid role message |
| AUTH-R-05 | BVA | Username length | Empty string `""` | Error response (validation / persistence) |
| AUTH-R-06 | EG | Duplicate identity | Same username as existing user | Error (DB unique constraint or app message) |
| AUTH-R-07 | EG | SQL-injection-like strings | Username `admin'--` | Handled safely; no server crash |

### Feature: Authentication — Login (`POST /api/auth/login`)

| TC-ID | Technique | Partition / boundary | Input summary | Expected result |
|-------|-----------|----------------------|---------------|-----------------|
| AUTH-L-01 | EP | Login by username | Valid `username` + `password` | `success: true`, JWT-like token payload |
| AUTH-L-02 | EP | Login by email | `email` instead of username + password | `success: true` |
| AUTH-L-03 | EP | Missing password | Username only | `success: false`, credentials message |
| AUTH-L-04 | EP | Missing both identifiers | Only password | `success: false` |
| AUTH-L-05 | EP | Wrong password | Valid user, wrong password | `success: false`, generic invalid-credentials style message |
| AUTH-L-06 | BVA | Password empty string | Legal username, `""` | Login failure |

### Feature: Product catalogue (`GET /api/products`, `GET /api/products/{id}`)

| TC-ID | Technique | Partition / boundary | Input summary | Expected result |
|-------|-----------|----------------------|---------------|-----------------|
| PROD-01 | EP | List all | No params | `success: true`, non-empty array (after seed data) |
| PROD-02 | EP | Existing id | `id = 1` | `success: true`, product JSON |
| PROD-03 | BVA | Non-existent id | `id = 999999` | `success: false`, not found message |
| PROD-04 | EP | Search | `GET /api/products/search?keyword=laptop` | Filtered list |
| PROD-05 | EP | Price filter | `minPrice=100`, `maxPrice=500` | Products within range |

### Feature: Price filter (`GET /api/products/filter`)

| TC-ID | Technique | Partition / boundary | Input summary | Expected result |
|-------|-----------|----------------------|---------------|-----------------|
| FILT-01 | BVA | Closed interval | `minPrice=0`, `maxPrice=0` | Empty or products at price 0 only |
| FILT-02 | BVA | Inverted range | `minPrice=500`, `maxPrice=100` | **Observed:** SQL `BETWEEN` returns empty list — see defect DEF-001 |
| FILT-03 | EG | Negative prices | `minPrice=-10` | Depends on DB; should validate or reject |

### Feature: Shopping cart (`POST /api/cart/add`, `GET /api/cart`)

| TC-ID | Technique | Partition / boundary | Input summary | Expected result |
|-------|-----------|----------------------|---------------|-----------------|
| CART-01 | EP | Buyer adds in-stock item | `userId` buyer, valid `productId`, `quantity=1` | `success: true` |
| CART-02 | EP | Seller forbidden | `userId` of SELLER role | `success: false`, buyers-only message |
| CART-03 | BVA | Quantity boundary | `quantity=1` (min valid) | Success |
| CART-04 | BVA | Quantity invalid | `quantity=0` | `success: false`, quantity must be > 0 |
| CART-05 | BVA | Over stock | `quantity` > `stockQuantity` | Failure with available stock hint |

### Feature: Checkout (`POST /api/orders/checkout`)

| TC-ID | Technique | Partition / boundary | Input summary | Expected result |
|-------|-----------|----------------------|---------------|-----------------|
| CHK-01 | EP | COD payment | `paymentMethod` matching COD / `CASH_ON_DELIVERY` | Order created |
| CHK-02 | EP | Card payment | `CREDIT_CARD` path via facade | Order + gateway simulation |
| CHK-03 | EG | Unsupported method | `paymentMethod=PAYPAL` | Controlled error from factory layer |
| CHK-04 | EG | Empty cart | Buyer with no lines | Validation error from checkout pipeline |

### Feature: Reviews (`POST /api/orders/review`)

| TC-ID | Technique | Partition / boundary | Input summary | Expected result |
|-------|-----------|----------------------|---------------|-----------------|
| REV-01 | BVA | Ratings 1 and 5 | Both ratings at boundaries | Success when order DELIVERED |
| REV-02 | BVA | Rating 0 or 6 | Out of range | `success: false`, ratings 1–5 |
| REV-03 | EP | Order not delivered | `PENDING` order | Cannot review |

### Feature: Returns (`POST /api/orders/return`)

| TC-ID | Technique | Partition / boundary | Input summary | Expected result |
|-------|-----------|----------------------|---------------|-----------------|
| RET-01 | EP | Valid window | Delivered order, `<7` days, reason text | Return created |
| RET-02 | EP | Empty reason | `reason=""` | Error: reason required |
| RET-03 | EP | Wrong buyer | Another buyer’s order id | Ownership error |

---

## (c) White-box testing and coverage criteria

### Selected modules and rationale

| Module | Rationale | Primary criteria |
|--------|-----------|------------------|
| `PaymentFactory` | Central branching on payment type; factory pattern hotspot | **Branch coverage** on `switch` / validation guards |
| `CreditCardProcessor.validatePayment` | Card-length rules and digit stripping | **Branch + boundary** (13–19 digit lengths) |
| `CashOnDeliveryProcessor` | Contrasting validation (always true) | **Statement coverage** |
| `Review.isValid` | Dual rating constraints | **Condition coverage** on each rating |
| `Product` stock helpers | Preconditions for `CartService` | **Branch coverage** (`isInStock`, `hasQuantity`, `reduceStock`) |
| `Order.canBeReturned` | Return-window policy | **Path coverage** (non-delivered / inside window / outside window) |

### Automated tests (JUnit 5)

| Test class | File |
|------------|------|
| `PaymentFactoryTest` | `src/test/java/com/bazaar/logic/PaymentFactoryTest.java` |
| `CreditCardProcessorTest` | `src/test/java/com/bazaar/logic/CreditCardProcessorTest.java` |
| `CashOnDeliveryProcessorTest` | `src/test/java/com/bazaar/logic/CashOnDeliveryProcessorTest.java` |
| `ReviewValidationTest` | `src/test/java/com/bazaar/models/ReviewValidationTest.java` |
| `ProductStockTest` | `src/test/java/com/bazaar/models/ProductStockTest.java` |
| `OrderReturnWindowTest` | `src/test/java/com/bazaar/models/OrderReturnWindowTest.java` |

### JaCoCo metrics (selected classes after test run)

Values come from `target/site/jacoco/jacoco.csv` (instruction / line / branch counters).

| Class | Lines covered / missed | Branches covered / missed | Interpretation |
|-------|------------------------|---------------------------|----------------|
| `PaymentFactory` | 16 / 1 | 19 / 4 | Strong branch exercise of factory paths |
| `CashOnDeliveryProcessor` | 8 / 0 | — | Full statement coverage of small class |
| `CreditCardProcessor` | 6 / 16 | 8 / 6 | `validatePayment` well covered; `processPayment` / masking mostly untouched |
| `Review` | 14 / 28 | 10 / 0 | `isValid()` paths covered; getters/setters unused |
| `Product` | 24 / 38 | 10 / 0 | Stock-related methods exercised |
| `Order` | 15 / 47 | 2 / 2 | `canBeReturned()` paths covered; most other methods untested |

**Note:** Overall application coverage remains low because controllers and JDBC repositories require integration tests (Spring + DB). This assignment intentionally scopes white-box depth to **domain-critical, DB-free** units while documenting broader manual/API coverage under (b) and (e).

---

## (d) Defect / bug register

| ID | Severity | Summary | Steps / evidence | Status |
|----|----------|---------|------------------|--------|
| DEF-001 | Medium | Price filter accepts `minPrice > maxPrice`; SQL `BETWEEN` silently yields empty results | Call `GET /api/products/filter?minPrice=500&maxPrice=100` | **Unfixed** — validate range or swap arguments in service layer |
| DEF-002 | Low–Medium | `POST /api/products` (and similar JSON bodies) use unchecked casts; missing keys cause `NullPointerException` | Omit `sellerId` in JSON | **Unfixed** — return 400 with field-level errors |
| DEF-003 | Low | Spring Security prints “Using generated security password” at startup alongside custom JWT auth | Inspect container/app logs | **Unfixed** — tighten `SecurityConfig` / disable default user for clarity |
| DEF-004 | Low | Return-window uses `Order.updatedAt` after status transitions; semantics may drift from “delivery timestamp” if status updates occur later | Code review: `Order.canBeReturned()` | **Unfixed** — consider explicit `deliveredAt` field |

---

## (e) Evidence of test execution and results

### 1. Automated unit tests (Maven / Surefire)

**Command used** (Maven was not on host `PATH`; Docker image used):

```bash
docker run --rm -v "d:\Bazaar:/app" -w /app maven:3.9.9-eclipse-temurin-17 mvn test
```

**Outcome:** exit code **0**; all test classes report **Failures: 0, Errors: 0**.

| Class | Tests run |
|-------|-----------|
| `PaymentFactoryTest` | 7 |
| `CreditCardProcessorTest` | 7 |
| `CashOnDeliveryProcessorTest` | 3 |
| `ReviewValidationTest` | 5 |
| `ProductStockTest` | 4 |
| `OrderReturnWindowTest` | 3 |
| **Total** | **29** |

Detailed Surefire output: `target/surefire-reports/*.txt`.

### 2. Coverage report (JaCoCo)

Generated with the same `mvn test` execution:

- **HTML report:** `target/site/jacoco/index.html`
- **Machine-readable:** `target/site/jacoco/jacoco.xml`, `jacoco.csv`

Open the HTML report in a browser for line highlighting.

### 3. Manual / API smoke (black-box execution sample)

Captured against a running instance (`docker compose up` or local run) on **2026-05-03**:

```text
GET http://localhost:8080/api/products  → HTTP 200

POST http://localhost:8080/api/auth/login
Content-Type: application/json
Body: {"username":"buyer1","password":"buyer123"}
→ HTTP 200
→ {"success":true,"message":"Login successful","data":{"role":"BUYER",...}}
```

---

## Traceability summary

| Requirement | Deliverable |
|-------------|-------------|
| (b) Black-box | Tables above (EP / BVA / EG) mapped to REST endpoints |
| (c) White-box | JUnit tests + JaCoCo; criteria stated per module |
| (d) Defects | Register with **Unfixed** status (no code changes in this pass) |
| (e) Evidence | Docker Maven command, Surefire counts, JaCoCo paths, HTTP smoke |
