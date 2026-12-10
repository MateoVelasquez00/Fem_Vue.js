package co.edu.sena.cimm.backend.java.datos;

import co.edu.sena.cimm.backend.java.modelo.Empleado;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmpleadoDAO {
    public List<Empleado> listar(String filtro) throws SQLException {
        String sql = "SELECT e.*, c.nombre AS cargo_nombre, " +
                     "(SELECT COUNT(*) FROM afiliacion a WHERE a.id_empleado = e.id_empleado) AS es_afiliado " +
                     "FROM empleado e INNER JOIN cargo c ON e.cargo_id = c.id_cargo " +
                     "WHERE (? = '' OR e.documento LIKE ? OR e.apellidos LIKE ? OR e.nombres LIKE ?) " +
                     "ORDER BY e.id_empleado";
        List<Empleado> lista = new ArrayList<>();
        String q = filtro == null ? "" : filtro.trim();
        String like = "%" + q + "%";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, q);
            ps.setString(2, like);
            ps.setString(3, like);
            ps.setString(4, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public Empleado buscarPorId(int idEmpleado) throws SQLException {
        String sql = "SELECT e.*, c.nombre AS cargo_nombre, " +
                     "(SELECT COUNT(*) FROM afiliacion a WHERE a.id_empleado = e.id_empleado) AS es_afiliado " +
                     "FROM empleado e INNER JOIN cargo c ON e.cargo_id = c.id_cargo WHERE e.id_empleado = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEmpleado);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public Empleado buscarGerenteActivo() throws SQLException {
        String sql = "SELECT e.*, c.nombre AS cargo_nombre, 0 AS es_afiliado " +
                     "FROM empleado e INNER JOIN cargo c ON e.cargo_id = c.id_cargo " +
                     "WHERE e.activo = TRUE AND (e.cargo_id = 3 OR LOWER(c.nombre) LIKE '%gerente%') LIMIT 1";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return mapear(rs);
        }
        return null;
    }

    public boolean existeDocumento(String doc, Integer excluirId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM empleado WHERE documento = ? AND (? IS NULL OR id_empleado <> ?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, doc);
            if (excluirId == null) {
                ps.setNull(2, Types.INTEGER);
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(2, excluirId);
                ps.setInt(3, excluirId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean existeCelular(String cel, Integer excluirId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM empleado WHERE celular = ? AND (? IS NULL OR id_empleado <> ?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cel);
            if (excluirId == null) {
                ps.setNull(2, Types.INTEGER);
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(2, excluirId);
                ps.setInt(3, excluirId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public Empleado insertar(Empleado e) throws SQLException {
        String sql = "INSERT INTO empleado (documento, nombres, apellidos, celular, correo, direccion, fecha_nacimiento, cargo_id, salario, activo) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, TRUE)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getDocumento());
            ps.setString(2, e.getNombres());
            ps.setString(3, e.getApellidos());
            ps.setString(4, e.getCelular());
            ps.setString(5, e.getCorreo());
            ps.setString(6, e.getDireccion());
            ps.setDate(7, Date.valueOf(e.getFecha_nacimiento()));
            ps.setInt(8, e.getCargo_id());
            ps.setDouble(9, e.getSalario());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) e.setId_empleado(keys.getInt(1));
            }
        }
        e.setActivo(true);
        return e;
    }

    public void actualizarDatos(Empleado e) throws SQLException {
        String sql = "UPDATE empleado SET nombres=?, apellidos=?, celular=?, correo=?, direccion=?, cargo_id=?, salario=? WHERE id_empleado=?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getNombres());
            ps.setString(2, e.getApellidos());
            ps.setString(3, e.getCelular());
            ps.setString(4, e.getCorreo());
            ps.setString(5, e.getDireccion());
            ps.setInt(6, e.getCargo_id());
            ps.setDouble(7, e.getSalario());
            ps.setInt(8, e.getId_empleado());
            ps.executeUpdate();
        }
    }

    public void cambiarEstado(int idEmpleado, boolean activo) throws SQLException {
        String sql = "UPDATE empleado SET activo = ? WHERE id_empleado = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, activo);
            ps.setInt(2, idEmpleado);
            ps.executeUpdate();
        }
    }

    private Empleado mapear(ResultSet rs) throws SQLException {
        Empleado e = new Empleado();
        e.setId_empleado(rs.getInt("id_empleado"));
        e.setDocumento(rs.getString("documento"));
        e.setNombres(rs.getString("nombres"));
        e.setApellidos(rs.getString("apellidos"));
        e.setCelular(rs.getString("celular"));
        e.setCorreo(rs.getString("correo"));
        e.setDireccion(rs.getString("direccion"));
        e.setFecha_nacimiento(rs.getString("fecha_nacimiento"));
        e.setCargo_id(rs.getInt("cargo_id"));
        e.setSalario(rs.getDouble("salario"));
        e.setActivo(rs.getBoolean("activo"));
        e.setCargo_nombre(rs.getString("cargo_nombre"));
        e.setAfiliado(rs.getInt("es_afiliado") > 0);
        return e;
    }
}
