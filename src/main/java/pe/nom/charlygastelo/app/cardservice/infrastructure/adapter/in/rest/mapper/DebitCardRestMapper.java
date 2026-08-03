package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.stereotype.Component;
import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.request.DebitCardCreateRequest;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.request.DebitCardUpdateRequest;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.response.DebitCardResponse;

import java.time.Instant;

@Component
public class DebitCardRestMapper {

    public DebitCardResponse toDebitCardResponse(DebitCard domain){
        return new DebitCardResponse(
            domain.getId(),
            domain.getCustomerId(),
            domain.getAccountId(),
            domain.getCardNumber(),
            domain.getStatus(),
            domain.getCreatedAt(),
            domain.getUpdatedAt()
        );
    }

    public DebitCard toDebitCardDomain(DebitCardCreateRequest request) {

        return DebitCard.builder()
                .customerId(request.customerId())
                .accountId(request.accountId())
                .currency(request.currency())
                .primary(false)
                .type(request.type())
                .status(CardStatus.ACTIVE)
                .createdAt(Instant.now())
                .build();
    }
    public DebitCard toDebitCardDomain(DebitCardUpdateRequest request) {

        return new DebitCard();
    }
}