package pe.nom.charlygastelo.app.cardservice.domain.port;

import io.reactivex.rxjava3.core.Completable;
import pe.nom.charlygastelo.app.shared.avro.dto.CardBlockedEvent;
import pe.nom.charlygastelo.app.shared.avro.dto.CardDeletedEvent;

public interface CardConsumerPort {
    Completable handleCardBlocked(CardBlockedEvent event);
    Completable handleCardDeleted(CardDeletedEvent event);
}
