package pe.nom.charlygastelo.app.cardservice.application.usecase.command;

public record CreateDebitCardCommand(
        String customerId,
        String accountId
) {}
