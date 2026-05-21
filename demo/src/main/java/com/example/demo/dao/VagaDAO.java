package com.example.demo.dao;

import com.example.demo.model.Vaga;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VagaDAO {

    public List<Vaga> listarTodas() {
        return listar("SELECT * FROM vagas ORDER BY numero");
    }

    public List<Vaga> listarLivres() {
        return listar("SELECT * FROM vagas WHERE ocupada = 0 ORDER BY numero");
    }

    public void ocupar(int vagaId) {
        atualizar("UPDATE vagas SET ocupada = 1 WHERE id = ?", vagaId);
    }

    public void liberar(int vagaId) {
        atualizar("UPDATE vagas SET ocupada = 0 WHERE id = ?", vagaId);
    }

    private List<Vaga> listar(String sql) {
        List<Vaga> lista = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar vagas", e);
        }
        return lista;
    }

    private void atualizar(String sql, int id) {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar vaga", e);
        }
    }

    private Vaga mapear(ResultSet rs) throws SQLException {
        return new Vaga(
            rs.getInt("id"),
            rs.getInt("numero"),
            rs.getInt("ocupada") == 1
        );
    }
}
