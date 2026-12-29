package com.danilodev.ecommerce.backend.application;

import com.danilodev.ecommerce.backend.domain.exception.OutOfStockException;
import com.danilodev.ecommerce.backend.domain.model.Order;
import com.danilodev.ecommerce.backend.domain.model.OrderProduct;
import com.danilodev.ecommerce.backend.domain.model.OrderState;
import com.danilodev.ecommerce.backend.domain.model.Product;
import com.danilodev.ecommerce.backend.domain.port.IOrderRepository;
import com.danilodev.ecommerce.backend.domain.port.IProductRepository;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderService {

    private final IOrderRepository iOrderRepository;
    private final IProductRepository iProductRepository;

    public OrderService(IOrderRepository iOrderRepository, IProductRepository iProductRepository) {
        this.iOrderRepository = iOrderRepository;
        this.iProductRepository = iProductRepository;
    }

    /** Crea un pedido PENDING. Del cliente solo se toman producto y cantidad. */
    public Order create(Order request, Integer userId) {
        List<OrderProduct> lines = request.getOrderProducts();
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("El pedido no tiene productos");
        }
        Order order = new Order();
        order.setUserId(userId);
        order.setOrderState(OrderState.PENDING);
        for (OrderProduct requested : lines) {
            BigDecimal quantity = requested.getQuantity();
            if (requested.getProductId() == null || quantity == null
                    || quantity.signum() <= 0 || quantity.stripTrailingZeros().scale() > 0) {
                throw new IllegalArgumentException("Producto o cantidad no validos");
            }
            OrderProduct line = new OrderProduct();
            line.setProductId(requested.getProductId());
            line.setQuantity(quantity);
            Product product = iProductRepository.finById(requested.getProductId());
            line.setProductName(product.getName());
            line.setPrice(product.getPrice());
            line.setUnitCost(product.getCost());
            line.setStockTaken(false);
            order.getOrderProducts().add(line);
        }
        checkStock(order);
        return iOrderRepository.save(order);
    }

    /** Aviso temprano; el descuento definitivo y atomico se hace al confirmar. */
    public void checkStock(Order order) {
        Map<Integer, BigDecimal> requested = new HashMap<>();
        order.getOrderProducts().forEach(line ->
                requested.merge(line.getProductId(), line.getQuantity(), BigDecimal::add));
        requested.forEach((productId, quantity) -> {
            Product product = iProductRepository.finById(productId);
            if (product.getStock() != null && quantity.compareTo(BigDecimal.valueOf(product.getStock())) > 0) {
                throw new OutOfStockException(
                        "No hay suficientes unidades de " + product.getName() + " (quedan " + product.getStock() + ")");
            }
        });
    }

    public Order findById(Integer id) {
        return iOrderRepository.findById(id);
    }

    public Iterable<Order> findAll() {
        return iOrderRepository.findAll();
    }

    public Iterable<Order> findByUserId(Integer userId) {
        return iOrderRepository.findByUserId(userId);
    }

    public Order findByPaypalPaymentId(String paymentId) {
        return iOrderRepository.findByPaypalPaymentId(paymentId);
    }

    public void assignPaypalPayment(Integer id, String paymentId) {
        iOrderRepository.updatePaypalPaymentId(id, paymentId);
    }

    public void updateState(Integer id, OrderState state) {
        iOrderRepository.updateStateById(id, state);
    }
}
