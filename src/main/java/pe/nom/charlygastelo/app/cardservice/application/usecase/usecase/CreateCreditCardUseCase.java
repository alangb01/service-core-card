package pe.nom.charlygastelo.app.cardservice.application.usecase.usecase;

import io.reactivex.rxjava3.core.Single;
import pe.nom.charlygastelo.app.cardservice.application.usecase.command.CreateCreditCardCommand;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;

public interface CreateCreditCardUseCase {
    Single<CreditCard> create(CreateCreditCardCommand request);
}