package cl.duoc.musicbox.model;

public class Vinilo extends ProductoMusical {

    private static final double RECARGO_DISCO_ADICIONAL = 30000;

    private int cantidadDiscos;
    private int velocidadRpm;

    public Vinilo() {
        super();
    }

    public Vinilo(String codigo, String titulo, String artista, double precioBase, String estado,
                  Proveedor proveedor, int cantidadDiscos, int velocidadRpm) {
        super(codigo, titulo, artista, precioBase, estado, proveedor);
        setCantidadDiscos(cantidadDiscos);
        setVelocidadRpm(velocidadRpm);
    }

    public int getCantidadDiscos() {
        return cantidadDiscos;
    }

    public void setCantidadDiscos(int cantidadDiscos) {
        if (cantidadDiscos < 1 || cantidadDiscos > 3) {
            throw new IllegalArgumentException("La cantidad de discos del Vinilo debe estar entre 1 y 3.");
        }
        this.cantidadDiscos = cantidadDiscos;
    }

    public int getVelocidadRpm() {
        return velocidadRpm;
    }

    public void setVelocidadRpm(int velocidadRpm) {
        if (velocidadRpm != 33 && velocidadRpm != 45) {
            throw new IllegalArgumentException("La velocidad del Vinilo debe ser 33 o 45 RPM.");
        }
        this.velocidadRpm = velocidadRpm;
    }

    @Override
    public String toString() {
        return super.toString() + " [Vinilo : " + cantidadDiscos + " disco(s), " + velocidadRpm + " RPM]";
    }

    @Override
    public String getTipo() {
        return TIPO_VINILO;
    }

    @Override
    public double calcularRecargoDiscos() {
        return (cantidadDiscos - 1) * RECARGO_DISCO_ADICIONAL;
    }

    @Override
    public double calcularPrecioFinal() {
        return getPrecioBase() + calcularRecargoDiscos();
    }
}
