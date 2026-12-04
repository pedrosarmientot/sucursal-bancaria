package banco.turnos.datos;

import banco.turnos.modelo.Rol;
import banco.turnos.modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {
    public Usuario buscar(String nombreUsuario) {
        String sql = "SELECT nombre_usuario, nombre, rol, hash_contrasena FROM usuario WHERE nombre_usuario = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Usuario(rs.getString("nombre_usuario"), rs.getString("nombre"),
                        Rol.valueOf(rs.getString("rol")), rs.getString("hash_contrasena"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo consultar el usuario: " + e.getMessage(), e);
        }
    }
}
