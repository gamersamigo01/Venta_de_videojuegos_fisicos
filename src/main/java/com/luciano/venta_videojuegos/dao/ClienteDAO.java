package com.luciano.venta_videojuegos.dao;

import com.luciano.venta_videojuegos.model.Cliente;
import java.sql.SQLException;
import java.util.List;

public interface ClienteDAO {
    List<Cliente> listarTodos() throws SQLException;
    void guardar(Cliente cliente) throws SQLException;
}
