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
import java.awt.print.PrinterException;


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
    private JTable tablaClientes;

    // Productos
    private JTextField txtProdCodigo, txtProdNombre, txtProdDesc, txtProdPrecio, txtProdStock;
    private DefaultTableModel modeloProductos;
    private JTable tablaProductos;

    // Usuarios
    private JTextField txtUserUsername, txtUserPassword;
    private JComboBox<Usuario.Rol> cbUserRol;
    private DefaultTableModel modeloUsuarios;
    private JTable tablaUsuarios;

    // Facturación
    private JComboBox<Cliente> cbCliente;
    private JComboBox<Producto> cbProducto;
    private JSpinner spCantidad;
    private DefaultTableModel modeloItems;
    private JTable tablaItems;
    private JLabel lblTotal;
    private double totalActual = 0.0;

    // Inventario
    private JTextArea taInventario;
    private JSpinner spUmbral;
    private JTextField txtInvCodigo, txtInvNuevoStock;

    // Facturas (ver generadas)
    private DefaultTableModel modeloFacturas;
    private JTable tablaFacturas;

    public MainUI() {
        super("Fidecompro - Facturación");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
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

    // Título a la izquierda
    JLabel titulo = new JLabel("FIDECOMPRO - Sistema de Facturación");
    titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));
    p.add(titulo, BorderLayout.WEST);

    // Panel derecha: etiqueta de usuario + botones de sesión
    JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

    lblUsuario = new JLabel("Usuario: (no autenticado)");
    JButton btnCambiar = new JButton("Cambiar usuario");
    btnCambiar.setToolTipText("Iniciar sesión con otro usuario");
    btnCambiar.addActionListener(e -> accionLogin());

    JButton btnCerrar = new JButton("Cerrar sesión");
    btnCerrar.setToolTipText("Cerrar sesión actual");
    btnCerrar.addActionListener(e -> accionLogout());

    derecha.add(lblUsuario);
    derecha.add(btnCambiar);
    derecha.add(btnCerrar);

    p.add(derecha, BorderLayout.EAST);
    p.setBorder(new EmptyBorder(0, 0, 8, 0));
    return p;
    }


    private JComponent buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Usuarios", buildUsuariosPanel());
        tabs.addTab("Clientes", buildClientesPanel());
        tabs.addTab("Productos", buildProductosPanel());
        tabs.addTab("Facturación", buildFacturacionPanel());
        tabs.addTab("Inventario", buildInventarioPanel());
        tabs.addTab("Facturas", buildVerFacturasPanel());
        return tabs;
    }

    // ===== Usuarios =====
    private JComponent buildUsuariosPanel() {
        JPanel root = new JPanel(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        txtUserUsername = new JTextField();
        txtUserPassword = new JTextField();
        cbUserRol = new JComboBox<>(Usuario.Rol.values());
        form.add(new JLabel("Usuario:"));     form.add(txtUserUsername);
        form.add(new JLabel("Contraseña:"));  form.add(txtUserPassword);
        form.add(new JLabel("Rol:"));         form.add(cbUserRol);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAgregar = new JButton("Agregar usuario");
        btnAgregar.addActionListener(e -> onAgregarUsuario());
        JButton btnActualizar = new JButton("Actualizar usuario");
        btnActualizar.addActionListener(e -> onActualizarUsuario());
        acciones.add(btnAgregar);
        acciones.add(btnActualizar);

        JPanel norte = new JPanel(new BorderLayout(5,5));
        norte.add(form, BorderLayout.CENTER);
        norte.add(acciones, BorderLayout.SOUTH);

        modeloUsuarios = new DefaultTableModel(new Object[]{"Usuario", "Rol"}, 0);
        tablaUsuarios = new JTable(modeloUsuarios);
        tablaUsuarios.getSelectionModel().addListSelectionListener(e -> {
            int i = tablaUsuarios.getSelectedRow();
            if (i >= 0) {
                txtUserUsername.setText(modeloUsuarios.getValueAt(i,0).toString());
                Usuario u = sistema.buscarUsuarioPorUsername(txtUserUsername.getText());
                if (u != null) {
                    txtUserPassword.setText(u.getPassword());
                    cbUserRol.setSelectedItem(u.getRol());
                }
            }
        });

        root.add(norte, BorderLayout.NORTH);
        root.add(new JScrollPane(tablaUsuarios), BorderLayout.CENTER);
        return root;
    }

    private void onAgregarUsuario() {
        requireLoginAdmin();
        try {
            String u = must(txtUserUsername.getText(), "Usuario");
            String p = must(txtUserPassword.getText(), "Contraseña");
            Usuario.Rol rol = (Usuario.Rol) cbUserRol.getSelectedItem();
            sistema.agregarUsuario(new Usuario(u, p, rol));
            JOptionPane.showMessageDialog(this, "Usuario agregado.", "OK", JOptionPane.INFORMATION_MESSAGE);
            refreshUsuariosTable();
            txtUserUsername.setText(""); txtUserPassword.setText(""); cbUserRol.setSelectedIndex(0);
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void onActualizarUsuario() {
        requireLoginAdmin();
        try {
            String u = must(txtUserUsername.getText(), "Usuario");
            String p = must(txtUserPassword.getText(), "Contraseña");
            Usuario.Rol rol = (Usuario.Rol) cbUserRol.getSelectedItem();
            sistema.actualizarUsuario(u, p, rol);
            JOptionPane.showMessageDialog(this, "Usuario actualizado.", "OK", JOptionPane.INFORMATION_MESSAGE);
            refreshUsuariosTable();
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void refreshUsuariosTable() {
        modeloUsuarios.setRowCount(0);
        for (Usuario u : sistema.getUsuarios()) {
            modeloUsuarios.addRow(new Object[]{u.getUsername(), u.getRol()});
        }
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

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnGuardar = new JButton("Registrar cliente");
        btnGuardar.addActionListener(e -> onRegistrarCliente());
        JButton btnAct = new JButton("Actualizar cliente");
        btnAct.addActionListener(e -> onActualizarCliente());
        acciones.add(btnGuardar);
        acciones.add(btnAct);

        JPanel norte = new JPanel(new BorderLayout(5, 5));
        norte.add(form, BorderLayout.CENTER);
        norte.add(acciones, BorderLayout.SOUTH);

        modeloClientes = new DefaultTableModel(new Object[]{"ID", "Nombre", "Dirección", "Teléfono", "Email"}, 0);
        tablaClientes = new JTable(modeloClientes);
        tablaClientes.getSelectionModel().addListSelectionListener(e -> {
            int i = tablaClientes.getSelectedRow();
            if (i >= 0) {
                txtCliId.setText(modeloClientes.getValueAt(i,0).toString());
                txtCliNombre.setText(modeloClientes.getValueAt(i,1).toString());
                txtCliDir.setText(modeloClientes.getValueAt(i,2).toString());
                txtCliTel.setText(modeloClientes.getValueAt(i,3).toString());
                txtCliEmail.setText(modeloClientes.getValueAt(i,4).toString());
            }
        });

        root.add(norte, BorderLayout.NORTH);
        root.add(new JScrollPane(tablaClientes), BorderLayout.CENTER);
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
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void onActualizarCliente() {
        requireLogin();
        try {
            String id = must(txtCliId.getText(), "Identificación");
            Cliente c = new Cliente(id,
                    must(txtCliNombre.getText(), "Nombre"),
                    nullToEmpty(txtCliDir.getText()),
                    nullToEmpty(txtCliTel.getText()),
                    nullToEmpty(txtCliEmail.getText()));
            sistema.actualizarCliente(c);
            JOptionPane.showMessageDialog(this, "Cliente actualizado.", "OK", JOptionPane.INFORMATION_MESSAGE);
            refreshClientesTable();
            refreshClientesCombo();
        } catch (Exception ex) { showError(ex.getMessage()); }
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
        form.add(new JLabel("Stock:"));         form.add(txtProdStock);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnGuardar = new JButton("Registrar producto");
        btnGuardar.addActionListener(e -> onRegistrarProducto());
        JButton btnAct = new JButton("Actualizar producto");
        btnAct.addActionListener(e -> onActualizarProducto());
        acciones.add(btnGuardar);
        acciones.add(btnAct);

        JPanel norte = new JPanel(new BorderLayout(5, 5));
        norte.add(form, BorderLayout.CENTER);
        norte.add(acciones, BorderLayout.SOUTH);

        modeloProductos = new DefaultTableModel(new Object[]{"Código", "Nombre", "Descripción", "Precio", "Stock"}, 0);
        tablaProductos = new JTable(modeloProductos);
        tablaProductos.getSelectionModel().addListSelectionListener(e -> {
            int i = tablaProductos.getSelectedRow();
            if (i >= 0) {
                txtProdCodigo.setText(modeloProductos.getValueAt(i,0).toString());
                txtProdNombre.setText(modeloProductos.getValueAt(i,1).toString());
                txtProdDesc.setText(modeloProductos.getValueAt(i,2).toString());
                txtProdPrecio.setText(modeloProductos.getValueAt(i,3).toString());
                txtProdStock.setText(modeloProductos.getValueAt(i,4).toString());
            }
        });

        root.add(norte, BorderLayout.NORTH);
        root.add(new JScrollPane(tablaProductos), BorderLayout.CENTER);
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
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void onActualizarProducto() {
        requireLoginAdmin();
        try {
            String codigo = must(txtProdCodigo.getText(), "Código");
            Producto p = new Producto(codigo,
                    must(txtProdNombre.getText(), "Nombre"),
                    nullToEmpty(txtProdDesc.getText()),
                    parsePositiveDouble(txtProdPrecio.getText(), "Precio"),
                    parseNonNegativeInt(txtProdStock.getText(), "Stock"));
            sistema.actualizarProducto(p);
            JOptionPane.showMessageDialog(this, "Producto actualizado.", "OK", JOptionPane.INFORMATION_MESSAGE);
            refreshProductosTable();
            refreshProductosCombo();
        } catch (Exception ex) { showError(ex.getMessage()); }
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
        tablaItems = new JTable(modeloItems);

        JPanel pie = new JPanel(new BorderLayout());
        lblTotal = new JLabel("TOTAL: ₡0.00");
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 16f));
        JButton btnGenerar = new JButton("Generar factura");
        btnGenerar.addActionListener(e -> onGenerarFactura());
        pie.add(lblTotal, BorderLayout.WEST);
        pie.add(btnGenerar, BorderLayout.EAST);

        root.add(linea1, BorderLayout.NORTH);
        root.add(new JScrollPane(tablaItems), BorderLayout.CENTER);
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
        // Cargar ítems a la factura (valida y descuenta stock)
        for (int i = 0; i < modeloItems.getRowCount(); i++) {
            String codigo = modeloItems.getValueAt(i, 0).toString();
            int cant = Integer.parseInt(modeloItems.getValueAt(i, 2).toString());
            Producto p = sistema.buscarProductoPorCodigo(codigo);
            factura.agregarItem(new ItemFactura(p, cant));
        }

        // Guardar archivo físico (como ya lo hacías)
        File f = factura.guardarComoArchivo();
        JOptionPane.showMessageDialog(this,
                "Factura " + num + " generada.\nArchivo: " + f.getAbsolutePath(),
                "Éxito", JOptionPane.INFORMATION_MESSAGE);

        // NUEVO: mostrar la factura en pantalla (con opción de imprimir)
        mostrarFacturaEnPantalla(factura);

        // Limpiar UI y refrescar
        modeloItems.setRowCount(0);
        totalActual = 0.0;
        lblTotal.setText("TOTAL: ₡0.00");

        refreshProductosTable();
        refreshProductosCombo();
        refreshInventario();
        refreshFacturasTable();
    } catch (IllegalStateException ise) {
        showError("No se pudo facturar: " + ise.getMessage());
    } catch (Exception ex) {
        showError("Error al guardar la factura: " + ex.getMessage());
    }
    }

    /** Muestra un diálogo con el detalle de la factura y botón para imprimir. */
    private void mostrarFacturaEnPantalla(Factura factura) {
    JDialog dlg = new JDialog(this, "Factura " + factura.getNumeroFactura(), true);
    dlg.setLayout(new BorderLayout(8,8));

    JTextArea area = new JTextArea(factura.generarTextoFactura(), 24, 80);
    area.setEditable(false);
    area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

    JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
    JButton btnImprimir = new JButton("Imprimir");
    JButton btnCerrar = new JButton("Cerrar");

    btnImprimir.addActionListener(e -> {
        try {
            boolean ok = area.print(); // usa el diálogo de impresión del SO
            if (!ok) {
                JOptionPane.showMessageDialog(dlg, "Impresión cancelada.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (PrinterException ex) {
            showError("No se pudo imprimir: " + ex.getMessage());
        }
    });
    btnCerrar.addActionListener(e -> dlg.dispose());

    acciones.add(btnImprimir);
    acciones.add(btnCerrar);

    dlg.add(new JScrollPane(area), BorderLayout.CENTER);
    dlg.add(acciones, BorderLayout.SOUTH);
    dlg.pack();
    dlg.setLocationRelativeTo(this);
    dlg.setVisible(true);
    }


    // ===== Inventario (consulta/ajuste) =====
    private JComponent buildInventarioPanel() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        taInventario = new JTextArea(15, 80);
        taInventario.setEditable(false);
        taInventario.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        top.add(new JLabel("Umbral crítico:"));
        spUmbral = new JSpinner(new SpinnerNumberModel(5, 0, 9999, 1));
        JButton btnAplicar = new JButton("Aplicar");
        btnAplicar.addActionListener(e -> onCambiarUmbral());
        JButton btnRefrescar = new JButton("Refrescar");
        btnRefrescar.addActionListener(e -> refreshInventario());

        // Ajuste directo de stock
        top.add(new JLabel(" | Código:"));
        txtInvCodigo = new JTextField(8);
        top.add(txtInvCodigo);
        top.add(new JLabel("Nuevo stock:"));
        txtInvNuevoStock = new JTextField(6);
        top.add(txtInvNuevoStock);
        JButton btnAjustar = new JButton("Ajustar stock");
        btnAjustar.addActionListener(e -> onAjustarStock());
        top.add(btnAjustar);

        top.add(spUmbral); top.add(btnAplicar); top.add(btnRefrescar);

        root.add(top, BorderLayout.NORTH);
        root.add(new JScrollPane(taInventario), BorderLayout.CENTER);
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

    private void onAjustarStock() {
        requireLoginAdmin();
        try {
            String codigo = must(txtInvCodigo.getText(), "Código");
            int nuevoStock = parseNonNegativeInt(txtInvNuevoStock.getText(), "Nuevo stock");
            sistema.actualizarStock(codigo, nuevoStock);
            JOptionPane.showMessageDialog(this, "Stock actualizado.", "OK", JOptionPane.INFORMATION_MESSAGE);
            refreshProductosTable();
            refreshProductosCombo();
            refreshInventario();
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    // ===== Ver Facturas =====
    private JComponent buildVerFacturasPanel() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        modeloFacturas = new DefaultTableModel(new Object[]{"Número", "Cliente", "Fecha", "Total"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaFacturas = new JTable(modeloFacturas);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnVer = new JButton("Ver detalle");
        btnVer.addActionListener(e -> onVerDetalleFactura());
        JButton btnGuardar = new JButton("Guardar como archivo");
        btnGuardar.addActionListener(e -> onGuardarFacturaArchivo());
        acciones.add(btnVer);
        acciones.add(btnGuardar);

        root.add(new JScrollPane(tablaFacturas), BorderLayout.CENTER);
        root.add(acciones, BorderLayout.SOUTH);
        return root;
    }

    private void refreshFacturasTable() {
        modeloFacturas.setRowCount(0);
        for (Factura f : sistema.getFacturas()) {
            modeloFacturas.addRow(new Object[]{
                    f.getNumeroFactura(),
                    f.getCliente().getNombre(),
                    f.getFecha(),
                    f.getTotal()
            });
        }
    }

    private Factura getFacturaSeleccionada() {
        int i = tablaFacturas.getSelectedRow();
        if (i < 0) return null;
        String numero = modeloFacturas.getValueAt(i, 0).toString();
        for (Factura f : sistema.getFacturas()) {
            if (f.getNumeroFactura().equals(numero)) return f;
        }
        return null;
    }

    private void onVerDetalleFactura() {
        requireLogin();
        Factura f = getFacturaSeleccionada();
        if (f == null) { showError("Seleccione una factura."); return; }
        JTextArea area = new JTextArea(f.generarTextoFactura(), 20, 70);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Factura " + f.getNumeroFactura(), JOptionPane.INFORMATION_MESSAGE);
    }

    private void onGuardarFacturaArchivo() {
        requireLogin();
        Factura f = getFacturaSeleccionada();
        if (f == null) { showError("Seleccione una factura."); return; }
        try {
            File archivo = f.guardarComoArchivo();
            JOptionPane.showMessageDialog(this, "Factura guardada en: " + archivo.getAbsolutePath(), "OK", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showError("No fue posible guardar el archivo: " + ex.getMessage());
        }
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
        refreshUsuariosTable();
        refreshClientesTable();
        refreshProductosTable();
        refreshClientesCombo();
        refreshProductosCombo();
        refreshInventario();
        refreshFacturasTable();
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
        // Usuarios demo (además del admin por defecto)
        sistema.agregarUsuario(new Usuario("vendedor1", "1234", Usuario.Rol.VENDEDOR));

        // Clientes
        sistema.registrarCliente(new Cliente("101", "Ana Pérez", "San José", "8888-8888", "ana@example.com"));
        sistema.registrarCliente(new Cliente("102", "Carlos Gómez", "Cartago", "8999-9999", "carlos@example.com"));

        // Productos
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

