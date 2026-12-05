package cl.duoc.arte.repository;

import cl.duoc.arte.dao.ClienteDAO;
import cl.duoc.arte.dao.ClienteMySQLDAO;
import cl.duoc.arte.dao.OrdenDAO;
import cl.duoc.arte.dao.OrdenMySQLDAO;
import cl.duoc.arte.model.Cliente;
import cl.duoc.arte.model.OrdenDecoracion;
import cl.duoc.arte.model.ReglaNegocioException;

import java.util.ArrayList;
import java.util.List;

// El Repository es el encargado de guarda las listas de clientes y órdenes en memoria y decide las reglas del negocio
public class OrdenRepository {

    // Regla R2: cada cliente puede tener como máximo 5 solicitudes, en cualquier estado.
    // La dejamos como constante para que, si cambia el número, se cambie en un solo lugar.
    private static final int MAX_ORDENES_POR_CLIENTE = 5;

    // Aquí se elige con qué se guardan los datos (MySQL).
    private final ClienteDAO clienteDao = new ClienteMySQLDAO();
    private final OrdenDAO ordenDao = new OrdenMySQLDAO();

    // Las listas en memoria. Son "tipadas": cada una guarda solo un tipo de objeto.
    private List<Cliente> clientes = new ArrayList<>();
    private List<OrdenDecoracion> ordenes = new ArrayList<>();

    // Trae los datos desde la base de datos y reemplaza las listas.
    public void cargarDatos() {
        clientes = clienteDao.listar();
        ordenes = ordenDao.listar();
    }

    // Devolvemos una COPIA de la lista, así quien la reciba no puede dañar la original.
    public List<Cliente> listarClientes() {
        return new ArrayList<>(clientes);
    }

    public List<OrdenDecoracion> listarOrdenes() {
        return new ArrayList<>(ordenes);
    }

    // CLIENTES

    public void agregarCliente(Cliente cliente) {
        clienteDao.guardar(cliente);
        cargarDatos();
    }

    public void modificarCliente(Cliente cliente) {
        clienteDao.actualizar(cliente);
        cargarDatos();
    }

    public void eliminarCliente(String codigo) {
        clienteDao.eliminar(codigo);
        cargarDatos();
    }

    // ÓRDENES

    public void agregarOrden(OrdenDecoracion orden) {
        // Antes de guardar, preguntamos a la base de datos cuántas órdenes tiene ya el cliente y contamos todas, sin importar su estado, porque así lo pide la regla R2.
        int actuales = ordenDao.contarPorCliente(orden.getCliente().getCodigo());
        if (actuales >= MAX_ORDENES_POR_CLIENTE) {
            throw new ReglaNegocioException("El cliente " + orden.getCliente().getCodigo()
                    + " ya tiene " + MAX_ORDENES_POR_CLIENTE + " solicitudes. No se pueden agregar más.");
        }
        ordenDao.guardar(orden);
        cargarDatos();
    }

    public void modificarOrden(OrdenDecoracion orden) {
        ordenDao.actualizar(orden);
        cargarDatos();
    }

    public void eliminarOrden(String codigo) {
        ordenDao.eliminar(codigo);
        cargarDatos();
    }

    // Búsqueda para el filtro en vivo: busca el texto en el código de la orden o en el nombre del cliente, sin fijarse en mayúsculas.
    public List<OrdenDecoracion> buscar(String texto) {
        List<OrdenDecoracion> resultado = new ArrayList<>();
        String buscado = texto == null ? "" : texto.trim().toLowerCase();
        for (OrdenDecoracion o : ordenes) {
            boolean porCodigo = o.getCodigo().toLowerCase().contains(buscado);
            boolean porCliente = o.getCliente().getNombre().toLowerCase().contains(buscado);
            if (porCodigo || porCliente) {
                resultado.add(o);
            }
        }
        return resultado;
    }

    //  TOTALES

    // Cantidad total de solicitudes registradas.
    public int getTotalOrdenes() {
        return ordenes.size();
    }

    // Suma de los valores de TODAS las órdenes. Cada orden calcula su propio valor
    // con calcularValor(): Pintura y Vinilo lo hacen distinto.
    public int getSumaValores() {
        int suma = 0;
        for (OrdenDecoracion o : ordenes) {
            suma += o.calcularValor();
        }
        return suma;
    }
}