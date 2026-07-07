package pe.nom.charlygastelo.app.cardservice.application.usecase.usecase;

import io.reactivex.rxjava3.core.Single;
import pe.nom.charlygastelo.app.cardservice.application.usecase.command.UpdateCreditCardCommand;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;

public interface UpdateCreditCardUseCase {
    Single<CreditCard> update(String id, UpdateCreditCardCommand request);
}