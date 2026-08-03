package pe.nom.charlygastelo.app.cardservice.application.usecase.usecase;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;

import java.util.List;

public interface FindCreditCardUseCase {

    Maybe<CreditCard> findById(String id);

    Single<List<CreditCard>> findAll();

    Single<List<CreditCard>> findByCustomerId(String customerId);

    Single<CreditCard> findByCreditId(String creditId);
}