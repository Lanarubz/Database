// Holds the information of one supplier. One row in the Supplier table = one Supplier object
public class Supplier {

    private int supplierId;
    private String name;
    private String phone;
    private String email;
    private String address;

    // The constructor creates a supplier and fills in its information
    public Supplier(int supplierId, String name, String phone, String email, String address) {
        this.supplierId = supplierId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    // The getters let other classes read the values
    public int getSupplierId() {
        return supplierId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }

    // A ComboBox uses toString() to know what text to show
    @Override
    public String toString() {
        return name;
    }
}