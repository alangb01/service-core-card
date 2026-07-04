package pe.nom.charlygastelo.app.cardservice.domain.model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    private String id;

    private CustomerType customerType;

    private CustomerProfile customerProfile;

    private DocumentType documentType;

    private String documentNumber;

    private String name;

    private String lastName;

    private String email;

    private String phone;

    private boolean active;

    public boolean isBusiness() {
        return CustomerType.BUSINESS.equals(customerType);
    }

    public boolean isPersonal() {
        return CustomerType.PERSONAL.equals(customerType);
    }

    public boolean isVip() {
        return CustomerProfile.VIP.equals(customerProfile);
    }

    public boolean isPyme() {
        return CustomerProfile.PYME.equals(customerProfile);
    }

    public boolean canHaveCreditCard() {
        return active;
    }
}
