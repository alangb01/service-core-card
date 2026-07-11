package pe.nom.charlygastelo.app.cardservice.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Account {
    private String id;
    private String customerId;
    private String number;
    private AccountType type;
    private BigDecimal balance;
    private boolean active;
    private String status;

}