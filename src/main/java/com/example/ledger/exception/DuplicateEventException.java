package com.example.ledger.exception;

import com.example.ledger.model.TransactionEvent;
import lombok.Getter;

@Getter
public class DuplicateEventException extends RuntimeException {
    private final TransactionEvent originalEvent;

    public DuplicateEventException(TransactionEvent originalEvent) {
        super("Duplicate event identified");
        this.originalEvent = originalEvent;
    }

    public TransactionEvent getOriginalEvent() {
        return originalEvent;
    }
}