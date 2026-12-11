package org.example.pixelrent.model;

public abstract class Arriendo {
    private String codigo;
    private int dias;
    private String estado;
    private Cliente cliente;
    private double costoBase;
    private double descuento;
    private double costoFinal;

    public Arriendo() {
    }

    public Arriendo(String codigo, int dias, String estado, Cliente cliente) {
        this.codigo = codigo;
        this.dias = dias;
        this.estado = estado;
        this.cliente = cliente;
    }

    public abstract String getTipoArriendo();

    public abstract String getDetalleResumen();

    protected abstract double calcularMontoSubtipo();

    public void calcularTotales() {
        calcularTotales(false);
    }

    public void calcularTotales(boolean aplicaDescuentoFrecuente) {
        double base = calcularMontoSubtipo();
        double montoDescuento = 0.0;
        if (aplicaDescuentoFrecuente) {
            montoDescuento = base * 0.10;
        }
        this.costoBase = base;
        this.descuento = montoDescuento;
        this.costoFinal = base - montoDescuento;
    }

    public String getDepositoTexto() {
        if (this instanceof ConDeposito) {
            ConDeposito deposito = (ConDeposito) this;
            return "$" + deposito.calcularDeposito();
        }
        return "$0";
    }

    public String getClienteRut() {
        if (cliente == null) {
            return "";
        }
        return cliente.getRut();
    }

    public String getClienteNombre() {
        if (cliente == null) {
            return "";
        }
        return cliente.getNombreCompleto();
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public int getDias() {
        return dias;
    }

    public void setDias(int dias) {
        this.dias = dias;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public double getCostoBase() {
        return costoBase;
    }

    public void setCostoBase(double costoBase) {
        this.costoBase = costoBase;
    }

    public double getDescuento() {
        return descuento;
    }

    public void setDescuento(double descuento) {
        this.descuento = descuento;
    }

    public double getCostoFinal() {
        return costoFinal;
    }

    public void setCostoFinal(double costoFinal) {
        this.costoFinal = costoFinal;
    }
}
