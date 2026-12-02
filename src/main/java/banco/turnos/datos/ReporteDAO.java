package banco.turnos.datos;

import banco.turnos.estructuras.ColaEnlazada;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class ReporteDAO {
    public Object[][] tiemposPromedio(LocalDate desde, LocalDate hasta) {
        String sql = "SELECT t.nombre, "
                + " COUNT(*) FILTER (WHERE u.estado = 'ATENDIDO') AS atendidos, "
                + " COUNT(*) FILTER (WHERE u.estado = 'NO_SE_PRESENTO') AS no_presentados, "
                + " ROUND(AVG(EXTRACT(EPOCH FROM (u.hora_llamada - u.hora_emision)) / 60), 1) AS espera, "
                + " ROUND(AVG(EXTRACT(EPOCH FROM (u.hora_fin - u.hora_llamada)) / 60), 1) AS atencion "
                + "FROM tramite t "
                + "LEFT JOIN turno u ON u.codigo_tramite = t.codigo AND u.fecha BETWEEN ? AND ? "
                + "GROUP BY t.codigo, t.nombre, t.orden ORDER BY t.orden";
        ColaEnlazada<Object[]> filas = new ColaEnlazada<>();
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, desde);
            ps.setObject(2, hasta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    filas.encolar(new Object[]{
                            rs.getString("nombre"),
                            rs.getInt("atendidos"),
                            rs.getInt("no_presentados"),
                            rs.getObject("espera") == null ? "-" : rs.getBigDecimal("espera"),
                            rs.getObject("atencion") == null ? "-" : rs.getBigDecimal("atencion")});
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo obtener el reporte: " + e.getMessage(), e);
        }
        return filas.aArreglo(new Object[filas.tamano()][]);
    }
}
