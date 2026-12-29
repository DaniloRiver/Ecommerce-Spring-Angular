package com.danilodev.ecommerce.backend.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderProduct {
    private Integer id;
    private BigDecimal quantity;
    private BigDecimal price;
    private Integer productId;
    private String productName;
    @JsonIgnore
    private BigDecimal unitCost;
    /** Indica si esta linea desconto existencias, para devolverlas al cancelar. */
    @JsonIgnore
    private Boolean stockTaken;

    public BigDecimal getTotalItem(){
        return this.price.multiply(quantity);
    }
}
