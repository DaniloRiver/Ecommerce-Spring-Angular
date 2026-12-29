package com.danilodev.ecommerce.backend.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record AccountingReport(List<Sale> sales, List<AccountingEntry> entries, List<Month> months,
                               BigDecimal salesTotal, BigDecimal otherIncome, BigDecimal costOfGoods,
                               BigDecimal expenses, int salesWithoutCost,
                               BigDecimal balance) {

    public record Sale(Integer orderId, LocalDateTime date, String customer, List<Line> lines, BigDecimal total,
                       BigDecimal cost, boolean costComplete) {
    }

    public record Line(String product, BigDecimal quantity, BigDecimal price) {
    }

    public record Month(String month, BigDecimal income, BigDecimal cost, BigDecimal expenses, BigDecimal balance) {
    }
}
