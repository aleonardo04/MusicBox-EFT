package cl.duoc.musicbox.dao;

import cl.duoc.musicbox.database.ConexionDB;
import cl.duoc.musicbox.model.CD;
import cl.duoc.musicbox.model.ProductoMusical;
import cl.duoc.musicbox.model.Proveedor;
import cl.duoc.musicbox.model.Vinilo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO implements InterfazProductoDAO {

    @Override
    public List<ProductoMusical> obtenerTodos() {
        List<ProductoMusical> lista = new ArrayList<>();
        String sql = "SELECT pm.codigo, pm.tipo, pm.titulo, pm.artista, pm.precio_base, pm.estado, " +
                "pm.cantidad_discos, pm.cantidad_canciones, pm.velocidad_rpm, " +
                "pr.id AS prov_id, pr.nombre AS prov_nombre, pr.correo AS prov_correo, pr.telefono AS prov_telefono " +
                "FROM productos pm " +
                "JOIN proveedor pr ON pm.id_proveedor = pr.id " +
                "ORDER BY pm.codigo";

        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(leerProducto(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible leer los productos musicales.", e);
        }
        return lista;
    }

    @Override
    public ProductoMusical buscarPorCodigo(String codigo) {
        String sql = "SELECT pm.codigo, pm.tipo, pm.titulo, pm.artista, pm.precio_base, pm.estado, " +
                "pm.cantidad_discos, pm.cantidad_canciones, pm.velocidad_rpm, " +
                "pr.id AS prov_id, pr.nombre AS prov_nombre, pr.correo AS prov_correo, pr.telefono AS prov_telefono " +
                "FROM productos pm " +
                "JOIN proveedor pr ON pm.id_proveedor = pr.id " +
                "WHERE pm.codigo = ?";

        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return leerProducto(rs);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar producto.", e);
        }
        return null;
    }

    private ProductoMusical leerProducto(ResultSet rs) throws SQLException {
        Proveedor proveedor = new Proveedor(
                rs.getInt("prov_id"),
                rs.getString("prov_nombre"),
                rs.getString("prov_correo"),
                rs.getString("prov_telefono")
        );

        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        String titulo = rs.getString("titulo");
        String artista = rs.getString("artista");
        double precioBase = rs.getDouble("precio_base");
        String estado = rs.getString("estado");
        int discos = rs.getInt("cantidad_discos");

        if (ProductoMusical.TIPO_CD.equals(tipo)) {
            int canciones = rs.getInt("cantidad_canciones");
            return new CD(codigo, titulo, artista, precioBase, estado, proveedor, discos, canciones);
        } else {
            int rpm = rs.getInt("velocidad_rpm");
            return new Vinilo(codigo, titulo, artista, precioBase, estado, proveedor, discos, rpm);
        }
    }
    @Override
    public void insertar(ProductoMusical producto) {
        String sql = "INSERT INTO productos (codigo, tipo, titulo, artista, precio_base, estado, " +
                "id_proveedor, cantidad_discos, cantidad_canciones, velocidad_rpm) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, producto.getCodigo());
            ps.setString(2, producto.getTipo());
            ps.setString(3, producto.getTitulo());
            ps.setString(4, producto.getArtista());
            ps.setDouble(5, producto.getPrecioBase());
            ps.setString(6, producto.getEstado());
            ps.setInt(7, producto.getProveedor().getId());

            if (producto instanceof CD cd) {
                ps.setInt(8, cd.getCantidadDiscos());
                ps.setInt(9, cd.getCantidadCanciones());
                ps.setNull(10, Types.INTEGER);
            } else if (producto instanceof Vinilo vinilo) {
                ps.setInt(8, vinilo.getCantidadDiscos());
                ps.setNull(9, Types.INTEGER);
                ps.setInt(10, vinilo.getVelocidadRpm());
            }

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se insertó ningún registro.", null);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible insertar el producto.", e);
        }
    }

    @Override
    public void actualizar(ProductoMusical producto) {
        String sql = "UPDATE productos SET tipo = ?, titulo = ?, artista = ?, precio_base = ?, " +
                "estado = ?, id_proveedor = ?, cantidad_discos = ?, cantidad_canciones = ?, velocidad_rpm = ? " +
                "WHERE codigo = ?";

        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, producto.getTipo());
            ps.setString(2, producto.getTitulo());
            ps.setString(3, producto.getArtista());
            ps.setDouble(4, producto.getPrecioBase());
            ps.setString(5, producto.getEstado());
            ps.setInt(6, producto.getProveedor().getId());

            if (producto instanceof CD cd) {
                ps.setInt(7, cd.getCantidadDiscos());
                ps.setInt(8, cd.getCantidadCanciones());
                ps.setNull(9, Types.INTEGER);
            } else if (producto instanceof Vinilo vinilo) {
                ps.setInt(7, vinilo.getCantidadDiscos());
                ps.setNull(8, Types.INTEGER);
                ps.setInt(9, vinilo.getVelocidadRpm());
            }

            ps.setString(10, producto.getCodigo());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se actualizó ningún registro.", null);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el producto.", e);
        }
    }

    @Override
    public void eliminar(String codigo) {
        String sql = "DELETE FROM productos WHERE codigo = ?";
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se eliminó ningún registro.", null);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el producto.", e);
        }
    }
}