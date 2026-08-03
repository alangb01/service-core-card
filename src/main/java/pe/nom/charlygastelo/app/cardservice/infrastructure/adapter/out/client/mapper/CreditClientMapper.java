package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pe.nom.charlygastelo.app.cardservice.domain.model.Account;
import pe.nom.charlygastelo.app.cardservice.domain.model.Credit;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.dto.AccountResponse;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.dto.CreditResponse;

@Mapper(componentModel = "spring")
public interface CreditClientMapper {
     @Mapping(target = "productId", ignore = true)
     Credit toCreditDomain(CreditResponse response);
}