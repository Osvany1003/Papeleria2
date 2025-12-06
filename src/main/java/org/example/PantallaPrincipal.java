package org.example;

import dao.ProductoDAO;
import dao.ReporteDAO; // Importamos el nuevo DAO
import dao.VentaDAO;
import modelos.DetalleVenta;
import modelos.Producto;
import modelos.Venta;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PantallaPrincipal extends JFrame {

    // --- Componentes Pestaña 1: Caja ---
    private JTextField txtBuscarProducto;
    private JPopupMenu popupSugerencias;
    private JTable tablaVentas;
    private DefaultTableModel modeloTablaVentas;
    private JLabel lblTotal;
    private JButton btnAgregar, btnCobrar, btnQuitarItem, btnCancelarTodo, btnCambiarCant;

    // --- Componentes Pestaña 2: Inventario ---
    private JTable tablaInventario;
    private DefaultTableModel modeloTablaInventario;
    private JTextField txtNombreInv, txtPrecioInv, txtCostoInv, txtStockInv;
    private JTextField txtBuscarInventario;
    private JButton btnGuardarInv, btnActualizarStock, btnEliminarInv;

    // --- Componentes Pestaña 3: Reportes (NUEVO) ---
    private JComboBox<String> cmbFiltroReporte;
    private JTable tablaReportes;
    private JLabel lblTotalReporte;
    private JButton btnRefrescarReporte;

    // Variables de lógica
    private Producto productoSeleccionadoActual = null;
    private ProductoDAO productoDAO = new ProductoDAO();
    private VentaDAO ventaDAO = new VentaDAO();
    private ReporteDAO reporteDAO = new ReporteDAO(); // Instancia del nuevo DAO

    public PantallaPrincipal() {
        initUI();
        iniciarLogica();
    }

    private void initUI() {
        setTitle("PAPELERIA PAPERAY");
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        tabbedPane.addTab("CAJA", crearPanelCaja());
        tabbedPane.addTab("CAJA", crearPanelInventario());
        tabbedPane.addTab("REPORTES", crearPanelReportes()); // Agregamos la pestaña

        add(tabbedPane, BorderLayout.CENTER);
    }

    // ... [PANEL CAJA - IGUAL QUE ANTES] ...
    private JPanel crearPanelCaja() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel panelTop = new JPanel(new BorderLayout(10, 0));
        JLabel lblBuscar = new JLabel("Buscar Producto:");
        lblBuscar.setFont(new Font("Segoe UI", Font.BOLD, 16));
        txtBuscarProducto = new JTextField();
        txtBuscarProducto.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        txtBuscarProducto.putClientProperty("JTextField.placeholderText", "Escribe nombre del producto");
        popupSugerencias = new JPopupMenu();
        popupSugerencias.setFocusable(false);
        btnAgregar = new JButton("Agregar");
        btnAgregar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnAgregar.setBackground(new Color(0, 120, 215));
        btnAgregar.setForeground(Color.WHITE);
        panelTop.add(lblBuscar, BorderLayout.WEST);
        panelTop.add(txtBuscarProducto, BorderLayout.CENTER);
        panelTop.add(btnAgregar, BorderLayout.EAST);
        panel.add(panelTop, BorderLayout.NORTH);

        String[] columnas = {"ID", "Producto", "Precio", "Cant.", "Subtotal"};
        modeloTablaVentas = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tablaVentas = new JTable(modeloTablaVentas);
        tablaVentas.setRowHeight(30);
        tablaVentas.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tablaVentas.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(new JScrollPane(tablaVentas), BorderLayout.CENTER);

        JPanel panelDerecho = new JPanel();
        panelDerecho.setLayout(new BoxLayout(panelDerecho, BoxLayout.Y_AXIS));
        panelDerecho.setPreferredSize(new Dimension(220, 0));
        panelDerecho.setBorder(BorderFactory.createTitledBorder("Acciones"));
        btnQuitarItem = new JButton("🗑️ Quitar Artículo");
        btnQuitarItem.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnQuitarItem.setMaximumSize(new Dimension(200, 40));
        btnCambiarCant = new JButton("🔢 Cambiar Cantidad");
        btnCambiarCant.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnCambiarCant.setMaximumSize(new Dimension(200, 40));
        btnCancelarTodo = new JButton("❌ Cancelar Venta");
        btnCancelarTodo.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnCancelarTodo.setMaximumSize(new Dimension(200, 40));
        btnCancelarTodo.setForeground(new Color(200, 50, 50));
        panelDerecho.add(Box.createVerticalStrut(20));
        panelDerecho.add(btnCambiarCant);
        panelDerecho.add(Box.createVerticalStrut(10));
        panelDerecho.add(btnQuitarItem);
        panelDerecho.add(Box.createVerticalStrut(10));
        panelDerecho.add(btnCancelarTodo);
        panelDerecho.add(Box.createVerticalGlue());
        lblTotal = new JLabel("$0.00");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblTotal.setForeground(new Color(0, 150, 0));
        lblTotal.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel lblTituloTotal = new JLabel("TOTAL A PAGAR");
        lblTituloTotal.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblTituloTotal.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnCobrar = new JButton("  COBRAR  ");
        btnCobrar.setFont(new Font("Segoe UI", Font.BOLD, 20));
        btnCobrar.setBackground(new Color(40, 167, 69));
        btnCobrar.setForeground(Color.WHITE);
        btnCobrar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnCobrar.setMaximumSize(new Dimension(200, 60));
        panelDerecho.add(lblTituloTotal);
        panelDerecho.add(lblTotal);
        panelDerecho.add(Box.createVerticalStrut(20));
        panelDerecho.add(btnCobrar);
        panelDerecho.add(Box.createVerticalStrut(20));
        panel.add(panelDerecho, BorderLayout.EAST);
        return panel;
    }

    // ... [PANEL INVENTARIO - IGUAL QUE ANTES] ...
    private JPanel crearPanelInventario() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel pnlFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlFiltro.add(new JLabel("Filtrar productos:"));
        txtBuscarInventario = new JTextField(30);
        pnlFiltro.add(txtBuscarInventario);
        panel.add(pnlFiltro, BorderLayout.NORTH);
        String[] columnasInv = {"ID", "Nombre", "Precio Venta", "Costo", "Stock"};
        modeloTablaInventario = new DefaultTableModel(columnasInv, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tablaInventario = new JTable(modeloTablaInventario);
        tablaInventario.setRowHeight(25);
        panel.add(new JScrollPane(tablaInventario), BorderLayout.CENTER);
        JPanel panelForm = new JPanel();
        panelForm.setLayout(new BoxLayout(panelForm, BoxLayout.Y_AXIS));
        panelForm.setPreferredSize(new Dimension(250, 0));
        panelForm.setBorder(BorderFactory.createTitledBorder("Gestión de Producto"));
        agregarCampoForm(panelForm, "Nombre del Producto:", txtNombreInv = new JTextField());
        agregarCampoForm(panelForm, "Precio Venta:", txtPrecioInv = new JTextField());
        agregarCampoForm(panelForm, "Costo:", txtCostoInv = new JTextField());
        agregarCampoForm(panelForm, "Stock Inicial:", txtStockInv = new JTextField());
        panelForm.add(Box.createVerticalStrut(15));
        btnGuardarInv = new JButton("💾 Guardar Nuevo");
        estilizarBoton(btnGuardarInv);
        panelForm.add(btnGuardarInv);
        panelForm.add(Box.createVerticalStrut(10));
        btnActualizarStock = new JButton("🔄 Sumar Stock");
        estilizarBoton(btnActualizarStock);
        panelForm.add(btnActualizarStock);
        panelForm.add(Box.createVerticalStrut(10));
        btnEliminarInv = new JButton("🗑️ Eliminar Producto");
        btnEliminarInv.setBackground(new Color(200, 50, 50));
        btnEliminarInv.setForeground(Color.WHITE);
        estilizarBoton(btnEliminarInv);
        panelForm.add(btnEliminarInv);
        panel.add(panelForm, BorderLayout.EAST);
        return panel;
    }

    // -------------------------------------------------------------------------
    //                          PANEL REPORTES (NUEVO)
    // -------------------------------------------------------------------------
    private JPanel crearPanelReportes() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Barra Superior: Filtros
        JPanel panelTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelTop.add(new JLabel("📅 Mostrar ventas de:"));

        String[] filtros = {"Hoy", "Ayer", "Últimos 7 Días", "Todo el Historial"};
        cmbFiltroReporte = new JComboBox<>(filtros);
        cmbFiltroReporte.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panelTop.add(cmbFiltroReporte);

        btnRefrescarReporte = new JButton("🔄 Actualizar");
        panelTop.add(btnRefrescarReporte);

        panel.add(panelTop, BorderLayout.NORTH);

        // Centro: Tabla de Reportes
        tablaReportes = new JTable(); // El modelo se asignará dinámicamente
        tablaReportes.setRowHeight(25);
        tablaReportes.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(new JScrollPane(tablaReportes), BorderLayout.CENTER);

        // Abajo: Totalizador
        JPanel panelBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        panelBottom.setBackground(new Color(12, 10, 10)); // Gris claro para resaltar

        JLabel lblTextoTotal = new JLabel("TOTAL VENDIDO EN ESTE PERIODO:");
        lblTextoTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));

        lblTotalReporte = new JLabel("$0.00");
        lblTotalReporte.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTotalReporte.setForeground(new Color(0, 100, 0)); // Verde oscuro

        panelBottom.add(lblTextoTotal);
        panelBottom.add(lblTotalReporte);
        panelBottom.setBorder(BorderFactory.createEtchedBorder());

        panel.add(panelBottom, BorderLayout.SOUTH);

        return panel;
    }

    private void agregarCampoForm(JPanel panel, String etiqueta, JTextField campo) {
        JLabel lbl = new JLabel(etiqueta);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lbl);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(campo);
        panel.add(Box.createVerticalStrut(5));
    }

    private void estilizarBoton(JButton btn) {
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    private void iniciarLogica() {
        cargarInventario();

        // LÓGICA DE CAJA
        txtBuscarProducto.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DOWN && popupSugerencias.isVisible()) {
                    popupSugerencias.requestFocusInWindow();
                    MenuElement[] elements = popupSugerencias.getSubElements();
                    if(elements.length > 0) {
                        MenuSelectionManager.defaultManager().setSelectedPath(new MenuElement[]{popupSugerencias, elements[0]});
                    }
                    return;
                }
                String texto = txtBuscarProducto.getText().trim();
                if (!texto.isEmpty() && e.getKeyCode() != KeyEvent.VK_ENTER) {
                    mostrarSugerencias(texto);
                } else {
                    popupSugerencias.setVisible(false);
                }
            }
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    popupSugerencias.setVisible(false);
                    agregarProductoVenta();
                }
            }
        });

        btnAgregar.addActionListener(e -> agregarProductoVenta());
        btnCobrar.addActionListener(e -> cobrarVenta());
        btnCancelarTodo.addActionListener(e -> {
            modeloTablaVentas.setRowCount(0);
            calcularTotal();
            txtBuscarProducto.requestFocus();
        });
        btnQuitarItem.addActionListener(e -> {
            int fila = tablaVentas.getSelectedRow();
            if (fila >= 0) {
                modeloTablaVentas.removeRow(fila);
                calcularTotal();
            } else {
                JOptionPane.showMessageDialog(this, "Selecciona un producto de la tabla para quitarlo.");
            }
        });
        btnCambiarCant.addActionListener(e -> modificarCantidad());

        // LÓGICA INVENTARIO
        btnGuardarInv.addActionListener(e -> guardarProducto());
        txtBuscarInventario.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filtrarInventario(txtBuscarInventario.getText());
            }
        });
        btnEliminarInv.addActionListener(e -> eliminarProductoInventario());

        // LÓGICA REPORTES (NUEVO)
        // Cargar reporte inicial (Hoy)
        cargarReporte();

        // Al cambiar el combo box, recargar
        cmbFiltroReporte.addActionListener(e -> cargarReporte());
        btnRefrescarReporte.addActionListener(e -> cargarReporte());
    }

    // --- MÉTODOS DE SOPORTE ---

    private void cargarReporte() {
        String filtro = (String) cmbFiltroReporte.getSelectedItem();
        // Pedir al DAO el modelo de tabla ya lleno
        DefaultTableModel modelo = reporteDAO.obtenerReporte(filtro);
        tablaReportes.setModel(modelo);

        // Calcular el total sumando la columna "Subtotal" (índice 5)
        double totalPeriodo = 0;
        for (int i = 0; i < modelo.getRowCount(); i++) {
            totalPeriodo += (double) modelo.getValueAt(i, 5); // 5 es la columna subtotal
        }
        lblTotalReporte.setText("$" + String.format("%.2f", totalPeriodo));
    }

    private void mostrarSugerencias(String texto) {
        popupSugerencias.removeAll();
        List<Producto> resultados = productoDAO.buscarPorNombre(texto);
        if (resultados.isEmpty()) return;
        for (Producto p : resultados) {
            JMenuItem item = new JMenuItem(p.getNombre() + " - $" + p.getPrecioVenta() + " (Stock: " + p.getStock() + ")");
            item.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            item.addActionListener(e -> {
                txtBuscarProducto.setText(p.getNombre());
                productoSeleccionadoActual = p;
                popupSugerencias.setVisible(false);
                txtBuscarProducto.requestFocus();
            });
            popupSugerencias.add(item);
        }
        popupSugerencias.show(txtBuscarProducto, 0, txtBuscarProducto.getHeight());
        txtBuscarProducto.requestFocus();
    }

    private void agregarProductoVenta() {
        Producto p = null;
        String texto = txtBuscarProducto.getText();
        if (productoSeleccionadoActual != null && texto.contains(productoSeleccionadoActual.getNombre())) {
            p = productoSeleccionadoActual;
        } else {
            try {
                int id = Integer.parseInt(texto);
                p = productoDAO.buscarPorId(id);
            } catch (NumberFormatException ex) {
                List<Producto> lista = productoDAO.buscarPorNombre(texto);
                if (!lista.isEmpty()) p = lista.get(0);
            }
        }
        if (p != null) {
            if (p.getStock() > 0) {
                agregarFilaVenta(p, 1);
                txtBuscarProducto.setText("");
                productoSeleccionadoActual = null;
                calcularTotal();
            } else {
                JOptionPane.showMessageDialog(this, "⚠️ Producto sin stock disponible.");
            }
        } else {
            JOptionPane.showMessageDialog(this, "❌ Producto no encontrado.");
        }
    }

    private void agregarFilaVenta(Producto p, int cantidad) {
        for (int i = 0; i < modeloTablaVentas.getRowCount(); i++) {
            int idEnTabla = (int) modeloTablaVentas.getValueAt(i, 0);
            if (idEnTabla == p.getId()) {
                int cantActual = (int) modeloTablaVentas.getValueAt(i, 3);
                modeloTablaVentas.setValueAt(cantActual + cantidad, i, 3);
                modeloTablaVentas.setValueAt((cantActual + cantidad) * p.getPrecioVenta(), i, 4);
                return;
            }
        }
        modeloTablaVentas.addRow(new Object[]{
                p.getId(), p.getNombre(), p.getPrecioVenta(), cantidad, p.getPrecioVenta() * cantidad
        });
    }

    private void modificarCantidad() {
        int fila = tablaVentas.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto primero.");
            return;
        }
        String input = JOptionPane.showInputDialog(this, "Nueva cantidad:", modeloTablaVentas.getValueAt(fila, 3));
        if (input != null) {
            try {
                int nuevaCant = Integer.parseInt(input);
                if (nuevaCant > 0) {
                    double precio = (double) modeloTablaVentas.getValueAt(fila, 2);
                    modeloTablaVentas.setValueAt(nuevaCant, fila, 3);
                    modeloTablaVentas.setValueAt(nuevaCant * precio, fila, 4);
                    calcularTotal();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Número inválido.");
            }
        }
    }

    private void calcularTotal() {
        double total = 0;
        for (int i = 0; i < modeloTablaVentas.getRowCount(); i++) {
            total += (double) modeloTablaVentas.getValueAt(i, 4);
        }
        lblTotal.setText("$" + String.format("%.2f", total));
    }

    private void cobrarVenta() {
        if (modeloTablaVentas.getRowCount() == 0) return;
        double totalVenta = 0;
        List<DetalleVenta> detalles = new ArrayList<>();
        for (int i = 0; i < modeloTablaVentas.getRowCount(); i++) {
            int idProd = (int) modeloTablaVentas.getValueAt(i, 0);
            double precio = (double) modeloTablaVentas.getValueAt(i, 2);
            int cantidad = (int) modeloTablaVentas.getValueAt(i, 3);
            double subtotal = (double) modeloTablaVentas.getValueAt(i, 4);
            totalVenta += subtotal;
            detalles.add(new DetalleVenta(idProd, cantidad, precio));
        }
        Venta nuevaVenta = new Venta(LocalDateTime.now(), totalVenta);
        if (ventaDAO.registrarVenta(nuevaVenta, detalles)) {
            JOptionPane.showMessageDialog(this, "✅ ¡Venta registrada!");
            modeloTablaVentas.setRowCount(0);
            lblTotal.setText("$0.00");
            cargarInventario();
            cargarReporte(); // Actualizar también la pestaña de reportes
        } else {
            JOptionPane.showMessageDialog(this, "❌ Error al registrar venta.");
        }
    }

    private void cargarInventario() {
        modeloTablaInventario.setRowCount(0);
        List<Producto> lista = productoDAO.obtenerTodos();
        for (Producto p : lista) {
            modeloTablaInventario.addRow(new Object[]{
                    p.getId(), p.getNombre(), p.getPrecioVenta(), p.getCosto(), p.getStock()
            });
        }
    }

    private void filtrarInventario(String query) {
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(modeloTablaInventario);
        tablaInventario.setRowSorter(sorter);
        if (query.trim().length() == 0) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + query));
        }
    }

    private void guardarProducto() {
        try {
            Producto nuevo = new Producto(0,
                    txtNombreInv.getText(),
                    Double.parseDouble(txtPrecioInv.getText()),
                    Double.parseDouble(txtCostoInv.getText()),
                    Integer.parseInt(txtStockInv.getText()));
            if (productoDAO.insertar(nuevo)) {
                JOptionPane.showMessageDialog(this, "Producto guardado.");
                txtNombreInv.setText(""); txtPrecioInv.setText("");
                txtCostoInv.setText(""); txtStockInv.setText("");
                cargarInventario();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Revisa los valores numéricos.");
        }
    }

    private void eliminarProductoInventario() {
        int fila = tablaInventario.getSelectedRow();
        if (fila >= 0) {
            int id = (int) tablaInventario.getValueAt(fila, 0);
            String nombre = (String) tablaInventario.getValueAt(fila, 1);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "¿Seguro que deseas eliminar '" + nombre + "'?",
                    "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (productoDAO.eliminar(id)) {
                    cargarInventario();
                } else {
                    JOptionPane.showMessageDialog(this, "Error al eliminar.");
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Selecciona un producto de la tabla.");
        }
    }
}