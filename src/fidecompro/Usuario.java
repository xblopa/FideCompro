package fidecompro;

public class Usuario extends Persona {
    private String username;
    private String password;

    public Usuario(String id, String nombre, String correo, String username, String password) {
        super(id, nombre, correo);
        this.username = username;
        this.password = password;
    }

    public boolean autenticar(String user, String pass) {
        return this.username.equalsIgnoreCase(user) && this.password.equals(pass);
    }

    @Override
    public String obtenerInformacion() {
        return "Usuario: " + username + " | Nombre: " + nombre;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
}