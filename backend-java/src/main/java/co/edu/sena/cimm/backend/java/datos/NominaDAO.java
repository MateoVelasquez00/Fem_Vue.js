package co.edu.sena.cimm.backend.java.datos;

import co.edu.sena.cimm.backend.java.modelo.DescuentoNomina;
import java.sql.*;
import java.util.*;

public class NominaDAO {
    public boolean existePeriodo(String periodo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM descuento_nomina WHERE periodo = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, periodo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void insertar(DescuentoNomina d) throws SQLException {
        String sql = "INSERT INTO descuento_nomina (id_empleado, id_prestamo, periodo, concepto, valor) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, d.getId_empleado());
            if (d.getId_prestamo() == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, d.getId_prestamo());
            }
            ps.setString(3, d.getPeriodo());
            ps.setString(4, d.getConcepto());
            ps.setDouble(5, d.getValor());
            ps.executeUpdate();
        }
    }

    public List<DescuentoNomina> listar(String periodo) throws SQLException {
        String sql = "SELECT d.*, e.documento, e.nombres, e.apellidos FROM descuento_nomina d " +
                     "INNER JOIN empleado e ON d.id_empleado = e.id_empleado " +
                     "WHERE (? = '' OR d.periodo = ?) ORDER BY d.id_descuento DESC";
        List<DescuentoNomina> lista = new ArrayList<>();
        String p = periodo == null ? "" : periodo.trim();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p);
            ps.setString(2, p);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DescuentoNomina d = new DescuentoNomina();
                    d.setId_descuento(rs.getInt("id_descuento"));
                    d.setId_empleado(rs.getInt("id_empleado"));
                    int idPre = rs.getInt("id_prestamo");
                    d.setId_prestamo(rs.wasNull() ? null : idPre);
                    d.setPeriodo(rs.getString("periodo"));
                    d.setConcepto(rs.getString("concepto"));
                    d.setValor(rs.getDouble("valor"));
                    d.setEmpleado_documento(rs.getString("documento"));
                    d.setEmpleado_nombre(rs.getString("nombres") + " " + rs.getString("apellidos"));
                    lista.add(d);
                }
            }
        }
        return lista;
    }

    public List<Map<String, Object>> reportePrestamosPorTipoYEstado() throws SQLException {
        String sql = "SELECT tp.nombre AS tipo, p.estado, COUNT(*) AS cantidad, " +
                     "COALESCE(SUM(p.monto), 0) AS monto_total, COALESCE(SUM(p.cuota_mensual), 0) AS cuotas_mensuales " +
                     "FROM prestamo p INNER JOIN tipo_prestamo tp ON p.id_tipo = tp.id_tipo " +
                     "GROUP BY tp.nombre, p.estado ORDER BY tp.nombre, p.estado";
        List<Map<String, Object>> res = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("tipo", rs.getString("tipo"));
                row.put("estado", rs.getString("estado"));
                row.put("cantidad", rs.getInt("cantidad"));
                row.put("monto_total", rs.getDouble("monto_total"));
                row.put("cuotas_mensuales", rs.getDouble("cuotas_mensuales"));
                res.add(row);
            }
        }
        return res;
    }

    public void registrarLogWhatsApp(String celular, String mensaje, String codigo) throws SQLException {
        String sql = "INSERT INTO whatsapp_log (celular, mensaje, codigo, fecha) VALUES (?, ?, ?, NOW())";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, celular);
            ps.setString(2, mensaje);
            ps.setString(3, codigo);
            ps.executeUpdate();
        }
    }

    public List<Map<String, Object>> listarLogsWhatsApp() throws SQLException {
        String sql = "SELECT id, celular, mensaje, codigo, fecha FROM whatsapp_log ORDER BY id DESC";
        List<Map<String, Object>> logs = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", rs.getInt("id"));
                m.put("celular", rs.getString("celular"));
                m.put("mensaje", rs.getString("mensaje"));
                m.put("codigo", rs.getString("codigo"));
                m.put("fecha", rs.getString("fecha"));
                logs.add(m);
            }
        }
        return logs;
    }
}
