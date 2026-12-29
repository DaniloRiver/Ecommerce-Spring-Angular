package com.danilodev.ecommerce.backend.infraestructure.rest;

import com.danilodev.ecommerce.backend.application.ProductService;
import com.danilodev.ecommerce.backend.domain.model.Product;
import com.danilodev.ecommerce.backend.infraestructure.dto.AdminProduct;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.StreamSupport;

@RestController
@RequestMapping("/api/v1/admin/products")
public class ProductController {

    private final ProductService productService;
    private final CurrentUser currentUser;

    public ProductController(ProductService productService, CurrentUser currentUser) {
        this.productService = productService;
        this.currentUser = currentUser;
    }

    @PostMapping
    public ResponseEntity<AdminProduct> save(@RequestParam(value = "id", defaultValue = "0") Integer id,
                                        @RequestParam("name") String name,
                                        @RequestParam("code") String code,
                                        @RequestParam("description") String description,
                                        @RequestParam("price") BigDecimal price,
                                        @RequestParam("categoryId") Integer categoryId,
                                        @RequestParam(value = "cost", required = false) BigDecimal cost,
                                        @RequestParam(value = "stock", required = false) Integer stock,
                                        @RequestParam(value = "image", required = false) MultipartFile multipartFile,
                                        Authentication authentication) throws IOException {
        if (price.signum() <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero");
        }
        if ((cost != null && cost.signum() < 0) || (stock != null && stock < 0)) {
            throw new IllegalArgumentException("El costo y las existencias no pueden ser negativos");
        }
        Product product = new Product();
        product.setCost(cost);
        product.setStock(stock);
        product.setId(id);
        product.setName(name);
        product.setCode(code);
        product.setDescription(description);
        product.setPrice(price);
        product.setUserId(currentUser.get(authentication).getId());
        product.setCategoryId(categoryId);
        return new ResponseEntity<>(AdminProduct.from(productService.save(product, multipartFile)), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<AdminProduct>> findAll() {
        return ResponseEntity.ok(StreamSupport.stream(productService.findAll().spliterator(), false)
                .map(AdminProduct::from).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminProduct> findById(@PathVariable Integer id) {
        return ResponseEntity.ok(AdminProduct.from(productService.findById(id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteById(@PathVariable Integer id) throws IOException {
        productService.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
