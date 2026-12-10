package co.edu.sena.cimm.backend.java.modelo;

import java.util.List;

public class Prestamo {
    private int id_prestamo;
    private int id_empleado;
    private int id_tipo;
    private double monto;
    private int plazo_meses;
    private double tasa;
    private double cuota_mensual;
    private boolean descuenta_nomina;
    private String estado;
    private String fecha_solicitud;

    private Empleado empleado;
    private String tipo_nombre;
    private List<Firma> firmas;
    private List<PlanPago> plan;

    public int getId_prestamo() { return id_prestamo; }
    public void setId_prestamo(int id_prestamo) { this.id_prestamo = id_prestamo; }
    public int getId_empleado() { return id_empleado; }
    public void setId_empleado(int id_empleado) { this.id_empleado = id_empleado; }
    public int getId_tipo() { return id_tipo; }
    public void setId_tipo(int id_tipo) { this.id_tipo = id_tipo; }
    public double getMonto() { return monto; }
    public void setMonto(double monto) { this.monto = monto; }
    public int getPlazo_meses() { return plazo_meses; }
    public void setPlazo_meses(int plazo_meses) { this.plazo_meses = plazo_meses; }
    public double getTasa() { return tasa; }
    public void setTasa(double tasa) { this.tasa = tasa; }
    public double getCuota_mensual() { return cuota_mensual; }
    public void setCuota_mensual(double cuota_mensual) { this.cuota_mensual = cuota_mensual; }
    public boolean isDescuenta_nomina() { return descuenta_nomina; }
    public void setDescuenta_nomina(boolean descuenta_nomina) { this.descuenta_nomina = descuenta_nomina; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getFecha_solicitud() { return fecha_solicitud; }
    public void setFecha_solicitud(String fecha_solicitud) { this.fecha_solicitud = fecha_solicitud; }
    public Empleado getEmpleado() { return empleado; }
    public void setEmpleado(Empleado empleado) { this.empleado = empleado; }
    public String getTipo_nombre() { return tipo_nombre; }
    public void setTipo_nombre(String tipo_nombre) { this.tipo_nombre = tipo_nombre; }
    public List<Firma> getFirmas() { return firmas; }
    public void setFirmas(List<Firma> firmas) { this.firmas = firmas; }
    public List<PlanPago> getPlan() { return plan; }
    public void setPlan(List<PlanPago> plan) { this.plan = plan; }
}
