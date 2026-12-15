package com.luciano.venta_videojuegos.Controller;

import com.luciano.venta_videojuegos.model.Videojuego;
import com.luciano.venta_videojuegos.model.nintendo_Switch_2;
import com.luciano.venta_videojuegos.model.playStation_5;
import com.luciano.venta_videojuegos.model.xbox_series;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class controllerJuegos {

    //Label - Etiquetas

    @FXML  private Label lblTotalVenta;
    @FXML  private Label lblMensaje;

    //Campos de textos y el comboBox

    @FXML  private TextField txtId;
    @FXML  private TextField txtNombre;
    @FXML  private TextField txtPeso;
    @FXML  private TextField txtIdioma;
    @FXML  private ComboBox<String> cmbConsola;

    // Paneles y checkbox por consola (ps5, NSwitch2, Xbox)

    //PS5
    @FXML private VBox panelPs5;
    @FXML private CheckBox chkCompatibleControl;
    @FXML private CheckBox chkAudio3D;

    //Nintendo Switch 2
    @FXML private VBox panelSwitch;
    @FXML private TextField txtFormatoFisico;
    @FXML private CheckBox chkSoportePortatil;

    //Xbox
    @FXML private VBox panelXbox;
    @FXML private TextField txtResolucion;
    @FXML private CheckBox chkCompatibilidadWindows;

    //Tablas y columnas
    @FXML private TableView<Videojuego> tabla;
    @FXML private TableColumn<Videojuego, Integer> colId;
    @FXML private TableColumn<Videojuego, String> colNombre;
    @FXML private TableColumn<Videojuego, String> colConsola;
    @FXML private TableColumn<Videojuego, Integer> colPeso;
    @FXML private TableColumn<Videojuego, String> colIdioma;
    @FXML private TableColumn<Videojuego, String> colPrecioFinal;

    private final ObservableList<Videojuego> listaJuegos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Configurar columnas usando lambdas (evita errores de reflexión con module-info)
        colId.setCellValueFactory(data -> new
                SimpleIntegerProperty(data.getValue().getId()).asObject());
        colNombre.setCellValueFactory(data -> new
                SimpleStringProperty(data.getValue().getNombre()));
        colConsola.setCellValueFactory(data -> new
                SimpleStringProperty(data.getValue().getTipo()));
        colPeso.setCellValueFactory(data -> new
                SimpleIntegerProperty(data.getValue().getPeso_gb()).asObject());
        colIdioma.setCellValueFactory(data -> new
                SimpleStringProperty(data.getValue().getIdioma()));
        colPrecioFinal.setCellValueFactory(data ->
                new SimpleStringProperty(String.format("$%,.0f",
                        data.getValue().calculoPrecio()))
        );

        tabla.setItems(listaJuegos);
        // Muestra el panel inicial según el valor del ComboBox
        handleCambioConsola();
    }
}