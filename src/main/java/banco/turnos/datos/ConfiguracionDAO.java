package banco.turnos.datos;

import banco.turnos.estructuras.ColaEnlazada;
import banco.turnos.modelo.Cajero;
import banco.turnos.modelo.Tramite;
import banco.turnos.modelo.Ventanilla;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Lee y guarda los trámites, los cajeros y la configuración de las ventanillas. */
public class ConfiguracionDAO {

    public Tramite[] listarTramites() {
        String sql = "SELECT codigo, nombre, prefijo, minutos_estimados FROM tramite ORDER BY orden";
        ColaEnlazada<Tramite> lista = new ColaEnlazada<>();
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.encolar(new Tramite(rs.getString("codigo"), rs.getString("nombre"),
                        rs.getString("prefijo").charAt(0), rs.getInt("minutos_estimados")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudieron leer los trámites: " + e.getMessage(), e);
        }
        return lista.aArreglo(new Tramite[lista.tamano()]);
    }

    public Cajero[] listarCajeros() {
        String sql = "SELECT codigo, nombre FROM cajero ORDER BY codigo";
        ColaEnlazada<Cajero> lista = new ColaEnlazada<>();
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.encolar(new Cajero(rs.getString("codigo"), rs.getString("nombre")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudieron leer los cajeros: " + e.getMessage(), e);
        }
        return lista.aArreglo(new Cajero[lista.tamano()]);
    }

    /** Devuelve las 5 ventanillas con su cajero, sus trámites y su estado. */
    public Ventanilla[] cargarVentanillas(Tramite[] tramites, Cajero[] cajeros) {
        Ventanilla[] ventanillas = new Ventanilla[Ventanilla.CANTIDAD];
        String sqlVentanillas = "SELECT numero, codigo_cajero, abierta FROM ventanilla ORDER BY numero";
        String sqlTramites = "SELECT codigo_tramite FROM ventanilla_tramite WHERE numero_ventanilla = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sqlVentanillas);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Ventanilla v = new Ventanilla(rs.getInt("numero"));
                v.setCajero(buscarCajero(cajeros, rs.getString("codigo_cajero")));
                v.setAbierta(rs.getBoolean("abierta"));

                ColaEnlazada<Tramite> suyos = new ColaEnlazada<>();
                try (PreparedStatement ps2 = con.prepareStatement(sqlTramites)) {
                    ps2.setInt(1, v.getNumero());
                    try (ResultSet rs2 = ps2.executeQuery()) {
                        while (rs2.next()) {
                            suyos.encolar(buscarTramite(tramites, rs2.getString("codigo_tramite")));
                        }
                    }
                }
                v.setTramites(suyos.aArreglo(new Tramite[suyos.tamano()]));
                ventanillas[v.getNumero() - 1] = v;
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudieron leer las ventanillas: " + e.getMessage(), e);
        }
        return ventanillas;
    }

    /** Guarda el cajero, el estado y los trámites de una ventanilla (en una transacción). */
    public void guardarVentanilla(Ventanilla v) {
        try (Connection con = ConexionBD.conectar()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE ventanilla SET codigo_cajero = ?, abierta = ? WHERE numero = ?")) {
                    ps.setString(1, v.getCajero() == null ? null : v.getCajero().getCodigo());
                    ps.setBoolean(2, v.isAbierta());
                    ps.setInt(3, v.getNumero());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM ventanilla_tramite WHERE numero_ventanilla = ?")) {
                    ps.setInt(1, v.getNumero());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO ventanilla_tramite (numero_ventanilla, codigo_tramite) VALUES (?, ?)")) {
                    for (Tramite t : v.getTramites()) {
                        ps.setInt(1, v.getNumero());
                        ps.setString(2, t.getCodigo());
                        ps.executeUpdate();
                    }
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo guardar la ventanilla " + v.getNumero() + ": " + e.getMessage(), e);
        }
    }

    static Tramite buscarTramite(Tramite[] tramites, String codigo) {
        for (Tramite t : tramites) {
            if (t.getCodigo().equals(codigo)) {
                return t;
            }
        }
        return null;
    }

    private static Cajero buscarCajero(Cajero[] cajeros, String codigo) {
        for (Cajero c : cajeros) {
            if (c.getCodigo().equals(codigo)) {
                return c;
            }
        }
        return null;
    }
}
