package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import model.Producto;
import util.ConexionBD;

/**
 * DAO para operaciones CRUD y consultas sobre la tabla productos.
 */
public class ProductoDAO {

    private static final String SELECT_BASE =
            "SELECT p.id, p.codigo, p.nombre, p.descripcion, p.categoria_id, c.nombre AS nombre_categoria, "
                    + "p.precio_compra, p.precio_venta, p.stock_actual, p.stock_minimo, p.unidad_medida, "
                    + "p.activo, p.fecha_creacion "
                    + "FROM productos p INNER JOIN categorias c ON p.categoria_id = c.id ";

    public List<Producto> listarTodos(boolean soloActivos) throws SQLException {
        String sql = SELECT_BASE + (soloActivos ? "WHERE p.activo = TRUE " : "") + "ORDER BY p.nombre";
        List<Producto> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearProducto(rs));
            }
        }
        return lista;
    }

    public List<Producto> buscar(String criterio, boolean soloActivos) throws SQLException {
        String filtroActivo = soloActivos ? "AND p.activo = TRUE " : "";
        String sql = SELECT_BASE
                + "WHERE (p.codigo LIKE ? OR p.nombre LIKE ? OR c.nombre LIKE ?) "
                + filtroActivo
                + "ORDER BY p.nombre";
        String patron = "%" + criterio + "%";
        List<Producto> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patron);
            ps.setString(2, patron);
            ps.setString(3, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearProducto(rs));
                }
            }
        }
        return lista;
    }

    public List<Producto> listarStockBajo() throws SQLException {
        String sql = SELECT_BASE
                + "WHERE p.activo = TRUE AND p.stock_actual <= p.stock_minimo ORDER BY p.stock_actual ASC";
        List<Producto> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearProducto(rs));
            }
        }
        return lista;
    }

    public Producto buscarPorId(int id) throws SQLException {
        String sql = SELECT_BASE + "WHERE p.id = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearProducto(rs);
                }
            }
        }
        return null;
    }

    public int insertar(Producto producto) throws SQLException {
        String sql = "INSERT INTO productos (codigo, nombre, descripcion, categoria_id, precio_compra, "
                + "precio_venta, stock_actual, stock_minimo, unidad_medida, activo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, producto.getCodigo());
            ps.setString(2, producto.getNombre());
            ps.setString(3, producto.getDescripcion());
            ps.setInt(4, producto.getCategoriaId());
            ps.setBigDecimal(5, producto.getPrecioCompra());
            ps.setBigDecimal(6, producto.getPrecioVenta());
            ps.setInt(7, producto.getStockActual());
            ps.setInt(8, producto.getStockMinimo());
            ps.setString(9, producto.getUnidadMedida());
            ps.setBoolean(10, producto.isActivo());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int idGenerado = keys.getInt(1);
                    producto.setId(idGenerado);
                    return idGenerado;
                }
            }
        }
        return 0;
    }

    public boolean actualizar(Producto producto) throws SQLException {
        String sql = "UPDATE productos SET codigo = ?, nombre = ?, descripcion = ?, categoria_id = ?, "
                + "precio_compra = ?, precio_venta = ?, stock_minimo = ?, unidad_medida = ?, activo = ? "
                + "WHERE id = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, producto.getCodigo());
            ps.setString(2, producto.getNombre());
            ps.setString(3, producto.getDescripcion());
            ps.setInt(4, producto.getCategoriaId());
            ps.setBigDecimal(5, producto.getPrecioCompra());
            ps.setBigDecimal(6, producto.getPrecioVenta());
            ps.setInt(7, producto.getStockMinimo());
            ps.setString(8, producto.getUnidadMedida());
            ps.setBoolean(9, producto.isActivo());
            ps.setInt(10, producto.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean desactivar(int id) throws SQLException {
        String sql = "UPDATE productos SET activo = FALSE WHERE id = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Producto mapearProducto(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setId(rs.getInt("id"));
        p.setCodigo(rs.getString("codigo"));
        p.setNombre(rs.getString("nombre"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setCategoriaId(rs.getInt("categoria_id"));
        p.setNombreCategoria(rs.getString("nombre_categoria"));
        p.setPrecioCompra(rs.getBigDecimal("precio_compra"));
        p.setPrecioVenta(rs.getBigDecimal("precio_venta"));
        p.setStockActual(rs.getInt("stock_actual"));
        p.setStockMinimo(rs.getInt("stock_minimo"));
        p.setUnidadMedida(rs.getString("unidad_medida"));
        p.setActivo(rs.getBoolean("activo"));
        Timestamp ts = rs.getTimestamp("fecha_creacion");
        if (ts != null) {
            p.setFechaCreacion(ts.toLocalDateTime());
        }
        return p;
    }
}
