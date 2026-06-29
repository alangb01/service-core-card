package pe.nom.charlygastelo.app.cardservice.domain.model;

import java.math.BigDecimal;

public record Account(
        String id,
        String customerId,
        String number,
        AccountType type,
        BigDecimal balance,
        boolean active
) {

    public boolean isBusiness() {
        return "BUSINESS".equals(type);
    }

    public boolean isPersonal() {
        return "PERSONAL".equals(type);
    }

    public boolean isActive() {
        return active;
    }
}
