package com.example.demo.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:estacionamento.db";

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver SQLite não encontrado", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initialize() {
        try (Connection conn = getConnection()) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("""
                    CREATE TABLE IF NOT EXISTS veiculos (
                        id      INTEGER PRIMARY KEY AUTOINCREMENT,
                        placa   TEXT UNIQUE NOT NULL,
                        modelo  TEXT NOT NULL,
                        cor     TEXT NOT NULL,
                        tipo    TEXT NOT NULL
                    )
                """);

                stmt.execute("""
                    CREATE TABLE IF NOT EXISTS vagas (
                        id      INTEGER PRIMARY KEY AUTOINCREMENT,
                        numero  INTEGER UNIQUE NOT NULL,
                        ocupada INTEGER NOT NULL DEFAULT 0
                    )
                """);

                stmt.execute("""
                    CREATE TABLE IF NOT EXISTS movimentacoes (
                        id            INTEGER PRIMARY KEY AUTOINCREMENT,
                        veiculo_id    INTEGER NOT NULL,
                        vaga_id       INTEGER NOT NULL,
                        data_entrada  TEXT NOT NULL,
                        data_saida    TEXT,
                        valor_pago    REAL,
                        FOREIGN KEY (veiculo_id) REFERENCES veiculos(id),
                        FOREIGN KEY (vaga_id)    REFERENCES vagas(id)
                    )
                """);
            }

            // Cria 20 vagas na primeira execução
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM vagas")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    try (Statement ins = conn.createStatement()) {
                        for (int i = 1; i <= 20; i++) {
                            ins.execute("INSERT INTO vagas (numero, ocupada) VALUES (" + i + ", 0)");
                        }
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inicializar banco de dados", e);
        }
    }
}
