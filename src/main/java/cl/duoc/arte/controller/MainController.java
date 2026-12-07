package cl.duoc.arte.controller;

import cl.duoc.arte.dao.ClienteMySQLDAO;
import cl.duoc.arte.dao.OrdenMySQLDAO;
import cl.duoc.arte.dao.PersistenciaException;
import cl.duoc.arte.model.OrdenDecoracion;
import cl.duoc.arte.model.ReglaNegocioException;
import cl.duoc.arte.repository.OrdenRepository;
import javafx.scene.control.ComboBox;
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
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MainController {

    // Estos campos se conectan con los elementos del .fxml por su fx:id (mismo nombre).
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private TableView<OrdenDecoracion> tabla;
    @FXML private TableColumn<OrdenDecoracion, String> colCodigo, colCliente, colTipo, colDescripcion, colEstado;
    @FXML private TableColumn<OrdenDecoracion, Number> colSectores, colValor;
    @FXML private Label lblTotal, lblSuma, lblEstado;

    // Único contacto con los datos: el Repository.
    private final OrdenRepository repositorio =
            new OrdenRepository(new ClienteMySQLDAO(), new OrdenMySQLDAO());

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

        cmbFiltroEstado.getItems().addAll("Todos", "Pendiente", "En proceso", "Finalizada");
        cmbFiltroEstado.setValue("Todos");
        cmbFiltroEstado.setOnAction(e -> filtrar(txtBuscar.getText()));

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

    // Muestra en la tabla solo las órdenes que coinciden con el texto buscado y con el estado elegido
    private void filtrar(String texto) {
        datos.setAll(repositorio.buscar(texto, cmbFiltroEstado.getValue()));
        actualizarTotales();
    }

    // Variante I4: el total y la suma se calculan sobre TODAS las órdenes
    // (no solo las filtradas) y se actualizan después de cada operación.
    private void actualizarTotales() {
        lblTotal.setText("Total de solicitudes: " + repositorio.getTotalOrdenes());
        lblSuma.setText("Suma de valores: $" + repositorio.getSumaValores());
    }

    // BOTONES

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
        // Abrimos el formulario vacío (null = no hay orden previa).
        if (abrirFormulario(null)) {
            filtrar(txtBuscar.getText());
            lblEstado.setText("Orden guardada correctamente.");
        }
    }

    @FXML
    private void editarOrden() {
        OrdenDecoracion seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblEstado.setText("Seleccione una orden de la tabla para editarla.");
            return;
        }
        if (abrirFormulario(seleccionada)) {
            filtrar(txtBuscar.getText());
            lblEstado.setText("Orden " + seleccionada.getCodigo() + " actualizada.");
        }
    }

    // Abre la ventana del formulario y espera a que se cierre.
    // Devuelve true si el usuario guardó (para saber si hay que refrescar la tabla).
    private boolean abrirFormulario(OrdenDecoracion orden) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/orden-form.fxml"));
            Parent raiz = loader.load();

            // Le pasamos al formulario el Repository y la orden a editar (o null).
            OrdenFormController formulario = loader.getController();
            formulario.iniciar(repositorio, orden);

            Stage ventana = new Stage();
            ventana.setTitle(orden == null ? "Nueva orden" : "Editar orden " + orden.getCodigo());
            // MODAL: no deja usar la ventana principal hasta cerrar esta.
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(crearEscena(raiz));
            ventana.showAndWait();

            return formulario.isGuardado();
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana: " + e.getMessage());
            return false;
        }
    }

    @FXML
    private void abrirClientes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/clientes-view.fxml"));
            Parent raiz = loader.load();

            // Le pasamos el Repository para que ambas ventanas trabajen con los mismos datos.
            ClientesController ventanaClientes = loader.getController();
            ventanaClientes.iniciar(repositorio);

            Stage ventana = new Stage();
            ventana.setTitle("Clientes");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(crearEscena(raiz));
            ventana.showAndWait();

            // Al volver, refrescamos la tabla por si cambió el nombre de algún cliente.
            filtrar(txtBuscar.getText());
            lblEstado.setText("Ventana de clientes cerrada.");
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana de clientes: " + e.getMessage());
        }
    }

    // AUXILIAR

    // Muestra el error en la barra de abajo y en una ventana de aviso.
    private void mostrarError(String mensaje) {
        lblEstado.setText(mensaje);
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    // Crea la escena de una ventana secundaria y le aplica la misma hoja de estilos.
    private Scene crearEscena(Parent raiz) {
        Scene escena = new Scene(raiz);
        escena.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        return escena;
    }
}