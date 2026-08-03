package pe.nom.charlygastelo.app.cardservice.domain.exception;

public class AccountOwnershipException extends RuntimeException{

    public AccountOwnershipException(String message) {
        super(message);
    }

    public AccountOwnershipException(String message, Throwable cause) {
        super(message, cause);
    }
}
