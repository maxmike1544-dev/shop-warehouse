# Shop Warehouse Management API

A RESTful API for managing a shop's warehouse inventory, built with Spring Boot. Supports items, variants, pricing, stock tracking, and prevents selling out-of-stock items.

## Tech Stack

- Java 17
- Spring Boot 3.x
- Spring Data JPA
- H2 Database (in-memory)
- Lombok
- Maven

## How to Run

### Prerequisites
- Java 17 or higher installed
- (Optional) Postman or curl for testing endpoints

### Steps

1. Clone the repository
   ```bash
   git clone https://github.com/maxmike1544-dev/shop-warehouse.git
   cd shop-warehouse
   ```

2. Run the application
   ```bash
   # Mac/Linux
   ./mvnw spring-boot:run

   # Windows
   mvnw.cmd spring-boot:run
   ```

3. The API will be available at `http://localhost:8080`

4. (Optional) Access the H2 console to inspect the database directly:
   - URL: `http://localhost:8080/h2-console`
   - JDBC URL: `jdbc:h2:mem:warehousedb`
   - Username: `sa`
   - Password: *(leave blank)*

No external database setup is required — data is stored in-memory and resets on restart.

## Design Decisions

**Every Item has one or more Variants; price and stock live only at the Variant level.**
Rather than allowing an Item to optionally have variants, every Item must have at least one Variant to hold price/stock information. This avoids duplicate logic for "where do I check stock" (Item vs. Variant) and keeps the data model consistent regardless of whether a product has real variations (size/color) or not.

**A dedicated `/sell` endpoint, rather than overloading update.**
Selling is a distinct business operation from a generic update — it needs to validate available stock before mutating it. Modeling it as `POST /variants/{id}/sell` keeps that business rule explicit and testable, rather than hiding it inside a generic `PUT`.

**DTOs instead of exposing JPA entities directly in the API.**
Request/response objects are separate from persistence entities. This avoids leaking internal database structure through the API and gives explicit control over which fields clients can set versus which are server-controlled (e.g., `id`, `createdAt`).

**Centralized exception handling via `@RestControllerAdvice`.**
`ResourceNotFoundException` (404) and `InsufficientStockException` (409) are handled in one place, producing consistent, structured error responses across all endpoints instead of scattered try/catch blocks.

**BigDecimal for price, not double/float.**
Avoids floating-point rounding errors when dealing with monetary values.

**H2 in-memory database.**
Chosen per the assessment's suggestion ("in-memory is fine") to keep setup zero-config or reviewers — no external DB installation required to run and evaluate the project.

## Assumptions

- No authentication/authorization layer was implemented, since it wasn't part of the stated requirements. In a production system, write operations (create/update/delete/sell) would be protected.
- "Selling" is modeled as a simple stock decrement operation; there is no separate Order/Transaction entity or sales history, as this was outside the explicit scope of the assessment.
- SKU is optional and only enforced unique at the database level; no additional SKU format validation was added.
- The assessment specifies a backend-only deliverable (RESTful API); no frontend/UI was built, in line with the stated scope. The API returns consistent JSON and can be consumed by any frontend if needed later.
- Sample/seed data was not pre-loaded; example requests below can be used to populate data manually after startup.

## API Endpoints

Base URL: `http://localhost:8080/api`

### Items

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/items` | Create a new item |
| GET | `/items` | Get all items (includes variants) |
| GET | `/items/{id}` | Get a single item by ID |
| PUT | `/items/{id}` | Update an item |
| DELETE | `/items/{id}` | Delete an item (and its variants) |

**Create an item**
```bash
curl -X POST http://localhost:8080/api/items \
  -H "Content-Type: application/json" \
  -d '{"name": "Kaos Polos", "description": "Kaos katun combed 30s"}'
```

Response `201 Created`:
```json
{
  "id": 1,
  "name": "Kaos Polos",
  "description": "Kaos katun combed 30s",
  "createdAt": "2026-07-23T01:32:07.958",
  "variants": []
}
```

### Variants

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/items/{itemId}/variants` | Add a variant to an item |
| GET | `/items/{itemId}/variants` | List all variants of an item |
| GET | `/variants/{id}` | Get a single variant by ID |
| PUT | `/variants/{id}` | Update a variant |
| DELETE | `/variants/{id}` | Delete a variant |
| POST | `/variants/{id}/sell` | Sell a quantity of a variant (decrements stock) |

**Add a variant**
```bash
curl -X POST http://localhost:8080/api/items/1/variants \
  -H "Content-Type: application/json" \
  -d '{"name": "Merah - Size L", "sku": "KAOS-MERAH-L", "price": 75000, "stock": 10}'
```

Response `201 Created`:
```json
{
  "id": 1,
  "name": "Merah - Size L",
  "sku": "KAOS-MERAH-L",
  "price": 75000.00,
  "stock": 10
}
```

**Sell a variant**
```bash
curl -X POST http://localhost:8080/api/variants/1/sell \
  -H "Content-Type: application/json" \
  -d '{"quantity": 3}'
```

Response `200 OK` (stock decremented):
```json
{
  "id": 1,
  "name": "Merah - Size L",
  "sku": "KAOS-MERAH-L",
  "price": 75000.00,
  "stock": 7
}
```

**Attempting to sell more than available stock**
```bash
curl -X POST http://localhost:8080/api/variants/1/sell \
  -H "Content-Type: application/json" \
  -d '{"quantity": 999}'
```

Response `409 Conflict`:
```json
{
  "timestamp": "2026-07-23T01:34:17.869",
  "status": 409,
  "message": "Stock tidak cukup untuk variant 'Merah - Size L'. Tersedia: 7, diminta: 999"
}
```

### Validation error example

```bash
curl -X POST http://localhost:8080/api/items \
  -H "Content-Type: application/json" \
  -d '{"name": "", "description": "test"}'
```

Response `400 Bad Request`:
```json
{
  "timestamp": "2026-07-23T01:42:32.236",
  "status": 400,
  "errors": {
    "name": "Nama item tidak boleh kosong"
  }
}
```
