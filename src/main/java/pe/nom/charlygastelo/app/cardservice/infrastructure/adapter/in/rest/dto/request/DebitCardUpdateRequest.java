package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.request;

import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;

public record DebitCardUpdateRequest(
        CardStatus status,
        Boolean primary
) {
}