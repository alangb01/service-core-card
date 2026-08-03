package pe.nom.charlygastelo.app.cardservice.domain.exception;

import io.reactivex.rxjava3.functions.Supplier;

public class CardNotAllowedException extends RuntimeException {
    public CardNotAllowedException(String message) {
        super(message);
    }

    public CardNotAllowedException(String message, Throwable cause) {
        super(message, cause);
    }
}
