# Store API and Luna test results

## Local Spring Boot API

These checks were run with curl against the local API on port `8081`.

| Test case | Observed result |
| --- | --- |
| Stock for `PRD-001` | HTTP 200. Canvas Backpack, 12 units available. |
| Stock for `PRD-002` | HTTP 200. Travel Mug, 0 units available. |
| Status for `ORD-001` | HTTP 200. Status `SHIPPED`. |
| Malformed product ID `abc` | HTTP 400. Asked for an ID like `PRD-001`. |
| Malformed order ID `abc` | HTTP 400. Asked for an ID like `ORD-001`. |
| Unknown product `PRD-999` | HTTP 404. No product was found for that ID. |
| Unknown order `ORD-999` | HTTP 404. No order was found for that ID. |
| Stock request without a Bearer token | HTTP 401. A valid service credential was required. |

## Deployed API on Railway

Base URL: `https://agentplace-store-api-production.up.railway.app`

| Test case | Observed result |
| --- | --- |
| `GET /api/products/PRD-001/stock` without a Bearer token | HTTP 401. Response reported `UNAUTHORIZED` and required a valid service credential. |
| `GET /api/products/PRD-001/stock` with a valid Bearer token | HTTP 200. Returned `PRD-001`, Canvas Backpack, with `availableQuantity: 12`. |
| `GET /api/orders/ORD-001/status` with a valid Bearer token | HTTP 200. Returned `ORD-001` with status `SHIPPED`. |

## Luna in Agentplace Preview

| Test case | Observed agent response |
| --- | --- |
| Existing product `PRD-001` | Reported 12 Canvas Backpacks in stock. |
| Zero stock for `PRD-002` | Reported that the Travel Mug was out of stock, with 0 units available. |
| Existing order `ORD-001` | Reported that the order had shipped. |
| Unknown product `PRD-999` | Said the product was not found and that it could not verify a stock quantity. |
| Unknown order `ORD-999` | Said the order was not found and that it could not provide a status. |
| Invalid product ID `ABC` | Explained that a product ID needs the `PRD-` prefix followed by three digits and gave `PRD-001` as an example. |
| Stock lookup for `PRD-001` with a deliberately incorrect Preview token | “I couldn’t verify the stock for PRD-001 because the inventory service denied access. I don’t have a reliable quantity to report.” |
| Fresh stock lookup for `PRD-001` after restoring the working token | “PRD-001 — Canvas Backpack: 12 units are in stock.” |

The malformed-ID HTTP 400 responses were verified directly against the local API. The Preview access-denied test captured Luna’s reply. The tool’s HTTP status was not visible in Preview.

## Published Luna agent

[Open the published agent](https://dgpusppfqwqf.run.agentplace.io/)

In a browser session without signing in, the agent was asked for stock on `PRD-001` and the status of order `ORD-001` in one message. It reported **12 Canvas Backpacks in stock** and **order `ORD-001` shipped**.