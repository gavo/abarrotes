package controller;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import model.MovimientoCaja;
import model.MovimientoCaja.Tipo;
import service.CajaService;

/**
 * Controlador MVC para la gestión del flujo de caja.
 */
public class CajaController {

    private final CajaService servicio = new CajaService();

    public void registrarMovimientoManual(Tipo tipo, String concepto, BigDecimal monto) throws SQLException {
        servicio.registrarMovimientoManual(tipo, concepto, monto);
    }

    public List<MovimientoCaja> listarPorRangoFechas(LocalDate desde, LocalDate hasta) throws SQLException {
        return servicio.listarPorRangoFechas(desde, hasta);
    }

    public BigDecimal obtenerTotalIngresos(LocalDate desde, LocalDate hasta) throws SQLException {
        return servicio.obtenerTotalIngresos(desde, hasta);
    }

    public BigDecimal obtenerTotalEgresos(LocalDate desde, LocalDate hasta) throws SQLException {
        return servicio.obtenerTotalEgresos(desde, hasta);
    }

    public BigDecimal obtenerSaldo(LocalDate desde, LocalDate hasta) throws SQLException {
        return servicio.obtenerSaldo(desde, hasta);
    }
}
