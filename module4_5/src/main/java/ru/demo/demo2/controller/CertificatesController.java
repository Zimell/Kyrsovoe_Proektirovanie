package ru.demo.demo2.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import ru.demo.demo2.model.Certificate;
import ru.demo.demo2.model.Volunteer;
import ru.demo.demo2.repository.VolunteerDao;
import ru.demo.demo2.service.CertificateService;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CertificatesController {
    @FXML private TableView<Certificate> certificatesTable;
    @FXML private TableColumn<Certificate, Integer> idColumn;
    @FXML private TableColumn<Certificate, String> certNumberColumn;
    @FXML private TableColumn<Certificate, String> volunteerColumn;
    @FXML private TableColumn<Certificate, LocalDate> fromDateColumn;
    @FXML private TableColumn<Certificate, LocalDate> toDateColumn;
    @FXML private TableColumn<Certificate, BigDecimal> totalHoursColumn;
    @FXML private TableColumn<Certificate, LocalDate> issuedAtColumn;
    @FXML private ComboBox<Volunteer> volunteerComboBox;
    @FXML private DatePicker fromDatePicker;
    @FXML private DatePicker toDatePicker;
    @FXML private TextField verifyCertNumberField;
    @FXML private Label verifyResultLabel;
    @FXML private ImageView qrImageView;
    @FXML private TextField searchField;
    @FXML private Label recordCountLabel;

    private final CertificateService service = new CertificateService();
    private final VolunteerDao vDao = new VolunteerDao();
    private ObservableList<Certificate> list = FXCollections.observableArrayList();
    private FilteredList<Certificate> filteredList;

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        certNumberColumn.setCellValueFactory(new PropertyValueFactory<>("certNumber"));
        volunteerColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVolunteerFio()));
        fromDateColumn.setCellValueFactory(new PropertyValueFactory<>("fromDate"));
        toDateColumn.setCellValueFactory(new PropertyValueFactory<>("toDate"));
        totalHoursColumn.setCellValueFactory(new PropertyValueFactory<>("totalHours"));
        issuedAtColumn.setCellValueFactory(new PropertyValueFactory<>("issuedAt"));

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
        
        fromDatePicker.setValue(LocalDate.now().withDayOfYear(1));
        toDatePicker.setValue(LocalDate.now());
        loadData();
        certificatesTable.getSelectionModel().selectedItemProperty().addListener((o, old, c) -> {
            if (c != null) showQRCode(c);
            updateRecordCount();
        });
        
        if (searchField != null) {
            searchField.textProperty().addListener((obs, old, newVal) -> filterData());
        }
    }

    private void loadData() {
        list.setAll(service.findAll());
        filteredList = new FilteredList<>(list, p -> true);
        certificatesTable.setItems(filteredList);
        updateRecordCount();
    }
    
    private void filterData() {
        if (searchField == null) return;
        String query = searchField.getText().toLowerCase().trim();
        if (query.isEmpty()) {
            filteredList.setPredicate(p -> true);
        } else {
            filteredList.setPredicate(c -> 
                c.getCertNumber().toLowerCase().contains(query) ||
                c.getVolunteerFio().toLowerCase().contains(query)
            );
        }
        updateRecordCount();
    }
    
    private void updateRecordCount() {
        if (recordCountLabel == null) return;
        int selected = certificatesTable.getSelectionModel().getSelectedItems().size();
        int total = filteredList != null ? filteredList.size() : list.size();
        recordCountLabel.setText(String.format("Выбрано: %d | Всего: %d", selected, total));
    }

    private void showQRCode(Certificate cert) {
        try {
            BufferedImage qr = service.generateQRCode(cert);
            qrImageView.setImage(SwingFXUtils.toFXImage(qr, null));
        } catch (Exception e) { 
            showError("Ошибка при генерации QR-кода: " + e.getMessage());
        }
    }

    @FXML
    private void onGenerate() {
        if (volunteerComboBox.getValue() == null || fromDatePicker.getValue() == null || 
            toDatePicker.getValue() == null) {
            showError("Заполните все поля"); return;
        }
        if (fromDatePicker.getValue().isAfter(toDatePicker.getValue())) {
            showError("Неверный период"); return;
        }
        String err = service.canGenerateCertificate(volunteerComboBox.getValue(), 
            fromDatePicker.getValue(), toDatePicker.getValue());
        if (err != null) { showError(err); return; }
        try {
            Certificate cert = service.generateCertificate(volunteerComboBox.getValue(),
                fromDatePicker.getValue(), toDatePicker.getValue());
            loadData();
            showInfo("Сертификат создан: " + cert.getCertNumber() + "\nЧасов: " + cert.getTotalHours());
            showQRCode(cert);
        } catch (Exception e) { showError(e.getMessage()); }
    }

    @FXML
    private void onVerify() {
        String num = verifyCertNumberField.getText().trim();
        if (num.isEmpty()) { showError("Введите номер"); return; }
        boolean valid = service.verifyCertificate(num);
        if (valid) {
            Certificate c = service.findByCertNumber(num);
            verifyResultLabel.setText("✓ Подлинный\n" + c.getVolunteerFio() + "\n" + c.getTotalHours() + " ч.");
            verifyResultLabel.setStyle("-fx-text-fill: green;");
            showQRCode(c);
        } else {
            verifyResultLabel.setText("✗ Не найден или повреждён");
            verifyResultLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    private void onDelete() {
        Certificate c = certificatesTable.getSelectionModel().getSelectedItem();
        if (c == null) { showError("Выберите запись"); return; }
        service.delete(c); loadData();
    }

    @FXML
    private void onClear() {
        volunteerComboBox.setValue(null);
        fromDatePicker.setValue(LocalDate.now().withDayOfYear(1));
        toDatePicker.setValue(LocalDate.now());
        verifyCertNumberField.clear();
        verifyResultLabel.setText("");
        qrImageView.setImage(null);
        certificatesTable.getSelectionModel().clearSelection();
    }

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }

    private void showInfo(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
    }
}
