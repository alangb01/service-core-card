package pe.nom.charlygastelo.app.cardservice.domain.exception;

public class InvalidCreditLimitException extends RuntimeException {
    public InvalidCreditLimitException(String message) {
        super(message);
    }
}
