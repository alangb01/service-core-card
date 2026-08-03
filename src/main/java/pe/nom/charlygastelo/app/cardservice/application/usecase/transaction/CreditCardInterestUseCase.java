package pe.nom.charlygastelo.app.cardservice.application.usecase.transaction;

import io.reactivex.rxjava3.core.Completable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pe.nom.charlygastelo.app.cardservice.domain.model.Transaction;

@Component
@RequiredArgsConstructor
@Slf4j
public class CreditCardInterestUseCase {
    public Completable execute(Transaction tx) {
        log.info("Executing credit card interest use case - pending");
        return null;
    }
}
