package com.danilodev.ecommerce.backend.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Movimiento registrado a mano: un gasto u otro ingreso fuera de la tienda. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountingEntry {
    private Integer id;
    private LocalDate date;
    private EntryType type;
    private String concept;
    private BigDecimal amount;
}
