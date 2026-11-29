package com.distrilink.order.dto;

import com.distrilink.order.model.OrderStatus;
import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderRequest(
        @JsonAlias("clienteId")
        @NotNull(message = "customerId es obligatorio")
        @Positive(message = "customerId debe ser positivo")
        Long customerId,

        @JsonAlias("distribuidorId")
        @NotNull(message = "distributorId es obligatorio")
        @Positive(message = "distributorId debe ser positivo")
        Long distributorId,

        @JsonAlias("fecha")
        @NotNull(message = "createdAt es obligatorio")
        LocalDateTime createdAt,

        @JsonAlias("estado")
        @NotNull(message = "status es obligatorio")
        OrderStatus status,

        @NotNull(message = "total es obligatorio")
        @Positive(message = "total debe ser positivo")
        @Digits(integer = 8, fraction = 2, message = "total admite hasta 8 enteros y 2 decimales")
        BigDecimal total
) {
}
