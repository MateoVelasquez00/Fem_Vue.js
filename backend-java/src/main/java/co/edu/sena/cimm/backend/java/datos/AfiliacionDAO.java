package co.edu.sena.cimm.backend.java.datos;

import co.edu.sena.cimm.backend.java.modelo.Afiliacion;
import co.edu.sena.cimm.backend.java.modelo.Empleado;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AfiliacionDAO {
    public List<Afiliacion> listar() throws SQLException {
        String sql = "SELECT a.*, e.documento, e.nombres, e.apellidos, e.celular, e.salario, e.activo " +
                     "FROM afiliacion a INNER JOIN empleado e ON a.id_empleado = e.id_empleado ORDER BY a.id_afiliacion";
        List<Afiliacion> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public Afiliacion buscarPorEmpleado(int idEmpleado) throws SQLException {
        String sql = "SELECT a.*, e.documento, e.nombres, e.apellidos, e.celular, e.salario, e.activo " +
                     "FROM afiliacion a INNER JOIN empleado e ON a.id_empleado = e.id_empleado WHERE a.id_empleado = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEmpleado);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public Afiliacion insertar(Afiliacion a) throws SQLException {
        String sql = "INSERT INTO afiliacion (id_empleado, fecha_afiliacion, aporte_mensual, saldo_ahorro) VALUES (?, ?, ?, ?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getId_empleado());
            ps.setDate(2, Date.valueOf(a.getFecha_afiliacion()));
            ps.setDouble(3, a.getAporte_mensual());
            ps.setDouble(4, a.getSaldo_ahorro());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) a.setId_afiliacion(keys.getInt(1));
            }
        }
        return a;
    }

    public void abonarAhorro(int idAfiliacion, double monto) throws SQLException {
        String sql = "UPDATE afiliacion SET saldo_ahorro = saldo_ahorro + ? WHERE id_afiliacion = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, monto);
            ps.setInt(2, idAfiliacion);
            ps.executeUpdate();
        }
    }

    private Afiliacion mapear(ResultSet rs) throws SQLException {
        Afiliacion a = new Afiliacion();
        a.setId_afiliacion(rs.getInt("id_afiliacion"));
        a.setId_empleado(rs.getInt("id_empleado"));
        a.setFecha_afiliacion(rs.getString("fecha_afiliacion"));
        a.setAporte_mensual(rs.getDouble("aporte_mensual"));
        a.setSaldo_ahorro(rs.getDouble("saldo_ahorro"));

        Empleado e = new Empleado();
        e.setId_empleado(rs.getInt("id_empleado"));
        e.setDocumento(rs.getString("documento"));
        e.setNombres(rs.getString("nombres"));
        e.setApellidos(rs.getString("apellidos"));
        e.setCelular(rs.getString("celular"));
        e.setSalario(rs.getDouble("salario"));
        e.setActivo(rs.getBoolean("activo"));
        a.setEmpleado(e);
        return a;
    }
}
