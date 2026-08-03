package pe.nom.charlygastelo.app.cardservice.application.usecase.usecase;

import io.reactivex.rxjava3.core.Completable;

public interface DeleteCreditCardUseCase {
    Completable delete(String id);
}