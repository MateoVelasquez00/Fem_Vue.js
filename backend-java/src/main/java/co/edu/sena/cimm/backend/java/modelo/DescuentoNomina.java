package co.edu.sena.cimm.backend.java.modelo;

public class DescuentoNomina {
    private int id_descuento;
    private int id_empleado;
    private Integer id_prestamo;
    private String periodo;
    private String concepto;
    private double valor;
    private String empleado_nombre;
    private String empleado_documento;

    public int getId_descuento() { return id_descuento; }
    public void setId_descuento(int id_descuento) { this.id_descuento = id_descuento; }
    public int getId_empleado() { return id_empleado; }
    public void setId_empleado(int id_empleado) { this.id_empleado = id_empleado; }
    public Integer getId_prestamo() { return id_prestamo; }
    public void setId_prestamo(Integer id_prestamo) { this.id_prestamo = id_prestamo; }
    public String getPeriodo() { return periodo; }
    public void setPeriodo(String periodo) { this.periodo = periodo; }
    public String getConcepto() { return concepto; }
    public void setConcepto(String concepto) { this.concepto = concepto; }
    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }
    public String getEmpleado_nombre() { return empleado_nombre; }
    public void setEmpleado_nombre(String empleado_nombre) { this.empleado_nombre = empleado_nombre; }
    public String getEmpleado_documento() { return empleado_documento; }
    public void setEmpleado_documento(String empleado_documento) { this.empleado_documento = empleado_documento; }
}
