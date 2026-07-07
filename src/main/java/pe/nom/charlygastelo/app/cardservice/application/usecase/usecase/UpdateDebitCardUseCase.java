package pe.nom.charlygastelo.app.cardservice.application.usecase.usecase;

import io.reactivex.rxjava3.core.Single;
import pe.nom.charlygastelo.app.cardservice.application.usecase.command.UpdateDebitCardCommand;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;

public interface UpdateDebitCardUseCase {
    Single<DebitCard> update(String id, UpdateDebitCardCommand request);
}