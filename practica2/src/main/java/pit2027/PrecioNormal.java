package pit2027;

/** Política sin descuentos ni recargos: tarifa diaria por número de días. */
public class PrecioNormal implements PoliticaPrecio {
    @Override
    public double calcularPrecio(int precioBaseDiario, long dias) {
        ValidacionPrecio.validar(precioBaseDiario, dias);
        return precioBaseDiario * (double) dias;
    }
}
