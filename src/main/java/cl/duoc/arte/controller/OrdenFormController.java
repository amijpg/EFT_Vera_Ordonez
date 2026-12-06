package cl.duoc.arte.controller;

import cl.duoc.arte.dao.PersistenciaException;
import cl.duoc.arte.model.Cliente;
import cl.duoc.arte.model.OrdenDecoracion;
import cl.duoc.arte.model.Pintura;
import cl.duoc.arte.model.ReglaNegocioException;
import cl.duoc.arte.model.Vinilo;
import cl.duoc.arte.repository.OrdenRepository;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

// Controlador de la ventana para crear o editar una orden.
// La misma ventana sirve para las dos cosas: si "original" es null, se está creando;
// si trae una orden, se está editando.
public class OrdenFormController {

    @FXML private Label lblTitulo, lblMensaje;
    @FXML private TextField txtCodigo, txtDescripcion, txtSectores, txtMetros;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<String> cmbTipo, cmbEstado, cmbSuperficie, cmbMaterial, cmbAcabado;
    @FXML private GridPane panelPintura, panelVinilo;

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

        // Cuando cambia el tipo, se muestran los campos que corresponden.
        cmbTipo.setOnAction(e -> mostrarPanelSegunTipo());
        mostrarPanelSegunTipo();
    }

    // Lo llama el controlador principal justo después de abrir la ventana.
    // Si "orden" es null, prepara el formulario para crear; si no, para editar.
    public void iniciar(OrdenRepository repositorio, OrdenDecoracion orden) {
        this.repositorio = repositorio;
        this.original = orden;
        cmbCliente.getItems().setAll(repositorio.listarClientes());

        if (orden == null) {
            lblTitulo.setText("Nueva orden");
            txtCodigo.setText(repositorio.siguienteCodigoOrden());
            // Toda orden nueva parte "Pendiente", así que no se deja cambiar.
            cmbEstado.setDisable(true);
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

    // Muestra los campos de Pintura o de Vinilo según el tipo elegido.
    // setManaged(false) además hace que el panel oculto no ocupe espacio.
    private void mostrarPanelSegunTipo() {
        boolean esPintura = "Pintura".equals(cmbTipo.getValue());
        boolean esVinilo = "Vinilo".equals(cmbTipo.getValue());
        panelPintura.setVisible(esPintura);
        panelPintura.setManaged(esPintura);
        panelVinilo.setVisible(esVinilo);
        panelVinilo.setManaged(esVinilo);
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

    // Arma el objeto Pintura o Vinilo con lo que escribió el usuario.
    // Si algún dato no cumple las reglas, el constructor del modelo lanza
    // ReglaNegocioException con un mensaje claro, y no se guarda nada.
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