package pe.nom.charlygastelo.app.cardservice.domain.port;

import io.reactivex.rxjava3.core.Single;
import pe.nom.charlygastelo.app.cardservice.domain.model.Customer;

public interface CustomerEventPort {
    Single<Customer> requestCustomerById(String customerId);
}