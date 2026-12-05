package cl.duoc.arte.dao;

import cl.duoc.arte.database.ConexionMySQL;
import cl.duoc.arte.model.Cliente;
import cl.duoc.arte.model.OrdenDecoracion;
import cl.duoc.arte.model.Pintura;
import cl.duoc.arte.model.Vinilo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class OrdenMySQLDAO implements OrdenDAO {

    // LISTAR:
    @Override
    public List<OrdenDecoracion> listar() {
        List<OrdenDecoracion> lista = new ArrayList<>();
        // Juntamos las tablas en una sola consulta:
        // - JOIN clientes: trae los datos del cliente de cada orden.
        // - LEFT JOIN pinturas y viniles: trae los datos propios de cada tipo.
        //   Se usa LEFT JOIN porque una orden está solo en UNA de las dos tablas;
        //   los datos de la otra llegan vacíos (null)
        String sql = "SELECT o.codigo, o.descripcion, o.sectores, o.estado, o.tipo, "
                + "c.codigo AS cod_cliente, c.nombre, c.correo, "
                + "p.metros2, p.superficie, v.material, v.acabado "
                + "FROM ordenes o "
                + "JOIN clientes c ON o.id_cliente = c.id "
                + "LEFT JOIN pinturas p ON p.id_orden = o.id "
                + "LEFT JOIN viniles v ON v.id_orden = o.id "
                + "ORDER BY o.codigo";
        try (Connection cn = ConexionMySQL.abrir();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            // Cada fila del resultado se convierte en un objeto que puede ser Pintura o Vinilo.
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar las órdenes", e);
        }
    }


    // GUARDAR:
    @Override
    public void guardar(OrdenDecoracion orden) {
        try (Connection cn = ConexionMySQL.abrir()) {
            // Apagamos el guardado automático
            cn.setAutoCommit(false);
            try {
                insertarOrden(cn, orden);     // 1) la fila general en "ordenes"
                insertarDetalle(cn, orden);   // 2) la fila del tipo en "pinturas" o "viniles"
                // Solo si los dos pasos salieron bien, confirmamos los cambios.
                cn.commit();
            } catch (SQLException | PersistenciaException e) {
                // Si algo falla, deshacemos TODO. Así nunca queda una orden a medias
                // (por ejemplo, la fila general sin su detalle).
                cn.rollback();
                throw e;
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            // Se rompió una regla de la base de datos: lo más común es un código repetido.
            throw new PersistenciaException("No se pudo guardar la orden " + orden.getCodigo()
                    + ": el código ya existe o un dato no cumple las reglas de la base de datos.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar la orden " + orden.getCodigo(), e);
        }
    }

    // 1: inserta la parte común de la orden.
    private void insertarOrden(Connection cn, OrdenDecoracion orden) throws SQLException {
        // En la tabla, el cliente se guarda con su número interno (id), pero el modelo solo
        // conoce su código. Con "SELECT ... FROM clientes WHERE codigo = ?" buscamos ese id
        // en el mismo momento de insertar.
        String sql = "INSERT INTO ordenes (codigo, descripcion, sectores, estado, tipo, id_cliente) "
                + "SELECT ?, ?, ?, ?, ?, id FROM clientes WHERE codigo = ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, orden.getCodigo());
            ps.setString(2, orden.getDescripcion());
            ps.setInt(3, orden.getCantidadSectores());
            ps.setString(4, orden.getEstado());
            ps.setString(5, orden.getTipo());
            ps.setString(6, orden.getCliente().getCodigo());
            // Si devuelve 0, no se encontró el cliente y no se insertó nada.
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("Cliente inexistente: " + orden.getCliente().getCodigo());
            }
        }
    }

    // 2: inserta los datos propios de Pintura o de Vinilo.
    private void insertarDetalle(Connection cn, OrdenDecoracion orden) throws SQLException {
        // "instanceof" pregunta: ¿esta orden es una Pintura? Si sí, la tratamos como tal
        // (el paréntesis (Pintura) le dice a Java "confía en mí, es una Pintura").
        if (orden instanceof Pintura) {
            Pintura p = (Pintura) orden;
            // Buscamos el id de la orden recién creada con su código.
            String sql = "INSERT INTO pinturas (id_orden, metros2, superficie) "
                    + "SELECT id, ?, ? FROM ordenes WHERE codigo = ?";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, p.getMetrosCuadrados());
                ps.setString(2, p.getSuperficie());
                ps.setString(3, p.getCodigo());
                ps.executeUpdate();
            }
        } else {
            Vinilo v = (Vinilo) orden;
            String sql = "INSERT INTO viniles (id_orden, material, acabado) "
                    + "SELECT id, ?, ? FROM ordenes WHERE codigo = ?";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, v.getMaterial());
                ps.setString(2, v.getAcabado());
                ps.setString(3, v.getCodigo());
                ps.executeUpdate();
            }
        }
    }

    // ACTUALIZAR:
    @Override
    public void actualizar(OrdenDecoracion orden) {
        try (Connection cn = ConexionMySQL.abrir()) {
            cn.setAutoCommit(false);
            try {
                // Parte común: descripción, sectores y estado. El código no cambia
                // (solo sirve para encontrar la orden) y va al final, por el WHERE.
                // Aquí no se cambia el cliente de la orden.
                String sql = "UPDATE ordenes SET descripcion = ?, sectores = ?, estado = ? "
                        + "WHERE codigo = ?";
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, orden.getDescripcion());
                    ps.setInt(2, orden.getCantidadSectores());
                    ps.setString(3, orden.getEstado());
                    ps.setString(4, orden.getCodigo());
                    // 0 filas cambiadas = ese código no existe: avisamos.
                    if (ps.executeUpdate() == 0) {
                        throw new PersistenciaException("Código inexistente: " + orden.getCodigo());
                    }
                }
                actualizarDetalle(cn, orden);
                cn.commit();
            } catch (SQLException | PersistenciaException e) {
                cn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la orden " + orden.getCodigo(), e);
        }
    }

    // Actualiza los datos propios de Pintura o de Vinilo.
    private void actualizarDetalle(Connection cn, OrdenDecoracion orden) throws SQLException {
        if (orden instanceof Pintura) {
            Pintura p = (Pintura) orden;
            // El detalle no tiene el código de la orden, solo su id. Por eso unimos (JOIN) con ordenes para poder buscar por código.
            String sql = "UPDATE pinturas p JOIN ordenes o ON p.id_orden = o.id "
                    + "SET p.metros2 = ?, p.superficie = ? "
                    + "WHERE o.codigo = ?";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, p.getMetrosCuadrados());
                ps.setString(2, p.getSuperficie());
                ps.setString(3, p.getCodigo());
                ps.executeUpdate();
            }
        } else {
            Vinilo v = (Vinilo) orden;
            String sql = "UPDATE viniles vi JOIN ordenes o ON vi.id_orden = o.id "
                    + "SET vi.material = ?, vi.acabado = ? "
                    + "WHERE o.codigo = ?";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, v.getMaterial());
                ps.setString(2, v.getAcabado());
                ps.setString(3, v.getCodigo());
                ps.executeUpdate();
            }
        }
    }

    // ELIMINAR:
    @Override
    public void eliminar(String codigo) {
        // Basta con borrar la fila de "ordenes": las tablas pinturas y viniles tienen
        // ON DELETE CASCADE, que significa "si borran la orden, borra también su detalle".
        String sql = "DELETE FROM ordenes WHERE codigo = ?";
        try (Connection cn = ConexionMySQL.abrir();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("Código inexistente: " + codigo);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la orden " + codigo, e);
        }
    }


    // CONTAR:
    @Override
    public int contarPorCliente(String codigoCliente) {
        // COUNT(*) cuenta filas. Contamos todas las órdenes del cliente, sin mirar su estado, porque la regla dice "máximo 5 contando todos los estados".
        String sql = "SELECT COUNT(*) FROM ordenes o "
                + "JOIN clientes c ON o.id_cliente = c.id "
                + "WHERE c.codigo = ?";
        try (Connection cn = ConexionMySQL.abrir();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigoCliente);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();               // el resultado siempre trae exactamente una fila
                return rs.getInt(1);     // la columna 1 es el número contado
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar las órdenes del cliente " + codigoCliente, e);
        }
    }


    // AUXILIAR

    private OrdenDecoracion mapear(ResultSet rs) throws SQLException {
        // Primero armamos el cliente de la orden.
        Cliente cliente = new Cliente(rs.getString("cod_cliente"),
                rs.getString("nombre"),
                rs.getString("correo"));
        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        int sectores = rs.getInt("sectores");
        String tipo = rs.getString("tipo");

        OrdenDecoracion orden;
        // La columna "tipo" nos dice qué clase crear. El estado se manda como "Pendiente" porque el constructor lo ignora; el estado real se pone justo después.
        if ("Pintura".equals(tipo)) {
            orden = new Pintura(codigo, descripcion, sectores, "Pendiente", cliente,
                    rs.getInt("metros2"), rs.getString("superficie"));
        } else if ("Vinilo".equals(tipo)) {
            orden = new Vinilo(codigo, descripcion, sectores, "Pendiente", cliente,
                    rs.getString("material"), rs.getString("acabado"));
        } else {
            throw new PersistenciaException("Tipo de orden desconocido: " + tipo);
        }
        // Ponemos el estado que tenía guardado la base de datos.
        orden.setEstado(rs.getString("estado"));
        return orden;
    }
}