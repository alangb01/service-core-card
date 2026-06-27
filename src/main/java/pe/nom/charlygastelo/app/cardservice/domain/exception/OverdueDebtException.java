package pe.nom.charlygastelo.app.cardservice.domain.exception;

public class OverdueDebtException extends RuntimeException {
    public OverdueDebtException(String message) {
        super(message);
    }
}
