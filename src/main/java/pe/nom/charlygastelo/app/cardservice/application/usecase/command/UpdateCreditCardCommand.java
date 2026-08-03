package pe.nom.charlygastelo.app.cardservice.application.usecase.command;

import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;

import java.math.BigDecimal;

public record UpdateCreditCardCommand(
        BigDecimal limit,
        CardStatus status
) {}
