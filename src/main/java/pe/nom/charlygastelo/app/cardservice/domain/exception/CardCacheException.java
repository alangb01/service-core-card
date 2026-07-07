package pe.nom.charlygastelo.app.cardservice.domain.exception;

public class CardCacheException extends RuntimeException {
    public CardCacheException(String message) {
        super(message);
    }

    public CardCacheException(String message, Throwable cause) {
        super(message, cause);
    }
}
