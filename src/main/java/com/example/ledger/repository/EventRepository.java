package com.example.ledger.repository;

import com.example.ledger.model.TransactionEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EventRepository extends JpaRepository<TransactionEvent, String> {

    // Ordered stream by eventTimestamp ensures chronological order despite insertion sequence
    List<TransactionEvent> findByAccountIdOrderByEventTimestampAsc(String accountId);

    // Bonus: Paginated version of event retrieval
    Page<TransactionEvent> findByAccountIdOrderByEventTimestampAsc(String accountId, Pageable pageable);

    // Dynamic state aggregation for extreme performance
    @Query("SELECT COALESCE(SUM(CASE WHEN e.type = 'CREDIT' THEN e.amount ELSE -e.amount END), 0) " +
            "FROM TransactionEvent e WHERE e.accountId = :accountId")
    java.math.BigDecimal computeBalanceByAccountId(@Param("accountId") String accountId);
}