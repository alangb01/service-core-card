package pe.nom.charlygastelo.app.cardservice.domain.port.usecase;

import io.reactivex.rxjava3.core.Single;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.CreditCardResponse;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.UpdateCreditCardRequest;

public interface UpdateCreditCardUseCase {
    Single<CreditCard> update(String id, CreditCard request);
}