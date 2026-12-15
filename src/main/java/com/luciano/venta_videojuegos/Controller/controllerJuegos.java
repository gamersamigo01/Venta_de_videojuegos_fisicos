package com.luciano.venta_videojuegos.Controller;

import com.luciano.venta_videojuegos.dao.ClienteDAO;
import com.luciano.venta_videojuegos.dao.ClienteDAOImpl;
import com.luciano.venta_videojuegos.dao.VideojuegoDAO;
import com.luciano.venta_videojuegos.dao.VideojuegoDAOImpl;
import com.luciano.venta_videojuegos.model.*;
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

    @FXML  private ComboBox<Cliente> cmbCliente;
    @FXML  private TextField txtNombre;
    @FXML  private TextField txtPeso;
    @FXML  private ComboBox<String> cmbIdioma;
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
    @FXML private TableColumn<Videojuego, String> colCodigo;
    @FXML private TableColumn<Videojuego, String> colNombre;
    @FXML private TableColumn<Videojuego, String> colConsola;
    @FXML private TableColumn<Videojuego, String> colCliente;
    @FXML private TableColumn<Videojuego, String> colEstado;
    @FXML private TableColumn<Videojuego, Integer> colPeso;
    @FXML private TableColumn<Videojuego, String> colIdioma;
    @FXML private TableColumn<Videojuego, String> colPrecioFinal;

    private final ObservableList<Videojuego> listaJuegos = FXCollections.observableArrayList();
    private final VideojuegoDAO dao = new VideojuegoDAOImpl();
    private final ClienteDAO clienteDao= new ClienteDAOImpl();

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colNombre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNombre()));
        colConsola.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipo()));
        colCliente.setCellValueFactory(data -> {
            Cliente c = data.getValue().getCliente();
            return new SimpleStringProperty(c != null ? c.getNombre() : "Sin cliente");
        });
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado().getEtiqueta()));
        colPeso.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getPeso_gb()).asObject());
        colIdioma.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getIdioma()));
        // Polimorfismo a través de ICalculable.calcularPrecio() (C3)
        colPrecioFinal.setCellValueFactory(data ->
                new SimpleStringProperty(String.format("$%,.0f", data.getValue().calcularPrecio())));

        tabla.setItems(listaJuegos);
        handleCambioConsola();

        try {
            cmbCliente.getItems().addAll(clienteDao.listarTodos());
            if (!cmbCliente.getItems().isEmpty()) {
                cmbCliente.getSelectionModel().selectFirst();
            }
            listaJuegos.addAll(dao.listarTodos());
            actualizarTotal();
        } catch (SQLException e) {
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
            String idioma = cmbIdioma.getValue();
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