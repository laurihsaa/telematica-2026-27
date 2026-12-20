package pit2027;

/**
 * Política de temporada alta, que duplica la tarifa diaria normal.
 * Una clase separada deja la tarifa base intacta y facilita probar cada regla por separado.
 */
public class PrecioTemporadaAlta implements PoliticaPrecio {
    @Override
    public double calcularPrecio(int precioBaseDiario, long dias) {
        ValidacionPrecio.validar(precioBaseDiario, dias);
        return precioBaseDiario * 2.0 * dias;
    }
}
