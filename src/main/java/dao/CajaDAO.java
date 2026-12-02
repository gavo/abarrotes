package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.MovimientoCaja;
import model.MovimientoCaja.Tipo;
import util.ConexionBD;

/**
 * DAO para gestionar el flujo de caja (ingresos, egresos y consultas por fecha).
 */
public class CajaDAO {

    public void registrarMovimiento(MovimientoCaja movimiento) throws SQLException {
        String sql = "INSERT INTO movimientos_caja (tipo, concepto, monto, referencia_tipo, referencia_id) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, movimiento.getTipo().name());
            ps.setString(2, movimiento.getConcepto());
            ps.setBigDecimal(3, movimiento.getMonto());
            ps.setString(4, movimiento.getReferenciaTipo() != null ? movimiento.getReferenciaTipo() : "MANUAL");
            if (movimiento.getReferenciaId() != null) {
                ps.setInt(5, movimiento.getReferenciaId());
            } else {
                ps.setNull(5, java.sql.Types.INTEGER);
            }
            ps.executeUpdate();
        }
    }

    public List<MovimientoCaja> listarPorRangoFechas(LocalDate desde, LocalDate hasta) throws SQLException {
        String sql = "SELECT id, tipo, concepto, monto, referencia_tipo, referencia_id, fecha "
                + "FROM movimientos_caja "
                + "WHERE DATE(fecha) BETWEEN ? AND ? "
                + "ORDER BY fecha DESC, id DESC";
        List<MovimientoCaja> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(desde));
            ps.setDate(2, Date.valueOf(hasta));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MovimientoCaja m = new MovimientoCaja();
                    m.setId(rs.getInt("id"));
                    m.setTipo(Tipo.valueOf(rs.getString("tipo")));
                    m.setConcepto(rs.getString("concepto"));
                    m.setMonto(rs.getBigDecimal("monto"));
                    m.setReferenciaTipo(rs.getString("referencia_tipo"));
                    int refId = rs.getInt("referencia_id");
                    m.setReferenciaId(rs.wasNull() ? null : refId);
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

    public BigDecimal calcularTotalPorTipo(Tipo tipo, LocalDate desde, LocalDate hasta) throws SQLException {
        String sql = "SELECT COALESCE(SUM(monto), 0) AS total "
                + "FROM movimientos_caja WHERE tipo = ? AND DATE(fecha) BETWEEN ? AND ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tipo.name());
            ps.setDate(2, Date.valueOf(desde));
            ps.setDate(3, Date.valueOf(hasta));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("total");
                }
            }
        }
        return BigDecimal.ZERO;
    }
}
