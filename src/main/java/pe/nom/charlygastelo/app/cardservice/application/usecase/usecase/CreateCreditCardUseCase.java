package pe.nom.charlygastelo.app.cardservice.application.usecase.usecase;

import io.reactivex.rxjava3.core.Single;
import pe.nom.charlygastelo.app.cardservice.application.usecase.command.CreateCreditCardCommand;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;

public interface CreateCreditCardUseCase {
    Single<CreditCard> execute(CreditCard useCase, String token);
}