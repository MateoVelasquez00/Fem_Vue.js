package co.edu.sena.cimm.backend.java.modelo;

import java.util.List;

public class Afiliacion {
    private int id_afiliacion;
    private int id_empleado;
    private String fecha_afiliacion;
    private double aporte_mensual;
    private double saldo_ahorro;
    private Empleado empleado;
    private List<Prestamo> prestamosVigentes;

    public int getId_afiliacion() { return id_afiliacion; }
    public void setId_afiliacion(int id_afiliacion) { this.id_afiliacion = id_afiliacion; }
    public int getId_empleado() { return id_empleado; }
    public void setId_empleado(int id_empleado) { this.id_empleado = id_empleado; }
    public String getFecha_afiliacion() { return fecha_afiliacion; }
    public void setFecha_afiliacion(String fecha_afiliacion) { this.fecha_afiliacion = fecha_afiliacion; }
    public double getAporte_mensual() { return aporte_mensual; }
    public void setAporte_mensual(double aporte_mensual) { this.aporte_mensual = aporte_mensual; }
    public double getSaldo_ahorro() { return saldo_ahorro; }
    public void setSaldo_ahorro(double saldo_ahorro) { this.saldo_ahorro = saldo_ahorro; }
    public Empleado getEmpleado() { return empleado; }
    public void setEmpleado(Empleado empleado) { this.empleado = empleado; }
    public List<Prestamo> getPrestamosVigentes() { return prestamosVigentes; }
    public void setPrestamosVigentes(List<Prestamo> prestamosVigentes) { this.prestamosVigentes = prestamosVigentes; }
}
