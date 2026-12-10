package co.edu.sena.cimm.backend.java.datos;

import co.edu.sena.cimm.backend.java.modelo.Cargo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CargoDAO {
    public List<Cargo> listar() throws SQLException {
        String sql = "SELECT id_cargo, nombre, salario FROM cargo ORDER BY id_cargo";
        List<Cargo> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cargo c = new Cargo();
                c.setId_cargo(rs.getInt("id_cargo"));
                c.setNombre(rs.getString("nombre"));
                c.setSalario(rs.getDouble("salario"));
                lista.add(c);
            }
        }
        return lista;
    }

    public Cargo buscarPorId(int idCargo) throws SQLException {
        String sql = "SELECT id_cargo, nombre, salario FROM cargo WHERE id_cargo = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCargo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cargo c = new Cargo();
                    c.setId_cargo(rs.getInt("id_cargo"));
                    c.setNombre(rs.getString("nombre"));
                    c.setSalario(rs.getDouble("salario"));
                    return c;
                }
            }
        }
        return null;
    }

    public Cargo insertar(Cargo c) throws SQLException {
        String sql = "INSERT INTO cargo (nombre, salario) VALUES (?, ?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNombre());
            ps.setDouble(2, c.getSalario());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) c.setId_cargo(keys.getInt(1));
            }
        }
        return c;
    }
}
