package com.example.ledger.service;

import com.example.ledger.exception.DuplicateEventException;
import com.example.ledger.model.TransactionEvent;
import com.example.ledger.repository.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class LedgerService {

    @Autowired
    private EventRepository eventRepository;


    public TransactionEvent processEvent(TransactionEvent event) {
        // Idempotency Pre-check
        Optional<TransactionEvent> existing = eventRepository.findById(event.getEventId());
        if (existing.isPresent()) {
            throw new DuplicateEventException(existing.get());
        }

        try {
            return eventRepository.saveAndFlush(event);
        } catch (DataIntegrityViolationException ex) {
            // Concurrency Guard: Catch unexpected parallel race-conditions
            TransactionEvent concurrentEvent = eventRepository.findById(event.getEventId())
                    .orElseThrow(() -> ex);
            throw new DuplicateEventException(concurrentEvent);
        }
    }

    public Optional<TransactionEvent> getEventById(String id) {
        return eventRepository.findById(id);
    }

    public List<TransactionEvent> getEventsByAccount(String accountId) {
        return eventRepository.findByAccountIdOrderByEventTimestampAsc(accountId);
    }

    // Bonus: Pagination Support
    public Page<TransactionEvent> getEventsByAccountPaginated(String accountId, Pageable pageable) {
        return eventRepository.findByAccountIdOrderByEventTimestampAsc(accountId, pageable);
    }

    public BigDecimal computeBalance(String accountId) {
        return eventRepository.computeBalanceByAccountId(accountId);
    }
}