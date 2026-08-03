package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.request;

import pe.nom.charlygastelo.app.cardservice.domain.model.CardStatus;

public record CreditCardUpdateRequest(
        CardStatus status
) {
}