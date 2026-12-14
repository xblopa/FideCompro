package fidecompro;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class VentanaFacturacion extends JFrame {

    private JTextField txtCedula, txtNombre, txtCorreo, txtTelefono, txtCantidad;
    private JComboBox<String> cbProductos;
    private JTable tablaDetalles;
    private DefaultTableModel modelTabla;
    private JLabel lblSubtotal, lblIVA, lblTotal;
    
    private ArrayList<Producto> inventario;
    private Cliente clienteActual;
    private Factura facturaActual;

    public VentanaFacturacion() {
        setTitle("Fidecompro - Módulo de Facturación");
        setSize(720, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        inicializarInventario();

        // Panel Superior: Registro de Cliente
        JPanel panelCliente = new JPanel(new GridLayout(2, 4, 5, 5));
        panelCliente.setBorder(BorderFactory.createTitledBorder("Datos del Cliente"));
        
        panelCliente.add(new JLabel("Cédula:"));
        txtCedula = new JTextField();
        panelCliente.add(txtCedula);

        panelCliente.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        panelCliente.add(txtNombre);

        panelCliente.add(new JLabel("Correo:"));
        txtCorreo = new JTextField();
        panelCliente.add(txtCorreo);

        panelCliente.add(new JLabel("Teléfono:"));
        txtTelefono = new JTextField();
        panelCliente.add(txtTelefono);

        add(panelCliente, BorderLayout.NORTH);

        // Panel Centro: Selección de Productos y Tabla
        JPanel panelCentro = new JPanel(new BorderLayout(5, 5));
        
        JPanel panelAgregar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelAgregar.add(new JLabel("Producto:"));
        cbProductos = new JComboBox<>();
        for (Producto p : inventario) {
            cbProductos.addItem(p.getNombre() + " (₡" + p.getPrecio() + " - Stock: " + p.getStock() + ")");
        }
        panelAgregar.add(cbProductos);

        panelAgregar.add(new JLabel("Cantidad:"));
        txtCantidad = new JTextField("1", 5);
        panelAgregar.add(txtCantidad);

        JButton btnAgregar = new JButton("Agregar a Factura");
        panelAgregar.add(btnAgregar);
        panelCentro.add(panelAgregar, BorderLayout.NORTH);

        // Tabla de detalles
        modelTabla = new DefaultTableModel(new String[]{"Cantidad", "Producto", "Precio Unitario", "Subtotal"}, 0);
        tablaDetalles = new JTable(modelTabla);
        panelCentro.add(new JScrollPane(tablaDetalles), BorderLayout.CENTER);

        add(panelCentro, BorderLayout.CENTER);

        // Panel Inferior: Totales y Botón de Emisión
        JPanel panelInferior = new JPanel(new BorderLayout());
        
        JPanel panelTotales = new JPanel(new GridLayout(3, 2));
        panelTotales.add(new JLabel("Subtotal: "));
        lblSubtotal = new JLabel("₡0.00");
        panelTotales.add(lblSubtotal);

        panelTotales.add(new JLabel("IVA (13%): "));
        lblIVA = new JLabel("₡0.00");
        panelTotales.add(lblIVA);

        panelTotales.add(new JLabel("TOTAL: "));
        lblTotal = new JLabel("₡0.00");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 14));
        panelTotales.add(lblTotal);

        panelInferior.add(panelTotales, BorderLayout.WEST);

        JButton btnGenerarFactura = new JButton("Generar Factura Física (.txt)");
        btnGenerarFactura.setFont(new Font("Arial", Font.BOLD, 13));
        panelInferior.add(btnGenerarFactura, BorderLayout.EAST);

        add(panelInferior, BorderLayout.SOUTH);

        // Acciones
        btnAgregar.addActionListener(e -> agregarProductoAFactura());
        btnGenerarFactura.addActionListener(e -> emitirFactura());
    }

    private void inicializarInventario() {
        inventario = new ArrayList<>();
        inventario.add(new Producto("P001", "Arroz 5kg", "Abarrotes", 4500.0, 50));
        inventario.add(new Producto("P002", "Aceite Vegetal 1L", "Abarrotes", 1800.0, 30));
        inventario.add(new Producto("P003", "Detergente 2kg", "Limpieza", 3200.0, 20));
    }

    private void agregarProductoAFactura() {
        if (txtCedula.getText().trim().isEmpty() || txtNombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor complete los datos del cliente primero.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (clienteActual == null) {
            clienteActual = new Cliente(txtCedula.getText().trim(), txtNombre.getText().trim(), txtCorreo.getText().trim(), txtTelefono.getText().trim());
            facturaActual = new Factura(clienteActual);
        }

        int index = cbProductos.getSelectedIndex();
        Producto prodSeleccionado = inventario.get(index);
        
        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
            if (cantidad <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese una cantidad válida mayor a 0.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (facturaActual.agregarDetalle(prodSeleccionado, cantidad)) {
            double subtotalItem = prodSeleccionado.getPrecio() * cantidad;
            modelTabla.addRow(new Object[]{cantidad, prodSeleccionado.getNombre(), "₡" + prodSeleccionado.getPrecio(), "₡" + subtotalItem});
            
            lblSubtotal.setText(String.format("₡%,.2f", facturaActual.getSubtotalGeneral()));
            lblIVA.setText(String.format("₡%,.2f", facturaActual.getImpuesto()));
            lblTotal.setText(String.format("₡%,.2f", facturaActual.getTotal()));
        } else {
            JOptionPane.showMessageDialog(this, "Stock insuficiente para este producto.", "Sin Stock", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void emitirFactura() {
        if (facturaActual == null || facturaActual.getDetalles().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe agregar al menos un producto a la factura.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        facturaActual.generarFacturaFisica();
        JOptionPane.showMessageDialog(this, "¡Factura física generada con éxito en archivo .txt!", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
}