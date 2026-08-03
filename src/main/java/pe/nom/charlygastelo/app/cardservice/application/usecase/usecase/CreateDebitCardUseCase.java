package pe.nom.charlygastelo.app.cardservice.application.usecase.usecase;

import io.reactivex.rxjava3.core.Single;
import pe.nom.charlygastelo.app.cardservice.application.usecase.command.CreateDebitCardCommand;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;

public interface CreateDebitCardUseCase {
    Single<DebitCard> execute(DebitCard card, String token);
}