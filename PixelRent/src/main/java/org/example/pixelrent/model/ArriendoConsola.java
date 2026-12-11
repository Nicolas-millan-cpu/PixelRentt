package org.example.pixelrent.model;

public class ArriendoConsola extends Arriendo implements ConDeposito {
    private String modelo;
    private int cantidadControles;

    public ArriendoConsola() {
    }

    public ArriendoConsola(String codigo, int dias, String estado, Cliente cliente, String modelo, int cantidadControles) {
        super(codigo, dias, estado, cliente);
        this.modelo = modelo;
        this.cantidadControles = cantidadControles;
    }

    @Override
    public String getTipoArriendo() {
        return "Consola";
    }

    @Override
    public String getDetalleResumen() {
        return modelo + " (" + cantidadControles + " control(es))";
    }

    @Override
    protected double calcularMontoSubtipo() {
        double tarifaDiaria = obtenerTarifaDiariaModelo();
        double recargoControlesAdicionales = (cantidadControles - 1) * 1000.0;
        return (tarifaDiaria * getDias()) + recargoControlesAdicionales;
    }

    private double obtenerTarifaDiariaModelo() {
        if ("PS5".equals(modelo)) {
            return 5000.0;
        }
        if ("Xbox".equals(modelo)) {
            return 4500.0;
        }
        if ("Switch".equals(modelo)) {
            return 3500.0;
        }
        return 0.0;
    }

    @Override
    public int calcularDeposito() {
        return 20000;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getCantidadControles() {
        return cantidadControles;
    }

    public void setCantidadControles(int cantidadControles) {
        this.cantidadControles = cantidadControles;
    }
}
