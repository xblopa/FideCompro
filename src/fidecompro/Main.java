package fidecompro;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Thread hiloServidor = new Thread(new ServidorFacturacion());
        hiloServidor.setDaemon(true);
        hiloServidor.start();

        SwingUtilities.invokeLater(() -> {
            new VentanaLogin().setVisible(true);
        });
    }
}

class TrazabilidadEntrega {
    static final String RAMA_ENTREGA = "implementacion-redes-bd-fidecompro";
    static final String VERSION_ENTREGA = "EntregaFinal-Redes-BD";
}
