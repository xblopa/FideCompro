package fidecompro;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new VentanaLogin().setVisible(true);
        });
    }
}
// Registro de actualizacion final y trazabilidad del proyecto Fidecompro
class TrazabilidadEntrega {
    static final String RAMA_ENTREGA = "actualizacion-final-fidecompro";
    static final String VERSION_ENTREGA = "Avance2-Final";
}
