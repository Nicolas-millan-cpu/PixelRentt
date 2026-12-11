package org.example.pixelrent.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.pixelrent.bbdd.PersistenceException;
import org.example.pixelrent.dao.PixelRentRepository;
import org.example.pixelrent.model.Arriendo;
import org.example.pixelrent.model.ArriendoConsola;
import org.example.pixelrent.model.ArriendoJuego;
import org.example.pixelrent.model.Cliente;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class MainController {

    @FXML
    private TextField txtCodigo;

    @FXML
    private ComboBox<Cliente> cmbCliente;

    @FXML
    private ComboBox<String> cmbTipoArriendo;

    @FXML
    private TextField txtDias;

    @FXML
    private ComboBox<String> cmbEstado;

    @FXML
    private ComboBox<String> cmbModelo;

    @FXML
    private TextField txtControles;

    @FXML
    private TextField txtTitulo;

    @FXML
    private ComboBox<String> cmbCategoria;

    @FXML
    private TextField txtBuscar;

    @FXML
    private Button btnGuardar;

    @FXML
    private Button btnActualizar;

    @FXML
    private Button btnEliminar;

    @FXML
    private Button btnLimpiar;

    @FXML
    private Button btnBuscar;

    @FXML
    private Button btnGestionClientes;

    @FXML
    private Label lblTotalArriendos;

    @FXML
    private Label lblSumaCostosFinales;

    @FXML
    private TableView<Arriendo> tblArriendos;

    @FXML
    private TableColumn<Arriendo, String> colCodigo;

    @FXML
    private TableColumn<Arriendo, String> colTipo;

    @FXML
    private TableColumn<Arriendo, String> colRut;

    @FXML
    private TableColumn<Arriendo, String> colCliente;

    @FXML
    private TableColumn<Arriendo, Integer> colDias;

    @FXML
    private TableColumn<Arriendo, String> colEstado;

    @FXML
    private TableColumn<Arriendo, Double> colCostoBase;

    @FXML
    private TableColumn<Arriendo, Double> colDescuento;

    @FXML
    private TableColumn<Arriendo, Double> colCostoFinal;

    @FXML
    private TableColumn<Arriendo, String> colDeposito;

    private final PixelRentRepository repository = new PixelRentRepository();
    private final List<Arriendo> listaCompletaArriendos = new ArrayList<>();
    private final ObservableList<Arriendo> listaFiltradaArriendos = FXCollections.observableArrayList();
    private final ObservableList<Cliente> listaClientes = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarCombos();
        configurarListeners();
        cargarClientes();
        cargarArriendos();
        prepararModoNuevo();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoArriendo"));
        colRut.setCellValueFactory(new PropertyValueFactory<>("clienteRut"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("clienteNombre"));
        colDias.setCellValueFactory(new PropertyValueFactory<>("dias"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colCostoBase.setCellValueFactory(new PropertyValueFactory<>("costoBase"));
        colDescuento.setCellValueFactory(new PropertyValueFactory<>("descuento"));
        colCostoFinal.setCellValueFactory(new PropertyValueFactory<>("costoFinal"));
        colDeposito.setCellValueFactory(new PropertyValueFactory<>("depositoTexto"));
        tblArriendos.setItems(listaFiltradaArriendos);
    }

    private void configurarCombos() {
        cmbCliente.setItems(listaClientes);
        cmbTipoArriendo.setItems(FXCollections.observableArrayList("Consola", "Juego"));
        cmbModelo.setItems(FXCollections.observableArrayList("PS5", "Xbox", "Switch"));
        cmbCategoria.setItems(FXCollections.observableArrayList("Estreno", "Clásico"));
        cmbEstado.setItems(FXCollections.observableArrayList("Reservado", "Entregado", "Devuelto"));
    }

    private void configurarListeners() {
        cmbTipoArriendo.valueProperty().addListener((obs, oldVal, newVal) -> actualizarCamposPorTipo(newVal));

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> filtrarTabla(newVal));

        tblArriendos.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cargarArriendoEnFormulario(newSel);
            }
        });
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esConsola = "Consola".equals(tipo);
        boolean esJuego = "Juego".equals(tipo);

        cmbModelo.setDisable(!esConsola);
        txtControles.setDisable(!esConsola);
        if (!esConsola) {
            cmbModelo.setValue(null);
            txtControles.clear();
        }

        txtTitulo.setDisable(!esJuego);
        cmbCategoria.setDisable(!esJuego);
        if (!esJuego) {
            txtTitulo.clear();
            cmbCategoria.setValue(null);
        }
    }

    @FXML
    public void onGuardar() {
        try {
            Arriendo nuevoArriendo = construirArriendoDesdeFormulario(true);
            repository.registrarArriendo(nuevoArriendo);
            cargarArriendos();
            prepararModoNuevo();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Registro exitoso", "El arriendo fue registrado correctamente.");
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de formato numerico", "Debe ingresar valores numericos validos en Dias y Cantidad de Controles.");
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Validacion rechazada", e.getMessage());
        } catch (PersistenceException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    public void onActualizar() {
        try {
            Arriendo editado = construirArriendoDesdeFormulario(false);
            repository.actualizarArriendo(editado);
            cargarArriendos();
            prepararModoNuevo();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Actualizacion exitosa", "El arriendo fue actualizado correctamente.");
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de formato numerico", "Debe ingresar valores numericos validos en Dias y Cantidad de Controles.");
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Validacion rechazada", e.getMessage());
        } catch (PersistenceException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    public void onEliminar() {
        Arriendo seleccionado = tblArriendos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin seleccion", "Seleccione un arriendo en la tabla para eliminar.");
            return;
        }
        try {
            repository.eliminarArriendo(seleccionado.getCodigo());
            cargarArriendos();
            prepararModoNuevo();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminacion exitosa", "El arriendo " + seleccionado.getCodigo() + " fue eliminado.");
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Validacion rechazada", e.getMessage());
        } catch (PersistenceException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    public void onLimpiar() {
        prepararModoNuevo();
    }

    @FXML
    public void onBuscar() {
        filtrarTabla(txtBuscar.getText());
    }

    @FXML
    public void onAbrirClientes() {
        try {
            URL fxmlUrl = MainController.class.getResource("/org/example/pixelrent/view/clientes-view.fxml");
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            ClientesController clientesController = loader.getController();
            clientesController.setRepository(repository);

            Stage stage = new Stage();
            stage.setTitle("PixelRent - Gestion de Clientes");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root, 760, 500));
            stage.showAndWait();

            cargarClientes();
            cargarArriendos();

            Cliente seleccionado = clientesController.getClienteSeleccionado();
            if (seleccionado != null) {
                for (Cliente c : listaClientes) {
                    if (c.getRut().equals(seleccionado.getRut())) {
                        cmbCliente.setValue(c);
                        break;
                    }
                }
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de vista", "No se pudo abrir la ventana de clientes: " + e.getMessage());
        }
    }

    private Arriendo construirArriendoDesdeFormulario(boolean esNuevo) {
        String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim();
        Cliente cliente = cmbCliente.getValue();
        String tipo = cmbTipoArriendo.getValue();
        String diasTexto = txtDias.getText() == null ? "" : txtDias.getText().trim();
        String estado = cmbEstado.getValue();

        if (codigo.isEmpty()) {
            throw new IllegalArgumentException("Campo Codigo: el codigo del arriendo es obligatorio.");
        }
        if (cliente == null) {
            throw new IllegalArgumentException("Campo Cliente: debe seleccionar un cliente.");
        }
        if (tipo == null || tipo.trim().isEmpty()) {
            throw new IllegalArgumentException("Campo Tipo: debe seleccionar Consola o Juego.");
        }
        if (diasTexto.isEmpty()) {
            throw new IllegalArgumentException("Campo Dias: los dias de arriendo son obligatorios.");
        }
        int dias = Integer.parseInt(diasTexto);

        if (esNuevo) {
            estado = "Reservado";
        } else if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("Campo Estado: debe seleccionar un estado.");
        }

        if ("Consola".equals(tipo)) {
            String modelo = cmbModelo.getValue();
            String controlesTexto = txtControles.getText() == null ? "" : txtControles.getText().trim();
            if (controlesTexto.isEmpty()) {
                throw new IllegalArgumentException("Campo Cantidad de Controles: la cantidad de controles es obligatoria.");
            }
            int controles = Integer.parseInt(controlesTexto);
            return new ArriendoConsola(codigo, dias, estado, cliente, modelo, controles);
        } else if ("Juego".equals(tipo)) {
            String titulo = txtTitulo.getText() == null ? "" : txtTitulo.getText().trim();
            String categoria = cmbCategoria.getValue();
            return new ArriendoJuego(codigo, dias, estado, cliente, titulo, categoria);
        } else {
            throw new IllegalArgumentException("Campo Tipo: tipo de arriendo no valido.");
        }
    }

    private void cargarArriendoEnFormulario(Arriendo arriendo) {
        txtCodigo.setText(arriendo.getCodigo());
        txtCodigo.setDisable(true);

        for (Cliente c : listaClientes) {
            if (c.getRut().equals(arriendo.getCliente().getRut())) {
                cmbCliente.setValue(c);
                break;
            }
        }

        cmbTipoArriendo.setValue(arriendo.getTipoArriendo());
        cmbTipoArriendo.setDisable(true);
        actualizarCamposPorTipo(arriendo.getTipoArriendo());

        txtDias.setText(String.valueOf(arriendo.getDias()));
        cmbEstado.setValue(arriendo.getEstado());
        cmbEstado.setDisable(false);

        if (arriendo instanceof ArriendoConsola) {
            ArriendoConsola consola = (ArriendoConsola) arriendo;
            cmbModelo.setValue(consola.getModelo());
            txtControles.setText(String.valueOf(consola.getCantidadControles()));
        } else if (arriendo instanceof ArriendoJuego) {
            ArriendoJuego juego = (ArriendoJuego) arriendo;
            txtTitulo.setText(juego.getTitulo());
            cmbCategoria.setValue(juego.getCategoria());
        }

        btnGuardar.setDisable(true);
        btnActualizar.setDisable(false);
        btnEliminar.setDisable(false);
    }

    private void prepararModoNuevo() {
        tblArriendos.getSelectionModel().clearSelection();
        txtCodigo.clear();
        txtCodigo.setDisable(false);
        cmbCliente.setValue(null);
        cmbTipoArriendo.setValue(null);
        cmbTipoArriendo.setDisable(false);
        txtDias.clear();
        cmbEstado.setValue("Reservado");
        cmbEstado.setDisable(true);
        cmbModelo.setValue(null);
        txtControles.clear();
        txtTitulo.clear();
        cmbCategoria.setValue(null);
        actualizarCamposPorTipo(null);

        btnGuardar.setDisable(false);
        btnActualizar.setDisable(true);
        btnEliminar.setDisable(true);
    }

    private void cargarClientes() {
        try {
            listaClientes.setAll(repository.listarClientes());
        } catch (PersistenceException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar clientes", e.getMessage());
        }
    }

    private void cargarArriendos() {
        try {
            listaCompletaArriendos.clear();
            listaCompletaArriendos.addAll(repository.listarArriendos());
            filtrarTabla(txtBuscar.getText());
            actualizarIndicadores();
        } catch (PersistenceException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar arriendos", e.getMessage());
        }
    }

    private void filtrarTabla(String filtro) {
        String termino = filtro == null ? "" : filtro.trim().toLowerCase();
        listaFiltradaArriendos.clear();
        if (termino.isEmpty()) {
            listaFiltradaArriendos.addAll(listaCompletaArriendos);
            return;
        }
        for (Arriendo arr : listaCompletaArriendos) {
            boolean coincideCodigo = arr.getCodigo() != null && arr.getCodigo().toLowerCase().contains(termino);
            boolean coincideRut = arr.getClienteRut() != null && arr.getClienteRut().toLowerCase().contains(termino);
            boolean coincideCliente = arr.getClienteNombre() != null && arr.getClienteNombre().toLowerCase().contains(termino);
            boolean coincideTipo = arr.getTipoArriendo() != null && arr.getTipoArriendo().toLowerCase().contains(termino);
            boolean coincideEstado = arr.getEstado() != null && arr.getEstado().toLowerCase().contains(termino);
            boolean coincideDetalle = arr.getDetalleResumen() != null && arr.getDetalleResumen().toLowerCase().contains(termino);

            if (coincideCodigo || coincideRut || coincideCliente || coincideTipo || coincideEstado || coincideDetalle) {
                listaFiltradaArriendos.add(arr);
            }
        }
    }

    private void actualizarIndicadores() {
        int totalArriendos = listaCompletaArriendos.size();
        double sumaFinales = 0.0;
        for (Arriendo arr : listaCompletaArriendos) {
            sumaFinales += arr.getCostoFinal();
        }
        lblTotalArriendos.setText(String.valueOf(totalArriendos));
        lblSumaCostosFinales.setText("$" + Math.round(sumaFinales));
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
