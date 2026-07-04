package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.mapper;

import org.mapstruct.Mapper;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.*;

@Mapper(componentModel = "spring")
public interface CardRestMapper {
    DebitCardResponse toDebitCardResponse(DebitCard debitCard);
    CreditCardResponse toCreditCardResponse(CreditCard creditCard);

    DebitCard toDebitCard(CreateDebitCardRequest debitCardRequest);
    DebitCard toDebitCard(UpdateDebitCardRequest debitCardRequest);

    CreditCard toCreditCard(CreateCreditCardRequest creditCardRequest);
    CreditCard toCreditCard(UpdateCreditCardRequest creditCardRequest);
}