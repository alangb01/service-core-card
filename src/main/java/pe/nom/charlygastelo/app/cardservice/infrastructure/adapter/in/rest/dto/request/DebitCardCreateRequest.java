package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.request;

import jakarta.validation.constraints.NotBlank;

public record DebitCardCreateRequest(

        @NotBlank(message = "Customer ID is required.")
        String customerId,

        @NotBlank(message = "Account ID is required.")
        String accountId
) {
}