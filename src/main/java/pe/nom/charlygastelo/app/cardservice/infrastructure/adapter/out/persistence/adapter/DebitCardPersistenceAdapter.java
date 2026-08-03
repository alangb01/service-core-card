package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.adapter;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;
import pe.nom.charlygastelo.app.cardservice.domain.port.repository.DebitCardRepositoryPort;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.mapper.CardPersistenceMapper;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.repository.DebitCardMongoRepository;

import java.util.List;

@Repository
@RequiredArgsConstructor
@Slf4j
public class DebitCardPersistenceAdapter implements DebitCardRepositoryPort {

    private final DebitCardMongoRepository repository;
    private final CardPersistenceMapper mapper;

    @Override
    public Single<DebitCard> save(DebitCard debitCard) {
        return Single.fromPublisher(
                repository.save(mapper.toDocument(debitCard))
                        .map(mapper::toDomain)
        );
    }

    @Override
    public Maybe<DebitCard> findById(String id) {
        log.info("Finding debit card by id: {}", id);
        return Maybe.fromPublisher(
                repository.findById(id)
                        .map(mapper::toDomain)
        );
    }

    @Override
    public Single<List<DebitCard>> findAll() {
        return Single.fromPublisher(
                repository.findAll().map(mapper::toDomain).collectList()
        );
    }

    @Override
    public Single<List<DebitCard>> findByCustomerId(String customerId) {
        return Single.fromPublisher(
                repository.findByCustomerId(customerId).map(mapper::toDomain).collectList()
        );
    }

    @Override
    public Maybe<DebitCard> findByAccountId(String accountId) {
        return Maybe.fromPublisher(
                repository.findByAccountId(accountId)
                        .map(mapper::toDomain)
        );
    }

    @Override
    public Completable deleteById(String id) {
        return Completable.fromPublisher(
                repository.deleteById(id)
        );
    }
}