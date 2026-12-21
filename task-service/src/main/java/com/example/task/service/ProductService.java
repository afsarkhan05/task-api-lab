package com.example.task.service;

import com.example.task.dto.ProductDtos.*;
import com.example.task.entity.Product;
import com.example.task.exception.DuplicateSkuException;
import com.example.task.exception.ProductNotFoundException;
import com.example.task.repository.ProductRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    @Transactional
    @CachePut(value = "products", key = "#result.id()")
    public ProductResponse create(CreateProductRequest request) {
        if (repository.existsBySku(request.sku())) {
            throw new DuplicateSkuException("Product with SKU already exists: " + request.sku());
        }
        Product product = new Product(
                request.sku(),
                request.name(),
                request.description(),
                request.price(),
                request.stock()
        );
        return ProductResponse.from(repository.save(product));
    }

    @Cacheable(value = "products", key = "#p0")
    public ProductResponse getById(Long id) {
        return repository.findById(id)
                .map(ProductResponse::from)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));
    }

    public Page<ProductResponse> listActive(Pageable pageable) {
        return repository.findByActiveTrue(pageable)
                .map(ProductResponse::from);
    }

    @Transactional
    @CachePut(value = "products", key = "#p0")
    public ProductResponse update(Long id, UpdateProductRequest request) {
        Product product = repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));

        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setActive(request.active());

        // Dirty checking flushes changes on commit; explicit save() is optional
        return ProductResponse.from(product);
    }

    @Transactional
    @CacheEvict(value = "products", key = "#p0")
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ProductNotFoundException("Product not found with id: " + id);
        }
        repository.deleteById(id);
    }
}

