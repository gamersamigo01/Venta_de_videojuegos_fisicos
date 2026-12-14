package com.luciano.venta_videojuegos.dao;

import com.luciano.venta_videojuegos.conexion.ConexionDB;
import com.luciano.venta_videojuegos.model.*;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class VideojuegoDAOImpl {
    @Override
    public void guardar(Videojuego juego) throws SQLException {
        String sql = """
                INSERT INTO videojuegos (
                        tipo,nombre, peso_gb, idioma,
                        compatible_control,tiene_audio_3d,
                        formato_fisico, soporte_portatil,
                        compatibilidad_windows, resolucion,
                        mejora,precio_final
                ) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)
                """;
        try(Connection conn = ConexionDB.getConnection();
            PreparedStatement ps = com.prepareStatement(sql, Statemente.RETURN_GENERATED_KEYS)){

            ps.setString(1, juego.getTipo());
            ps.setString(2, juego.getNombre());
            ps.setInt(3, juego.getPeso_gb());
            ps.setString(4, juego.getIdioma());

            // Valores por defecto
            ps.setNull(5, Types.BOOLEAN);
            ps.setNull(6, Types.BOOLEAN);
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.BOOLEAN);
            ps.setNull(9, Types.BOOLEAN);
            ps.setNull(10, Types.VARCHAR);
            ps.setBoolean(11, false);

            if(juego instanceof playStation_5 ps5) {
                ps.setBoolean(5,ps5.isCompatibleControl());
                ps.setBoolean(6, ps5.isTieneAudio3D());
                ps.setBoolean(11, ps5.isMejorable());
            } else if (juego instanceof nintendo_Switch_2 sw) {
                ps.setString(7, sw.getFormatoFisico());
                ps.setBoolean(8, sw.isSoportePortatil());
                ps.setBoolean(11, sw.isMejorable());
            } else if (juego instanceof xbox_series xbox) {
                ps.setBoolean(9, xbox.isCompatibilidadWindows());
                ps.setString(10, xbox.getResolucion());
            }

            ps.setDouble(12, juego.getCalculoPrecio());
            ps.executeUpdate();

            // id autoincremental de la base de datos
            try(ResultSet rs = ps.getGeneratedKeys()){
                if(rs.next()){
                    juego.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
}
