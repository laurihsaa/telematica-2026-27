package pit2027;

/** Política de temporada alta, que duplica la tarifa diaria normal. */
public class PrecioTemporadaAlta implements PoliticaPrecio {
    @Override
    public double calcularPrecio(int precioBaseDiario, long dias) {
        ValidacionPrecio.validar(precioBaseDiario, dias);
        return precioBaseDiario * 2.0 * dias;
    }
}
