package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;

public record CreateCardRequest(

        @NotBlank
        String customerId,

        String accountId,

        @NotBlank
        String cardNumber,

        @NotBlank
        String type,

        BigDecimal creditLimit,

        BigDecimal minCreditLimit,

        BigDecimal maxCreditLimit

) {
}