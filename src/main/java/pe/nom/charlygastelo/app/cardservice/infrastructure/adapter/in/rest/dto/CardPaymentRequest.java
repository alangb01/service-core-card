package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto;

public record CardPaymentRequest(
        String transactionType,
        Double amount,
        String currency,
        String merchant
) {
}
