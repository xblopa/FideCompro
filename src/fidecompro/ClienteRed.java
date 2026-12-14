package fidecompro;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClienteRed {
    private static final String HOST = "127.0.0.1";
    private static final int PUERTO = ServidorFacturacion.PUERTO;

    public static String enviarFacturaAlServidor(String numeroFactura, String cliente, double total) {
        try (Socket socket = new Socket(HOST, PUERTO);
             PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            salida.println("FACTURA|" + numeroFactura + "|" + cliente + "|" + total);
            String respuesta = entrada.readLine();
            return respuesta != null ? respuesta : "SIN_RESPUESTA";
        } catch (IOException e) {
            return "ERROR_RED: " + e.getMessage();
        }
    }
}
