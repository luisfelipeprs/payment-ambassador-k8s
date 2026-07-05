package org.silva;

import io.micronaut.serde.annotation.Serdeable;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Serdeable
public record Payment(
        UUID id_pagamento,
        BigDecimal amount,
        String currency,
        String descricao,
        PaymentStatus status,
        Instant createdAt
){ }
