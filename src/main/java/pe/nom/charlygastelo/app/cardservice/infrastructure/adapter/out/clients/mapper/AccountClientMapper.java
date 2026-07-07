package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.clients.mapper;

import org.mapstruct.Mapper;
import pe.nom.charlygastelo.app.cardservice.domain.model.Account;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.clients.dto.AccountResponse;


@Mapper(componentModel = "spring")
public interface AccountClientMapper {
     Account toAccountDomain(AccountResponse response);
}
