package cl.duoc.musicbox.model;

import java.util.List;

public abstract class ProductoMusical implements Multidisco {

    public static final String TIPO_CD = "CD";
    public static final String TIPO_VINILO = "Vinilo";

    public static final String ESTADO_PENDIENTE = "Pendiente de recepción";
    public static final String ESTADO_DISPONIBLE = "Disponible";
    public static final String ESTADO_VENDIDO = "Vendido";

    public static final List<String> ESTADOS_VALIDOS = List.of(
            ESTADO_PENDIENTE,
            ESTADO_DISPONIBLE,
            ESTADO_VENDIDO
    );

    private String codigo;
    private String titulo;
    private String artista;
    private double precioBase;
    private String estado;
    private Proveedor proveedor;

    public ProductoMusical() {
        this.estado = ESTADO_PENDIENTE;
    }

    public ProductoMusical(String codigo, String titulo, String artista, double precioBase, String estado, Proveedor proveedor) {
        setCodigo(codigo);
        setTitulo(titulo);
        setArtista(artista);
        setPrecioBase(precioBase);
        setEstado(estado);
        setProveedor(proveedor);
    }

    public ProductoMusical(String codigo, String titulo, String artista, double precioBase, Proveedor proveedor) {
        this(codigo, titulo, artista, precioBase, ESTADO_PENDIENTE, proveedor);
    }

    public abstract String getTipo();

    public abstract double calcularPrecioFinal();

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().length() != 8 || !codigo.trim().startsWith("MUS-")) {
            throw new IllegalArgumentException("El código debe tener formato MUS-XXXX (ej: MUS-0001).");
        }
        try {
            int numero = Integer.parseInt(codigo.trim().substring(4));
            if (numero < 1 || numero > 9999) {
                throw new IllegalArgumentException("El número del código debe estar entre 0001 y 9999.");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Los últimos 4 caracteres del código deben ser numéricos.");
        }
        this.codigo = codigo.trim();
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título no puede estar vacío.");
        }
        this.titulo = titulo.trim();
    }

    public String getArtista() {
        return artista;
    }

    public void setArtista(String artista) {
        if (artista == null || artista.trim().isEmpty()) {
            throw new IllegalArgumentException("El artista no puede estar vacío.");
        }
        this.artista = artista.trim();
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if (precioBase < 1000 || precioBase > 200000) {
            throw new IllegalArgumentException("El precio base debe estar entre $1.000 y $200.000.");
        }
        this.precioBase = precioBase;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS_VALIDOS.contains(estado)) {
            throw new IllegalArgumentException("El estado debe ser Pendiente de recepción, Disponible o Vendido.");
        }
        this.estado = estado;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        if (proveedor == null) {
            throw new IllegalArgumentException("Debe seleccionar o registrar un proveedor.");
        }
        this.proveedor = proveedor;
    }

    @Override
    public String toString() {
        return codigo + " - " + titulo;
    }
}
