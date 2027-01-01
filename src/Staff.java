import java.math.BigDecimal;
import java.time.LocalDate;

// Holds the information of one staff member. One row in the Staff table = one Staff object
public class Staff {

    private int staffId;
    private String name;
    private String position;
    // BigDecimal is exact, so it is the right type for money
    private BigDecimal salary;
    private String phone;
    private LocalDate hireDate;

    // The constructor creates a staff member and fills in the information
    public Staff(int staffId, String name, String position, BigDecimal salary, String phone, LocalDate hireDate) {
        this.staffId = staffId;
        this.name = name;
        this.position = position;
        this.salary = salary;
        this.phone = phone;
        this.hireDate = hireDate;
    }

    // The getters let other classes read the values
    public int getStaffId() {
        return staffId;
    }

    public String getName() {
        return name;
    }

    public String getPosition() {
        return position;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public String getPhone() {
        return phone;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    // A ComboBox uses toString() to know what text to show
    @Override
    public String toString() {
        return name;
    }
}