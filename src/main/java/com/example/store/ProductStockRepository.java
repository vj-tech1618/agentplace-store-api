package com.example.store;

import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class ProductStockRepository {

    private final JdbcClient jdbc;

    public ProductStockRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<StockResponse> findById(String productId) {
        return jdbc.sql("""
                SELECT id, name, quantity
                FROM products
                WHERE id = :productId
                """)
                .param("productId", productId)
                .query((row, rowNumber) -> new StockResponse(
                        row.getString("id"),
                        row.getString("name"),
                        row.getInt("quantity")))
                .optional();
    }

    public record StockResponse(String productId, String name, int availableQuantity) {
    }
}