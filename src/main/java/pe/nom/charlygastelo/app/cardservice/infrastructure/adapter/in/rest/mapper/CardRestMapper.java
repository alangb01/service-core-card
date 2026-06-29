package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.mapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;
import pe.nom.charlygastelo.app.cardservice.domain.model.*;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.*;

@Component
public class CardRestMapper {

    public Card toDomain(CreateCardRequest request) {
        CardType type = CardType.valueOf(request.type());

        BigDecimal creditLimit = type == CardType.CREDIT
                ? request.creditLimit()
                : null;

        BigDecimal availableCredit = type == CardType.CREDIT
                ? request.creditLimit()
                : null;

        BigDecimal minCreditLimit = type == CardType.CREDIT
                ? request.minCreditLimit()
                : null;

        BigDecimal maxCreditLimit = type == CardType.CREDIT
                ? request.maxCreditLimit()
                : null;

        return new Card(
                null,
                request.customerId(),
                request.accountId(),
                request.cardNumber(),
                type,
                CardStatus.ACTIVE,
                creditLimit,
                availableCredit,
                minCreditLimit,
                maxCreditLimit,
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
                model.creditLimit(),
                model.availableCredit(),
                model.minCreditLimit(),
                model.maxCreditLimit(),
                model.createdAt(),
                model.updatedAt()
        );
    }
}