package com.danilodev.ecommerce.backend.infraestructure.adapter;

import com.danilodev.ecommerce.backend.domain.exception.NotFoundException;
import com.danilodev.ecommerce.backend.domain.model.AccountingEntry;
import com.danilodev.ecommerce.backend.domain.port.IAccountingRepository;
import com.danilodev.ecommerce.backend.infraestructure.mapper.AccountingEntryMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public class AccountingCrudRepositoryImpl implements IAccountingRepository {
    private final IAccountingCrudRepository repository;
    private final AccountingEntryMapper mapper;

    public AccountingCrudRepositoryImpl(IAccountingCrudRepository repository, AccountingEntryMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public AccountingEntry save(AccountingEntry entry) {
        return mapper.toEntry(repository.save(mapper.toEntity(entry)));
    }

    @Override
    public List<AccountingEntry> findBetween(LocalDate from, LocalDate to) {
        return mapper.toEntries(repository.findByDateBetweenOrderByDateDescIdDesc(from, to));
    }

    @Override
    public void deleteById(Integer id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("Movimiento no encontrado: " + id);
        }
        repository.deleteById(id);
    }
}
