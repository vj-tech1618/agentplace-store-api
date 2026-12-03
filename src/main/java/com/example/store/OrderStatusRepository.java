package com.example.store;

import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class OrderStatusRepository {

    private final JdbcClient jdbc;

    public OrderStatusRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<OrderStatusResponse> findById(String orderId) {
        return jdbc.sql("""
                SELECT id, status
                FROM store_orders
                WHERE id = :orderId
                """)
                .param("orderId", orderId)
                .query((row, rowNumber) -> new OrderStatusResponse(
                        row.getString("id"),
                        row.getString("status")))
                .optional();
    }

    public record OrderStatusResponse(String orderId, String status) {
    }
}