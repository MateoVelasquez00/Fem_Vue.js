package co.edu.sena.cimm.backend.java.modelo;

public class TipoPrestamo {
    private int id_tipo;
    private String nombre;
    private double monto_max;
    private int plazo_max;
    private double tasa;

    public int getId_tipo() { return id_tipo; }
    public void setId_tipo(int id_tipo) { this.id_tipo = id_tipo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public double getMonto_max() { return monto_max; }
    public void setMonto_max(double monto_max) { this.monto_max = monto_max; }
    public int getPlazo_max() { return plazo_max; }
    public void setPlazo_max(int plazo_max) { this.plazo_max = plazo_max; }
    public double getTasa() { return tasa; }
    public void setTasa(double tasa) { this.tasa = tasa; }
}
