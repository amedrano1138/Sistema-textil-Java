package clases;

/** Constantes y reglas de negocio del sistema textil. */
public class Constantes {
    public static final String ROL_ADMIN = "Administrador";
    public static final String ROL_VENTAS = "Ejecutivo de Ventas";
    public static final String ROL_PRODUCCION = "Jefe de Producción";
    public static final String[] ROLES = {ROL_ADMIN, ROL_VENTAS, ROL_PRODUCCION};

    public static final String[] TALLAS = {"S", "M", "L", "XL"};
    public static final String[] TIPOS_PRENDA = {"Polo", "Jean", "Casaca"};
    public static final String[] TIPOS_CLIENTE = {"Minorista", "Mayorista", "Institucional"};
    public static final String[] ESTADOS_MODELO = {"Activo", "Descontinuado"};

    public static final String REGISTRADO = "Registrado";
    public static final String CONFIRMADO = "Confirmado";
    public static final String EN_CORTE = "En Corte";
    public static final String EN_CONFECCION = "En Confección";
    public static final String EN_ACABADO = "En Acabado";
    public static final String LISTO = "Listo para Despacho";
    public static final String ENTREGADO = "Entregado";
    public static final String CANCELADO = "Cancelado";
    public static final String[] ESTADOS_PEDIDO = {REGISTRADO, CONFIRMADO, EN_CORTE, EN_CONFECCION,
        EN_ACABADO, LISTO, ENTREGADO, CANCELADO};

    public static final double IGV = 0.18;
    public static final double MERMA = 0.05;
    public static final double PORC_ADELANTO = 0.50;
    public static final int PRENDAS_POR_DIA = 300;   // capacidad de la planta
    public static final int MIN_PRENDAS = 50;
    public static final int MIN_DIAS_ENTREGA = 7;

    /** Posición de la talla en TALLAS (0 a 3) o -1 si no existe. */
    public static int indiceTalla(String talla) {
        for (int i = 0; i < TALLAS.length; i++) {
            if (TALLAS[i].equalsIgnoreCase(talla)) return i;
        }
        return -1;
    }

    public static int indiceEstado(String estado) {
        for (int i = 0; i < ESTADOS_PEDIDO.length; i++) {
            if (ESTADOS_PEDIDO[i].equals(estado)) return i;
        }
        return -1;
    }
}
