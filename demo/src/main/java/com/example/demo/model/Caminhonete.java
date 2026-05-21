package com.example.demo.model;

public class Caminhonete extends Veiculo {

    public Caminhonete(String placa, String modelo, String cor) {
        super(placa, modelo, cor, "CAMINHONETE");
    }

    @Override
    public double calcularValor(long minutos) {
        return calcularValorBase(minutos) * 1.5;
    }
}
