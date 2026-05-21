package com.example.demo.dao;

import com.example.demo.model.Caminhonete;
import com.example.demo.model.Carro;
import com.example.demo.model.Moto;
import com.example.demo.model.Movimentacao;
import com.example.demo.model.Vaga;
import com.example.demo.model.Veiculo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MovimentacaoDAO {

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final String SQL_JOIN = """
        SELECT m.id, m.veiculo_id, m.vaga_id, m.data_entrada, m.data_saida, m.valor_pago,
               v.placa, v.modelo, v.cor, v.tipo,
               va.numero AS vaga_numero
        FROM movimentacoes m
        JOIN veiculos v  ON m.veiculo_id = v.id
        JOIN vagas    va ON m.vaga_id    = va.id
    """;

    public void registrarEntrada(int veiculoId, int vagaId, LocalDateTime entrada) {
        String sql = "INSERT INTO movimentacoes (veiculo_id, vaga_id, data_entrada) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, veiculoId);
            ps.setInt(2, vagaId);
            ps.setString(3, entrada.format(DTF));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao registrar entrada", e);
        }
    }

    public void registrarSaida(int movId, LocalDateTime saida, double valor) {
        String sql = "UPDATE movimentacoes SET data_saida = ?, valor_pago = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, saida.format(DTF));
            ps.setDouble(2, valor);
            ps.setInt(3, movId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao registrar saída", e);
        }
    }

    public boolean veiculoEstaEstacionado(int veiculoId) {
        String sql = "SELECT 1 FROM movimentacoes WHERE veiculo_id = ? AND data_saida IS NULL";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, veiculoId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao verificar estacionamento", e);
        }
    }

    public Optional<Movimentacao> buscarEntradaAtiva(int veiculoId) {
        String sql = SQL_JOIN + " WHERE m.veiculo_id = ? AND m.data_saida IS NULL";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, veiculoId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar entrada ativa", e);
        }
        return Optional.empty();
    }

    public List<Movimentacao> listarAtivas() {
        return listar(SQL_JOIN + " WHERE m.data_saida IS NULL ORDER BY m.data_entrada DESC");
    }

    public List<Movimentacao> listarHistorico() {
        return listar(SQL_JOIN + " ORDER BY m.data_entrada DESC");
    }

    private List<Movimentacao> listar(String sql) {
        List<Movimentacao> lista = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar movimentações", e);
        }
        return lista;
    }

    private Movimentacao mapear(ResultSet rs) throws SQLException {
        int id         = rs.getInt("id");
        int veiculoId  = rs.getInt("veiculo_id");
        int vagaId     = rs.getInt("vaga_id");
        String entrada = rs.getString("data_entrada");
        String saida   = rs.getString("data_saida");
        double valor   = rs.getDouble("valor_pago");

        String tipo   = rs.getString("tipo");
        String placa  = rs.getString("placa");
        String modelo = rs.getString("modelo");
        String cor    = rs.getString("cor");

        Veiculo veiculo = switch (tipo) {
            case "MOTO"        -> new Moto(placa, modelo, cor);
            case "CAMINHONETE" -> new Caminhonete(placa, modelo, cor);
            default            -> new Carro(placa, modelo, cor);
        };
        veiculo.setId(veiculoId);

        Vaga vaga = new Vaga(vagaId, rs.getInt("vaga_numero"), true);

        LocalDateTime dtEntrada = LocalDateTime.parse(entrada, DTF);
        LocalDateTime dtSaida   = saida != null ? LocalDateTime.parse(saida, DTF) : null;

        return new Movimentacao(id, veiculo, veiculoId, vaga, vagaId, dtEntrada, dtSaida, valor);
    }
}
