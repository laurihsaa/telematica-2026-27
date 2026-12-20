package pit2027;

import java.util.Objects;

/** Convierte la opción elegida en consola en una estrategia de cálculo de precio. */
public final class FactoriaPoliticas {
    // La factoría no conserva estado; el constructor privado impide crear objetos innecesarios.
    // Si tuviera reglas configurables por usuario, tendría sentido inyectar una instancia.
    private FactoriaPoliticas() {
    }

    public static PoliticaPrecio getPolitica(PoliticasDePrecios politica) {
        // Null significa que falta la opción; se distingue de un nombre desconocido más abajo.
        Objects.requireNonNull(politica, "La política de precios no puede ser null");
        switch (politica) {
            case Normal:
                return new PrecioNormal();
            case TemporadaAlta:
                return new PrecioTemporadaAlta();
            case ClienteFrecuente:
                return new PrecioClienteFrecuente();
            case Oferton:
                return new PrecioOferton();
            default:
                // La selección no corresponde a una política soportada: es un argumento inválido,
                // no un estado interno del gestor.
                throw new IllegalArgumentException("Política de precios desconocida: " + politica);
        }
    }

    public static PoliticaPrecio getPolitica(String nombre) {
        // Se valida antes de normalizar para no convertir una ausencia en el texto "null".
        Objects.requireNonNull(nombre, "El nombre de la política no puede ser null");
        for (PoliticasDePrecios politica : PoliticasDePrecios.values()) {
            if (politica.name().equalsIgnoreCase(nombre.trim())) {
                return getPolitica(politica);
            }
        }
        // IllegalArgumentException permite a la consola avisar y pedir otra opción; una excepción
        // checked tendría sentido si el llamante debiera recuperarse de un fallo externo obligatorio.
        throw new IllegalArgumentException("Política de precios desconocida: " + nombre);
    }

    public static void main(String[] args) {
        int baseDiaria = 50;
        for (PoliticasDePrecios politica : PoliticasDePrecios.values()) {
            double precio = getPolitica(politica).calcularPrecio(baseDiaria, 8);
            System.out.println(politica + ": " + precio);
        }
    }
}
