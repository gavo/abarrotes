package util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Utilidad para gestionar la conexión JDBC con MySQL 8.0.
 */
public final class ConexionBD {

    private static final String ARCHIVO_CONFIG = "/config.properties";
    private static String url;
    private static String usuario;
    private static String password;

    static {
        cargarConfiguracion();
    }

    private ConexionBD() {
    }

    /**
     * Carga las propiedades de conexión desde el archivo config.properties.
     */
    private static void cargarConfiguracion() {
        Properties propiedades = new Properties();
        try (InputStream entrada = ConexionBD.class.getResourceAsStream(ARCHIVO_CONFIG)) {
            if (entrada == null) {
                throw new IllegalStateException("No se encontró el archivo " + ARCHIVO_CONFIG);
            }
            propiedades.load(entrada);
            url = propiedades.getProperty("db.url");
            usuario = propiedades.getProperty("db.usuario");
            password = propiedades.getProperty("db.password");
        } catch (IOException ex) {
            throw new IllegalStateException("Error al leer la configuración de base de datos.", ex);
        }
    }

    /**
     * Obtiene una nueva conexión a la base de datos.
     *
     * @return conexión JDBC activa
     * @throws SQLException si ocurre un error al conectar
     */
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(url, usuario, password);
    }

    /**
     * Verifica si es posible establecer conexión con la base de datos.
     *
     * @return true si la conexión es exitosa
     */
    public static boolean probarConexion() {
        try (Connection conexion = obtenerConexion()) {
            return conexion != null && !conexion.isClosed();
        } catch (SQLException ex) {
            return false;
        }
    }
}
