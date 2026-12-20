package pit2027;

/** Contrato de estrategia: cada política calcula el precio a partir de base diaria y duración. */
public interface PoliticaPrecio {
    double calcularPrecio(int precioBaseDiario, long dias);
}
