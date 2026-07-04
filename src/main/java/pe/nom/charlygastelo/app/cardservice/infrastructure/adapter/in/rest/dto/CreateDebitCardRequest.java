package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateDebitCardRequest(

        @NotBlank(message = "Customer ID is required.")
        String customerId,

        @NotBlank(message = "Account ID is required.")
        String accountId,

        @NotNull(message = "Primary flag is required.")
        Boolean primary

) {
}