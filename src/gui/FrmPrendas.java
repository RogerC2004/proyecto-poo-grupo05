/*
 * Ventana creada con el diseñador de NetBeans (JFrame Form).
 * Abra FrmPrendas.java en NetBeans y use la pestaña "Design" para editarla.
 */
package gui;

import gestion.Sistema;
import javax.swing.table.DefaultTableModel;
import utilitario.Util;
import clases.Casaca;
import clases.Insumo;
import clases.Jean;
import clases.Polo;
import clases.Prenda;
import javax.swing.DefaultComboBoxModel;

/**
 * RF02 - Gestión de Modelos de Prendas (solo Administrador).
 */
public class FrmPrendas extends javax.swing.JFrame {

    private DefaultTableModel modelo;

    /**
     * Creates new form FrmPrendas
     */
    public FrmPrendas() {
        initComponents();
        modelo = Util.crearModelo(new String[]{"Código", "Nombre", "Tipo", "Tela principal", "Consumo M (m)", "Precio S/", "Costo prod. M S/", "Estado"});
        tblDatos.setModel(modelo);
        cboTipo.setModel(new DefaultComboBoxModel<>(new String[]{"Polo", "Jean", "Casaca"}));
        cboTela.setModel(new DefaultComboBoxModel<>(Sistema.telas.getTipos()));
        cboEstado.setModel(new DefaultComboBoxModel<>(new String[]{Prenda.ACTIVO, Prenda.DESCONTINUADO}));
        cboInsumo.addItem("(ninguno)");
        for (int i = 0; i < Sistema.insumos.getTotal(); i++) {
            cboInsumo.addItem(Sistema.insumos.get(i));
        }
        txtCantInsumo.setText("1");
        habilitarCostosExtra();
        listar();
    }

    // Solo el Jean tiene lavado; solo la Casaca tiene forro y avíos
    private void habilitarCostosExtra() {
        String tipo = (String) cboTipo.getSelectedItem();
        if (tipo == null) {
            return;
        }
        txtLavadoForro.setEnabled(!tipo.equals("Polo"));
        txtAvios.setEnabled(tipo.equals("Casaca"));
        if (tipo.equals("Polo")) {
            txtLavadoForro.setText("0");
        }
        if (!tipo.equals("Casaca")) {
            txtAvios.setText("0");
        }
    }

    private Prenda leerFormulario() {
        if (Util.hayVacios(txtCodigo, txtNombre, txtS, txtM, txtL, txtXL, txtTiempo, txtPrecio, txtCostura)
                || cboTela.getSelectedItem() == null) {
            Util.error(this, "Complete todos los campos obligatorios.");
            return null;
        }
        double[] consumo = {Util.leerDouble(txtS), Util.leerDouble(txtM), Util.leerDouble(txtL), Util.leerDouble(txtXL)};
        double precio = Util.leerDouble(txtPrecio);
        double costura = Util.leerDouble(txtCostura);
        double extra1 = Util.texto(txtLavadoForro).isEmpty() ? 0 : Util.leerDouble(txtLavadoForro);
        double extra2 = Util.texto(txtAvios).isEmpty() ? 0 : Util.leerDouble(txtAvios);
        int tiempo = Util.leerEntero(txtTiempo);
        int cantInsumo = Util.leerEntero(txtCantInsumo);
        for (double c : consumo) {
            if (c <= 0) {
                Util.error(this, "El consumo de tela debe ser mayor que cero.");
                return null;
            }
        }
        if (precio <= 0 || costura < 0 || extra1 < 0 || extra2 < 0 || tiempo <= 0 || cantInsumo < 0) {
            Util.error(this, "Precio, costos y tiempo deben ser valores positivos.");
            return null;
        }
        String codInsumo = "";
        if (cboInsumo.getSelectedItem() instanceof Insumo) {
            codInsumo = ((Insumo) cboInsumo.getSelectedItem()).getCodigo();
        }
        String codigo = Util.texto(txtCodigo);
        String nombre = Util.texto(txtNombre);
        String tela = (String) cboTela.getSelectedItem();
        String estado = (String) cboEstado.getSelectedItem();
        String tipo = (String) cboTipo.getSelectedItem();
        if (tipo.equals("Jean")) {
            return new Jean(codigo, nombre, tela, consumo, tiempo, precio, costura,
                    extra1, codInsumo, cantInsumo, estado);
        } else if (tipo.equals("Casaca")) {
            return new Casaca(codigo, nombre, tela, consumo, tiempo, precio, costura,
                    extra1, extra2, codInsumo, cantInsumo, estado);
        }
        return new Polo(codigo, nombre, tela, consumo, tiempo, precio, costura, codInsumo, cantInsumo, estado);
    }

    private void registrar() {
        Prenda p = leerFormulario();
        if (p != null) {
            resultado(Sistema.prendas.registrar(p), "Modelo registrado.");
        }
    }

    private void actualizar() {
        Prenda p = leerFormulario();
        if (p != null) {
            resultado(Sistema.prendas.actualizar(p), "Modelo actualizado.");
        }
    }

    private void eliminar() {
        resultado(Sistema.prendas.eliminar(Util.texto(txtCodigo)), "Modelo eliminado.");
    }

    private void listar() {
        modelo.setRowCount(0);
        for (int i = 0; i < Sistema.prendas.getTotal(); i++) {
            Prenda p = Sistema.prendas.get(i);
            // POLIMORFISMO: cada prenda calcula su costo con su propia fórmula
            double costo = p.calcularCostoProduccion(1, Sistema.telas.costoMetroDeTipo(p.getTipoTela()));
            modelo.addRow(new Object[]{p.getCodigo(), p.getNombre(), p.getTipo(), p.getTipoTela(),
                p.getConsumo(1), Util.dinero(p.getPrecioVenta()), Util.dinero(costo), p.getEstado()});
        }
    }

    private void cargarFila(int fila) {
        Prenda p = (Prenda) Sistema.prendas.buscar(codigoFila(fila));
        txtCodigo.setText(p.getCodigo());
        txtNombre.setText(p.getNombre());
        cboTipo.setSelectedItem(p.getTipo());
        cboTela.setSelectedItem(p.getTipoTela());
        txtS.setText("" + p.getConsumo(0));
        txtM.setText("" + p.getConsumo(1));
        txtL.setText("" + p.getConsumo(2));
        txtXL.setText("" + p.getConsumo(3));
        txtTiempo.setText("" + p.getTiempoConfeccion());
        txtPrecio.setText("" + p.getPrecioVenta());
        txtCostura.setText("" + p.getCostoCostura());
        txtLavadoForro.setText("0");
        txtAvios.setText("0");
        if (p instanceof Jean) {
            txtLavadoForro.setText("" + ((Jean) p).getCostoLavado());
        } else if (p instanceof Casaca) {
            txtLavadoForro.setText("" + ((Casaca) p).getCostoForro());
            txtAvios.setText("" + ((Casaca) p).getCostoAvios());
        }
        cboInsumo.setSelectedIndex(0);
        for (int i = 1; i < cboInsumo.getItemCount(); i++) {
            if (((Insumo) cboInsumo.getItemAt(i)).getCodigo().equals(p.getCodigoInsumo())) {
                cboInsumo.setSelectedIndex(i);
            }
        }
        txtCantInsumo.setText("" + p.getCantidadInsumo());
        cboEstado.setSelectedItem(p.getEstado());
    }

    private void limpiar() {
        Util.limpiar(txtCodigo, txtNombre, txtS, txtM, txtL, txtXL, txtTiempo, txtPrecio, txtCostura);
        txtCantInsumo.setText("1");
        cboTipo.setSelectedIndex(0);
        cboInsumo.setSelectedIndex(0);
        cboEstado.setSelectedIndex(0);
        habilitarCostosExtra();
        tblDatos.clearSelection();
    }

    private void seleccionarFila() {
        int fila = tblDatos.getSelectedRow();
        if (fila >= 0) {
            cargarFila(fila);
        }
    }

    private String codigoFila(int fila) {
        return modelo.getValueAt(fila, 0).toString();
    }

    // Si error es null la operación fue exitosa
    private void resultado(String error, String mensajeExito) {
        if (error == null) {
            listar();
            limpiar();
            Util.mensaje(this, mensajeExito);
        } else {
            Util.error(this, error);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlDatos = new javax.swing.JPanel();
        lblCodigo = new javax.swing.JLabel();
        txtCodigo = new javax.swing.JTextField();
        lblNombre = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        lblTipo = new javax.swing.JLabel();
        cboTipo = new javax.swing.JComboBox<>();
        lblTela = new javax.swing.JLabel();
        cboTela = new javax.swing.JComboBox<>();
        lblS = new javax.swing.JLabel();
        txtS = new javax.swing.JTextField();
        lblM = new javax.swing.JLabel();
        txtM = new javax.swing.JTextField();
        lblL = new javax.swing.JLabel();
        txtL = new javax.swing.JTextField();
        lblXL = new javax.swing.JLabel();
        txtXL = new javax.swing.JTextField();
        lblTiempo = new javax.swing.JLabel();
        txtTiempo = new javax.swing.JTextField();
        lblPrecio = new javax.swing.JLabel();
        txtPrecio = new javax.swing.JTextField();
        lblCostura = new javax.swing.JLabel();
        txtCostura = new javax.swing.JTextField();
        lblLavadoForro = new javax.swing.JLabel();
        txtLavadoForro = new javax.swing.JTextField();
        lblAvios = new javax.swing.JLabel();
        txtAvios = new javax.swing.JTextField();
        lblInsumo = new javax.swing.JLabel();
        cboInsumo = new javax.swing.JComboBox<>();
        lblCantInsumo = new javax.swing.JLabel();
        txtCantInsumo = new javax.swing.JTextField();
        lblEstado = new javax.swing.JLabel();
        cboEstado = new javax.swing.JComboBox<>();
        btnRegistrar = new javax.swing.JButton();
        btnActualizar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        spTabla = new javax.swing.JScrollPane();
        tblDatos = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle(".: Gestión de Modelos de Prendas :.");
        setResizable(false);

        pnlDatos.setBorder(javax.swing.BorderFactory.createTitledBorder("Datos del modelo"));
        lblCodigo.setText("Código:");

        lblNombre.setText("Nombre:");

        lblTipo.setText("Tipo:");

        cboTipo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboTipoActionPerformed(evt);
            }
        });

        lblTela.setText("Tela principal:");

        lblS.setText("Consumo talla S (m):");

        lblM.setText("Consumo talla M (m):");

        lblL.setText("Consumo talla L (m):");

        lblXL.setText("Consumo talla XL (m):");

        lblTiempo.setText("Tiempo confección (min):");

        lblPrecio.setText("Precio de venta S/:");

        lblCostura.setText("Costo costura S/:");

        lblLavadoForro.setText("Costo lavado/forro S/:");

        lblAvios.setText("Costo avíos (casaca) S/:");

        lblInsumo.setText("Insumo por prenda:");

        lblCantInsumo.setText("Cantidad de insumo:");

        lblEstado.setText("Estado:");

        javax.swing.GroupLayout pnlDatosLayout = new javax.swing.GroupLayout(pnlDatos);
        pnlDatos.setLayout(pnlDatosLayout);
        pnlDatosLayout.setHorizontalGroup(
            pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(170, 170, 170)
                .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(400, 400, 400)
                .addComponent(lblNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(555, 555, 555)
                .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(170, 170, 170)
                .addComponent(cboTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(400, 400, 400)
                .addComponent(lblTela, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(555, 555, 555)
                .addComponent(cboTela, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblS, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(170, 170, 170)
                .addComponent(txtS, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(400, 400, 400)
                .addComponent(lblM, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(555, 555, 555)
                .addComponent(txtM, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblL, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(170, 170, 170)
                .addComponent(txtL, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(400, 400, 400)
                .addComponent(lblXL, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(555, 555, 555)
                .addComponent(txtXL, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblTiempo, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(170, 170, 170)
                .addComponent(txtTiempo, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(400, 400, 400)
                .addComponent(lblPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(555, 555, 555)
                .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblCostura, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(170, 170, 170)
                .addComponent(txtCostura, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(400, 400, 400)
                .addComponent(lblLavadoForro, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(555, 555, 555)
                .addComponent(txtLavadoForro, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblAvios, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(170, 170, 170)
                .addComponent(txtAvios, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(400, 400, 400)
                .addComponent(lblInsumo, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(555, 555, 555)
                .addComponent(cboInsumo, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblCantInsumo, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(170, 170, 170)
                .addComponent(txtCantInsumo, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(400, 400, 400)
                .addComponent(lblEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(555, 555, 555)
                .addComponent(cboEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );
        pnlDatosLayout.setVerticalGroup(
            pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(50, 50, 50)
                .addComponent(lblTipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(46, 46, 46)
                .addComponent(cboTipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(50, 50, 50)
                .addComponent(lblTela, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(46, 46, 46)
                .addComponent(cboTela, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(88, 88, 88)
                .addComponent(lblS, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(84, 84, 84)
                .addComponent(txtS, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(88, 88, 88)
                .addComponent(lblM, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(84, 84, 84)
                .addComponent(txtM, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(126, 126, 126)
                .addComponent(lblL, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(122, 122, 122)
                .addComponent(txtL, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(126, 126, 126)
                .addComponent(lblXL, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(122, 122, 122)
                .addComponent(txtXL, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(164, 164, 164)
                .addComponent(lblTiempo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(160, 160, 160)
                .addComponent(txtTiempo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(164, 164, 164)
                .addComponent(lblPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(160, 160, 160)
                .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(202, 202, 202)
                .addComponent(lblCostura, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(198, 198, 198)
                .addComponent(txtCostura, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(202, 202, 202)
                .addComponent(lblLavadoForro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(198, 198, 198)
                .addComponent(txtLavadoForro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(240, 240, 240)
                .addComponent(lblAvios, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(236, 236, 236)
                .addComponent(txtAvios, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(240, 240, 240)
                .addComponent(lblInsumo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(236, 236, 236)
                .addComponent(cboInsumo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(278, 278, 278)
                .addComponent(lblCantInsumo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(274, 274, 274)
                .addComponent(txtCantInsumo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(278, 278, 278)
                .addComponent(lblEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(274, 274, 274)
                .addComponent(cboEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );

        btnRegistrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/registrar.png"))); // NOI18N
        btnRegistrar.setText("Registrar");
        btnRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarActionPerformed(evt);
            }
        });

        btnActualizar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/actualizar.png"))); // NOI18N
        btnActualizar.setText("Actualizar");
        btnActualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnActualizarActionPerformed(evt);
            }
        });

        btnEliminar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/eliminar.png"))); // NOI18N
        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });

        btnLimpiar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/cerrar.png"))); // NOI18N
        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });

        tblDatos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblDatosMouseClicked(evt);
            }
        });
        tblDatos.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tblDatosKeyReleased(evt);
            }
        });
        spTabla.setViewportView(tblDatos);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(pnlDatos, javax.swing.GroupLayout.PREFERRED_SIZE, 800, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(157, 157, 157)
                .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(302, 302, 302)
                .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(447, 447, 447)
                .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(spTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 800, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(pnlDatos, javax.swing.GroupLayout.PREFERRED_SIZE, 342, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(364, 364, 364)
                .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(364, 364, 364)
                .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(364, 364, 364)
                .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(364, 364, 364)
                .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
            .addGroup(layout.createSequentialGroup()
                .addGap(409, 409, 409)
                .addComponent(spTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cboTipoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboTipoActionPerformed
        habilitarCostosExtra();
    }//GEN-LAST:event_cboTipoActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        try {
            registrar();
        } catch (NumberFormatException ex) {
            Util.error(this, "Revise los campos numéricos: deben contener números válidos.");
        }
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        try {
            actualizar();
        } catch (NumberFormatException ex) {
            Util.error(this, "Revise los campos numéricos: deben contener números válidos.");
        }
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        if (Util.confirmar(this, "¿Seguro que desea eliminar el registro?")) {
            eliminar();
        }
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiar();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void tblDatosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblDatosMouseClicked
        seleccionarFila();
    }//GEN-LAST:event_tblDatosMouseClicked

    private void tblDatosKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblDatosKeyReleased
        seleccionarFila(); // permite moverse con las flechas del teclado
    }//GEN-LAST:event_tblDatosKeyReleased

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JComboBox<String> cboEstado;
    private javax.swing.JComboBox<Object> cboInsumo;
    private javax.swing.JComboBox<String> cboTela;
    private javax.swing.JComboBox<String> cboTipo;
    private javax.swing.JLabel lblAvios;
    private javax.swing.JLabel lblCantInsumo;
    private javax.swing.JLabel lblCodigo;
    private javax.swing.JLabel lblCostura;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblInsumo;
    private javax.swing.JLabel lblL;
    private javax.swing.JLabel lblLavadoForro;
    private javax.swing.JLabel lblM;
    private javax.swing.JLabel lblNombre;
    private javax.swing.JLabel lblPrecio;
    private javax.swing.JLabel lblS;
    private javax.swing.JLabel lblTela;
    private javax.swing.JLabel lblTiempo;
    private javax.swing.JLabel lblTipo;
    private javax.swing.JLabel lblXL;
    private javax.swing.JPanel pnlDatos;
    private javax.swing.JScrollPane spTabla;
    private javax.swing.JTable tblDatos;
    private javax.swing.JTextField txtAvios;
    private javax.swing.JTextField txtCantInsumo;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextField txtCostura;
    private javax.swing.JTextField txtL;
    private javax.swing.JTextField txtLavadoForro;
    private javax.swing.JTextField txtM;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtPrecio;
    private javax.swing.JTextField txtS;
    private javax.swing.JTextField txtTiempo;
    private javax.swing.JTextField txtXL;
    // End of variables declaration//GEN-END:variables
}
