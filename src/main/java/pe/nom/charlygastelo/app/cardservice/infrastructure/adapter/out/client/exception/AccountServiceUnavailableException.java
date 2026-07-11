package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.exception;

public class AccountServiceUnavailableException extends RuntimeException {
    public AccountServiceUnavailableException(String message) {
        super(message);
    }
}
