package co.edu.sena.cimm.backend.java.modelo;

public class ActualizacionDatos {
    private int id_actualizacion;
    private int id_empleado;
    private String datos_nuevos_json;
    private String estado;
    private String creado_el;
    private String empleado_nombre;
    private String empleado_documento;
    private Firma firma;

    public int getId_actualizacion() { return id_actualizacion; }
    public void setId_actualizacion(int id_actualizacion) { this.id_actualizacion = id_actualizacion; }
    public int getId_empleado() { return id_empleado; }
    public void setId_empleado(int id_empleado) { this.id_empleado = id_empleado; }
    public String getDatos_nuevos_json() { return datos_nuevos_json; }
    public void setDatos_nuevos_json(String datos_nuevos_json) { this.datos_nuevos_json = datos_nuevos_json; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getCreado_el() { return creado_el; }
    public void setCreado_el(String creado_el) { this.creado_el = creado_el; }
    public String getEmpleado_nombre() { return empleado_nombre; }
    public void setEmpleado_nombre(String empleado_nombre) { this.empleado_nombre = empleado_nombre; }
    public String getEmpleado_documento() { return empleado_documento; }
    public void setEmpleado_documento(String empleado_documento) { this.empleado_documento = empleado_documento; }
    public Firma getFirma() { return firma; }
    public void setFirma(Firma firma) { this.firma = firma; }
}
