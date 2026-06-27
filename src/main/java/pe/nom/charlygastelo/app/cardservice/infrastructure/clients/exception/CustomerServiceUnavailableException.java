package pe.nom.charlygastelo.app.cardservice.infrastructure.clients.exception;

public class CustomerServiceUnavailableException extends RuntimeException {
    public CustomerServiceUnavailableException(String message) {
        super(message);
    }
}
