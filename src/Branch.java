public class Branch {

    private int branchId;
    private String name;
    private String city;
    private String address;
    private String phone;
    private String type;

/* The constructor. It creates a branch and fills in its information*/
    public Branch(int branchId, String name, String city, String address, String phone, String type) {
        this.branchId = branchId;
        this.name = name;
        this.city = city;
        this.address = address;
        this.phone = phone;
        this.type = type;
    }

    public int getBranchId() {
        return branchId;
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }

    public String getType() {
        return type;
    }


    @Override
    public String toString() {
        return name;
    }
}