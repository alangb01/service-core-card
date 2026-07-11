package pe.nom.charlygastelo.app.cardservice.domain.port.client;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import pe.nom.charlygastelo.app.cardservice.domain.model.Credit;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.dto.CreateCreditRequest;

public interface CreditClientPort {
//    Maybe<Credit> getById(String id, String token);

    Single<Boolean> hasOverdueDebt(String customerId, String token);

    Single<Credit> createCredit(CreateCreditRequest request, String token);
}
