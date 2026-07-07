package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.clients.exception;

public class CustomerServiceUnavailableException extends RuntimeException {
    public CustomerServiceUnavailableException(String message) {
        super(message);
    }
}
