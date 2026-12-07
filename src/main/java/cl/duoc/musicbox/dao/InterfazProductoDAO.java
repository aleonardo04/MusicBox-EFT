package cl.duoc.musicbox.dao;

import cl.duoc.musicbox.model.ProductoMusical;
import java.util.List;

public interface InterfazProductoDAO {
    List<ProductoMusical> obtenerTodos();
    ProductoMusical buscarPorCodigo(String codigo);
    void insertar(ProductoMusical producto);
    void actualizar(ProductoMusical producto);
    void eliminar(String codigo);
}
