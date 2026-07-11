package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.mapper;

import org.springframework.stereotype.Component;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.document.CreditCardDocument;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.document.DebitCardDocument;

@Component
public class CardPersistenceMapper {

    public CreditCardDocument toDocument(CreditCard card) {
        return CreditCardDocument.builder()
                .id(card.getId())
                .customerId(card.getCustomerId())
                .creditId(card.getCreditId())
                .cardNumber(card.getCardNumber())
                .cvv(card.getCvv())
                .currency(card.getCurrency())
                .status(card.getStatus())
                .limit(card.getLimit())
                .type(card.getType())
                .availableCredit(card.getAvailableCredit())
                .createdAt(card.getCreatedAt())
                .updatedAt(card.getUpdatedAt())
                .build();
    }

    public CreditCard toDomain(CreditCardDocument document) {
        return new CreditCard(
                document.getId(),
                document.getCustomerId(),
                document.getCreditId(),
                document.getCardNumber(),
                document.getCvv(),
                document.getStatus(),
                document.getCurrency(),
                document.getLimit(),
                document.getAvailableCredit(),
                document.getType(),
                document.getCreatedAt(),
                document.getUpdatedAt()
        );
    }

    public DebitCardDocument toDocument(DebitCard card) {
        return DebitCardDocument.builder()
                .id(card.getId())
                .customerId(card.getCustomerId())
                .accountId(card.getAccountId())
                .cardNumber(card.getCardNumber())
                .cvv(card.getCvv())
                .currency(card.getCurrency())
                .status(card.getStatus())
                .primary(card.getPrimary())
                .type(card.getType())
                .createdAt(card.getCreatedAt())
                .updatedAt(card.getUpdatedAt())
                .build();
    }

    public DebitCard toDomain(DebitCardDocument document) {

        return DebitCard.builder()
                .id(document.getId())
                .customerId(document.getCustomerId())
                .accountId(document.getAccountId())
                .cardNumber(document.getCardNumber())
                .cvv(document.getCvv())
                .currency(document.getCurrency())
                .primary(document.getPrimary())
                .type(document.getType())
                .status(document.getStatus())
                .createdAt(document.getCreatedAt())
                .updatedAt(document.getUpdatedAt())
                .build();
    }

}