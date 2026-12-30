import clases.*;
import gestion.*;
import interfaces.*;

public class PruebaLogica {
    static Sistema s = new Sistema();
    static Fecha hoy = Fecha.hoy();

    static Pedido nuevo(String doc, Fecha entrega) {
        Pedido p = new Pedido(s.clientes.buscarPorDocumento(doc), entrega);   // constructor sobrecargado
        p.setEjecutivo(s.empleados.buscarPorUsuario("ventas"));
        return p;
    }
    static void titulo(String t) { System.out.println("\n=== " + t + " ==="); }

    public static void main(String[] a) {
        DatosIniciales.cargar(s);
        Fecha entrega = hoy.sumarDias(30);
        Prenda polo = s.modelos.buscarPorCodigo("P-001"), cas = s.modelos.buscarPorCodigo("C-001"), retro = s.modelos.buscarPorCodigo("P-002");

        titulo("1. Pedido con muchos problemas (RF05)");
        Pedido p1 = nuevo("45123678", hoy.sumarDias(3));
        p1.agregarDetalle(new DetallePedido(cas, "Negro", "L", 30));
        p1.agregarDetalle(new DetallePedido(retro, "Blanco", "M", 5));
        System.out.println(s.pedidos.registrar(p1, hoy));

        titulo("2. Falta de tela (Gabardina Negro 60 m)");
        Pedido p2 = nuevo("45123678", entrega);
        p2.agregarDetalle(new DetallePedido(cas, "Negro", "L", 40));
        p2.agregarDetalle(new DetallePedido(polo, "Rojo", "M", 20));
        System.out.println(s.pedidos.registrar(p2, hoy));

        titulo("3. Capacidad de planta (5000 polos en 8 días)");
        Pedido p3 = nuevo("20512345678", hoy.sumarDias(10));
        p3.agregarDetalle(new DetallePedido(polo, "Blanco", "M", 2500));
        System.out.println(s.pedidos.registrar(p3, hoy));

        titulo("4. Pedido válido Mayorista: 250 polos negro M + 100 polos blanco S, bordado y paquete");
        Pedido p4 = nuevo("20512345678", entrega);
        p4.agregarDetalle(new DetallePedido(polo, "Negro", "M", 250));
        p4.agregarDetalle(new DetallePedido(polo, "Blanco", "S", 100));
        p4.agregarServicio(new LineaServicio(s.servicios.buscarPorCodigo("S-002"), 100));
        p4.agregarPaquete(new LineaPaquete(s.paquetes.buscarPorCodigo("K-001"), 10));
        System.out.println("registrar -> " + s.pedidos.registrar(p4, hoy));
        System.out.printf("Prendas=%d Subtotal=%.2f Desc=%.2f IGV=%.2f Total=%.2f Adelanto=%.2f%n", p4.totalPrendas(),
            p4.calcularSubtotal(), p4.calcularDescuento(), p4.calcularIGV(), p4.calcularTotal(), p4.calcularAdelanto());
        System.out.println("Esperado: prendas=370 | subtotal=250*35+100*35+400+950=13600 | desc mayorista 10%% de 12250=1225");

        titulo("5. Reserva: otro pedido que choca con la tela reservada por p4 (blanco 600 m)");
        Pedido p5 = nuevo("45123678", entrega);
        p5.agregarDetalle(new DetallePedido(polo, "Blanco", "XL", 500));
        System.out.println(s.pedidos.registrar(p5, hoy));

        titulo("6. Flujo de estados");
        Empleado ven = s.empleados.buscarPorUsuario("ventas"), jefe = s.empleados.buscarPorUsuario("jefe");
        System.out.println("corte sin confirmar: " + s.pedidos.iniciarCorte(p4, jefe, hoy));
        System.out.println("confirmar: " + s.pedidos.confirmar(p4, ven, hoy) + " adelanto=" + p4.getAdelanto());
        double antes = s.telas.buscarPorCodigo("T-001").getStock();
        System.out.println("corte: " + s.pedidos.iniciarCorte(p4, jefe, hoy));
        System.out.printf("Tela Negro: %.2f -> %.2f (esperado -%.2f) | etiquetas=%.0f%n", antes, s.telas.buscarPorCodigo("T-001").getStock(), 250*1.0*1.05, s.insumos.buscarPorCodigo("I-001").getStock());
        System.out.println("avanzar a confección: " + s.pedidos.avanzar(p4, jefe, hoy));
        System.out.println("aprobar sin pasar por acabado: " + s.pedidos.aprobarCalidad(p4, jefe, hoy));
        System.out.println("avanzar a acabado: " + s.pedidos.avanzar(p4, jefe, hoy));
        System.out.println("defectuosas 5 talla M: " + s.pedidos.registrarDefectuosas(p4, "M", 5, jefe, hoy));
        System.out.println("aprobar con pendientes: " + s.pedidos.aprobarCalidad(p4, jefe, hoy));
        System.out.println("reconfeccionar: " + s.pedidos.reconfeccionar(p4, jefe, hoy));
        System.out.println("aprobar: " + s.pedidos.aprobarCalidad(p4, jefe, hoy) + " -> " + p4.getEstado());
        System.out.println("factura sin RUC: " + s.pedidos.despachar(p4, ven, hoy, true, "", ""));
        System.out.println("despachar factura: " + s.pedidos.despachar(p4, ven, hoy, true, "20512345678", "Distribuidora Moda Sur SAC"));
        System.out.println(p4.getComprobante().imprimir());
        System.out.println("cancelar entregado: " + s.pedidos.cancelar(p4, ven, hoy));

        titulo("7. Cancelación antes y después del corte");
        Pedido p6 = nuevo("45123678", entrega);
        p6.agregarDetalle(new DetallePedido(polo, "Negro", "L", 60));
        s.pedidos.registrar(p6, hoy); s.pedidos.confirmar(p6, ven, hoy);
        s.pedidos.cancelar(p6, ven, hoy);
        System.out.println("p6 " + p6.getEstado() + " devuelto=" + p6.isAdelantoDevuelto() + " retenido=" + p6.isAdelantoRetenido());
        Pedido p7 = nuevo("45123678", entrega);
        p7.agregarDetalle(new DetallePedido(polo, "Negro", "L", 60));
        s.pedidos.registrar(p7, hoy); s.pedidos.confirmar(p7, ven, hoy); s.pedidos.iniciarCorte(p7, jefe, hoy);
        s.pedidos.cancelar(p7, ven, hoy);
        System.out.println("p7 " + p7.getEstado() + " devuelto=" + p7.isAdelantoDevuelto() + " retenido=" + p7.isAdelantoRetenido());
        for (int i = 0; i < p7.getNHistorial(); i++) System.out.println("  " + p7.getHistorial(i));

        titulo("8. Reportes");
        Fecha d = hoy.sumarDias(-1), h = hoy.sumarDias(1);
        Reporte[] reportes = {s.reportes.produccion(d, h), s.reportes.consumo(d, h), s.reportes.stockMinimo(),
            s.reportes.productividad(d, h), s.reportes.ingresos(d, h)};
        for (int k = 0; k < reportes.length; k++) {
            Reporte r = reportes[k];
            String cab = "";
            for (int i = 0; i < r.columnas.length; i++) cab += r.columnas[i] + " | ";
            System.out.println(cab);
            for (int i = 0; i < r.filas.length; i++) {
                String linea = "  ";
                for (int j = 0; j < r.filas[i].length; j++) linea += r.filas[i][j] + " | ";
                System.out.println(linea);
            }
            System.out.println();
        }

        titulo("9. Polimorfismo, interfaces, static y mayor/menor monto");
        Empleado[] emp = {s.empleados.buscarPorUsuario("admin"), ven, jefe};
        for (int i = 0; i < emp.length; i++) {
            System.out.println(emp[i].getRol() + " -> admin=" + emp[i].puedeAdministrar() + " vende=" + emp[i].puedeVender()
                + " produce=" + emp[i].puedeProducir());
        }
        Prenda[] prendas = {polo, s.modelos.buscarPorCodigo("J-001"), cas};
        for (int i = 0; i < prendas.length; i++) {
            if (prendas[i] != null) System.out.println(prendas[i].getNombre() + " costo producción = " + prendas[i].calcularCostoProduccion("M", 1.0));
        }
        System.out.println("Pedidos creados (static) = " + Pedido.getTotalPedidos() + " | registrados = " + s.pedidos.total());
        Pedido may = s.pedidos.pedidoMayorMonto(), men = s.pedidos.pedidoMenorMonto();
        System.out.println("Mayor monto: N.º " + may.getNumero() + " " + may.calcularTotal() + " | Menor monto: N.º " + men.getNumero() + " " + men.calcularTotal());
        Imprimible[] imp = {may, p4.getComprobante()};
        for (int i = 0; i < imp.length; i++) System.out.println("imprimir() #" + i + " tiene " + imp[i].imprimir().length() + " caracteres");
    }
}
