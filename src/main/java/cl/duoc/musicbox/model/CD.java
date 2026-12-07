package cl.duoc.musicbox.model;

public class CD extends ProductoMusical {

    private static final double RECARGO_DISCO_ADICIONAL = 8000;

    private int cantidadDiscos;
    private int cantidadCanciones;

    public CD() {
        super();
    }

    public CD(String codigo, String titulo, String artista, double precioBase, String estado,
              Proveedor proveedor, int cantidadDiscos, int cantidadCanciones) {
        super(codigo, titulo, artista, precioBase, estado, proveedor);
        setCantidadDiscos(cantidadDiscos);
        setCantidadCanciones(cantidadCanciones);
    }

    public int getCantidadDiscos() {
        return cantidadDiscos;
    }

    public void setCantidadDiscos(int cantidadDiscos) {
        if (cantidadDiscos < 1 || cantidadDiscos > 3) {
            throw new IllegalArgumentException("La cantidad de discos del CD debe estar entre 1 y 3.");
        }
        this.cantidadDiscos = cantidadDiscos;
    }

    public int getCantidadCanciones() {
        return cantidadCanciones;
    }

    public void setCantidadCanciones(int cantidadCanciones) {
        if (cantidadCanciones < 1 || cantidadCanciones > 99) {
            throw new IllegalArgumentException("La cantidad de canciones del CD debe estar entre 1 y 99.");
        }
        this.cantidadCanciones = cantidadCanciones;
    }

    @Override
    public String getTipo() {
        return TIPO_CD;
    }

    @Override
    public double calcularRecargoDiscos() {
        return (cantidadDiscos - 1) * RECARGO_DISCO_ADICIONAL;
    }

    @Override
    public String toString() {
        return super.toString() + " [CD : " + cantidadDiscos + " disco(s), " + cantidadCanciones + " canciones]";
    }

    @Override
    public double calcularPrecioFinal() {
        return getPrecioBase() + calcularRecargoDiscos();
    }
}
