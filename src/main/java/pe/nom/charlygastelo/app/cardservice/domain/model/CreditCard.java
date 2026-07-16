package pe.nom.charlygastelo.app.cardservice.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import pe.nom.charlygastelo.app.cardservice.domain.exception.BusinessException;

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
    private String cvv;
    private CardStatus status;

    private String currency;
    private BigDecimal limit;
    private BigDecimal availableCredit;

    private CreditCardType type;

    private Instant createdAt;
    private Instant updatedAt;

    public static CreditCard create(String customerId,  BigDecimal limit, String currency, CreditCardType type) {
        Instant now = Instant.now();
        return CreditCard.builder()
                .id(UUID.randomUUID().toString())
                .customerId(customerId)
                .type(type)
                .limit(limit)
                .currency(currency)
                .availableCredit(limit)
                .status(CardStatus.ACTIVE)
                .createdAt(now)
                .build();
    }

    public void update(BigDecimal newLimit, CardStatus newStatus) {
        if (newLimit != null) {
            this.limit = newLimit;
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

        if (this.availableCredit.compareTo(this.limit) > 0) {
            this.availableCredit = this.limit;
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

    public CreditCard withCreditId(String creditId) {
        this.creditId = creditId;
        this.updatedAt = Instant.now();
        return this;
    }

    public CreditCard charge(BigDecimal amount) {

        if (!CardStatus.ACTIVE.equals(status)) {
            throw new BusinessException("Card is not active");
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Charge amount must be greater than zero");
        }

        if (availableCredit.compareTo(amount) < 0) {
            throw new BusinessException("Insufficient available credit");
        }

        this.availableCredit = this.availableCredit.subtract(amount);
        this.updatedAt = Instant.now();

        return this;
    }

    public CreditCard payment(BigDecimal amount) {

        if (!CardStatus.ACTIVE.equals(status)) {
            throw new BusinessException("Card is not active");
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Payment amount must be greater than zero");
        }

        // No puede exceder el límite total
        BigDecimal newAvailable = this.availableCredit.add(amount);
        if (newAvailable.compareTo(this.limit) > 0) {
            throw new BusinessException("Payment exceeds credit card limit");
        }

        this.availableCredit = newAvailable;
        this.updatedAt = Instant.now();

        return this;
    }


}