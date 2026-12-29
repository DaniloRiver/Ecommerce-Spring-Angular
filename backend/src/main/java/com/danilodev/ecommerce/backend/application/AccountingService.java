package com.danilodev.ecommerce.backend.application;

import com.danilodev.ecommerce.backend.domain.exception.NotFoundException;
import com.danilodev.ecommerce.backend.domain.model.*;
import com.danilodev.ecommerce.backend.domain.model.AccountingReport.Line;
import com.danilodev.ecommerce.backend.domain.model.AccountingReport.Month;
import com.danilodev.ecommerce.backend.domain.model.AccountingReport.Sale;
import com.danilodev.ecommerce.backend.domain.port.IAccountingRepository;
import com.danilodev.ecommerce.backend.domain.port.IOrderRepository;
import com.danilodev.ecommerce.backend.domain.port.IProductRepository;
import com.danilodev.ecommerce.backend.domain.port.IUserRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;

/** Las ventas salen de los pedidos confirmados; no se copian a otra tabla. */
public class AccountingService {
    private final IAccountingRepository accounting;
    private final IOrderRepository orders;
    private final IUserRepository users;
    private final IProductRepository products;

    public AccountingService(IAccountingRepository accounting, IOrderRepository orders,
                             IUserRepository users, IProductRepository products) {
        this.accounting = accounting;
        this.orders = orders;
        this.users = users;
        this.products = products;
    }

    public AccountingReport report(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("La fecha inicial es posterior a la final");
        }
        List<Sale> sales = sales(from, to);
        List<AccountingEntry> entries = accounting.findBetween(from, to);

        // [0] ingresos, [1] gastos, [2] costo de lo vendido
        Map<YearMonth, BigDecimal[]> months = new TreeMap<>(Comparator.reverseOrder());
        BigDecimal salesTotal = BigDecimal.ZERO;
        BigDecimal otherIncome = BigDecimal.ZERO;
        BigDecimal expenses = BigDecimal.ZERO;
        BigDecimal costOfGoods = BigDecimal.ZERO;
        int salesWithoutCost = 0;
        for (Sale sale : sales) {
            salesTotal = salesTotal.add(sale.total());
            add(months, YearMonth.from(sale.date()), 0, sale.total());
            costOfGoods = costOfGoods.add(sale.cost());
            add(months, YearMonth.from(sale.date()), 2, sale.cost());
            if (!sale.costComplete()) {
                salesWithoutCost++;
            }
        }
        for (AccountingEntry entry : entries) {
            boolean income = entry.getType() == EntryType.INCOME;
            if (income) {
                otherIncome = otherIncome.add(entry.getAmount());
            } else {
                expenses = expenses.add(entry.getAmount());
            }
            add(months, YearMonth.from(entry.getDate()), income ? 0 : 1, entry.getAmount());
        }
        List<Month> monthly = months.entrySet().stream()
                .map(m -> new Month(m.getKey().toString(), m.getValue()[0], m.getValue()[2], m.getValue()[1],
                        m.getValue()[0].subtract(m.getValue()[2]).subtract(m.getValue()[1])))
                .toList();
        return new AccountingReport(sales, entries, monthly, salesTotal, otherIncome, costOfGoods, expenses,
                salesWithoutCost, salesTotal.add(otherIncome).subtract(costOfGoods).subtract(expenses));
    }

    public AccountingEntry addEntry(AccountingEntry entry) {
        if (entry.getDate() == null || entry.getType() == null
                || entry.getConcept() == null || entry.getConcept().isBlank() || entry.getConcept().length() > 200
                || entry.getAmount() == null || entry.getAmount().signum() <= 0
                || entry.getAmount().stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Fecha, tipo, concepto y un importe mayor que cero son obligatorios");
        }
        entry.setId(null);
        return accounting.save(entry);
    }

    public void deleteEntry(Integer id) {
        accounting.deleteById(id);
    }

    private List<Sale> sales(LocalDate from, LocalDate to) {
        Map<Integer, String> customers = new HashMap<>();
        Map<Integer, String> productNames = new HashMap<>();
        List<Sale> sales = new ArrayList<>();
        for (Order order : orders.findAll()) {
            // Los pedidos anteriores a confirmedAt usan la fecha de creacion
            LocalDateTime date = order.getConfirmedAt() != null ? order.getConfirmedAt() : order.getDateCreated();
            if (order.getOrderState() != OrderState.CONFIRMED || date == null
                    || date.toLocalDate().isBefore(from) || date.toLocalDate().isAfter(to)) {
                continue;
            }
            List<Line> lines = order.getOrderProducts().stream()
                    .map(line -> new Line(
                            line.getProductName() != null ? line.getProductName()
                                    : productNames.computeIfAbsent(line.getProductId(), this::productName),
                            line.getQuantity(), line.getPrice()))
                    .toList();
            String customer = order.getUserId() == null ? "" : customers.computeIfAbsent(order.getUserId(), this::email);
            BigDecimal cost = order.getOrderProducts().stream()
                    .filter(line -> line.getUnitCost() != null)
                    .map(line -> line.getUnitCost().multiply(line.getQuantity()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            boolean costComplete = order.getOrderProducts().stream().allMatch(line -> line.getUnitCost() != null);
            sales.add(new Sale(order.getId(), date, customer, lines, order.getTotalOrderPrice(), cost, costComplete));
        }
        sales.sort(Comparator.comparing(Sale::date).reversed());
        return sales;
    }

    private String email(Integer userId) {
        return users.findById(userId).getEmail();
    }

    private String productName(Integer productId) {
        try {
            return products.finById(productId).getName();
        } catch (NotFoundException e) {
            return "Producto " + productId;
        }
    }

    private void add(Map<YearMonth, BigDecimal[]> months, YearMonth month, int column, BigDecimal amount) {
        BigDecimal[] totals = months.computeIfAbsent(month, m -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO});
        totals[column] = totals[column].add(amount);
    }
}
