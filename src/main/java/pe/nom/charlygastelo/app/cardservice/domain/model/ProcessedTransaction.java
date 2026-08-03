package pe.nom.charlygastelo.app.cardservice.domain.model;

public record ProcessedTransaction(
    Transaction transaction,
    Account account,
    CreditCard creditCard,
    DebitCard debitCard
) { }