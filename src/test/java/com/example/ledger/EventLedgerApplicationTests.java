package com.example.ledger;

import com.example.ledger.model.TransactionEvent;
import com.example.ledger.model.TransactionType;
import com.example.ledger.repository.EventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class EventLedgerApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        eventRepository.deleteAll();
    }

    @Test
    void testInputValidationFails() throws Exception {
        TransactionEvent invalidEvent = TransactionEvent.builder()
                .eventId("") // Invalid
                .accountId("acct-1")
                .type(TransactionType.CREDIT)
                .amount(new BigDecimal("-10.00")) // Invalid
                .currency("USD")
                .eventTimestamp(Instant.now())
                .build();

        mockMvc.perform(post("/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidEvent)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testIdempotencyAndOutOrOrderCalculations() throws Exception {
        Instant time1 = Instant.parse("2026-05-15T10:00:00Z");
        Instant time2 = Instant.parse("2026-05-15T11:00:00Z");

        TransactionEvent laterEvent = TransactionEvent.builder()
                .eventId("evt-002")
                .accountId("acct-123")
                .type(TransactionType.DEBIT)
                .amount(new BigDecimal("50.00"))
                .currency("USD")
                .eventTimestamp(time2)
                .build();

        TransactionEvent earlierEvent = TransactionEvent.builder()
                .eventId("evt-001")
                .accountId("acct-123")
                .type(TransactionType.CREDIT)
                .amount(new BigDecimal("150.00"))
                .currency("USD")
                .eventTimestamp(time1)
                .build();

        // 1. Send the LATER event first
        mockMvc.perform(post("/events").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(laterEvent))).andExpect(status().isCreated());

        // 2. Send the EARLIER event second (Out of order)
        mockMvc.perform(post("/events").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(earlierEvent))).andExpect(status().isCreated());

        // 3. Duplicate delivery attempt (Idempotency verification)
        mockMvc.perform(post("/events").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(earlierEvent)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventId", is("evt-001")));

        // 4. Verify chronological response ordering
        mockMvc.perform(get("/events?account=acct-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].eventId", is("evt-001"))) // chronological mapping
                .andExpect(jsonPath("$[1].eventId", is("evt-002")));

        // 5. Verify absolute running ledger balance (150 - 50 = 100)
        mockMvc.perform(get("/accounts/acct-123/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(100.00)));
    }

    @Test
    void testConcurrentPostIdempotency() throws InterruptedException {
        TransactionEvent event = TransactionEvent.builder()
                .eventId("concurrent-evt")
                .accountId("acct-999")
                .type(TransactionType.CREDIT)
                .amount(new BigDecimal("100.00"))
                .currency("USD")
                .eventTimestamp(Instant.now())
                .build();

        int threads = 4;
        ExecutorService service = Executors.newFixedThreadPool(threads);

        for (int i = 0; i < threads; i++) {
            service.submit(() -> {
                try {
                    mockMvc.perform(post("/events")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(event)));
                } catch (Exception ignored) {}
            });
        }

        service.shutdown();
        service.awaitTermination(5, TimeUnit.SECONDS);

        // Ensure database only saved 1 row despite concurrent load
        assertEquals(1, eventRepository.count());
    }
}