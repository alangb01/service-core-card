package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.event.mapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;
import pe.nom.charlygastelo.app.cardservice.domain.model.Transaction;
import pe.nom.charlygastelo.app.shared.avro.CreditCardCreatedEvent;
import pe.nom.charlygastelo.app.shared.avro.CreditCardStatusChangedEvent;
import pe.nom.charlygastelo.app.shared.avro.DebitCardCreatedEvent;
import pe.nom.charlygastelo.app.shared.avro.DebitCardStatusChangedEvent;
import pe.nom.charlygastelo.app.shared.avro.dto.*;

@Component
@Slf4j
public class CardEventOutMapper {

    public CreditCardCreatedEvent toCreditCreatedEvent(CreditCard creditCard) {
        return CreditCardCreatedEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setOccurredAt(Instant.now())
                .setCardId(creditCard.getId())
                .setCustomerId(creditCard.getCustomerId())
                .setCreditId(creditCard.getCreditId())
                .setStatus(creditCard.getStatus().name())
                .build();
    }

    public CreditCardStatusChangedEvent toCreditStatusChangedEvent(CreditCard creditCard, CardStatus previousStatus) {
        return CreditCardStatusChangedEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setOccurredAt(Instant.now())
                .setCardId(creditCard.getId())
                .setCustomerId(creditCard.getCustomerId())
                .setCreditId(creditCard.getCreditId())
                .setPreviousStatus(previousStatus.name())
                .setCurrentStatus(creditCard.getStatus().name())
                .build();
    }

    public DebitCardStatusChangedEvent toDebitStatusChangedEvent(DebitCard debitCard, CardStatus previousStatus) {
        return DebitCardStatusChangedEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setOccurredAt(Instant.now())
                .setCardId(debitCard.getId())
                .setCustomerId(debitCard.getCustomerId())
                .setAccountId(debitCard.getAccountId())
                .setPreviousStatus(previousStatus.name())
                .setCurrentStatus(debitCard.getStatus().name())
                .build();
    }

    public DebitCardCreatedEvent toDebitCardCreatedEvent(DebitCard debitCard) {
        return DebitCardCreatedEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setOccurredAt(Instant.now())
                .setCardId(debitCard.getId())
                .setCustomerId(debitCard.getCustomerId())
                .setAccountId(debitCard.getAccountId())
                .setStatus(debitCard.getStatus().toString())
                .setPrimary(debitCard.getPrimary())
                .build();
    }

    public DebitCardPaymentOccurredEvent toDebitCardPaymentOccurredEvent(DebitCard debitCard, Transaction transaction) {

        return DebitCardPaymentOccurredEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("DEBIT_CARD_PAYMENT_OCCURRED")
                .setOccurredAt(Instant.now().toString())
                .setVersion("1.0")
                .setSource("card-service")

                // Transaction metadata
                .setTransactionId(transaction.id())
                .setCustomerId(transaction.customerId())
                .setCardId(debitCard.getId())
                .setAccountId(debitCard.getAccountId())

                .setAmount(transaction.amount().doubleValue())
                .setBalance(BigDecimal.ZERO.doubleValue())
                .setAvailable(BigDecimal.ZERO.doubleValue())
                .build();
    }


    public DebitCardPurchaseOccurredEvent toDebitCardPurchaseOccurredEvent(DebitCard debitCard, Transaction transaction) {

        return DebitCardPurchaseOccurredEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("DEBIT_CARD_PURCHASE_OCCURRED")
                .setOccurredAt(Instant.now().toString())
                .setVersion("1.0")
                .setSource("card-service")

                // Transaction metadata
                .setTransactionId(transaction.id())
                .setCustomerId(transaction.customerId())
                .setCardId(debitCard.getId())
                .setAccountId(debitCard.getAccountId())

                .setAmount(transaction.amount().doubleValue())
                .setBalance(BigDecimal.ZERO.doubleValue())
                .setAvailable(BigDecimal.ZERO.doubleValue())

                .build();
    }

    public CreditCardPaymentOccurredEvent toCreditCardPaymentOccurredEvent(CreditCard creditCard, Transaction transaction) {
        return  CreditCardPaymentOccurredEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("CREDIT_CARD_PAYMENT_OCCURRED")
                .setOccurredAt(Instant.now().toString())
                .setVersion("1.0")
                .setSource("card-service")

                // Transaction metadata
                .setTransactionId(transaction.id())
                .setCardId(creditCard.getId())
                .setCreditId(creditCard.getCreditId())
                .setCustomerId(transaction.customerId())
                .setAccountId(transaction.sourceProductId())

                .setAmount(transaction.amount().doubleValue())
                .setAvailableCredit(creditCard.getAvailableCredit().doubleValue())

                .build();
    }

    public CreditCardChargeOccurredEvent toCreditCardChargeOccurredEvent(CreditCard creditCard, Transaction transaction) {
        return CreditCardChargeOccurredEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("CREDIT_CARD_CHARGE_OCCURRED")
                .setOccurredAt(Instant.now().toString())
                .setVersion("1.0")
                .setSource("card-service")

                // Transaction metadata
                .setTransactionId(transaction.id())
                .setCardId(creditCard.getId())
                .setCreditId(creditCard.getCreditId())
                .setCustomerId(transaction.customerId())

                .setAmount(transaction.amount().doubleValue())
                .setAvailableCredit(creditCard.getAvailableCredit().doubleValue())

                .build();
    }

    public DebitCardResponseEvent toDebitCardResponseEvent(String correlationId, DebitCard debitCard) {
        return DebitCardResponseEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("DEBIT_CARD_RESPONSE")
                .setOccurredAt(Instant.now().toString())
                .setVersion("1.0")
                .setSource("card-service")

                .setCorrelationId(correlationId)

                .setFound(true)
                .setDebitCard(new pe.nom.charlygastelo.app.shared.avro.dto.DebitCard(
                        debitCard.getId(),
                        debitCard.getAccountId(),
                        debitCard.getCustomerId(),
                        debitCard.getType().name(),
                        debitCard.getStatus().name()
                    ))
                .build();
    }

    public DebitCardResponseEvent toDebitCardNotFoundResponseEvent(String correlationId, String reason) {
        return DebitCardResponseEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("DEBIT_CARD_RESPONSE")
                .setOccurredAt(Instant.now().toString())
                .setVersion("1.0")
                .setSource("card-service")

                .setCorrelationId(correlationId)

                .setFound(false)
                .setError(reason)

                .build();
    }

    public DebitCardAccountsResolvedEvent toDebitCardAccountsResolvedEvent( Transaction transaction, DebitCard sourceDebitCard, DebitCard targetDebitCard) {
        return DebitCardAccountsResolvedEvent.newBuilder()
                .setEventId(UUID.randomUUID().toString())
                .setEventType("DEBIT_CARD_ACCOUNTS_RESOLVED_RESPONSE")
                .setOccurredAt(Instant.now().toString())
                .setVersion("1.0")
                .setSource("card-service")

                .setCorrelationId("")

                .setTransactionId(transaction.id())
                .setSourceDebitCardId(sourceDebitCard.getId())
                .setTargetDebitCardId(targetDebitCard.getId())
                .setSourceAccountId(sourceDebitCard.getAccountId())
                .setTargetAccountId(targetDebitCard.getAccountId())
                .setAmount(transaction.amount().toString())
                .build();
    }
}
