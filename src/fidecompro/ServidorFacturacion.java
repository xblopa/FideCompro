package fidecompro;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class ServidorFacturacion implements Runnable {
    public static final int PUERTO = 5050;
    private volatile boolean activo = true;

    @Override
    public void run() {
        ConexionBD.inicializarTablas();
        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {
            System.out.println("[ServidorFideCompro] Escuchando en puerto " + PUERTO);
            while (activo) {
                Socket clienteSocket = serverSocket.accept();
                Thread hiloCliente = new Thread(new ManejadorCliente(clienteSocket));
                hiloCliente.setDaemon(true);
                hiloCliente.start();
            }
        } catch (IOException e) {
            System.out.println("[ServidorFideCompro] Puerto en uso o servidor detenido: " + e.getMessage());
        }
    }

    public void detener() {
        activo = false;
    }

    private static class ManejadorCliente implements Runnable {
        private final Socket socket;

        public ManejadorCliente(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter salida = new PrintWriter(socket.getOutputStream(), true)) {
                String trama = entrada.readLine();
                if (trama != null && trama.startsWith("FACTURA|")) {
                    String[] partes = trama.split("\\|");
                    if (partes.length == 4) {
                        String num = partes[1];
                        String cli = partes[2];
                        double total = Double.parseDouble(partes[3]);
                        boolean enBD = ConexionBD.registrarFactura(num, cli, total);
                        salida.println(enBD ? "OK_BD_REGISTRADA" : "OK_RESPALDO_LOCAL");
                    } else {
                        salida.println("ERROR_FORMATO_TRAMA");
                    }
                } else {
                    salida.println("CONEXION_ACTIVA_FIDECOMPRO");
                }
            } catch (Exception e) {
                System.out.println("[ManejadorCliente] Error de comunicacion: " + e.getMessage());
            } finally {
                try {
                    socket.close();
                } catch (IOException ignored) {
                }
            }
        }
    }
}
