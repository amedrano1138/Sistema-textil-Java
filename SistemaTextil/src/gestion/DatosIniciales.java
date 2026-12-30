package gestion;

import clases.*;

/** Datos de ejemplo para poder probar el sistema desde el primer inicio. */
public class DatosIniciales {
    public static void cargar(Sistema s) {
        s.empleados.registrar(new Administrador("40000001", "Carla", "Ramos Vega", "admin", "admin123"));
        s.empleados.registrar(new EjecutivoVentas("40000002", "Luis", "Paredes Soto", "ventas", "ventas123"));
        s.empleados.registrar(new JefeProduccion("40000003", "Rosa", "Huamán Díaz", "jefe", "jefe123"));

        s.telas.registrar(new Tela("T-001", "Jersey Algodón Pima", "Negro", 800, 18.50, 100));
        s.telas.registrar(new Tela("T-002", "Jersey Algodón Pima", "Blanco", 600, 18.50, 100));
        s.telas.registrar(new Tela("T-003", "Denim Stretch", "Azul", 1000, 24.00, 150));
        s.telas.registrar(new Tela("T-004", "Gabardina", "Beige", 500, 21.00, 80));
        s.telas.registrar(new Tela("T-005", "Gabardina", "Negro", 60, 21.00, 80));

        s.insumos.registrar(new Insumo("I-001", "Etiqueta de marca", 5000, 500));
        s.insumos.registrar(new Insumo("I-002", "Botón metálico", 3000, 300));
        s.insumos.registrar(new Insumo("I-003", "Cierre de casaca", 1500, 150));

        Polo polo = new Polo("P-001", "Polo Básico", "Jersey Algodón Pima", new double[]{0.9, 1.0, 1.1, 1.2}, 20, 35, 4.5, "Activo");
        polo.setInsumoReq(s.insumos.buscarPorCodigo("I-001"), 1);
        Jean jean = new Jean("J-001", "Jean Clásico", "Denim Stretch", new double[]{1.4, 1.5, 1.65, 1.8}, 45, 85, 9, "Activo", 6);
        jean.setInsumoReq(s.insumos.buscarPorCodigo("I-002"), 1);
        Casaca casaca = new Casaca("C-001", "Casaca Bomber", "Gabardina", new double[]{1.8, 2.0, 2.2, 2.4}, 90, 120, 14, "Activo", 8, 5);
        casaca.setInsumoReq(s.insumos.buscarPorCodigo("I-003"), 1);
        s.modelos.registrar(polo);
        s.modelos.registrar(jean);
        s.modelos.registrar(casaca);
        s.modelos.registrar(new Polo("P-002", "Polo Retro", "Jersey Algodón Pima", new double[]{0.9, 1.0, 1.1, 1.2}, 20, 30, 4, "Descontinuado"));

        s.clientes.registrar(new Minorista("45123678", "Boutique Mía", "987654321", "mia@correo.com", "Jr. Gamarra 450, La Victoria"));
        s.clientes.registrar(new Mayorista("20512345678", "Distribuidora Moda Sur SAC", "014567890", "ventas@modasur.pe", "Av. Aviación 1200, La Victoria"));
        s.clientes.registrar(new Institucional("20498765432", "Colegio San Martín", "013334444", "logistica@sanmartin.edu.pe", "Av. Brasil 800, Jesús María"));

        s.servicios.registrar(new ServicioAcabado("S-001", "Estampado de logo", 2.50, true));
        s.servicios.registrar(new ServicioAcabado("S-002", "Bordado de logo", 4.00, true));
        s.servicios.registrar(new ServicioAcabado("S-003", "Empaque personalizado", 1.20, false));

        Paquete uniforme = new Paquete("K-001", "Uniforme Escolar Completo", 95);
        uniforme.agregarItem(new ItemPaquete(polo, "M", "Blanco", 1));
        uniforme.agregarItem(new ItemPaquete(jean, "M", "Azul", 1));
        uniforme.agregarServicio(s.servicios.buscarPorCodigo("S-002"));
        s.paquetes.registrar(uniforme);
    }
}
