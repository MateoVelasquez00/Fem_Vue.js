package co.edu.sena.cimm.backend.java.datos;

import co.edu.sena.cimm.backend.java.modelo.ActualizacionDatos;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ActualizacionDAO {
    private final FirmaDAO firmaDAO = new FirmaDAO();

    public ActualizacionDatos insertar(ActualizacionDatos act) throws SQLException {
        String sql = "INSERT INTO actualizacion_datos (id_empleado, datos_nuevos_json, estado, creado_el) VALUES (?, ?, 'pendiente', NOW())";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, act.getId_empleado());
            ps.setString(2, act.getDatos_nuevos_json());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) act.setId_actualizacion(keys.getInt(1));
            }
        }
        return act;
    }

    public ActualizacionDatos buscarPorId(int idAct) throws SQLException {
        String sql = "SELECT a.*, e.documento, e.nombres, e.apellidos FROM actualizacion_datos a " +
                     "INNER JOIN empleado e ON a.id_empleado = e.id_empleado WHERE a.id_actualizacion = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idAct);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public List<ActualizacionDatos> listar() throws SQLException {
        String sql = "SELECT a.*, e.documento, e.nombres, e.apellidos FROM actualizacion_datos a " +
                     "INNER JOIN empleado e ON a.id_empleado = e.id_empleado ORDER BY a.id_actualizacion DESC";
        List<ActualizacionDatos> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ActualizacionDatos act = mapear(rs);
                var firmas = firmaDAO.listarPorDocumento("actualizacion_datos", act.getId_actualizacion());
                if (!firmas.isEmpty()) act.setFirma(firmas.get(0));
                lista.add(act);
            }
        }
        return lista;
    }

    public void marcarAplicado(int idAct) throws SQLException {
        String sql = "UPDATE actualizacion_datos SET estado = 'aplicado' WHERE id_actualizacion = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idAct);
            ps.executeUpdate();
        }
    }

    private ActualizacionDatos mapear(ResultSet rs) throws SQLException {
        ActualizacionDatos a = new ActualizacionDatos();
        a.setId_actualizacion(rs.getInt("id_actualizacion"));
        a.setId_empleado(rs.getInt("id_empleado"));
        a.setDatos_nuevos_json(rs.getString("datos_nuevos_json"));
        a.setEstado(rs.getString("estado"));
        a.setCreado_el(rs.getString("creado_el"));
        a.setEmpleado_documento(rs.getString("documento"));
        a.setEmpleado_nombre(rs.getString("nombres") + " " + rs.getString("apellidos"));
        return a;
    }
}
