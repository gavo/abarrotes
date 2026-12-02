package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import model.Compra;
import model.DetalleCompra;
import util.ConexionBD;

/**
 * DAO para registrar compras de forma transaccional y consultar su historial.
 */
public class CompraDAO {

    /**
     * Registra una compra completa: cabecera, detalles, incremento de stock,
     * movimiento de inventario y egreso en caja.
     */
    public int registrarCompra(Compra compra) throws SQLException {
        String sqlCompra = "INSERT INTO compras (proveedor, total, observacion) VALUES (?, ?, ?)";
        String sqlDetalle = "INSERT INTO detalle_compras (compra_id, producto_id, cantidad, costo_unitario, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";
        String sqlStock = "SELECT stock_actual FROM productos WHERE id = ? FOR UPDATE";
        String sqlActualizarStock = "UPDATE productos SET stock_actual = ?, precio_compra = ? WHERE id = ?";
        String sqlMovInv = "INSERT INTO movimientos_inventario (producto_id, tipo, cantidad, stock_anterior, stock_nuevo, motivo) "
                + "VALUES (?, 'ENTRADA', ?, ?, ?, ?)";
        String sqlCaja = "INSERT INTO movimientos_caja (tipo, concepto, monto, referencia_tipo, referencia_id) "
                + "VALUES ('EGRESO', ?, ?, 'COMPRA', ?)";

        try (Connection conn = ConexionBD.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                int compraId = 0;
                try (PreparedStatement psCompra = conn.prepareStatement(sqlCompra, Statement.RETURN_GENERATED_KEYS)) {
                    psCompra.setString(1, compra.getProveedor());
                    psCompra.setBigDecimal(2, compra.getTotal());
                    psCompra.setString(3, compra.getObservacion());
                    psCompra.executeUpdate();
                    try (ResultSet keys = psCompra.getGeneratedKeys()) {
                        if (keys.next()) {
                            compraId = keys.getInt(1);
                            compra.setId(compraId);
                        }
                    }
                }

                try (PreparedStatement psDetalle = conn.prepareStatement(sqlDetalle);
                     PreparedStatement psStock = conn.prepareStatement(sqlStock);
                     PreparedStatement psActStock = conn.prepareStatement(sqlActualizarStock);
                     PreparedStatement psMovInv = conn.prepareStatement(sqlMovInv)) {

                    for (DetalleCompra det : compra.getDetalles()) {
                        int stockActual;
                        psStock.setInt(1, det.getProductoId());
                        try (ResultSet rs = psStock.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Producto no encontrado (ID: " + det.getProductoId() + ")");
                            }
                            stockActual = rs.getInt("stock_actual");
                        }

                        int stockNuevo = stockActual + det.getCantidad();

                        psDetalle.setInt(1, compraId);
                        psDetalle.setInt(2, det.getProductoId());
                        psDetalle.setInt(3, det.getCantidad());
                        psDetalle.setBigDecimal(4, det.getCostoUnitario());
                        psDetalle.setBigDecimal(5, det.getSubtotal());
                        psDetalle.executeUpdate();

                        psActStock.setInt(1, stockNuevo);
                        psActStock.setBigDecimal(2, det.getCostoUnitario());
                        psActStock.setInt(3, det.getProductoId());
                        psActStock.executeUpdate();

                        psMovInv.setInt(1, det.getProductoId());
                        psMovInv.setInt(2, det.getCantidad());
                        psMovInv.setInt(3, stockActual);
                        psMovInv.setInt(4, stockNuevo);
                        psMovInv.setString(5, "Compra #" + compraId + " - " + compra.getProveedor());
                        psMovInv.executeUpdate();
                    }
                }

                try (PreparedStatement psCaja = conn.prepareStatement(sqlCaja)) {
                    psCaja.setString(1, "Compra #" + compraId + " (" + compra.getProveedor() + ")");
                    psCaja.setBigDecimal(2, compra.getTotal());
                    psCaja.setInt(3, compraId);
                    psCaja.executeUpdate();
                }

                conn.commit();
                return compraId;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<Compra> listarRecientes(int limite) throws SQLException {
        String sql = "SELECT id, fecha, proveedor, total, observacion "
                + "FROM compras ORDER BY fecha DESC, id DESC LIMIT ?";
        List<Compra> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Compra c = new Compra();
                    c.setId(rs.getInt("id"));
                    Timestamp ts = rs.getTimestamp("fecha");
                    if (ts != null) {
                        c.setFecha(ts.toLocalDateTime());
                    }
                    c.setProveedor(rs.getString("proveedor"));
                    c.setTotal(rs.getBigDecimal("total"));
                    c.setObservacion(rs.getString("observacion"));
                    lista.add(c);
                }
            }
        }
        return lista;
    }

    public List<DetalleCompra> listarDetallesPorCompra(int compraId) throws SQLException {
        String sql = "SELECT dc.id, dc.compra_id, dc.producto_id, p.codigo, p.nombre, "
                + "dc.cantidad, dc.costo_unitario, dc.subtotal "
                + "FROM detalle_compras dc INNER JOIN productos p ON dc.producto_id = p.id "
                + "WHERE dc.compra_id = ?";
        List<DetalleCompra> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, compraId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetalleCompra d = new DetalleCompra();
                    d.setId(rs.getInt("id"));
                    d.setCompraId(rs.getInt("compra_id"));
                    d.setProductoId(rs.getInt("producto_id"));
                    d.setCodigoProducto(rs.getString("codigo"));
                    d.setNombreProducto(rs.getString("nombre"));
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setCostoUnitario(rs.getBigDecimal("costo_unitario"));
                    d.setSubtotal(rs.getBigDecimal("subtotal"));
                    lista.add(d);
                }
            }
        }
        return lista;
    }
}
