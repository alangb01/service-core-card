package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.mapper;

import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;
import pe.nom.charlygastelo.app.cardservice.domain.model.Customer;
import pe.nom.charlygastelo.app.cardservice.domain.model.CustomerType;
import pe.nom.charlygastelo.app.cardservice.domain.model.DocumentType;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.dto.CustomerResponse;


@Component
public class CustomerClientMapper {
     public Customer toCustomerDomain(CustomerResponse response){
          return Customer.builder()
                  .id(response.id())
                  .documentType(DocumentType.valueOf(response.documentType()))
                  .documentNumber(response.documentNumber())
                  .customerType(CustomerType.valueOf(response.customerType()))
                  .name(response.name())
                  .lastName(response.lastName())
                  .email(response.email())
                  .phone(response.phone())
                  .active(response.active())
                  .build();
     }
}
