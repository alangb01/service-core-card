package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.cache;

import java.math.BigDecimal;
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

import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.domain.port.cache.CreditCardCachePort;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisCreditCardCacheAdapter implements CreditCardCachePort {

    private static final String KEY_ID = "card:id:";
    private static final String KEY_NUMBER = "card:number:";

    private static final String KEY_CUSTOMER_TYPE = "customer:type:";
    private static final String KEY_ACCOUNT_TYPE = "account:type:";
    private static final String KEY_ACTIVE_CREDIT_CARD = "customer:creditcard:active:";
    private static final String KEY_VIP = "customer:vip:";
    private static final String KEY_PYME = "customer:pyme:";
    private static final String KEY_PRODUCT_STATUS = "product:status:";
    private static final String KEY_MIN_CREDIT_LIMIT = "credit:limit:min";
    private static final String KEY_MAX_CREDIT_LIMIT = "credit:limit:max";

    private final ReactiveRedisTemplate<String, String> redis;
    private final ObjectMapper mapper;

    @Value("${app.cache.timeout:2}")
    private long timeout;

    @Value("${app.cache.ttl:5m}")
    private Duration ttl;

    // ------------------------------------------------------------
    // CREDIT CARD CACHE (lookup rápido)
    // ------------------------------------------------------------
    @Override
    public Maybe<CreditCard> getById(String id) {
        return Maybe.fromPublisher(redis.opsForValue().get(KEY_ID + id))
                .timeout(timeout, TimeUnit.SECONDS)
                .flatMap(this::parse)
                .onErrorResumeNext(error -> {
                    log.warn("[Redis] Unavailable getting card by id {}. Continuing without cache.", id, error);
                    return Maybe.empty();
                });
    }

    @Override
    public Maybe<CreditCard> getByCardNumber(String cardNumber) {
        return Maybe.fromPublisher(redis.opsForValue().get(KEY_NUMBER + cardNumber))
                .timeout(timeout, TimeUnit.SECONDS)
                .flatMap(this::parse)
                .onErrorResumeNext(error -> {
                    log.warn("[Redis] Unavailable getting card by number {}. Continuing without cache.", cardNumber, error);
                    return Maybe.empty();
                });
    }

    @Override
    public Completable save(CreditCard card) {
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
                        log.warn("[Redis] Unavailable saving card {}. Continuing without cache.", card.getId(), error);
                        return true;
                    });

        } catch (Exception e) {
            log.warn("[Redis] Error serializing card {}. Continuing without cache.", card.getId(), e);
            return Completable.complete();
        }
    }

    @Override
    public Completable delete(String id) {
        return Completable.fromPublisher(redis.opsForValue().delete(KEY_ID + id))
                .timeout(timeout, TimeUnit.SECONDS)
                .onErrorComplete(error -> {
                    log.warn("[Redis] Unavailable deleting card {}. Continuing without cache.", id, error);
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
    // ACTIVE CREDIT CARD FLAG
    // ------------------------------------------------------------
    @Override
    public Single<Boolean> hasActiveCreditCard(String customerId) {
        return Maybe.fromPublisher(redis.opsForValue().get(KEY_ACTIVE_CREDIT_CARD + customerId))
                .timeout(timeout, TimeUnit.SECONDS)
                .map(Boolean::parseBoolean)
                .defaultIfEmpty(false)
                .onErrorReturn(error -> {
                    log.warn("[Redis] Unavailable for active credit card flag {}. Continuing without cache.",
                            customerId, error);
                    return false;
                });
    }

    // ------------------------------------------------------------
    // VIP FLAG
    // ------------------------------------------------------------
    @Override
    public Single<Boolean> isVipCustomer(String customerId) {
        return Maybe.fromPublisher(redis.opsForValue().get(KEY_VIP + customerId))
                .timeout(timeout, TimeUnit.SECONDS)
                .map(Boolean::parseBoolean)
                .defaultIfEmpty(false)
                .onErrorReturn(error -> {
                    log.warn("[Redis] Unavailable for VIP flag {}. Continuing without cache.", customerId, error);
                    return false;
                });
    }

    // ------------------------------------------------------------
    // PYME FLAG
    // ------------------------------------------------------------
    @Override
    public Single<Boolean> isPymeCustomer(String customerId) {
        return Maybe.fromPublisher(redis.opsForValue().get(KEY_PYME + customerId))
                .timeout(timeout, TimeUnit.SECONDS)
                .map(Boolean::parseBoolean)
                .defaultIfEmpty(false)
                .onErrorReturn(error -> {
                    log.warn("[Redis] Unavailable for PYME flag {}. Continuing without cache.", customerId, error);
                    return false;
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
    // MIN CREDIT LIMIT
    // ------------------------------------------------------------
    @Override
    public Maybe<BigDecimal> getMinimumCreditLimit() {
        return Maybe.fromPublisher(redis.opsForValue().get(KEY_MIN_CREDIT_LIMIT))
                .timeout(timeout, TimeUnit.SECONDS)
                .map(BigDecimal::new)
                .onErrorResumeNext(error -> {
                    log.warn("[Redis] Unavailable for minimum credit limit. Continuing without cache.", error);
                    return Maybe.empty();
                });
    }

    // ------------------------------------------------------------
    // MAX CREDIT LIMIT
    // ------------------------------------------------------------
    @Override
    public Maybe<BigDecimal> getMaximumCreditLimit() {
        return Maybe.fromPublisher(redis.opsForValue().get(KEY_MAX_CREDIT_LIMIT))
                .timeout(timeout, TimeUnit.SECONDS)
                .map(BigDecimal::new)
                .onErrorResumeNext(error -> {
                    log.warn("[Redis] Unavailable for maximum credit limit. Continuing without cache.", error);
                    return Maybe.empty();
                });
    }

    // ------------------------------------------------------------
    // PARSE JSON
    // ------------------------------------------------------------
    private Maybe<CreditCard> parse(String json) {
        try {
            return json == null
                    ? Maybe.empty()
                    : Maybe.just(mapper.readValue(json, CreditCard.class));
        } catch (Exception e) {
            log.warn("[Redis] Invalid card cache payload. Ignoring cache.", e);
            return Maybe.empty();
        }
    }
}
