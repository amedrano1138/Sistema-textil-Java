package interfaces;

/** Contrato de lo que puede facturarse (pedido de producción). */
public interface Facturable {
    double calcularSubtotal();
    double calcularDescuento();
    double calcularIGV();
    double calcularTotal();
}
