package fidecompro;

public class Cliente extends Persona {
    private String telefono;

    public Cliente(String cedula, String nombre, String correo, String telefono) {
        super(cedula, nombre, correo);
        this.telefono = telefono;
    }

    @Override
    public String obtenerInformacion() {
        return "Cliente Cédula: " + id + " | " + nombre + " | Tel: " + telefono;
    }

    public String getCedula() { return id; }
    public String getTelefono() { return telefono; }
}