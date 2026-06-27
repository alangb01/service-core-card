package pe.nom.charlygastelo.app.cardservice.infrastructure.clients.mapper;


import org.springframework.stereotype.Component;

import pe.nom.charlygastelo.app.cardservice.domain.model.Account;
import pe.nom.charlygastelo.app.cardservice.domain.model.AccountType;
import pe.nom.charlygastelo.app.cardservice.infrastructure.clients.dto.AccountResponse;



@Component
public class AccountClientMapper {

    public Account toDomain(AccountResponse response) {
        return new Account(
                response.id(),
                response.customerId(),
                response.number(),
                AccountType.valueOf(response.type()),
                response.balance(),
                response.active()
        );
    }
}
