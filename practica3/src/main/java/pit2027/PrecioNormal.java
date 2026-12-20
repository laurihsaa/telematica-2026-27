package pit2027;

/**
 * Política sin descuentos ni recargos: tarifa diaria por número de días.
 * Mantenerla como implementación del mismo contrato permite elegirla igual que las tarifas especiales.
 */
public class PrecioNormal implements PoliticaPrecio {
    @Override
    public double calcularPrecio(int precioBaseDiario, long dias) {
        ValidacionPrecio.validar(precioBaseDiario, dias);
        return precioBaseDiario * (double) dias;
    }
}
