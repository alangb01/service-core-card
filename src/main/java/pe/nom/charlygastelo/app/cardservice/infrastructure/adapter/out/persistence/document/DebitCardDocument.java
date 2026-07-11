package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCardType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document("debit_cards")
public class DebitCardDocument {

    @Id
    private String id;
    private String customerId;
    private String accountId;
    @Indexed(unique = true)
    private String cardNumber;
    private String cvv;
    private String currency;
    private Boolean primary;
    private DebitCardType type;
    private CardStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}