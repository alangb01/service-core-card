package pe.nom.charlygastelo.app.cardservice.domain.port.cache;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;

import java.math.BigDecimal;

public interface CreditCardCachePort {

    // ------------------------------------------------------------
    // CREDIT CARD CACHE (lookup rápido)
    // ------------------------------------------------------------
    Maybe<CreditCard> getById(String id);

    Maybe<CreditCard> getByCardNumber(String cardNumber);

    Completable save(CreditCard card);

    Completable delete(String id);


    // ------------------------------------------------------------
    // CUSTOMER TYPE
    // ------------------------------------------------------------
    Single<String> getCustomerType(String customerId);

    Completable saveCustomerType(String customerId, String type);


    // ------------------------------------------------------------
    // ACCOUNT TYPE
    // ------------------------------------------------------------
    Single<String> getAccountType(String accountId);


    // ------------------------------------------------------------
    // ACTIVE CREDIT CARD FLAG
    // ------------------------------------------------------------
    Single<Boolean> hasActiveCreditCard(String customerId);


    // ------------------------------------------------------------
    // VIP FLAG
    // ------------------------------------------------------------
    Single<Boolean> isVipCustomer(String customerId);


    // ------------------------------------------------------------
    // PYME FLAG
    // ------------------------------------------------------------
    Single<Boolean> isPymeCustomer(String customerId);


    // ------------------------------------------------------------
    // PRODUCT STATUS
    // ------------------------------------------------------------
    Maybe<String> getProductStatus(String productId);


    // ------------------------------------------------------------
    // CREDIT LIMIT CATALOG
    // ------------------------------------------------------------
    Maybe<BigDecimal> getMinimumCreditLimit();

    Maybe<BigDecimal> getMaximumCreditLimit();
}
