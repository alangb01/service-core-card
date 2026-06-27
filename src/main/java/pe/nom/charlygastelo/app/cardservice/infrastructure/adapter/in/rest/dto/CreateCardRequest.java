package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto;

public record CreateCardRequest(
        String customerId,
        String accountId,
        String cardNumber,
        String type
) {
}
