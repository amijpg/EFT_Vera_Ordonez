package cl.duoc.arte.controller;

import cl.duoc.arte.dao.PersistenciaException;
import cl.duoc.arte.model.OrdenDecoracion;
import cl.duoc.arte.model.ReglaNegocioException;
import cl.duoc.arte.repository.OrdenRepository;

import javafx.beans.property.SimpleIntegerProperty;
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

public class MainController {

    // Estos campos se conectan con los elementos del .fxml por su fx:id (mismo nombre).
    @FXML private TextField txtBuscar;
    @FXML private TableView<OrdenDecoracion> tabla;
    @FXML private TableColumn<OrdenDecoracion, String> colCodigo, colCliente, colTipo, colDescripcion, colEstado;
    @FXML private TableColumn<OrdenDecoracion, Number> colSectores, colValor;
    @FXML private Label lblTotal, lblSuma, lblEstado;

    // Único contacto con los datos: el Repository.
    private final OrdenRepository repositorio = new OrdenRepository();

    // Lista "observable": la tabla se redibuja sola cada vez que esta lista cambia.
    private final ObservableList<OrdenDecoracion> datos = FXCollections.observableArrayList();

    // JavaFX ejecuta este método solo, una vez, cuando termina de armar la ventana.
    @FXML
    public void initialize() {
        // Le decimos a cada columna qué dato de la orden debe mostrar.
        // "d.getValue()" es la orden de esa fila.
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colCliente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCliente().getNombre()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colDescripcion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescripcion()));
        colSectores.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getCantidadSectores()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        // El valor no está guardado en ningún lado: se calcula en el momento.
        // Pintura y Vinilo lo hacen distinto (polimorfismo).
        colValor.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().calcularValor()));

        // Conectamos la tabla con la lista observable.
        tabla.setItems(datos);

        // Filtro en vivo: cada vez que cambia el texto del buscador, se vuelve a filtrar.
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> filtrar(nuevo));

        cargar();
    }

    // Trae los datos desde MySQL (vía Repository) y refresca la pantalla.
    private void cargar() {
        try {
            repositorio.cargarDatos();
            filtrar(txtBuscar.getText());
            lblEstado.setText("Datos cargados desde MySQL.");
        } catch (PersistenciaException e) {
            // Error de base de datos: apagada, clave mala, tabla inexistente...
            mostrarError("Error de base de datos: " + e.getMessage());
        }
    }

    // Muestra en la tabla solo las órdenes que coinciden con el texto buscado.
    // Si el buscador está vacío, se muestran todas.
    private void filtrar(String texto) {
        datos.setAll(repositorio.buscar(texto));
        actualizarTotales();
    }

    // Variante I4: el total y la suma se calculan sobre TODAS las órdenes
    // (no solo las filtradas) y se actualizan después de cada operación.
    private void actualizarTotales() {
        lblTotal.setText("Total de solicitudes: " + repositorio.getTotalOrdenes());
        lblSuma.setText("Suma de valores: $" + repositorio.getSumaValores());
    }

    // ----------------------------- BOTONES -----------------------------

    @FXML
    private void eliminarOrden() {
        OrdenDecoracion seleccionada = tabla.getSelectionModel().getSelectedItem();
        // Primero revisamos que haya una fila elegida.
        if (seleccionada == null) {
            lblEstado.setText("Seleccione una orden de la tabla para eliminarla.");
            return;
        }

        // Pedimos confirmación antes de borrar, porque no se puede deshacer.
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea eliminar la orden " + seleccionada.getCodigo() + "?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setHeaderText(null);
        ButtonType respuesta = confirmacion.showAndWait().orElse(ButtonType.NO);
        if (respuesta != ButtonType.YES) {
            return;
        }

        try {
            repositorio.eliminarOrden(seleccionada.getCodigo());
            filtrar(txtBuscar.getText());
            lblEstado.setText("Orden " + seleccionada.getCodigo() + " eliminada.");
        } catch (PersistenciaException e) {
            mostrarError("No se pudo eliminar: " + e.getMessage());
        }
    }

    // Estos tres botones abrirán ventanas nuevas en el paso 5.
    @FXML
    private void nuevaOrden() {
        lblEstado.setText("La ventana para crear órdenes se agrega en el paso 5.");
    }

    @FXML
    private void editarOrden() {
        lblEstado.setText("La ventana para editar órdenes se agrega en el paso 5.");
    }

    @FXML
    private void abrirClientes() {
        lblEstado.setText("La ventana de clientes se agrega en el paso 5.");
    }

    // ---------------------------- AUXILIAR ----------------------------

    // Muestra el error en la barra de abajo y en una ventana de aviso.
    private void mostrarError(String mensaje) {
        lblEstado.setText(mensaje);
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}