package com.bibliotecadigital.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConnectionFactoryTest {

    @TempDir
    Path tempDir;

    @Test
    void loadDotEnvLeeParesClaveValorBasicos() throws IOException {
        Path envFile = Files.writeString(
                tempDir.resolve(".env"),
                "DB_HOST=localhost\nDB_PORT=3306\n",
                StandardCharsets.UTF_8);

        Map<String, String> values = ConnectionFactory.loadDotEnv(envFile);

        assertEquals(2, values.size());
        assertEquals("localhost", values.get("DB_HOST"));
        assertEquals("3306", values.get("DB_PORT"));
    }

    @Test
    void loadDotEnvIgnoraLineasVaciasYComentarios() throws IOException {
        Path envFile = Files.writeString(
                tempDir.resolve(".env"),
                "\n   \n# Comentario de configuracion\nDB_HOST=127.0.0.1\n  # Otro comentario\n",
                StandardCharsets.UTF_8);

        Map<String, String> values = ConnectionFactory.loadDotEnv(envFile);

        assertEquals(1, values.size());
        assertEquals("127.0.0.1", values.get("DB_HOST"));
    }

    @Test
    void loadDotEnvIgnoraLineasSinIgualOQueEmpiezanConIgual() throws IOException {
        Path envFile = Files.writeString(
                tempDir.resolve(".env"),
                "LINEA_SIN_IGUAL\n=valor_sin_clave\nDB_NAME=digital_library\n",
                StandardCharsets.UTF_8);

        Map<String, String> values = ConnectionFactory.loadDotEnv(envFile);

        assertEquals(1, values.size());
        assertEquals("digital_library", values.get("DB_NAME"));
    }

    @Test
    void loadDotEnvRecortaEspaciosEnClaveYValor() throws IOException {
        Path envFile = Files.writeString(
                tempDir.resolve(".env"),
                "  DB_USER =  app  \n",
                StandardCharsets.UTF_8);

        Map<String, String> values = ConnectionFactory.loadDotEnv(envFile);

        assertEquals(1, values.size());
        assertEquals("app", values.get("DB_USER"));
    }

    @Test
    void loadDotEnvConservaSignosIgualDentroDelValor() throws IOException {
        Path envFile = Files.writeString(
                tempDir.resolve(".env"),
                "DB_PASSWORD=ab=cd\n",
                StandardCharsets.UTF_8);

        Map<String, String> values = ConnectionFactory.loadDotEnv(envFile);

        assertEquals(1, values.size());
        assertEquals("ab=cd", values.get("DB_PASSWORD"));
    }

    @Test
    void loadDotEnvDevuelveMapaVacioSiRutaNoExiste() {
        Path missing = tempDir.resolve("no-existe.env");

        Map<String, String> values = ConnectionFactory.loadDotEnv(missing);

        assertTrue(values.isEmpty());
    }

    @Test
    @Tag("integracion")
    void getConnectionAbreConexionValidaContraMysql() throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection()) {
            assertTrue(connection.isValid(2));
        }
    }
}
