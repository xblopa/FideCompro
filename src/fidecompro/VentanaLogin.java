package fidecompro;

import javax.swing.*;
import java.awt.*;

public class VentanaLogin extends JFrame {
    private JTextField txtUsuario;
    private JPasswordField txtContrasena;
    private JButton btnIngresar;

    public VentanaLogin() {
        setTitle("Fidecompro - Acceso al Sistema");
        setSize(350, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(3, 2, 10, 10));

        add(new JLabel("  Usuario:"));
        txtUsuario = new JTextField();
        add(txtUsuario);

        add(new JLabel("  Contraseña:"));
        txtContrasena = new JPasswordField();
        add(txtContrasena);

        btnIngresar = new JButton("Iniciar Sesión");
        add(new JLabel()); // Espaciador
        add(btnIngresar);

        btnIngresar.addActionListener(e -> autenticar());
    }

    private void autenticar() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtContrasena.getPassword()).trim();

        try {
            if (user.equals("admin") && pass.equals("1234")) {
                JOptionPane.showMessageDialog(this, "¡Bienvenido al sistema Fidecompro!", "Acceso Concedido", JOptionPane.INFORMATION_MESSAGE);
                new VentanaFacturacion().setVisible(true);
                dispose();
            } else {
                throw new UsuarioNoEncontradoException("Credenciales inválidas. Acceso denegado.");
            }
        } catch (UsuarioNoEncontradoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Autenticación", JOptionPane.ERROR_MESSAGE);
        }
    }
}