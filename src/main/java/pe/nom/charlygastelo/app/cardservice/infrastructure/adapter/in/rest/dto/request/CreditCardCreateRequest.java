package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreditCardCreateRequest(
        @NotBlank(message = "Customer ID is required.")
        String customerId,

        @NotBlank(message = "Credit ID is required.")
        String creditId
) {
}