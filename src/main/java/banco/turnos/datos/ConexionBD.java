package banco.turnos.datos;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {
    private static final String ARCHIVO = "config/db.properties";

    public static Connection conectar() throws SQLException {
        String url = System.getenv("BANCO_DB_URL");
        String usuario = System.getenv("BANCO_DB_USUARIO");
        String contrasena = System.getenv("BANCO_DB_CONTRASENA");

        if (url == null || url.isBlank()) {
            Properties p = new Properties();
            try (FileInputStream archivo = new FileInputStream(ARCHIVO)) {
                p.load(archivo);
            } catch (IOException e) {
                throw new SQLException("No se encontró la configuración de la base de datos. "
                        + "Copie config/db.properties.example como config/db.properties y complete sus datos.");
            }
            url = p.getProperty("db.url");
            usuario = p.getProperty("db.usuario");
            contrasena = p.getProperty("db.contrasena");
        }
        return DriverManager.getConnection(url, usuario, contrasena);
    }
}
