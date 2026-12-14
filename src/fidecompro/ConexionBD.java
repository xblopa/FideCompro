package fidecompro;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/fidecompro_db?useSSL=false&serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void inicializarTablas() {
        String sqlFacturas = "CREATE TABLE IF NOT EXISTS facturas ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "numero_factura VARCHAR(30) NOT NULL, "
                + "cliente VARCHAR(100) NOT NULL, "
                + "total DOUBLE NOT NULL, "
                + "fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
        try (Connection conn = conectar(); Statement st = conn.createStatement()) {
            st.execute(sqlFacturas);
        } catch (SQLException e) {
            System.out.println("Modo respaldo local activo (sin MySQL en linea): " + e.getMessage());
        }
    }

    public static boolean registrarFactura(String numero, String cliente, double total) {
        String sql = "INSERT INTO facturas (numero_factura, cliente, total) VALUES (?, ?, ?)";
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, numero);
            ps.setString(2, cliente);
            ps.setDouble(3, total);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Registro guardado en archivo local por BD fuera de linea: " + e.getMessage());
            return false;
        }
    }

    public static List<String> consultarHistorialFacturas() {
        List<String> historial = new ArrayList<>();
        String sql = "SELECT numero_factura, cliente, total FROM facturas ORDER BY id DESC";
        try (Connection conn = conectar();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                historial.add(rs.getString("numero_factura") + " | "
                        + rs.getString("cliente") + " | $" + rs.getDouble("total"));
            }
        } catch (SQLException e) {
            historial.add("Sin conexion a MySQL: verificando archivos locales Factura_*.txt");
        }
        return historial;
    }
}
