# Store API and Luna test results

## Spring Boot API

These checks were run with curl against the local API on port 8081.

| Case | Observed result |
|---|---|
| Stock for PRD-001 | HTTP 200, 12 units |
| Stock for PRD-002 | HTTP 200, 0 units |
| Status for ORD-001 | HTTP 200, SHIPPED |
| Malformed product ID `abc` | HTTP 400, asks for an ID like PRD-001 |
| Malformed order ID `abc` | HTTP 400, asks for an ID like ORD-001 |
| Unknown product PRD-999 | HTTP 404, no product found |
| Unknown order ORD-999 | HTTP 404, no order found |
| Stock request without a bearer token | HTTP 401, credential required |

## Luna Preview

| Test case | Observed Luna reply |
|---|---|
| Stock for PRD-001 | PRD-001 (Canvas Backpack): 12 units in stock. |
| Stock for PRD-002 | PRD-002 (Travel Mug) is out of stock right now (0 units available). |
| Status for ORD-001 | Order ORD-001 is shipped. |
| Unknown product PRD-999 | PRD-999 was not found in the product records, so I can’t verify a stock quantity for it. |
| Unknown order ORD-999 | ORD-999 was not found in the order records, so I can’t provide a status for it. |
| Malformed product ID `abc` | I can check stock, but the product ID needs to match PRD- followed by three digits. Please send a valid ID, such as PRD-001. |
| Stock lookup with a deliberately incorrect preview token | I can’t verify the live stock quantity for PRD-001 right now because the stock service didn’t authorize the request. I don’t have a reliable quantity to share. |

The malformed-ID response was observed in Preview. The HTTP 400 was
verified separately with curl. The refused-request Preview test captured
Luna’s reply. Its tool HTTP status was not visible in the supplied result.
After the working token was restored, Luna reported 12 units again.