package com.phasezero.catalog.service.impl;

import com.phasezero.catalog.dto.ProductRequest;
import com.phasezero.catalog.dto.ProductResponse;
import com.phasezero.catalog.exception.ProductAlreadyExistsException;
import com.phasezero.catalog.model.Product;
import com.phasezero.catalog.repository.ProductRepository;
import com.phasezero.catalog.service.ProductService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public ProductResponse addProduct(ProductRequest request) {
        if (request.price() < 0) {
            throw new IllegalArgumentException("price cannot be negative");
        }
        if (request.stock() < 0) {
            throw new IllegalArgumentException("stock cannot be negative");
        }

        String partNumberTrimmed = request.partNumber().trim();

        if (productRepository.existsByPartNumber(partNumberTrimmed)) {
            throw new ProductAlreadyExistsException(
                    "Product with partNumber '" + partNumberTrimmed + "' already exists");
        }

        // Manual mapping DTO -> Entity
        Product product = new Product();
        product.setPartNumber(partNumberTrimmed);
        product.setPartName(request.partName() == null ? null :
                request.partName().trim().toLowerCase(Locale.ROOT));
        product.setCategory(request.category() == null ? null : request.category().trim());
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setCreatedAt(LocalDateTime.from(Instant.now()));

        try {
            Product saved = productRepository.save(product);
            return toResponse(saved);
        } catch (DataIntegrityViolationException e) {
            throw new ProductAlreadyExistsException(
                    "Product with partNumber '" + partNumberTrimmed + "' already exists");
        }
    }

    @Override
    public List<ProductResponse> getAllProducts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<Product> productPage = productRepository.findAll(pageable);

        return productPage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductResponse> searchByName(String name) {
        List<Product> products = productRepository.findByPartNameContainingIgnoreCase(name);
        return products.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductResponse> filterByCategory(String category) {
        List<Product> products = productRepository.findByCategoryIgnoreCase(category);
        return products.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductResponse> sortByPriceAscending() {
        List<Product> products = productRepository.findAll(Sort.by(Sort.Direction.ASC, "price"));
        return products.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public double getTotalInventoryValue() {
        List<Product> products = productRepository.findAll();
        return products.stream()
                .mapToDouble(p -> p.getPrice() * p.getStock())
                .sum();
    }

    // Manual mapping Entity -> Response DTO
    private ProductResponse toResponse(Product p) {
        return new ProductResponse(
                p.getId(),
                p.getPartNumber(),
                p.getPartName(),
                p.getCategory(),
                p.getPrice(),
                p.getStock(),
                p.getCreatedAt()
        );
    }
}
