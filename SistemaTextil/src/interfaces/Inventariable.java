package interfaces;

/** Contrato de los materiales con stock (telas e insumos). Entre interfaces se usa extends. */
public interface Inventariable extends Consultable {
    String getUnidad();
    double getStock();
    double getStockMinimo();
    void descontar(double cantidad);

    default boolean bajoMinimo() {
        return getStock() < getStockMinimo();
    }
}
