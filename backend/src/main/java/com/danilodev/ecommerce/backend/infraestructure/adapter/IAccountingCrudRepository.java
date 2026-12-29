package com.danilodev.ecommerce.backend.infraestructure.adapter;

import com.danilodev.ecommerce.backend.infraestructure.entity.AccountingEntryEntity;
import org.springframework.data.repository.CrudRepository;

import java.time.LocalDate;
import java.util.List;

public interface IAccountingCrudRepository extends CrudRepository<AccountingEntryEntity, Integer> {
    List<AccountingEntryEntity> findByDateBetweenOrderByDateDescIdDesc(LocalDate from, LocalDate to);
}
