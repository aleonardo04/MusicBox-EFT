package cl.duoc.musicbox.model;

public class Proveedor {

    private int id;
    private String nombre;
    private String correo;
    private String telefono;

    public Proveedor() {
    }

    public Proveedor(int id, String nombre, String correo, String telefono) {
        setId(id);
        setNombre(nombre);
        setCorreo(correo);
        setTelefono(telefono);
    }

    public Proveedor(String nombre, String correo, String telefono) {
        setNombre(nombre);
        setCorreo(correo);
        setTelefono(telefono);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del proveedor no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty() || !correo.trim().contains("@") || !correo.trim().contains(".")) {
            throw new IllegalArgumentException("El correo del proveedor debe ser válido.");
        }
        this.correo = correo.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().length() != 9) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos.");
        }
        try {
            Integer.parseInt(telefono.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El teléfono debe ser numérico.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombre;
    }
}
