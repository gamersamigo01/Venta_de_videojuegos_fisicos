package com.luciano.venta_videojuegos.Controller;

import com.luciano.venta_videojuegos.dao.VideojuegoDAO;
import com.luciano.venta_videojuegos.dao.VideojuegoDAOImpl;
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

import java.sql.SQLException;

public class controllerJuegos {

    //Label - Etiquetas

    @FXML  private Label lblTotalVenta;
    @FXML  private Label lblMensaje;

    //Campos de textos y el comboBox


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
    @FXML private ComboBox<String> cmbFormatoFisico;
    @FXML private CheckBox chkSoportePortatil;

    //Xbox
    @FXML private VBox panelXbox;
    @FXML private ComboBox<String> cmbResolucion;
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
    private final VideojuegoDAO dao = new VideojuegoDAOImpl();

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
                new SimpleStringProperty(String.format("$%,.0f", data.getValue().getCalculoPrecio())));

        tabla.setItems(listaJuegos);
        // Muestra el panel inicial según el valor del ComboBox
        handleCambioConsola();
        try{
            listaJuegos.addAll(dao.listarTodos());
            actualizarTotal();
        }catch(SQLException e){
            lblMensaje.setText("Error al cargar datos desde MySQL: " + e.getMessage());
        }
    }
    @FXML
    private void handleCambioConsola(){
        String consola = cmbConsola.getValue();

        boolean esPs5 = "PlayStation 5".equals(consola);
        boolean esSwitch = "Nintendo Switch 2".equals(consola);
        boolean esXbox = "Xbox Series".equals(consola);

        mostrarPanel(panelPs5, esPs5);
        mostrarPanel(panelSwitch, esSwitch);
        mostrarPanel(panelXbox, esXbox);
    }

    @FXML
    private void handleAgregarJuego(){
        lblMensaje.setText("");

        try {
            int id = 0;
            String nombre = txtNombre.getText().trim();
            int peso = Integer.parseInt(txtPeso.getText().trim());
            String idioma = txtIdioma.getText().trim();
            String consola = cmbConsola.getValue();

            Videojuego nuevoJuego;

                //Opcion si es PlayStation 5
            if ("PlayStation 5".equals(consola)) {
                nuevoJuego = new playStation_5(
                        id, nombre, peso, idioma,
                        chkCompatibleControl.isSelected(),
                        chkAudio3D.isSelected()
                );
                //Opcion si es Nintendo switch 2
            } else if ("Nintendo Switch 2".equals(consola)) {
                nuevoJuego = new nintendo_Switch_2(
                        id, nombre, peso, idioma,
                        cmbFormatoFisico.getValue(),
                        chkSoportePortatil.isSelected()
                );
            } else {
                //Opcion si es Xbox
                nuevoJuego = new xbox_series(
                        id, nombre, peso, idioma,
                        chkCompatibilidadWindows.isSelected(),
                        cmbResolucion.getValue()
                );
            }

            dao.guardar(nuevoJuego);
            listaJuegos.add(nuevoJuego);
            actualizarTotal();
            limpiarFormulario();

        } catch (NumberFormatException e) {
            lblMensaje.setText("El Peso debe ser un número entero válido.");
        } catch (IllegalArgumentException e) {
            lblMensaje.setText(e.getMessage());
        } catch (SQLException e) {
            lblMensaje.setText("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void handleEliminarJuego(){
        Videojuego seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null){
            lblMensaje.setText("Selecciona un juego de la tabla a Eliminar. ");
            return;
        }
        listaJuegos.remove(seleccionado);
        actualizarTotal();
        lblMensaje.setText("");
    }

    @FXML
    private void handleLimpiarLista(){

        listaJuegos.clear();
        actualizarTotal();
        lblMensaje.setText("");
    }

    @FXML
    private void actualizarTotal(){
        double total = listaJuegos.stream().mapToDouble(Videojuego::getCalculoPrecio).sum();
        lblTotalVenta.setText(String.format("Total Venta: $%,.0f", total));

    }

    private void limpiarFormulario(){


        txtNombre.clear();
        txtPeso.clear();
        txtIdioma.clear();
        chkCompatibleControl.setSelected(false);
        chkAudio3D.setSelected(false);
        chkSoportePortatil.setSelected(false);
        chkCompatibilidadWindows.setSelected(false);

    }

    private void mostrarPanel(VBox panel, boolean visible){
        panel.setVisible(visible);
        panel.setManaged(visible);
    }




}