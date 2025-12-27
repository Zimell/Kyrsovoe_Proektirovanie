package ru.demo.demo2.controller;

import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.Node;
import javafx.util.Duration;

public class MainMenuController {
    @FXML private BorderPane mainContainer;
    @FXML private VBox drawer;
    private boolean isMenuOpen = false;

    @FXML
    public void initialize() { loadView("/ru/demo/demo2/volunteers-view.fxml"); }

    @FXML
    public void toggleMenu() {
        if (isMenuOpen) closeMenu(); else openMenu();
    }

    private void openMenu() {
        isMenuOpen = true;
        drawer.setManaged(true);
        drawer.toFront();
        TranslateTransition t = new TranslateTransition(Duration.millis(250), drawer);
        t.setToX(0);
        t.play();
    }

    private void closeMenu() {
        isMenuOpen = false;
        TranslateTransition t = new TranslateTransition(Duration.millis(250), drawer);
        t.setToX(-220);
        t.setOnFinished(e -> drawer.setManaged(false));
        t.play();
    }

    @FXML private void onVolunteersClick() { closeMenu(); loadView("/ru/demo/demo2/volunteers-view.fxml"); }
    @FXML private void onEventTypesClick() { closeMenu(); loadView("/ru/demo/demo2/event-types-view.fxml"); }
    @FXML private void onEventsClick() { closeMenu(); loadView("/ru/demo/demo2/events-view.fxml"); }
    @FXML private void onParticipationsClick() { closeMenu(); loadView("/ru/demo/demo2/participations-view.fxml"); }
    @FXML private void onCertificatesClick() { closeMenu(); loadView("/ru/demo/demo2/certificates-view.fxml"); }
    @FXML private void onStatisticsClick() { closeMenu(); loadView("/ru/demo/demo2/statistics-view.fxml"); }

    private void loadView(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Node view = loader.load();
            mainContainer.setCenter(view);
        } catch (Exception e) { 
            new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR, 
                "Ошибка загрузки представления: " + e.getMessage(), 
                javafx.scene.control.ButtonType.OK).showAndWait();
        }
    }
}
