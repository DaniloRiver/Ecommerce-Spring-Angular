package com.danilodev.ecommerce.backend.infraestructure.mapper;

import com.danilodev.ecommerce.backend.domain.model.AccountingEntry;
import com.danilodev.ecommerce.backend.infraestructure.entity.AccountingEntryEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AccountingEntryMapper {
    AccountingEntry toEntry(AccountingEntryEntity entity);
    List<AccountingEntry> toEntries(List<AccountingEntryEntity> entities);
    AccountingEntryEntity toEntity(AccountingEntry entry);
}
