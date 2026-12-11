package org.example.pixelrent.dao;

import org.example.pixelrent.bbdd.PersistenceException;
import org.example.pixelrent.model.Arriendo;
import org.example.pixelrent.model.ArriendoConsola;
import org.example.pixelrent.model.ArriendoJuego;
import org.example.pixelrent.model.Cliente;

import java.util.List;

public class PixelRentRepository {
    private static final int MAX_ARRIENDOS_POR_CLIENTE = 3;
    private static final int MAX_CONSOLAS_SIN_DEVOLVER = 5;
    private static final int MAX_JUEGOS_SIN_DEVOLVER = 10;

    private final ClienteDAO clienteDAO;
    private final ArriendoDAO arriendoDAO;

    public PixelRentRepository() {
        this.clienteDAO = new ClienteDAOImpl();
        this.arriendoDAO = new ArriendoDAOImpl();
    }

    public List<Cliente> listarClientes() throws PersistenceException {
        return clienteDAO.listarTodos();
    }

    public Cliente buscarClientePorRut(String rut) throws PersistenceException {
        return clienteDAO.buscarPorRut(rut);
    }

    public void registrarCliente(Cliente cliente) throws PersistenceException {
        validarCliente(cliente);
        if (clienteDAO.existeRut(cliente.getRut())) {
            throw new IllegalArgumentException("Campo RUT: ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
        }
        clienteDAO.insertar(cliente);
    }

    public void actualizarCliente(Cliente cliente) throws PersistenceException {
        validarCliente(cliente);
        if (!clienteDAO.existeRut(cliente.getRut())) {
            throw new IllegalArgumentException("Campo RUT: no existe un cliente registrado con el RUT " + cliente.getRut() + ".");
        }
        clienteDAO.actualizar(cliente);
    }

    public void eliminarCliente(String rut) throws PersistenceException {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("Campo RUT: debe seleccionar un cliente para eliminar.");
        }
        int cantidadArriendos = clienteDAO.contarArriendosPorCliente(rut.trim());
        if (cantidadArriendos > 0) {
            throw new IllegalArgumentException("Campo Cliente: no se puede eliminar el cliente porque tiene " + cantidadArriendos + " arriendo(s) asociado(s).");
        }
        clienteDAO.eliminar(rut.trim());
    }

    public List<Arriendo> listarArriendos() throws PersistenceException {
        return arriendoDAO.listarTodos();
    }

    public void registrarArriendo(Arriendo arriendo) throws PersistenceException {
        validarArriendoNuevo(arriendo);

        if (arriendoDAO.existeCodigo(arriendo.getCodigo())) {
            throw new IllegalArgumentException("Campo Codigo: el codigo " + arriendo.getCodigo() + " ya esta registrado.");
        }

        Cliente clienteBD = clienteDAO.buscarPorRut(arriendo.getCliente().getRut());
        if (clienteBD == null) {
            throw new IllegalArgumentException("Campo Cliente: el cliente con RUT " + arriendo.getCliente().getRut() + " no existe.");
        }
        arriendo.setCliente(clienteBD);
        arriendo.setEstado("Reservado");

        int arriendosActualesCliente = clienteDAO.contarArriendosPorCliente(clienteBD.getRut());
        if (arriendosActualesCliente >= MAX_ARRIENDOS_POR_CLIENTE) {
            throw new IllegalArgumentException("Campo Cliente: el cliente ya alcanzo el maximo de " + MAX_ARRIENDOS_POR_CLIENTE + " arriendos permitidos.");
        }

        if (arriendo instanceof ArriendoConsola) {
            int consolasActivas = arriendoDAO.contarActivosPorTipo("Consola");
            if (consolasActivas >= MAX_CONSOLAS_SIN_DEVOLVER) {
                throw new IllegalArgumentException("Campo Tipo/Modelo: se alcanzo el limite maximo de " + MAX_CONSOLAS_SIN_DEVOLVER + " consolas sin devolver.");
            }
        } else if (arriendo instanceof ArriendoJuego) {
            int juegosActivos = arriendoDAO.contarActivosPorTipo("Juego");
            if (juegosActivos >= MAX_JUEGOS_SIN_DEVOLVER) {
                throw new IllegalArgumentException("Campo Tipo/Categoria: se alcanzo el limite maximo de " + MAX_JUEGOS_SIN_DEVOLVER + " juegos sin devolver.");
            }
        }

        int totalFuturoCliente = arriendosActualesCliente + 1;
        boolean aplicaDescuento = totalFuturoCliente >= 3;
        arriendo.calcularTotales(aplicaDescuento);

        arriendoDAO.insertar(arriendo);
        recalcularDescuentosCliente(clienteBD.getRut());
    }

    public void actualizarArriendo(Arriendo arriendoEditado) throws PersistenceException {
        validarArriendoEdicion(arriendoEditado);

        Arriendo arriendoActual = arriendoDAO.buscarPorCodigo(arriendoEditado.getCodigo());
        if (arriendoActual == null) {
            throw new IllegalArgumentException("Campo Codigo: no existe el arriendo con codigo " + arriendoEditado.getCodigo() + ".");
        }

        if (!arriendoActual.getTipoArriendo().equals(arriendoEditado.getTipoArriendo())) {
            throw new IllegalArgumentException("Campo Tipo: no se puede cambiar el tipo de arriendo una vez registrado.");
        }

        validarTransicionEstado(arriendoActual.getEstado(), arriendoEditado.getEstado());

        Cliente clienteNuevo = clienteDAO.buscarPorRut(arriendoEditado.getCliente().getRut());
        if (clienteNuevo == null) {
            throw new IllegalArgumentException("Campo Cliente: el cliente seleccionado no existe.");
        }
        arriendoEditado.setCliente(clienteNuevo);

        String rutAnterior = arriendoActual.getCliente().getRut();
        String rutNuevo = clienteNuevo.getRut();

        if (!rutAnterior.equals(rutNuevo)) {
            int arriendosClienteNuevo = clienteDAO.contarArriendosPorCliente(rutNuevo);
            if (arriendosClienteNuevo >= MAX_ARRIENDOS_POR_CLIENTE) {
                throw new IllegalArgumentException("Campo Cliente: el nuevo cliente ya alcanzo el maximo de " + MAX_ARRIENDOS_POR_CLIENTE + " arriendos.");
            }
        }

        boolean estabaActivo = "Reservado".equals(arriendoActual.getEstado()) || "Entregado".equals(arriendoActual.getEstado());
        boolean quedaraActivo = "Reservado".equals(arriendoEditado.getEstado()) || "Entregado".equals(arriendoEditado.getEstado());

        if (!estabaActivo && quedaraActivo) {
            if (arriendoEditado instanceof ArriendoConsola) {
                int consolasActivas = arriendoDAO.contarActivosPorTipo("Consola");
                if (consolasActivas >= MAX_CONSOLAS_SIN_DEVOLVER) {
                    throw new IllegalArgumentException("Campo Estado: no hay cupo disponible (maximo " + MAX_CONSOLAS_SIN_DEVOLVER + " consolas sin devolver).");
                }
            } else if (arriendoEditado instanceof ArriendoJuego) {
                int juegosActivos = arriendoDAO.contarActivosPorTipo("Juego");
                if (juegosActivos >= MAX_JUEGOS_SIN_DEVOLVER) {
                    throw new IllegalArgumentException("Campo Estado: no hay cupo disponible (maximo " + MAX_JUEGOS_SIN_DEVOLVER + " juegos sin devolver).");
                }
            }
        }

        int cantidadArriendosClienteNuevo = clienteDAO.contarArriendosPorCliente(rutNuevo);
        if (!rutAnterior.equals(rutNuevo)) {
            cantidadArriendosClienteNuevo = cantidadArriendosClienteNuevo + 1;
        }
        boolean aplicaDescuentoNuevo = cantidadArriendosClienteNuevo >= 3;
        arriendoEditado.calcularTotales(aplicaDescuentoNuevo);

        arriendoDAO.actualizar(arriendoEditado);

        recalcularDescuentosCliente(rutNuevo);
        if (!rutAnterior.equals(rutNuevo)) {
            recalcularDescuentosCliente(rutAnterior);
        }
    }

    public void eliminarArriendo(String codigo) throws PersistenceException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("Campo Codigo: debe seleccionar un arriendo para eliminar.");
        }
        Arriendo existente = arriendoDAO.buscarPorCodigo(codigo.trim());
        if (existente == null) {
            throw new IllegalArgumentException("Campo Codigo: no existe un arriendo con el codigo " + codigo.trim() + ".");
        }
        String rutCliente = existente.getCliente().getRut();
        arriendoDAO.eliminar(codigo.trim());
        recalcularDescuentosCliente(rutCliente);
    }

    private void recalcularDescuentosCliente(String rutCliente) throws PersistenceException {
        List<Arriendo> arriendosCliente = arriendoDAO.listarPorCliente(rutCliente);
        boolean aplicaDescuento = arriendosCliente.size() >= 3;
        for (Arriendo arr : arriendosCliente) {
            arr.calcularTotales(aplicaDescuento);
            arriendoDAO.actualizarMontos(arr);
        }
    }

    public void validarCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Campo Cliente: los datos del cliente son obligatorios.");
        }
        String rut = cliente.getRut() == null ? "" : cliente.getRut().trim();
        String nombre = cliente.getNombreCompleto() == null ? "" : cliente.getNombreCompleto().trim();
        String telefono = cliente.getTelefono() == null ? "" : cliente.getTelefono().trim();

        if (rut.isEmpty()) {
            throw new IllegalArgumentException("Campo RUT: el RUT es obligatorio y no puede estar vacio.");
        }
        if (rut.contains(".")) {
            throw new IllegalArgumentException("Campo RUT: el RUT no debe contener puntos (ejemplo valido: 12345678-9).");
        }
        if (!rut.matches("^\\d{7,8}-[0-9Kk]$")) {
            throw new IllegalArgumentException("Campo RUT: debe tener formato sin puntos y con guion (ejemplo: 12345678-9).");
        }

        if (nombre.isEmpty()) {
            throw new IllegalArgumentException("Campo Nombre Completo: el nombre completo es obligatorio.");
        }

        if (telefono.isEmpty()) {
            throw new IllegalArgumentException("Campo Telefono: el telefono es obligatorio.");
        }
        if (!telefono.matches("^\\d{9}$")) {
            throw new IllegalArgumentException("Campo Telefono: debe contener exactamente 9 digitos numericos.");
        }

        cliente.setRut(rut.toUpperCase());
        cliente.setNombreCompleto(nombre);
        cliente.setTelefono(telefono);
    }

    private void validarArriendoNuevo(Arriendo arriendo) {
        validarCamposComunesArriendo(arriendo);
        if (!"Reservado".equals(arriendo.getEstado())) {
            throw new IllegalArgumentException("Campo Estado: todo arriendo nuevo debe iniciar en estado Reservado.");
        }
        validarSubtipo(arriendo);
    }

    private void validarArriendoEdicion(Arriendo arriendo) {
        validarCamposComunesArriendo(arriendo);
        String estado = arriendo.getEstado();
        if (!"Reservado".equals(estado) && !"Entregado".equals(estado) && !"Devuelto".equals(estado)) {
            throw new IllegalArgumentException("Campo Estado: el estado seleccionado no es valido.");
        }
        validarSubtipo(arriendo);
    }

    private void validarCamposComunesArriendo(Arriendo arriendo) {
        if (arriendo == null) {
            throw new IllegalArgumentException("Campo Arriendo: los datos del arriendo son obligatorios.");
        }
        String codigo = arriendo.getCodigo() == null ? "" : arriendo.getCodigo().trim();
        if (codigo.isEmpty()) {
            throw new IllegalArgumentException("Campo Codigo: el codigo del arriendo es obligatorio.");
        }
        if (!codigo.matches("^AR-\\d{4}$")) {
            throw new IllegalArgumentException("Campo Codigo: debe tener el formato exacto AR-0000 (ejemplo: AR-0001).");
        }
        arriendo.setCodigo(codigo);

        if (arriendo.getCliente() == null || arriendo.getCliente().getRut() == null || arriendo.getCliente().getRut().trim().isEmpty()) {
            throw new IllegalArgumentException("Campo Cliente: debe asociar un cliente valido al arriendo.");
        }

        if (arriendo.getDias() < 1 || arriendo.getDias() > 14) {
            throw new IllegalArgumentException("Campo Dias: la cantidad de dias debe ser un entero entre 1 y 14.");
        }
    }

    private void validarSubtipo(Arriendo arriendo) {
        if (arriendo instanceof ArriendoConsola) {
            ArriendoConsola consola = (ArriendoConsola) arriendo;
            String modelo = consola.getModelo();
            if (modelo == null || modelo.trim().isEmpty()) {
                throw new IllegalArgumentException("Campo Modelo: debe seleccionar un modelo de consola.");
            }
            if (!"PS5".equals(modelo) && !"Xbox".equals(modelo) && !"Switch".equals(modelo)) {
                throw new IllegalArgumentException("Campo Modelo: solo se permiten los valores PS5, Xbox o Switch.");
            }
            if (consola.getCantidadControles() < 1 || consola.getCantidadControles() > 4) {
                throw new IllegalArgumentException("Campo Cantidad de Controles: debe ser un entero entre 1 y 4.");
            }
        } else if (arriendo instanceof ArriendoJuego) {
            ArriendoJuego juego = (ArriendoJuego) arriendo;
            String titulo = juego.getTitulo() == null ? "" : juego.getTitulo().trim();
            if (titulo.isEmpty()) {
                throw new IllegalArgumentException("Campo Titulo: el titulo del juego es obligatorio.");
            }
            if (titulo.length() > 50) {
                throw new IllegalArgumentException("Campo Titulo: el titulo del juego no puede superar los 50 caracteres.");
            }
            juego.setTitulo(titulo);

            String categoria = juego.getCategoria();
            if (categoria == null || categoria.trim().isEmpty()) {
                throw new IllegalArgumentException("Campo Categoria: debe seleccionar una categoria de juego.");
            }
            if (!"Estreno".equals(categoria) && !"Clásico".equals(categoria)) {
                throw new IllegalArgumentException("Campo Categoria: solo se permiten los valores Estreno o Clásico.");
            }
        } else {
            throw new IllegalArgumentException("Campo Tipo: debe seleccionar Consola o Juego.");
        }
    }

    private void validarTransicionEstado(String estadoActual, String estadoNuevo) {
        if (estadoActual.equals(estadoNuevo)) {
            return;
        }
        if ("Reservado".equals(estadoActual) && "Entregado".equals(estadoNuevo)) {
            return;
        }
        if ("Entregado".equals(estadoActual) && "Devuelto".equals(estadoNuevo)) {
            return;
        }
        throw new IllegalArgumentException("Campo Estado: transicion no permitida de '" + estadoActual + "' a '" + estadoNuevo + "'. Solo puede mantenerse o avanzar un paso (Reservado -> Entregado -> Devuelto).");
    }
}
