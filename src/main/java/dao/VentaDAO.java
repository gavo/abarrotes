package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import model.DetalleVenta;
import model.Venta;
import util.ConexionBD;

/**
 * DAO para registrar ventas de forma transaccional y consultar su historial.
 */
public class VentaDAO {

    /**
     * Registra una venta completa: cabecera, detalles, descuento de stock,
     * movimiento de inventario e ingreso en caja.
     */
    public int registrarVenta(Venta venta) throws SQLException {
        String sqlVenta = "INSERT INTO ventas (total, pago_recibido, cambio, observacion) VALUES (?, ?, ?, ?)";
        String sqlDetalle = "INSERT INTO detalle_ventas (venta_id, producto_id, cantidad, precio_unitario, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";
        String sqlStock = "SELECT stock_actual FROM productos WHERE id = ? FOR UPDATE";
        String sqlActualizarStock = "UPDATE productos SET stock_actual = ? WHERE id = ?";
        String sqlMovInv = "INSERT INTO movimientos_inventario (producto_id, tipo, cantidad, stock_anterior, stock_nuevo, motivo) "
                + "VALUES (?, 'SALIDA', ?, ?, ?, ?)";
        String sqlCaja = "INSERT INTO movimientos_caja (tipo, concepto, monto, referencia_tipo, referencia_id) "
                + "VALUES ('INGRESO', ?, ?, 'VENTA', ?)";

        try (Connection conn = ConexionBD.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                int ventaId = 0;
                try (PreparedStatement psVenta = conn.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS)) {
                    psVenta.setBigDecimal(1, venta.getTotal());
                    psVenta.setBigDecimal(2, venta.getPagoRecibido());
                    psVenta.setBigDecimal(3, venta.getCambio());
                    psVenta.setString(4, venta.getObservacion());
                    psVenta.executeUpdate();
                    try (ResultSet keys = psVenta.getGeneratedKeys()) {
                        if (keys.next()) {
                            ventaId = keys.getInt(1);
                            venta.setId(ventaId);
                        }
                    }
                }

                try (PreparedStatement psDetalle = conn.prepareStatement(sqlDetalle);
                     PreparedStatement psStock = conn.prepareStatement(sqlStock);
                     PreparedStatement psActStock = conn.prepareStatement(sqlActualizarStock);
                     PreparedStatement psMovInv = conn.prepareStatement(sqlMovInv)) {

                    for (DetalleVenta det : venta.getDetalles()) {
                        int stockActual;
                        psStock.setInt(1, det.getProductoId());
                        try (ResultSet rs = psStock.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Producto no encontrado (ID: " + det.getProductoId() + ")");
                            }
                            stockActual = rs.getInt("stock_actual");
                        }

                        if (stockActual < det.getCantidad()) {
                            throw new SQLException("Stock insuficiente para '" + det.getNombreProducto()
                                    + "'. Disponible: " + stockActual);
                        }

                        int stockNuevo = stockActual - det.getCantidad();

                        psDetalle.setInt(1, ventaId);
                        psDetalle.setInt(2, det.getProductoId());
                        psDetalle.setInt(3, det.getCantidad());
                        psDetalle.setBigDecimal(4, det.getPrecioUnitario());
                        psDetalle.setBigDecimal(5, det.getSubtotal());
                        psDetalle.executeUpdate();

                        psActStock.setInt(1, stockNuevo);
                        psActStock.setInt(2, det.getProductoId());
                        psActStock.executeUpdate();

                        psMovInv.setInt(1, det.getProductoId());
                        psMovInv.setInt(2, det.getCantidad());
                        psMovInv.setInt(3, stockActual);
                        psMovInv.setInt(4, stockNuevo);
                        psMovInv.setString(5, "Venta #" + ventaId);
                        psMovInv.executeUpdate();
                    }
                }

                try (PreparedStatement psCaja = conn.prepareStatement(sqlCaja)) {
                    psCaja.setString(1, "Venta #" + ventaId);
                    psCaja.setBigDecimal(2, venta.getTotal());
                    psCaja.setInt(3, ventaId);
                    psCaja.executeUpdate();
                }

                conn.commit();
                return ventaId;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<Venta> listarRecientes(int limite) throws SQLException {
        String sql = "SELECT id, fecha, total, pago_recibido, cambio, observacion "
                + "FROM ventas ORDER BY fecha DESC, id DESC LIMIT ?";
        List<Venta> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Venta v = new Venta();
                    v.setId(rs.getInt("id"));
                    Timestamp ts = rs.getTimestamp("fecha");
                    if (ts != null) {
                        v.setFecha(ts.toLocalDateTime());
                    }
                    v.setTotal(rs.getBigDecimal("total"));
                    v.setPagoRecibido(rs.getBigDecimal("pago_recibido"));
                    v.setCambio(rs.getBigDecimal("cambio"));
                    v.setObservacion(rs.getString("observacion"));
                    lista.add(v);
                }
            }
        }
        return lista;
    }

    public List<DetalleVenta> listarDetallesPorVenta(int ventaId) throws SQLException {
        String sql = "SELECT dv.id, dv.venta_id, dv.producto_id, p.codigo, p.nombre, "
                + "dv.cantidad, dv.precio_unitario, dv.subtotal "
                + "FROM detalle_ventas dv INNER JOIN productos p ON dv.producto_id = p.id "
                + "WHERE dv.venta_id = ?";
        List<DetalleVenta> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ventaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetalleVenta d = new DetalleVenta();
                    d.setId(rs.getInt("id"));
                    d.setVentaId(rs.getInt("venta_id"));
                    d.setProductoId(rs.getInt("producto_id"));
                    d.setCodigoProducto(rs.getString("codigo"));
                    d.setNombreProducto(rs.getString("nombre"));
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
                    d.setSubtotal(rs.getBigDecimal("subtotal"));
                    lista.add(d);
                }
            }
        }
        return lista;
    }
}
