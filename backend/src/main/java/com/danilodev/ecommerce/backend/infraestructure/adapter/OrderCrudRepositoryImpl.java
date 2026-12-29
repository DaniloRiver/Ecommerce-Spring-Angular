package com.danilodev.ecommerce.backend.infraestructure.adapter;

import com.danilodev.ecommerce.backend.domain.exception.NotFoundException;
import com.danilodev.ecommerce.backend.domain.exception.OutOfStockException;
import com.danilodev.ecommerce.backend.infraestructure.entity.OrderProductEntity;
import com.danilodev.ecommerce.backend.infraestructure.entity.ProductEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.transaction.annotation.Transactional;
import com.danilodev.ecommerce.backend.domain.model.Order;
import com.danilodev.ecommerce.backend.domain.model.OrderState;
import com.danilodev.ecommerce.backend.domain.port.IOrderRepository;
import com.danilodev.ecommerce.backend.infraestructure.entity.OrderEntity;
import com.danilodev.ecommerce.backend.infraestructure.entity.UserEntity;
import com.danilodev.ecommerce.backend.infraestructure.mapper.OrderMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public class OrderCrudRepositoryImpl implements IOrderRepository {

    private final IOrderCrudRepository iOrderCrudRepository;
    private final OrderMapper orderMapper;
    private final IProductCrudRepository iProductCrudRepository;
    private final EntityManager entityManager;

    public OrderCrudRepositoryImpl(IOrderCrudRepository iOrderCrudRepository, OrderMapper orderMapper,
                                   IProductCrudRepository iProductCrudRepository, EntityManager entityManager) {
        this.iProductCrudRepository = iProductCrudRepository;
        this.entityManager = entityManager;
        this.iOrderCrudRepository = iOrderCrudRepository;
        this.orderMapper = orderMapper;
    }

    @Override
    public Order save(Order order) {
        OrderEntity orderEntity = orderMapper.toOrderEntity(order);
        orderEntity.getOrderProducts().forEach(
                orderProductEntity -> orderProductEntity.setOrderEntity(orderEntity)
        );
        return orderMapper.toOrder(iOrderCrudRepository.save(orderEntity));
    }

    @Override
    public Order findById(Integer id) {
        return orderMapper.toOrder(iOrderCrudRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Pedido no encontrado: " + id)
        ));
    }

    @Override
    public Iterable<Order> findAll() {
        return orderMapper.toOrderList(iOrderCrudRepository.findAll());
    }

    @Override
    public Iterable<Order> findByUserId(Integer userId) {
        UserEntity userEntity = new UserEntity();
        userEntity.setId(userId);
        return orderMapper.toOrderList(iOrderCrudRepository.findByUserEntity(userEntity));
    }

    @Override
    public Order findByPaypalPaymentId(String paymentId) {
        return orderMapper.toOrder(iOrderCrudRepository.findByPaypalPaymentId(paymentId).orElseThrow(
                () -> new NotFoundException("No hay pedido para el pago " + paymentId)
        ));
    }

    @Override
    public void updatePaypalPaymentId(Integer id, String paymentId) {
        if (iOrderCrudRepository.updatePaypalPaymentId(id, paymentId) == 0) {
            throw new NotFoundException("Pedido no encontrado: " + id);
        }
    }

    /** Cambia el estado y ajusta las existencias en la misma transaccion. */
    @Override
    @Transactional
    public void updateStateById(Integer id, OrderState state) {
        OrderEntity order = iOrderCrudRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Pedido no encontrado: " + id));
        // Bloquea y relee: otra peticion pudo haberlo confirmado ya
        entityManager.refresh(order, LockModeType.PESSIMISTIC_WRITE);
        if (order.getOrderState() == state) {
            return;
        }
        if (state == OrderState.CONFIRMED) {
            order.getOrderProducts().forEach(this::takeStock);
            order.setConfirmedAt(LocalDateTime.now());
        } else {
            order.getOrderProducts().forEach(this::returnStock);
            order.setConfirmedAt(null);
        }
        order.setOrderState(state);
    }

    private void takeStock(OrderProductEntity line) {
        ProductEntity product = iProductCrudRepository.findById(line.getProductId()).orElse(null);
        if (product == null || product.getStock() == null) {
            return;
        }
        if (iProductCrudRepository.takeStock(product.getId(), line.getQuantity().intValueExact()) == 0) {
            throw new OutOfStockException("No hay suficientes unidades de " + product.getName());
        }
        line.setStockTaken(true);
    }

    private void returnStock(OrderProductEntity line) {
        if (Boolean.TRUE.equals(line.getStockTaken())) {
            iProductCrudRepository.returnStock(line.getProductId(), line.getQuantity().intValueExact());
            line.setStockTaken(false);
        }
    }
}
