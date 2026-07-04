package pe.nom.charlygastelo.app.cardservice.domain.port.usecase;

import io.reactivex.rxjava3.core.Single;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.CreateCreditCardRequest;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.CreditCardResponse;

public interface CreateCreditCardUseCase {
    Single<CreditCard> create(CreditCard request);
}