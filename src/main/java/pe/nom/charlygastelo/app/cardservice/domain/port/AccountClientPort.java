package pe.nom.charlygastelo.app.cardservice.domain.port;

import io.reactivex.rxjava3.core.Maybe;
import pe.nom.charlygastelo.app.cardservice.domain.model.Account;

public interface AccountClientPort {
    Maybe<Account> getById(String id);
}
