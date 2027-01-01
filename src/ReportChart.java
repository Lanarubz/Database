import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;

public class ReportChart extends BarChart<Number, String> {

    public ReportChart(String title, QueryTable table, int nameIndex, int valueIndex) {
        super(new NumberAxis(), new CategoryAxis());

        setTitle(title);
        setLegendVisible(false);
        setAnimated(false);
        setCategoryGap(8);
        setVerticalGridLinesVisible(false);
        getXAxis().setTickLabelsVisible(false);
        getXAxis().setTickMarkVisible(false);

        ObservableList<String> names = FXCollections.observableArrayList();
        XYChart.Series<Number, String> series = new XYChart.Series<>();

        for (Object[] row : table.getItems()) {
            String name = row[nameIndex] + " (" + row[valueIndex] + ")";
            Number value = (Number) row[valueIndex];

            names.add(0, name);
            series.getData().add(new XYChart.Data<>(value, name));
        }

        ((CategoryAxis) getYAxis()).setCategories(names);
        getData().add(series);
    }
}