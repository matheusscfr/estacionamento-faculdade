package com.example.demo.dao;

import com.example.demo.model.Caminhonete;
import com.example.demo.model.Carro;
import com.example.demo.model.Moto;
import com.example.demo.model.Veiculo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VeiculoDAO {

    public void salvar(Veiculo v) {
        String sql = "INSERT INTO veiculos (placa, modelo, cor, tipo) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, v.getPlaca());
            ps.setString(2, v.getModelo());
            ps.setString(3, v.getCor());
            ps.setString(4, v.getTipo());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) v.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar veículo", e);
        }
    }

    public boolean existePlaca(String placa) {
        String sql = "SELECT 1 FROM veiculos WHERE placa = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, placa.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao verificar placa", e);
        }
    }

    public Optional<Veiculo> buscarPorPlaca(String placa) {
        String sql = "SELECT * FROM veiculos WHERE placa = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, placa.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar veículo", e);
        }
        return Optional.empty();
    }

    public List<Veiculo> listarTodos() {
        return listar("SELECT * FROM veiculos ORDER BY placa");
    }

    public List<Veiculo> listarNaoEstacionados() {
        return listar("""
            SELECT * FROM veiculos
            WHERE id NOT IN (
                SELECT veiculo_id FROM movimentacoes WHERE data_saida IS NULL
            )
            ORDER BY placa
        """);
    }

    public List<Veiculo> listarEstacionados() {
        return listar("""
            SELECT * FROM veiculos
            WHERE id IN (
                SELECT veiculo_id FROM movimentacoes WHERE data_saida IS NULL
            )
            ORDER BY placa
        """);
    }

    private List<Veiculo> listar(String sql) {
        List<Veiculo> lista = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar veículos", e);
        }
        return lista;
    }

    private Veiculo mapear(ResultSet rs) throws SQLException {
        int id       = rs.getInt("id");
        String placa  = rs.getString("placa");
        String modelo = rs.getString("modelo");
        String cor    = rs.getString("cor");
        String tipo   = rs.getString("tipo");

        Veiculo v = switch (tipo) {
            case "MOTO"        -> new Moto(placa, modelo, cor);
            case "CAMINHONETE" -> new Caminhonete(placa, modelo, cor);
            default            -> new Carro(placa, modelo, cor);
        };
        v.setId(id);
        return v;
    }
}
