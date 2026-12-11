package org.example.pixelrent.dao;

import org.example.pixelrent.bbdd.ConexionBD;
import org.example.pixelrent.bbdd.PersistenceException;
import org.example.pixelrent.model.Arriendo;
import org.example.pixelrent.model.ArriendoConsola;
import org.example.pixelrent.model.ArriendoJuego;
import org.example.pixelrent.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ArriendoDAOImpl implements ArriendoDAO {

    @Override
    public void insertar(Arriendo arriendo) throws PersistenceException {
        String sqlBase = "INSERT INTO arriendos (codigo, cliente_rut, tipo_arriendo, dias, estado, costo_base, descuento, costo_final) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlConsola = "INSERT INTO arriendos_consola (codigo, modelo, cantidad_controles) VALUES (?, ?, ?)";
        String sqlJuego = "INSERT INTO arriendos_juego (codigo, titulo, categoria) VALUES (?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psBase = conn.prepareStatement(sqlBase)) {
                    psBase.setString(1, arriendo.getCodigo());
                    psBase.setString(2, arriendo.getCliente().getRut());
                    psBase.setString(3, arriendo.getTipoArriendo());
                    psBase.setInt(4, arriendo.getDias());
                    psBase.setString(5, arriendo.getEstado());
                    psBase.setDouble(6, arriendo.getCostoBase());
                    psBase.setDouble(7, arriendo.getDescuento());
                    psBase.setDouble(8, arriendo.getCostoFinal());
                    if (psBase.executeUpdate() == 0) {
                        throw new PersistenceException("No se pudo registrar el arriendo base.");
                    }
                }

                if (arriendo instanceof ArriendoConsola) {
                    ArriendoConsola consola = (ArriendoConsola) arriendo;
                    try (PreparedStatement psConsola = conn.prepareStatement(sqlConsola)) {
                        psConsola.setString(1, consola.getCodigo());
                        psConsola.setString(2, consola.getModelo());
                        psConsola.setInt(3, consola.getCantidadControles());
                        if (psConsola.executeUpdate() == 0) {
                            throw new PersistenceException("No se pudo registrar el detalle del arriendo de consola.");
                        }
                    }
                } else if (arriendo instanceof ArriendoJuego) {
                    ArriendoJuego juego = (ArriendoJuego) arriendo;
                    try (PreparedStatement psJuego = conn.prepareStatement(sqlJuego)) {
                        psJuego.setString(1, juego.getCodigo());
                        psJuego.setString(2, juego.getTitulo());
                        psJuego.setString(3, juego.getCategoria());
                        if (psJuego.executeUpdate() == 0) {
                            throw new PersistenceException("No se pudo registrar el detalle del arriendo de juego.");
                        }
                    }
                } else {
                    throw new PersistenceException("Tipo de arriendo no soportado.");
                }

                conn.commit();
            } catch (PersistenceException | SQLException e) {
                conn.rollback();
                throw new PersistenceException("Error al insertar arriendo: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenceException("Error de conexion al insertar arriendo: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Arriendo arriendo) throws PersistenceException {
        String sqlBase = "UPDATE arriendos SET cliente_rut = ?, dias = ?, estado = ?, costo_base = ?, descuento = ?, costo_final = ? WHERE codigo = ?";
        String sqlConsola = "UPDATE arriendos_consola SET modelo = ?, cantidad_controles = ? WHERE codigo = ?";
        String sqlJuego = "UPDATE arriendos_juego SET titulo = ?, categoria = ? WHERE codigo = ?";

        try (Connection conn = ConexionBD.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psBase = conn.prepareStatement(sqlBase)) {
                    psBase.setString(1, arriendo.getCliente().getRut());
                    psBase.setInt(2, arriendo.getDias());
                    psBase.setString(3, arriendo.getEstado());
                    psBase.setDouble(4, arriendo.getCostoBase());
                    psBase.setDouble(5, arriendo.getDescuento());
                    psBase.setDouble(6, arriendo.getCostoFinal());
                    psBase.setString(7, arriendo.getCodigo());
                    if (psBase.executeUpdate() == 0) {
                        throw new PersistenceException("No se encontro el arriendo para actualizar.");
                    }
                }

                if (arriendo instanceof ArriendoConsola) {
                    ArriendoConsola consola = (ArriendoConsola) arriendo;
                    try (PreparedStatement psConsola = conn.prepareStatement(sqlConsola)) {
                        psConsola.setString(1, consola.getModelo());
                        psConsola.setInt(2, consola.getCantidadControles());
                        psConsola.setString(3, consola.getCodigo());
                        if (psConsola.executeUpdate() == 0) {
                            throw new PersistenceException("No se encontro el detalle de consola para actualizar.");
                        }
                    }
                } else if (arriendo instanceof ArriendoJuego) {
                    ArriendoJuego juego = (ArriendoJuego) arriendo;
                    try (PreparedStatement psJuego = conn.prepareStatement(sqlJuego)) {
                        psJuego.setString(1, juego.getTitulo());
                        psJuego.setString(2, juego.getCategoria());
                        psJuego.setString(3, juego.getCodigo());
                        if (psJuego.executeUpdate() == 0) {
                            throw new PersistenceException("No se encontro el detalle de juego para actualizar.");
                        }
                    }
                }

                conn.commit();
            } catch (PersistenceException | SQLException e) {
                conn.rollback();
                throw new PersistenceException("Error al actualizar arriendo: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenceException("Error de conexion al actualizar arriendo: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizarMontos(Arriendo arriendo) throws PersistenceException {
        String sql = "UPDATE arriendos SET costo_base = ?, descuento = ?, costo_final = ? WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, arriendo.getCostoBase());
            ps.setDouble(2, arriendo.getDescuento());
            ps.setDouble(3, arriendo.getCostoFinal());
            ps.setString(4, arriendo.getCodigo());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenceException("No se pudieron actualizar los montos del arriendo " + arriendo.getCodigo());
            }
        } catch (SQLException e) {
            throw new PersistenceException("Error SQL al actualizar montos del arriendo: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenceException {
        String sql = "DELETE FROM arriendos WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenceException("No se encontro el arriendo para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenceException("Error SQL al eliminar arriendo: " + e.getMessage(), e);
        }
    }

    @Override
    public Arriendo buscarPorCodigo(String codigo) throws PersistenceException {
        String sql = "SELECT a.codigo, a.cliente_rut, c.nombre_completo, c.telefono, a.tipo_arriendo, " +
                "a.dias, a.estado, a.costo_base, a.descuento, a.costo_final, " +
                "ac.modelo, ac.cantidad_controles, aj.titulo, aj.categoria " +
                "FROM arriendos a " +
                "INNER JOIN clientes c ON a.cliente_rut = c.rut " +
                "LEFT JOIN arriendos_consola ac ON a.codigo = ac.codigo " +
                "LEFT JOIN arriendos_juego aj ON a.codigo = aj.codigo " +
                "WHERE a.codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearArriendo(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenceException("Error SQL al buscar arriendo por codigo: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Arriendo> listarTodos() throws PersistenceException {
        String sql = "SELECT a.codigo, a.cliente_rut, c.nombre_completo, c.telefono, a.tipo_arriendo, " +
                "a.dias, a.estado, a.costo_base, a.descuento, a.costo_final, " +
                "ac.modelo, ac.cantidad_controles, aj.titulo, aj.categoria " +
                "FROM arriendos a " +
                "INNER JOIN clientes c ON a.cliente_rut = c.rut " +
                "LEFT JOIN arriendos_consola ac ON a.codigo = ac.codigo " +
                "LEFT JOIN arriendos_juego aj ON a.codigo = aj.codigo " +
                "ORDER BY a.codigo ASC";
        List<Arriendo> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearArriendo(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenceException("Error SQL al listar arriendos: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Arriendo> listarPorCliente(String rut) throws PersistenceException {
        String sql = "SELECT a.codigo, a.cliente_rut, c.nombre_completo, c.telefono, a.tipo_arriendo, " +
                "a.dias, a.estado, a.costo_base, a.descuento, a.costo_final, " +
                "ac.modelo, ac.cantidad_controles, aj.titulo, aj.categoria " +
                "FROM arriendos a " +
                "INNER JOIN clientes c ON a.cliente_rut = c.rut " +
                "LEFT JOIN arriendos_consola ac ON a.codigo = ac.codigo " +
                "LEFT JOIN arriendos_juego aj ON a.codigo = aj.codigo " +
                "WHERE a.cliente_rut = ? " +
                "ORDER BY a.codigo ASC";
        List<Arriendo> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearArriendo(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenceException("Error SQL al listar arriendos del cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenceException {
        String sql = "SELECT COUNT(*) AS total FROM arriendos WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total") > 0;
                }
                return false;
            }
        } catch (SQLException e) {
            throw new PersistenceException("Error SQL al verificar codigo de arriendo: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarActivosPorTipo(String tipoArriendo) throws PersistenceException {
        String sql = "SELECT COUNT(*) AS total FROM arriendos WHERE tipo_arriendo = ? AND estado IN ('Reservado', 'Entregado')";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tipoArriendo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
                return 0;
            }
        } catch (SQLException e) {
            throw new PersistenceException("Error SQL al contar arriendos activos por tipo: " + e.getMessage(), e);
        }
    }

    private Arriendo mapearArriendo(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("cliente_rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );
        String codigo = rs.getString("codigo");
        int dias = rs.getInt("dias");
        String estado = rs.getString("estado");
        String tipo = rs.getString("tipo_arriendo");

        Arriendo arriendo;
        if ("Consola".equals(tipo)) {
            arriendo = new ArriendoConsola(
                    codigo,
                    dias,
                    estado,
                    cliente,
                    rs.getString("modelo"),
                    rs.getInt("cantidad_controles")
            );
        } else {
            arriendo = new ArriendoJuego(
                    codigo,
                    dias,
                    estado,
                    cliente,
                    rs.getString("titulo"),
                    rs.getString("categoria")
            );
        }
        arriendo.setCostoBase(rs.getDouble("costo_base"));
        arriendo.setDescuento(rs.getDouble("descuento"));
        arriendo.setCostoFinal(rs.getDouble("costo_final"));
        return arriendo;
    }
}
