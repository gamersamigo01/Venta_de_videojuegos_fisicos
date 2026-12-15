module com.luciano.venta_videojuegos {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;


    opens com.luciano.venta_videojuegos to javafx.fxml;
    exports com.luciano.venta_videojuegos;
    exports com.luciano.venta_videojuegos.Controller;
    opens com.luciano.venta_videojuegos.Controller to javafx.fxml;
}