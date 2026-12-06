package cl.duoc.arte.controller;

import cl.duoc.arte.dao.PersistenciaException;
import cl.duoc.arte.model.Cliente;
import cl.duoc.arte.model.ReglaNegocioException;
import cl.duoc.arte.repository.OrdenRepository;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

// Controlador de la ventana de clientes (crear, editar y eliminar).
public class ClientesController {

    @FXML private Label lblTitulo, lblMensaje;
    @FXML private TextField txtCodigo, txtNombre, txtCorreo;
    @FXML private TableView<Cliente> tabla;
    @FXML private TableColumn<Cliente, String> colCodigo, colNombre, colCorreo;

    private OrdenRepository repositorio;
    private final ObservableList<Cliente> datos = FXCollections.observableArrayList();

    // null = estamos creando un cliente nuevo; si tiene valor, estamos editando ese cliente.
    private Cliente seleccionado = null;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        colCorreo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCorreo()));
        tabla.setItems(datos);

        // Al hacer clic en una fila, sus datos pasan al formulario para poder editarlos.
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> {
            if (nuevo != null) {
                cargarEnFormulario(nuevo);
            }
        });
    }

    // Lo llama el controlador principal justo después de abrir la ventana.
    public void iniciar(OrdenRepository repositorio) {
        this.repositorio = repositorio;
        recargar();
        limpiar();
    }

    private void recargar() {
        datos.setAll(repositorio.listarClientes());
    }

    // Pasa los datos del cliente elegido a los cuadros de texto.
    private void cargarEnFormulario(Cliente cliente) {
        seleccionado = cliente;
        lblTitulo.setText("Editar cliente");
        txtCodigo.setText(cliente.getCodigo());
        // El código no se puede cambiar: es lo que identifica al cliente.
        txtCodigo.setDisable(true);
        txtNombre.setText(cliente.getNombre());
        txtCorreo.setText(cliente.getCorreo());
        lblMensaje.setText("");
    }

    // Deja el formulario listo para un cliente nuevo.
    @FXML
    private void limpiar() {
        seleccionado = null;
        tabla.getSelectionModel().clearSelection();
        lblTitulo.setText("Nuevo cliente");
        txtCodigo.setDisable(false);
        txtCodigo.setText(repositorio.siguienteCodigoCliente());
        txtNombre.clear();
        txtCorreo.clear();
        lblMensaje.setText("");
    }

    @FXML
    private void guardar() {
        try {
            // El constructor del modelo revisa las reglas (formato ENT-0000, nombre, correo).
            // Si algo está mal, lanza ReglaNegocioException con un mensaje claro.
            Cliente cliente = new Cliente(txtCodigo.getText().trim(),
                    txtNombre.getText().trim(),
                    txtCorreo.getText().trim());
            if (seleccionado == null) {
                repositorio.agregarCliente(cliente);
            } else {
                repositorio.modificarCliente(cliente);
            }
            recargar();
            limpiar();
            lblMensaje.setText("Cliente guardado correctamente.");
        } catch (ReglaNegocioException e) {
            lblMensaje.setText(e.getMessage());
        } catch (PersistenciaException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        if (seleccionado == null) {
            lblMensaje.setText("Seleccione un cliente de la tabla para eliminarlo.");
            return;
        }

        // Pedimos confirmación porque borrar no se puede deshacer.
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea eliminar al cliente " + seleccionado.getNombre() + "?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setHeaderText(null);
        ButtonType respuesta = confirmacion.showAndWait().orElse(ButtonType.NO);
        if (respuesta != ButtonType.YES) {
            return;
        }

        try {
            repositorio.eliminarCliente(seleccionado.getCodigo());
            recargar();
            limpiar();
            lblMensaje.setText("Cliente eliminado.");
        } catch (PersistenciaException e) {
            // Si el cliente tiene órdenes, la base de datos no lo deja borrar
            // y el DAO ya trae un mensaje claro explicándolo.
            lblMensaje.setText(e.getMessage());
        }
    }
}