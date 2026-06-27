package pe.nom.charlygastelo.app.cardservice.domain.port;

import io.reactivex.rxjava3.core.Maybe;
import pe.nom.charlygastelo.app.cardservice.domain.model.Customer;

public interface CustomerClientPort {
    Maybe<Customer> getById(String id);
}
