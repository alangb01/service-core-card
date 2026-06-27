package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence;

import java.time.LocalDateTime;


import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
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
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
