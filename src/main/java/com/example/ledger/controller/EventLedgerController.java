package com.example.ledger.controller;

import com.example.ledger.model.BalanceResponse;
import com.example.ledger.model.TransactionEvent;
import com.example.ledger.service.LedgerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping
public class EventLedgerController {

    @Autowired
    private LedgerService ledgerService;

    @PostMapping("/events")
    public ResponseEntity<TransactionEvent> createEvent(@Valid @RequestBody TransactionEvent event) {
        TransactionEvent savedEvent = ledgerService.processEvent(event);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedEvent);
    }

    @GetMapping("/events/{id}")
    public ResponseEntity<TransactionEvent> getEventById(@PathVariable String id) {
        return ledgerService.getEventById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/events")
    public ResponseEntity<?> getEventsByAccount(
            @RequestParam String account,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "false") boolean usePagination) {

        if (usePagination) {
            Page<TransactionEvent> paginatedResult = ledgerService.getEventsByAccountPaginated(account, PageRequest.of(page, size));
            return ResponseEntity.ok(paginatedResult);
        }

        List<TransactionEvent> events = ledgerService.getEventsByAccount(account);
        return ResponseEntity.ok(events);
    }

    @GetMapping("/accounts/{accountId}/balance")
    public ResponseEntity<BalanceResponse> getBalance(@PathVariable String accountId) {
        BigDecimal balance = ledgerService.computeBalance(accountId);
        return ResponseEntity.ok(new BalanceResponse(accountId, balance));
    }
}