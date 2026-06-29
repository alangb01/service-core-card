package pe.nom.charlygastelo.app.cardservice.domain.model;

public record Customer(
        String id,
        String customerType,
        String documentType,
        String documentNumber,
        String name,
        String lastName,
        String email,
        String phone,
        boolean active
) {
    public boolean isBusiness() {
        return "BUSINESS".equals(customerType);
    }

    public boolean isPersonal() {
        return "PERSONAL".equals(customerType);
    }

    public boolean canHaveCreditCard() {
        return true;
//        if (!active) return false;
//        if (fraud) return false;
//
//        return switch (type) {
//            case PERSONAL, VIP, PYME, BUSINESS -> true;
//            default -> false;
//        };
    }
}
