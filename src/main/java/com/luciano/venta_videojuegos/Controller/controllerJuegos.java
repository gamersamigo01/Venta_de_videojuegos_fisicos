package com.luciano.venta_videojuegos.Controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class controllerJuegos {
    @FXML
    private Label welcomeText;

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
}
