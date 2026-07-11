package pe.nom.charlygastelo.app.cardservice.domain.port.client;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import pe.nom.charlygastelo.app.cardservice.domain.model.Customer;

public interface CustomerClientPort {
    Single<Customer> getCustomerById(String id, String token);
}
