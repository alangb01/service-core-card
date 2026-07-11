package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.client.exception;

public class CustomerServiceUnavailableException extends RuntimeException {
    public CustomerServiceUnavailableException(String message) {
        super(message);
    }
}
