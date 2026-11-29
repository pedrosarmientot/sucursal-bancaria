package banco.turnos.datos;

import banco.turnos.estructuras.ColaEnlazada;
import banco.turnos.modelo.EstadoTurno;
import banco.turnos.modelo.Tramite;
import banco.turnos.modelo.Turno;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalTime;

/** Guarda y lee los turnos en la tabla «turno». */
public class TurnoDAO {

    /** Inserta un turno nuevo y le asigna el id generado por la base de datos. */
    public void insertar(Turno t) {
        String sql = "INSERT INTO turno (fecha, codigo_tramite, numero, hora_emision, estado, llamadas) "
                + "VALUES (?, ?, ?, ?, 'EN_ESPERA', 0) RETURNING id";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, t.getFecha());
            ps.setString(2, t.getTramite().getCodigo());
            ps.setInt(3, t.getNumero());
            ps.setObject(4, t.getHoraEmision());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                t.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo guardar el turno " + t.getCodigo() + ": " + e.getMessage(), e);
        }
    }

    /** Guarda los cambios de estado de un turno (llamada, segunda llamada, fin o no presentado). */
    public void actualizar(Turno t) {
        String sql = "UPDATE turno SET estado = ?, hora_llamada = ?, hora_fin = ?, "
                + "numero_ventanilla = ?, llamadas = ? WHERE id = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.getEstado().name());
            ps.setObject(2, t.getHoraLlamada(), Types.TIME);
            ps.setObject(3, t.getHoraFin(), Types.TIME);
            if (t.getVentanilla() == 0) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, t.getVentanilla());
            }
            ps.setInt(5, t.getLlamadas());
            ps.setInt(6, t.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo actualizar el turno " + t.getCodigo() + ": " + e.getMessage(), e);
        }
    }

    /** Turnos de hoy con el estado indicado, en orden de llegada. */
    public Turno[] listarDeHoy(EstadoTurno estado, Tramite[] tramites) {
        String sql = "SELECT * FROM turno WHERE fecha = CURRENT_DATE AND estado = ? ORDER BY hora_emision, id";
        ColaEnlazada<Turno> lista = new ColaEnlazada<>();
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Tramite tramite = ConfiguracionDAO.buscarTramite(tramites, rs.getString("codigo_tramite"));
                    Turno t = new Turno(tramite, rs.getObject("fecha", LocalDate.class),
                            rs.getInt("numero"), rs.getObject("hora_emision", LocalTime.class));
                    t.cargarDatos(rs.getInt("id"),
                            rs.getObject("hora_llamada", LocalTime.class),
                            rs.getObject("hora_fin", LocalTime.class),
                            rs.getInt("numero_ventanilla"),   // devuelve 0 si es NULL
                            EstadoTurno.valueOf(rs.getString("estado")),
                            rs.getInt("llamadas"));
                    lista.encolar(t);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudieron leer los turnos: " + e.getMessage(), e);
        }
        return lista.aArreglo(new Turno[lista.tamano()]);
    }

    /** Último número emitido hoy para el trámite (0 si aún no hay ninguno). */
    public int ultimoNumeroDeHoy(String codigoTramite) {
        String sql = "SELECT COALESCE(MAX(numero), 0) FROM turno WHERE fecha = CURRENT_DATE AND codigo_tramite = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigoTramite);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo consultar la numeración: " + e.getMessage(), e);
        }
    }
}
