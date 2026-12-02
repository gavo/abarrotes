package service;

import dao.VentaDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import model.DetalleVenta;
import model.Venta;

/**
 * Servicio de lógica de negocio para el procesamiento de ventas.
 */
public class VentaService {

    private final VentaDAO ventaDAO = new VentaDAO();

    public int registrarVenta(Venta venta) throws SQLException {
        if (venta == null || venta.getDetalles() == null || venta.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("Debe agregar al menos un producto al carrito de venta.");
        }

        BigDecimal totalCalculado = BigDecimal.ZERO;
        for (DetalleVenta detalle : venta.getDetalles()) {
            if (detalle.getCantidad() <= 0) {
                throw new IllegalArgumentException("La cantidad vendida debe ser mayor que cero.");
            }
            BigDecimal subtotal = detalle.getPrecioUnitario().multiply(BigDecimal.valueOf(detalle.getCantidad()));
            detalle.setSubtotal(subtotal);
            totalCalculado = totalCalculado.add(subtotal);
        }

        venta.setTotal(totalCalculado);
        if (venta.getPagoRecibido() == null || venta.getPagoRecibido().compareTo(totalCalculado) < 0) {
            throw new IllegalArgumentException("El pago recibido debe ser mayor o igual al total de la venta.");
        }
        venta.setCambio(venta.getPagoRecibido().subtract(totalCalculado));

        return ventaDAO.registrarVenta(venta);
    }

    public List<Venta> listarRecientes(int limite) throws SQLException {
        return ventaDAO.listarRecientes(limite);
    }

    public List<DetalleVenta> listarDetallesPorVenta(int ventaId) throws SQLException {
        return ventaDAO.listarDetallesPorVenta(ventaId);
    }
}
