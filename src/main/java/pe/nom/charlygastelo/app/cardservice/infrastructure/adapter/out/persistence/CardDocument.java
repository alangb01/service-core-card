package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;
import pe.nom.charlygastelo.app.cardservice.domain.model.CardType;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document("cards")
public class CardDocument {

    @Id
    private String id;

    private String customerId;
    private String accountId;

    @Indexed(unique = true)
    private String cardNumber;

    private CardType type;
    private CardStatus status;

    private BigDecimal creditLimit;
    private BigDecimal availableCredit;
    private BigDecimal minCreditLimit;
    private BigDecimal maxCreditLimit;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}