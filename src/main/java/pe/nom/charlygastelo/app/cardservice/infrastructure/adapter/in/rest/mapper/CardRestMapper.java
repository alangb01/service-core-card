package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.mapper;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import pe.nom.charlygastelo.app.cardservice.domain.model.Card;
import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;
import pe.nom.charlygastelo.app.cardservice.domain.model.CardType;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.CardResponse;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.CreateCardRequest;

@Component
public class CardRestMapper {
    public Card toDomain(CreateCardRequest request) {
        return new Card(
                null,
                request.customerId(),
                request.accountId(),
                request.cardNumber(),
                CardType.valueOf(request.type()),
                CardStatus.ACTIVE,
                LocalDateTime.now(),
                null
        );

    }

    public CardResponse toResponse(Card model) {
        return new CardResponse(
                model.id(),
                model.customerId(),
                model.accountId(),
                model.cardNumber(),
                model.type().name(),
                model.status().name(),
                model.createdAt(),
                model.updatedAt()
        );
    }
}
