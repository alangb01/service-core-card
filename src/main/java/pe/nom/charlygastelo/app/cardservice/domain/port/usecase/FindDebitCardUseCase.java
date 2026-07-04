package pe.nom.charlygastelo.app.cardservice.domain.port.usecase;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.DebitCardResponse;

import java.util.List;

public interface FindDebitCardUseCase {

    Maybe<DebitCard> findById(String id);

    Single<List<DebitCard>> findAll();

    Single<List<DebitCard>> findByCustomerId(String customerId);

    Maybe<DebitCard> findByAccountId(String accountId);
}