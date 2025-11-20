/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package conexion;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class GestionarVentas extends javax.swing.JFrame {

    private DefaultTableModel modeloTabla;
    private Connection conn;
    
    public GestionarVentas() {
        setTitle("Gestión de Ventas");
        initComponents();
        
        txtDescuentos.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { calcularTotales(); }

            @Override
            public void removeUpdate(DocumentEvent e) { calcularTotales(); }

            @Override
            public void changedUpdate(DocumentEvent e) { calcularTotales(); }
        });

        
        // Conexión
        try {
            conn = Conexion.conectar();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error conectando BD: " + ex.getMessage());
            conn = null;
        }

        // Inicializar modelo de tabla: columnas
        modeloTabla = new DefaultTableModel(new Object[]{
                "ID", "Producto", "Cantidad", "Precio U.", "IVA %", "Subtotal", "Monto IVA", "Total Fila"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // sólo permitimos editar la cantidad directamente si quieres; por ahora bloqueado
                return false;
            }
        };
        jTableProductoVender.setModel(modeloTabla);
        jTableProductoVender.setFillsViewportHeight(true);

        // Fecha actual
        txtFechaVenta.setText(LocalDate.now().toString());
        txtFechaVenta.setEditable(false);

        // Configurar combo de método de pago
        jComboBoxMetodoPago.removeAllItems();
        jComboBoxMetodoPago.addItem("Efectivo");
        jComboBoxMetodoPago.addItem("Tarjeta");
        jComboBoxMetodoPago.addItem("Transferencia");
        jComboBoxMetodoPago.addItem("Crédito");
        

        // Bloquear edición en campos que no deben editarse
        bloquearCamposLectura();
        
        // Otro Metodo
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.add(this.getContentPane(), BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(panel);
        setContentPane(scroll);

        // recalcular totales cuando cambie la tabla (usamos calculo tras cada operación)
        actualizarEstadoBotonesSegunTabla();
    }
    
    private void bloquearCamposLectura() {
        txtNombreRazonSocial.setEditable(false);
        txtCedulaRUC.setEditable(true); // para buscar
        txtDireccion.setEditable(false);
        txtTelefono.setEditable(false);
        txtSubtotal0.setEditable(false);
        txtSubtotal12.setEditable(false);
        txtSubtotal15.setEditable(false);
        txtIVA.setEditable(false);
        txtTotal.setEditable(false);
    }
    
    private void clienteDadosHelper(JPanel clienteDatos) {
        clienteDatos.setLayout(new GridLayout(2, 4, 6, 6));
        clienteDatos.add(jDireccion);
        clienteDatos.add(txtDireccion);
        clienteDatos.add(jTelefono);
        clienteDatos.add(txtTelefono);
        clienteDatos.add(jFechaVenta);
        clienteDatos.add(txtFechaVenta);
    }
    
    // -------------------- LÓGICA -----------------------
    private void buscarClientePorCedulaRUC() {
        String ident = txtBuscadorCedulaRUC.getText().trim();
        if (ident.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese cédula o RUC para buscar");
            return;
        }
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Conexión BD no disponible");
            return;
        }

        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT nombre, tipo_identificacion, identificacion, direccion, telefono FROM clientes WHERE identificacion = ?")) {
            ps.setString(1, ident);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    txtNombreRazonSocial.setText(rs.getString("nombre"));
                    txtCedulaRUC.setText(rs.getString("identificacion"));
                    txtDireccion.setText(rs.getString("direccion"));
                    txtTelefono.setText(rs.getString("telefono"));
                    txtFechaVenta.setText(LocalDate.now().toString());
                } else {
                    int op = JOptionPane.showConfirmDialog(this, "Cliente no encontrado. ¿Desea crear uno nuevo?", "Cliente",
                            JOptionPane.YES_NO_OPTION);
                    if (op == JOptionPane.YES_OPTION) {
                        abrirDialogAgregarCliente();
                    }
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error buscando cliente: " + ex.getMessage());
        }
    }
    
     // JDialog para agregar cliente (embebido)
    private void abrirDialogAgregarCliente() {
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Conexión a BD no disponible");
            return;
        }

        JDialog dialog = new JDialog(this, "Nuevo Cliente", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(420, 280);
        dialog.setLocationRelativeTo(this);

        JPanel p = new JPanel(new GridLayout(8, 8, 8, 8));
        JTextField txtNombre = new JTextField();
        JTextField txtTipoId = new JTextField();
        JTextField txtIdent = new JTextField();
        JTextField txtDir = new JTextField();
        JTextField txtTel = new JTextField();
        JTextField txtCor = new JTextField();
        JButton btnGuardar = new JButton("Guardar");

        p.add(new JLabel("Nombre:"));
        p.add(txtNombre);
        p.add(new JLabel("Tipo ID (CEDULA/RUC):"));
        p.add(txtTipoId);
        p.add(new JLabel("Identificación:"));
        p.add(txtIdent);
        p.add(new JLabel("Dirección:"));
        p.add(txtDir);
        p.add(new JLabel("Teléfono:"));
        p.add(txtTel);
        p.add(new JLabel("Correo:"));
        p.add(txtCor);
        p.add(new JLabel());
        p.add(btnGuardar);

        btnGuardar.addActionListener(e -> {
            String nombre = txtNombre.getText().trim();
            String tipo = txtTipoId.getText().trim().toUpperCase();
            String ident = txtIdent.getText().trim();

            if (nombre.isEmpty() || tipo.isEmpty() || ident.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Complete los campos obligatorios (Nombre, Tipo ID, Identificación)");
                return;
            }
            if (!(tipo.equals("CEDULA") || tipo.equals("RUC"))) {
                JOptionPane.showMessageDialog(dialog, "Tipo ID debe ser CEDULA o RUC");
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO clientes (nombre, tipo_identificacion, identificacion, direccion, telefono, correo) VALUES (?,?,?,?,?,?)")) {
                ps.setString(1, nombre);
                ps.setString(2, tipo);
                ps.setString(3, ident);
                ps.setString(4, txtDir.getText().trim());
                ps.setString(5, txtTel.getText().trim());
                ps.setString(6, txtCor.getText().trim());
                ps.executeUpdate();

                JOptionPane.showMessageDialog(dialog, "Cliente registrado exitosamente");
                dialog.dispose();

                // autocompletar en el formulario principal con el nuevo cliente
                txtBuscadorCedulaRUC.setText(ident);
                buscarClientePorCedulaRUC();

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Error al crear cliente: " + ex.getMessage());
            }
        });

        dialog.add(p);
        dialog.setVisible(true);
    }
    
    // JDialog para buscar y seleccionar producto (embebido)
    private void abrirDialogAgregarProducto() {
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Conexión a BD no disponible");
            return;
        }

        JDialog dialog = new JDialog(this, "Seleccionar producto", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(800, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout());
        JTextField txtBuscarProducto = new JTextField();
        txtBuscarProducto.setColumns(25);
        JButton btnBuscar = new JButton("Buscar");
        JPanel top = new JPanel();
        top.add(new JLabel("Buscar por nombre:"));
        top.add(txtBuscarProducto);
        top.add(btnBuscar);

        DefaultTableModel mProd = new DefaultTableModel(new Object[]{"ID", "Nombre", "Precio", "IVA", "Stock"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable tblProd = new JTable(mProd);
        JScrollPane sc = new JScrollPane(tblProd);

        JPanel bottom = new JPanel();
        JTextField txtCantidad = new JTextField(6);
        JButton btnAgregar = new JButton("Agregar");
        bottom.add(new JLabel("Cantidad:"));
        bottom.add(txtCantidad);
        bottom.add(btnAgregar);

        panel.add(top, BorderLayout.NORTH);
        panel.add(sc, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        // Función para cargar productos (todos o por búsqueda)
        Runnable cargarTodos = () -> {
            mProd.setRowCount(0);
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT id, nombre, precio, iva, stock FROM productos WHERE estado = 'ACTIVO' ORDER BY nombre")) {
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        mProd.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getString("precio"),
                            rs.getObject("iva") == null ? "0" : rs.getString("iva"),
                            rs.getInt("stock")
                        });
                    }
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Error cargando productos: " + ex.getMessage());
            }
        };

        cargarTodos.run();

        btnBuscar.addActionListener(e -> {
            String q = txtBuscarProducto.getText().trim();
            mProd.setRowCount(0);
            if (q.isEmpty()) {
                cargarTodos.run();
                return;
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT id, nombre, precio, iva, stock FROM productos WHERE estado = 'ACTIVO' AND nombre ILIKE ? ORDER BY nombre")) {
                ps.setString(1, "%" + q + "%");
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        mProd.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getString("precio"),
                            rs.getObject("iva") == null ? "0" : rs.getString("iva"),
                            rs.getInt("stock")
                        });
                    }
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Error buscando productos: " + ex.getMessage());
            }
        });

        btnAgregar.addActionListener(e -> {
            int fila = tblProd.getSelectedRow();
            if (fila < 0) {
                JOptionPane.showMessageDialog(dialog, "Seleccione un producto");
                return;
            }
            String sCant = txtCantidad.getText().trim();
            if (sCant.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Ingrese cantidad");
                return;
            }
            int cantidad;
            try { cantidad = Integer.parseInt(sCant); if (cantidad <= 0) throw new Exception(); }
            catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Cantidad inválida"); return; }

            int idProd = Integer.parseInt(mProd.getValueAt(fila, 0).toString());
            String nombre = mProd.getValueAt(fila, 1).toString();
            double precio = Double.parseDouble(mProd.getValueAt(fila, 2).toString());
            double ivaPct = Double.parseDouble(mProd.getValueAt(fila, 3).toString());
            int stock = Integer.parseInt(mProd.getValueAt(fila, 4).toString());

            if (cantidad > stock) {
                JOptionPane.showMessageDialog(dialog, "Cantidad mayor al stock disponible: " + stock);
                return;
            }

            // calcular
            double subtotal = precio * cantidad;
            double montoIva = subtotal * (ivaPct / 100.0);
            double totalFila = subtotal + montoIva;

            // agregar a la tabla principal
            modeloTabla.addRow(new Object[]{
                idProd,
                nombre,
                cantidad,
                precio,
                ivaPct,
                subtotal,
                montoIva,
                totalFila
            });

            calcularTotales();
            actualizarEstadoBotonesSegunTabla();

            dialog.dispose();
        });

        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void calcularTotales() {
        double subtotal0 = 0.0;
        double subtotal12 = 0.0;
        double subtotal15 = 0.0;
        double ivaTotal = 0.0;
        double descuentoPct = 0.0;

        // obtener descuento ingresado
        try {
            if (!txtDescuentos.getText().trim().isEmpty()) {
                descuentoPct = Double.parseDouble(txtDescuentos.getText().trim());
                if (descuentoPct < 0 || descuentoPct > 10) {
                    // validación: descuento entre 0% y 10% (ajustable)
                    JOptionPane.showMessageDialog(this, "Descuento permitido entre 0% y 10%");
                    txtDescuentos.setText("");
                    descuentoPct = 0.0;
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Descuento inválido");
            txtDescuentos.setText("");
            descuentoPct = 0.0;
        }

        for (int i = 0; i < modeloTabla.getRowCount(); i++) {
            try {
                double subtotal = Double.parseDouble(modeloTabla.getValueAt(i, 5).toString());
                double ivaMonto = Double.parseDouble(modeloTabla.getValueAt(i, 6).toString());
                double ivaPct = Double.parseDouble(modeloTabla.getValueAt(i, 4).toString());
                if (ivaPct == 0.0) subtotal0 += subtotal;
                else if (ivaPct == 12.0) subtotal12 += subtotal;
                else if (ivaPct == 15.0) subtotal15 += subtotal;
                ivaTotal += ivaMonto;
            } catch (Exception ex) {
                // ignorar fila mal formada
            }
        }

        double totalSinDescuento = subtotal0 + subtotal12 + subtotal15 + ivaTotal;
        double descuentoMonto = totalSinDescuento * (descuentoPct / 100.0);
        double totalFinal = totalSinDescuento - descuentoMonto;

        txtSubtotal0.setText(String.format("%.2f", subtotal0));
        txtSubtotal12.setText(String.format("%.2f", subtotal12));
        txtSubtotal15.setText(String.format("%.2f", subtotal15));
        txtIVA.setText(String.format("%.2f", ivaTotal));
        txtTotal.setText(String.format("%.2f", totalFinal));
    }
    
    private void actualizarEstadoBotonesSegunTabla() {
        boolean tieneFilas = modeloTabla.getRowCount() > 0;
        btnEliminarProducto.setEnabled(tieneFilas);
        btnGuardarVenta.setEnabled(tieneFilas && txtNombreRazonSocial.getText().trim().length() > 0);
    }

    private void quitarProducto() {
        int fila = jTableProductoVender.getSelectedRow();
        if (fila >= 0) {
            modeloTabla.removeRow(fila);
            calcularTotales();
            actualizarEstadoBotonesSegunTabla();
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione una fila para eliminar");
        }
    }
    
    private void registrarVenta() {
        if (modeloTabla.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Agregue productos antes de registrar la venta");
            return;
        }
        if (txtCedulaRUC.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente");
            return;
        }
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Conexión BD no disponible");
            return;
        }

        // confirmar
        int conf = JOptionPane.showConfirmDialog(this, "¿Desea registrar esta venta?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (conf != JOptionPane.YES_OPTION) return;

        // leer totales
        double subtotal0 = parseDoubleOrZero(txtSubtotal0.getText());
        double subtotal12 = parseDoubleOrZero(txtSubtotal12.getText());
        double subtotal15 = parseDoubleOrZero(txtSubtotal15.getText());
        double ivaTotal = parseDoubleOrZero(txtIVA.getText());
        double descuento = 0.0;
        try { if (!txtDescuentos.getText().trim().isEmpty()) descuento = Double.parseDouble(txtDescuentos.getText().trim()); } catch (Exception e) { descuento = 0.0; }
        double total = parseDoubleOrZero(txtTotal.getText());

        String metodoPago = jComboBoxMetodoPago.getSelectedItem().toString();

        try {
            conn.setAutoCommit(false);

            // insertar venta y obtener id
            int idVenta = guardarVenta(subtotal0, subtotal12, subtotal15, ivaTotal, descuento, total, metodoPago);

            // insertar detalle y actualizar stock
            guardarDetalleVenta(idVenta);

            conn.commit();
            JOptionPane.showMessageDialog(this, "Venta registrada correctamente.\nPuede generar el PDF desde Reportes (TODO).");

            // limpiar
            modeloTabla.setRowCount(0);
            calcularTotales();
            actualizarEstadoBotonesSegunTabla();

        } catch (Exception ex) {
            try { if (conn != null) conn.rollback(); } catch (SQLException se) {}
            JOptionPane.showMessageDialog(this, "ERROR al registrar venta: " + ex.getMessage());
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException se) {}
        }
    }
    
    private int guardarVenta(double subtotal0, double subtotal12, double subtotal15, double ivaTotal, double descuento, double total, String metodoPago) throws Exception {
        String sql = "INSERT INTO ventas (id_cliente, fecha, metodo_pago, subtotal_0, subtotal_12, subtotal_15, iva_total, descuento, total) "
                   + "VALUES (?, CURRENT_TIMESTAMP, ?, ?, ?, ?, ?, ?, ?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // obtener id_cliente desde txtCedulaRUC
            int idCliente = obtenerIdClientePorIdentificacion(txtCedulaRUC.getText().trim());
            if (idCliente <= 0) throw new Exception("Cliente no válido");

            ps.setInt(1, idCliente);
            ps.setString(2, metodoPago);
            ps.setDouble(3, subtotal0);
            ps.setDouble(4, subtotal12);
            ps.setDouble(5, subtotal15);
            ps.setDouble(6, ivaTotal);
            ps.setDouble(7, descuento);
            ps.setDouble(8, total);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                } else {
                    throw new Exception("No se pudo obtener ID de venta");
                }
            }
        }
    }
    
    private void guardarDetalleVenta(int idVenta) throws Exception {
        String sqlDetalle = 
            "INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario, iva_porcentaje, monto_iva, subtotal_con_iva) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sqlDetalle)) {

            for (int i = 0; i < modeloTabla.getRowCount(); i++) {

                int idProducto = Integer.parseInt(modeloTabla.getValueAt(i, 0).toString());
                int cantidad = Integer.parseInt(modeloTabla.getValueAt(i, 2).toString());
                double precio = Double.parseDouble(modeloTabla.getValueAt(i, 3).toString());
                double ivaPct = Double.parseDouble(modeloTabla.getValueAt(i, 4).toString());

                // NUEVO → valores que vienen de tu tabla visual
                double montoIva = Double.parseDouble(modeloTabla.getValueAt(i, 6).toString());
                double subtotalConIva = Double.parseDouble(modeloTabla.getValueAt(i, 7).toString());

                // verificar stock antes de insertar
                if (!actualizarStock(idProducto, cantidad)) {
                    throw new Exception("Stock insuficiente para producto ID: " + idProducto);
                }

                ps.setInt(1, idVenta);
                ps.setInt(2, idProducto);
                ps.setInt(3, cantidad);
                ps.setDouble(4, precio);
                ps.setDouble(5, ivaPct);

                // NUEVOS DATOS QUE FALTABAN
                ps.setDouble(6, montoIva);
                ps.setDouble(7, subtotalConIva);

                ps.executeUpdate();
            }
        }
    }

    
    private boolean actualizarStock(int idProducto, int cantidadNueva) throws SQLException {
        // verifica stock actual; si hay suficiente, resta; si no, error
        String sql = "SELECT stock, stock_maximo FROM productos WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                int stockActual = rs.getInt("stock");
                int stockMax = rs.getInt("stock_maximo");

                if (cantidadNueva > stockActual) {
                    JOptionPane.showMessageDialog(this, "Stock insuficiente para el producto ID: " + idProducto);
                    return false;
                }
                int nuevoStock = stockActual - cantidadNueva;
                String sqlUp = "UPDATE productos SET stock = ? WHERE id = ?";
                try (PreparedStatement psUp = conn.prepareStatement(sqlUp)) {
                    psUp.setInt(1, nuevoStock);
                    psUp.setInt(2, idProducto);
                    psUp.executeUpdate();
                }
                return true;
            }
        }
    }
    
    private int obtenerIdClientePorIdentificacion(String identificacion) throws SQLException {
        String sql = "SELECT id FROM clientes WHERE identificacion = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, identificacion);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
                return -1;
            }
        }
    }
    
    private double parseDoubleOrZero(String s) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return 0.0; }
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jMetodoPago = new javax.swing.JLabel();
        jComboBoxMetodoPago = new javax.swing.JComboBox<>();
        txtTelefono = new javax.swing.JTextField();
        jSubtotal15 = new javax.swing.JLabel();
        btnAgregarProducto = new javax.swing.JButton();
        txtSubtotal12 = new javax.swing.JTextField();
        jIVA = new javax.swing.JLabel();
        txtSubtotal15 = new javax.swing.JTextField();
        btnEliminarProducto = new javax.swing.JButton();
        txtTotal = new javax.swing.JTextField();
        jSubtotal12 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTableProductoVender = new javax.swing.JTable();
        txtSubtotal0 = new javax.swing.JTextField();
        btnGuardarVenta = new javax.swing.JButton();
        btnVolverMenuPrincipal = new javax.swing.JButton();
        txtBuscadorCedulaRUC = new javax.swing.JTextField();
        jNombresRazónSocial = new javax.swing.JLabel();
        txtCedulaRUC = new javax.swing.JTextField();
        jBuscadorClienteCedulaRUC = new javax.swing.JLabel();
        lblTituloGestionarVentas = new javax.swing.JLabel();
        jAgregarNuevoClienteCedulaRUC = new javax.swing.JLabel();
        jAgregarProductoVender = new javax.swing.JLabel();
        btnAgregarCliente = new javax.swing.JButton();
        jCliente = new javax.swing.JLabel();
        jFechaVenta = new javax.swing.JLabel();
        jCedulaRUC = new javax.swing.JLabel();
        txtFechaVenta = new javax.swing.JTextField();
        btnBuscarCedulaRUC = new javax.swing.JButton();
        jDescuentos = new javax.swing.JLabel();
        jDireccion = new javax.swing.JLabel();
        txtIVA = new javax.swing.JTextField();
        jTelefono = new javax.swing.JLabel();
        jTotal = new javax.swing.JLabel();
        txtDireccion = new javax.swing.JTextField();
        txtDescuentos = new javax.swing.JTextField();
        txtNombreRazonSocial = new javax.swing.JTextField();
        jBubtotal0 = new javax.swing.JLabel();
        jMenuBar2 = new javax.swing.JMenuBar();
        jArchivo = new javax.swing.JMenu();
        jCerrarSeccion = new javax.swing.JMenuItem();
        jSalirdelSistema = new javax.swing.JMenuItem();
        jModulos = new javax.swing.JMenu();
        jGestionarUsuarios = new javax.swing.JMenuItem();
        jGestionarProveedores = new javax.swing.JMenuItem();
        jGestionarProductos = new javax.swing.JMenuItem();
        jCompras = new javax.swing.JMenuItem();
        jVentas = new javax.swing.JMenuItem();
        jReportes = new javax.swing.JMenuItem();
        jAyuda = new javax.swing.JMenu();
        jAcercadelsistema = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jMetodoPago.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jMetodoPago.setText("Método de pago:");

        jComboBoxMetodoPago.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBoxMetodoPagoActionPerformed(evt);
            }
        });

        txtTelefono.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtTelefono.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTelefonoActionPerformed(evt);
            }
        });

        jSubtotal15.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jSubtotal15.setText("Subtotal 15%:");

        btnAgregarProducto.setBackground(new java.awt.Color(25, 45, 100));
        btnAgregarProducto.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnAgregarProducto.setForeground(new java.awt.Color(255, 255, 255));
        btnAgregarProducto.setText("Agregar producto");
        btnAgregarProducto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAgregarProductoActionPerformed(evt);
            }
        });

        txtSubtotal12.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtSubtotal12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSubtotal12ActionPerformed(evt);
            }
        });

        jIVA.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jIVA.setText("IVA:");

        txtSubtotal15.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtSubtotal15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSubtotal15ActionPerformed(evt);
            }
        });

        btnEliminarProducto.setBackground(new java.awt.Color(25, 45, 100));
        btnEliminarProducto.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnEliminarProducto.setForeground(new java.awt.Color(255, 255, 255));
        btnEliminarProducto.setText("Eliminar producto");
        btnEliminarProducto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarProductoActionPerformed(evt);
            }
        });

        txtTotal.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtTotal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTotalActionPerformed(evt);
            }
        });

        jSubtotal12.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jSubtotal12.setText("Subtotal 12%:");

        jTableProductoVender.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        jScrollPane2.setViewportView(jTableProductoVender);

        txtSubtotal0.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtSubtotal0.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSubtotal0ActionPerformed(evt);
            }
        });

        btnGuardarVenta.setBackground(new java.awt.Color(25, 45, 100));
        btnGuardarVenta.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnGuardarVenta.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardarVenta.setText("Guardar venta");
        btnGuardarVenta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarVentaActionPerformed(evt);
            }
        });

        btnVolverMenuPrincipal.setBackground(new java.awt.Color(25, 45, 100));
        btnVolverMenuPrincipal.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnVolverMenuPrincipal.setForeground(new java.awt.Color(255, 255, 255));
        btnVolverMenuPrincipal.setText("Volver al menú principal");
        btnVolverMenuPrincipal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverMenuPrincipalActionPerformed(evt);
            }
        });

        txtBuscadorCedulaRUC.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtBuscadorCedulaRUC.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtBuscadorCedulaRUCActionPerformed(evt);
            }
        });

        jNombresRazónSocial.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jNombresRazónSocial.setText("Nombres/Razón Social:");

        txtCedulaRUC.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtCedulaRUC.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCedulaRUCActionPerformed(evt);
            }
        });

        jBuscadorClienteCedulaRUC.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        jBuscadorClienteCedulaRUC.setForeground(new java.awt.Color(25, 45, 100));
        jBuscadorClienteCedulaRUC.setText("Buscador cliente por Cédula/Ruc:");

        lblTituloGestionarVentas.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        lblTituloGestionarVentas.setForeground(new java.awt.Color(25, 45, 100));
        lblTituloGestionarVentas.setText("Gestionar Ventas");

        jAgregarNuevoClienteCedulaRUC.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        jAgregarNuevoClienteCedulaRUC.setForeground(new java.awt.Color(25, 45, 100));
        jAgregarNuevoClienteCedulaRUC.setText("Agregar Nuevo Cliente por Cedula/Ruc:");

        jAgregarProductoVender.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        jAgregarProductoVender.setForeground(new java.awt.Color(25, 45, 100));
        jAgregarProductoVender.setText("Agregar producto a vender:");

        btnAgregarCliente.setBackground(new java.awt.Color(25, 45, 100));
        btnAgregarCliente.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnAgregarCliente.setForeground(new java.awt.Color(255, 255, 255));
        btnAgregarCliente.setText("Agregar Cliente");
        btnAgregarCliente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAgregarClienteActionPerformed(evt);
            }
        });

        jCliente.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        jCliente.setForeground(new java.awt.Color(25, 45, 100));
        jCliente.setText("Cliente:");

        jFechaVenta.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jFechaVenta.setText("Fecha de Venta:");

        jCedulaRUC.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jCedulaRUC.setText("Cédula/RUC");

        txtFechaVenta.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtFechaVenta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtFechaVentaActionPerformed(evt);
            }
        });

        btnBuscarCedulaRUC.setBackground(new java.awt.Color(25, 45, 100));
        btnBuscarCedulaRUC.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnBuscarCedulaRUC.setForeground(new java.awt.Color(255, 255, 255));
        btnBuscarCedulaRUC.setText("Buscar");
        btnBuscarCedulaRUC.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarCedulaRUCActionPerformed(evt);
            }
        });

        jDescuentos.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jDescuentos.setText("Descuentos:");

        jDireccion.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jDireccion.setText("Dirección:");

        txtIVA.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtIVA.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtIVAActionPerformed(evt);
            }
        });

        jTelefono.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jTelefono.setText("Telefóno:");

        jTotal.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jTotal.setText("Total:");

        txtDireccion.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtDireccion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDireccionActionPerformed(evt);
            }
        });

        txtDescuentos.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtDescuentos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDescuentosActionPerformed(evt);
            }
        });

        txtNombreRazonSocial.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtNombreRazonSocial.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNombreRazonSocialActionPerformed(evt);
            }
        });

        jBubtotal0.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jBubtotal0.setText("Subtotal 0%:");

        jArchivo.setText("Archivo");

        jCerrarSeccion.setText("Cerrar Sección");
        jCerrarSeccion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCerrarSeccionActionPerformed(evt);
            }
        });
        jArchivo.add(jCerrarSeccion);

        jSalirdelSistema.setText("Salir del Sistema");
        jSalirdelSistema.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jSalirdelSistemaActionPerformed(evt);
            }
        });
        jArchivo.add(jSalirdelSistema);

        jMenuBar2.add(jArchivo);

        jModulos.setText("Módulos");

        jGestionarUsuarios.setText("Gestionar Usuarios");
        jGestionarUsuarios.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jGestionarUsuariosActionPerformed(evt);
            }
        });
        jModulos.add(jGestionarUsuarios);

        jGestionarProveedores.setText("Gesionar Proveedores");
        jGestionarProveedores.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jGestionarProveedoresActionPerformed(evt);
            }
        });
        jModulos.add(jGestionarProveedores);

        jGestionarProductos.setText("Gesionar Productos");
        jGestionarProductos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jGestionarProductosActionPerformed(evt);
            }
        });
        jModulos.add(jGestionarProductos);

        jCompras.setText("Compras");
        jCompras.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComprasActionPerformed(evt);
            }
        });
        jModulos.add(jCompras);

        jVentas.setText("Ventas");
        jVentas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jVentasActionPerformed(evt);
            }
        });
        jModulos.add(jVentas);

        jReportes.setText("Reportes");
        jReportes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jReportesActionPerformed(evt);
            }
        });
        jModulos.add(jReportes);

        jMenuBar2.add(jModulos);

        jAyuda.setText("Ayuda");

        jAcercadelsistema.setText("Acerca del sistema");
        jAyuda.add(jAcercadelsistema);

        jMenuBar2.add(jAyuda);

        setJMenuBar(jMenuBar2);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(19, 19, 19)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                            .addComponent(btnGuardarVenta, javax.swing.GroupLayout.PREFERRED_SIZE, 149, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(btnAgregarProducto))
                                        .addGap(72, 72, 72)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(btnVolverMenuPrincipal)
                                            .addComponent(btnEliminarProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 191, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGap(61, 61, 61)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addComponent(jIVA)
                                            .addComponent(jDescuentos)
                                            .addComponent(jBubtotal0)
                                            .addComponent(jSubtotal15)
                                            .addComponent(jSubtotal12)
                                            .addComponent(jTotal)))
                                    .addComponent(jMetodoPago))
                                .addGap(43, 43, 43)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtSubtotal0, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtSubtotal15, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtIVA, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtDescuentos, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jComboBoxMetodoPago, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtSubtotal12, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 754, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(6, 6, 6)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addGroup(layout.createSequentialGroup()
                                                .addComponent(jDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(96, 96, 96)
                                                .addComponent(txtDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addGroup(layout.createSequentialGroup()
                                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                    .addComponent(jTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                    .addComponent(jFechaVenta, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE))
                                                .addGap(46, 46, 46)
                                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                    .addComponent(txtFechaVenta, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                    .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                            .addGroup(layout.createSequentialGroup()
                                                .addComponent(jNombresRazónSocial, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(11, 11, 11)
                                                .addComponent(txtNombreRazonSocial, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addGroup(layout.createSequentialGroup()
                                                .addComponent(jCedulaRUC, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(6, 6, 6)
                                                .addComponent(txtCedulaRUC, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                                .addGap(71, 71, 71)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addGroup(layout.createSequentialGroup()
                                            .addComponent(txtBuscadorCedulaRUC, javax.swing.GroupLayout.PREFERRED_SIZE, 173, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(btnBuscarCedulaRUC))
                                        .addGroup(layout.createSequentialGroup()
                                            .addComponent(jBuscadorClienteCedulaRUC, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(0, 22, Short.MAX_VALUE)))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(80, 80, 80)
                                        .addComponent(btnAgregarCliente))
                                    .addComponent(jAgregarNuevoClienteCedulaRUC)))
                            .addComponent(jAgregarProductoVender, javax.swing.GroupLayout.PREFERRED_SIZE, 223, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(314, 314, 314)
                        .addComponent(lblTituloGestionarVentas)))
                .addContainerGap(33, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(39, 39, 39)
                        .addComponent(jCliente)
                        .addGap(5, 5, 5)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(3, 3, 3)
                                .addComponent(jNombresRazónSocial))
                            .addComponent(txtNombreRazonSocial, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(2, 2, 2)
                                .addComponent(jCedulaRUC))
                            .addComponent(txtCedulaRUC, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(2, 2, 2)
                                .addComponent(jDireccion))
                            .addComponent(txtDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(2, 2, 2)
                                .addComponent(jTelefono))
                            .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jFechaVenta)
                            .addComponent(txtFechaVenta, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(146, 146, 146)
                        .addComponent(jAgregarNuevoClienteCedulaRUC))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(lblTituloGestionarVentas, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(26, 26, 26)
                        .addComponent(jBuscadorClienteCedulaRUC)
                        .addGap(5, 5, 5)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtBuscadorCedulaRUC, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnBuscarCedulaRUC))
                        .addGap(58, 58, 58)
                        .addComponent(btnAgregarCliente)))
                .addGap(18, 18, 18)
                .addComponent(jAgregarProductoVender)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(222, 222, 222)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jBubtotal0)
                                    .addComponent(txtSubtotal0, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(58, 58, 58)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(txtIVA, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jIVA))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(txtDescuentos, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jDescuentos)))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(27, 27, 27)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                                .addComponent(txtSubtotal12, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(jSubtotal12))
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(txtSubtotal15, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                            .addComponent(jSubtotal15)
                                            .addGap(2, 2, 2)))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(29, 29, 29)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                            .addComponent(btnAgregarProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(btnEliminarProducto))
                                        .addGap(3, 3, 3)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                            .addComponent(btnGuardarVenta)
                                            .addComponent(btnVolverMenuPrincipal))))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jTotal)
                            .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jMetodoPago)
                    .addComponent(jComboBoxMetodoPago, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(24, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jComboBoxMetodoPagoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBoxMetodoPagoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBoxMetodoPagoActionPerformed

    private void txtTelefonoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTelefonoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTelefonoActionPerformed

    private void btnAgregarProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarProductoActionPerformed
        // TODO add your handling code here:
        abrirDialogAgregarProducto();
    }//GEN-LAST:event_btnAgregarProductoActionPerformed

    private void txtSubtotal12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSubtotal12ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSubtotal12ActionPerformed

    private void txtSubtotal15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSubtotal15ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSubtotal15ActionPerformed

    private void btnEliminarProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarProductoActionPerformed
        // TODO add your handling code here:
        quitarProducto();
    }//GEN-LAST:event_btnEliminarProductoActionPerformed

    private void txtTotalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTotalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalActionPerformed

    private void txtSubtotal0ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSubtotal0ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSubtotal0ActionPerformed

    private void btnGuardarVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarVentaActionPerformed
        // TODO add your handling code here:
        registrarVenta();
    }//GEN-LAST:event_btnGuardarVentaActionPerformed

    private void btnVolverMenuPrincipalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverMenuPrincipalActionPerformed
        // TODO add your handling code here:
        new Principal().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnVolverMenuPrincipalActionPerformed

    private void txtBuscadorCedulaRUCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscadorCedulaRUCActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscadorCedulaRUCActionPerformed

    private void txtCedulaRUCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCedulaRUCActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCedulaRUCActionPerformed

    private void btnAgregarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarClienteActionPerformed
        // TODO add your handling code here:
        abrirDialogAgregarCliente();
    }//GEN-LAST:event_btnAgregarClienteActionPerformed

    private void txtFechaVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFechaVentaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFechaVentaActionPerformed

    private void btnBuscarCedulaRUCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarCedulaRUCActionPerformed
        // TODO add your handling code here:
        buscarClientePorCedulaRUC();
    }//GEN-LAST:event_btnBuscarCedulaRUCActionPerformed

    private void txtIVAActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtIVAActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIVAActionPerformed

    private void txtDireccionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDireccionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDireccionActionPerformed

    private void txtDescuentosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDescuentosActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDescuentosActionPerformed

    private void txtNombreRazonSocialActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombreRazonSocialActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombreRazonSocialActionPerformed

    private void jCerrarSeccionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCerrarSeccionActionPerformed
        // TODO add your handling code here:
        int confirm = JOptionPane.showConfirmDialog(this, "¿Desea cerrar sesión?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            new Login().setVisible(true);
            this.dispose();
        }
    }//GEN-LAST:event_jCerrarSeccionActionPerformed

    private void jSalirdelSistemaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jSalirdelSistemaActionPerformed
        // TODO add your handling code here:
        int confirm = JOptionPane.showConfirmDialog(this, "¿Desea salir del sistema?", "Salir", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }//GEN-LAST:event_jSalirdelSistemaActionPerformed

    private void jGestionarUsuariosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jGestionarUsuariosActionPerformed
        // TODO add your handling code here:
        new GestionarUsuarios().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jGestionarUsuariosActionPerformed

    private void jGestionarProveedoresActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jGestionarProveedoresActionPerformed
        // TODO add your handling code here:
        new GestionarProveedores().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jGestionarProveedoresActionPerformed

    private void jGestionarProductosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jGestionarProductosActionPerformed
        // TODO add your handling code here:
        new GestionarProductos().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jGestionarProductosActionPerformed

    private void jComprasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComprasActionPerformed
        // TODO add your handling code here:
        new GestionarCompras().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jComprasActionPerformed

    private void jVentasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jVentasActionPerformed
        // TODO add your handling code here:
        new GestionarVentas().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jVentasActionPerformed

    private void jReportesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jReportesActionPerformed
        // TODO add your handling code here:
        new Reportes().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jReportesActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(GestionarVentas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(GestionarVentas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(GestionarVentas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(GestionarVentas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new GestionarVentas().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregarCliente;
    private javax.swing.JButton btnAgregarProducto;
    private javax.swing.JButton btnBuscarCedulaRUC;
    private javax.swing.JButton btnEliminarProducto;
    private javax.swing.JButton btnGuardarVenta;
    private javax.swing.JButton btnVolverMenuPrincipal;
    private javax.swing.JMenuItem jAcercadelsistema;
    private javax.swing.JLabel jAgregarNuevoClienteCedulaRUC;
    private javax.swing.JLabel jAgregarProductoVender;
    private javax.swing.JMenu jArchivo;
    private javax.swing.JMenu jAyuda;
    private javax.swing.JLabel jBubtotal0;
    private javax.swing.JLabel jBuscadorClienteCedulaRUC;
    private javax.swing.JLabel jCedulaRUC;
    private javax.swing.JMenuItem jCerrarSeccion;
    private javax.swing.JLabel jCliente;
    private javax.swing.JComboBox<String> jComboBoxMetodoPago;
    private javax.swing.JMenuItem jCompras;
    private javax.swing.JLabel jDescuentos;
    private javax.swing.JLabel jDireccion;
    private javax.swing.JLabel jFechaVenta;
    private javax.swing.JMenuItem jGestionarProductos;
    private javax.swing.JMenuItem jGestionarProveedores;
    private javax.swing.JMenuItem jGestionarUsuarios;
    private javax.swing.JLabel jIVA;
    private javax.swing.JMenuBar jMenuBar2;
    private javax.swing.JLabel jMetodoPago;
    private javax.swing.JMenu jModulos;
    private javax.swing.JLabel jNombresRazónSocial;
    private javax.swing.JMenuItem jReportes;
    private javax.swing.JMenuItem jSalirdelSistema;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel jSubtotal12;
    private javax.swing.JLabel jSubtotal15;
    private javax.swing.JTable jTableProductoVender;
    private javax.swing.JLabel jTelefono;
    private javax.swing.JLabel jTotal;
    private javax.swing.JMenuItem jVentas;
    private javax.swing.JLabel lblTituloGestionarVentas;
    private javax.swing.JTextField txtBuscadorCedulaRUC;
    private javax.swing.JTextField txtCedulaRUC;
    private javax.swing.JTextField txtDescuentos;
    private javax.swing.JTextField txtDireccion;
    private javax.swing.JTextField txtFechaVenta;
    private javax.swing.JTextField txtIVA;
    private javax.swing.JTextField txtNombreRazonSocial;
    private javax.swing.JTextField txtSubtotal0;
    private javax.swing.JTextField txtSubtotal12;
    private javax.swing.JTextField txtSubtotal15;
    private javax.swing.JTextField txtTelefono;
    private javax.swing.JTextField txtTotal;
    // End of variables declaration//GEN-END:variables
}
