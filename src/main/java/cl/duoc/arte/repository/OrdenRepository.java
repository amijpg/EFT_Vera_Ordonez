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
    private static final int MAX_ORDENES_POR_CLIENTE = 5;

    private final ClienteDAO clienteDao;
    private final OrdenDAO ordenDao;

    public OrdenRepository(ClienteDAO clienteDao, OrdenDAO ordenDao) {
        this.clienteDao = clienteDao;
        this.ordenDao = ordenDao;
    }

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

    public List<OrdenDecoracion> buscar(String texto, String estado) {
        List<OrdenDecoracion> resultado = new ArrayList<>();
        for (OrdenDecoracion o : buscar(texto)) {

            boolean sinFiltro = estado == null || estado.equals("Todos");
            if (sinFiltro || o.getEstado().equals(estado)) {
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

    // Calcula el próximo código libre: busca el número más alto que existe y le suma 1.
    // Ejemplo: si el último es MUR-0002, devuelve MUR-0003.
    public String siguienteCodigoOrden() {
        int mayor = 0;
        for (OrdenDecoracion o : ordenes) {
            // substring(4) corta "MUR-" y deja solo los números ("0002"),
            // que luego pasamos a entero con Integer.parseInt.
            int numero = Integer.parseInt(o.getCodigo().substring(4));
            if (numero > mayor) {
                mayor = numero;
            }
        }

        // El siguiente número es el mayor + 1. Lo pasamos a texto para poder agregarle los ceros que faltan.
        String siguiente = String.valueOf(mayor + 1);

        // Mientras el texto tenga menos de 4 caracteres, le ponemos un 0 al inicio. Así 3 se convierte en "0003" y 12 en "0012".
        while (siguiente.length() < 4) {
            siguiente = "0" + siguiente;
        }

        return "MUR-" + siguiente;
    }

    // Igual que el de las órdenes, pero para clientes: si el último es ENT-0002, devuelve ENT-0003.
    public String siguienteCodigoCliente() {
        int mayor = 0;
        for (Cliente c : clientes) {
            // substring(4) corta "ENT-" y deja solo los números.
            int numero = Integer.parseInt(c.getCodigo().substring(4));
            if (numero > mayor) {
                mayor = numero;
            }
        }
        String siguiente = String.valueOf(mayor + 1);
        // Completamos con ceros a la izquierda hasta tener 4 dígitos.
        while (siguiente.length() < 4) {
            siguiente = "0" + siguiente;
        }
        return "ENT-" + siguiente;
    }
}