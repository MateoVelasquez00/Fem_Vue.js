package co.edu.sena.cimm.backend.java.datos;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Conexion {
    private static String url;
    private static String usuario;
    private static String clave;

    static {
        try (InputStream in = Conexion.class.getClassLoader().getResourceAsStream("db.properties")) {
            Properties props = new Properties();
            if (in != null) {
                props.load(in);
            }
            url = System.getenv().getOrDefault("FEM_DB_URL",
                    props.getProperty("db.url", "jdbc:mysql://localhost:3307/fem?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Bogota"));
            usuario = System.getenv().getOrDefault("FEM_DB_USER", props.getProperty("db.usuario", "root"));
            clave = System.getenv().getOrDefault("FEM_DB_PASS", props.getProperty("db.clave", ""));
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception e) {
            throw new RuntimeException("Error cargando configuración de base de datos FEM", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, usuario, clave);
    }
}
