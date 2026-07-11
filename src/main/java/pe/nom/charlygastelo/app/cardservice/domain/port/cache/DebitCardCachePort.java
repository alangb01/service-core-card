package pe.nom.charlygastelo.app.cardservice.domain.port.cache;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;

public interface DebitCardCachePort {

    // ------------------------------------------------------------
    // DEBIT CARD CACHE (lookup rápido)
    // ------------------------------------------------------------
    Maybe<DebitCard> getById(String id);

    Maybe<DebitCard> getByCardNumber(String cardNumber);

    Completable save(DebitCard card);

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
    // PRIMARY DEBIT CARD FLAG
    // ------------------------------------------------------------
    Single<Boolean> hasPrimaryDebitCard(String customerId);

    Completable savePrimaryDebitCard(String customerId, String debitCardId);


    // ------------------------------------------------------------
    // YANKI FLAG
    // ------------------------------------------------------------
    Single<Boolean> hasYankiLinked(String debitCardId);

    Completable saveYankiLinked(String debitCardId);


    // ------------------------------------------------------------
    // PRODUCT STATUS
    // ------------------------------------------------------------
    Maybe<String> getProductStatus(String productId);
}
