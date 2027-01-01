// One report: its query, its columns and what the user must choose
public class Report {

    private String title;
    private String sql;
    private String[] columns;
    private boolean needsBranch;
    private boolean needsDates;
    private boolean hasChart;

    public Report(String title, String sql, String[] columns,
                  boolean needsBranch, boolean needsDates, boolean hasChart) {
        this.title = title;
        this.sql = sql;
        this.columns = columns;
        this.needsBranch = needsBranch;
        this.needsDates = needsDates;
        this.hasChart = hasChart;
    }

    public String getSql() {
        return sql;
    }

    public String[] getColumns() {
        return columns;
    }

    public boolean needsBranch() {
        return needsBranch;
    }

    public boolean needsDates() {
        return needsDates;
    }

    public boolean hasChart() {
        return hasChart;
    }

    // ComboBox shows this text
    @Override
    public String toString() {
        return title;
    }
}
