package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.clients.mapper;

import org.mapstruct.Mapper;
import pe.nom.charlygastelo.app.cardservice.domain.model.Customer;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.clients.dto.CustomerResponse;


@Mapper(componentModel = "spring")
public interface CustomerClientMapper {
     Customer toCustomerDomain(CustomerResponse response);
}
