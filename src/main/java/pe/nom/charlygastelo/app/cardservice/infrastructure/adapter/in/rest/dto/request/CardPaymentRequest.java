package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.request;

public record CardPaymentRequest(
        String transactionType,
        Double amount,
        String currency,
        String merchant
) {
}
