package pit2027;

/**
 * Contrato de estrategia: cada política calcula el precio a partir de base diaria y duración.
 * Se usa para evitar un switch de descuentos dentro de Alquiler; un switch sería suficiente
 * si las reglas fueran pocas y no se esperara añadir políticas nuevas.
 */
public interface PoliticaPrecio {
    double calcularPrecio(int precioBaseDiario, long dias);
}
