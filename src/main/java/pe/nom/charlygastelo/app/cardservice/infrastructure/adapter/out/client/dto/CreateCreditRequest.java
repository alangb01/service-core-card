package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CreateCreditRequest {
    private String customerId;
    private String productId;   // cardId
    private String type;        // CREDIT_CARD
    private BigDecimal limit;
}
