package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.cache;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;
import pe.nom.charlygastelo.app.cardservice.domain.port.cache.DebitCardCachePort;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisDebitCardCacheAdapter implements DebitCardCachePort {

    private static final String KEY_ID = "debit:id:";
    private static final String KEY_NUMBER = "debit:number:";

    private static final String KEY_CUSTOMER_TYPE = "customer:type:";
    private static final String KEY_ACCOUNT_TYPE = "account:type:";

    private static final String KEY_PRIMARY_DEBIT = "customer:debitcard:primary:";
    private static final String KEY_YANKI = "debit:yanki:";

    private static final String KEY_PRODUCT_STATUS = "product:status:";

    private final ReactiveRedisTemplate<String, String> redis;
    private final ObjectMapper mapper;

    @Value("${app.cache.timeout:2}")
    private long timeout;

    @Value("${app.cache.ttl:5m}")
    private Duration ttl;

    // ------------------------------------------------------------
    // DEBIT CARD CACHE
    // ------------------------------------------------------------
    @Override
    public Maybe<DebitCard> getById(String id) {
        return Maybe.fromPublisher(redis.opsForValue().get(KEY_ID + id))
                .timeout(timeout, TimeUnit.SECONDS)
                .flatMap(this::parse)
                .onErrorResumeNext(error -> {
                    log.warn("[Redis] Unavailable getting debit card by id {}. Continuing without cache.", id, error);
                    return Maybe.empty();
                });
    }

    @Override
    public Maybe<DebitCard> getByCardNumber(String cardNumber) {
        return Maybe.fromPublisher(redis.opsForValue().get(KEY_NUMBER + cardNumber))
                .timeout(timeout, TimeUnit.SECONDS)
                .flatMap(this::parse)
                .onErrorResumeNext(error -> {
                    log.warn("[Redis] Unavailable getting debit card by number {}. Continuing without cache.", cardNumber, error);
                    return Maybe.empty();
                });
    }

    @Override
    public Completable save(DebitCard card) {
        try {
            String json = mapper.writeValueAsString(card);

            return Completable.fromPublisher(
                            redis.opsForValue().set(KEY_ID + card.getId(), json, ttl)
                    )
                    .andThen(
                            Completable.fromPublisher(
                                    redis.opsForValue().set(KEY_NUMBER + card.getCardNumber(), json, ttl)
                            )
                    )
                    .timeout(timeout, TimeUnit.SECONDS)
                    .onErrorComplete(error -> {
                        log.warn("[Redis] Unavailable saving debit card {}. Continuing without cache.", card.getId(), error);
                        return true;
                    });

        } catch (Exception e) {
            log.warn("[Redis] Error serializing debit card {}. Continuing without cache.", card.getId(), e);
            return Completable.complete();
        }
    }

    @Override
    public Completable delete(String id) {
        return Completable.fromPublisher(redis.opsForValue().delete(KEY_ID + id))
                .timeout(timeout, TimeUnit.SECONDS)
                .onErrorComplete(error -> {
                    log.warn("[Redis] Unavailable deleting debit card {}. Continuing without cache.", id, error);
                    return true;
                });
    }

    // ------------------------------------------------------------
    // CUSTOMER TYPE
    // ------------------------------------------------------------
    @Override
    public Single<String> getCustomerType(String customerId) {
        return Maybe.fromPublisher(redis.opsForValue().get(KEY_CUSTOMER_TYPE + customerId))
                .timeout(timeout, TimeUnit.SECONDS)
                .defaultIfEmpty("")
                .flatMap(type -> {
                    if (!"PERSONAL".equals(type) && !"BUSINESS".equals(type) && !"".equals(type)) {
                        log.warn("[Redis] Invalid customer type in cache for {}. Ignoring cache.", customerId);
                        return Single.just("");
                    }
                    return Single.just(type);
                })
                .onErrorReturn(error -> {
                    log.warn("[Redis] Unavailable for customer type {}. Continuing without cache.", customerId, error);
                    return "";
                });
    }

    @Override
    public Completable saveCustomerType(String customerId, String type) {
        return Completable.fromPublisher(
                        redis.opsForValue().set(KEY_CUSTOMER_TYPE + customerId, type, ttl)
                )
                .timeout(timeout, TimeUnit.SECONDS)
                .onErrorComplete(error -> {
                    log.warn("[Redis] Unavailable saving customer type {}. Continuing without cache.", customerId, error);
                    return true;
                });
    }

    // ------------------------------------------------------------
    // ACCOUNT TYPE
    // ------------------------------------------------------------
    @Override
    public Single<String> getAccountType(String accountId) {
        return Maybe.fromPublisher(redis.opsForValue().get(KEY_ACCOUNT_TYPE + accountId))
                .timeout(timeout, TimeUnit.SECONDS)
                .switchIfEmpty(Single.error(new RuntimeException(
                        "Account type not found in cache. accountId=" + accountId
                )));
    }

    // ------------------------------------------------------------
    // PRIMARY DEBIT CARD FLAG
    // ------------------------------------------------------------
    @Override
    public Single<Boolean> hasPrimaryDebitCard(String customerId) {
        return Maybe.fromPublisher(redis.opsForValue().get(KEY_PRIMARY_DEBIT + customerId))
                .timeout(timeout, TimeUnit.SECONDS)
                .map(flag -> flag != null && !flag.isEmpty())
                .defaultIfEmpty(false)
                .onErrorReturn(error -> {
                    log.warn("[Redis] Unavailable for primary debit card flag {}. Continuing without cache.",
                            customerId, error);
                    return false;
                });
    }

    @Override
    public Completable savePrimaryDebitCard(String customerId, String debitCardId) {
        return Completable.fromPublisher(
                        redis.opsForValue().set(KEY_PRIMARY_DEBIT + customerId, debitCardId, ttl)
                )
                .timeout(timeout, TimeUnit.SECONDS)
                .onErrorComplete(error -> {
                    log.warn("[Redis] Unavailable saving primary debit card for {}. Continuing without cache.",
                            customerId, error);
                    return true;
                });
    }

    // ------------------------------------------------------------
    // YANKI FLAG
    // ------------------------------------------------------------
    @Override
    public Single<Boolean> hasYankiLinked(String debitCardId) {
        return Maybe.fromPublisher(redis.opsForValue().get(KEY_YANKI + debitCardId))
                .timeout(timeout, TimeUnit.SECONDS)
                .map(Boolean::parseBoolean)
                .defaultIfEmpty(false)
                .onErrorReturn(error -> {
                    log.warn("[Redis] Unavailable for Yanki flag {}. Continuing without cache.",
                            debitCardId, error);
                    return false;
                });
    }

    @Override
    public Completable saveYankiLinked(String debitCardId) {
        return Completable.fromPublisher(
                        redis.opsForValue().set(KEY_YANKI + debitCardId, "true", ttl)
                )
                .timeout(timeout, TimeUnit.SECONDS)
                .onErrorComplete(error -> {
                    log.warn("[Redis] Unavailable saving Yanki flag for {}. Continuing without cache.",
                            debitCardId, error);
                    return true;
                });
    }

    // ------------------------------------------------------------
    // PRODUCT STATUS
    // ------------------------------------------------------------
    @Override
    public Maybe<String> getProductStatus(String productId) {
        return Maybe.fromPublisher(redis.opsForValue().get(KEY_PRODUCT_STATUS + productId))
                .timeout(timeout, TimeUnit.SECONDS)
                .onErrorResumeNext(error -> {
                    log.warn("[Redis] Unavailable for product status {}. Continuing without cache.", productId, error);
                    return Maybe.empty();
                });
    }

    // ------------------------------------------------------------
    // PARSE JSON
    // ------------------------------------------------------------
    private Maybe<DebitCard> parse(String json) {
        try {
            return json == null
                    ? Maybe.empty()
                    : Maybe.just(mapper.readValue(json, DebitCard.class));
        } catch (Exception e) {
            log.warn("[Redis] Invalid debit card cache payload. Ignoring cache.", e);
            return Maybe.empty();
        }
    }
}
