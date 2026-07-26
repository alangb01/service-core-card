package pe.nom.charlygastelo.app.cardservice.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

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
    private String currency;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant closedAt;
    private Boolean active;
    private String status;

}