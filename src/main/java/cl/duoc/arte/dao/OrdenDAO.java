package cl.duoc.arte.dao;

import cl.duoc.arte.model.OrdenDecoracion;

import java.util.List;


public interface OrdenDAO {

    // Trae todas las órdenes, ya convertidas en objetos Pintura o Vinilo.
    List<OrdenDecoracion> listar();

    // Guarda una orden nueva (en la tabla ordenes y en la de su tipo).
    void guardar(OrdenDecoracion orden);

    // Cambia los datos de una orden que ya existe.
    void actualizar(OrdenDecoracion orden);

    // Borra una orden por su código.
    void eliminar(String codigo);

    // Cuenta cuántas órdenes tiene un cliente, en cualquier estado.
    // Sirve para la regla R2: máximo 5 solicitudes por cliente.
    int contarPorCliente(String codigoCliente);
}