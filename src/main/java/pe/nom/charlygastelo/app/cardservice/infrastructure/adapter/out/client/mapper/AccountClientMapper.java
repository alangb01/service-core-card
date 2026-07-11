package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pe.nom.charlygastelo.app.cardservice.domain.model.Account;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.dto.AccountResponse;


@Mapper(componentModel = "spring")
public interface AccountClientMapper {
//     @Mapping(target = "status", source = "status")
     Account toAccountDomain(AccountResponse response);
}
