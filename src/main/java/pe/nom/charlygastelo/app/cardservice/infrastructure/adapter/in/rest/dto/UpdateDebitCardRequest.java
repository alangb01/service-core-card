package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto;

import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;

public record UpdateDebitCardRequest(
        CardStatus status,
        Boolean primary
) {
}