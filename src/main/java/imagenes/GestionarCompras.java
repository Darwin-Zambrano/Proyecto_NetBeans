/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

package imagenes;

import conexion.*;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class GestionarCompras extends javax.swing.JFrame {
    
    DefaultTableModel modeloTabla;
    Connection conn;
    
    public GestionarCompras() {
        initComponents(); // <-- conserva tu método generado por NetBeans

        // Inicializar conexión
        try {
            conn = Conexion.conectar();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error conectando BD: " + ex.getMessage());
            conn = null;
        }

        // Definir columnas de la tabla (asegura que jTableCompra tiene este modelo)
        modeloTabla = new DefaultTableModel(new Object[]{"ID", "Producto", "Cantidad", "Precio", "Subtotal", "IVA %", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // evitar edición en la tabla (solo lectura)
                return false;
            }
        };
        jTableCompra.setModel(modeloTabla);
        jTableCompra.setFillsViewportHeight(true);

        // Fecha por defecto
        txtFechaCompra.setText(LocalDate.now().toString());

        // Cargar proveedores al inicio
        cargarProveedores();

        // Listeners: al seleccionar proveedor o producto
        jComboBoxProveedor.addActionListener(e -> cargarDatosProveedor());
        jComboBoxProducto.addActionListener(e -> cargarDatosProducto());

        // Document listeners para recalcular subtotal (cantidad / precio)
        addDocumentListener(txtICantidad, () -> calcularSubtotalProducto());
        addDocumentListener(txtPrecioCompra, () -> calcularSubtotalProducto());

        // Bloquear campos que no deben editarse
        bloquearCamposLectura();

        // Inicializar botones según tabla
        actualizarEstadoBotonesSegunTabla();

        // Ajustes visuales mínimos
        this.setMinimumSize(new Dimension(900, 650));
        
        // Otro Metodo
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.add(this.getContentPane(), BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(panel);
        setContentPane(scroll);
    }
    
    private void bloquearCamposLectura() {
        // Datos proveedor
        txtTipoIdentificacion.setEditable(false);
        txtIdentificacion.setEditable(false);
        txtDireccion.setEditable(false);
        txtTelefono.setEditable(false);
        txtFechaCompra.setEditable(false);

        // Datos producto
        txtCategoria.setEditable(false);
        txtPrecioCompra.setEditable(false);
        txtIVA.setEditable(false);
        txtISubtotal.setEditable(false);

        // Totales no editables
        txtITotalesSubtotal.setEditable(false);
        txtTotalesIVA.setEditable(false);
        txtTotalesPagar.setEditable(false);
    }
    
    private void addDocumentListener(final javax.swing.JTextField field, Runnable onChange) {
        if (field == null || onChange == null) return;
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { onChange.run(); }
            @Override public void removeUpdate(DocumentEvent e) { onChange.run(); }
            @Override public void changedUpdate(DocumentEvent e) { onChange.run(); }
        });
    }
    
    private void cargarProveedores() {
        jComboBoxProveedor.removeAllItems();
        jComboBoxProveedor.addItem("SELECCIONE");
        if (conn == null) return;

        String sql = "SELECT id, nombre, tipo_identificacion, identificacion FROM proveedores ORDER BY nombre";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                String tipo = rs.getString("tipo_identificacion");
                String ident = rs.getString("identificacion");
                jComboBoxProveedor.addItem(id + " - " + nombre + " - " + tipo + " - " + ident);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando proveedores: " + e.getMessage());
        }
    }
    
    private void cargarProductos() {
        jComboBoxProducto.removeAllItems();
        jComboBoxProducto.addItem("SELECCIONE");
        if (conn == null) return;

        String sql = "SELECT id, nombre FROM productos WHERE estado = 'ACTIVO'";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                jComboBoxProducto.addItem(rs.getInt("id") + " - " + rs.getString("nombre"));
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando productos: " + e.getMessage());
        }
    }
    
    // ----------------- CARGAR DATOS PROVEEDOR -----------------
    private void cargarDatosProveedor() {
        String sel = (String) jComboBoxProveedor.getSelectedItem();

        if (sel == null || sel.equals("SELECCIONE")) {
            txtTipoIdentificacion.setText("");
            txtIdentificacion.setText("");
            txtDireccion.setText("");
            txtTelefono.setText("");
            txtFechaCompra.setText(LocalDate.now().toString());
            jComboBoxProducto.removeAllItems();
            jComboBoxProducto.addItem("SELECCIONE");
            return;
        }

        int idProv;
        try {
            idProv = Integer.parseInt(sel.split(" - ")[0]);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error leyendo proveedor seleccionado");
            return;
        }

        if (conn == null) return;

        String sql = "SELECT tipo_identificacion, identificacion, direccion, telefono FROM proveedores WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProv);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    txtTipoIdentificacion.setText(rs.getString("tipo_identificacion"));
                    txtIdentificacion.setText(rs.getString("identificacion"));
                    txtDireccion.setText(rs.getString("direccion"));
                    txtTelefono.setText(rs.getString("telefono"));
                    txtFechaCompra.setText(LocalDate.now().toString());
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando datos proveedor: " + e.getMessage());
        }

        cargarProductosPorProveedor(idProv);
    }
    
    private void cargarProductosPorProveedor(int idProveedor) {
        jComboBoxProducto.removeAllItems();
        jComboBoxProducto.addItem("SELECCIONE");
        if (conn == null) return;

        String sql = "SELECT id, nombre FROM productos WHERE id_proveedor = ? AND estado = 'ACTIVO'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProveedor);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    jComboBoxProducto.addItem(rs.getInt("id") + " - " + rs.getString("nombre"));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando productos: " + e.getMessage());
        }
    }
    
    // ----------------- CARGAR DATOS PRODUCTO -----------------
    private void cargarDatosProducto() {
        String sel = (String) jComboBoxProducto.getSelectedItem();
        if (sel == null || sel.equals("SELECCIONE")) {
            txtCategoria.setText("");
            txtPrecioCompra.setText("");
            txtIVA.setText("");
            txtISubtotal.setText("");
            return;
        }

        int idProd;
        try {
            idProd = Integer.parseInt(sel.split(" - ")[0]);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error leyendo producto seleccionado");
            return;
        }

        if (conn == null) return;

        String sql = "SELECT categoria, precio, iva FROM productos WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProd);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    txtCategoria.setText(rs.getString("categoria"));
                    txtPrecioCompra.setText(rs.getString("precio"));
                    txtIVA.setText(rs.getString("iva") != null ? rs.getString("iva") : "0");
                    calcularSubtotalProducto();
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando producto: " + e.getMessage());
        }
    }

    // ----------------- CÁLCULOS -----------------
    private void calcularSubtotalProducto() {
        try {
            String sPrecio = txtPrecioCompra.getText().trim();
            String sCant = txtICantidad.getText().trim();
            if (sPrecio.isEmpty() || sCant.isEmpty()) {
                txtISubtotal.setText("");
                return;
            }
            double precio = Double.parseDouble(sPrecio);
            int cantidad = Integer.parseInt(sCant);
            double subtotal = precio * cantidad;
            txtISubtotal.setText(String.format("%.2f", subtotal));
        } catch (Exception ex) {
            txtISubtotal.setText("");
        }
    }
    
    private void calcularTotales() {
        double subtotalGeneral = 0.0;
        double ivaGeneral = 0.0;
        double totalGeneral = 0.0;

        for (int i = 0; i < modeloTabla.getRowCount(); i++) {

            double cantidad = Double.parseDouble(modeloTabla.getValueAt(i, 2).toString());
            double precio = Double.parseDouble(modeloTabla.getValueAt(i, 3).toString());
            double ivaPct = Double.parseDouble(modeloTabla.getValueAt(i, 5).toString());

            double subtotal = cantidad * precio;
            double iva = subtotal * (ivaPct / 100);
            double total = subtotal + iva;

            modeloTabla.setValueAt(subtotal, i, 4);
            modeloTabla.setValueAt(ivaPct, i, 5);
            modeloTabla.setValueAt(total, i, 6);

            subtotalGeneral += subtotal;
            ivaGeneral += iva;
            totalGeneral += total;
        }

        txtITotalesSubtotal.setText(String.format("%.2f", subtotalGeneral));
        txtTotalesIVA.setText(String.format("%.2f", ivaGeneral));
        txtTotalesPagar.setText(String.format("%.2f", totalGeneral));
    }
    
    // ----------------- AGREGAR / QUITAR -----------------
    private void agregarProducto() {
        if (jComboBoxProducto.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto");
            return;
        }
        if (txtICantidad.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese una cantidad");
            return;
        }

        int cantidad = Integer.parseInt(txtICantidad.getText().trim());
        double precio = Double.parseDouble(txtPrecioCompra.getText().trim());
        double ivaPct = Double.parseDouble(txtIVA.getText().trim());

        String sel = (String) jComboBoxProducto.getSelectedItem();
        int idProducto = Integer.parseInt(sel.split(" - ")[0]);
        String nombreProducto = sel.split(" - ")[1];

        double subtotal = precio * cantidad;
        double iva = subtotal * (ivaPct / 100);
        double total = subtotal + iva;

        modeloTabla.addRow(new Object[]{
            idProducto,
            nombreProducto,
            cantidad,
            precio,
            subtotal,
            ivaPct,
            total
        });

        calcularTotales();
        actualizarEstadoBotonesSegunTabla();
    }
    
    private void actualizarEstadoBotonesSegunTabla() {
        boolean tieneFilas = modeloTabla.getRowCount() > 0;
        btnDetalleCompraQuitar.setEnabled(tieneFilas);
        btnDatosProductoQuitar.setEnabled(tieneFilas);
        btnRegistrarCompra.setEnabled(tieneFilas);
    }
    
    private void quitarDatosProducto() {
        txtCategoria.setText("");
        txtPrecioCompra.setText("");
        txtIVA.setText("");
        txtICantidad.setText("");
        txtISubtotal.setText("");
        jComboBoxProducto.setSelectedIndex(0);
    }
    
    private void quitarProducto() {
        int fila = jTableCompra.getSelectedRow();
        if (fila >= 0) {
            modeloTabla.removeRow(fila);
            calcularTotales();
            actualizarEstadoBotonesSegunTabla();
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione una fila");
        }
    }
    
    
    // ----------------- LIMPIAR -----------------
    private void limpiarCampos() {
        try {
            jComboBoxProveedor.setSelectedIndex(0);
            txtTipoIdentificacion.setText("");
            txtIdentificacion.setText("");
            txtDireccion.setText("");
            txtTelefono.setText("");
            txtFechaCompra.setText(LocalDate.now().toString());

            jComboBoxProducto.removeAllItems();
            jComboBoxProducto.addItem("SELECCIONE");

            txtCategoria.setText("");
            txtPrecioCompra.setText("");
            txtIVA.setText("");
            txtICantidad.setText("");
            txtISubtotal.setText("");

            modeloTabla.setRowCount(0);

            txtITotalesSubtotal.setText("");
            txtTotalesIVA.setText("");
            txtTotalesPagar.setText("");

            btnAgregar.setEnabled(true);
            btnDatosProductoQuitar.setEnabled(false);
            btnDetalleCompraQuitar.setEnabled(false);
            btnRegistrarCompra.setEnabled(false);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error limpiando campos: " + e.getMessage());
        }
    }
    
    // ----------------- REGISTRAR COMPRA (transacción) -----------------
    private void registrarCompra() {
        if (modeloTabla.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Agregue productos");
            return;
        }
        if (jComboBoxProveedor.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un proveedor");
            return;
        }
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Conexión a BD no disponible");
            return;
        }

        try {
            conn.setAutoCommit(false);

            int idCompra = guardarCompra();
            guardarDetalleCompra(idCompra);

            conn.commit();
            JOptionPane.showMessageDialog(this, "Compra registrada correctamente");

            modeloTabla.setRowCount(0);
            calcularTotales();
            actualizarEstadoBotonesSegunTabla();

        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) {}
            JOptionPane.showMessageDialog(this, "ERROR al registrar compra: " + e.getMessage());
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException ex) {}
        }
    }
    
    private int guardarCompra() throws Exception {
    String sql = "INSERT INTO compras (fecha, subtotal, iva_total, total, id_proveedor) "
            + "VALUES (CURRENT_DATE, ?, ?, ?, ?) RETURNING id";

    try (PreparedStatement ps = conn.prepareStatement(sql)) {

        double subtotal = parseDoubleOrZero(txtITotalesSubtotal.getText());
        double ivaTotal = parseDoubleOrZero(txtTotalesIVA.getText());
        double total = parseDoubleOrZero(txtTotalesPagar.getText());

        ps.setDouble(1, subtotal);
        ps.setDouble(2, ivaTotal);
        ps.setDouble(3, total);

        String proveedor = (String) jComboBoxProveedor.getSelectedItem();
        int idProveedor = Integer.parseInt(proveedor.split(" - ")[0]);
        ps.setInt(4, idProveedor);

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
            else throw new Exception("No se pudo obtener ID de compra");
        }
    }
}
    
    private void guardarDetalleCompra(int idCompra) throws Exception {
    String sqlDetalle = 
        "INSERT INTO detalle_compra (id_compra, id_producto, cantidad, precio_unitario, iva, total) "
      + "VALUES (?, ?, ?, ?, ?, ?)";

    try (PreparedStatement psDetalle = conn.prepareStatement(sqlDetalle)) {

        for (int i = 0; i < modeloTabla.getRowCount(); i++) {

            int idProducto = Integer.parseInt(modeloTabla.getValueAt(i, 0).toString());
            int cantidad = Integer.parseInt(modeloTabla.getValueAt(i, 2).toString());
            double precioUnit = Double.parseDouble(modeloTabla.getValueAt(i, 3).toString());

            double iva = Double.parseDouble(modeloTabla.getValueAt(i, 5).toString());   // si en tu tabla IVA está en esta columna
            double total = Double.parseDouble(modeloTabla.getValueAt(i, 6).toString()); // total por producto

            // Validar stock
            if (!actualizarStock(idProducto, cantidad)) {
                throw new Exception("Stock máximo excedido en producto ID: " + idProducto);
            }

            psDetalle.setInt(1, idCompra);
            psDetalle.setInt(2, idProducto);
            psDetalle.setInt(3, cantidad);
            psDetalle.setDouble(4, precioUnit);
            psDetalle.setDouble(5, iva);
            psDetalle.setDouble(6, total);

            psDetalle.executeUpdate();
        }
    }
}
    
    private boolean actualizarStock(int idProducto, int cantidadNueva) throws SQLException {
        String sqlSelect = "SELECT stock, stock_maximo FROM productos WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlSelect)) {
            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                int stockActual = rs.getInt("stock");
                int stockMax = rs.getInt("stock_maximo");

                if (stockActual + cantidadNueva > stockMax) {
                    JOptionPane.showMessageDialog(this,
                            "El stock máximo sería sobrepasado para el producto ID " + idProducto);
                    return false;
                }

                int nuevoStock = stockActual + cantidadNueva;
                String sqlUpdate = "UPDATE productos SET stock = ? WHERE id = ?";
                try (PreparedStatement psUp = conn.prepareStatement(sqlUpdate)) {
                    psUp.setInt(1, nuevoStock);
                    psUp.setInt(2, idProducto);
                    psUp.executeUpdate();
                }
                return true;
            }
        }
    }
    
    private double parseDoubleOrZero(String s) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return 0.0; }
    }
    
    // ----------------- MÉTODOS DEL BOTÓN "Nuevo Proveedor" (JDialog embebido) -------------
    // Este método reemplaza la acción previa y abre un modal para crear proveedor
    private void abrirDialogNuevoProveedor() {
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Conexión a BD no disponible");
            return;
        }

        JDialog dialog = new JDialog(this, "Nuevo Proveedor", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(420, 300);
        dialog.setLocationRelativeTo(this);

        JPanel p = new JPanel(new java.awt.GridLayout(7, 7, 7, 7));
        javax.swing.JTextField txtNombre = new javax.swing.JTextField();
        javax.swing.JTextField txtTipoId = new javax.swing.JTextField();
        javax.swing.JTextField txtIdent = new javax.swing.JTextField();
        javax.swing.JTextField txtDir = new javax.swing.JTextField();
        javax.swing.JTextField txtTel = new javax.swing.JTextField();
        javax.swing.JTextField txtCont = new javax.swing.JTextField();
        javax.swing.JButton btnGuardar = new javax.swing.JButton("Guardar");

        p.add(new javax.swing.JLabel("Nombre:"));
        p.add(txtNombre);
        p.add(new javax.swing.JLabel("Tipo ID:"));
        p.add(txtTipoId);
        p.add(new javax.swing.JLabel("Identificación:"));
        p.add(txtIdent);
        p.add(new javax.swing.JLabel("Dirección:"));
        p.add(txtDir);
        p.add(new javax.swing.JLabel("Teléfono:"));
        p.add(txtTel);
         p.add(new javax.swing.JLabel("Contacto:"));
        p.add(txtCont);
        p.add(new javax.swing.JLabel());
        p.add(btnGuardar);

        btnGuardar.addActionListener(e -> {
            String nombre = txtNombre.getText().trim();
            String tipo = txtTipoId.getText().trim();
            String ident = txtIdent.getText().trim();

            if (nombre.isEmpty() || tipo.isEmpty() || ident.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Complete los campos obligatorios (Nombre, Tipo ID, Identificación)");
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO proveedores (nombre, tipo_identificacion, identificacion, direccion, telefono, contacto) VALUES (?,?,?,?,?,?)")) {
                ps.setString(1, nombre);
                ps.setString(2, tipo);
                ps.setString(3, ident);
                ps.setString(4, txtDir.getText().trim());
                ps.setString(5, txtTel.getText().trim());
                ps.setString(6, txtCont.getText().trim());
                ps.executeUpdate();

                JOptionPane.showMessageDialog(dialog, "Proveedor registrado exitosamente");
                dialog.dispose();

                // recargar proveedores en la ventana principal
                cargarProveedores();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error al crear proveedor: " + ex.getMessage());
            }
        });

        dialog.add(p);
        dialog.setVisible(true);
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        txtTipoIdentificacion = new javax.swing.JTextField();
        txtTelefono = new javax.swing.JTextField();
        btnAgregar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        txtCategoria = new javax.swing.JTextField();
        btnDetalleCompraQuitar = new javax.swing.JButton();
        txtISubtotal = new javax.swing.JTextField();
        jSubtotal = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTableCompra = new javax.swing.JTable();
        btnDatosProductoQuitar = new javax.swing.JButton();
        btnVolverMenuPrincipal = new javax.swing.JButton();
        jDetalleCompra = new javax.swing.JLabel();
        jFechaCompra = new javax.swing.JLabel();
        btnRegistrarCompra = new javax.swing.JButton();
        txtFechaCompra = new javax.swing.JTextField();
        jProveedor = new javax.swing.JLabel();
        jComboBoxProveedor = new javax.swing.JComboBox<>();
        jDatosProveedor = new javax.swing.JLabel();
        btnNuevoProveedor = new javax.swing.JButton();
        jDireccion = new javax.swing.JLabel();
        txtDireccion = new javax.swing.JTextField();
        jTotalesSubtotal = new javax.swing.JLabel();
        txtIdentificacion = new javax.swing.JTextField();
        jIdentificacion = new javax.swing.JLabel();
        jTotalesPagar = new javax.swing.JLabel();
        txtTotalesPagar = new javax.swing.JTextField();
        txtTotalesIVA = new javax.swing.JTextField();
        jTotales = new javax.swing.JLabel();
        jTotalesIVA = new javax.swing.JLabel();
        jProducto = new javax.swing.JLabel();
        jComboBoxProducto = new javax.swing.JComboBox<>();
        jIVA = new javax.swing.JLabel();
        txtIVA = new javax.swing.JTextField();
        txtPrecioCompra = new javax.swing.JTextField();
        txtITotalesSubtotal = new javax.swing.JTextField();
        txtICantidad = new javax.swing.JTextField();
        jCantidad = new javax.swing.JLabel();
        lblTituloGestionarProductos = new javax.swing.JLabel();
        jDatosProducto = new javax.swing.JLabel();
        jTipoIdentificacion = new javax.swing.JLabel();
        jPrecioCompra = new javax.swing.JLabel();
        jTelefono = new javax.swing.JLabel();
        jCategoria = new javax.swing.JLabel();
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

        txtTipoIdentificacion.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtTipoIdentificacion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTipoIdentificacionActionPerformed(evt);
            }
        });

        txtTelefono.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtTelefono.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTelefonoActionPerformed(evt);
            }
        });

        btnAgregar.setBackground(new java.awt.Color(25, 45, 100));
        btnAgregar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnAgregar.setForeground(new java.awt.Color(255, 255, 255));
        btnAgregar.setText("Agregar");
        btnAgregar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAgregarActionPerformed(evt);
            }
        });

        btnLimpiar.setBackground(new java.awt.Color(25, 45, 100));
        btnLimpiar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnLimpiar.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });

        txtCategoria.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtCategoria.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCategoriaActionPerformed(evt);
            }
        });

        btnDetalleCompraQuitar.setBackground(new java.awt.Color(25, 45, 100));
        btnDetalleCompraQuitar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnDetalleCompraQuitar.setForeground(new java.awt.Color(255, 255, 255));
        btnDetalleCompraQuitar.setText("Quitar");
        btnDetalleCompraQuitar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDetalleCompraQuitarActionPerformed(evt);
            }
        });

        txtISubtotal.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtISubtotal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtISubtotalActionPerformed(evt);
            }
        });

        jSubtotal.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jSubtotal.setText("Subtotal:");

        jTableCompra.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        jScrollPane2.setViewportView(jTableCompra);

        btnDatosProductoQuitar.setBackground(new java.awt.Color(25, 45, 100));
        btnDatosProductoQuitar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnDatosProductoQuitar.setForeground(new java.awt.Color(255, 255, 255));
        btnDatosProductoQuitar.setText("Quitar");
        btnDatosProductoQuitar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDatosProductoQuitarActionPerformed(evt);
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

        jDetalleCompra.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        jDetalleCompra.setForeground(new java.awt.Color(25, 45, 100));
        jDetalleCompra.setText("Detalle de Compra:");

        jFechaCompra.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jFechaCompra.setText("Fecha de compra:");

        btnRegistrarCompra.setBackground(new java.awt.Color(25, 45, 100));
        btnRegistrarCompra.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnRegistrarCompra.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrarCompra.setText("Registrar Compra");
        btnRegistrarCompra.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarCompraActionPerformed(evt);
            }
        });

        txtFechaCompra.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtFechaCompra.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtFechaCompraActionPerformed(evt);
            }
        });

        jProveedor.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jProveedor.setText("Proveedor:");

        jComboBoxProveedor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBoxProveedorActionPerformed(evt);
            }
        });

        jDatosProveedor.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        jDatosProveedor.setForeground(new java.awt.Color(25, 45, 100));
        jDatosProveedor.setText("Datos del Proveedor:");

        btnNuevoProveedor.setBackground(new java.awt.Color(25, 45, 100));
        btnNuevoProveedor.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnNuevoProveedor.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevoProveedor.setText("Nuevo Proveedor");
        btnNuevoProveedor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoProveedorActionPerformed(evt);
            }
        });

        jDireccion.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jDireccion.setText("Direccion:");

        txtDireccion.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtDireccion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDireccionActionPerformed(evt);
            }
        });

        jTotalesSubtotal.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jTotalesSubtotal.setText("Subtotal General:");

        txtIdentificacion.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtIdentificacion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtIdentificacionActionPerformed(evt);
            }
        });

        jIdentificacion.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jIdentificacion.setText("Identificación:");

        jTotalesPagar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jTotalesPagar.setText("Total a Pagar:");

        txtTotalesPagar.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtTotalesPagar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTotalesPagarActionPerformed(evt);
            }
        });

        txtTotalesIVA.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtTotalesIVA.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTotalesIVAActionPerformed(evt);
            }
        });

        jTotales.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        jTotales.setForeground(new java.awt.Color(25, 45, 100));
        jTotales.setText("Totales:");

        jTotalesIVA.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jTotalesIVA.setText("IVA Total:");

        jProducto.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jProducto.setText("Producto:");

        jComboBoxProducto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBoxProductoActionPerformed(evt);
            }
        });

        jIVA.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jIVA.setText("IVA (%):");

        txtIVA.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtIVA.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtIVAActionPerformed(evt);
            }
        });

        txtPrecioCompra.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtPrecioCompra.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtPrecioCompraActionPerformed(evt);
            }
        });

        txtITotalesSubtotal.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtITotalesSubtotal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtITotalesSubtotalActionPerformed(evt);
            }
        });

        txtICantidad.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtICantidad.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtICantidadActionPerformed(evt);
            }
        });

        jCantidad.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jCantidad.setText("Cantidad:");

        lblTituloGestionarProductos.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        lblTituloGestionarProductos.setForeground(new java.awt.Color(25, 45, 100));
        lblTituloGestionarProductos.setText("Gestionar Compras");

        jDatosProducto.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        jDatosProducto.setForeground(new java.awt.Color(25, 45, 100));
        jDatosProducto.setText("Datos del Producto:");

        jTipoIdentificacion.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jTipoIdentificacion.setText("Tipo de Identificación:");

        jPrecioCompra.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jPrecioCompra.setText("Precio Compra:");

        jTelefono.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jTelefono.setText("Telefóno:");

        jCategoria.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jCategoria.setText("Categoria:");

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
                .addGap(23, 23, 23)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jDatosProveedor, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jProveedor, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(78, 78, 78))
                            .addComponent(jTipoIdentificacion, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jComboBoxProveedor, javax.swing.GroupLayout.PREFERRED_SIZE, 383, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnNuevoProveedor)
                        .addGap(31, 31, 31))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jTotales, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jDatosProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jDetalleCompra, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addComponent(jTotalesPagar)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(txtTotalesPagar, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(layout.createSequentialGroup()
                                            .addComponent(jTotalesIVA, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(76, 76, 76))
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                            .addComponent(jTotalesSubtotal)
                                            .addGap(46, 46, 46)))
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addComponent(txtITotalesSubtotal, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(txtTotalesIVA, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))))
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addGroup(layout.createSequentialGroup()
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(layout.createSequentialGroup()
                                            .addGap(163, 163, 163)
                                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(txtPrecioCompra, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(jComboBoxProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(txtIVA, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                        .addComponent(jProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jIVA, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jPrecioCompra, javax.swing.GroupLayout.PREFERRED_SIZE, 172, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGap(73, 73, 73)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(layout.createSequentialGroup()
                                            .addGap(137, 137, 137)
                                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(txtISubtotal, javax.swing.GroupLayout.PREFERRED_SIZE, 171, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(txtICantidad, javax.swing.GroupLayout.PREFERRED_SIZE, 171, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(txtCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, 171, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                        .addComponent(jCantidad)
                                        .addComponent(jCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jSubtotal)))
                                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 714, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                        .addGap(187, 187, 187)
                                        .addComponent(jIdentificacion)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(txtIdentificacion, javax.swing.GroupLayout.PREFERRED_SIZE, 171, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(186, 186, 186)
                                        .addComponent(jFechaCompra)
                                        .addGap(16, 16, 16)
                                        .addComponent(txtFechaCompra, javax.swing.GroupLayout.PREFERRED_SIZE, 173, javax.swing.GroupLayout.PREFERRED_SIZE))))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(btnRegistrarCompra)
                                .addGap(53, 53, 53)
                                .addComponent(btnLimpiar)
                                .addGap(53, 53, 53)
                                .addComponent(btnVolverMenuPrincipal)
                                .addGap(69, 69, 69)))
                        .addGap(0, 0, Short.MAX_VALUE))))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtTipoIdentificacion, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, 543, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(31, 31, 31))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnAgregar)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(121, 121, 121)
                                .addComponent(btnDatosProductoQuitar)))
                        .addGap(287, 287, 287))))
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(348, 348, 348)
                        .addComponent(btnDetalleCompraQuitar))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(287, 287, 287)
                        .addComponent(lblTituloGestionarProductos)))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTituloGestionarProductos, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(1, 1, 1)
                .addComponent(jDatosProveedor)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jProveedor)
                    .addComponent(jComboBoxProveedor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNuevoProveedor))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTipoIdentificacion, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTipoIdentificacion)
                    .addComponent(jIdentificacion)
                    .addComponent(txtIdentificacion, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jDireccion)
                    .addComponent(txtDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTelefono)
                    .addComponent(jFechaCompra)
                    .addComponent(txtFechaCompra, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addComponent(jDatosProducto)
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jProducto)
                            .addComponent(jComboBoxProducto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtPrecioCompra, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPrecioCompra))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jIVA)
                            .addComponent(txtIVA, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jCategoria)
                                .addComponent(txtCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jCantidad)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jSubtotal))
                        .addGroup(layout.createSequentialGroup()
                            .addGap(26, 26, 26)
                            .addComponent(txtICantidad, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(txtISubtotal, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnDatosProductoQuitar)
                    .addComponent(btnAgregar))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jDetalleCompra)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnDetalleCompraQuitar)
                .addGap(18, 18, 18)
                .addComponent(jTotales)
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTotalesSubtotal)
                    .addComponent(txtITotalesSubtotal, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTotalesIVA)
                    .addComponent(txtTotalesIVA, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTotalesPagar)
                    .addComponent(txtTotalesPagar, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRegistrarCompra)
                    .addComponent(btnLimpiar)
                    .addComponent(btnVolverMenuPrincipal))
                .addContainerGap(17, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtTipoIdentificacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTipoIdentificacionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTipoIdentificacionActionPerformed

    private void txtTelefonoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTelefonoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTelefonoActionPerformed

    private void btnAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarActionPerformed
        // TODO add your handling code here:
        agregarProducto();
    }//GEN-LAST:event_btnAgregarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        // TODO add your handling code here:
        limpiarCampos();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void txtCategoriaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCategoriaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCategoriaActionPerformed

    private void btnDetalleCompraQuitarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDetalleCompraQuitarActionPerformed
        // TODO add your handling code here:
        quitarProducto();
    }//GEN-LAST:event_btnDetalleCompraQuitarActionPerformed

    private void txtISubtotalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtISubtotalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtISubtotalActionPerformed

    private void btnDatosProductoQuitarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDatosProductoQuitarActionPerformed
        // TODO add your handling code here:
        quitarDatosProducto();
    }//GEN-LAST:event_btnDatosProductoQuitarActionPerformed

    private void btnVolverMenuPrincipalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverMenuPrincipalActionPerformed
        // TODO add your handling code here:
        new Principal().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnVolverMenuPrincipalActionPerformed

    private void btnRegistrarCompraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarCompraActionPerformed
        // TODO add your handling code here:
        registrarCompra();
    }//GEN-LAST:event_btnRegistrarCompraActionPerformed

    private void txtFechaCompraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFechaCompraActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFechaCompraActionPerformed

    private void jComboBoxProveedorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBoxProveedorActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBoxProveedorActionPerformed

    private void btnNuevoProveedorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoProveedorActionPerformed
        // TODO add your handling code here:
        abrirDialogNuevoProveedor();
    }//GEN-LAST:event_btnNuevoProveedorActionPerformed

    private void txtDireccionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDireccionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDireccionActionPerformed

    private void txtIdentificacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtIdentificacionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIdentificacionActionPerformed

    private void txtTotalesPagarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTotalesPagarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalesPagarActionPerformed

    private void txtTotalesIVAActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTotalesIVAActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalesIVAActionPerformed

    private void jComboBoxProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBoxProductoActionPerformed
        // TODO add your handling code here:
        cargarDatosProducto();
    }//GEN-LAST:event_jComboBoxProductoActionPerformed

    private void txtIVAActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtIVAActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIVAActionPerformed

    private void txtPrecioCompraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPrecioCompraActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPrecioCompraActionPerformed

    private void txtITotalesSubtotalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtITotalesSubtotalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtITotalesSubtotalActionPerformed

    private void txtICantidadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtICantidadActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtICantidadActionPerformed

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
    }//GEN-LAST:event_jReportesActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(GestionarCompras.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(GestionarCompras.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(GestionarCompras.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(GestionarCompras.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(()-> {
                new GestionarCompras().setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregar;
    private javax.swing.JButton btnDatosProductoQuitar;
    private javax.swing.JButton btnDetalleCompraQuitar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnNuevoProveedor;
    private javax.swing.JButton btnRegistrarCompra;
    private javax.swing.JButton btnVolverMenuPrincipal;
    private javax.swing.JMenuItem jAcercadelsistema;
    private javax.swing.JMenu jArchivo;
    private javax.swing.JMenu jAyuda;
    private javax.swing.JLabel jCantidad;
    private javax.swing.JLabel jCategoria;
    private javax.swing.JMenuItem jCerrarSeccion;
    private javax.swing.JComboBox<String> jComboBoxProducto;
    private javax.swing.JComboBox<String> jComboBoxProveedor;
    private javax.swing.JMenuItem jCompras;
    private javax.swing.JLabel jDatosProducto;
    private javax.swing.JLabel jDatosProveedor;
    private javax.swing.JLabel jDetalleCompra;
    private javax.swing.JLabel jDireccion;
    private javax.swing.JLabel jFechaCompra;
    private javax.swing.JMenuItem jGestionarProductos;
    private javax.swing.JMenuItem jGestionarProveedores;
    private javax.swing.JMenuItem jGestionarUsuarios;
    private javax.swing.JLabel jIVA;
    private javax.swing.JLabel jIdentificacion;
    private javax.swing.JMenuBar jMenuBar2;
    private javax.swing.JMenu jModulos;
    private javax.swing.JLabel jPrecioCompra;
    private javax.swing.JLabel jProducto;
    private javax.swing.JLabel jProveedor;
    private javax.swing.JMenuItem jReportes;
    private javax.swing.JMenuItem jSalirdelSistema;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel jSubtotal;
    private javax.swing.JTable jTableCompra;
    private javax.swing.JLabel jTelefono;
    private javax.swing.JLabel jTipoIdentificacion;
    private javax.swing.JLabel jTotales;
    private javax.swing.JLabel jTotalesIVA;
    private javax.swing.JLabel jTotalesPagar;
    private javax.swing.JLabel jTotalesSubtotal;
    private javax.swing.JMenuItem jVentas;
    private javax.swing.JLabel lblTituloGestionarProductos;
    private javax.swing.JTextField txtCategoria;
    private javax.swing.JTextField txtDireccion;
    private javax.swing.JTextField txtFechaCompra;
    private javax.swing.JTextField txtICantidad;
    private javax.swing.JTextField txtISubtotal;
    private javax.swing.JTextField txtITotalesSubtotal;
    private javax.swing.JTextField txtIVA;
    private javax.swing.JTextField txtIdentificacion;
    private javax.swing.JTextField txtPrecioCompra;
    private javax.swing.JTextField txtTelefono;
    private javax.swing.JTextField txtTipoIdentificacion;
    private javax.swing.JTextField txtTotalesIVA;
    private javax.swing.JTextField txtTotalesPagar;
    // End of variables declaration//GEN-END:variables
}
