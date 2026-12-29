package com.danilodev.ecommerce.backend.domain.port;

import com.danilodev.ecommerce.backend.domain.model.Order;
import com.danilodev.ecommerce.backend.domain.model.OrderState;

public interface IOrderRepository {
    Order save(Order order);
    Order findById(Integer id);
    Iterable<Order> findAll();
    Iterable<Order> findByUserId(Integer userId);
    Order findByPaypalPaymentId(String paymentId);
    void updatePaypalPaymentId(Integer id, String paymentId);
    void updateStateById(Integer id, OrderState state);
}
