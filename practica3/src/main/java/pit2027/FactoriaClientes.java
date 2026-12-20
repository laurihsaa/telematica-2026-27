package pit2027;

import java.util.Objects;

/** Centraliza la creación de clientes desde su representación JSON. */
public final class FactoriaClientes {
    // Es una utilidad sin estado, por eso se usa acceso estático en lugar de crear objetos factoria.
    // Una instancia sería preferible si cada creación dependiera de configuración.
    private FactoriaClientes() {
    }

    public static Cliente getCliente(String jsonString) {
        // El contrato del método exige JSON; requireNonNull evita un fallo menos claro dentro del parser.
        Objects.requireNonNull(jsonString, "El JSON del cliente no puede ser null");
        return new Cliente(jsonString);
    }
}
