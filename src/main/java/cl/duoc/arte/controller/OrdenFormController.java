package cl.duoc.arte.controller;

import cl.duoc.arte.dao.PersistenciaException;
import cl.duoc.arte.model.Cliente;
import cl.duoc.arte.model.OrdenDecoracion;
import cl.duoc.arte.model.Pintura;
import cl.duoc.arte.model.ReglaNegocioException;
import cl.duoc.arte.model.Vinilo;
import cl.duoc.arte.repository.OrdenRepository;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;

// Controlador de la ventana para crear o editar una orden.
// La misma ventana sirve para las dos cosas: si "original" es null, se está creando;
// si trae una orden, se está editando.
public class OrdenFormController {

    @FXML private Label lblTitulo, lblMensaje;
    @FXML private TextField txtCodigo, txtDescripcion, txtSectores, txtMetros;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<String> cmbTipo, cmbEstado, cmbSuperficie, cmbMaterial, cmbAcabado;
    @FXML private GridPane panelPintura, panelVinilo;
    @FXML private Button btnNuevoCliente;

    private OrdenRepository repositorio;
    private OrdenDecoracion original;   // null = orden nueva
    private boolean guardado = false;   // el controlador principal lo consulta al cerrar

    // Se ejecuta solo cuando se abre la ventana: llena las listas desplegables.
    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll("Pintura", "Vinilo");
        cmbEstado.getItems().addAll("Pendiente", "En proceso", "Finalizada");
        cmbSuperficie.getItems().addAll("Lisa", "Rugosa");
        cmbMaterial.getItems().addAll("Papel", "PVC");
        cmbAcabado.getItems().addAll("Mate", "Brillante");
        cmbEstado.setValue("Pendiente");

        // Cuando cambia el tipo, se activan los campos que corresponden.
        cmbTipo.setOnAction(e -> mostrarPanelSegunTipo());
        mostrarPanelSegunTipo();
    }

    // Lo llama el controlador principal justo después de abrir la ventana.
    // Si "orden" es null, prepara el formulario para crear; si no, para editar.
    public void iniciar(OrdenRepository repositorio, OrdenDecoracion orden) {
        this.repositorio = repositorio;
        this.original = orden;
        cargarClientes();

        if (orden == null) {
            lblTitulo.setText("Nueva orden");
            txtCodigo.setText(repositorio.siguienteCodigoOrden());
            // Toda orden nueva parte "Pendiente", así que no se deja cambiar.
            cmbEstado.setDisable(true);
            mostrarPanelSegunTipo();
        } else {
            lblTitulo.setText("Editar orden " + orden.getCodigo());
            // Código, cliente y tipo no se cambian al editar: el código es inmutable,
            // y cambiar el tipo obligaría a mover la orden de una tabla a otra.
            txtCodigo.setText(orden.getCodigo());
            txtCodigo.setDisable(true);
            cmbCliente.setValue(orden.getCliente());
            cmbCliente.setDisable(true);
            cmbTipo.setValue(orden.getTipo());
            cmbTipo.setDisable(true);
            // Si el cliente no se puede cambiar, registrar uno nuevo tampoco tiene sentido.
            btnNuevoCliente.setDisable(true);

            txtDescripcion.setText(orden.getDescripcion());
            txtSectores.setText(String.valueOf(orden.getCantidadSectores()));
            cmbEstado.setValue(orden.getEstado());

            // Datos propios de cada tipo. "instanceof" pregunta qué tipo de orden es.
            if (orden instanceof Pintura) {
                Pintura p = (Pintura) orden;
                txtMetros.setText(String.valueOf(p.getMetrosCuadrados()));
                cmbSuperficie.setValue(p.getSuperficie());
            } else {
                Vinilo v = (Vinilo) orden;
                cmbMaterial.setValue(v.getMaterial());
                cmbAcabado.setValue(v.getAcabado());
            }
            mostrarPanelSegunTipo();
        }
    }

    // Deja activos solo los campos del tipo elegido. Los del otro tipo quedan
    // visibles pero deshabilitados (grises): el enunciado pide "habilitar", no "ocultar".
    // Si todavía no se elige tipo, los dos paneles quedan apagados.
    private void mostrarPanelSegunTipo() {
        String tipo = cmbTipo.getValue();
        boolean esPintura = "Pintura".equals(tipo);
        boolean esVinilo = "Vinilo".equals(tipo);
        panelPintura.setDisable(!esPintura);
        panelVinilo.setDisable(!esVinilo);
    }

    @FXML
    private void guardar() {
        lblMensaje.setText("");
        try {
            OrdenDecoracion orden = construirOrden();
            if (original == null) {
                repositorio.agregarOrden(orden);    // aquí se revisa la regla R2
            } else {
                repositorio.modificarOrden(orden);
            }
            guardado = true;
            cerrar();
        } catch (NumberFormatException e) {
            // Pasa cuando escriben letras (o nada) donde va un número.
            lblMensaje.setText("Los sectores y los metros cuadrados deben ser números enteros.");
        } catch (ReglaNegocioException e) {
            // Una regla del negocio no se cumple: código mal escrito, sectores fuera de rango,
            // cliente con 5 órdenes, etc. El mensaje viene del modelo o del Repository.
            lblMensaje.setText(e.getMessage());
        } catch (PersistenciaException e) {
            lblMensaje.setText("Error de base de datos: " + e.getMessage());
        }
    }

    // Llena el combo con los clientes que hay en la base de datos.
    // Lo uso al abrir el formulario y después de registrar un cliente nuevo.
    private void cargarClientes() {
        cmbCliente.getItems().setAll(repositorio.listarClientes());
    }

    // Se ejecuta al presionar el botón "Nuevo cliente" (RF1).
    // Abre la ventana de clientes encima del formulario. Mientras esté abierta,
    // el formulario queda bloqueado, así no pierdo lo que ya había escrito.
    @FXML
    private void nuevoCliente() {
        try {
            // 1. Cargo el archivo de la ventana de clientes.
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/clientes-view.fxml"));
            Parent raiz = cargador.load();

            // 2. Le paso el mismo repositorio, para que guarde en la misma base de datos.
            ClientesController controlador = cargador.getController();
            controlador.iniciar(repositorio);

            // 3. Armo la ventana: título y bloqueo de la ventana de atrás.
            Stage ventana = new Stage();
            ventana.setTitle("Registrar cliente");
            ventana.initModality(Modality.APPLICATION_MODAL);

            // Para los estilos copio los del formulario, que ya tiene el CSS puesto.
            // Así no tengo que escribir el nombre del archivo otra vez.
            Scene escena = new Scene(raiz);
            escena.getStylesheets().addAll(txtCodigo.getScene().getStylesheets());
            ventana.setScene(escena);

            // 4. La muestro y ESPERO a que la cierren (el código se detiene aquí).
            ventana.showAndWait();

            // 5. Ya la cerraron: recargo el combo para que aparezca el cliente nuevo.
            //    Antes guardo cuál estaba elegido, porque recargar borra la selección.
            Cliente elegido = cmbCliente.getValue();
            cargarClientes();

            // Los clientes recargados son objetos nuevos, así que vuelvo a elegir
            // al mismo comparando por código, que es lo que identifica a cada cliente.
            if (elegido != null) {
                for (Cliente c : cmbCliente.getItems()) {
                    if (c.getCodigo().equals(elegido.getCodigo())) {
                        cmbCliente.setValue(c);
                    }
                }
            }
        } catch (IOException e) {
            lblMensaje.setText("No se pudo abrir la ventana de clientes.");
        }
    }

    // Arma el objeto Pintura o Vinilo con lo que escribió el usuario.
    // Si algún dato no cumple las reglas, el constructor del modelo lanza
    // una ReglaNegocioException, que se atrapa en guardar().
    private OrdenDecoracion construirOrden() {
        String codigo = txtCodigo.getText().trim();
        String descripcion = txtDescripcion.getText().trim();
        int sectores = Integer.parseInt(txtSectores.getText().trim());

        // Al editar, cliente y tipo vienen de la orden original; al crear, de las listas.
        Cliente cliente = (original == null) ? cmbCliente.getValue() : original.getCliente();
        String tipo = (original == null) ? cmbTipo.getValue() : original.getTipo();
        if (tipo == null) {
            throw new ReglaNegocioException("Debe elegir el tipo de orden: Pintura o Vinilo.");
        }

        OrdenDecoracion orden;
        if (tipo.equals("Pintura")) {
            int metros = Integer.parseInt(txtMetros.getText().trim());
            orden = new Pintura(codigo, descripcion, sectores, "Pendiente", cliente,
                    metros, cmbSuperficie.getValue());
        } else {
            orden = new Vinilo(codigo, descripcion, sectores, "Pendiente", cliente,
                    cmbMaterial.getValue(), cmbAcabado.getValue());
        }
        // El constructor siempre deja "Pendiente"; aquí ponemos el estado elegido.
        orden.setEstado(cmbEstado.getValue());
        return orden;
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }

    // Para que el controlador principal sepa si hay que refrescar la tabla.
    public boolean isGuardado() {
        return guardado;
    }
}