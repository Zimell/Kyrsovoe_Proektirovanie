package ru.demo.demo2.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import ru.demo.demo2.model.EventType;
import ru.demo.demo2.repository.EventTypeDao;

public class EventTypesController {
    @FXML private TableView<EventType> typesTable;
    @FXML private TableColumn<EventType, Integer> idColumn;
    @FXML private TableColumn<EventType, String> typeNameColumn;
    @FXML private TextField typeNameField;
    @FXML private TextField searchField;
    @FXML private Label recordCountLabel;

    private final EventTypeDao dao = new EventTypeDao();
    private ObservableList<EventType> list = FXCollections.observableArrayList();
    private FilteredList<EventType> filteredList;

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        typeNameColumn.setCellValueFactory(new PropertyValueFactory<>("typeName"));
        loadData();
        typesTable.getSelectionModel().selectedItemProperty().addListener((o, old, t) -> {
            if (t != null) typeNameField.setText(t.getTypeName());
            updateRecordCount();
        });
        
        if (searchField != null) {
            searchField.textProperty().addListener((obs, old, newVal) -> filterData());
        }
    }

    private void loadData() {
        list.setAll(dao.findAll());
        filteredList = new FilteredList<>(list, p -> true);
        typesTable.setItems(filteredList);
        updateRecordCount();
    }
    
    private void filterData() {
        if (searchField == null) return;
        String query = searchField.getText().toLowerCase().trim();
        if (query.isEmpty()) {
            filteredList.setPredicate(p -> true);
        } else {
            filteredList.setPredicate(t -> t.getTypeName().toLowerCase().contains(query));
        }
        updateRecordCount();
    }
    
    private void updateRecordCount() {
        if (recordCountLabel == null) return;
        int selected = typesTable.getSelectionModel().getSelectedItems().size();
        int total = filteredList != null ? filteredList.size() : list.size();
        recordCountLabel.setText(String.format("Выбрано: %d | Всего: %d", selected, total));
    }

    @FXML
    private void onAdd() {
        if (!validateInput()) return;
        try {
            String typeName = typeNameField.getText().trim();
            dao.save(new EventType(typeName));
            loadData(); typeNameField.clear();
            showInfo("Тип мероприятия \"" + typeName + "\" успешно добавлен!");
        } catch (Exception e) {
            showError("Ошибка при добавлении: " + e.getMessage());
        }
    }

    @FXML
    private void onUpdate() {
        EventType t = typesTable.getSelectionModel().getSelectedItem();
        if (t == null) { showError("Выберите запись"); return; }
        if (!validateInput()) return;
        try {
            String typeName = typeNameField.getText().trim();
            t.setTypeName(typeName);
            dao.update(t); loadData(); typeNameField.clear();
            showInfo("Тип мероприятия успешно обновлён на \"" + typeName + "\"!");
        } catch (Exception e) {
            showError("Ошибка при обновлении: " + e.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        EventType t = typesTable.getSelectionModel().getSelectedItem();
        if (t == null) { showError("Выберите запись"); return; }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение удаления");
        confirm.setHeaderText("Удаление типа мероприятия");
        confirm.setContentText("Вы действительно хотите удалить тип \"" + t.getTypeName() + "\"?");
        
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        
        try { 
            String typeName = t.getTypeName();
            dao.delete(t); loadData(); typeNameField.clear();
            showInfo("Тип \"" + typeName + "\" успешно удалён!");
        }
        catch (Exception e) { 
            showError("Невозможно удалить тип \"" + t.getTypeName() + "\"!\n\n" +
                     "Этот тип используется в мероприятиях.\n" +
                     "Сначала удалите все связанные мероприятия."); 
        }
    }

    @FXML
    private void onClear() { typeNameField.clear(); typesTable.getSelectionModel().clearSelection(); }
    
    private boolean validateInput() {
        if (typeNameField.getText().trim().isEmpty()) {
            showError("Название типа не может быть пустым"); return false;
        }
        if (typeNameField.getText().trim().length() < 3) {
            showError("Название типа должно содержать минимум 3 символа"); return false;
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
