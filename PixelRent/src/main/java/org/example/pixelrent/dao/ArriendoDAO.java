package org.example.pixelrent.dao;

import org.example.pixelrent.bbdd.PersistenceException;
import org.example.pixelrent.model.Arriendo;

import java.util.List;

public interface ArriendoDAO {
    void insertar(Arriendo arriendo) throws PersistenceException;

    void actualizar(Arriendo arriendo) throws PersistenceException;

    void actualizarMontos(Arriendo arriendo) throws PersistenceException;

    void eliminar(String codigo) throws PersistenceException;

    Arriendo buscarPorCodigo(String codigo) throws PersistenceException;

    List<Arriendo> listarTodos() throws PersistenceException;

    List<Arriendo> listarPorCliente(String rut) throws PersistenceException;

    boolean existeCodigo(String codigo) throws PersistenceException;

    int contarActivosPorTipo(String tipoArriendo) throws PersistenceException;
}
