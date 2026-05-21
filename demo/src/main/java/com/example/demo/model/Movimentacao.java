package com.example.demo.model;

import java.time.LocalDateTime;

public class Movimentacao {

    private int id;
    private Veiculo veiculo;
    private int veiculoId;
    private Vaga vaga;
    private int vagaId;
    private LocalDateTime dataEntrada;
    private LocalDateTime dataSaida;
    private double valorPago;

    public Movimentacao() {}

    public Movimentacao(int id, Veiculo veiculo, int veiculoId,
                        Vaga vaga, int vagaId,
                        LocalDateTime dataEntrada, LocalDateTime dataSaida,
                        double valorPago) {
        this.id = id;
        this.veiculo = veiculo;
        this.veiculoId = veiculoId;
        this.vaga = vaga;
        this.vagaId = vagaId;
        this.dataEntrada = dataEntrada;
        this.dataSaida = dataSaida;
        this.valorPago = valorPago;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Veiculo getVeiculo() { return veiculo; }
    public void setVeiculo(Veiculo veiculo) { this.veiculo = veiculo; }

    public int getVeiculoId() { return veiculoId; }
    public void setVeiculoId(int veiculoId) { this.veiculoId = veiculoId; }

    public Vaga getVaga() { return vaga; }
    public void setVaga(Vaga vaga) { this.vaga = vaga; }

    public int getVagaId() { return vagaId; }
    public void setVagaId(int vagaId) { this.vagaId = vagaId; }

    public LocalDateTime getDataEntrada() { return dataEntrada; }
    public void setDataEntrada(LocalDateTime dataEntrada) { this.dataEntrada = dataEntrada; }

    public LocalDateTime getDataSaida() { return dataSaida; }
    public void setDataSaida(LocalDateTime dataSaida) { this.dataSaida = dataSaida; }

    public double getValorPago() { return valorPago; }
    public void setValorPago(double valorPago) { this.valorPago = valorPago; }
}
