/*
 * Ventana creada con el diseñador de NetBeans (JFrame Form).
 * Abra FrmReportes.java en NetBeans y use la pestaña "Design" para editarla.
 */
package gui;

import clases.DetallePaquete;
import clases.DetallePedido;
import clases.DetallePrenda;
import clases.Empleado;
import clases.Insumo;
import clases.Pedido;
import clases.Prenda;
import clases.Tela;
import gestion.Sistema;
import java.time.LocalDate;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import utilitario.Fechas;
import utilitario.Util;

/**
 * RF08 - Reportes gerenciales (calculados recorriendo los arreglos de objetos).
 */
public class FrmReportes extends javax.swing.JFrame {

    private DefaultTableModel modelo;
    private LocalDate desde;
    private LocalDate hasta;

    /**
     * Creates new form FrmReportes
     */
    public FrmReportes() {
        initComponents();
        modelo = Util.crearModelo(new String[0]);
        tblDatos.setModel(modelo);
        cboReporte.setModel(new DefaultComboBoxModel<>(new String[]{
            "1. Producción por modelo, talla y color",
            "2. Consumo de tela, merma y defectuosas por pedido",
            "3. Telas e insumos debajo del stock mínimo",
            "4. Productividad del personal",
            "5. Ingresos y margen por tipo"}));
        txtDesde.setText(Fechas.formatear(LocalDate.now().withDayOfMonth(1)));
        txtHasta.setText(Fechas.formatear(LocalDate.now().plusMonths(2)));
        generar();
    }

    private void generar() {
        desde = Fechas.convertir(txtDesde.getText());
        hasta = Fechas.convertir(txtHasta.getText());
        if (desde == null || hasta == null) {
            JOptionPane.showMessageDialog(this, "Las fechas deben tener formato dd/mm/aaaa.");
            return;
        }
        modelo.setRowCount(0);
        int opcion = cboReporte.getSelectedIndex();
        if (opcion == 0) reporteProduccion();
        else if (opcion == 1) reporteConsumo();
        else if (opcion == 2) reporteStockMinimo();
        else if (opcion == 3) reporteProductividad();
        else reporteIngresos();
    }

    private boolean enRango(LocalDate fecha) {
        return fecha != null && !fecha.isBefore(desde) && !fecha.isAfter(hasta);
    }

    private String d(double valor) {
        return Util.dinero(valor);
    }

    // ---------- 1. Producción por modelo, talla y color ----------
    // Se agrupa con arreglos paralelos (sin colecciones)
    private String[] modelos = new String[500];
    private String[] tallas = new String[500];
    private String[] colores = new String[500];
    private int[] cantidades = new int[500];
    private int filas;

    private void acumular(String mod, String talla, String color, int cant) {
        for (int i = 0; i < filas; i++) {
            if (modelos[i].equals(mod) && tallas[i].equals(talla) && colores[i].equals(color)) {
                cantidades[i] += cant;
                return;
            }
        }
        modelos[filas] = mod;
        tallas[filas] = talla;
        colores[filas] = color;
        cantidades[filas] = cant;
        filas++;
    }

    private void reporteProduccion() {
        modelo.setColumnIdentifiers(new String[]{"Modelo", "Talla", "Color", "Cantidad"});
        filas = 0;
        for (int i = 0; i < Sistema.pedidos.getTotal(); i++) {
            Pedido p = Sistema.pedidos.get(i);
            if (p.getEstado().equals(Pedido.CANCELADO) || !enRango(p.getFechaRegistro())) continue;
            for (int j = 0; j < p.getNumDetalles(); j++) {
                DetallePedido det = p.getDetalle(j);
                if (det instanceof DetallePrenda) {
                    DetallePrenda dp = (DetallePrenda) det;
                    acumular(dp.getPrenda().getNombre(), Prenda.TALLAS[dp.getTalla()], dp.getTela().getColor(),
                            dp.getCantidad());
                } else if (det instanceof DetallePaquete) {
                    DetallePaquete dk = (DetallePaquete) det;
                    for (int k = 0; k < dk.getPaquete().getNumPrendas(); k++) {
                        acumular(dk.getPaquete().getPrenda(k).getNombre(), Prenda.TALLAS[dk.getTalla()],
                                dk.getColor(), dk.getCantidad());
                    }
                }
            }
        }
        int total = 0;
        for (int i = 0; i < filas; i++) {
            modelo.addRow(new Object[]{modelos[i], tallas[i], colores[i], cantidades[i]});
            total += cantidades[i];
        }
        modelo.addRow(new Object[]{"TOTAL", "", "", total});
        lblNota.setText("Pedidos no cancelados registrados en el rango de fechas.");
    }

    // ---------- 2. Consumo de tela, merma y defectuosas ----------
    private void reporteConsumo() {
        modelo.setColumnIdentifiers(new String[]{"Pedido", "Cliente", "Estado", "Tela usada (m)",
                "Merma (m)", "Total consumido (m)", "Defectuosas"});
        double tUsada = 0, tMerma = 0;
        int tDef = 0;
        for (int i = 0; i < Sistema.pedidos.getTotal(); i++) {
            Pedido p = Sistema.pedidos.get(i);
            if (p.getMetrosTela() == 0 || !enRango(p.getFechaRegistro())) continue; // aún no se cortó
            modelo.addRow(new Object[]{p.getNumero(), p.getCliente().getNombres(), p.getEstado(),
                    d(p.getMetrosTela()), d(p.getMetrosMerma()), d(p.getMetrosTela() + p.getMetrosMerma()),
                    p.getTotalDefectuosos()});
            tUsada += p.getMetrosTela();
            tMerma += p.getMetrosMerma();
            tDef += p.getTotalDefectuosos();
        }
        modelo.addRow(new Object[]{"TOTAL", "", "", d(tUsada), d(tMerma), d(tUsada + tMerma), tDef});
        lblNota.setText("Solo pedidos que ya pasaron por el corte (registrados en el rango).");
    }

    // ---------- 3. Stock mínimo ----------
    private void reporteStockMinimo() {
        modelo.setColumnIdentifiers(new String[]{"Tipo", "Código", "Descripción", "Stock", "Mínimo", "Faltante"});
        int cuenta = 0;
        for (int i = 0; i < Sistema.telas.getTotal(); i++) {
            Tela t = Sistema.telas.get(i);
            if (t.estaBajoMinimo()) {
                modelo.addRow(new Object[]{"Tela (m)", t.getCodigo(), t.getDescripcion(), d(t.getMetrosStock()),
                        d(t.getStockMinimo()), d(t.getStockMinimo() - t.getMetrosStock())});
                cuenta++;
            }
        }
        for (int i = 0; i < Sistema.insumos.getTotal(); i++) {
            Insumo ins = Sistema.insumos.get(i);
            if (ins.estaBajoMinimo()) {
                modelo.addRow(new Object[]{"Insumo (und)", ins.getCodigo(), ins.getNombre(), ins.getStock(),
                        ins.getStockMinimo(), ins.getStockMinimo() - ins.getStock()});
                cuenta++;
            }
        }
        modelo.addRow(new Object[]{"TOTAL", cuenta + " ítems", "", "", "", ""});
        lblNota.setText("Situación actual del inventario (no depende del rango de fechas).");
    }

    // ---------- 4. Productividad ----------
    private void reporteProductividad() {
        modelo.setColumnIdentifiers(new String[]{"Empleado", "Rol", "Pedidos vendidos", "Monto vendido S/",
                "Pedidos atendidos", "Entregados a tiempo"});
        int tVend = 0, tAtend = 0, tTiempo = 0;
        double tMonto = 0;
        for (int i = 0; i < Sistema.empleados.getTotal(); i++) {
            Empleado e = Sistema.empleados.get(i);
            if (e.getRol().equals(Empleado.ADMINISTRADOR)) continue;
            int vendidos = 0, atendidos = 0, aTiempo = 0;
            double monto = 0;
            for (int j = 0; j < Sistema.pedidos.getTotal(); j++) {
                Pedido p = Sistema.pedidos.get(j);
                if (p.getEstado().equals(Pedido.CANCELADO)) continue;
                if (p.getEjecutivo().getDocumento().equals(e.getDocumento())) {
                    vendidos++;
                    monto += p.getTotal();
                }
                if (p.getJefeProduccion() != null && p.getJefeProduccion().getDocumento().equals(e.getDocumento())) {
                    atendidos++;
                    if (p.entregadoATiempo()) aTiempo++;
                }
            }
            boolean esVentas = e.getRol().equals(Empleado.EJECUTIVO_VENTAS);
            modelo.addRow(new Object[]{e.getNombreCompleto(), e.getRol(),
                    esVentas ? vendidos : "-", esVentas ? d(monto) : "-",
                    esVentas ? "-" : atendidos, esVentas ? "-" : aTiempo});
            tVend += vendidos;
            tMonto += monto;
            tAtend += atendidos;
            tTiempo += aTiempo;
        }
        modelo.addRow(new Object[]{"TOTAL", "", tVend, d(tMonto), tAtend, tTiempo});
        lblNota.setText("Pedidos no cancelados. «A tiempo» = despachado hasta la fecha de entrega solicitada.");
    }

    // ---------- 5. Ingresos y margen ----------
    private void reporteIngresos() {
        modelo.setColumnIdentifiers(new String[]{"Concepto", "Ingresos S/", "Costo de producción S/",
                "Margen S/", "Margen %"});
        String[] categorias = {"Polo", "Jean", "Casaca", "Servicios de acabado", "Paquetes promocionales"};
        double[] ingresos = new double[categorias.length];
        double[] costos = new double[categorias.length];
        double descuentos = 0;
        for (int i = 0; i < Sistema.pedidos.getTotal(); i++) {
            Pedido p = Sistema.pedidos.get(i);
            if (!p.getEstado().equals(Pedido.ENTREGADO) || !enRango(p.getFechaDespacho())) continue;
            descuentos += p.getDescuento();
            for (int j = 0; j < p.getNumDetalles(); j++) {
                DetallePedido det = p.getDetalle(j);
                for (int k = 0; k < categorias.length; k++) {
                    if (categorias[k].equals(det.getCategoria())) {   // polimorfismo
                        ingresos[k] += det.getSubtotal();
                        costos[k] += det.getCostoProduccion();
                    }
                }
            }
        }
        double tIng = 0, tCos = 0;
        for (int k = 0; k < categorias.length; k++) {
            agregarFilaMargen(categorias[k], ingresos[k], costos[k]);
            tIng += ingresos[k];
            tCos += costos[k];
        }
        agregarFilaMargen("(-) Descuentos a clientes", descuentos == 0 ? 0 : -descuentos, 0);
        agregarFilaMargen("TOTAL (sin IGV)", tIng - descuentos, tCos);
        lblNota.setText("Pedidos entregados (fecha de despacho) en el rango. Ingresos sin IGV.");
    }

    private void agregarFilaMargen(String concepto, double ingreso, double costo) {
        double margen = ingreso - costo;
        String porcentaje = ingreso > 0 ? String.format("%.1f%%", margen * 100 / ingreso) : "-";
        modelo.addRow(new Object[]{concepto, d(ingreso), d(costo), d(margen), porcentaje});
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        cboReporte = new javax.swing.JComboBox<>();
        lblDesde = new javax.swing.JLabel();
        txtDesde = new javax.swing.JTextField();
        lblHasta = new javax.swing.JLabel();
        txtHasta = new javax.swing.JTextField();
        btnGenerar = new javax.swing.JButton();
        spTabla = new javax.swing.JScrollPane();
        tblDatos = new javax.swing.JTable();
        lblNota = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle(".: Reportes Gerenciales :.");
        setResizable(false);

        lblDesde.setText("Desde:");

        lblHasta.setText("Hasta:");

        btnGenerar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/reporte.png"))); // NOI18N
        btnGenerar.setText("Generar");
        btnGenerar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGenerarActionPerformed(evt);
            }
        });

        spTabla.setViewportView(tblDatos);

        lblNota.setText(" ");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(cboReporte, javax.swing.GroupLayout.PREFERRED_SIZE, 340, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(365, 365, 365)
                .addComponent(lblDesde, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(412, 412, 412)
                .addComponent(txtDesde, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(525, 525, 525)
                .addComponent(lblHasta, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(570, 570, 570)
                .addComponent(txtHasta, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(685, 685, 685)
                .addComponent(btnGenerar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(spTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 980, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblNota, javax.swing.GroupLayout.PREFERRED_SIZE, 980, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(cboReporte, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblDesde, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(txtDesde, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblHasta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(txtHasta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(btnGenerar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(52, 52, 52)
                .addComponent(spTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 330, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(392, 392, 392)
                .addComponent(lblNota, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnGenerarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGenerarActionPerformed
        generar();
    }//GEN-LAST:event_btnGenerarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnGenerar;
    private javax.swing.JComboBox<String> cboReporte;
    private javax.swing.JLabel lblDesde;
    private javax.swing.JLabel lblHasta;
    private javax.swing.JLabel lblNota;
    private javax.swing.JScrollPane spTabla;
    private javax.swing.JTable tblDatos;
    private javax.swing.JTextField txtDesde;
    private javax.swing.JTextField txtHasta;
    // End of variables declaration//GEN-END:variables
}
