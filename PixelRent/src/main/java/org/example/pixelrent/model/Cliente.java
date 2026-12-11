package org.example.pixelrent.model;

public class Cliente {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente() {
    }

    public Cliente(String rut, String nombreCompleto, String telefono) {
        this.rut = rut;
        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }
}
