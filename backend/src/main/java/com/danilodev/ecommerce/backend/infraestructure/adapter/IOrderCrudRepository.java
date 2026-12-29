package com.danilodev.ecommerce.backend.infraestructure.adapter;

import com.danilodev.ecommerce.backend.infraestructure.entity.OrderEntity;
import com.danilodev.ecommerce.backend.infraestructure.entity.UserEntity;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface IOrderCrudRepository extends CrudRepository<OrderEntity, Integer> {
    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("UPDATE OrderEntity o SET o.paypalPaymentId=:paymentId WHERE o.id=:id")
    int updatePaypalPaymentId(@Param("id") Integer id, @Param("paymentId") String paymentId);

    Iterable<OrderEntity> findByUserEntity(UserEntity userEntity);

    Optional<OrderEntity> findByPaypalPaymentId(String paypalPaymentId);
}
