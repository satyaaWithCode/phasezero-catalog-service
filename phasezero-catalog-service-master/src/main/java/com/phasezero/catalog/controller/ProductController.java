package com.phasezero.catalog.controller;

import com.phasezero.catalog.dto.ApiResponse;
import com.phasezero.catalog.dto.ProductRequest;
import com.phasezero.catalog.dto.ProductResponse;
import com.phasezero.catalog.exception.ResourceNotFoundException;
import com.phasezero.catalog.service.ProductService;
import com.phasezero.catalog.util.ResponseUtil;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    // 1: Add new product
    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> addProduct(
            @Valid @RequestBody ProductRequest request) {

        ProductResponse created = productService.addProduct(request);
        ApiResponse<ProductResponse> body = ResponseUtil.created(created);
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    // 2: List all products with pagination
    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        List<ProductResponse> list = productService.getAllProducts(page, size);
        ApiResponse<List<ProductResponse>> body = ResponseUtil.ok(list);
        return ResponseEntity.ok(body);
    }

    // 3: Search products by name
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> searchByName(
            @RequestParam("name") String name) {

        List<ProductResponse> list = productService.searchByName(name);

        if (list.isEmpty()) {
            throw new ResourceNotFoundException("No products found matching name: " + name);
        }

        ApiResponse<List<ProductResponse>> body = ResponseUtil.ok(list);
        return ResponseEntity.ok(body);
    }

    // 4: Filter by category
    @GetMapping("/by-category")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> filterByCategory(
            @RequestParam("category") String category) {

        List<ProductResponse> list = productService.filterByCategory(category);
        ApiResponse<List<ProductResponse>> body = ResponseUtil.ok(list);
        return ResponseEntity.ok(body);
    }

    // 5: Sort products by price
    @GetMapping("/sorted-by-price")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProductsSortedByPrice() {

        List<ProductResponse> list = productService.sortByPriceAscending();

        if (list.isEmpty()) {
            throw new ResourceNotFoundException("No products found in catalog");
        }

        ApiResponse<List<ProductResponse>> body = ResponseUtil.ok(list);
        return ResponseEntity.ok(body);
    }

    // 6: Total inventory value
    @GetMapping("/inventory/value")
    public ResponseEntity<ApiResponse<Double>> getTotalInventoryValue() {

        double value = productService.getTotalInventoryValue();
        ApiResponse<Double> body = ResponseUtil.message(
                "OK",
                "Total inventory value calculated",
                value
        );

        return ResponseEntity.ok(body);
    }
}
