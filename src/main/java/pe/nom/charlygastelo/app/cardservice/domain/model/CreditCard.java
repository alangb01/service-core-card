package pe.nom.charlygastelo.app.cardservice.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.index.Indexed;
import pe.nom.charlygastelo.app.cardservice.domain.exception.BusinessException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditCard {

    private String id;
    private String customerId;
    private String creditId;

    @Indexed(unique = true)
    private String cardNumber;
    private CardStatus status;

    private BigDecimal creditLimit;
    private BigDecimal availableCredit;

    private Instant createdAt;
    private Instant updatedAt;

    public static CreditCard create(String customerId, String creditId, BigDecimal limit, String cardNumber) {
        Instant now = Instant.now();
        return CreditCard.builder()
                .id(UUID.randomUUID().toString())
                .customerId(customerId)
                .creditId(creditId)
                .cardNumber(cardNumber)
                .creditLimit(limit)
                .availableCredit(limit)
                .status(CardStatus.ACTIVE)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public void update(BigDecimal newLimit, CardStatus newStatus) {
        if (newLimit != null) {
            this.creditLimit = newLimit;
            this.availableCredit = newLimit;
        }
        if (newStatus != null) {
            this.status = newStatus;
        }
        this.updatedAt = Instant.now();
    }

    public boolean isActive() {
        return CardStatus.ACTIVE.equals(status);
    }

    public boolean hasAvailableCredit(BigDecimal amount) {
        return availableCredit.compareTo(amount) >= 0;
    }

    public void setStatus(CardStatus status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public void consume(BigDecimal amount) {

        if (!hasAvailableCredit(amount)) {
            throw new BusinessException("Insufficient available credit.");
        }

        this.availableCredit = this.availableCredit.subtract(amount);
        this.updatedAt = Instant.now();
    }

    public void pay(BigDecimal amount) {

        this.availableCredit = this.availableCredit.add(amount);

        if (this.availableCredit.compareTo(this.creditLimit) > 0) {
            this.availableCredit = this.creditLimit;
        }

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