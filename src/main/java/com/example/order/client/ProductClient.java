package com.example.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.order.dto.ProductResponse;

@FeignClient(name = "product", url = "http://localhost:8081")
public interface ProductClient {

    @GetMapping("/products/get/{id}")
    ProductResponse getProductById(@PathVariable Long id);

    @PutMapping("/products/reduce-stock/{id}")
    void reduceStock(@PathVariable Long id, @RequestParam Integer quantity);
}