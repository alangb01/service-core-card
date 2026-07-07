package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.mapper;

import org.mapstruct.Mapper;
import pe.nom.charlygastelo.app.cardservice.application.usecase.command.CreateCreditCardCommand;
import pe.nom.charlygastelo.app.cardservice.application.usecase.command.UpdateCreditCardCommand;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.request.CreditCardCreateRequest;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.request.CreditCardUpdateRequest;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.response.CreditCardResponse;

@Mapper(componentModel = "spring")
public interface CreditCardRestMapper {

    // Domain → Response
    CreditCardResponse toCreditCardResponse(CreditCard creditCard);


    // DTO → Command
    CreateCreditCardCommand toCreateCreditCardCommand(CreditCardCreateRequest request);

    UpdateCreditCardCommand toUpdateCreditCardCommand(CreditCardUpdateRequest request);

}
