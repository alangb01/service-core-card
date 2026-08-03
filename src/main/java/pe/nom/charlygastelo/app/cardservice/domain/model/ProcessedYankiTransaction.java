package pe.nom.charlygastelo.app.cardservice.domain.model;

public record ProcessedYankiTransaction(
    Transaction transaction,
    DebitCard sourceDebitCard,
    DebitCard targetDebitCard
) { }