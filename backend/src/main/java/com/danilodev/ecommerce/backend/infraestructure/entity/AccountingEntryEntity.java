package com.danilodev.ecommerce.backend.infraestructure.entity;

import com.danilodev.ecommerce.backend.domain.model.EntryType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "accounting_entries")
@Data
@NoArgsConstructor
public class AccountingEntryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private LocalDate date;
    @Enumerated(EnumType.STRING)
    private EntryType type;
    private String concept;
    private BigDecimal amount;
}
