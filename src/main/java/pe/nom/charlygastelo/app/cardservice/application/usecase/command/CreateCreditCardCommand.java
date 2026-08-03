package pe.nom.charlygastelo.app.cardservice.application.usecase.command;

import java.math.BigDecimal;

public record CreateCreditCardCommand(
        String customerId,
        String creditId,
        BigDecimal limit
) {}
