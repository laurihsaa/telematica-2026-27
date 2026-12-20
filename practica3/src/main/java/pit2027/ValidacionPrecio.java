package pit2027;

/**
 * Comparte las comprobaciones de base y duración para evitar reglas distintas entre políticas.
 * Se usa este helper para no repetir condiciones; validarlas en cada estrategia sería otra opción,
 * pero facilitaría que una política olvidara una de ellas.
 */
final class ValidacionPrecio {
    private ValidacionPrecio() {
    }

    static void validar(int precioBaseDiario, long dias) {
        if (precioBaseDiario < 0) {
            // No se sustituye por cero: un valor por defecto ocultaría la entrada incorrecta
            // y produciría un precio que parecería válido.
            throw new IllegalArgumentException("El precio base diario no puede ser negativo");
        }
        if (dias <= 0) {
            // Duraciones cero o negativas también son argumentos inválidos; devolver cero ocultaría
            // el error y podría parecer un alquiler correcto.
            throw new IllegalArgumentException("La duración del alquiler debe ser positiva");
        }
    }
}
