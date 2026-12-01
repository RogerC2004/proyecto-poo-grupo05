/*
 * Ventana creada con el diseñador de NetBeans (JFrame Form).
 * Abra FrmRegistrarPedido.java en NetBeans y use la pestaña "Design" para editarla.
 */
package gui;

import clases.Cliente;
import clases.DetallePaquete;
import clases.DetallePedido;
import clases.DetallePrenda;
import clases.DetalleServicio;
import clases.Paquete;
import clases.Pedido;
import clases.Prenda;
import clases.ServicioAcabado;
import clases.Tela;
import gestion.Sistema;
import java.time.LocalDate;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import utilitario.Fechas;
import utilitario.Util;

/**
 * RF05 - Registro de Pedidos de Producción (Ejecutivo de Ventas).
 */
public class FrmRegistrarPedido extends javax.swing.JFrame {

    private DefaultTableModel modelo;
    private Pedido pedido; // pedido que se está armando

    /**
     * Creates new form FrmRegistrarPedido
     */
    public FrmRegistrarPedido() {
        initComponents();
        modelo = Util.crearModelo(new String[]{"Concepto", "Cantidad", "Prendas", "P. Unit S/", "Subtotal S/"});
        tblDatos.setModel(modelo);
        cboColor.setModel(new DefaultComboBoxModel<>(Sistema.telas.getColores()));
        cboTalla.setModel(new DefaultComboBoxModel<>(Prenda.TALLAS));
        nuevoPedido(); // primero se crea el pedido (los combos lo usan al cambiar)
        for (int i = 0; i < Sistema.clientes.getTotal(); i++) {
            cboCliente.addItem(Sistema.clientes.get(i));
        }
        cboTipoItem.setModel(new DefaultComboBoxModel<>(new String[]{"Prenda", "Servicio de acabado", "Paquete promocional"}));
        cargarItems();
        actualizarResumen();
    }

    private void nuevoPedido() {
        pedido = new Pedido(Sistema.usuarioActual);
        txtFechaEntrega.setText(Fechas.formatear(LocalDate.now().plusDays(14)));
        txtCantidad.setText("");
        listarDetalles();
    }

    // Llena el combo según el tipo elegido (solo modelos Activos)
    private void cargarItems() {
        cboItem.removeAllItems();
        int tipo = cboTipoItem.getSelectedIndex();
        if (tipo == 0) {
            for (int i = 0; i < Sistema.prendas.getTotal(); i++) {
                if (Sistema.prendas.get(i).isActivo()) {
                    cboItem.addItem(Sistema.prendas.get(i));
                }
            }
        } else if (tipo == 1) {
            for (int i = 0; i < Sistema.servicios.getTotal(); i++) {
                cboItem.addItem(Sistema.servicios.get(i));
            }
        } else if (tipo == 2) {
            for (int i = 0; i < Sistema.paquetes.getTotal(); i++) {
                cboItem.addItem(Sistema.paquetes.get(i));
            }
        }
        // El servicio no tiene color ni talla
        cboColor.setEnabled(tipo != 1);
        cboTalla.setEnabled(tipo != 1);
    }

    private void agregarDetalle() {
        Object item = cboItem.getSelectedItem();
        if (item == null) {
            Util.error(this, "Seleccione un producto o servicio.");
            return;
        }
        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException e) {
            Util.error(this, "La cantidad debe ser un número entero.");
            return;
        }
        if (cantidad <= 0) {
            Util.error(this, "La cantidad debe ser mayor que cero.");
            return;
        }
        String color = (String) cboColor.getSelectedItem();
        int talla = cboTalla.getSelectedIndex();
        DetallePedido d;

        if (item instanceof Prenda) {
            Prenda prenda = (Prenda) item;
            Tela tela = Sistema.telas.buscarPorTipoColor(prenda.getTipoTela(), color);
            if (tela == null) {
                Util.error(this, "No existe la tela " + prenda.getTipoTela() + " en color " + color + ".");
                return;
            }
            d = new DetallePrenda(prenda, tela, talla, cantidad);
        } else if (item instanceof ServicioAcabado) {
            d = new DetalleServicio((ServicioAcabado) item, cantidad);
        } else {
            Paquete paquete = (Paquete) item;
            Tela[] telas = new Tela[paquete.getNumPrendas()];
            for (int i = 0; i < paquete.getNumPrendas(); i++) {
                String tipoTela = paquete.getPrenda(i).getTipoTela();
                telas[i] = Sistema.telas.buscarPorTipoColor(tipoTela, color);
                if (telas[i] == null) {
                    Util.error(this, "El paquete necesita la tela " + tipoTela + " en color " + color + " y no existe.");
                    return;
                }
            }
            d = new DetallePaquete(paquete, telas, talla, color, cantidad);
        }

        if (!pedido.agregarDetalle(d)) {
            Util.error(this, "El pedido alcanzó el máximo de detalles.");
            return;
        }
        txtCantidad.setText("");
        listarDetalles();
    }

    private void listarDetalles() {
        modelo.setRowCount(0);
        for (int i = 0; i < pedido.getNumDetalles(); i++) {
            DetallePedido d = pedido.getDetalle(i);
            modelo.addRow(new Object[]{d.getConcepto(), d.getCantidad(), d.getCantidadPrendas(),
                Util.dinero(d.getPrecioUnitario()), Util.dinero(d.getSubtotal())});
        }
        actualizarResumen();
    }

    private void actualizarResumen() {
        pedido.setCliente((Cliente) cboCliente.getSelectedItem());
        lblResumen.setText(String.format("<html>Prendas: <b>%d</b> &nbsp; Descuento: S/ %.2f &nbsp; "
                + "Subtotal: S/ %.2f &nbsp; IGV: S/ %.2f &nbsp; <b>Total: S/ %.2f</b></html>",
                pedido.getTotalPrendas(), pedido.getDescuento(), pedido.getValorVenta(),
                pedido.getIgv(), pedido.getTotal()));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlPedido = new javax.swing.JPanel();
        lblCliente = new javax.swing.JLabel();
        cboCliente = new javax.swing.JComboBox<>();
        lblFechaEntrega = new javax.swing.JLabel();
        txtFechaEntrega = new javax.swing.JTextField();
        pnlDetalle = new javax.swing.JPanel();
        lblTipoItem = new javax.swing.JLabel();
        lblItem = new javax.swing.JLabel();
        lblColor = new javax.swing.JLabel();
        lblTalla = new javax.swing.JLabel();
        lblCantidad = new javax.swing.JLabel();
        cboTipoItem = new javax.swing.JComboBox<>();
        cboItem = new javax.swing.JComboBox<>();
        cboColor = new javax.swing.JComboBox<>();
        cboTalla = new javax.swing.JComboBox<>();
        txtCantidad = new javax.swing.JTextField();
        btnAgregar = new javax.swing.JButton();
        spTabla = new javax.swing.JScrollPane();
        tblDatos = new javax.swing.JTable();
        lblResumen = new javax.swing.JLabel();
        btnQuitar = new javax.swing.JButton();
        btnStock = new javax.swing.JButton();
        btnRegistrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle(".: Registrar Pedido de Producción :.");
        setResizable(false);

        pnlPedido.setBorder(javax.swing.BorderFactory.createTitledBorder("Datos del pedido"));
        lblCliente.setText("Cliente:");

        cboCliente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboClienteActionPerformed(evt);
            }
        });

        lblFechaEntrega.setText("Fecha de entrega (dd/mm/aaaa):");

        javax.swing.GroupLayout pnlPedidoLayout = new javax.swing.GroupLayout(pnlPedido);
        pnlPedido.setLayout(pnlPedidoLayout);
        pnlPedidoLayout.setHorizontalGroup(
            pnlPedidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPedidoLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlPedidoLayout.createSequentialGroup()
                .addGap(80, 80, 80)
                .addComponent(cboCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 430, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlPedidoLayout.createSequentialGroup()
                .addGap(535, 535, 535)
                .addComponent(lblFechaEntrega, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlPedidoLayout.createSequentialGroup()
                .addGap(750, 750, 750)
                .addComponent(txtFechaEntrega, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );
        pnlPedidoLayout.setVerticalGroup(
            pnlPedidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPedidoLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlPedidoLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(cboCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlPedidoLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblFechaEntrega, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlPedidoLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(txtFechaEntrega, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );

        pnlDetalle.setBorder(javax.swing.BorderFactory.createTitledBorder("Agregar detalle"));
        lblTipoItem.setText("Tipo:");

        lblItem.setText("Producto / servicio:");

        lblColor.setText("Color:");

        lblTalla.setText("Talla:");

        lblCantidad.setText("Cantidad (prendas o kits):");

        cboTipoItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboTipoItemActionPerformed(evt);
            }
        });

        btnAgregar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/agregar.png"))); // NOI18N
        btnAgregar.setText("Agregar");
        btnAgregar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAgregarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlDetalleLayout = new javax.swing.GroupLayout(pnlDetalle);
        pnlDetalle.setLayout(pnlDetalleLayout);
        pnlDetalleLayout.setHorizontalGroup(
            pnlDetalleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblTipoItem, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(195, 195, 195)
                .addComponent(lblItem, javax.swing.GroupLayout.PREFERRED_SIZE, 330, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(535, 535, 535)
                .addComponent(lblColor, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(675, 675, 675)
                .addComponent(lblTalla, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(765, 765, 765)
                .addComponent(lblCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(cboTipoItem, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(195, 195, 195)
                .addComponent(cboItem, javax.swing.GroupLayout.PREFERRED_SIZE, 330, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(535, 535, 535)
                .addComponent(cboColor, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(675, 675, 675)
                .addComponent(cboTalla, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(765, 765, 765)
                .addComponent(txtCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(860, 860, 860)
                .addComponent(btnAgregar, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );
        pnlDetalleLayout.setVerticalGroup(
            pnlDetalleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addComponent(lblTipoItem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addComponent(lblItem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addComponent(lblColor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addComponent(lblTalla, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addComponent(lblCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(cboTipoItem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(cboItem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(cboColor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(cboTalla, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(txtCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDetalleLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(btnAgregar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );

        spTabla.setViewportView(tblDatos);

        lblResumen.setText("Resumen");

        btnQuitar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/eliminar.png"))); // NOI18N
        btnQuitar.setText("Quitar detalle");
        btnQuitar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQuitarActionPerformed(evt);
            }
        });

        btnStock.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/buscar.png"))); // NOI18N
        btnStock.setText("Consultar stock de telas");
        btnStock.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnStockActionPerformed(evt);
            }
        });

        btnRegistrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/carrito.png"))); // NOI18N
        btnRegistrar.setText("Registrar pedido");
        btnRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(pnlPedido, javax.swing.GroupLayout.PREFERRED_SIZE, 1000, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(pnlDetalle, javax.swing.GroupLayout.PREFERRED_SIZE, 1000, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(spTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 1000, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblResumen, javax.swing.GroupLayout.PREFERRED_SIZE, 1000, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(392, 392, 392)
                .addComponent(btnQuitar, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(572, 572, 572)
                .addComponent(btnStock, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(812, 812, 812)
                .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(pnlPedido, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(97, 97, 97)
                .addComponent(pnlDetalle, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(207, 207, 207)
                .addComponent(spTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(470, 470, 470)
                .addComponent(lblResumen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(500, 500, 500)
                .addComponent(btnQuitar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(500, 500, 500)
                .addComponent(btnStock, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(500, 500, 500)
                .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cboClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboClienteActionPerformed
        if (pedido != null) {
            actualizarResumen();
        }
    }//GEN-LAST:event_cboClienteActionPerformed

    private void cboTipoItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboTipoItemActionPerformed
        cargarItems();
    }//GEN-LAST:event_cboTipoItemActionPerformed

    private void btnAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarActionPerformed
        agregarDetalle();
    }//GEN-LAST:event_btnAgregarActionPerformed

    private void btnQuitarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuitarActionPerformed
        int fila = tblDatos.getSelectedRow();
        if (fila < 0) {
            Util.error(this, "Seleccione un detalle de la tabla.");
            return;
        }
        pedido.quitarDetalle(fila);
        listarDetalles();
    }//GEN-LAST:event_btnQuitarActionPerformed

    private void btnStockActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStockActionPerformed
        FrmConsultaStock frm = new FrmConsultaStock();
        frm.setLocationRelativeTo(null);
        frm.setVisible(true);
    }//GEN-LAST:event_btnStockActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        Cliente cliente = (Cliente) cboCliente.getSelectedItem();
        if (cliente == null) {
            Util.error(this, "Debe registrar primero un cliente.");
            return;
        }
        LocalDate fecha = Fechas.convertir(txtFechaEntrega.getText());
        if (fecha == null) {
            Util.error(this, "La fecha de entrega debe tener el formato dd/mm/aaaa.");
            return;
        }
        pedido.setCliente(cliente);
        pedido.setFechaEntrega(fecha);
        String error = Sistema.pedidos.registrarPedido(pedido);
        if (error != null) {
            JOptionPane.showMessageDialog(this, "Pedido rechazado:\n" + error, "Pedido rechazado",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this, String.format("Pedido N° %d registrado en estado «%s».%nTotal: S/ %.2f",
                pedido.getNumero(), pedido.getEstado(), pedido.getTotal()));
        nuevoPedido();
    }//GEN-LAST:event_btnRegistrarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregar;
    private javax.swing.JButton btnQuitar;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JButton btnStock;
    private javax.swing.JComboBox<Object> cboCliente;
    private javax.swing.JComboBox<String> cboColor;
    private javax.swing.JComboBox<Object> cboItem;
    private javax.swing.JComboBox<String> cboTalla;
    private javax.swing.JComboBox<String> cboTipoItem;
    private javax.swing.JLabel lblCantidad;
    private javax.swing.JLabel lblCliente;
    private javax.swing.JLabel lblColor;
    private javax.swing.JLabel lblFechaEntrega;
    private javax.swing.JLabel lblItem;
    private javax.swing.JLabel lblResumen;
    private javax.swing.JLabel lblTalla;
    private javax.swing.JLabel lblTipoItem;
    private javax.swing.JPanel pnlDetalle;
    private javax.swing.JPanel pnlPedido;
    private javax.swing.JScrollPane spTabla;
    private javax.swing.JTable tblDatos;
    private javax.swing.JTextField txtCantidad;
    private javax.swing.JTextField txtFechaEntrega;
    // End of variables declaration//GEN-END:variables
}
