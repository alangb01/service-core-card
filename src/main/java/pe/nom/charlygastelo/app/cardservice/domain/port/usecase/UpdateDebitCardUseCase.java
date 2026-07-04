package pe.nom.charlygastelo.app.cardservice.domain.port.usecase;

import io.reactivex.rxjava3.core.Single;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.DebitCardResponse;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.UpdateDebitCardRequest;

public interface UpdateDebitCardUseCase {
    Single<DebitCard> update(String id, DebitCard request);
}