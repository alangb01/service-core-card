package pe.nom.charlygastelo.app.cardservice.domain.port.client;

import io.reactivex.rxjava3.core.Maybe;
import pe.nom.charlygastelo.app.cardservice.domain.model.Customer;

public interface CustomerClientPort {
    Maybe<Customer> getById(String id, String token);
}
