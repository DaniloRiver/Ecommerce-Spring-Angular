package com.danilodev.ecommerce.backend.infraestructure.adapter;

import com.danilodev.ecommerce.backend.infraestructure.entity.ProductEntity;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

public interface IProductCrudRepository extends CrudRepository<ProductEntity, Integer> {
    /** Descuenta solo si alcanza; devuelve 0 si no hay suficientes. */
    @Modifying(flushAutomatically = true)
    @Query("UPDATE ProductEntity p SET p.stock = p.stock - :quantity WHERE p.id = :id AND p.stock >= :quantity")
    int takeStock(@Param("id") Integer id, @Param("quantity") int quantity);

    @Modifying(flushAutomatically = true)
    @Query("UPDATE ProductEntity p SET p.stock = p.stock + :quantity WHERE p.id = :id AND p.stock IS NOT NULL")
    int returnStock(@Param("id") Integer id, @Param("quantity") int quantity);
}
