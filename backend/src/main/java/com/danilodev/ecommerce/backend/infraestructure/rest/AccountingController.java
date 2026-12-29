package com.danilodev.ecommerce.backend.infraestructure.rest;

import com.danilodev.ecommerce.backend.application.AccountingService;
import com.danilodev.ecommerce.backend.domain.model.AccountingEntry;
import com.danilodev.ecommerce.backend.domain.model.AccountingReport;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/** Solo ADMIN (regla /api/v1/admin/** de SecurityConfig). */
@RestController
@RequestMapping("/api/v1/admin/accounting")
public class AccountingController {
    private final AccountingService accountingService;

    public AccountingController(AccountingService accountingService) {
        this.accountingService = accountingService;
    }

    @GetMapping("/report")
    public AccountingReport report(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                   @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return accountingService.report(from, to);
    }

    @PostMapping("/entries")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountingEntry add(@RequestBody AccountingEntry entry) {
        return accountingService.addEntry(entry);
    }

    @DeleteMapping("/entries/{id}")
    public void delete(@PathVariable Integer id) {
        accountingService.deleteEntry(id);
    }
}
