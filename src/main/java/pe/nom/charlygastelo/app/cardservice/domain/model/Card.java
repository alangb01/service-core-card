package pe.nom.charlygastelo.app.cardservice.domain.model;

import java.time.LocalDateTime;

public record Card(
        String id,
        String customerId,
        String accountId,
        String cardNumber,
        CardType type,
        CardStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public Card withStatus(CardStatus status) {
        return new Card(
                id,
                customerId,
                accountId,
                cardNumber,
                type,
                status,
                createdAt,
                LocalDateTime.now()
        );
    }

}