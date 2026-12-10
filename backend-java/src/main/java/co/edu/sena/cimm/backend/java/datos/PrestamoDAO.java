package co.edu.sena.cimm.backend.java.datos;

import co.edu.sena.cimm.backend.java.modelo.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PrestamoDAO {
    private final FirmaDAO firmaDAO = new FirmaDAO();

    public Prestamo insertarConPlan(Prestamo p, List<PlanPago> plan) throws SQLException {
        String sqlPre = "INSERT INTO prestamo (id_empleado, id_tipo, monto, plazo_meses, tasa, cuota_mensual, descuenta_nomina, estado, fecha_solicitud) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, 'solicitado', CURDATE())";
        String sqlPlan = "INSERT INTO plan_pago (id_prestamo, numero, valor, interes, abono, saldo) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = Conexion.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(sqlPre, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, p.getId_empleado());
                    ps.setInt(2, p.getId_tipo());
                    ps.setDouble(3, p.getMonto());
                    ps.setInt(4, p.getPlazo_meses());
                    ps.setDouble(5, p.getTasa());
                    ps.setDouble(6, p.getCuota_mensual());
                    ps.setBoolean(7, p.isDescuenta_nomina());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) p.setId_prestamo(keys.getInt(1));
                    }
                }

                try (PreparedStatement psPlan = con.prepareStatement(sqlPlan)) {
                    for (PlanPago cuota : plan) {
                        psPlan.setInt(1, p.getId_prestamo());
                        psPlan.setInt(2, cuota.getNumero());
                        psPlan.setDouble(3, cuota.getValor());
                        psPlan.setDouble(4, cuota.getInteres());
                        psPlan.setDouble(5, cuota.getAbono());
                        psPlan.setDouble(6, cuota.getSaldo());
                        psPlan.addBatch();
                    }
                    psPlan.executeBatch();
                }

                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
        return buscarPorId(p.getId_prestamo());
    }

    public List<Prestamo> listarTodos() throws SQLException {
        String sql = "SELECT p.*, tp.nombre AS tipo_nombre, e.documento, e.nombres, e.apellidos, e.celular, c.nombre AS cargo_nombre " +
                     "FROM prestamo p " +
                     "INNER JOIN tipo_prestamo tp ON p.id_tipo = tp.id_tipo " +
                     "INNER JOIN empleado e ON p.id_empleado = e.id_empleado " +
                     "INNER JOIN cargo c ON e.cargo_id = c.id_cargo " +
                     "ORDER BY p.id_prestamo DESC";
        List<Prestamo> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Prestamo p = mapear(rs);
                p.setFirmas(firmaDAO.listarPorDocumento("prestamo", p.getId_prestamo()));
                p.setPlan(listarPlan(p.getId_prestamo()));
                lista.add(p);
            }
        }
        return lista;
    }

    public Prestamo buscarPorId(int idPrestamo) throws SQLException {
        String sql = "SELECT p.*, tp.nombre AS tipo_nombre, e.documento, e.nombres, e.apellidos, e.celular, c.nombre AS cargo_nombre " +
                     "FROM prestamo p " +
                     "INNER JOIN tipo_prestamo tp ON p.id_tipo = tp.id_tipo " +
                     "INNER JOIN empleado e ON p.id_empleado = e.id_empleado " +
                     "INNER JOIN cargo c ON e.cargo_id = c.id_cargo " +
                     "WHERE p.id_prestamo = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPrestamo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Prestamo p = mapear(rs);
                    p.setFirmas(firmaDAO.listarPorDocumento("prestamo", p.getId_prestamo()));
                    p.setPlan(listarPlan(p.getId_prestamo()));
                    return p;
                }
            }
        }
        return null;
    }

    public List<PlanPago> listarPlan(int idPrestamo) throws SQLException {
        String sql = "SELECT * FROM plan_pago WHERE id_prestamo = ? ORDER BY numero";
        List<PlanPago> plan = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPrestamo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PlanPago pp = new PlanPago();
                    pp.setId_plan(rs.getInt("id_plan"));
                    pp.setId_prestamo(rs.getInt("id_prestamo"));
                    pp.setNumero(rs.getInt("numero"));
                    pp.setValor(rs.getDouble("valor"));
                    pp.setInteres(rs.getDouble("interes"));
                    pp.setAbono(rs.getDouble("abono"));
                    pp.setSaldo(rs.getDouble("saldo"));
                    plan.add(pp);
                }
            }
        }
        return plan;
    }

    public double sumarCuotasVigentesEmpleado(int idEmpleado) throws SQLException {
        String sql = "SELECT COALESCE(SUM(cuota_mensual), 0) FROM prestamo WHERE id_empleado = ? AND estado IN ('solicitado', 'aprobado', 'en_pago')";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEmpleado);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        }
        return 0;
    }

    public void actualizarEstado(int idPrestamo, String estado) throws SQLException {
        String sql = "UPDATE prestamo SET estado = ? WHERE id_prestamo = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, idPrestamo);
            ps.executeUpdate();
        }
    }

    public void alternarLibranza(int idPrestamo) throws SQLException {
        String sql = "UPDATE prestamo SET descuenta_nomina = NOT descuenta_nomina WHERE id_prestamo = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPrestamo);
            ps.executeUpdate();
        }
    }

    private Prestamo mapear(ResultSet rs) throws SQLException {
        Prestamo p = new Prestamo();
        p.setId_prestamo(rs.getInt("id_prestamo"));
        p.setId_empleado(rs.getInt("id_empleado"));
        p.setId_tipo(rs.getInt("id_tipo"));
        p.setMonto(rs.getDouble("monto"));
        p.setPlazo_meses(rs.getInt("plazo_meses"));
        p.setTasa(rs.getDouble("tasa"));
        p.setCuota_mensual(rs.getDouble("cuota_mensual"));
        p.setDescuenta_nomina(rs.getBoolean("descuenta_nomina"));
        p.setEstado(rs.getString("estado"));
        p.setFecha_solicitud(rs.getString("fecha_solicitud"));
        p.setTipo_nombre(rs.getString("tipo_nombre"));

        Empleado e = new Empleado();
        e.setId_empleado(rs.getInt("id_empleado"));
        e.setDocumento(rs.getString("documento"));
        e.setNombres(rs.getString("nombres"));
        e.setApellidos(rs.getString("apellidos"));
        e.setCelular(rs.getString("celular"));
        e.setCargo_nombre(rs.getString("cargo_nombre"));
        p.setEmpleado(e);
        return p;
    }
}
