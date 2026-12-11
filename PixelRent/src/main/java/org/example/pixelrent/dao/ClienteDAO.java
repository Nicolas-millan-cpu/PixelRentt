package org.example.pixelrent.dao;

import org.example.pixelrent.bbdd.PersistenceException;
import org.example.pixelrent.model.Cliente;

import java.util.List;

public interface ClienteDAO {
    void insertar(Cliente cliente) throws PersistenceException;

    void actualizar(Cliente cliente) throws PersistenceException;

    void eliminar(String rut) throws PersistenceException;

    Cliente buscarPorRut(String rut) throws PersistenceException;

    List<Cliente> listarTodos() throws PersistenceException;

    boolean existeRut(String rut) throws PersistenceException;

    int contarArriendosPorCliente(String rut) throws PersistenceException;
}
