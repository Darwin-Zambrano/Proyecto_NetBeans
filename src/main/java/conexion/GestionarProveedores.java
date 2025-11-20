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

/**
 *
 * @author Lenovo
 */
public class GestionarProveedores extends javax.swing.JFrame {
    
    DefaultTableModel modelo = new DefaultTableModel();
    private int idProveedorSeleccionado = -1;
    
    public GestionarProveedores() {
        initComponents();
        setLocationRelativeTo(null);
        setTitle("Gestión de Proveedores");
        cargarTablaProveedores();
        agregarEventoSeleccionFila();
        
        btnEditarActualizar.setEnabled(false);
        btnEliminar.setEnabled(false);
    }
    
    private void cargarTablaProveedores() {
        modelo.setRowCount(0);
        modelo.setColumnCount(0);

        modelo.addColumn("ID");
        modelo.addColumn("Nombre");
        modelo.addColumn("Tipo Identificación");
        modelo.addColumn("Identificación");
        modelo.addColumn("Contacto");
        modelo.addColumn("Teléfono");
        modelo.addColumn("Dirección");

        try (Connection conn = Conexion.conectar()) {
            String sql = "SELECT * FROM proveedores ORDER BY id";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Object[] fila = {
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("tipo_identificacion"),
                    rs.getString("identificacion"),
                    rs.getString("contacto"),
                    rs.getString("telefono"),
                    rs.getString("direccion")
                };
                modelo.addRow(fila);
            }

            jTable2.setModel(modelo);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar proveedores: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void agregarProveedor() {
        String nombre = txtApellidosNombres.getText().trim();
        String tipoId = jComboBoxTipoIdentificacion.getSelectedItem().toString();
        String identificacion = txtIdentificacion.getText().trim();
        String contacto = txtContacto.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String direccion = txtDireccion.getText().trim();

        if (nombre.isEmpty() || identificacion.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe llenar todos los campos obligatorios.");
            return;
        }

        try (Connection conn = Conexion.conectar()) {
            
            // Verificar si la identificación ya existe
            String verificarSQL = "SELECT COUNT(*) FROM proveedores WHERE identificacion = ?";
            PreparedStatement psVerificar = conn.prepareStatement(verificarSQL);
            psVerificar.setString(1, identificacion);
            ResultSet rsVerificar = psVerificar.executeQuery();
            rsVerificar.next();
            if (rsVerificar.getInt(1) > 0) {
                JOptionPane.showMessageDialog(this, "La identificación ingresada ya está registrada.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        
            String sql = "INSERT INTO proveedores(nombre, tipo_identificacion, identificacion, contacto, telefono, direccion) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nombre);
            ps.setString(2, tipoId);
            ps.setString(3, identificacion);
            ps.setString(4, contacto);
            ps.setString(5, telefono);
            ps.setString(6, direccion);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Proveedor agregado correctamente.");
            limpiarCampos();
            cargarTablaProveedores();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al agregar proveedor: " + e.getMessage());
        }
    }

    private void editarProveedor() {
        if (idProveedorSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un proveedor de la tabla para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String nombre = txtApellidosNombres.getText().trim();
        String tipoId = jComboBoxTipoIdentificacion.getSelectedItem().toString();
        String identificacion = txtIdentificacion.getText().trim();
        String contacto = txtContacto.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String direccion = txtDireccion.getText().trim();

        if (nombre.isEmpty() || identificacion.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe llenar todos los campos obligatorios.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
            // Validación del teléfono
            if (!telefono.matches("\\d{7,10}")) {
            JOptionPane.showMessageDialog(this, "Ingrese un teléfono válido (solo números, de 7 a 10 dígitos).");
            return;
        }

    try (Connection conn = Conexion.conectar()) {
        String sql = "UPDATE proveedores SET nombre=?, tipo_identificacion=?, identificacion=?, contacto=?, telefono=?, direccion=? WHERE id=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, nombre);
        ps.setString(2, tipoId);
        ps.setString(3, identificacion);
        ps.setString(4, contacto);
        ps.setString(5, telefono);
        ps.setString(6, direccion);
        ps.setInt(7, idProveedorSeleccionado);
        ps.executeUpdate();

        JOptionPane.showMessageDialog(this, "Proveedor actualizado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        limpiarCampos();
        cargarTablaProveedores();
        idProveedorSeleccionado = -1; // Resetear selección
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al editar proveedor: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarProveedor() {
        if (idProveedorSeleccionado == -1) {
        JOptionPane.showMessageDialog(this, "Seleccione un proveedor para eliminar.");
        return;
        }
        
        int confirmacion = JOptionPane.showConfirmDialog(this, 
        "¿Seguro que desea eliminar este proveedor?", 
        "Confirmar eliminación", 
        JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
            try (Connection conn = Conexion.conectar()) {
                String sql = "DELETE FROM proveedores WHERE id = ?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, idProveedorSeleccionado);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Proveedor eliminado correctamente.");
                cargarTablaProveedores();
                limpiarCampos(); // Limpia todos los campos visualmente
                idProveedorSeleccionado = -1; //Reinicia la variable de selección
            } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al eliminar proveedor: " + e.getMessage());
            }
        }
    }

    private void limpiarCampos() {
        txtApellidosNombres.setText("");
        txtIdentificacion.setText("");
        txtContacto.setText("");
        txtTelefono.setText("");
        txtDireccion.setText("");
        jComboBoxTipoIdentificacion.setSelectedIndex(0);
        
        idProveedorSeleccionado = -1;
        jTable2.clearSelection();
        
        // Desactivar botones de edición y eliminación
        btnEditarActualizar.setEnabled(false);
        btnEliminar.setEnabled(false);
    }
    
    private void agregarEventoSeleccionFila() {
    jTable2.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent evt) {
            int fila = jTable2.getSelectedRow();
            if (fila >= 0) {
                idProveedorSeleccionado = Integer.parseInt(jTable2.getValueAt(fila, 0).toString());
                txtApellidosNombres.setText(jTable2.getValueAt(fila, 1).toString());
                jComboBoxTipoIdentificacion.setSelectedItem(jTable2.getValueAt(fila, 2).toString());
                txtIdentificacion.setText(jTable2.getValueAt(fila, 3).toString());
                txtContacto.setText(jTable2.getValueAt(fila, 4).toString());
                txtTelefono.setText(jTable2.getValueAt(fila, 5).toString());
                txtDireccion.setText(jTable2.getValueAt(fila, 6).toString());
                
                // Activa los botones al seleccionar una fila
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
        lblTituloGestionarProveedores = new javax.swing.JLabel();
        jTipoIdentificacion = new javax.swing.JLabel();
        jApellidosNombre = new javax.swing.JLabel();
        jTelefono = new javax.swing.JLabel();
        jIdentificacion = new javax.swing.JLabel();
        jContacto = new javax.swing.JLabel();
        jDireccion = new javax.swing.JLabel();
        jComboBoxTipoIdentificacion = new javax.swing.JComboBox<>();
        txtApellidosNombres = new javax.swing.JTextField();
        txtIdentificacion = new javax.swing.JTextField();
        txtContacto = new javax.swing.JTextField();
        txtTelefono = new javax.swing.JTextField();
        txtDireccion = new javax.swing.JTextField();
        btnAgregar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnEditarActualizar = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        btnVolverMenuPrincipal = new javax.swing.JButton();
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

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblTituloGestionarProveedores.setFont(new java.awt.Font("Arial", 1, 20)); // NOI18N
        lblTituloGestionarProveedores.setForeground(new java.awt.Color(25, 45, 100));
        lblTituloGestionarProveedores.setText("Gestionar Proveedores");

        jTipoIdentificacion.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jTipoIdentificacion.setText("Tipo de Identificación:");

        jApellidosNombre.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jApellidosNombre.setText("Apellidos y Nombres:");

        jTelefono.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jTelefono.setText("Teléfono:");

        jIdentificacion.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jIdentificacion.setText("Identificación:");

        jContacto.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jContacto.setText("Contacto:");

        jDireccion.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jDireccion.setText("Dirección:");

        jComboBoxTipoIdentificacion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "CEDULA", "RUC" }));
        jComboBoxTipoIdentificacion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBoxTipoIdentificacionActionPerformed(evt);
            }
        });

        txtApellidosNombres.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtApellidosNombres.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtApellidosNombresActionPerformed(evt);
            }
        });

        txtIdentificacion.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtIdentificacion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtIdentificacionActionPerformed(evt);
            }
        });

        txtContacto.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtContacto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtContactoActionPerformed(evt);
            }
        });

        txtTelefono.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtTelefono.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTelefonoActionPerformed(evt);
            }
        });

        txtDireccion.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtDireccion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDireccionActionPerformed(evt);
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

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        jScrollPane2.setViewportView(jTable2);

        btnVolverMenuPrincipal.setBackground(new java.awt.Color(25, 45, 100));
        btnVolverMenuPrincipal.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnVolverMenuPrincipal.setForeground(new java.awt.Color(255, 255, 255));
        btnVolverMenuPrincipal.setText("Volver al menú principal");
        btnVolverMenuPrincipal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverMenuPrincipalActionPerformed(evt);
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
                    .addGroup(layout.createSequentialGroup()
                        .addGap(159, 159, 159)
                        .addComponent(lblTituloGestionarProveedores))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jDireccion)
                                    .addComponent(jTelefono))
                                .addGap(87, 87, 87)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jContacto))
                                    .addComponent(txtDireccion)))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(jTipoIdentificacion)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jComboBoxTipoIdentificacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 53, Short.MAX_VALUE)
                                .addComponent(jIdentificacion)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtIdentificacion, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(jApellidosNombre)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtApellidosNombres))
                            .addComponent(btnVolverMenuPrincipal, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(txtContacto, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(47, 47, 47)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnAgregar)
                                .addGap(18, 18, 18)
                                .addComponent(btnEditarActualizar)
                                .addGap(18, 18, 18)
                                .addComponent(btnEliminar)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnLimpiar))
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(22, 32, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblTituloGestionarProveedores)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTipoIdentificacion)
                    .addComponent(jIdentificacion)
                    .addComponent(jComboBoxTipoIdentificacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtIdentificacion, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jApellidosNombre)
                    .addComponent(txtApellidosNombres, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jTelefono)
                        .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jContacto))
                    .addComponent(txtContacto, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addComponent(jDireccion))
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnLimpiar)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnAgregar)
                        .addComponent(btnEditarActualizar)
                        .addComponent(btnEliminar)))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnVolverMenuPrincipal)
                .addContainerGap(15, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtApellidosNombresActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtApellidosNombresActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtApellidosNombresActionPerformed

    private void txtIdentificacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtIdentificacionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIdentificacionActionPerformed

    private void txtContactoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtContactoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtContactoActionPerformed

    private void txtTelefonoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTelefonoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTelefonoActionPerformed

    private void txtDireccionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDireccionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDireccionActionPerformed

    private void btnAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarActionPerformed
        // TODO add your handling code here:
        agregarProveedor();
    }//GEN-LAST:event_btnAgregarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        // TODO add your handling code here:
        limpiarCampos();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        // TODO add your handling code here:
        eliminarProveedor();
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnEditarActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActualizarActionPerformed
        // TODO add your handling code here:
        editarProveedor();
    }//GEN-LAST:event_btnEditarActualizarActionPerformed

    private void btnVolverMenuPrincipalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverMenuPrincipalActionPerformed
        // TODO add your handling code here:
        new Principal().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnVolverMenuPrincipalActionPerformed

    private void jComboBoxTipoIdentificacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBoxTipoIdentificacionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBoxTipoIdentificacionActionPerformed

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
                new GestionarProveedores().setVisible(true);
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
    private javax.swing.JLabel jApellidosNombre;
    private javax.swing.JMenu jArchivo;
    private javax.swing.JMenu jAyuda;
    private javax.swing.JMenuItem jCerrarSeccion;
    private javax.swing.JComboBox<String> jComboBoxTipoIdentificacion;
    private javax.swing.JMenuItem jCompras;
    private javax.swing.JLabel jContacto;
    private javax.swing.JLabel jDireccion;
    private javax.swing.JMenuItem jGestionarProductos;
    private javax.swing.JMenuItem jGestionarProveedores;
    private javax.swing.JMenuItem jGestionarUsuarios;
    private javax.swing.JLabel jIdentificacion;
    private javax.swing.JMenuBar jMenuBar2;
    private javax.swing.JMenu jModulos;
    private javax.swing.JMenuItem jReportes;
    private javax.swing.JMenuItem jSalirdelSistema;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JLabel jTelefono;
    private javax.swing.JLabel jTipoIdentificacion;
    private javax.swing.JMenuItem jVentas;
    private javax.swing.JLabel lblTituloGestionarProveedores;
    private javax.swing.JTextField txtApellidosNombres;
    private javax.swing.JTextField txtContacto;
    private javax.swing.JTextField txtDireccion;
    private javax.swing.JTextField txtIdentificacion;
    private javax.swing.JTextField txtTelefono;
    // End of variables declaration//GEN-END:variables
}
