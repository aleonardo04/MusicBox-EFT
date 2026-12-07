package cl.duoc.musicbox.dao;

import cl.duoc.musicbox.database.ConexionDB;
import cl.duoc.musicbox.model.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProveedorDAO implements InterfazProveedorDAO {

    @Override
    public List<Proveedor> obtenerTodos() {
        List<Proveedor> proveedores = new ArrayList<>();
        String sql = "SELECT id, nombre, correo, telefono FROM proveedor ORDER BY nombre";
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                proveedores.add(new Proveedor(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("correo"),
                        rs.getString("telefono")
                ));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible leer los proveedores.", e);
        }
        return proveedores;
    }

    @Override
    public Proveedor buscarPorCorreo(String correo) {
        String sql = "SELECT id, nombre, correo, telefono FROM proveedor WHERE correo = ?";
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Proveedor(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getString("correo"),
                            rs.getString("telefono")
                    );
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible buscar el proveedor.", e);
        }
        return null;
    }

    @Override
    public void insertar(Proveedor proveedor) {
        String sql = "INSERT INTO proveedor (nombre, correo, telefono) VALUES (?, ?, ?)";
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, proveedor.getNombre());
            ps.setString(2, proveedor.getCorreo());
            ps.setString(3, proveedor.getTelefono());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo registrar el proveedor.", null);
            }
            Proveedor guardado = buscarPorCorreo(proveedor.getCorreo());
            if (guardado != null) {
                proveedor.setId(guardado.getId());
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar el proveedor.", e);
        }
    }
}
