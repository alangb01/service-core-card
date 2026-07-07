package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.mapper;

import org.mapstruct.Mapper;
import pe.nom.charlygastelo.app.cardservice.application.usecase.command.CreateDebitCardCommand;
import pe.nom.charlygastelo.app.cardservice.application.usecase.command.UpdateDebitCardCommand;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.request.DebitCardCreateRequest;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.request.DebitCardUpdateRequest;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.response.DebitCardResponse;

@Mapper(componentModel = "spring")
public interface DebitCardRestMapper {
    DebitCardResponse toDebitCardResponse(DebitCard debitCard);

    CreateDebitCardCommand toCreateDebitCardCommand(DebitCardCreateRequest request);
    UpdateDebitCardCommand toUpdateDebitCardCommand(DebitCardUpdateRequest request);

}
