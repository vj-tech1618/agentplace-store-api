# Agentplace Store API

A Java 21 and Spring Boot REST API for a Luna store agent. It uses an
embedded H2 database seeded with 10 fictional products and 10 fictional
orders. The database is recreated when the app starts.

## Endpoints

| Method | Path | Sample response |
|---|---|---|
| GET | `/api/products/{productId}/stock` | `{"productId":"PRD-001","name":"Canvas Backpack","availableQuantity":12}` |
| GET | `/api/orders/{orderId}/status` | `{"orderId":"ORD-001","status":"SHIPPED"}` |

Both endpoints require an `Authorization: Bearer <token>` header.
An invalid ID returns `400`, a missing or incorrect credential returns
`401`, and an unknown record returns `404`. A product with zero stock
returns `200` with `availableQuantity: 0`.

## Run locally

Install JDK 21 or use JDK 25, then open a terminal in the project root.
The Maven Wrapper handles the Maven installation.

**Windows PowerShell**

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:STORE_API_TOKEN = [BitConverter]::ToString($bytes).Replace('-', '').ToLowerInvariant()
.\mvnw.cmd spring-boot:run
```

**macOS or Linux**

```sh
export STORE_API_TOKEN="$(openssl rand -hex 32)"
./mvnw spring-boot:run
```

The API listens on port `8080` by default. To call it from another
terminal, set `STORE_API_TOKEN` to the same value in that terminal.
Keep the token out of Git and chat.

```sh
curl -i -H "Authorization: Bearer $STORE_API_TOKEN" http://localhost:8080/api/products/PRD-001/stock
```

In PowerShell, use `curl.exe` and `$env:STORE_API_TOKEN` in that command.

## Run the automated tests

```powershell
.\mvnw.cmd test
```

On macOS or Linux, run `./mvnw test`. The 12 integration tests start the
API on a random port with a test-only token and exercise the HTTP routes,
authorization, validation, and seeded H2 data.

## Try the Luna agent

- How many units of PRD-001 are in stock?
- Is PRD-002 in stock?
- What is the status of order ORD-001?
- What is the status of order ORD-999?

See [TEST-RESULTS.md](TEST-RESULTS.md) for the observed API responses and
Luna Preview replies.