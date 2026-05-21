package com.example.demo.model;

public class Moto extends Veiculo {

    public Moto(String placa, String modelo, String cor) {
        super(placa, modelo, cor, "MOTO");
    }

    @Override
    public double calcularValor(long minutos) {
        return calcularValorBase(minutos) * 0.5;
    }
}
