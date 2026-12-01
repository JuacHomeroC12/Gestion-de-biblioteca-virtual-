package com.bibliotecadigital.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * Fábrica centralizada de conexiones JDBC hacia MySQL 8.0.
 * Prioriza variables de entorno del sistema, luego archivo local {@code .env}
 * y finalmente valores por defecto compatibles con {@code docker-compose.yml}.
 */
public final class ConnectionFactory {

    private static final String DEFAULT_HOST = "localhost";
    private static final String DEFAULT_PORT = "3306";
    private static final String DEFAULT_DATABASE = "digital_library";
    private static final String DEFAULT_USER = "biblioteca_app";
    private static final String DEFAULT_PASSWORD = "biblioteca1234";

    private ConnectionFactory() {
    }

    /**
     * Abre y retorna una nueva conexión JDBC a la base de datos configurada.
     *
     * @return conexión activa lista para usar
     * @throws SQLException si falla la conexión o autenticación contra MySQL
     */
    public static Connection getConnection() throws SQLException {
        Map<String, String> dotenv = loadDotEnv(Path.of(".env"));
        String host = resolve("DB_HOST", null, dotenv, DEFAULT_HOST);
        String port = resolve("DB_PORT", "MYSQL_PORT", dotenv, DEFAULT_PORT);
        String database = resolve("DB_NAME", "MYSQL_DATABASE", dotenv, DEFAULT_DATABASE);
        String user = resolve("DB_USER", "MYSQL_USER", dotenv, DEFAULT_USER);
        String password = resolve("DB_PASSWORD", "MYSQL_PASSWORD", dotenv, DEFAULT_PASSWORD);

        String url = String.format(
                "jdbc:mysql://%s:%s/%s?useUnicode=true&characterEncoding=UTF-8&serverTimezone=America/Bogota&useSSL=false&allowPublicKeyRetrieval=true",
                host, port, database);

        return DriverManager.getConnection(url, user, password);
    }

    private static String resolve(String primaryKey, String secondaryKey, Map<String, String> dotenv, String fallback) {
        String value = System.getenv(primaryKey);
        if (isPresent(value)) return value.trim();

        if (secondaryKey != null) {
            value = System.getenv(secondaryKey);
            if (isPresent(value)) return value.trim();
        }

        value = dotenv.get(primaryKey);
        if (isPresent(value)) return value.trim();

        if (secondaryKey != null) {
            value = dotenv.get(secondaryKey);
            if (isPresent(value)) return value.trim();
        }

        return fallback;
    }

    private static boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }

    static Map<String, String> loadDotEnv(Path envPath) {
        Map<String, String> values = new HashMap<>();
        if (!Files.isRegularFile(envPath)) {
            return values;
        }
        try {
            for (String rawLine : Files.readAllLines(envPath, StandardCharsets.UTF_8)) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int idx = line.indexOf('=');
                if (idx <= 0) {
                    continue;
                }
                String key = line.substring(0, idx).trim();
                String val = line.substring(idx + 1).trim();
                values.put(key, val);
            }
        } catch (IOException ignored) {
            // Si no se puede leer .env se usan variables de entorno o valores por defecto.
        }
        return values;
    }
}
