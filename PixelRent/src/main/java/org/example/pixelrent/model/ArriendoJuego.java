package org.example.pixelrent.model;

public class ArriendoJuego extends Arriendo {
    private String titulo;
    private String categoria;

    public ArriendoJuego() {
    }

    public ArriendoJuego(String codigo, int dias, String estado, Cliente cliente, String titulo, String categoria) {
        super(codigo, dias, estado, cliente);
        this.titulo = titulo;
        this.categoria = categoria;
    }

    @Override
    public String getTipoArriendo() {
        return "Juego";
    }

    @Override
    public String getDetalleResumen() {
        return titulo + " [" + categoria + "]";
    }

    @Override
    protected double calcularMontoSubtipo() {
        double tarifaDiaria = obtenerTarifaDiariaCategoria();
        return tarifaDiaria * getDias();
    }

    private double obtenerTarifaDiariaCategoria() {
        if ("Estreno".equals(categoria)) {
            return 2000.0;
        }
        if ("Clásico".equals(categoria) || "Clasico".equals(categoria)) {
            return 1000.0;
        }
        return 0.0;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }
}
