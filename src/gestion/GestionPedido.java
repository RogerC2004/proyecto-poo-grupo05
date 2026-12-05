package gestion;

import clases.*;
import java.time.DayOfWeek;
import java.time.LocalDate;


public class GestionPedido extends GestionBase {

    public static final int CAPACIDAD_PLANTA_POR_DIA = 100; 
    public static final int MINIMO_PRENDAS = 50;
    public static final int MINIMO_DIAS_ENTREGA = 7;

    private int correlativo = 0;

    public GestionPedido() {
        super(200);
    }

    public Pedido get(int i) {
        return (Pedido) datos[i];
    }

    public Pedido buscarPorNumero(int numero) {
        return (Pedido) buscar(String.valueOf(numero));
    }

    
    public String validar(Pedido p) {
        if (p.getCliente() == null) {
            return "Debe seleccionar un cliente.";
        }
        if (p.getNumDetalles() == 0) {
            return "El pedido no tiene detalles.";
        }
        
        int prendas = p.getTotalPrendas();
        if (prendas < MINIMO_PRENDAS) {
            return "El pedido debe tener mínimo " + MINIMO_PRENDAS + " prendas (tiene " + prendas + ").";
        }
        LocalDate fechaMinima = LocalDate.now().plusDays(MINIMO_DIAS_ENTREGA);
        if (p.getFechaEntrega().isBefore(fechaMinima)) {
            return "La fecha de entrega debe ser de al menos " + MINIMO_DIAS_ENTREGA
                 + " días (desde el " + utilitario.Fechas.formatear(fechaMinima) + ").";
        }
        
        for (int i = 0; i < p.getNumDetalles(); i++) {
            DetallePedido d = p.getDetalle(i);
            if (d instanceof DetallePrenda && !((DetallePrenda) d).getPrenda().isActivo()) {
                return "El modelo " + ((DetallePrenda) d).getPrenda().getNombre() + " está descontinuado.";
            }
            if (d instanceof DetallePaquete) {
                Paquete pq = ((DetallePaquete) d).getPaquete();
                for (int k = 0; k < pq.getNumPrendas(); k++) {
                    if (!pq.getPrenda(k).isActivo()) {
                        return "El paquete " + pq.getNombre() + " incluye el modelo descontinuado "
                             + pq.getPrenda(k).getNombre() + ".";
                    }
                }
            }
        }
        
        for (int i = 0; i < Sistema.telas.getTotal(); i++) {
            Tela t = Sistema.telas.get(i);
            double requerido = p.metrosDeTela(t) * (1 + Pedido.MERMA);
            if (requerido > 0) {
                double disponible = t.getMetrosStock() - metrosReservados(t);
                if (requerido > disponible) {
                    return String.format("Faltan %.2f m de %s color %s (requiere %.2f m, disponible %.2f m).",
                            requerido - disponible, t.getTipo(), t.getColor(), requerido, Math.max(disponible, 0));
                }
            }
        }
        
        for (int i = 0; i < Sistema.insumos.getTotal(); i++) {
            Insumo ins = Sistema.insumos.get(i);
            int requerido = p.unidadesDeInsumo(ins);
            if (requerido > 0) {
                int disponible = ins.getStock() - unidadesReservadas(ins);
                if (requerido > disponible) {
                    return "Faltan " + (requerido - disponible) + " unidades de " + ins.getNombre()
                         + " (requiere " + requerido + ", disponible " + Math.max(disponible, 0) + ").";
                }
            }
        }
        
        int dias = diasHabiles(LocalDate.now(), p.getFechaEntrega());
        int capacidad = dias * CAPACIDAD_PLANTA_POR_DIA;
        int comprometidas = prendasComprometidas();
        int disponible = capacidad - comprometidas;
        if (prendas > disponible) {
            return "La planta no puede cumplir la fecha: hay " + dias + " días hábiles ("
                 + capacidad + " prendas), con " + comprometidas + " ya comprometidas quedan "
                 + Math.max(disponible, 0) + " y el pedido requiere " + prendas + ".";
        }
        return null;
    }

    
    private double metrosReservados(Tela t) {
        double metros = 0;
        for (int i = 0; i < total; i++) {
            Pedido p = get(i);
            if (p.getEstado().equals(Pedido.REGISTRADO) || p.getEstado().equals(Pedido.CONFIRMADO)) {
                metros += p.metrosDeTela(t) * (1 + Pedido.MERMA);
            }
        }
        return metros;
    }

    private int unidadesReservadas(Insumo ins) {
        int unidades = 0;
        for (int i = 0; i < total; i++) {
            Pedido p = get(i);
            if (p.getEstado().equals(Pedido.REGISTRADO) || p.getEstado().equals(Pedido.CONFIRMADO)) {
                unidades += p.unidadesDeInsumo(ins);
            }
        }
        return unidades;
    }

    
    public int prendasComprometidas() {
        int prendas = 0;
        for (int i = 0; i < total; i++) {
            Pedido p = get(i);
            if (p.esActivo() && !p.getEstado().equals(Pedido.LISTO)) {
                prendas += p.getTotalPrendas();
            }
        }
        return prendas;
    }

    
    public static int diasHabiles(LocalDate desde, LocalDate hasta) {
        int dias = 0;
        LocalDate dia = desde.plusDays(1);
        while (!dia.isAfter(hasta)) {
            if (dia.getDayOfWeek() != DayOfWeek.SATURDAY && dia.getDayOfWeek() != DayOfWeek.SUNDAY) {
                dias++;
            }
            dia = dia.plusDays(1);
        }
        return dias;
    }

    public String registrarPedido(Pedido p) {
        String error = validar(p);
        if (error != null) {
            return error;
        }
        correlativo++;
        p.setNumero(correlativo); 
        p.cambiarEstado(Pedido.REGISTRADO, "Registrado por " + p.getEjecutivo());
        return registrar(p);
    }

    
    private String verificarModificable(Pedido p) {
        if (!p.esModificable()) {
            return "El pedido N° " + p.getNumero() + " está " + p.getEstado() + " y ya no puede modificarse.";
        }
        return null;
    }

    public String confirmar(Pedido p) {
        String error = verificarModificable(p);
        if (error != null) return error;
        if (!p.getEstado().equals(Pedido.REGISTRADO)) {
            return "Solo se confirman pedidos en estado Registrado.";
        }
        p.setAdelanto(Pedido.redondear(p.getTotal() * Pedido.PORCENTAJE_ADELANTO));
        p.setSituacionAdelanto("Pagado");
        p.cambiarEstado(Pedido.CONFIRMADO, String.format("Adelanto del 50%% pagado: S/ %.2f", p.getAdelanto()));
        return null;
    }

    public String iniciarCorte(Pedido p, Empleado jefe) {
        String error = verificarModificable(p);
        if (error != null) return error;
        if (!p.getEstado().equals(Pedido.CONFIRMADO)) {
            return "Solo se inicia el corte de pedidos Confirmados (con adelanto pagado).";
        }
        
        for (int i = 0; i < Sistema.telas.getTotal(); i++) {
            Tela t = Sistema.telas.get(i);
            double requerido = p.metrosDeTela(t) * (1 + Pedido.MERMA);
            if (requerido > t.getMetrosStock()) {
                return String.format("No se puede cortar: faltan %.2f m de %s.",
                        requerido - t.getMetrosStock(), t.getDescripcion());
            }
        }
        for (int i = 0; i < Sistema.insumos.getTotal(); i++) {
            Insumo ins = Sistema.insumos.get(i);
            if (p.unidadesDeInsumo(ins) > ins.getStock()) {
                return "No se puede cortar: faltan " + (p.unidadesDeInsumo(ins) - ins.getStock())
                     + " unidades de " + ins.getNombre() + ".";
            }
        }
        
        double totalMetros = 0;
        for (int i = 0; i < Sistema.telas.getTotal(); i++) {
            Tela t = Sistema.telas.get(i);
            double metros = p.metrosDeTela(t);
            if (metros > 0) {
                t.setMetrosStock(Pedido.redondear(t.getMetrosStock() - metros * (1 + Pedido.MERMA)));
                p.registrarConsumoTela(metros);
                totalMetros += metros * (1 + Pedido.MERMA);
            }
        }
        for (int i = 0; i < Sistema.insumos.getTotal(); i++) {
            Insumo ins = Sistema.insumos.get(i);
            ins.setStock(ins.getStock() - p.unidadesDeInsumo(ins));
        }
        p.setJefeProduccion(jefe);
        p.cambiarEstado(Pedido.EN_CORTE, String.format("Corte iniciado por %s. Tela descontada: %.2f m (incluye 5%% merma)",
                jefe, totalMetros));
        return null;
    }

    public String registrarAvance(Pedido p) {
        String error = verificarModificable(p);
        if (error != null) return error;
        if (p.getEstado().equals(Pedido.EN_CORTE)) {
            p.cambiarEstado(Pedido.EN_CONFECCION, "Corte terminado, inicia la confección");
            return null;
        }
        if (p.getEstado().equals(Pedido.EN_CONFECCION)) {
            if (p.requiereAcabado()) {
                p.cambiarEstado(Pedido.EN_ACABADO, "Confección terminada, pasa a estampado/bordado");
                return null;
            }
            return "Este pedido no lleva estampado ni bordado: registre el control de calidad.";
        }
        return "No se puede registrar avance en estado " + p.getEstado() + ".";
    }

    public String controlCalidad(Pedido p, int[] defectuosas) {
        String error = verificarModificable(p);
        if (error != null) return error;
        boolean terminoConfeccion = p.getEstado().equals(Pedido.EN_CONFECCION) && !p.requiereAcabado();
        boolean terminoAcabado = p.getEstado().equals(Pedido.EN_ACABADO);
        if (!terminoConfeccion && !terminoAcabado) {
            return "El control de calidad se hace al terminar la confección"
                 + (p.requiereAcabado() ? " y el acabado." : ".");
        }
        int totalDefectuosas = 0;
        for (int i = 0; i < 4; i++) {
            if (defectuosas[i] < 0) return "Las cantidades no pueden ser negativas.";
            totalDefectuosas += defectuosas[i];
        }
        if (totalDefectuosas > p.getTotalPrendas()) {
            return "Las defectuosas no pueden superar el total de prendas del pedido.";
        }
        if (totalDefectuosas > 0) {
            p.agregarDefectuosos(defectuosas);
            p.cambiarEstado(Pedido.EN_CONFECCION, totalDefectuosas + " prendas defectuosas (S:" + defectuosas[0]
                    + " M:" + defectuosas[1] + " L:" + defectuosas[2] + " XL:" + defectuosas[3]
                    + ") vuelven a confeccionarse");
        } else {
            p.cambiarEstado(Pedido.LISTO, "Control de calidad aprobado: todas las prendas conformes");
        }
        return null;
    }

    
    public String despachar(Pedido p, String tipoComprobante, String ruc, String razonSocial) {
        String error = verificarModificable(p);
        if (error != null) return error;
        if (!p.getEstado().equals(Pedido.LISTO)) {
            return "Solo se despachan pedidos en estado Listo para Despacho.";
        }
        Comprobante c;
        if (tipoComprobante.equals("Factura")) {
            error = Factura.validarDatos(ruc, razonSocial);
            if (error != null) return error;
            c = new Factura(p, ruc, razonSocial.trim());
        } else {
            c = new Boleta(p);
        }
        p.setComprobante(c);
        p.setFechaDespacho(LocalDate.now());
        p.cambiarEstado(Pedido.ENTREGADO, "Despachado con " + c.getTipo() + " " + c.getNumero()
                + String.format(", saldo cobrado S/ %.2f", p.getSaldo()));
        return null;
    }

    public String cancelar(Pedido p) {
        String error = verificarModificable(p);
        if (error != null) return error;
        String estado = p.getEstado();
        if (estado.equals(Pedido.REGISTRADO)) {
            p.cambiarEstado(Pedido.CANCELADO, "Cancelado por el cliente (sin adelanto)");
        } else if (estado.equals(Pedido.CONFIRMADO)) {
            p.setSituacionAdelanto("Devuelto");
            p.cambiarEstado(Pedido.CANCELADO, String.format("Cancelado antes del corte: se devuelve el adelanto S/ %.2f",
                    p.getAdelanto()));
        } else {
            p.setSituacionAdelanto("Retenido");
            p.cambiarEstado(Pedido.CANCELADO, String.format("Cancelado después del corte: el adelanto S/ %.2f queda retenido",
                    p.getAdelanto()));
        }
        return null;
    }
}
