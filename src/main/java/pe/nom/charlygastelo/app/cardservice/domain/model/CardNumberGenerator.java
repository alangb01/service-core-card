package pe.nom.charlygastelo.app.cardservice.domain.model;

public class CardNumberGenerator {

    // BIN de ejemplo (Visa empieza con 4)
    private static final String BIN = "454321";

    public static String generateCardNumber() {
        StringBuilder cardNumber = new StringBuilder(BIN);

        // Generar los siguientes 9 dígitos (secuenciales o aleatorios)
        for (int i = 0; i < 9; i++) {
            int digit = (int) (Math.random() * 10);
            cardNumber.append(digit);
        }

        // Calcular dígito Luhn
        int luhnDigit = calculateLuhnDigit(cardNumber.toString());
        cardNumber.append(luhnDigit);

        return cardNumber.toString();
    }

    private static int calculateLuhnDigit(String numberWithoutCheckDigit) {
        int sum = 0;
        boolean alternate = true;

        for (int i = numberWithoutCheckDigit.length() - 1; i >= 0; i--) {
            int n = Integer.parseInt(numberWithoutCheckDigit.substring(i, i + 1));

            if (alternate) {
                n *= 2;
                if (n > 9) {
                    n = (n % 10) + 1;
                }
            }

            sum += n;
            alternate = !alternate;
        }

        return (10 - (sum % 10)) % 10;
    }

    public static String generateCvv() {
        return String.valueOf((int) (Math.random() * 900 + 100));
    }
}

