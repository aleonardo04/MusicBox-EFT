package cl.duoc.musicbox.dao;

import cl.duoc.musicbox.model.Proveedor;
import java.util.List;

public interface InterfazProveedorDAO {
    List<Proveedor> obtenerTodos();
    Proveedor buscarPorCorreo(String correo);
    void insertar(Proveedor proveedor);
}
