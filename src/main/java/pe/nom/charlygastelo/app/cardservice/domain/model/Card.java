package pe.nom.charlygastelo.app.cardservice.domain.model;

import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;
import pe.nom.charlygastelo.app.cardservice.domain.model.CardType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Card(
        String id,
        String customerId,
        String accountId,        // null si es tarjeta de crédito
        String cardNumber,
        CardType type,           // CREDIT | DEBIT
        CardStatus status,
        BigDecimal creditLimit,  // solo para CREDIT
        BigDecimal availableCredit,
        BigDecimal minCreditLimit,
        BigDecimal maxCreditLimit,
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
                creditLimit,
                availableCredit,
                minCreditLimit,
                maxCreditLimit,
                createdAt,
                LocalDateTime.now()
        );
    }

    public Card withAvailableCredit(BigDecimal newAvailable) {
        return new Card(
                id,
                customerId,
                accountId,
                cardNumber,
                type,
                status,
                creditLimit,
                newAvailable,
                minCreditLimit,
                maxCreditLimit,
                createdAt,
                LocalDateTime.now()
        );
    }
}
