package pit2027;

/**
 * Aplica el descuento de cliente frecuente: 20 % en los tres primeros días y 40 % después.
 * Está separado para que Alquiler no tenga que conocer cada fórmula; una regla fija muy simple
 * también podría formar parte de un switch central.
 */
public class PrecioClienteFrecuente implements PoliticaPrecio {
    @Override
    public double calcularPrecio(int precioBaseDiario, long dias) {
        ValidacionPrecio.validar(precioBaseDiario, dias);
        long diasDescuentoInicial = Math.min(dias, 3);
        long diasDescuentoAdicional = Math.max(0, dias - 3);
        return precioBaseDiario * 0.80 * diasDescuentoInicial
                + precioBaseDiario * 0.60 * diasDescuentoAdicional;
    }
}
