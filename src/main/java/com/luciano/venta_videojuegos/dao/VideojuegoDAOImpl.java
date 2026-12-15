package com.luciano.venta_videojuegos.dao;

import com.luciano.venta_videojuegos.conexion.ConexionDB;
import com.luciano.venta_videojuegos.model.*;
import com.mysql.cj.protocol.Resultset;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class VideojuegoDAOImpl implements VideojuegoDAO{

    private static final int MAX_JUEGOS_POR_CLIENTE = 5;
    private static final int MAX_ACTIVOS_POR_TIPO = 100;

    @Override
    public void guardar(Videojuego juego) throws SQLException {
        if (juego.getCliente() == null) {
            throw new IllegalArgumentException("Todo videojuego debe estar asociado a un cliente (C4).");
        }

        try (Connection conn = ConexionDB.getConnection()) {
            // Regla R2: máximo 5 videojuegos asociados por cliente
            int juegosDelCliente = contarPorCliente(conn, juego.getCliente().getIdCliente());
            if (juegosDelCliente >= MAX_JUEGOS_POR_CLIENTE) {
                throw new IllegalStateException(
                        "El cliente ya tiene el máximo permitido de " + MAX_JUEGOS_POR_CLIENTE + " videojuegos asociados (R2).");
            }

            // Regla R3: máximo 100 videojuegos por tipo que no estén en estado ENTREGADO
            int activosDelTipo = contarActivosPorTipo(conn, juego.getTipo());
            if (activosDelTipo >= MAX_ACTIVOS_POR_TIPO) {
                throw new IllegalStateException(
                        "Capacidad máxima alcanzada: ya existen " + MAX_ACTIVOS_POR_TIPO + " juegos activos de " + juego.getTipo() + " (R3).");
            }

            // C5: generar código correlativo único VG-XXX-0000
            String codigoGenerado = generarSiguienteCodigo(conn, juego.getPrefijoPlataforma());

            String sql = """
                    INSERT INTO videojuegos (
                        codigo, tipo, nombre, peso_gb, idioma,
                        compatible_control, tiene_audio_3d,
                        formato_fisico, soporte_portatil,
                        compatibilidad_windows, resolucion,
                        mejora, precio_final, estado, cliente_id
                    ) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
                    """;

            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, codigoGenerado);
                ps.setString(2, juego.getTipo());
                ps.setString(3, juego.getNombre());
                ps.setInt(4, juego.getPeso_gb());
                ps.setString(5, juego.getIdioma());

                ps.setNull(6, Types.BOOLEAN);
                ps.setNull(7, Types.BOOLEAN);
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.BOOLEAN);
                ps.setNull(10, Types.BOOLEAN);
                ps.setNull(11, Types.VARCHAR);
                ps.setBoolean(12, false);

                if (juego instanceof playStation_5 ps5) {
                    ps.setBoolean(6, ps5.isCompatibleControl());
                    ps.setBoolean(7, ps5.isTieneAudio3D());
                    ps.setBoolean(12, ps5.isMejorable());
                } else if (juego instanceof nintendo_Switch_2 sw) {
                    ps.setString(8, sw.getFormatoFisico());
                    ps.setBoolean(9, sw.isSoportePortatil());
                    ps.setBoolean(12, sw.isMejorable());
                } else if (juego instanceof xbox_series xbox) {
                    ps.setBoolean(10, xbox.isCompatibilidadWindows());
                    ps.setString(11, xbox.getResolucion());
                }

                // Polimorfismo mediante ICalculable (C3)
                ps.setDouble(13, juego.calcularPrecio());
                // Todo videojuego nuevo inicia en DISPONIBLE (C6)
                ps.setString(14, EstadoVideojuego.DISPONIBLE.name());
                ps.setInt(15, juego.getCliente().getIdCliente());

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        juego.setId(rs.getInt(1));
                    }
                }
                juego.asignarCodigoInicial(codigoGenerado);
            }
        }
    }

    @Override
    public List<Videojuego> listarTodos() throws SQLException{
        List<Videojuego> lista = new ArrayList<>();
        String sql = """
                SELECT v.*,
                       c.id_cliente, c.nombre AS c_nombre, c.telefono AS c_telefono, c.correo AS c_correo
                FROM videojuegos v
                INNER JOIN clientes c ON v.cliente_id = c.id_cliente
                ORDER BY v.id ASC
                """;

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String tipo = rs.getString("tipo");
                String nombre = rs.getString("nombre");
                int peso = rs.getInt("peso_gb");
                String idioma = rs.getString("idioma");

                Videojuego juego = null;

                if ("PlayStation 5".equals(tipo)) {
                    playStation_5 ps5 = new playStation_5(
                            id, nombre, peso, idioma,
                            rs.getBoolean("compatible_control"),
                            rs.getBoolean("tiene_audio_3d")
                    );
                    ps5.setMejorable(rs.getBoolean("mejora"));
                    juego = ps5;
                } else if ("Nintendo Switch 2".equals(tipo)) {
                    nintendo_Switch_2 sw = new nintendo_Switch_2(
                            id, nombre, peso, idioma,
                            rs.getString("formato_fisico"),
                            rs.getBoolean("soporte_portatil")
                    );
                    sw.setMejorable(rs.getBoolean("mejora"));
                    juego = sw;
                } else if ("Xbox Series".equals(tipo)) {
                    juego = new xbox_series(
                            id, nombre, peso, idioma,
                            rs.getBoolean("compatibilidad_windows"),
                            rs.getString("resolucion")
                    );
                }

                if (juego != null) {
                    juego.asignarCodigoInicial(rs.getString("codigo"));
                    Cliente cliente = new Cliente(
                            rs.getInt("id_cliente"),
                            rs.getString("c_nombre"),
                            rs.getString("c_telefono"),
                            rs.getString("c_correo")
                    );
                    juego.setCliente(cliente);
                    // Se asigna el estado al final para no bloquear setCliente() si ya está ENTREGADO
                    juego.inicializarEstadoDesdeBD(EstadoVideojuego.valueOf(rs.getString("estado")));
                    lista.add(juego);
                }
            }
        }
        return lista;
    }

    @Override
    public void actualizarEstado(int id, EstadoVideojuego nuevoEstado) throws SQLException {
        String sql = "UPDATE videojuegos SET estado = ? WHERE id = ? AND estado <> 'ENTREGADO'";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado.name());
            ps.setInt(2, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new IllegalStateException("No se pudo actualizar: el juego está en estado Entregado o no existe (R1).");
            }
        }
    }

    @Override
    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM videojuegos where id = ? AND estado <> 'ENTREGADO'";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1,id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new IllegalStateException("No se puede eliminar un videojuego en estado Entregado (R1).");
            }
        }
    }

    @Override
    public int limpiarNoEntregados() throws SQLException {
        // Protege los registros ENTREGADO según R1
        String sql = "DELETE FROM videojuegos WHERE estado <> 'ENTREGADO'";
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement()) {
            return st.executeUpdate(sql);
        }
    }

    private int contarPorCliente(Connection conn, int idCliente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM videojuegos WHERE cliente_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private int contarActivosPorTipo(Connection conn, String tipo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM videojuegos WHERE tipo = ? AND estado <> 'ENTREGADO'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tipo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private String generarSiguienteCodigo(Connection conn, String prefijo) throws SQLException {
        String sql = "SELECT codigo FROM videojuegos WHERE codigo LIKE ? ORDER BY codigo DESC LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "VG-" + prefijo + "-%");
            try (ResultSet rs = ps.executeQuery()) {
                int siguiente = 1;
                if (rs.next()) {
                    String ultimo = rs.getString("codigo");
                    String numeroStr = ultimo.substring(ultimo.lastIndexOf('-') + 1);
                    siguiente = Integer.parseInt(numeroStr) + 1;
                }
                return String.format("VG-%s-%04d", prefijo, siguiente);
            }
        }
    }
}
