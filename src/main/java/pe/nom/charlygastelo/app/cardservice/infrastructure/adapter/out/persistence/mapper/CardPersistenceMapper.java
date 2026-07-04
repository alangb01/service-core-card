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
                .cardNumber(card.getCardNumber())
                .status(card.getStatus())
                .createdAt(card.getCreatedAt())
                .updatedAt(card.getUpdatedAt())
                .build();
    }

    public CreditCard toDomain(CreditCardDocument document) {
        return new CreditCard(
        );
    }

    public DebitCardDocument toDocument(DebitCard card) {
        return DebitCardDocument.builder()
                .id(card.getId())
                .customerId(card.getCustomerId())
                .cardNumber(card.getCardNumber())
                .status(card.getStatus())
                .createdAt(card.getCreatedAt())
                .updatedAt(card.getUpdatedAt())
                .build();
    }

    public DebitCard toDomain(DebitCardDocument document) {
        return new DebitCard(
        );
    }

}