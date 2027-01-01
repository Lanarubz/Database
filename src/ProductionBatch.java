import java.math.BigDecimal;
import java.time.LocalDate;

public class ProductionBatch {

    private int batchId;
    private LocalDate batchDate;
    private BigDecimal quantityProduced;
    private int doughTypeId;
    private String doughType;
    private String unit;
    private int branchId;
    private String branch;
    private int staffId;
    private String staff;

    public ProductionBatch(int batchId, LocalDate batchDate, BigDecimal quantityProduced,
                           int doughTypeId, String doughType, String unit,
                           int branchId, String branch, int staffId, String staff) {
        this.batchId = batchId;
        this.batchDate = batchDate;
        this.quantityProduced = quantityProduced;
        this.doughTypeId = doughTypeId;
        this.doughType = doughType;
        this.unit = unit;
        this.branchId = branchId;
        this.branch = branch;
        this.staffId = staffId;
        this.staff = staff;
    }

    public int getBatchId() {
        return batchId;
    }

    public LocalDate getBatchDate() {
        return batchDate;
    }

    public BigDecimal getQuantityProduced() {
        return quantityProduced;
    }

    public int getDoughTypeId() {
        return doughTypeId;
    }

    public String getDoughType() {
        return doughType;
    }

    public String getUnit() {
        return unit;
    }

    public int getBranchId() {
        return branchId;
    }

    public String getBranch() {
        return branch;
    }

    public int getStaffId() {
        return staffId;
    }

    public String getStaff() {
        return staff;
    }
}
