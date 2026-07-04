package pe.nom.charlygastelo.app.cardservice.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DebitCard {

    private String id;

    private String customerId;

    private String accountId;

    private String cardNumber;

    private CardStatus status;

    private Boolean primary;

    private Instant createdAt;

    private Instant updatedAt;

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