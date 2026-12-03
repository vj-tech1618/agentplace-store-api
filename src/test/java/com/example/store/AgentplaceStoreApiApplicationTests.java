package com.example.store;

import com.jayway.jsonpath.JsonPath;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.simple.JdbcClient;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "STORE_API_TOKEN=" + AgentplaceStoreApiApplicationTests.TEST_TOKEN
)
class AgentplaceStoreApiApplicationTests {

    static final String TEST_TOKEN =
            "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

    private static final String STOCK_PATH = "/api/products/PRD-001/stock";
    private static final String ORDER_PATH = "/api/orders/ORD-001/status";
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcClient jdbc;

    @Test
    void loadsTenProductsAndTenOrders() {
        long products = jdbc.sql("SELECT COUNT(*) FROM products").query(Long.class).single();
        long orders = jdbc.sql("SELECT COUNT(*) FROM store_orders").query(Long.class).single();

        assertEquals(10L, products);
        assertEquals(10L, orders);
    }

    @ParameterizedTest
    @CsvSource({
        "PRD-001, Canvas Backpack, 12",
        "PRD-002, Travel Mug, 0"
    })
    void returnsProductStock(String productId, String name, int quantity) throws Exception {
        var response = get("/api/products/" + productId + "/stock", TEST_TOKEN);

        assertEquals(200, response.statusCode());
        var body = JsonPath.parse(response.body());
        assertEquals(productId, body.read("$.productId", String.class));
        assertEquals(name, body.read("$.name", String.class));
        assertEquals(quantity, body.read("$.availableQuantity", Integer.class).intValue());
    }

    @Test
    void returnsOrderStatus() throws Exception {
        var response = get(ORDER_PATH, TEST_TOKEN);

        assertEquals(200, response.statusCode());
        var body = JsonPath.parse(response.body());
        assertEquals("ORD-001", body.read("$.orderId", String.class));
        assertEquals("SHIPPED", body.read("$.status", String.class));
    }

    @ParameterizedTest
    @CsvSource({
        "/api/products/abc/stock, 400, Use a product ID like PRD-001.",
        "/api/orders/abc/status, 400, Use an order ID like ORD-001.",
        "/api/products/PRD-999/stock, 404, No product was found for that ID.",
        "/api/orders/ORD-999/status, 404, No order was found for that ID."
    })
    void returnsClearLookupErrors(String path, int status, String detail) throws Exception {
        var response = get(path, TEST_TOKEN);

        assertEquals(status, response.statusCode());
        var body = JsonPath.parse(response.body());
        assertEquals(status, body.read("$.status", Integer.class).intValue());
        assertEquals(detail, body.read("$.detail", String.class));
    }

    @ParameterizedTest
    @CsvSource({
        STOCK_PATH + ", ''",
        STOCK_PATH + ", incorrect-test-token",
        ORDER_PATH + ", ''",
        ORDER_PATH + ", incorrect-test-token"
    })
    void rejectsMissingOrIncorrectTokens(String path, String token) throws Exception {
        var response = get(path, token);

        assertEquals(401, response.statusCode());
        assertEquals("Bearer", response.headers().firstValue("WWW-Authenticate").orElseThrow());
        assertEquals("UNAUTHORIZED", JsonPath.parse(response.body()).read("$.error", String.class));
    }

    private HttpResponse<String> get(String path, String token) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofSeconds(5))
                .GET();

        if (!token.isEmpty()) {
            request.header("Authorization", "Bearer " + token);
        }

        return HTTP.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}