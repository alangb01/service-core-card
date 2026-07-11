package pe.nom.charlygastelo.app.cardservice.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DebitCard {
    private String id;
    private String customerId;
    private String accountId;
    private String cardNumber;
    private String cvv;
    private String currency;
    private Boolean primary;
    private DebitCardType type;
    private CardStatus status;
    private Instant createdAt;
    private Instant updatedAt;

    // ---------- FACTORY METHOD ----------
    public static DebitCard create(String customerId, String accountId, String currency, String cardNumber, String cvv, DebitCardType type) {
        Instant now = Instant.now();
        return DebitCard.builder()
                .id(UUID.randomUUID().toString())
                .customerId(customerId)
                .accountId(accountId)
                .cardNumber(cardNumber)
                .currency(currency)
                .type(type)
                .cvv(cvv)
                .status(CardStatus.ACTIVE)
                .primary(false)
                .createdAt(now)
                .build();
    }

    public void update(CardStatus status, Boolean primary) {
        if (status != null) {
            this.status = status;
        }
        if (primary != null) {
            this.primary = primary;
        }
        this.updatedAt = Instant.now();
    }

    public boolean isActive() {
        return CardStatus.ACTIVE.equals(status);
    }

    public boolean isPrimary() {
        return Boolean.TRUE.equals(primary);
    }

    public void updateStatus(CardStatus status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public void setPrimary() {
        this.primary = true;
        this.updatedAt = Instant.now();
    }

    public void removePrimary() {
        this.primary = false;
        this.updatedAt = Instant.now();
    }

    public void block() {
        this.status = CardStatus.BLOCKED;
        this.updatedAt = Instant.now();
    }

    public void activate() {
        this.status = CardStatus.ACTIVE;
        this.updatedAt = Instant.now();
    }
}