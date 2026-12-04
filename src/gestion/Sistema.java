package gestion;

import clases.*;
import java.time.LocalDate;


public class Sistema {

    public static GestionEmpleado empleados = new GestionEmpleado();
    public static GestionCliente clientes = new GestionCliente();
    public static GestionPrenda prendas = new GestionPrenda();
    public static GestionTela telas = new GestionTela();
    public static GestionInsumo insumos = new GestionInsumo();
    public static GestionServicio servicios = new GestionServicio();
    public static GestionPaquete paquetes = new GestionPaquete();
    public static GestionPedido pedidos = new GestionPedido();

    public static Empleado usuarioActual; // quién inició sesión

    private static boolean datosCargados = false;

    public static boolean tieneRol(String rol) {
        return usuarioActual != null && usuarioActual.getRol().equals(rol);
    }

    
    public static void cargarDatos() {
        if (datosCargados) return;
        datosCargados = true;

        empleados.registrar(new Empleado("11111111", "Ana", "Torres Díaz", "admin", "admin123", Empleado.ADMINISTRADOR));
        empleados.registrar(new Empleado("22222222", "Luis", "Ramos Vega", "ventas", "ventas123", Empleado.EJECUTIVO_VENTAS));
        empleados.registrar(new Empleado("33333333", "Carla", "Huamán Rojas", "produccion", "prod123", Empleado.JEFE_PRODUCCION));
        empleados.registrar(new Empleado("44444444", "Pedro", "Soto León", "ventas2", "ventas123", Empleado.EJECUTIVO_VENTAS));

        telas.registrar(new Tela("T01", "Jersey Algodón Pima", "negro", 300, 18.50, 50));
        telas.registrar(new Tela("T02", "Jersey Algodón Pima", "blanco", 250, 18.50, 50));
        telas.registrar(new Tela("T03", "Jersey Algodón Pima", "azul marino", 150, 18.50, 40));
        telas.registrar(new Tela("T04", "Jersey Algodón Pima", "rojo", 40, 18.50, 50));
        telas.registrar(new Tela("T05", "Denim 14 oz", "azul", 400, 22.00, 80));
        telas.registrar(new Tela("T06", "Drill", "azul marino", 200, 16.00, 40));
        telas.registrar(new Tela("T07", "Drill", "negro", 120, 16.00, 40));

        insumos.registrar(new Insumo("I01", "Botón metálico", 1000, 200));
        insumos.registrar(new Insumo("I02", "Cierre 50 cm", 300, 100));
        insumos.registrar(new Insumo("I03", "Etiqueta tejida", 2000, 300));
        insumos.registrar(new Insumo("I04", "Hilo (cono)", 80, 100));

        prendas.registrar(new Polo("P01", "Polo Básico Cuello Redondo", "Jersey Algodón Pima",
                new double[]{0.80, 0.90, 1.00, 1.10}, 12, 35.00, 4.50, "I03", 1, Prenda.ACTIVO));
        prendas.registrar(new Jean("P02", "Jean Clásico 5 Bolsillos", "Denim 14 oz",
                new double[]{1.20, 1.30, 1.40, 1.50}, 35, 89.90, 8.00, 6.50, "I01", 1, Prenda.ACTIVO));
        prendas.registrar(new Casaca("P03", "Casaca Drill Escolar", "Drill",
                new double[]{1.50, 1.60, 1.70, 1.80}, 50, 120.00, 10.00, 9.00, 5.50, "I02", 1, Prenda.ACTIVO));
        prendas.registrar(new Polo("P04", "Polo Piqué Clásico", "Jersey Algodón Pima",
                new double[]{0.85, 0.95, 1.05, 1.15}, 15, 42.00, 5.00, "I03", 1, Prenda.DESCONTINUADO));

        servicios.registrar(new ServicioAcabado("S01", "Estampado", 3.50, 1.80, true));
        servicios.registrar(new ServicioAcabado("S02", "Bordado de logo", 5.00, 2.50, true));
        servicios.registrar(new ServicioAcabado("S03", "Empaque personalizado", 1.20, 0.60, false));

        Paquete escolar = new Paquete("K01", "Uniforme Escolar Completo", 140.00);
        escolar.agregarPrenda((Prenda) prendas.buscar("P01"));
        escolar.agregarPrenda((Prenda) prendas.buscar("P03"));
        escolar.agregarServicio((ServicioAcabado) servicios.buscar("S02"));
        paquetes.registrar(escolar);
        Paquete corporativo = new Paquete("K02", "Kit Corporativo", 115.00);
        corporativo.agregarPrenda((Prenda) prendas.buscar("P01"));
        corporativo.agregarPrenda((Prenda) prendas.buscar("P02"));
        corporativo.agregarServicio((ServicioAcabado) servicios.buscar("S01"));
        paquetes.registrar(corporativo);

        clientes.registrar(new ClienteMinorista("10456789", "Juan Pérez Quispe", "987654321",
                "juan.perez@gmail.com", "Av. Grau 456, La Victoria"));
        clientes.registrar(new ClienteMayorista("20512345678", "Tiendas El Sol S.A.C.", "014567890",
                "compras@elsol.pe", "Av. Arequipa 1200, Lima"));
        clientes.registrar(new ClienteInstitucional("20187654321", "Colegio San Martín de Porres", "012223344",
                "logistica@csmp.edu.pe", "Jr. Huancayo 300, Breña"));

        cargarPedidosDemo();
    }

    
    private static void cargarPedidosDemo() {
        Empleado ventas = empleados.buscarPorUsuario("ventas");
        Empleado ventas2 = empleados.buscarPorUsuario("ventas2");
        Empleado jefe = empleados.buscarPorUsuario("produccion");
        Prenda polo = (Prenda) prendas.buscar("P01");
        Prenda jean = (Prenda) prendas.buscar("P02");

        
        Pedido p1 = new Pedido(ventas);
        p1.setCliente((Cliente) clientes.buscar("20512345678"));
        p1.setFechaEntrega(LocalDate.now().plusDays(20));
        p1.agregarDetalle(new DetallePrenda(polo, telas.buscarPorTipoColor("Jersey Algodón Pima", "negro"), 1, 120));
        p1.agregarDetalle(new DetallePrenda(polo, telas.buscarPorTipoColor("Jersey Algodón Pima", "blanco"), 2, 100));
        p1.agregarDetalle(new DetalleServicio((ServicioAcabado) servicios.buscar("S01"), 220));
        pedidos.registrarPedido(p1);
        pedidos.confirmar(p1);
        pedidos.iniciarCorte(p1, jefe);
        pedidos.registrarAvance(p1);

        
        Pedido p2 = new Pedido(ventas2);
        p2.setCliente((Cliente) clientes.buscar("20187654321"));
        p2.setFechaEntrega(LocalDate.now().plusDays(25));
        Paquete escolar = (Paquete) paquetes.buscar("K01");
        Tela[] telasKit = {telas.buscarPorTipoColor("Jersey Algodón Pima", "azul marino"),
                           telas.buscarPorTipoColor("Drill", "azul marino")};
        p2.agregarDetalle(new DetallePaquete(escolar, telasKit, 1, "azul marino", 60));
        p2.agregarDetalle(new DetallePrenda(polo, telas.buscarPorTipoColor("Jersey Algodón Pima", "blanco"), 0, 40));
        p2.agregarDetalle(new DetalleServicio((ServicioAcabado) servicios.buscar("S02"), 40));
        pedidos.registrarPedido(p2);

        
        Pedido p3 = new Pedido(ventas);
        p3.setCliente((Cliente) clientes.buscar("10456789"));
        p3.setFechaEntrega(LocalDate.now().plusDays(10));
        p3.agregarDetalle(new DetallePrenda(jean, telas.buscarPorTipoColor("Denim 14 oz", "azul"), 2, 60));
        pedidos.registrarPedido(p3);
        pedidos.confirmar(p3);
        pedidos.iniciarCorte(p3, jefe);
        pedidos.registrarAvance(p3);
        pedidos.controlCalidad(p3, new int[]{0, 0, 2, 0});   
        pedidos.controlCalidad(p3, new int[]{0, 0, 0, 0});   
        pedidos.despachar(p3, "Boleta", null, null);

        Pedido p4 = new Pedido(ventas2);
        p4.setCliente((Cliente) clientes.buscar("20512345678"));
        p4.setFechaEntrega(LocalDate.now().plusDays(15));
        p4.agregarDetalle(new DetallePrenda(polo, telas.buscarPorTipoColor("Jersey Algodón Pima", "blanco"), 1, 60));
        p4.agregarDetalle(new DetalleServicio((ServicioAcabado) servicios.buscar("S03"), 60));
        pedidos.registrarPedido(p4);
        pedidos.confirmar(p4);

        Prenda casaca = (Prenda) prendas.buscar("P03");
        Pedido p5 = new Pedido(ventas);
        p5.setCliente((Cliente) clientes.buscar("20187654321"));
        p5.setFechaEntrega(LocalDate.now().plusDays(12));
        p5.agregarDetalle(new DetallePrenda(casaca, telas.buscarPorTipoColor("Drill", "negro"), 2, 50));
        p5.agregarDetalle(new DetalleServicio((ServicioAcabado) servicios.buscar("S02"), 50));
        pedidos.registrarPedido(p5);
        pedidos.confirmar(p5);
        pedidos.iniciarCorte(p5, jefe);
        pedidos.registrarAvance(p5);
        pedidos.registrarAvance(p5);
        pedidos.controlCalidad(p5, new int[]{0, 0, 0, 0});
    }
}
