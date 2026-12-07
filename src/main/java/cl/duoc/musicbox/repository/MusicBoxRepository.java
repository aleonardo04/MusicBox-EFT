package cl.duoc.musicbox.repository;

import cl.duoc.musicbox.dao.InterfazProductoDAO;
import cl.duoc.musicbox.dao.InterfazProveedorDAO;
import cl.duoc.musicbox.dao.ProductoDAO;
import cl.duoc.musicbox.dao.ProveedorDAO;
import cl.duoc.musicbox.model.ProductoMusical;
import cl.duoc.musicbox.model.Proveedor;

import java.util.List;

public class MusicBoxRepository {

    public static final int MAX_PRODUCTOS_POR_PROVEEDOR = 30;
    public static final int MAX_CD_ACTIVOS = 50;
    public static final int MAX_VINILO_ACTIVOS = 30;

    private final InterfazProductoDAO productoDAO;
    private final InterfazProveedorDAO proveedorDAO;

    public MusicBoxRepository() {
        this.productoDAO = new ProductoDAO();
        this.proveedorDAO = new ProveedorDAO();
    }

    public List<ProductoMusical> obtenerTodosLosProductos() {
        return productoDAO.obtenerTodos();
    }

    public List<Proveedor> obtenerTodosLosProveedores() {
        return proveedorDAO.obtenerTodos();
    }

    public Proveedor registrarProveedor(Proveedor proveedor) {
        proveedorDAO.insertar(proveedor);
        return proveedor;
    }

    public void registrarProducto(ProductoMusical nuevo) {
        List<ProductoMusical> productos = productoDAO.obtenerTodos();

        for (ProductoMusical p : productos) {
            if (p.getCodigo().equals(nuevo.getCodigo())) {
                throw new IllegalArgumentException("El código " + nuevo.getCodigo() + " ya existe.");
            }
        }

        int totalProveedor = contarPorProveedorEnLista(productos, nuevo.getProveedor().getId());
        if (totalProveedor >= MAX_PRODUCTOS_POR_PROVEEDOR) {
            throw new IllegalArgumentException(
                    "El proveedor alcanzó el límite máximo de " + MAX_PRODUCTOS_POR_PROVEEDOR + " productos."
            );
        }

        validarCapacidadPorTipo(productos, nuevo, null);
        productoDAO.insertar(nuevo);
    }

    public void actualizarProducto(ProductoMusical editado) {
        List<ProductoMusical> productos = productoDAO.obtenerTodos();
        ProductoMusical anterior = null;

        for (ProductoMusical p : productos) {
            if (p.getCodigo().equals(editado.getCodigo())) {
                anterior = p;
                break;
            }
        }

        if (anterior == null) {
            throw new IllegalArgumentException("No existe el producto con código " + editado.getCodigo());
        }

        if (anterior.getProveedor().getId() != editado.getProveedor().getId()) {
            int totalNuevoProveedor = contarPorProveedorEnLista(productos, editado.getProveedor().getId());
            if (totalNuevoProveedor >= MAX_PRODUCTOS_POR_PROVEEDOR) {
                throw new IllegalArgumentException(
                        "El proveedor alcanzó el límite máximo de " + MAX_PRODUCTOS_POR_PROVEEDOR + " productos."
                );
            }
        }

        validarCapacidadPorTipo(productos, editado, anterior);
        productoDAO.actualizar(editado);
    }

    public void eliminarProducto(String codigo) {
        productoDAO.eliminar(codigo);
    }

    private int contarPorProveedorEnLista(List<ProductoMusical> productos, int idProveedor) {
        int contador = 0;
        for (ProductoMusical p : productos) {
            if (p.getProveedor().getId() == idProveedor) {
                contador++;
            }
        }
        return contador;
    }

    private int contarActivosPorTipoEnLista(List<ProductoMusical> productos, String tipo) {
        int contador = 0;
        for (ProductoMusical p : productos) {
            if (p.getTipo().equals(tipo) && !ProductoMusical.ESTADO_VENDIDO.equals(p.getEstado())) {
                contador++;
            }
        }
        return contador;
    }

    private void validarCapacidadPorTipo(List<ProductoMusical> productos, ProductoMusical producto, ProductoMusical anterior) {
        if (ProductoMusical.ESTADO_VENDIDO.equals(producto.getEstado())) {
            return;
        }

        int activosActuales = contarActivosPorTipoEnLista(productos, producto.getTipo());

        if (anterior != null
                && anterior.getTipo().equals(producto.getTipo())
                && !ProductoMusical.ESTADO_VENDIDO.equals(anterior.getEstado())) {
            activosActuales--;
        }

        int limite = ProductoMusical.TIPO_CD.equals(producto.getTipo())
                ? MAX_CD_ACTIVOS
                : MAX_VINILO_ACTIVOS;

        if (activosActuales >= limite) {
            throw new IllegalArgumentException(
                    "Se alcanzó la capacidad máxima de " + limite + " unidades activas para " + producto.getTipo() + "."
            );
        }
    }
}
