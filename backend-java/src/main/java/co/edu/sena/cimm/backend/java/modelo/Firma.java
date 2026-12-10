package co.edu.sena.cimm.backend.java.modelo;

public class Firma {
    private int id_firma;
    private String doc_tipo;
    private int referencia_id;
    private String firmante;
    private String firmante_nombre;
    private String celular_destino;
    private String codigo_otp;
    private String enviado_el;
    private String firmado_el;
    private int intentos_fallidos;
    private String estado;

    public int getId_firma() { return id_firma; }
    public void setId_firma(int id_firma) { this.id_firma = id_firma; }
    public String getDoc_tipo() { return doc_tipo; }
    public void setDoc_tipo(String doc_tipo) { this.doc_tipo = doc_tipo; }
    public int getReferencia_id() { return referencia_id; }
    public void setReferencia_id(int referencia_id) { this.referencia_id = referencia_id; }
    public String getFirmante() { return firmante; }
    public void setFirmante(String firmante) { this.firmante = firmante; }
    public String getFirmante_nombre() { return firmante_nombre; }
    public void setFirmante_nombre(String firmante_nombre) { this.firmante_nombre = firmante_nombre; }
    public String getCelular_destino() { return celular_destino; }
    public void setCelular_destino(String celular_destino) { this.celular_destino = celular_destino; }
    public String getCodigo_otp() { return codigo_otp; }
    public void setCodigo_otp(String codigo_otp) { this.codigo_otp = codigo_otp; }
    public String getEnviado_el() { return enviado_el; }
    public void setEnviado_el(String enviado_el) { this.enviado_el = enviado_el; }
    public String getFirmado_el() { return firmado_el; }
    public void setFirmado_el(String firmado_el) { this.firmado_el = firmado_el; }
    public int getIntentos_fallidos() { return intentos_fallidos; }
    public void setIntentos_fallidos(int intentos_fallidos) { this.intentos_fallidos = intentos_fallidos; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
