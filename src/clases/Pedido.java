package clases;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Pedido implements Identificable {

    // Estados del pedido
    public static final String NUEVO = "Nuevo";
    public static final String REGISTRADO = "Registrado";
    public static final String CONFIRMADO = "Confirmado";
    public static final String EN_CORTE = "En Corte";
    public static final String EN_CONFECCION = "En Confección";
    public static final String EN_ACABADO = "En Acabado";
    public static final String LISTO = "Listo para Despacho";
    public static final String ENTREGADO = "Entregado";
    public static final String CANCELADO = "Cancelado";
    public static final String[] ETAPAS_ACTIVAS = {REGISTRADO, CONFIRMADO, EN_CORTE,
                                                   EN_CONFECCION, EN_ACABADO, LISTO};

    public static final double IGV = 0.18;
    public static final double MERMA = 0.05;
    public static final double PORCENTAJE_ADELANTO = 0.50;

    private int numero;
    private Cliente cliente;
    private Empleado ejecutivo;
    private Empleado jefeProduccion;
    private LocalDate fechaRegistro;
    private LocalDate fechaEntrega;
    private LocalDate fechaDespacho;

    private DetallePedido[] detalles = new DetallePedido[30];
    private int numDetalles = 0;

    private String estado = NUEVO;
    private String[] historial = new String[50];
    private int numHistorial = 0;

    private double adelanto = 0;
    private String situacionAdelanto = "Sin adelanto";
    private int[] defectuosos = new int[4];   // por talla S, M, L, XL
    private double metrosTela = 0;            // tela usada (sin merma)
    private double metrosMerma = 0;
    private Comprobante comprobante;

    public Pedido(Empleado ejecutivo) {
        this.ejecutivo = ejecutivo;
        this.fechaRegistro = LocalDate.now();
    }

    // ---------- Detalles ----------
    public boolean agregarDetalle(DetallePedido d) {
        if (numDetalles == detalles.length) {
            return false;
        }
        detalles[numDetalles] = d;
        numDetalles++;
        return true;
    }

    public void quitarDetalle(int indice) {
        for (int i = indice; i < numDetalles - 1; i++) {
            detalles[i] = detalles[i + 1];
        }
        detalles[numDetalles - 1] = null;
        numDetalles--;
    }

    // ---------- Cálculos (recorren el arreglo de detalles) ----------
    public int getTotalPrendas() {
        int total = 0;
        for (int i = 0; i < numDetalles; i++) {
            total += detalles[i].getCantidadPrendas();
        }
        return total;
    }

    public double metrosDeTela(Tela t) {
        double metros = 0;
        for (int i = 0; i < numDetalles; i++) {
            metros += detalles[i].metrosDeTela(t);
        }
        return metros;
    }

    public int unidadesDeInsumo(Insumo insumo) {
        int unidades = 0;
        for (int i = 0; i < numDetalles; i++) {
            unidades += detalles[i].unidadesDeInsumo(insumo);
        }
        return unidades;
    }

    public boolean requiereAcabado() {
        for (int i = 0; i < numDetalles; i++) {
            if (detalles[i].requiereAcabado()) return true;
        }
        return false;
    }

    public double getMontoPrendas() {
        double monto = 0;
        for (int i = 0; i < numDetalles; i++) {
            if (detalles[i] instanceof DetallePrenda) monto += detalles[i].getSubtotal();
        }
        return monto;
    }

    public double getMontoServicios() {
        double monto = 0;
        for (int i = 0; i < numDetalles; i++) {
            if (detalles[i] instanceof DetalleServicio) monto += detalles[i].getSubtotal();
        }
        return monto;
    }

    public double getMontoPaquetes() {
        double monto = 0;
        for (int i = 0; i < numDetalles; i++) {
            if (detalles[i] instanceof DetallePaquete) monto += detalles[i].getSubtotal();
        }
        return monto;
    }

    // Polimorfismo: cada tipo de cliente calcula su propio descuento
    public double getDescuento() {
        if (cliente == null) return 0;
        return redondear(cliente.calcularDescuento(getMontoPrendas(), getTotalPrendas(), requiereAcabado()));
    }

    public double getValorVenta() {
        return redondear(getMontoPrendas() - getDescuento() + getMontoServicios() + getMontoPaquetes());
    }

    public double getIgv() {
        return redondear(getValorVenta() * IGV);
    }

    public double getTotal() {
        return redondear(getValorVenta() + getIgv());
    }

    public double getSaldo() {
        return redondear(getTotal() - adelanto);
    }

    public double getCostoProduccion() {
        double costo = 0;
        for (int i = 0; i < numDetalles; i++) {
            costo += detalles[i].getCostoProduccion();
        }
        return redondear(costo);
    }

    public static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    // ---------- Estado e historial ----------
    public void cambiarEstado(String nuevoEstado, String observacion) {
        estado = nuevoEstado;
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        if (numHistorial < historial.length) {
            historial[numHistorial] = fecha + "  [" + nuevoEstado + "]  " + observacion;
            numHistorial++;
        }
    }

    public boolean esModificable() {
        return !estado.equals(ENTREGADO) && !estado.equals(CANCELADO);
    }

    public boolean esActivo() {
        return esModificable() && !estado.equals(NUEVO);
    }

    public void agregarDefectuosos(int[] cantidades) {
        for (int i = 0; i < 4; i++) {
            defectuosos[i] += cantidades[i];
        }
    }

    public int getTotalDefectuosos() {
        return defectuosos[0] + defectuosos[1] + defectuosos[2] + defectuosos[3];
    }

    public void registrarConsumoTela(double metros) {
        metrosTela += metros;
        metrosMerma += metros * MERMA;
    }

    public boolean entregadoATiempo() {
        return estado.equals(ENTREGADO) && !fechaDespacho.isAfter(fechaEntrega);
    }

    // Texto que se muestra en la ventana de gestión
    public String getDetalleTexto() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        StringBuilder sb = new StringBuilder();
        sb.append("PEDIDO N° ").append(numero).append("   Estado: ").append(estado).append("\n");
        sb.append("Cliente: ").append(cliente).append("\n");
        sb.append("Ejecutivo: ").append(ejecutivo);
        if (jefeProduccion != null) sb.append("   Jefe de producción: ").append(jefeProduccion);
        sb.append("\nRegistro: ").append(fechaRegistro.format(f))
          .append("   Entrega solicitada: ").append(fechaEntrega.format(f)).append("\n\n");
        for (int i = 0; i < numDetalles; i++) {
            DetallePedido d = detalles[i];
            sb.append(String.format("  %-48s %5d x %8.2f = %10.2f%n",
                    d.getConcepto(), d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal()));
        }
        sb.append(String.format("%nPrendas: %d   Total: S/ %.2f   Adelanto: S/ %.2f (%s)   Saldo: S/ %.2f%n",
                getTotalPrendas(), getTotal(), adelanto, situacionAdelanto, getSaldo()));
        sb.append(String.format("Tela usada: %.2f m   Merma: %.2f m   Defectuosas S/M/L/XL: %d/%d/%d/%d%n",
                metrosTela, metrosMerma, defectuosos[0], defectuosos[1], defectuosos[2], defectuosos[3]));
        sb.append("\nHISTORIAL:\n");
        for (int i = 0; i < numHistorial; i++) {
            sb.append("  ").append(historial[i]).append("\n");
        }
        return sb.toString();
    }

    // ---------- Getters y setters ----------
    @Override
    public String getCodigo() { return String.valueOf(numero); }
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Empleado getEjecutivo() { return ejecutivo; }
    public Empleado getJefeProduccion() { return jefeProduccion; }
    public void setJefeProduccion(Empleado jefe) { this.jefeProduccion = jefe; }
    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public LocalDate getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDate fecha) { this.fechaEntrega = fecha; }
    public LocalDate getFechaDespacho() { return fechaDespacho; }
    public void setFechaDespacho(LocalDate fecha) { this.fechaDespacho = fecha; }
    public DetallePedido getDetalle(int i) { return detalles[i]; }
    public int getNumDetalles() { return numDetalles; }
    public String getEstado() { return estado; }
    public double getAdelanto() { return adelanto; }
    public void setAdelanto(double adelanto) { this.adelanto = adelanto; }
    public String getSituacionAdelanto() { return situacionAdelanto; }
    public void setSituacionAdelanto(String s) { this.situacionAdelanto = s; }
    public int getDefectuosos(int talla) { return defectuosos[talla]; }
    public double getMetrosTela() { return metrosTela; }
    public double getMetrosMerma() { return metrosMerma; }
    public Comprobante getComprobante() { return comprobante; }
    public void setComprobante(Comprobante c) { this.comprobante = c; }
}
