package pe.nom.charlygastelo.app.cardservice.domain.port.client;

import io.reactivex.rxjava3.core.Maybe;
import pe.nom.charlygastelo.app.cardservice.domain.model.Account;

public interface AccountClientPort {
    Maybe<Account> getById(String id, String token);
}
