package co.edu.sena.cimm.backend.java.modelo;

public class PlanPago {
    private int id_plan;
    private int id_prestamo;
    private int numero;
    private double valor;
    private double interes;
    private double abono;
    private double saldo;

    public int getId_plan() { return id_plan; }
    public void setId_plan(int id_plan) { this.id_plan = id_plan; }
    public int getId_prestamo() { return id_prestamo; }
    public void setId_prestamo(int id_prestamo) { this.id_prestamo = id_prestamo; }
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }
    public double getInteres() { return interes; }
    public void setInteres(double interes) { this.interes = interes; }
    public double getAbono() { return abono; }
    public void setAbono(double abono) { this.abono = abono; }
    public double getSaldo() { return saldo; }
    public void setSaldo(double saldo) { this.saldo = saldo; }
}
