package co.edu.sena.cimm.backend.java.datos;

import co.edu.sena.cimm.backend.java.modelo.TipoPrestamo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TipoPrestamoDAO {
    public List<TipoPrestamo> listar() throws SQLException {
        String sql = "SELECT id_tipo, nombre, monto_max, plazo_max, tasa FROM tipo_prestamo ORDER BY id_tipo";
        List<TipoPrestamo> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TipoPrestamo t = new TipoPrestamo();
                t.setId_tipo(rs.getInt("id_tipo"));
                t.setNombre(rs.getString("nombre"));
                t.setMonto_max(rs.getDouble("monto_max"));
                t.setPlazo_max(rs.getInt("plazo_max"));
                t.setTasa(rs.getDouble("tasa"));
                lista.add(t);
            }
        }
        return lista;
    }

    public TipoPrestamo buscarPorId(int idTipo) throws SQLException {
        String sql = "SELECT id_tipo, nombre, monto_max, plazo_max, tasa FROM tipo_prestamo WHERE id_tipo = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTipo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TipoPrestamo t = new TipoPrestamo();
                    t.setId_tipo(rs.getInt("id_tipo"));
                    t.setNombre(rs.getString("nombre"));
                    t.setMonto_max(rs.getDouble("monto_max"));
                    t.setPlazo_max(rs.getInt("plazo_max"));
                    t.setTasa(rs.getDouble("tasa"));
                    return t;
                }
            }
        }
        return null;
    }

    public void actualizar(TipoPrestamo t) throws SQLException {
        String sql = "UPDATE tipo_prestamo SET monto_max = ?, plazo_max = ?, tasa = ? WHERE id_tipo = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, t.getMonto_max());
            ps.setInt(2, t.getPlazo_max());
            ps.setDouble(3, t.getTasa());
            ps.setInt(4, t.getId_tipo());
            ps.executeUpdate();
        }
    }
}
