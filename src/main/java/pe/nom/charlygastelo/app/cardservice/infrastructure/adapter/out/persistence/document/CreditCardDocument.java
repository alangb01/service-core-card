package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.document;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCardType;
import pe.nom.charlygastelo.app.cardservice.domain.model.CustomerType;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document("credit_cards")
public class CreditCardDocument {

    @Id
    private String id;

    private String customerId;
    private String creditId;

    @Indexed(unique = true)
    private String cardNumber;
    private String cvv;

    private String currency;
    private BigDecimal limit;
    private BigDecimal availableCredit;

    private CreditCardType type;

    private CardStatus status;

    private Instant createdAt;
    private Instant updatedAt;
}