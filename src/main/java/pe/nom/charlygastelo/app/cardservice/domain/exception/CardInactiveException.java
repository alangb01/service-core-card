package pe.nom.charlygastelo.app.cardservice.domain.exception;

public class CardInactiveException extends RuntimeException {

    private final String code;

    public CardInactiveException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
