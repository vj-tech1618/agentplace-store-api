package com.example.store;

import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderStatusController {

    private static final Pattern ORDER_ID = Pattern.compile("ORD-[0-9]{3}");

    private final OrderStatusRepository repository;

    public OrderStatusController(OrderStatusRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/api/orders/{orderId}/status")
    public ResponseEntity<?> getStatus(@PathVariable("orderId") String orderId) {
        if (!ORDER_ID.matcher(orderId).matches()) {
            return ResponseEntity.badRequest().body(ProblemDetail.forStatusAndDetail(
                    HttpStatus.BAD_REQUEST,
                    "Use an order ID like ORD-001."));
        }

        var order = repository.findById(orderId);
        if (order.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    ProblemDetail.forStatusAndDetail(
                            HttpStatus.NOT_FOUND,
                            "No order was found for that ID."));
        }

        return ResponseEntity.ok(order.get());
    }
}