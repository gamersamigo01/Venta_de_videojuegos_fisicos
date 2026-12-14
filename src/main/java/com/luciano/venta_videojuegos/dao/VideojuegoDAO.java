package com.luciano.venta_videojuegos.dao;
import com.luciano.venta_videojuegos.model.Videojuego;
import java.sql.SQLException;
import java.util.List;

public interface VideojuegoDAO {
    void guardar(Videojuego juego) throws SQLException;
    List<Videojuego> listarTodos() throws SQLException;
    void eliminar(int id) throws SQLException;
    void limpiarTodos() throws SQLException;
}

