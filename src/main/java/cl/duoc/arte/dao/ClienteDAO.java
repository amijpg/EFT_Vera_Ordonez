package cl.duoc.arte.dao;

import cl.duoc.arte.model.Cliente;

import java.util.List;


public interface ClienteDAO {

    // Trae todos los clientes guardados.
    List<Cliente> listar();

    // Guarda un cliente nuevo.
    void guardar(Cliente cliente);

    // Cambia el nombre y el correo de un cliente que ya existe. El código no cambia.
    void actualizar(Cliente cliente);

    // Borra un cliente. Solo necesita el código, porque con eso se identifica a cada cliente.
    void eliminar(String codigo);
}