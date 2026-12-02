package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import model.MovimientoInventario;
import model.MovimientoInventario.Tipo;
import util.ConexionBD;

/**
 * DAO para gestionar movimientos y ajustes manuales de inventario.
 */
public class InventarioDAO {

    /**
     * Registra un ajuste manual de inventario de forma transaccional.
     */
    public void registrarAjuste(int productoId, Tipo tipo, int cantidad, String motivo) throws SQLException {
        String sqlStock = "SELECT stock_actual FROM productos WHERE id = ? FOR UPDATE";
        String sqlActualizar = "UPDATE productos SET stock_actual = ? WHERE id = ?";
        String sqlMov = "INSERT INTO movimientos_inventario "
                + "(producto_id, tipo, cantidad, stock_anterior, stock_nuevo, motivo) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                int stockAnterior;
                try (PreparedStatement psStock = conn.prepareStatement(sqlStock)) {
                    psStock.setInt(1, productoId);
                    try (ResultSet rs = psStock.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Producto no encontrado.");
                        }
                        stockAnterior = rs.getInt("stock_actual");
                    }
                }

                int stockNuevo = calcularStockNuevo(tipo, stockAnterior, cantidad);
                if (stockNuevo < 0) {
                    throw new SQLException("El ajuste dejaría el stock en negativo (Stock actual: " + stockAnterior + ").");
                }

                try (PreparedStatement psAct = conn.prepareStatement(sqlActualizar)) {
                    psAct.setInt(1, stockNuevo);
                    psAct.setInt(2, productoId);
                    psAct.executeUpdate();
                }

                try (PreparedStatement psMov = conn.prepareStatement(sqlMov)) {
                    psMov.setInt(1, productoId);
                    psMov.setString(2, tipo.name());
                    psMov.setInt(3, cantidad);
                    psMov.setInt(4, stockAnterior);
                    psMov.setInt(5, stockNuevo);
                    psMov.setString(6, motivo);
                    psMov.executeUpdate();
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private int calcularStockNuevo(Tipo tipo, int stockAnterior, int cantidad) {
        return switch (tipo) {
            case ENTRADA -> stockAnterior + cantidad;
            case SALIDA -> stockAnterior - cantidad;
            case AJUSTE -> cantidad;
        };
    }

    public List<MovimientoInventario> listarMovimientos(int limite) throws SQLException {
        String sql = "SELECT m.id, m.producto_id, p.codigo, p.nombre, m.tipo, m.cantidad, "
                + "m.stock_anterior, m.stock_nuevo, m.motivo, m.fecha "
                + "FROM movimientos_inventario m "
                + "INNER JOIN productos p ON m.producto_id = p.id "
                + "ORDER BY m.fecha DESC, m.id DESC LIMIT ?";
        List<MovimientoInventario> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MovimientoInventario m = new MovimientoInventario();
                    m.setId(rs.getInt("id"));
                    m.setProductoId(rs.getInt("producto_id"));
                    m.setCodigoProducto(rs.getString("codigo"));
                    m.setNombreProducto(rs.getString("nombre"));
                    m.setTipo(Tipo.valueOf(rs.getString("tipo")));
                    m.setCantidad(rs.getInt("cantidad"));
                    m.setStockAnterior(rs.getInt("stock_anterior"));
                    m.setStockNuevo(rs.getInt("stock_nuevo"));
                    m.setMotivo(rs.getString("motivo"));
                    Timestamp ts = rs.getTimestamp("fecha");
                    if (ts != null) {
                        m.setFecha(ts.toLocalDateTime());
                    }
                    lista.add(m);
                }
            }
        }
        return lista;
    }
}
