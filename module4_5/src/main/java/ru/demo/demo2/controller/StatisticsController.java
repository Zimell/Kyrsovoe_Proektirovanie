package ru.demo.demo2.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import ru.demo.demo2.model.Volunteer;
import ru.demo.demo2.repository.VolunteerDao;
import ru.demo.demo2.service.StatisticsService;
import ru.demo.demo2.service.StatisticsService.MonthlyStats;
import ru.demo.demo2.service.StatisticsService.VolunteerStats;

import java.math.BigDecimal;
import java.util.List;

public class StatisticsController {
    @FXML private TableView<VolunteerStats> statsTable;
    @FXML private TableColumn<VolunteerStats, String> fioColumn;
    @FXML private TableColumn<VolunteerStats, Long> eventsCountColumn;
    @FXML private TableColumn<VolunteerStats, BigDecimal> confirmedHoursColumn;
    @FXML private TableColumn<VolunteerStats, BigDecimal> totalHoursColumn;
    @FXML private ComboBox<Volunteer> volunteerComboBox;
    @FXML private BarChart<String, Number> monthlyChart;
    @FXML private Label recordCountLabel;

    private final StatisticsService service = new StatisticsService();
    private final VolunteerDao vDao = new VolunteerDao();
    private ObservableList<VolunteerStats> statsList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        fioColumn.setCellValueFactory(new PropertyValueFactory<>("volunteerFio"));
        eventsCountColumn.setCellValueFactory(new PropertyValueFactory<>("eventsCount"));
        confirmedHoursColumn.setCellValueFactory(new PropertyValueFactory<>("confirmedHours"));
        totalHoursColumn.setCellValueFactory(new PropertyValueFactory<>("totalHours"));
        
        volunteerComboBox.setEditable(true);
        ObservableList<Volunteer> volunteers = FXCollections.observableArrayList(vDao.findAll());
        volunteerComboBox.setItems(volunteers);
        volunteerComboBox.setConverter(new javafx.util.StringConverter<Volunteer>() {
            public String toString(Volunteer v) { return v == null ? "" : v.getFio(); }
            public Volunteer fromString(String s) {
                return volunteers.stream().filter(v -> v.getFio().equals(s)).findFirst().orElse(null);
            }
        });

        volunteerComboBox.getEditor().textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.isEmpty()) {
                ObservableList<Volunteer> filtered = FXCollections.observableArrayList();
                for (Volunteer v : volunteers) {
                    if (v.getFio().toLowerCase().contains(newVal.toLowerCase())) {
                        filtered.add(v);
                    }
                }
                volunteerComboBox.setItems(filtered);
                if (!volunteerComboBox.isShowing()) {
                    volunteerComboBox.show();
                }
            } else {
                volunteerComboBox.setItems(volunteers);
            }
        });
        
        loadStats();
        volunteerComboBox.valueProperty().addListener((o, old, v) -> {
            if (v != null) loadChart(v.getId());
        });
        
        statsTable.getSelectionModel().selectedItemProperty().addListener((o, old, n) -> updateRecordCount());
    }

    private void loadStats() {
        List<VolunteerStats> stats = service.getVolunteerStatistics();
        statsList.clear();
        statsList.addAll(stats);
        statsTable.setItems(statsList);
        statsTable.refresh();
        updateRecordCount();
    }
    
    private void updateRecordCount() {
        if (recordCountLabel == null) return;
        int selected = statsTable.getSelectionModel().getSelectedItems().size();
        int total = statsList.size();
        recordCountLabel.setText(String.format("Выбрано: %d | Всего: %d", selected, total));
    }

    private void loadChart(Integer volunteerId) {
        monthlyChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Часы");
        for (MonthlyStats s : service.getMonthlyStats(volunteerId))
            series.getData().add(new XYChart.Data<>(s.getMonthName(), s.getHours()));
        monthlyChart.getData().add(series);
    }

    @FXML
    private void onRefresh() {
        loadStats();
        if (volunteerComboBox.getValue() != null)
            loadChart(volunteerComboBox.getValue().getId());
    }

    @FXML
    private void onClearChart() {
        volunteerComboBox.setValue(null);
        monthlyChart.getData().clear();
    }
}
