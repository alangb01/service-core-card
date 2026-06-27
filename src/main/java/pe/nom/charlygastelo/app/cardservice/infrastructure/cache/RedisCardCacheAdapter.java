package pe.nom.charlygastelo.app.cardservice.infrastructure.cache;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ReactiveRedisTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.nom.charlygastelo.app.cardservice.domain.model.Card;
import pe.nom.charlygastelo.app.cardservice.domain.port.CardCachePort;

@RequiredArgsConstructor
@Slf4j
public class RedisCardCacheAdapter implements CardCachePort {

    private static final String KEY_ID = "card:id:";
    private static final String KEY_NUMBER = "card:number:";



    private final ReactiveRedisTemplate<String, String> redis;
    private final ObjectMapper mapper;

    @Value("${app.cache.timeout:2}")
    private long timeout;

    @Value("${app.cache.ttl:5m}")
    private Duration ttl;

    @Override
    public Maybe<Card> getById(String id) {
        return Maybe.fromPublisher(redis.opsForValue().get(KEY_ID + id))
                .timeout(timeout, TimeUnit.SECONDS)
                .flatMap(this::parse)
                .onErrorResumeNext(error -> {
                    log.warn("Redis unavailable getting card by id {}. Continuing without cache.", id, error);
                    return Maybe.empty();
                });
    }

    @Override
    public Maybe<Card> getByCardNumber(String cardNumber) {
        return Maybe.fromPublisher(redis.opsForValue().get(KEY_NUMBER + cardNumber))
                .timeout(timeout, TimeUnit.SECONDS)
                .flatMap(this::parse)
                .onErrorResumeNext(error -> {
                    log.warn("Redis unavailable getting card by number {}. Continuing without cache.", cardNumber, error);
                    return Maybe.empty();
                });
    }

    @Override
    public Completable save(Card card) {
        try {
            String json = mapper.writeValueAsString(card);
            return Completable.fromPublisher(
                            redis.opsForValue().set(KEY_ID + card.id(), json, ttl)
                    )
                    .andThen(
                            Completable.fromPublisher(
                                    redis.opsForValue().set(
                                            KEY_NUMBER + card.cardNumber(), json, ttl
                                    )
                            )
                    )
                    .timeout(2, TimeUnit.SECONDS)
                    .onErrorComplete(error -> {
                        log.warn("Redis unavailable saving card {}. Continuing without cache.",
                                card.id(), error);
                        return true;
                    });

        }
        catch (Exception e) {
            log.warn("Error serializing card {}. Continuing without cache.", card.id(), e);
            return Completable.complete();
        }
    }

    @Override
    public Completable delete(String id) {
        return Completable.fromPublisher(redis.opsForValue().delete(KEY_ID + id))
                .timeout(timeout, TimeUnit.SECONDS)
                .onErrorComplete(error -> {
                    log.warn("Redis unavailable deleting card {}. Continuing without cache.", id, error);
                    return true;
                });
    }

    private Maybe<Card> parse(String json) {
        try {
            return json == null
                    ? Maybe.empty()
                    : Maybe.just(mapper.readValue(json, Card.class));
        }
        catch (Exception e) {
            log.warn("Invalid card cache payload. Ignoring cache.", e);
            return Maybe.empty();
        }
    }
}