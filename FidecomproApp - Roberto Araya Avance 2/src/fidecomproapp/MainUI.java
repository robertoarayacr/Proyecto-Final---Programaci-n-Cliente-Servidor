/**
 *
 * @author Roberto Araya
 */
package fidecomproapp;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;

/**
 * Interfaz gráfica principal (Swing) con menú y pestañas:
 * - Clientes (registrar/listar)
 * - Productos (registrar/listar)
 * - Facturación (agregar ítems, total, generar archivo)
 * - Inventario (listar y cambiar umbral)
 * Login requerido. Admin por defecto: admin/admin123
 */
public class MainUI extends JFrame {

    // Núcleo
    private final Sistema sistema = new Sistema();
    private Usuario usuarioActual = null;
    private int secuenciaFactura = 1;

    // Estado
    private JLabel lblUsuario;

    // Clientes
    private JTextField txtCliId, txtCliNombre, txtCliDir, txtCliTel, txtCliEmail;
    private DefaultTableModel modeloClientes;

    // Productos
    private JTextField txtProdCodigo, txtProdNombre, txtProdDesc, txtProdPrecio, txtProdStock;
    private DefaultTableModel modeloProductos;

    // Facturación
    private JComboBox<Cliente> cbCliente;
    private JComboBox<Producto> cbProducto;
    private JSpinner spCantidad;
    private DefaultTableModel modeloItems;
    private JLabel lblTotal;
    private double totalActual = 0.0;

    // Inventario
    private JTextArea taInventario;
    private JSpinner spUmbral;

    public MainUI() {
        super("Fidecompro - Facturación");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(8, 8, 8, 8));

        setJMenuBar(buildMenuBar());
        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);

        seed();                 // datos demo (opcional)
        SwingUtilities.invokeLater(this::accionLogin); // pedir login al inicio
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu mArchivo = new JMenu("Archivo");
        JMenuItem miSalir = new JMenuItem("Salir");
        miSalir.addActionListener(e -> System.exit(0));
        mArchivo.add(miSalir);

        JMenu mSesion = new JMenu("Sesión");
        JMenuItem miLogin = new JMenuItem("Iniciar sesión...");
        miLogin.addActionListener(e -> accionLogin());
        JMenuItem miLogout = new JMenuItem("Cerrar sesión");
        miLogout.addActionListener(e -> accionLogout());
        mSesion.add(miLogin);
        mSesion.add(miLogout);

        bar.add(mArchivo);
        bar.add(mSesion);
        return bar;
    }

    private JComponent buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        JLabel titulo = new JLabel("FIDECOMPRO - Sistema de Facturación");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));
        p.add(titulo, BorderLayout.WEST);

        lblUsuario = new JLabel("Usuario: (no autenticado)");
        p.add(lblUsuario, BorderLayout.EAST);
        p.setBorder(new EmptyBorder(0, 0, 8, 0));
        return p;
    }

    private JComponent buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Clientes", buildClientesPanel());
        tabs.addTab("Productos", buildProductosPanel());
        tabs.addTab("Facturación", buildFacturacionPanel());
        tabs.addTab("Inventario", buildInventarioPanel());
        return tabs;
    }

    // ===== Clientes =====
    private JComponent buildClientesPanel() {
        JPanel root = new JPanel(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        txtCliId = new JTextField();
        txtCliNombre = new JTextField();
        txtCliDir = new JTextField();
        txtCliTel = new JTextField();
        txtCliEmail = new JTextField();
        form.add(new JLabel("Identificación:")); form.add(txtCliId);
        form.add(new JLabel("Nombre:"));        form.add(txtCliNombre);
        form.add(new JLabel("Dirección:"));     form.add(txtCliDir);
        form.add(new JLabel("Teléfono:"));      form.add(txtCliTel);
        form.add(new JLabel("Email:"));         form.add(txtCliEmail);

        JButton btnGuardar = new JButton("Registrar cliente");
        btnGuardar.addActionListener(e -> onRegistrarCliente());
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acciones.add(btnGuardar);

        JPanel norte = new JPanel(new BorderLayout(5, 5));
        norte.add(form, BorderLayout.CENTER);
        norte.add(acciones, BorderLayout.SOUTH);

        modeloClientes = new DefaultTableModel(new Object[]{"ID", "Nombre", "Dirección", "Teléfono", "Email"}, 0);
        JTable tabla = new JTable(modeloClientes);
        JScrollPane sp = new JScrollPane(tabla);

        root.add(norte, BorderLayout.NORTH);
        root.add(sp, BorderLayout.CENTER);
        return root;
    }

    private void onRegistrarCliente() {
        requireLogin();
        try {
            String id = must(txtCliId.getText(), "Identificación");
            String nombre = must(txtCliNombre.getText(), "Nombre");
            String dir = nullToEmpty(txtCliDir.getText());
            String tel = nullToEmpty(txtCliTel.getText());
            String email = nullToEmpty(txtCliEmail.getText());

            sistema.registrarCliente(new Cliente(id, nombre, dir, tel, email));
            JOptionPane.showMessageDialog(this, "Cliente guardado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            refreshClientesTable();
            refreshClientesCombo();

            txtCliId.setText(""); txtCliNombre.setText(""); txtCliDir.setText("");
            txtCliTel.setText(""); txtCliEmail.setText("");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void refreshClientesTable() {
        modeloClientes.setRowCount(0);
        for (Cliente c : sistema.getClientes()) {
            modeloClientes.addRow(new Object[]{c.getId(), c.getNombre(), c.getDireccion(), c.getTelefono(), c.getEmail()});
        }
    }

    // ===== Productos =====
    private JComponent buildProductosPanel() {
        JPanel root = new JPanel(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        txtProdCodigo = new JTextField();
        txtProdNombre = new JTextField();
        txtProdDesc = new JTextField();
        txtProdPrecio = new JTextField();
        txtProdStock = new JTextField();
        form.add(new JLabel("Código:"));        form.add(txtProdCodigo);
        form.add(new JLabel("Nombre:"));        form.add(txtProdNombre);
        form.add(new JLabel("Descripción:"));   form.add(txtProdDesc);
        form.add(new JLabel("Precio (CRC):"));  form.add(txtProdPrecio);
        form.add(new JLabel("Stock inicial:")); form.add(txtProdStock);

        JButton btnGuardar = new JButton("Registrar producto");
        btnGuardar.addActionListener(e -> onRegistrarProducto());
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acciones.add(btnGuardar);

        JPanel norte = new JPanel(new BorderLayout(5, 5));
        norte.add(form, BorderLayout.CENTER);
        norte.add(acciones, BorderLayout.SOUTH);

        modeloProductos = new DefaultTableModel(new Object[]{"Código", "Nombre", "Descripción", "Precio", "Stock"}, 0);
        JTable tabla = new JTable(modeloProductos);
        JScrollPane sp = new JScrollPane(tabla);

        root.add(norte, BorderLayout.NORTH);
        root.add(sp, BorderLayout.CENTER);
        return root;
    }

    private void onRegistrarProducto() {
        requireLoginAdmin(); // solo ADMIN
        try {
            String codigo = must(txtProdCodigo.getText(), "Código");
            String nombre = must(txtProdNombre.getText(), "Nombre");
            String desc = nullToEmpty(txtProdDesc.getText());
            double precio = parsePositiveDouble(txtProdPrecio.getText(), "Precio");
            int stock = parseNonNegativeInt(txtProdStock.getText(), "Stock");

            sistema.registrarProducto(new Producto(codigo, nombre, desc, precio, stock));
            JOptionPane.showMessageDialog(this, "Producto guardado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            refreshProductosTable();
            refreshProductosCombo();

            txtProdCodigo.setText(""); txtProdNombre.setText(""); txtProdDesc.setText("");
            txtProdPrecio.setText(""); txtProdStock.setText("");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void refreshProductosTable() {
        modeloProductos.setRowCount(0);
        for (Producto p : sistema.getProductos()) {
            modeloProductos.addRow(new Object[]{p.getCodigo(), p.getNombre(), p.getDescripcion(), p.getPrecio(), p.getStock()});
        }
    }

    // ===== Facturación =====
    private JComponent buildFacturacionPanel() {
        JPanel root = new JPanel(new BorderLayout(10, 10));

        JPanel linea1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        cbCliente = new JComboBox<>();
        cbProducto = new JComboBox<>();
        spCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
        JButton btnAgregar = new JButton("Agregar ítem");
        btnAgregar.addActionListener(e -> onAgregarItem());
        linea1.add(new JLabel("Cliente:"));  linea1.add(cbCliente);
        linea1.add(Box.createHorizontalStrut(16));
        linea1.add(new JLabel("Producto:")); linea1.add(cbProducto);
        linea1.add(new JLabel("Cantidad:")); linea1.add(spCantidad);
        linea1.add(btnAgregar);

        modeloItems = new DefaultTableModel(new Object[]{"Código", "Producto", "Cant.", "Precio", "Subtotal"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(modeloItems);
        JScrollPane spTabla = new JScrollPane(tabla);

        JPanel pie = new JPanel(new BorderLayout());
        lblTotal = new JLabel("TOTAL: ₡0.00");
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 16f));
        JButton btnGenerar = new JButton("Generar factura");
        btnGenerar.addActionListener(e -> onGenerarFactura());
        pie.add(lblTotal, BorderLayout.WEST);
        pie.add(btnGenerar, BorderLayout.EAST);

        root.add(linea1, BorderLayout.NORTH);
        root.add(spTabla, BorderLayout.CENTER);
        root.add(pie, BorderLayout.SOUTH);
        return root;
    }

    private void onAgregarItem() {
        requireLogin();
        Producto p = (Producto) cbProducto.getSelectedItem();
        if (p == null) { showError("Seleccione un producto."); return; }
        int cantidad = (int) spCantidad.getValue();
        if (cantidad <= 0) { showError("La cantidad debe ser mayor que cero."); return; }

        double subtotal = p.getPrecio() * cantidad;
        modeloItems.addRow(new Object[]{p.getCodigo(), p.getNombre(), cantidad, p.getPrecio(), subtotal});
        totalActual += subtotal;
        lblTotal.setText(String.format("TOTAL: ₡%.2f", totalActual));
    }

    private void onGenerarFactura() {
        requireLogin();
        Cliente cliente = (Cliente) cbCliente.getSelectedItem();
        if (cliente == null) { showError("Seleccione un cliente."); return; }
        if (modeloItems.getRowCount() == 0) { showError("No hay ítems para facturar."); return; }

        String num = String.format("%03d", secuenciaFactura++);
        Factura factura = sistema.crearFactura(num, cliente);

        try {
            for (int i = 0; i < modeloItems.getRowCount(); i++) {
                String codigo = modeloItems.getValueAt(i, 0).toString();
                int cant = Integer.parseInt(modeloItems.getValueAt(i, 2).toString());
                Producto p = sistema.buscarProductoPorCodigo(codigo);
                factura.agregarItem(new ItemFactura(p, cant)); // valida y descuenta stock
            }
            File f = factura.guardarComoArchivo();
            JOptionPane.showMessageDialog(this,
                    "Factura " + num + " generada.\nArchivo: " + f.getAbsolutePath(),
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);

            modeloItems.setRowCount(0);
            totalActual = 0.0;
            lblTotal.setText("TOTAL: ₡0.00");

            refreshProductosTable();
            refreshProductosCombo();
            refreshInventario();
        } catch (IllegalStateException ise) {
            showError("No se pudo facturar: " + ise.getMessage());
        } catch (Exception ex) {
            showError("Error al guardar la factura: " + ex.getMessage());
        }
    }

    // ===== Inventario =====
    private JComponent buildInventarioPanel() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        taInventario = new JTextArea(15, 80);
        taInventario.setEditable(false);
        taInventario.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane sp = new JScrollPane(taInventario);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        top.add(new JLabel("Umbral crítico:"));
        spUmbral = new JSpinner(new SpinnerNumberModel(5, 0, 9999, 1));
        JButton btnAplicar = new JButton("Aplicar");
        btnAplicar.addActionListener(e -> onCambiarUmbral());
        JButton btnRefrescar = new JButton("Refrescar");
        btnRefrescar.addActionListener(e -> refreshInventario());
        top.add(spUmbral); top.add(btnAplicar); top.add(btnRefrescar);

        root.add(top, BorderLayout.NORTH);
        root.add(sp, BorderLayout.CENTER);
        return root;
    }

    private void onCambiarUmbral() {
        requireLoginAdmin();
        int umbral = (int) spUmbral.getValue();
        if (umbral < 0) { showError("El umbral no puede ser negativo."); return; }
        sistema.setStockCritico(umbral);
        refreshInventario();
        JOptionPane.showMessageDialog(this, "Umbral actualizado a " + umbral, "Listo", JOptionPane.INFORMATION_MESSAGE);
    }

    // ===== Sesión =====
    private void accionLogin() {
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        JTextField tfUser = new JTextField();
        JPasswordField pfPass = new JPasswordField();
        p.add(new JLabel("Usuario:"));    p.add(tfUser);
        p.add(new JLabel("Contraseña:")); p.add(pfPass);

        int op = JOptionPane.showConfirmDialog(this, p, "Iniciar sesión",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (op == JOptionPane.OK_OPTION) {
            try {
                Usuario u = sistema.login(tfUser.getText().trim(), new String(pfPass.getPassword()));
                usuarioActual = u;
                lblUsuario.setText("Usuario: " + u.getUsername() + " [" + u.getRol() + "]");
                JOptionPane.showMessageDialog(this, "Ingreso exitoso.", "Bienvenido", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                usuarioActual = null;
                lblUsuario.setText("Usuario: (no autenticado)");
                showError("Credenciales inválidas.");
            }
        }
        refreshAllUI();
    }

    private void accionLogout() {
        usuarioActual = null;
        lblUsuario.setText("Usuario: (no autenticado)");
        JOptionPane.showMessageDialog(this, "Sesión cerrada.", "Listo", JOptionPane.INFORMATION_MESSAGE);
        refreshAllUI();
    }

    private void requireLogin() {
        if (usuarioActual == null) throw new SecurityException("Debe iniciar sesión primero.");
    }

    private void requireLoginAdmin() {
        requireLogin();
        if (usuarioActual.getRol() != Usuario.Rol.ADMIN) {
            throw new SecurityException("Debe ser ADMIN para realizar esta acción.");
        }
    }

    // ===== Util =====
    private void refreshAllUI() {
        refreshClientesTable();
        refreshProductosTable();
        refreshClientesCombo();
        refreshProductosCombo();
        refreshInventario();
    }

    private void refreshClientesCombo() {
        if (cbCliente == null) return;
        DefaultComboBoxModel<Cliente> model = new DefaultComboBoxModel<>();
        for (Cliente c : sistema.getClientes()) model.addElement(c);
        cbCliente.setModel(model);
    }

    private void refreshProductosCombo() {
        if (cbProducto == null) return;
        DefaultComboBoxModel<Producto> model = new DefaultComboBoxModel<>();
        for (Producto p : sistema.getProductos()) model.addElement(p);
        cbProducto.setModel(model);
    }

    private void refreshInventario() {
        if (taInventario == null) return;
        taInventario.setText(sistema.getInventario());
        if (spUmbral != null) spUmbral.setValue(sistema.getStockCritico());
    }

    private String must(String s, String campo) {
        if (s == null || s.trim().isEmpty()) throw new IllegalArgumentException(campo + " es obligatorio.");
        return s.trim();
    }

    private String nullToEmpty(String s) { return (s == null) ? "" : s.trim(); }

    private double parsePositiveDouble(String s, String campo) {
        try {
            double d = Double.parseDouble(s.trim());
            if (d <= 0) throw new NumberFormatException();
            return d;
        } catch (Exception e) {
            throw new IllegalArgumentException(campo + " debe ser un número > 0.");
        }
    }

    private int parseNonNegativeInt(String s, String campo) {
        try {
            int v = Integer.parseInt(s.trim());
            if (v < 0) throw new NumberFormatException();
            return v;
        } catch (Exception e) {
            throw new IllegalArgumentException(campo + " debe ser un entero >= 0.");
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void seed() {
        // Datos de ejemplo
        sistema.registrarCliente(new Cliente("101", "Ana Pérez", "San José", "8888-8888", "ana@example.com"));
        sistema.registrarCliente(new Cliente("102", "Carlos Gómez", "Cartago", "8999-9999", "carlos@example.com"));
        sistema.registrarProducto(new Producto("P001", "Arroz 1kg", "Arroz nacional", 1200.0, 10));
        sistema.registrarProducto(new Producto("P002", "Frijoles 1kg", "Frijol negro", 1500.0, 3));
        sistema.registrarProducto(new Producto("P003", "Azúcar 1kg", "Azúcar cruda", 900.0, 20));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            setSystemLookAndFeel();
            new MainUI().setVisible(true);
        });
    }

    private static void setSystemLookAndFeel() {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
    }
}
