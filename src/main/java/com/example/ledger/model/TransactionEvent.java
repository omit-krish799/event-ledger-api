package com.example.ledger.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

@Entity
@Table(name = "events", indexes = {
        @Index(name = "idx_account_timestamp", columnList = "accountId, eventTimestamp")
})
public class TransactionEvent {

    @Id
    @NotBlank(message = "eventId is required")
    @Column(unique = true, nullable = false)
    private String eventId;

    @NotBlank(message = "accountId is required")
    @Column(nullable = false)
    private String accountId;

    @NotNull(message = "type is required")
    @Enumerated(EnumType.STRING)
    private TransactionType type;

    @NotNull(message = "amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @NotBlank(message = "currency is required")
    @Column(nullable = false)
    private String currency;

    @NotNull(message = "eventTimestamp is required")
    @Column(nullable = false)
    private Instant eventTimestamp;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "event_metadata", joinColumns = @JoinColumn(name = "event_id"))
    @MapKeyColumn(name = "meta_key")
    @Column(name = "meta_value")
    private Map<String, String> metadata;

    // Standard No-Args Constructor required by JPA
    public TransactionEvent() {}

    // Private constructor for the Builder
    private TransactionEvent(Builder builder) {
        this.eventId = builder.eventId;
        this.accountId = builder.accountId;
        this.type = builder.type;
        this.amount = builder.amount;
        this.currency = builder.currency;
        this.eventTimestamp = builder.eventTimestamp;
        this.metadata = builder.metadata;
    }

    // Getters (Required for Jackson JSON serialization and JPA)
    public String getEventId() { return eventId; }
    public String getAccountId() { return accountId; }
    public TransactionType getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public Instant getEventTimestamp() { return eventTimestamp; }
    public Map<String, String> getMetadata() { return metadata; }

    // Static method to initiate the builder
    public static Builder builder() {
        return new Builder();
    }

    // Nested Builder Class
    public static class Builder {
        private String eventId;
        private String accountId;
        private TransactionType type;
        private BigDecimal amount;
        private String currency;
        private Instant eventTimestamp;
        private Map<String, String> metadata;

        public Builder eventId(String eventId) {
            this.eventId = eventId;
            return this;
        }

        public Builder accountId(String accountId) {
            this.accountId = accountId;
            return this;
        }

        public Builder type(TransactionType type) {
            this.type = type;
            return this;
        }

        public Builder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }

        public Builder currency(String currency) {
            this.currency = currency;
            return this;
        }

        public Builder eventTimestamp(Instant eventTimestamp) {
            this.eventTimestamp = eventTimestamp;
            return this;
        }

        public Builder metadata(Map<String, String> metadata) {
            this.metadata = metadata;
            return this;
        }

        public TransactionEvent build() {
            return new TransactionEvent(this);
        }
    }
}