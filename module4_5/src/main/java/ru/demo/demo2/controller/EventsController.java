package ru.demo.demo2.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import ru.demo.demo2.model.Event;
import ru.demo.demo2.model.EventType;
import ru.demo.demo2.repository.EventDao;
import ru.demo.demo2.repository.EventTypeDao;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class EventsController {
    @FXML private TableView<Event> eventsTable;
    @FXML private TableColumn<Event, Integer> idColumn;
    @FXML private TableColumn<Event, String> titleColumn;
    @FXML private TableColumn<Event, LocalDateTime> datetimeColumn;
    @FXML private TableColumn<Event, String> locationColumn;
    @FXML private TableColumn<Event, String> typeColumn;
    @FXML private TableColumn<Event, String> organizerColumn;
    @FXML private TextField titleField;
    @FXML private DatePicker datePicker;
    @FXML private Spinner<Integer> hourSpinner;
    @FXML private Spinner<Integer> minuteSpinner;
    @FXML private TextField locationField;
    @FXML private ComboBox<EventType> typeComboBox;
    @FXML private TextField organizerField;
    @FXML private TextField searchField;
    @FXML private Label recordCountLabel;

    private final EventDao dao = new EventDao();
    private final EventTypeDao typeDao = new EventTypeDao();
    private ObservableList<Event> list = FXCollections.observableArrayList();
    private FilteredList<Event> filteredList;

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        datetimeColumn.setCellValueFactory(new PropertyValueFactory<>("datetime"));
        locationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("typeName"));
        organizerColumn.setCellValueFactory(new PropertyValueFactory<>("organizer"));
        hourSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 23, 10));
        minuteSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 59, 0));
        typeComboBox.setItems(FXCollections.observableArrayList(typeDao.findAll()));
        loadData();
        eventsTable.getSelectionModel().selectedItemProperty().addListener((o, old, e) -> {
            if (e != null) {
                titleField.setText(e.getTitle());
                datePicker.setValue(e.getDatetime().toLocalDate());
                hourSpinner.getValueFactory().setValue(e.getDatetime().getHour());
                minuteSpinner.getValueFactory().setValue(e.getDatetime().getMinute());
                locationField.setText(e.getLocation());
                typeComboBox.setValue(e.getEventType());
                organizerField.setText(e.getOrganizer());
            }
            updateRecordCount();
        });
        
        if (searchField != null) {
            searchField.textProperty().addListener((obs, old, newVal) -> filterData());
        }
    }

    private void loadData() {
        list.setAll(dao.findAll());
        filteredList = new FilteredList<>(list, p -> true);
        eventsTable.setItems(filteredList);
        updateRecordCount();
    }
    
    private void filterData() {
        if (searchField == null) return;
        String query = searchField.getText().toLowerCase().trim();
        if (query.isEmpty()) {
            filteredList.setPredicate(p -> true);
        } else {
            filteredList.setPredicate(e -> 
                e.getTitle().toLowerCase().contains(query) ||
                e.getLocation().toLowerCase().contains(query) ||
                e.getOrganizer().toLowerCase().contains(query) ||
                e.getTypeName().toLowerCase().contains(query)
            );
        }
        updateRecordCount();
    }
    
    private void updateRecordCount() {
        if (recordCountLabel == null) return;
        int selected = eventsTable.getSelectionModel().getSelectedItems().size();
        int total = filteredList != null ? filteredList.size() : list.size();
        recordCountLabel.setText(String.format("Выбрано: %d | Всего: %d", selected, total));
    }

    @FXML
    private void onAdd() {
        if (!validate()) return;
        try {
            String title = titleField.getText().trim();
            LocalDateTime dt = LocalDateTime.of(datePicker.getValue(), 
                LocalTime.of(hourSpinner.getValue(), minuteSpinner.getValue()));
            dao.save(new Event(title, dt, locationField.getText().trim(),
                    typeComboBox.getValue(), organizerField.getText().trim()));
            loadData(); clearFields();
            showInfo("Мероприятие \"" + title + "\" успешно добавлено в базу данных!");
        } catch (Exception e) {
            showError("Ошибка при добавлении: " + e.getMessage());
        }
    }

    @FXML
    private void onUpdate() {
        Event e = eventsTable.getSelectionModel().getSelectedItem();
        if (e == null) { showError("Выберите запись"); return; }
        if (!validate()) return;
        try {
            String title = titleField.getText().trim();
            e.setTitle(title);
            e.setDatetime(LocalDateTime.of(datePicker.getValue(), 
                LocalTime.of(hourSpinner.getValue(), minuteSpinner.getValue())));
            e.setLocation(locationField.getText().trim());
            e.setEventType(typeComboBox.getValue());
            e.setOrganizer(organizerField.getText().trim());
            dao.update(e); loadData(); clearFields();
            showInfo("Данные мероприятия \"" + title + "\" успешно обновлены!");
        } catch (Exception e1) {
            showError("Ошибка при обновлении: " + e1.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        Event e = eventsTable.getSelectionModel().getSelectedItem();
        if (e == null) { showError("Выберите запись"); return; }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение удаления");
        confirm.setHeaderText("Удаление мероприятия");
        confirm.setContentText("Вы действительно хотите удалить мероприятие \"" + e.getTitle() + "\"?\n\n" +
                              "ID: " + e.getId() + "\n" +
                              "Дата: " + e.getDatetime().toLocalDate() + "\n" +
                              "Место: " + e.getLocation());
        
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        
        try {
            String title = e.getTitle();
            dao.delete(e); loadData(); clearFields();
            showInfo("Мероприятие \"" + title + "\" успешно удалено из базы данных!");
        } catch (Exception e1) {
            if (e1.getMessage().contains("foreign key") || e1.getMessage().contains("violates")) {
                showError("Невозможно удалить мероприятие \"" + e.getTitle() + "\"!\n\n" +
                         "Это мероприятие связано с записями об участии волонтёров.\n" +
                         "Сначала удалите все связанные записи.");
            } else {
                showError("Ошибка при удалении: " + e1.getMessage());
            }
        }
    }

    @FXML
    private void onClear() { clearFields(); eventsTable.getSelectionModel().clearSelection(); }

    private void clearFields() {
        titleField.clear(); datePicker.setValue(null);
        hourSpinner.getValueFactory().setValue(10); minuteSpinner.getValueFactory().setValue(0);
        locationField.clear(); typeComboBox.setValue(null); organizerField.clear();
    }

    private boolean validate() {
        if (titleField.getText().trim().isEmpty()) {
            showError("Название не может быть пустым"); return false;
        }
        if (titleField.getText().trim().length() < 3) {
            showError("Название должно содержать минимум 3 символа"); return false;
        }
        if (datePicker.getValue() == null) {
            showError("Дата обязательна"); return false;
        }
        if (datePicker.getValue().isBefore(java.time.LocalDate.now().minusYears(1))) {
            showError("Дата слишком давно в прошлом"); return false;
        }
        if (locationField.getText().trim().isEmpty()) {
            showError("Место проведения обязательно"); return false;
        }
        if (typeComboBox.getValue() == null) {
            showError("Выберите тип мероприятия"); return false;
        }
        if (organizerField.getText().trim().isEmpty()) {
            showError("Организатор обязателен"); return false;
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
