package fr.cours.stock.config;

import java.io.IOException;
import java.sql.*;
import java.util.Properties;

public final class Database {
    private static final Properties CONFIG = charger();

    private Database() {}

    private static Properties charger() {
        Properties p = new Properties();
        try (var in = Database.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new IllegalStateException("db.properties introuvable");
            }
            p.load(in);
            return p;
        } catch (IOException e) {
            throw new IllegalStateException("Configuration illisible", e);
        }
    }

    public static Connection ouvrir() throws SQLException {
        return DriverManager.getConnection(
                CONFIG.getProperty("db.url"),
                CONFIG.getProperty("db.user"),
                CONFIG.getProperty("db.password"));
    }
}