package ru.demo.demo2.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import ru.demo.demo2.model.Volunteer;
import ru.demo.demo2.repository.VolunteerDao;
import java.time.LocalDate;

public class VolunteersController {
    @FXML private TableView<Volunteer> volunteersTable;
    @FXML private TableColumn<Volunteer, Integer> idColumn;
    @FXML private TableColumn<Volunteer, String> fioColumn;
    @FXML private TableColumn<Volunteer, LocalDate> birthDateColumn;
    @FXML private TableColumn<Volunteer, String> phoneColumn;
    @FXML private TableColumn<Volunteer, String> emailColumn;
    @FXML private TableColumn<Volunteer, LocalDate> registeredAtColumn;
    @FXML private TextField fioField;
    @FXML private DatePicker birthDatePicker;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField searchField;
    @FXML private Label recordCountLabel;

    private final VolunteerDao dao = new VolunteerDao();
    private ObservableList<Volunteer> list = FXCollections.observableArrayList();
    private FilteredList<Volunteer> filteredList;

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        fioColumn.setCellValueFactory(new PropertyValueFactory<>("fio"));
        birthDateColumn.setCellValueFactory(new PropertyValueFactory<>("birthDate"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        registeredAtColumn.setCellValueFactory(new PropertyValueFactory<>("registeredAt"));
        loadData();
        volunteersTable.getSelectionModel().selectedItemProperty().addListener((o, old, v) -> {
            if (v != null) {
                fioField.setText(v.getFio());
                birthDatePicker.setValue(v.getBirthDate());
                phoneField.setText(v.getPhone());
                emailField.setText(v.getEmail());
            }
        });
        
        if (searchField != null) {
            searchField.textProperty().addListener((obs, old, newVal) -> filterData());
        }
        volunteersTable.getSelectionModel().selectedItemProperty().addListener((o, old, n) -> updateRecordCount());
    }

    private void loadData() {
        list.setAll(dao.findAll());
        filteredList = new FilteredList<>(list, p -> true);
        volunteersTable.setItems(filteredList);
        updateRecordCount();
    }
    
    private void filterData() {
        if (searchField == null) return;
        String query = searchField.getText().toLowerCase().trim();
        if (query.isEmpty()) {
            filteredList.setPredicate(p -> true);
        } else {
            filteredList.setPredicate(v -> 
                v.getFio().toLowerCase().contains(query) ||
                (v.getPhone() != null && v.getPhone().toLowerCase().contains(query)) ||
                (v.getEmail() != null && v.getEmail().toLowerCase().contains(query))
            );
        }
        updateRecordCount();
    }
    
    private void updateRecordCount() {
        if (recordCountLabel == null) return;
        int selected = volunteersTable.getSelectionModel().getSelectedItems().size();
        int total = filteredList != null ? filteredList.size() : list.size();
        recordCountLabel.setText(String.format("Выбрано: %d | Всего: %d", selected, total));
    }

    @FXML
    private void onAdd() {
        if (!validateInput()) return;
        try {
            String fio = fioField.getText().trim();
            dao.save(new Volunteer(fio, birthDatePicker.getValue(),
                    phoneField.getText().trim(), emailField.getText().trim()));
            loadData(); clearFields();
            showInfo("Волонтёр \"" + fio + "\" успешно добавлен в базу данных!");
        } catch (Exception e) {
            showError("Ошибка при добавлении: " + e.getMessage());
        }
    }

    @FXML
    private void onUpdate() {
        Volunteer v = volunteersTable.getSelectionModel().getSelectedItem();
        if (v == null) { showError("Выберите запись"); return; }
        if (!validateInput()) return;
        try {
            String fio = fioField.getText().trim();
            v.setFio(fio);
            v.setBirthDate(birthDatePicker.getValue());
            v.setPhone(phoneField.getText().trim());
            v.setEmail(emailField.getText().trim());
            dao.update(v); loadData(); clearFields();
            showInfo("Данные волонтёра \"" + fio + "\" успешно обновлены!");
        } catch (Exception e) {
            showError("Ошибка при обновлении: " + e.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        Volunteer v = volunteersTable.getSelectionModel().getSelectedItem();
        if (v == null) { showError("Выберите запись"); return; }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение удаления");
        confirm.setHeaderText("Удаление волонтёра");
        confirm.setContentText("Вы действительно хотите удалить волонтёра \"" + v.getFio() + "\"?\n\n" +
                              "ID: " + v.getId() + "\n" +
                              "Дата регистрации: " + v.getRegisteredAt());
        
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        
        try {
            String fio = v.getFio();
            dao.delete(v); loadData(); clearFields();
            showInfo("Волонтёр \"" + fio + "\" успешно удалён из базы данных!");
        } catch (Exception e) {
            if (e.getMessage().contains("foreign key") || e.getMessage().contains("violates")) {
                showError("Невозможно удалить волонтёра \"" + v.getFio() + "\"!\n\n" +
                         "Этот волонтёр связан с записями об участии в мероприятиях.\n" +
                         "Сначала удалите все связанные записи.");
            } else {
                showError("Ошибка при удалении: " + e.getMessage());
            }
        }
    }

    @FXML
    private void onClear() { clearFields(); volunteersTable.getSelectionModel().clearSelection(); }

    private void clearFields() {
        fioField.clear(); birthDatePicker.setValue(null);
        phoneField.clear(); emailField.clear();
    }
    
    private boolean validateInput() {
        // Проверка ФИО
        if (fioField.getText().trim().isEmpty()) {
            showError("ФИО не может быть пустым"); return false;
        }
        if (fioField.getText().trim().length() < 3) {
            showError("ФИО должно содержать минимум 3 символа"); return false;
        }
        if (!fioField.getText().trim().matches("[А-ЯЁа-яё\\s-]+")) {
            showError("ФИО должно содержать только русские буквы"); return false;
        }
        
        // Проверка даты рождения
        if (birthDatePicker.getValue() == null) {
            showError("Дата рождения обязательна"); return false;
        }
        if (birthDatePicker.getValue().isAfter(LocalDate.now())) {
            showError("Дата рождения не может быть в будущем"); return false;
        }
        if (birthDatePicker.getValue().isBefore(LocalDate.now().minusYears(100))) {
            showError("Некорректная дата рождения"); return false;
        }
        if (birthDatePicker.getValue().isAfter(LocalDate.now().minusYears(14))) {
            showError("Волонтёр должен быть старше 14 лет"); return false;
        }
        
        // Проверка телефона (опционально, но если заполнен)
        if (!phoneField.getText().trim().isEmpty()) {
            String phone = phoneField.getText().trim();
            if (!phone.matches("^\\+?[0-9\\s\\-()]{7,20}$")) {
                showError("Некорректный формат телефона"); return false;
            }
        }
        
        // Проверка email (опционально, но если заполнен)
        if (!emailField.getText().trim().isEmpty()) {
            String email = emailField.getText().trim();
            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                showError("Некорректный формат email"); return false;
            }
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
