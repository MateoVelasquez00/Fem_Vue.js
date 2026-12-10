package co.edu.sena.cimm.backend.java.datos;

import co.edu.sena.cimm.backend.java.modelo.Firma;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FirmaDAO {
    public Firma insertar(Firma f) throws SQLException {
        String sql = "INSERT INTO firma (doc_tipo, referencia_id, firmante, firmante_nombre, celular_destino, codigo_otp, enviado_el, intentos_fallidos, estado) " +
                     "VALUES (?, ?, ?, ?, ?, ?, NOW(), 0, 'pendiente')";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, f.getDoc_tipo());
            ps.setInt(2, f.getReferencia_id());
            ps.setString(3, f.getFirmante());
            ps.setString(4, f.getFirmante_nombre());
            ps.setString(5, f.getCelular_destino());
            ps.setString(6, f.getCodigo_otp());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) f.setId_firma(keys.getInt(1));
            }
        }
        return buscarPorId(f.getId_firma());
    }

    public Firma buscarPorId(int idFirma) throws SQLException {
        String sql = "SELECT *, TIMESTAMPDIFF(MINUTE, enviado_el, NOW()) AS minutos_transcurridos FROM firma WHERE id_firma = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idFirma);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public int obtenerMinutosTranscurridos(int idFirma) throws SQLException {
        String sql = "SELECT TIMESTAMPDIFF(MINUTE, enviado_el, NOW()) AS mins FROM firma WHERE id_firma = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idFirma);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("mins");
            }
        }
        return 999;
    }

    public List<Firma> listarPorDocumento(String docTipo, int referenciaId) throws SQLException {
        String sql = "SELECT * FROM firma WHERE doc_tipo = ? AND referencia_id = ? ORDER BY id_firma";
        List<Firma> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, docTipo);
            ps.setInt(2, referenciaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public void registrarIntentoFallido(int idFirma, int intentos) throws SQLException {
        String sql = "UPDATE firma SET intentos_fallidos = ? WHERE id_firma = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, intentos);
            ps.setInt(2, idFirma);
            ps.executeUpdate();
        }
    }

    public void marcarVencido(int idFirma) throws SQLException {
        String sql = "UPDATE firma SET estado = 'vencido' WHERE id_firma = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idFirma);
            ps.executeUpdate();
        }
    }

    public void marcarFirmado(int idFirma) throws SQLException {
        String sql = "UPDATE firma SET estado = 'firmado', firmado_el = NOW() WHERE id_firma = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idFirma);
            ps.executeUpdate();
        }
    }

    public Firma renovarOtp(int idFirma, String nuevoOtp) throws SQLException {
        String sql = "UPDATE firma SET codigo_otp = ?, enviado_el = NOW(), intentos_fallidos = 0, estado = 'pendiente' WHERE id_firma = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoOtp);
            ps.setInt(2, idFirma);
            ps.executeUpdate();
        }
        return buscarPorId(idFirma);
    }

    private Firma mapear(ResultSet rs) throws SQLException {
        Firma f = new Firma();
        f.setId_firma(rs.getInt("id_firma"));
        f.setDoc_tipo(rs.getString("doc_tipo"));
        f.setReferencia_id(rs.getInt("referencia_id"));
        f.setFirmante(rs.getString("firmante"));
        f.setFirmante_nombre(rs.getString("firmante_nombre"));
        f.setCelular_destino(rs.getString("celular_destino"));
        f.setCodigo_otp(rs.getString("codigo_otp"));
        f.setEnviado_el(rs.getString("enviado_el"));
        f.setFirmado_el(rs.getString("firmado_el"));
        f.setIntentos_fallidos(rs.getInt("intentos_fallidos"));
        f.setEstado(rs.getString("estado"));
        return f;
    }
}
