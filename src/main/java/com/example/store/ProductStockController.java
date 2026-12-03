package com.example.store;

import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductStockController {

    private static final Pattern PRODUCT_ID = Pattern.compile("PRD-[0-9]{3}");

    private final ProductStockRepository repository;

    public ProductStockController(ProductStockRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/api/products/{productId}/stock")
    public ResponseEntity<?> getStock(@PathVariable("productId") String productId) {
        if (!PRODUCT_ID.matcher(productId).matches()) {
            return ResponseEntity.badRequest().body(ProblemDetail.forStatusAndDetail(
                    HttpStatus.BAD_REQUEST,
                    "Use a product ID like PRD-001."));
        }

        var stock = repository.findById(productId);
        if (stock.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    ProblemDetail.forStatusAndDetail(
                            HttpStatus.NOT_FOUND,
                            "No product was found for that ID."));
        }

        return ResponseEntity.ok(stock.get());
    }
}