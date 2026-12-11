package org.example.pixelrent.dao;

import org.example.pixelrent.bbdd.ConexionBD;
import org.example.pixelrent.bbdd.PersistenceException;
import org.example.pixelrent.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public void insertar(Cliente cliente) throws PersistenceException {
        String sql = "INSERT INTO clientes (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenceException("No se pudo insertar el cliente en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenceException("Error SQL al insertar cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenceException {
        String sql = "UPDATE clientes SET nombre_completo = ?, telefono = ? WHERE rut = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getRut());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenceException("No se encontro el cliente para actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenceException("Error SQL al actualizar cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenceException {
        String sql = "DELETE FROM clientes WHERE rut = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenceException("No se encontro el cliente para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenceException("Error SQL al eliminar cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public Cliente buscarPorRut(String rut) throws PersistenceException {
        String sql = "SELECT rut, nombre_completo, telefono FROM clientes WHERE rut = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearCliente(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenceException("Error SQL al buscar cliente por RUT: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Cliente> listarTodos() throws PersistenceException {
        String sql = "SELECT rut, nombre_completo, telefono FROM clientes ORDER BY nombre_completo ASC";
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapearCliente(rs));
            }
            return clientes;
        } catch (SQLException e) {
            throw new PersistenceException("Error SQL al listar clientes: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existeRut(String rut) throws PersistenceException {
        String sql = "SELECT COUNT(*) AS total FROM clientes WHERE rut = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total") > 0;
                }
                return false;
            }
        } catch (SQLException e) {
            throw new PersistenceException("Error SQL al verificar RUT: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarArriendosPorCliente(String rut) throws PersistenceException {
        String sql = "SELECT COUNT(*) AS total FROM arriendos WHERE cliente_rut = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
                return 0;
            }
        } catch (SQLException e) {
            throw new PersistenceException("Error SQL al contar arriendos del cliente: " + e.getMessage(), e);
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );
    }
}
