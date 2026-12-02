package service;

import dao.CajaDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import model.MovimientoCaja;
import model.MovimientoCaja.Tipo;
import util.Validador;

/**
 * Servicio de lógica de negocio para el flujo de caja.
 */
public class CajaService {

    private final CajaDAO cajaDAO = new CajaDAO();

    public void registrarMovimientoManual(Tipo tipo, String concepto, BigDecimal monto) throws SQLException {
        if (tipo == null) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de movimiento.");
        }
        if (!Validador.esTextoValido(concepto)) {
            throw new IllegalArgumentException("El concepto del movimiento es obligatorio.");
        }
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        }

        MovimientoCaja movimiento = new MovimientoCaja();
        movimiento.setTipo(tipo);
        movimiento.setConcepto(concepto.trim());
        movimiento.setMonto(monto);
        movimiento.setReferenciaTipo("MANUAL");
        cajaDAO.registrarMovimiento(movimiento);
    }

    public List<MovimientoCaja> listarPorRangoFechas(LocalDate desde, LocalDate hasta) throws SQLException {
        validarRango(desde, hasta);
        return cajaDAO.listarPorRangoFechas(desde, hasta);
    }

    public BigDecimal obtenerTotalIngresos(LocalDate desde, LocalDate hasta) throws SQLException {
        validarRango(desde, hasta);
        return cajaDAO.calcularTotalPorTipo(Tipo.INGRESO, desde, hasta);
    }

    public BigDecimal obtenerTotalEgresos(LocalDate desde, LocalDate hasta) throws SQLException {
        validarRango(desde, hasta);
        return cajaDAO.calcularTotalPorTipo(Tipo.EGRESO, desde, hasta);
    }

    public BigDecimal obtenerSaldo(LocalDate desde, LocalDate hasta) throws SQLException {
        return obtenerTotalIngresos(desde, hasta).subtract(obtenerTotalEgresos(desde, hasta));
    }

    private void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            throw new IllegalArgumentException("Debe especificar ambas fechas para consultar.");
        }
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la fecha final.");
        }
    }
}
