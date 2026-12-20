package pit2027;

import org.json.JSONObject;

/** Vehículo de dos ruedas; añade la cilindrada y reutiliza los datos comunes de Vehiculo. */
public class Motocicleta extends Vehiculo {
    private final int cilindrada;

    public Motocicleta(String matricula, Categoria categoria, int annio, int cilindrada) {
        super(matricula, categoria, annio);
        if (cilindrada <= 0) {
            // El dato existe, pero no es válido para el dominio: IllegalArgumentException expresa
            // mejor este caso que una excepción de estado del objeto.
            throw new IllegalArgumentException("La cilindrada debe ser positiva");
        }
        this.cilindrada = cilindrada;
    }

    Motocicleta(JSONObject json) {
        this(json.getString("matricula"),
                Categoria.valueOf(json.getString("categoria")),
                json.getInt("annio"),
                json.getInt("cilindrada"));
        setDisponible(json.optBoolean("disponible", true));
    }

    @Override
    public String getTipo() {
        return "Motocicleta";
    }

    @Override
    public int getPrecioBase() {
        return precioPorCategoria();
    }

    public int getCilindrada() {
        return cilindrada;
    }

    @Override
    public JSONObject toJSONObject() {
        return super.toJSONObject().put("cilindrada", cilindrada);
    }
}
