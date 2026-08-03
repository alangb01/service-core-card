package pe.nom.charlygastelo.app.cardservice.application.usecase.command;

import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;

public record UpdateDebitCardCommand(
        CardStatus status,
        Boolean primary
) {}
