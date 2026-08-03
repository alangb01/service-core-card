package pe.nom.charlygastelo.app.cardservice.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import pe.nom.charlygastelo.app.cardservice.domain.exception.BusinessException;

public record Transaction(
        String id,
        String customerId,
        String sourceProductType,
        String targetProductType,
        String sourceProductId,
        String targetProductId,
        TransactionType type,
        BigDecimal amount,
        BigDecimal commission,
        String description,
        Instant timestamp
) {

    private void validateAmount() {
        if (this.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Amount must be greater than zero");
        }
    }

    public void validateForCreditCardCharge() {
        if (this.type!=TransactionType.CREDIT_CARD_CHARGE ) {
            throw new BusinessException("Invalid transaction type for credit card charge");
        }
        validateAmount();
    }

    public void validateForCreditCardPayment() {
        if (this.type!=TransactionType.CREDIT_CARD_PAYMENT ) {
            throw new BusinessException("Invalid transaction type for credit card payment");
        }
        validateAmount();
    }

    public void validateForCreditCardInterest() {
        if (this.type!=TransactionType.CREDIT_CARD_INTEREST ) {
            throw new BusinessException("Invalid transaction type for credit card interest");
        }
        validateAmount();
    }

    public void validateForDebitCardPayment() {
        if (this.type!=TransactionType.DEBIT_CARD_PAYMENT ) {
            throw new BusinessException("Invalid transaction type for debit card payment");
        }
        validateAmount();
    }

    public void validateForDebitCardPurchase(){
        if (this.type!=TransactionType.DEBIT_CARD_PURCHASE ) {
            throw new BusinessException("Invalid transaction type for debit card purchase");
        }
        validateAmount();
    }

    public void validateForYankiSendPayment() {
        if (this.type!=TransactionType.YANKI_SEND ) {
            throw new BusinessException("Invalid transaction type for debit card send payment");
        }
        validateAmount();
    }

    public void validateForYankiReceivePayment() {
        if (this.type!=TransactionType.YANKI_RECEIVE ) {
            throw new BusinessException("Invalid transaction type for debit card receive payment");
        }
        validateAmount();
    }
}