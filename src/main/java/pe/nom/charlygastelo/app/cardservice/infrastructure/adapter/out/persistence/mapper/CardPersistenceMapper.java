package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.mapper;

import org.springframework.stereotype.Component;
import pe.nom.charlygastelo.app.cardservice.domain.model.Card;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.CardDocument;

@Component
public class CardPersistenceMapper {

    public CardDocument toDocument(Card card) {
        return CardDocument.builder()
                .id(card.id())
                .customerId(card.customerId())
                .accountId(card.accountId())
                .cardNumber(card.cardNumber())
                .type(card.type())
                .status(card.status())
                .creditLimit(card.creditLimit())
                .availableCredit(card.availableCredit())
                .minCreditLimit(card.minCreditLimit())
                .maxCreditLimit(card.maxCreditLimit())
                .createdAt(card.createdAt())
                .updatedAt(card.updatedAt())
                .build();
    }

    public Card toDomain(CardDocument document) {
        return new Card(
                document.getId(),
                document.getCustomerId(),
                document.getAccountId(),
                document.getCardNumber(),
                document.getType(),
                document.getStatus(),
                document.getCreditLimit(),
                document.getAvailableCredit(),
                document.getMinCreditLimit(),
                document.getMaxCreditLimit(),
                document.getCreatedAt(),
                document.getUpdatedAt()
        );
    }
}