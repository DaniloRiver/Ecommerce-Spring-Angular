package com.danilodev.ecommerce.backend.domain.port;

import com.danilodev.ecommerce.backend.domain.model.AccountingEntry;

import java.time.LocalDate;
import java.util.List;

public interface IAccountingRepository {
    AccountingEntry save(AccountingEntry entry);
    List<AccountingEntry> findBetween(LocalDate from, LocalDate to);
    void deleteById(Integer id);
}
