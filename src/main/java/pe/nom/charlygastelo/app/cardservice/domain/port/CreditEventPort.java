package pe.nom.charlygastelo.app.cardservice.domain.port;

import io.reactivex.rxjava3.core.Single;

public interface CreditEventPort {

    Single<Boolean> hasOverdueDebt(String customerId);

}