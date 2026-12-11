package org.example.pixelrent.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.example.pixelrent.bbdd.PersistenceException;
import org.example.pixelrent.dao.PixelRentRepository;
import org.example.pixelrent.model.Cliente;

import java.util.ArrayList;
import java.util.List;

public class ClientesController {

    @FXML
    private TextField txtRut;

    @FXML
    private TextField txtNombreCompleto;

    @FXML
    private TextField txtTelefono;

    @FXML
    private TextField txtBuscarCliente;

    @FXML
    private Button btnGuardarCliente;

    @FXML
    private Button btnActualizarCliente;

    @FXML
    private Button btnEliminarCliente;

    @FXML
    private Button btnLimpiarCliente;

    @FXML
    private Button btnSeleccionarCliente;

    @FXML
    private TableView<Cliente> tblClientes;

    @FXML
    private TableColumn<Cliente, String> colClienteRut;

    @FXML
    private TableColumn<Cliente, String> colClienteNombre;

    @FXML
    private TableColumn<Cliente, String> colClienteTelefono;

    private PixelRentRepository repository = new PixelRentRepository();
    private final List<Cliente> listaCompletaClientes = new ArrayList<>();
    private final ObservableList<Cliente> listaFiltradaClientes = FXCollections.observableArrayList();
    private Cliente clienteSeleccionado;

    @FXML
    public void initialize() {
        colClienteRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colClienteNombre.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        colClienteTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        tblClientes.setItems(listaFiltradaClientes);

        txtBuscarCliente.textProperty().addListener((obs, oldVal, newVal) -> filtrarClientes(newVal));

        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cargarClienteEnFormulario(newSel);
            }
        });

        cargarClientes();
        prepararModoNuevo();
    }

    public void setRepository(PixelRentRepository repository) {
        if (repository != null) {
            this.repository = repository;
            cargarClientes();
        }
    }

    public Cliente getClienteSeleccionado() {
        return clienteSeleccionado;
    }

    @FXML
    public void onGuardarCliente() {
        try {
            Cliente cliente = new Cliente(
                    txtRut.getText(),
                    txtNombreCompleto.getText(),
                    txtTelefono.getText()
            );
            repository.registrarCliente(cliente);
            cargarClientes();
            prepararModoNuevo();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente registrado", "El cliente fue guardado correctamente.");
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Validacion rechazada", e.getMessage());
        } catch (PersistenceException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    public void onActualizarCliente() {
        try {
            Cliente cliente = new Cliente(
                    txtRut.getText(),
                    txtNombreCompleto.getText(),
                    txtTelefono.getText()
            );
            repository.actualizarCliente(cliente);
            cargarClientes();
            prepararModoNuevo();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente actualizado", "Los datos del cliente fueron actualizados.");
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Validacion rechazada", e.getMessage());
        } catch (PersistenceException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    public void onEliminarCliente() {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin seleccion", "Seleccione un cliente en la tabla para eliminar.");
            return;
        }
        try {
            repository.eliminarCliente(seleccionado.getRut());
            cargarClientes();
            prepararModoNuevo();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente eliminado", "El cliente fue eliminado correctamente.");
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Operacion rechazada", e.getMessage());
        } catch (PersistenceException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    public void onLimpiarCliente() {
        prepararModoNuevo();
    }

    @FXML
    public void onSeleccionarCliente() {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin seleccion", "Seleccione un cliente de la tabla para enviarlo al arriendo.");
            return;
        }
        this.clienteSeleccionado = seleccionado;
        Stage stage = (Stage) btnSeleccionarCliente.getScene().getWindow();
        stage.close();
    }

    private void cargarClienteEnFormulario(Cliente cliente) {
        txtRut.setText(cliente.getRut());
        txtRut.setDisable(true);
        txtNombreCompleto.setText(cliente.getNombreCompleto());
        txtTelefono.setText(cliente.getTelefono());

        btnGuardarCliente.setDisable(true);
        btnActualizarCliente.setDisable(false);
        btnEliminarCliente.setDisable(false);
        btnSeleccionarCliente.setDisable(false);
    }

    private void prepararModoNuevo() {
        tblClientes.getSelectionModel().clearSelection();
        txtRut.clear();
        txtRut.setDisable(false);
        txtNombreCompleto.clear();
        txtTelefono.clear();

        btnGuardarCliente.setDisable(false);
        btnActualizarCliente.setDisable(true);
        btnEliminarCliente.setDisable(true);
        btnSeleccionarCliente.setDisable(true);
    }

    private void cargarClientes() {
        try {
            listaCompletaClientes.clear();
            listaCompletaClientes.addAll(repository.listarClientes());
            filtrarClientes(txtBuscarCliente.getText());
        } catch (PersistenceException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar clientes", e.getMessage());
        }
    }

    private void filtrarClientes(String filtro) {
        String termino = filtro == null ? "" : filtro.trim().toLowerCase();
        listaFiltradaClientes.clear();
        if (termino.isEmpty()) {
            listaFiltradaClientes.addAll(listaCompletaClientes);
            return;
        }
        for (Cliente c : listaCompletaClientes) {
            boolean coincideRut = c.getRut() != null && c.getRut().toLowerCase().contains(termino);
            boolean coincideNombre = c.getNombreCompleto() != null && c.getNombreCompleto().toLowerCase().contains(termino);
            boolean coincideTelefono = c.getTelefono() != null && c.getTelefono().toLowerCase().contains(termino);
            if (coincideRut || coincideNombre || coincideTelefono) {
                listaFiltradaClientes.add(c);
            }
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
