package pe.nom.charlygastelo.app.cardservice.domain.port;

import io.reactivex.rxjava3.core.Single;
import pe.nom.charlygastelo.app.cardservice.domain.model.Account;

public interface AccountEventPort {
    Single<Account> requestAccountById(String accountId);
}
