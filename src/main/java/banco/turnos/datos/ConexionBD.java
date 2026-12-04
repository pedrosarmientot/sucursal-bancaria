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
        Properties p = new Properties();
        try (FileInputStream archivo = new FileInputStream(ARCHIVO)) {
            p.load(archivo);
        } catch (IOException e) {
            throw new SQLException("No se encontró la configuración de la base de datos. "
                    + "Copie config/db.properties.example como config/db.properties y complete sus datos.");
        }
        return DriverManager.getConnection(p.getProperty("db.url"), p.getProperty("db.usuario"),
                p.getProperty("db.contrasena"));
    }
}
