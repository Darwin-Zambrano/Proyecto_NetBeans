/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class GestionarProductos extends javax.swing.JFrame {
    
    DefaultTableModel modelo = new DefaultTableModel();
    private int idProductoSeleccionado = -1;
    
    public GestionarProductos() {
        initComponents();
        setLocationRelativeTo(null);
        setTitle("Gestión de Productos");
        
        configurarComboEstado();
        configurarComboIVA();
        cargarCategorias();
        cargarProveedores();
        cargarTablaProductos();
        agregarEventoSeleccionFilaProductos();
        
        txtFechaRegistro.setEditable(false);
        txtFechaRegistro.setText(java.time.LocalDate.now().toString());
        
        btnEditarActualizar.setEnabled(false);
        btnEliminar.setEnabled(false);
    }
    
    private void cargarTablaProductos() {
        // Limpiar el modelo antes de volver a llenarlo
        modelo.setRowCount(0);
        modelo.setColumnCount(0);

        // Crear columnas
        modelo.addColumn("ID");
        modelo.addColumn("Nombre");
        modelo.addColumn("Descripción");
        modelo.addColumn("Precio");
        modelo.addColumn("Stock Actual");
        modelo.addColumn("Stock Máximo Permitido");
        modelo.addColumn("Proveedor");
        modelo.addColumn("Categoría");
        modelo.addColumn("Fecha Registro");
        modelo.addColumn("Estado");
        modelo.addColumn("IVA");

        try (Connection conn = Conexion.conectar()) {
            String sql = "SELECT * FROM productos ORDER BY id";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Object[] fila = {
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("descripcion"),
                    rs.getBigDecimal("precio"),
                    rs.getInt("stock"),
                    rs.getInt("stock_maximo"),
                    rs.getInt("id_proveedor"),
                    rs.getString("categoria"),
                    rs.getDate("fecha_registro"),
                    rs.getString("estado"),
                    rs.getBigDecimal("iva")
                };
                modelo.addRow(fila);
            }

            jTableProductos.setModel(modelo); // <-- usa la tabla de productos
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error al cargar productos: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    private void cargarCategorias() {
        jComboBoxCategoria.removeAllItems();
        jComboBoxCategoria.addItem("SELECCIONE");
        String[] categorias = {
            "Electrónica", "Hogar", "Alimentos", "Ropa",
            "Juguetes", "Belleza", "Herramientas",
            "Deportes", "Computación", "Automotriz"
        };
        
        for (String cat : categorias) {
            jComboBoxCategoria.addItem(cat);
        }
    }
    
    private void configurarComboIVA() {
        jComboBoxIVA.removeAllItems();
        jComboBoxIVA.addItem("SELECCIONE");
        jComboBoxIVA.addItem("0%");
        jComboBoxIVA.addItem("12%");
        jComboBoxIVA.addItem("15%");
    }
    
    private void configurarComboEstado() {
        jComboBoxEstado.removeAllItems();
        jComboBoxEstado.addItem("SELECCIONE");
        jComboBoxEstado.addItem("ACTIVO");
        jComboBoxEstado.addItem("INACTIVO");
    }
    
    private void seleccionarItemCombo(javax.swing.JComboBox<String> combo, String valor) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).startsWith(valor)) {
                combo.setSelectedIndex(i);
                return;
            }
            if (combo.getItemAt(i).equals(valor)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private double convertirIVA(String ivaTexto) {
        if (ivaTexto == null || ivaTexto.equals("SELECCIONE")) {
        return -1; // para validar luego
        }

        ivaTexto = ivaTexto.replace("%", "").trim();

        try {
            return Double.parseDouble(ivaTexto);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
    
    private boolean validarCampos() {
        if (txtINombreProducto.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese el nombre del producto");
            return false;
        }
        
        if (txtDescripcion.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese una descripción del producto");
            return false;
        }

        if (txtPrecio.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese el precio");
            return false;
        }

        try {
            Double.parseDouble(txtPrecio.getText().trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Precio inválido.");
        return false;
        }

        int stock;
        try {
            stock = Integer.parseInt(txtStock.getText().trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Stock inválido.");
            return false;
        }
        
        int stockMaximo;
        try {
            stockMaximo = Integer.parseInt(txtStockMaximo.getText().trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "El stock máximo es inválido.");
            return false;
        }

        if (stockMaximo > 1000) {
            JOptionPane.showMessageDialog(this, "El stock máximo no puede superar 1000.");
            return false;
        }

        // Validaciones de combos
        if (jComboBoxProveedor.getSelectedItem() == null ||
            jComboBoxProveedor.getSelectedItem().toString().equals("SELECCIONE")) {
            JOptionPane.showMessageDialog(this, "Seleccione un proveedor.");
            return false;
        }

        if (jComboBoxCategoria.getSelectedItem() == null ||
            jComboBoxCategoria.getSelectedItem().toString().equals("SELECCIONE")) {
            JOptionPane.showMessageDialog(this, "Seleccione una categoría.");
            return false;
        }

        if (jComboBoxEstado.getSelectedItem() == null ||
            jComboBoxEstado.getSelectedItem().toString().equals("SELECCIONE")) {
            JOptionPane.showMessageDialog(this, "Seleccione un estado.");
            return false;
        }

        if (jComboBoxIVA.getSelectedItem() == null ||
            jComboBoxIVA.getSelectedItem().toString().equals("SELECCIONE")) {
            JOptionPane.showMessageDialog(this, "Seleccione un IVA.");
            return false;
        }

        return true;
    }
    
    private boolean existeProductoDuplicado(int id, String nombre, String descripcion, double precio, int stock,int stock_maximo,
        int proveedor, String categoria, String estado, double iva) {

        try (Connection conn = Conexion.conectar()) {

            String sql = "SELECT id FROM productos WHERE nombre = ? AND descripcion = ? AND precio = ? " +
                         "AND stock = ? AND stock_maximo = ? AND id_proveedor = ? AND categoria = ? AND estado = ? AND iva = ?";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nombre);
            ps.setString(2, descripcion);
            ps.setDouble(3, precio);
            ps.setInt(4, stock);
            ps.setInt(5, stock_maximo);
            ps.setInt(6, proveedor);
            ps.setString(7, categoria);
            ps.setString(8, estado);
            ps.setDouble(9, iva);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int idEncontrado = rs.getInt("id");

                // Si ES editar → permitir solo si el ID encontrado es el mismo
                if (id != -1 && idEncontrado == id) {
                    return false; // No es duplicado al editar si es el mismo registro
                }

                return true; // Duplicado
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al verificar duplicado: " + e.getMessage());
        }

        return false;
    }


    private int obtenerIdProveedor() {
        String seleccionado = jComboBoxProveedor.getSelectedItem().toString();

        if (seleccionado.equals("SELECCIONE")) {
            return -1;
        }

        return Integer.parseInt(seleccionado.split(" - ")[0]);
    }

    private void cargarProveedores() {
        jComboBoxProveedor.removeAllItems();
        jComboBoxProveedor.addItem("SELECCIONE");
        
        try (Connection conn = Conexion.conectar()) {
            String sql = "SELECT id, identificacion, nombre FROM proveedores ORDER BY nombre ASC";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                String ident = rs.getString("identificacion");
                String nombre = rs.getString("nombre");

                jComboBoxProveedor.addItem(id + " - " + ident + " - " + nombre);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error cargando proveedores: " + e.getMessage());
        }
    }
    
    private void agregarProducto() {

        if (!validarCampos()) return;

        String nombre = txtINombreProducto.getText().trim();
        String descripcion = txtDescripcion.getText().trim();
        double precio = Double.parseDouble(txtPrecio.getText().trim());
        int stock = Integer.parseInt(txtStock.getText().trim());
        int stock_maximo = Integer.parseInt(txtStockMaximo.getText().trim());
        String categoria = jComboBoxCategoria.getSelectedItem().toString();
        String estado = jComboBoxEstado.getSelectedItem().toString();
        int proveedor = obtenerIdProveedor();
        double iva = convertirIVA(jComboBoxIVA.getSelectedItem().toString());

        // Duplicado
        if (existeProductoDuplicado(-1, nombre, descripcion, precio, stock, stock_maximo, proveedor, categoria, estado, iva)) {
            JOptionPane.showMessageDialog(this, "Este producto ya existe con los mismos datos.");
            return;
        }

        try (Connection conn = Conexion.conectar()) {

            String sql = "INSERT INTO productos(nombre, descripcion, precio, stock, stock_maximo, id_proveedor, categoria, estado, iva) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, nombre);
            ps.setString(2, descripcion);
            ps.setDouble(3, precio);
            ps.setInt(4, stock);
            ps.setInt(5, stock_maximo);
            ps.setInt(6, proveedor);
            ps.setString(7, categoria);
            ps.setString(8, estado);
            ps.setDouble(9, iva);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Producto agregado correctamente.");

            limpiarCampos();
            cargarTablaProductos();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al agregar producto: " + e.getMessage());
        }
    }

    private void editarProducto() {

        if (idProductoSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto.");
            return;
        }

        if (!validarCampos()) return;

        String nombre = txtINombreProducto.getText().trim();
        String descripcion = txtDescripcion.getText().trim();
        double precio = Double.parseDouble(txtPrecio.getText().trim());
        int stock = Integer.parseInt(txtStock.getText().trim());
        int stock_maximo = Integer.parseInt(txtStockMaximo.getText().trim());
        String categoria = jComboBoxCategoria.getSelectedItem().toString();
        String estado = jComboBoxEstado.getSelectedItem().toString();
        int proveedor = obtenerIdProveedor();
        double iva = convertirIVA(jComboBoxIVA.getSelectedItem().toString());

        // Verificar duplicado
        if (existeProductoDuplicado(idProductoSeleccionado, nombre, descripcion, precio, stock, stock_maximo,
                                    proveedor, categoria, estado, iva)) {
            JOptionPane.showMessageDialog(this, "No se puede actualizar. Otro producto posee los mismos datos.");
            return;
        }

        try (Connection conn = Conexion.conectar()) {

            String sql = "UPDATE productos SET nombre=?, descripcion=?, precio=?, stock=?, stock_maximo=?, id_proveedor=?, categoria=?, estado=?, iva=? " +
                         "WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, nombre);
            ps.setString(2, descripcion);
            ps.setDouble(3, precio);
            ps.setInt(4, stock);
            ps.setInt(5, stock_maximo);
            ps.setInt(6, proveedor);
            ps.setString(7, categoria);
            ps.setString(8, estado);
            ps.setDouble(9, iva);
            ps.setInt(10, idProductoSeleccionado);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Producto actualizado correctamente.");

            limpiarCampos();
            cargarTablaProductos();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al editar producto: " + e.getMessage());
        }
    }

    private void eliminarProducto() {
        if (idProductoSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto para eliminar.");
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(this, 
        "¿Seguro que desea eliminar este producto?", 
        "Confirmar eliminación", 
        JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
            try (Connection conn = Conexion.conectar()) {
                String sql = "DELETE FROM productos WHERE id=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, idProductoSeleccionado);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Producto eliminado correctamente.");
                
                limpiarCampos(); // Limpia todos los campos visualmente
                cargarTablaProductos();
                idProductoSeleccionado = -1; //Reinicia la variable de selección
                
            } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al eliminar producto: " + e.getMessage());
            }
        }
    }

    private void limpiarCampos() {
        txtINombreProducto.setText("");
        txtDescripcion.setText("");
        txtPrecio.setText("");
        txtStock.setText("");
        txtStockMaximo.setText("");
        txtFechaRegistro.setText("");
        jComboBoxProveedor.setSelectedIndex(0);
        jComboBoxCategoria.setSelectedIndex(0);
        jComboBoxEstado.setSelectedIndex(0);
        jComboBoxIVA.setSelectedIndex(0);
        idProductoSeleccionado = -1;
        jTableProductos.clearSelection();
        
        // Desactivar botones de edición y eliminación
        btnEditarActualizar.setEnabled(false);
        btnEliminar.setEnabled(false);
    }
    
    private void agregarEventoSeleccionFilaProductos() {
        jTableProductos.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {

                int fila = jTableProductos.getSelectedRow();
                if (fila >= 0) {

                    idProductoSeleccionado = Integer.parseInt(jTableProductos.getValueAt(fila, 0).toString());

                    txtINombreProducto.setText(jTableProductos.getValueAt(fila, 1).toString());
                    txtDescripcion.setText(jTableProductos.getValueAt(fila, 2).toString());
                    txtPrecio.setText(jTableProductos.getValueAt(fila, 3).toString());
                    txtStock.setText(jTableProductos.getValueAt(fila, 4).toString());
                    txtStockMaximo.setText(jTableProductos.getValueAt(fila, 5).toString());

                    String idProv = jTableProductos.getValueAt(fila, 6).toString();
                    seleccionarItemCombo(jComboBoxProveedor, idProv);
                    
                    String categoria = jTableProductos.getValueAt(fila, 7).toString();
                    seleccionarItemCombo(jComboBoxCategoria, categoria);
                    
                    txtFechaRegistro.setText(jTableProductos.getValueAt(fila, 8).toString());
                    
                    String estado = jTableProductos.getValueAt(fila, 9).toString();
                    seleccionarItemCombo(jComboBoxEstado, estado);
                    
                    String iva = jTableProductos.getValueAt(fila, 10).toString();
                    seleccionarItemCombo(jComboBoxIVA, iva.replace(".00", "") + "%");
                    
                    btnEditarActualizar.setEnabled(true);
                    btnEliminar.setEnabled(true);
                }
            }
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        txtStock1 = new javax.swing.JTextField();
        lblTituloGestionarProductos = new javax.swing.JLabel();
        jNombreProducto = new javax.swing.JLabel();
        jDescripcion = new javax.swing.JLabel();
        jPrecio = new javax.swing.JLabel();
        jCategoria = new javax.swing.JLabel();
        jEstado = new javax.swing.JLabel();
        jStock = new javax.swing.JLabel();
        jComboBoxEstado = new javax.swing.JComboBox<>();
        txtDescripcion = new javax.swing.JTextField();
        txtPrecio = new javax.swing.JTextField();
        txtStock = new javax.swing.JTextField();
        btnAgregar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnEditarActualizar = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTableProductos = new javax.swing.JTable();
        btnVolverMenuPrincipal = new javax.swing.JButton();
        txtINombreProducto = new javax.swing.JTextField();
        jIVA = new javax.swing.JLabel();
        jComboBoxCategoria = new javax.swing.JComboBox<>();
        jFechaRegistro = new javax.swing.JLabel();
        txtFechaRegistro = new javax.swing.JTextField();
        jProveedor = new javax.swing.JLabel();
        jComboBoxProveedor = new javax.swing.JComboBox<>();
        jComboBoxIVA = new javax.swing.JComboBox<>();
        jStockMaximo = new javax.swing.JLabel();
        txtStockMaximo = new javax.swing.JTextField();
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

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        txtStock1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtStock1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtStock1ActionPerformed(evt);
            }
        });

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblTituloGestionarProductos.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        lblTituloGestionarProductos.setForeground(new java.awt.Color(25, 45, 100));
        lblTituloGestionarProductos.setText("Gestionar Productos");

        jNombreProducto.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jNombreProducto.setText("Nombre de Producto:");

        jDescripcion.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jDescripcion.setText("Descripción:");

        jPrecio.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jPrecio.setText("Precio:");

        jCategoria.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jCategoria.setText("Categoría:");

        jEstado.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jEstado.setText("Estado:");

        jStock.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jStock.setText("Stock Actual:");

        jComboBoxEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "ACTIVO", "INACTIVO" }));
        jComboBoxEstado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBoxEstadoActionPerformed(evt);
            }
        });

        txtDescripcion.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtDescripcion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDescripcionActionPerformed(evt);
            }
        });

        txtPrecio.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtPrecio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtPrecioActionPerformed(evt);
            }
        });

        txtStock.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtStock.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtStockActionPerformed(evt);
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

        btnEliminar.setBackground(new java.awt.Color(25, 45, 100));
        btnEliminar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnEliminar.setForeground(new java.awt.Color(255, 255, 255));
        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });

        btnEditarActualizar.setBackground(new java.awt.Color(25, 45, 100));
        btnEditarActualizar.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnEditarActualizar.setForeground(new java.awt.Color(255, 255, 255));
        btnEditarActualizar.setText("Editar/Actualizar");
        btnEditarActualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditarActualizarActionPerformed(evt);
            }
        });

        jTableProductos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        jScrollPane2.setViewportView(jTableProductos);

        btnVolverMenuPrincipal.setBackground(new java.awt.Color(25, 45, 100));
        btnVolverMenuPrincipal.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnVolverMenuPrincipal.setForeground(new java.awt.Color(255, 255, 255));
        btnVolverMenuPrincipal.setText("Volver al menú principal");
        btnVolverMenuPrincipal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverMenuPrincipalActionPerformed(evt);
            }
        });

        txtINombreProducto.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtINombreProducto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtINombreProductoActionPerformed(evt);
            }
        });

        jIVA.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jIVA.setText("IVA:");

        jComboBoxCategoria.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBoxCategoriaActionPerformed(evt);
            }
        });

        jFechaRegistro.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jFechaRegistro.setText("Fecha de registro:");

        txtFechaRegistro.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtFechaRegistro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtFechaRegistroActionPerformed(evt);
            }
        });

        jProveedor.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jProveedor.setText("Proveedor:");

        jComboBoxProveedor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBoxProveedorActionPerformed(evt);
            }
        });

        jComboBoxIVA.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "0%", "12%", "15%" }));
        jComboBoxIVA.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBoxIVAActionPerformed(evt);
            }
        });

        jStockMaximo.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jStockMaximo.setText("Stock Máximo:");

        txtStockMaximo.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtStockMaximo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtStockMaximoActionPerformed(evt);
            }
        });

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
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnVolverMenuPrincipal))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jDescripcion, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(jNombreProducto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(txtINombreProducto, javax.swing.GroupLayout.DEFAULT_SIZE, 116, Short.MAX_VALUE)
                                            .addComponent(txtDescripcion))
                                        .addGap(16, 16, 16))
                                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                                .addComponent(jStock, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(txtStock))
                                            .addGroup(layout.createSequentialGroup()
                                                .addComponent(jPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                        .addGap(0, 0, Short.MAX_VALUE)))
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jIVA, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jCategoria)
                                            .addComponent(jEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGap(67, 67, 67)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jComboBoxCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jComboBoxEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jComboBoxIVA, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jFechaRegistro)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(txtFechaRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE))))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jProveedor, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jComboBoxProveedor, javax.swing.GroupLayout.PREFERRED_SIZE, 385, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jStockMaximo, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtStockMaximo, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(40, 40, 40)
                                .addComponent(btnAgregar)
                                .addGap(18, 18, 18)
                                .addComponent(btnEditarActualizar)
                                .addGap(32, 32, 32)
                                .addComponent(btnEliminar)
                                .addGap(18, 18, 18)
                                .addComponent(btnLimpiar)))))
                .addGap(30, 30, 30))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(lblTituloGestionarProductos)
                .addGap(197, 197, 197))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTituloGestionarProductos)
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jNombreProducto)
                            .addComponent(txtINombreProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jDescripcion)
                            .addComponent(txtDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(1, 1, 1)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jCategoria)
                            .addComponent(jComboBoxCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jIVA)
                            .addComponent(jComboBoxIVA, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jEstado)
                                .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jPrecio))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jComboBoxEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(jFechaRegistro)
                                        .addComponent(txtStock, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jStock))
                                    .addComponent(txtFechaRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))))))
                .addGap(6, 6, 6)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jStockMaximo)
                    .addComponent(txtStockMaximo, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jProveedor)
                    .addComponent(jComboBoxProveedor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAgregar)
                    .addComponent(btnEditarActualizar)
                    .addComponent(btnEliminar)
                    .addComponent(btnLimpiar))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnVolverMenuPrincipal)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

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

    private void txtDescripcionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDescripcionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDescripcionActionPerformed

    private void txtPrecioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPrecioActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPrecioActionPerformed

    private void txtStockActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtStockActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtStockActionPerformed

    private void btnAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarActionPerformed
        // TODO add your handling code here:
        agregarProducto();
    }//GEN-LAST:event_btnAgregarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        // TODO add your handling code here:
        limpiarCampos();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        // TODO add your handling code here:
        eliminarProducto();
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnEditarActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActualizarActionPerformed
        // TODO add your handling code here:
        editarProducto();
    }//GEN-LAST:event_btnEditarActualizarActionPerformed

    private void btnVolverMenuPrincipalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverMenuPrincipalActionPerformed
        // TODO add your handling code here:
        new Principal().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnVolverMenuPrincipalActionPerformed

    private void jComboBoxEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBoxEstadoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBoxEstadoActionPerformed

    private void txtINombreProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtINombreProductoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtINombreProductoActionPerformed

    private void jComboBoxCategoriaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBoxCategoriaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBoxCategoriaActionPerformed

    private void jGestionarProductosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jGestionarProductosActionPerformed
        // TODO add your handling code here:
        new GestionarProductos().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jGestionarProductosActionPerformed

    private void txtFechaRegistroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFechaRegistroActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFechaRegistroActionPerformed

    private void txtStock1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtStock1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtStock1ActionPerformed

    private void jComboBoxProveedorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBoxProveedorActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBoxProveedorActionPerformed

    private void jComboBoxIVAActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBoxIVAActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBoxIVAActionPerformed

    private void txtStockMaximoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtStockMaximoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtStockMaximoActionPerformed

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
            java.util.logging.Logger.getLogger(GestionarProveedores.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(GestionarProveedores.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(GestionarProveedores.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(GestionarProveedores.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new GestionarProductos().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregar;
    private javax.swing.JButton btnEditarActualizar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnVolverMenuPrincipal;
    private javax.swing.JMenuItem jAcercadelsistema;
    private javax.swing.JMenu jArchivo;
    private javax.swing.JMenu jAyuda;
    private javax.swing.JLabel jCategoria;
    private javax.swing.JMenuItem jCerrarSeccion;
    private javax.swing.JComboBox<String> jComboBoxCategoria;
    private javax.swing.JComboBox<String> jComboBoxEstado;
    private javax.swing.JComboBox<String> jComboBoxIVA;
    private javax.swing.JComboBox<String> jComboBoxProveedor;
    private javax.swing.JMenuItem jCompras;
    private javax.swing.JLabel jDescripcion;
    private javax.swing.JLabel jEstado;
    private javax.swing.JLabel jFechaRegistro;
    private javax.swing.JMenuItem jGestionarProductos;
    private javax.swing.JMenuItem jGestionarProveedores;
    private javax.swing.JMenuItem jGestionarUsuarios;
    private javax.swing.JLabel jIVA;
    private javax.swing.JMenuBar jMenuBar2;
    private javax.swing.JMenu jModulos;
    private javax.swing.JLabel jNombreProducto;
    private javax.swing.JLabel jPrecio;
    private javax.swing.JLabel jProveedor;
    private javax.swing.JMenuItem jReportes;
    private javax.swing.JMenuItem jSalirdelSistema;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel jStock;
    private javax.swing.JLabel jStockMaximo;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTableProductos;
    private javax.swing.JMenuItem jVentas;
    private javax.swing.JLabel lblTituloGestionarProductos;
    private javax.swing.JTextField txtDescripcion;
    private javax.swing.JTextField txtFechaRegistro;
    private javax.swing.JTextField txtINombreProducto;
    private javax.swing.JTextField txtPrecio;
    private javax.swing.JTextField txtStock;
    private javax.swing.JTextField txtStock1;
    private javax.swing.JTextField txtStockMaximo;
    // End of variables declaration//GEN-END:variables
}
