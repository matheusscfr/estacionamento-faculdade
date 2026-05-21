package com.example.demo.model;

public class Carro extends Veiculo {

    public Carro(String placa, String modelo, String cor) {
        super(placa, modelo, cor, "CARRO");
    }

    @Override
    public double calcularValor(long minutos) {
        return calcularValorBase(minutos);
    }
}
