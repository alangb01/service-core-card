package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
public class CreateCreditRequest {
    private String customerId;
    private String productId;   // cardId
    private String type;        // CREDIT_CARD
    private BigDecimal creditLimit;
    private BigDecimal balance;
    private BigDecimal insterestRate;
    private Integer installment;
    private Integer billingCycleDay;
}
