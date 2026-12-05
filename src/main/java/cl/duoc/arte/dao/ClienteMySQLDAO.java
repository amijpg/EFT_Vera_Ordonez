package cl.duoc.arte.dao;

import cl.duoc.arte.database.ConexionMySQL;
import cl.duoc.arte.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class ClienteMySQLDAO implements ClienteDAO {

    @Override
    public List<Cliente> listar() {
        List<Cliente> lista = new ArrayList<>();

        String sql = "SELECT codigo, nombre, correo FROM clientes ORDER BY codigo";

        try (Connection cn = ConexionMySQL.abrir();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Cliente(rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo")));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los clientes", e);
        }
    }

    @Override
    public void guardar(Cliente cliente) {

        String sql = "INSERT INTO clientes (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (Connection cn = ConexionMySQL.abrir();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, cliente.getCodigo());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getCorreo());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {

            throw new PersistenciaException("Ya existe un cliente con el código " + cliente.getCodigo(), e);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el cliente " + cliente.getCodigo(), e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) {

        String sql = "UPDATE clientes SET nombre = ?, correo = ? "
                + "WHERE codigo = ?";
        try (Connection cn = ConexionMySQL.abrir();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getCorreo());
            ps.setString(3, cliente.getCodigo());
            // La base de datos responde cuántas filas cambió. Si fue 0, ese código no existe,
            // y avisamos en vez de decir "listo" cuando no pasó nada.
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("Código inexistente: " + cliente.getCodigo());
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el cliente " + cliente.getCodigo(), e);
        }
    }

    @Override
    public void eliminar(String codigo) {
        String sql = "DELETE FROM clientes WHERE codigo = ?";
        try (Connection cn = ConexionMySQL.abrir();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            // Al actualizar: 0 filas significa que ese código no existía.
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("Código inexistente: " + codigo);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            // La base de datos no deja borrar un cliente que todavía tiene órdenes, porque esas órdenes quedarían
            // sin dueño.
            throw new PersistenciaException("No se puede eliminar el cliente " + codigo
                    + " porque tiene órdenes asociadas.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el cliente " + codigo, e);
        }
    }
}