package ru.demo.demo2.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import ru.demo.demo2.model.Event;
import ru.demo.demo2.model.Participation;
import ru.demo.demo2.model.Volunteer;
import ru.demo.demo2.repository.EventDao;
import ru.demo.demo2.repository.VolunteerDao;
import ru.demo.demo2.service.ParticipationService;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ParticipationsController {
    @FXML private TableView<Participation> participationsTable;
    @FXML private TableColumn<Participation, Integer> idColumn;
    @FXML private TableColumn<Participation, String> volunteerColumn;
    @FXML private TableColumn<Participation, String> eventColumn;
    @FXML private TableColumn<Participation, BigDecimal> hoursColumn;
    @FXML private TableColumn<Participation, String> confirmedColumn;
    @FXML private TableColumn<Participation, String> confirmedByColumn;
    @FXML private TableColumn<Participation, LocalDateTime> confirmedAtColumn;
    @FXML private ComboBox<Volunteer> volunteerComboBox;
    @FXML private ComboBox<Event> eventComboBox;
    @FXML private Spinner<Double> hoursSpinner;
    @FXML private TextField curatorField;
    @FXML private CheckBox showUnconfirmedOnly;
    @FXML private TextField searchField;
    @FXML private Label recordCountLabel;

    private final ParticipationService service = new ParticipationService();
    private final VolunteerDao vDao = new VolunteerDao();
    private final EventDao eDao = new EventDao();
    private ObservableList<Participation> list = FXCollections.observableArrayList();
    private FilteredList<Participation> filteredList;

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        volunteerColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVolunteerFio()));
        eventColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEventTitle()));
        hoursColumn.setCellValueFactory(new PropertyValueFactory<>("hoursWorked"));
        confirmedColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getConfirmed() ? "Да" : "Нет"));
        confirmedByColumn.setCellValueFactory(new PropertyValueFactory<>("confirmedBy"));
        confirmedAtColumn.setCellValueFactory(new PropertyValueFactory<>("confirmedAt"));
        hoursSpinner.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(0.5, 24.0, 4.0, 0.5));
        hoursSpinner.setEditable(true);
        
        // Настройка автокомплита для ComboBox волонтеров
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
        
        // Настройка автокомплита для ComboBox мероприятий
        eventComboBox.setEditable(true);
        ObservableList<Event> events = FXCollections.observableArrayList(eDao.findAll());
        eventComboBox.setItems(events);
        eventComboBox.setConverter(new javafx.util.StringConverter<Event>() {
            public String toString(Event e) { return e == null ? "" : e.getTitle(); }
            public Event fromString(String s) {
                return events.stream().filter(e -> e.getTitle().equals(s)).findFirst().orElse(null);
            }
        });
        eventComboBox.getEditor().textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.isEmpty()) {
                ObservableList<Event> filtered = FXCollections.observableArrayList();
                for (Event e : events) {
                    if (e.getTitle().toLowerCase().contains(newVal.toLowerCase())) {
                        filtered.add(e);
                    }
                }
                eventComboBox.setItems(filtered);
                if (!eventComboBox.isShowing()) {
                    eventComboBox.show();
                }
            } else {
                eventComboBox.setItems(events);
            }
        });
        
        loadData();
        participationsTable.getSelectionModel().selectedItemProperty().addListener((o, old, p) -> {
            if (p != null) {
                volunteerComboBox.setValue(p.getVolunteer());
                eventComboBox.setValue(p.getEvent());
                hoursSpinner.getValueFactory().setValue(p.getHoursWorked().doubleValue());
                curatorField.setText(p.getConfirmedBy() != null ? p.getConfirmedBy() : "");
            }
            updateRecordCount();
        });
        showUnconfirmedOnly.selectedProperty().addListener((o, old, n) -> loadData());
        
        if (searchField != null) {
            searchField.textProperty().addListener((obs, old, newVal) -> filterData());
        }
    }

    private void loadData() {
        list.setAll(showUnconfirmedOnly.isSelected() ? service.findUnconfirmed() : service.findAll());
        filteredList = new FilteredList<>(list, p -> true);
        participationsTable.setItems(filteredList);
        filterData();
        updateRecordCount();
    }
    
    private void filterData() {
        if (filteredList == null) return;
        if (searchField == null || searchField.getText().trim().isEmpty()) {
            filteredList.setPredicate(p -> true);
        } else {
            String query = searchField.getText().toLowerCase().trim();
            filteredList.setPredicate(p -> 
                p.getVolunteerFio().toLowerCase().contains(query) ||
                p.getEventTitle().toLowerCase().contains(query) ||
                (p.getConfirmedBy() != null && p.getConfirmedBy().toLowerCase().contains(query))
            );
        }
        updateRecordCount();
    }
    
    private void updateRecordCount() {
        if (recordCountLabel == null) return;
        int selected = participationsTable.getSelectionModel().getSelectedItems().size();
        int total = filteredList != null ? filteredList.size() : list.size();
        recordCountLabel.setText(String.format("Выбрано: %d | Всего: %d", selected, total));
    }

    @FXML
    private void onAdd() {
        if (!validateInput()) return;
        try {
            Volunteer volunteer = volunteerComboBox.getValue();
            Event event = eventComboBox.getValue();
            BigDecimal hours = BigDecimal.valueOf(hoursSpinner.getValue());
            service.save(new Participation(volunteer, event, hours));
            loadData(); clearFields();
            showInfo("Участие успешно зарегистрировано!\n\n" +
                     "Волонтёр: " + volunteer.getFio() + "\n" +
                     "Мероприятие: " + event.getTitle() + "\n" +
                     "Часов: " + hours);
        } catch (Exception e) {
            showError("Ошибка при добавлении: " + e.getMessage());
        }
    }

    @FXML
    private void onUpdate() {
        Participation p = participationsTable.getSelectionModel().getSelectedItem();
        if (p == null) { showError("Выберите запись"); return; }
        if (!validateInput()) return;
        try {
            Volunteer volunteer = volunteerComboBox.getValue();
            Event event = eventComboBox.getValue();
            BigDecimal hours = BigDecimal.valueOf(hoursSpinner.getValue());
            p.setVolunteer(volunteer);
            p.setEvent(event);
            p.setHoursWorked(hours);
            service.update(p); loadData(); clearFields();
            showInfo("Данные об участии успешно обновлены!\n\n" +
                     "Волонтёр: " + volunteer.getFio() + "\n" +
                     "Мероприятие: " + event.getTitle() + "\n" +
                     "Часов: " + hours);
        } catch (Exception e) {
            showError("Ошибка при обновлении: " + e.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        Participation p = participationsTable.getSelectionModel().getSelectedItem();
        if (p == null) { showError("Выберите запись"); return; }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение удаления");
        confirm.setHeaderText("Удаление записи об участии");
        confirm.setContentText("Вы действительно хотите удалить запись об участии?\n\n" +
                              "Волонтёр: " + p.getVolunteerFio() + "\n" +
                              "Мероприятие: " + p.getEventTitle() + "\n" +
                              "Часов: " + p.getHoursWorked());
        
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        
        try {
            String info = p.getVolunteerFio() + " - " + p.getEventTitle();
            service.delete(p); loadData(); clearFields();
            showInfo("Запись об участии успешно удалена!\n" + info);
        } catch (Exception e) {
            showError("Ошибка при удалении: " + e.getMessage());
        }
    }

    @FXML
    private void onConfirm() {
        Participation p = participationsTable.getSelectionModel().getSelectedItem();
        if (p == null) { showError("Выберите запись"); return; }
        if (p.getConfirmed()) { showError("Эта запись уже подтверждена!"); return; }
        if (!validateCurator()) return;
        try {
            String curator = curatorField.getText().trim();
            service.confirm(p, curator);
            loadData(); clearFields();
            showInfo("Участие успешно подтверждено!\n\n" +
                     "Волонтёр: " + p.getVolunteerFio() + "\n" +
                     "Мероприятие: " + p.getEventTitle() + "\n" +
                     "Часов: " + p.getHoursWorked() + "\n" +
                     "Подтвердил: " + curator);
        } catch (Exception e) {
            showError("Ошибка при подтверждении: " + e.getMessage());
        }
    }

    @FXML
    private void onClear() { clearFields(); participationsTable.getSelectionModel().clearSelection(); }

    private void clearFields() {
        volunteerComboBox.setValue(null); eventComboBox.setValue(null);
        hoursSpinner.getValueFactory().setValue(4.0); curatorField.clear();
    }
    
    private boolean validateInput() {
        if (volunteerComboBox.getValue() == null) {
            showError("Выберите волонтёра"); return false;
        }
        if (eventComboBox.getValue() == null) {
            showError("Выберите мероприятие"); return false;
        }
        if (hoursSpinner.getValue() < 0.5 || hoursSpinner.getValue() > 24.0) {
            showError("Часы должны быть от 0.5 до 24"); return false;
        }
        return true;
    }
    
    private boolean validateCurator() {
        if (curatorField.getText().trim().isEmpty()) {
            showError("Введите ФИО куратора"); return false;
        }
        if (curatorField.getText().trim().length() < 3) {
            showError("ФИО куратора должно содержать минимум 3 символа"); return false;
        }
        return true;
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.showAndWait();
    }
    
    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        alert.setTitle("Успешно");
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
