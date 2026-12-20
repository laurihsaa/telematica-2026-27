package pit2027;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Comprueba los importes de las estrategias y sus límites.
 * Los casos se separan para que un fallo identifique con claridad la regla afectada.
 * assertEquals compara el importe esperado con el real; el tercer argumento es la tolerancia
 * que JUnit exige para double. Se usa 0.0 porque estos casos esperan importes exactos; si el
 * cálculo incluyera redondeos fraccionarios, se elegiría una tolerancia explícita.
 */
public class PoliticaPrecioTest {
    /** Comprueba que la tarifa normal es el precio diario multiplicado por los días contratados. */
    @Test
    public void precioNormalMultiplicaBasePorDias() {
        assertEquals(200.0, new PrecioNormal().calcularPrecio(50, 4), 0.0);
    }

    /** Comprueba que la temporada alta duplica la tarifa normal para la misma duración. */
    @Test
    public void temporadaAltaDuplicaPrecioDiario() {
        assertEquals(400.0, new PrecioTemporadaAlta().calcularPrecio(50, 4), 0.0);
    }

    /**
     * Comprueba ambos lados del umbral de ocho días para distinguir la oferta diaria
     * del descuento adicional que empieza a partir de ese límite.
     */
    @Test
    public void ofertaAplicaDescuentoDiarioYDescuentoAdicionalDesdeOchoDias() {
        assertEquals(245.0, new PrecioOferton().calcularPrecio(50, 7), 0.0);
        assertEquals(252.0, new PrecioOferton().calcularPrecio(50, 8), 0.0);
    }

    /** Verifica los dos tramos de descuento para clientes frecuentes y su límite entre tramos. */
    @Test
    public void clienteFrecuenteAplicaDosTramosDeDescuento() {
        assertEquals(120.0, new PrecioClienteFrecuente().calcularPrecio(50, 3), 0.0);
        assertEquals(150.0, new PrecioClienteFrecuente().calcularPrecio(50, 4), 0.0);
    }

    /**
     * Comprueba que la factoría elige cada estrategia y normaliza mayúsculas y espacios
     * cuando recibe una política como texto.
     */
    @Test
    public void factoriaCreaLaEstrategiaSolicitada() {
        assertEquals(200.0, FactoriaPoliticas.getPolitica(PoliticasDePrecios.Normal)
                .calcularPrecio(50, 4), 0.0);
        assertEquals(800.0, FactoriaPoliticas.getPolitica(PoliticasDePrecios.TemporadaAlta)
                .calcularPrecio(50, 8), 0.0);
        assertEquals(270.0, FactoriaPoliticas.getPolitica(PoliticasDePrecios.ClienteFrecuente)
                .calcularPrecio(50, 8), 0.0);
        assertEquals(252.0, FactoriaPoliticas.getPolitica(PoliticasDePrecios.Oferton)
                .calcularPrecio(50, 8), 0.0);
        assertEquals(252.0, FactoriaPoliticas.getPolitica(" ofertON ")
                .calcularPrecio(50, 8), 0.0);
    }

    /** Usa expected para comprobar el rechazo de un nombre desconocido sin capturarlo manualmente. */
    @Test(expected = IllegalArgumentException.class)
    public void factoriaRechazaUnaPoliticaDesconocida() {
        FactoriaPoliticas.getPolitica("Desconocida");
    }

    /**
     * Recorre todas las políticas para evitar que alguna omita la validación común;
     * el try/catch permite comprobar también el mensaje y señalar qué política falló.
     */
    @Test
    public void todasLasPoliticasRechazanDuracionesNoPositivas() {
        for (PoliticasDePrecios politica : PoliticasDePrecios.values()) {
            try {
                FactoriaPoliticas.getPolitica(politica).calcularPrecio(50, 0);
                org.junit.Assert.fail("Se debe rechazar una duración de cero: " + politica);
            } catch (IllegalArgumentException expected) {
                assertEquals("La duración del alquiler debe ser positiva", expected.getMessage());
            }
        }
    }

    /** Comprueba que una tarifa inválida se rechaza en vez de calcular un precio engañoso. */
    @Test(expected = IllegalArgumentException.class)
    public void rechazaUnPrecioBaseNegativo() {
        new PrecioNormal().calcularPrecio(-1, 1);
    }
}
