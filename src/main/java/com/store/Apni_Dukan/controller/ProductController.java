package com.store.Apni_Dukan.controller;

import com.store.Apni_Dukan.entity.Product;
import com.store.Apni_Dukan.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public List<Product> getAll() {
        List<Product> products = productService.getAll();
        // 🔍 Logging image URLs for debugging
        products.forEach(product -> System.out.println("📷 Product Image URL: " + product.getImgUrl()));
        return products;
    }

    @GetMapping("/{id}")
    public Product getById(@PathVariable Long id) {
        return productService.getById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Product create(@RequestBody Product product) {
        System.out.println("📤 Creating product: " + product.getName());
        return productService.save(product);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Product update(@PathVariable Long id, @RequestBody Product product) {
        product.setId(id);
        System.out.println("♻️ Updating product: " + product.getName());
        return productService.save(product);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        System.out.println("🗑️ Deleting product with ID: " + id);
        productService.deleteById(id);
    }
}
