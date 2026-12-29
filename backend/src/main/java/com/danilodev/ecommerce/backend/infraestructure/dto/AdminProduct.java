package com.danilodev.ecommerce.backend.infraestructure.dto;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.danilodev.ecommerce.backend.domain.model.Product;

import java.math.BigDecimal;

/** Producto con los datos que solo ve un administrador. */
public record AdminProduct(@JsonUnwrapped Product product, BigDecimal cost) {
    public static AdminProduct from(Product product) {
        return new AdminProduct(product, product.getCost());
    }
}
