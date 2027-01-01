import java.math.BigDecimal;
import java.time.LocalDate;

public class Staff {

    private int staffId;
    private String name;
    private String position;
    private BigDecimal salary;
    private String phone;
    private LocalDate hireDate;

    public Staff(int staffId, String name, String position, BigDecimal salary, String phone, LocalDate hireDate) {
        this.staffId = staffId;
        this.name = name;
        this.position = position;
        this.salary = salary;
        this.phone = phone;
        this.hireDate = hireDate;
    }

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
}
