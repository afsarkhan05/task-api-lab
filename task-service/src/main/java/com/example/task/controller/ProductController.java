package com.example.task.controller;


import com.example.task.dto.ProductDtos.CreateProductRequest;
import com.example.task.dto.ProductDtos.ProductResponse;
import com.example.task.dto.ProductDtos.UpdateProductRequest;
import com.example.task.entity.TaskPriority;
import com.example.task.entity.TaskStatus;
import com.example.task.service.ProductService;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import com.example.task.service.ProductCacheMetrics;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService service;
    private final ProductCacheMetrics cacheMetrics;

    public ProductController(
            ProductService service,
            ProductCacheMetrics cacheMetrics) {
        this.service = service;
        this.cacheMetrics = cacheMetrics;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest request) {
        ProductResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getById(@PathVariable("id") Long id) {
        cacheMetrics.recordRequest();
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<Page<ProductResponse>> list(@RequestParam(required = false, name="status") TaskStatus status,
                                                      @RequestParam(required = false, name="priority") TaskPriority priority,
                                                      @ParameterObject
                                                          @PageableDefault(
                                                                  size = 10,
                                                                  sort = "id",
                                                                  direction = Sort.Direction.ASC
                                                          )
                                                          Pageable pageable) {
        return ResponseEntity.ok(service.listActive(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateProductRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

