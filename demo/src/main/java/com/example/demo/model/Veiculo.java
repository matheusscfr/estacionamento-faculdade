package com.example.demo.model;

public abstract class Veiculo {

    private int id;
    private String placa;
    private String modelo;
    private String cor;
    private String tipo;

    public Veiculo(String placa, String modelo, String cor, String tipo) {
        this.placa = placa;
        this.modelo = modelo;
        this.cor = cor;
        this.tipo = tipo;
    }

    /**
     * Calcula o valor a pagar usando polimorfismo.
     * Cada subclasse aplica seu próprio multiplicador sobre o valor base.
     */
    public abstract double calcularValor(long minutos);

    protected double calcularValorBase(long minutos) {
        if (minutos <= 0) return 5.0;
        long horas = (minutos + 59) / 60; // arredonda para cima
        if (horas <= 1) return 5.0;
        return 5.0 + (horas - 1) * 3.0;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public String getCor() { return cor; }
    public void setCor(String cor) { this.cor = cor; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    @Override
    public String toString() {
        return placa + " - " + modelo + " (" + tipo + ")";
    }
}
