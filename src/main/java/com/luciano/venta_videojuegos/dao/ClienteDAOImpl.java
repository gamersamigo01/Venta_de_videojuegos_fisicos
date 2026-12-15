package com.luciano.venta_videojuegos.dao;

import com.luciano.venta_videojuegos.conexion.ConexionDB;
import com.luciano.venta_videojuegos.model.Cliente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO{
    @Override
    public List<Cliente> listarTodos() throws SQLException{
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id_cliente, nombre, telefono, correo FROM clientes ORDER BY nombre ASC";

        try(Connection conn = ConexionDB.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(new Cliente(
                        rs.getInt("id_cliente"),
                        rs.getString("nombre"),
                        rs.getString("teleforno"),
                        rs.getString("correo")
                ));
            }
        }return clientes;
    }

    @Override
    public void guardar(Cliente cliente) throws SQLException{
        String sql = "INSERT INTO clientes (nombre, telefono, correo) VALUES (?,?,?)";

        try(Connection conn = ConexionDB.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getCorreo());
            ps.executeUpdate();

            try(ResultSet rs = ps.getGeneratedKeys()) {
                if(rs.next()){
                    cliente.setIdCliente(rs.getInt(1));
                }
            }
        }
    }
}
