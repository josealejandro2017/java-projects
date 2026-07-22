package dao;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class ConexionDB {

    private static final String CONFIG_PATH = "config.properties";

    private static String url;
    private static String user;
    private static String pass;

    static {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_PATH)) {
            props.load(fis);
            url = props.getProperty("db.url");
            user = props.getProperty("db.user");
            pass = props.getProperty("db.password");
        } catch (IOException e) {
            System.out.println("⚠️ No se encontró config.properties. " +
                "Copiá config.properties.example y completá tus datos.");
        }
    }

    public static Connection conectar() {
        try {
            return DriverManager.getConnection(url, user, pass);
        } catch (Exception e) {
            System.out.println("Error de conexión: " + e.getMessage());
            return null;
        }
    }
}