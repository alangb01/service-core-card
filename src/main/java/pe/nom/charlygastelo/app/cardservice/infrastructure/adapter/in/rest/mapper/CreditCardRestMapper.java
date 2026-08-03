package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.mapper;

import org.springframework.stereotype.Component;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.request.CreditCardCreateRequest;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.request.CreditCardUpdateRequest;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.response.CreditCardResponse;

@Component
public class CreditCardRestMapper {

    public CreditCardResponse toCreditCardResponse(CreditCard domain){
        return new CreditCardResponse(
                domain.getId(),
                domain.getCustomerId(),
                domain.getCreditId(),
                domain.getCardNumber(),
                domain.getType(),
                domain.getStatus(),
                domain.getCreatedAt(),
                domain.getUpdatedAt()
            );
    }

    public CreditCard toCreditCardDomain(CreditCardCreateRequest request) {
        return CreditCard.builder()
                .customerId(request.customerId())
                .currency(request.currency())
                .limit(request.limit())
                .type(request.type())
                .build();
    }

    public  CreditCard toCreditCardDomain(CreditCardUpdateRequest request) {
        return new CreditCard(

            );
    }
}