package com.danilodev.ecommerce.backend.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class Order {
    private Integer id;
    private LocalDateTime dateCreated;
    private LocalDateTime confirmedAt;

    private OrderState orderState;
    private List<OrderProduct> orderProducts;

    private Integer userId;
    @JsonIgnore
    private String paypalPaymentId;

    public Order() {
        this.orderProducts=new ArrayList<>();
    }

    public BigDecimal getTotalOrderPrice(){
        return this.orderProducts.stream()
                                 .map( orderProduct-> orderProduct.getTotalItem())
                                 .reduce( BigDecimal.ZERO , BigDecimal::add);
    }

}
