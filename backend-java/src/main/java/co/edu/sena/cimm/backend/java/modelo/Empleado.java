package co.edu.sena.cimm.backend.java.modelo;

public class Empleado {
    private int id_empleado;
    private String documento;
    private String nombres;
    private String apellidos;
    private String celular;
    private String correo;
    private String direccion;
    private String fecha_nacimiento;
    private int cargo_id;
    private double salario;
    private boolean activo;

    // Campos de vista enriquecida
    private String cargo_nombre;
    private boolean afiliado;

    public int getId_empleado() { return id_empleado; }
    public void setId_empleado(int id_empleado) { this.id_empleado = id_empleado; }
    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getCelular() { return celular; }
    public void setCelular(String celular) { this.celular = celular; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getFecha_nacimiento() { return fecha_nacimiento; }
    public void setFecha_nacimiento(String fecha_nacimiento) { this.fecha_nacimiento = fecha_nacimiento; }
    public int getCargo_id() { return cargo_id; }
    public void setCargo_id(int cargo_id) { this.cargo_id = cargo_id; }
    public double getSalario() { return salario; }
    public void setSalario(double salario) { this.salario = salario; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public String getCargo_nombre() { return cargo_nombre; }
    public void setCargo_nombre(String cargo_nombre) { this.cargo_nombre = cargo_nombre; }
    public boolean isAfiliado() { return afiliado; }
    public void setAfiliado(boolean afiliado) { this.afiliado = afiliado; }
}
