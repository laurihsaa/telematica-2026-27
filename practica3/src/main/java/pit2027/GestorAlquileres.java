package pit2027;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Coordina catálogos, alquileres, consultas, consola y persistencia sin mover
 * esas responsabilidades al conversor JSON ni a las clases del dominio.
 */
public class GestorAlquileres {
    // Los catálogos conservan su lista para mantener referencias estables; alquileres puede sustituirse
    // tras validar una carga completa. final protege la referencia, no hace inmutable la colección.
    private List<Alquiler> alquileres = new ArrayList<>();
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Vehiculo> vehiculos = new ArrayList<>();
    private final ConversorAlquileresJson conversor = new ConversorAlquileresJson();

    public GestorAlquileres() {
        inicializarClientes();
        inicializarVehiculos();
    }

    private void inicializarClientes() {
        clientes.add(new Cliente("Clara Videncia", "001"));
        clientes.add(new Cliente("Aitor Menta", "002"));
        clientes.add(new Cliente("Lola Mento", "003"));
        clientes.add(new Cliente("Armando Guerra", "004"));
        clientes.add(new Cliente("Ana Lítica", "005"));
        clientes.add(new Cliente("Carmelo Cotón", "006"));
    }

    private void inicializarVehiculos() {
        vehiculos.add(new Turismo("TNA2020", Categoria.NORMAL, 2020, 5, 450.0));
        vehiculos.add(new Motocicleta("MNA2021", Categoria.NORMAL, 2021, 200));
        vehiculos.add(new VehiculoIndustrial("CNA2019", Categoria.NORMAL, 2019, 1400, 2));
        vehiculos.add(new Turismo("TSA2024", Categoria.SUPERIOR, 2024, 5, 550.0));
        vehiculos.add(new Motocicleta("MSA2021", Categoria.SUPERIOR, 2021, 500));
        vehiculos.add(new VehiculoIndustrial("CSA2025", Categoria.SUPERIOR, 2025, 2400, 3));
        vehiculos.add(new Turismo("TEA2026", Categoria.ESPECIAL, 2026, 7, 650.0));
        vehiculos.add(new Motocicleta("MEA2026", Categoria.ESPECIAL, 2026, 1000));
        vehiculos.add(new VehiculoIndustrial("CEA2025", Categoria.ESPECIAL, 2025, 4400, 5));
    }

    public List<Vehiculo> obtenerVehiculos(String tipo) {
        // Null se rechaza como incumplimiento del contrato; devolver una lista vacía ocultaría el error.
        Objects.requireNonNull(tipo, "El tipo de vehículo no puede ser null");
        return vehiculos.stream()
                .filter(vehiculo -> vehiculo.getTipo().equalsIgnoreCase(tipo))
                .collect(Collectors.toList());
    }

    public List<Vehiculo> obtenerVehiculos(String tipo, Categoria categoria) {
        // Ambos criterios son obligatorios en esta sobrecarga; devolver resultados parciales
        // confundiría una consulta incompleta con una búsqueda válida.
        Objects.requireNonNull(tipo, "El tipo de vehículo no puede ser null");
        Objects.requireNonNull(categoria, "La categoría no puede ser null");
        return vehiculos.stream()
                .filter(vehiculo -> vehiculo.getTipo().equalsIgnoreCase(tipo))
                .filter(vehiculo -> vehiculo.getCategoria() == categoria)
                .collect(Collectors.toList());
    }

    public void agregarAlquiler(Alquiler alquiler) {
        // requireNonNull identifica el dato ausente; las excepciones siguientes separan los
        // argumentos ajenos del estado válido pero ocupado del vehículo.
        Objects.requireNonNull(alquiler, "El alquiler no puede ser null");
        if (!clientes.contains(alquiler.getCliente())) {
            // IllegalArgumentException se usa para los datos recibidos que no pertenecen al catálogo;
            // IllegalStateException queda para el caso de disponibilidad comprobado después.
            throw new IllegalArgumentException("El cliente no pertenece a este gestor");
        }
        if (!vehiculos.contains(alquiler.getVehiculo())) {
            // No se crea un cliente o vehículo alternativo: el alquiler debe referirse al catálogo actual.
            throw new IllegalArgumentException("El vehículo no pertenece a este gestor");
        }
        if (!alquiler.getVehiculo().isDisponible()) {
            // El alquiler está bien formado, pero no se puede ejecutar mientras el vehículo esté ocupado.
            throw new IllegalStateException("El vehículo no está disponible");
        }
        alquileres.add(alquiler);
        alquiler.getVehiculo().setDisponible(false);
    }

    public List<Alquiler> obtenerAlquileres() {
        // Se entrega una copia independiente para que el llamante no pueda alterar el registro interno.
        // Collections.unmodifiableList sería alternativa si también quisiéramos prohibir cambios en la copia.
        return new ArrayList<>(alquileres);
    }

    public List<Alquiler> obtenerAlquileres(Cliente cliente) {
        // El parámetro es obligatorio para esta búsqueda; null no significa "todos" en esta API.
        Objects.requireNonNull(cliente, "El cliente no puede ser null");
        return alquileres.stream()
                .filter(alquiler -> alquiler.getCliente().getDni().equals(cliente.getDni()))
                .collect(Collectors.toList());
    }

    public boolean esClienteFrecuente(Cliente cliente, int umbral) {
        // requireNonNull diferencia cliente ausente de un cliente válido sin alquileres.
        Objects.requireNonNull(cliente, "El cliente no puede ser null");
        if (umbral < 0) {
            // Umbral negativo es un argumento inválido; devolver false ocultaría el error de llamada.
            throw new IllegalArgumentException("El umbral no puede ser negativo");
        }
        // count cuenta directamente los elementos filtrados sin crear otra lista intermedia;
        // un bucle sería más claro si además hubiera que acumular otros datos.
        return alquileres.stream()
                .filter(alquiler -> alquiler.getCliente().getDni().equals(cliente.getDni()))
                .count() >= umbral;
    }

    public void devolverAlquiler(Alquiler alquiler) {
        // Un alquiler ausente no equivale a una devolución correcta, así que falla explícitamente.
        Objects.requireNonNull(alquiler, "El alquiler no puede ser null");
        if (!alquileres.contains(alquiler)) {
            // La referencia no pertenece al gestor: IllegalArgumentException señala el argumento
            // incorrecto; IllegalStateException se reserva para una operación bloqueada por estado.
            throw new IllegalArgumentException("El alquiler no está registrado en este gestor");
        }
        alquiler.marcarDevuelto();
        String matricula = alquiler.getVehiculo().getMatricula();
        // anyMatch se detiene al encontrar otra reserva activa de esa matrícula; contar todas
        // las coincidencias sería innecesario cuando solo importa saber si existe alguna.
        // isDevuelto() solo consulta el booleano; negarlo selecciona alquileres activos sin mutarlos.
        boolean otroAlquilerActivo = alquileres.stream()
                .anyMatch(otro -> otro != alquiler
                        && !otro.isDevuelto()
                        && otro.getVehiculo().getMatricula().equals(matricula));
        if (!otroAlquilerActivo) {
            for (Vehiculo vehiculo : vehiculos) {
                if (vehiculo.getMatricula().equals(matricula)) {
                    vehiculo.setDisponible(true);
                }
            }
            alquiler.getVehiculo().setDisponible(true);
        }
    }

    public List<Cliente> obtenerClientes() {
        // Es una copia superficial: se protege la lista interna, aunque sus objetos siguen siendo los mismos.
        return new ArrayList<>(clientes);
    }

    public List<Vehiculo> obtenerTodosLosVehiculos() {
        // Se aplica el mismo criterio que a los clientes: copia de la lista, sin duplicar cada vehículo.
        return new ArrayList<>(vehiculos);
    }

    public List<Alquiler> buscarAlquileres(Cliente cliente, String tipoVehiculo,
            LocalDate fechaDesde, LocalDate fechaHasta) {
        // Una consulta incompleta o invertida se informa como entrada inválida, no como lista vacía.
        if ((fechaDesde == null) != (fechaHasta == null)) {
            throw new IllegalArgumentException("Debe indicar ambas fechas del intervalo.");
        }
        if (fechaDesde != null && fechaHasta.isBefore(fechaDesde)) {
            // El intervalo invertido es una consulta inválida; no se intercambian fechas en silencio.
            throw new IllegalArgumentException(
                    "La fecha final no puede ser anterior a la fecha inicial.");
        }
        if (tipoVehiculo != null && tipoVehiculo.trim().isEmpty()) {
            // Se rechaza texto vacío en vez de tratarlo como criterio ausente.
            throw new IllegalArgumentException("El tipo de vehículo no puede estar vacío.");
        }

        // Streams encadena filtros opcionales sin cambiar la lista; un bucle sería útil si hicieran
        // falta efectos secundarios, pero aquí solo construimos el resultado.
        return alquileres.stream()
                .filter(alquiler -> cliente == null
                        || alquiler.getCliente().getDni().equals(cliente.getDni()))
                .filter(alquiler -> tipoVehiculo == null
                        || alquiler.getVehiculo().getTipo().equalsIgnoreCase(tipoVehiculo.trim()))
                .filter(alquiler -> fechaDesde == null
                        || (!alquiler.getFechaInicio().isBefore(fechaDesde)
                        && !alquiler.getFechaInicio().isAfter(fechaHasta)))
                .collect(Collectors.toList());
    }

    public List<Alquiler> obtenerAlquileresOrdenadosPorFecha() {
        // sorted crea un resultado nuevo; Collections.sort alteraría la lista guardada.
        // El method reference evita una lambda equivalente: alquiler -> alquiler.getFechaInicio().
        return alquileres.stream()
                .sorted(Comparator.comparing(Alquiler::getFechaInicio))
                .collect(Collectors.toList());
    }

    public InformeAlquileres generarInformeAlquileres() {
        long total = alquileres.stream().count();
        // groupingBy y counting agrupan y cuentan declarativamente; un bucle sería alternativa
        // si el recuento necesitara reglas de acumulación más complejas.
        Map<String, Long> recuentoPorTipo = alquileres.stream()
                .collect(Collectors.groupingBy(
                        alquiler -> alquiler.getVehiculo().getTipo(),
                        // TreeMap mantiene las claves ordenadas al mostrar el informe;
                        // HashMap sería suficiente si el orden no importara.
                        TreeMap::new,
                        Collectors.counting()));
        return new InformeAlquileres(total, recuentoPorTipo);
    }

    /** Resultado de solo lectura para que quien consulta no altere el informe. */
    public static final class InformeAlquileres {
        private final long total;
        private final Map<String, Long> recuentoPorTipo;

        private InformeAlquileres(long total, Map<String, Long> recuentoPorTipo) {
            this.total = total;
            // Copiar antes de envolver el mapa impide que el llamante conserve una referencia mutable.
            this.recuentoPorTipo = Collections.unmodifiableMap(
                    new LinkedHashMap<>(recuentoPorTipo));
        }

        public long getTotal() {
            return total;
        }

        public Map<String, Long> getRecuentoPorTipo() {
            return recuentoPorTipo;
        }
    }

    public void guardarAlquileres(String nombreFichero) throws IOException {
        // IOException se propaga para que la consola decida cómo informar; el gestor no imprime aquí.
        Path ruta = Paths.get(Objects.requireNonNull(nombreFichero, "La ruta no puede ser null"));
        String textoJson = conversor.serializar(obtenerAlquileres());
        // try-with-resources cierra también ante errores; un finally manual es alternativa para
        // recursos con cierre especial o que no implementan AutoCloseable.
        try (BufferedWriter escritor = Files.newBufferedWriter(ruta, StandardCharsets.UTF_8)) {
            escritor.write(textoJson);
        }
    }

    public void cargarAlquileres(String nombreFichero) throws IOException {
        // readAllBytes es suficiente para ficheros pequeños; BufferedReader escala mejor con archivos grandes.
        Path ruta = Paths.get(Objects.requireNonNull(nombreFichero, "La ruta no puede ser null"));
        String textoJson = new String(Files.readAllBytes(ruta), StandardCharsets.UTF_8);
        // Se convierte todo primero: si hay error, la lista actual sigue intacta. IOException se
        // propaga para que el llamante decida si informa del error o prueba otra ruta.
        List<Alquiler> alquileresRecuperados = conversor.deserializar(
                textoJson, clientes, vehiculos);
        Set<String> matriculasOcupadas = alquileresRecuperados.stream()
                .filter(alquiler -> !alquiler.isDevuelto())
                .map(alquiler -> alquiler.getVehiculo().getMatricula())
                .collect(Collectors.toSet());
        for (Vehiculo vehiculo : vehiculos) {
            vehiculo.setDisponible(!matriculasOcupadas.contains(vehiculo.getMatricula()));
        }
        alquileres = alquileresRecuperados;
    }

    public void guardarDatos(String nombreFichero) throws IOException {
        // Files.write abre y cierra el archivo para una escritura puntual; BufferedWriter sirve mejor
        // si se desea emitir el JSON por partes o manejar archivos grandes.
        Path ruta = Paths.get(Objects.requireNonNull(nombreFichero, "La ruta no puede ser null"));
        JSONObject datos = new JSONObject()
                .put("clientes", serializarClientes())
                .put("vehiculos", serializarVehiculos())
                .put("alquileres", serializarAlquileres());
        Files.write(ruta, datos.toString(2).getBytes(StandardCharsets.UTF_8));
    }

    public void cargarDatos(String nombreFichero) throws IOException {
        // Se prepara todo en colecciones temporales y se sustituye el estado solo al final;
        // así un error de conversión no deja catálogos parciales.
        // La lectura del archivo usa IOException, distinta de los errores de contenido tratados
        // como IllegalArgumentException a continuación.
        Path ruta = Paths.get(Objects.requireNonNull(nombreFichero, "La ruta no puede ser null"));
        String contenido = new String(Files.readAllBytes(ruta), StandardCharsets.UTF_8);
        JSONObject datos = new JSONObject(contenido);

        List<Cliente> nuevosClientes = new ArrayList<>();
        Map<String, Cliente> clientesPorDni = new HashMap<>();
        JSONArray jsonClientes = datos.getJSONArray("clientes");
        for (int i = 0; i < jsonClientes.length(); i++) {
            Cliente cliente = FactoriaClientes.getCliente(jsonClientes.getJSONObject(i).toString());
            // Map.put devuelve el valor anterior: sirve para detectar duplicados en una sola búsqueda.
            // Un containsKey seguido de put también funcionaría, pero consultaría el mapa dos veces.
            if (clientesPorDni.put(cliente.getDni(), cliente) != null) {
                // Un DNI duplicado haría ambigua la asociación de alquileres; se rechaza el fichero
                // en vez de conservar silenciosamente el último registro.
                throw new IllegalArgumentException("DNI duplicado en el fichero: " + cliente.getDni());
            }
            nuevosClientes.add(cliente);
        }

        List<Vehiculo> nuevosVehiculos = new ArrayList<>();
        Map<String, Vehiculo> vehiculosPorMatricula = new HashMap<>();
        JSONArray jsonVehiculos = datos.getJSONArray("vehiculos");
        for (int i = 0; i < jsonVehiculos.length(); i++) {
            Vehiculo vehiculo = FactoriaVehiculos.getVehiculo(jsonVehiculos.getJSONObject(i).toString());
            // Se aplica la misma comprobación de clave única que a los clientes.
            if (vehiculosPorMatricula.put(vehiculo.getMatricula(), vehiculo) != null) {
                // La matrícula identifica un vehículo; si se repite no se puede reconstruir
                // una referencia única para los alquileres.
                throw new IllegalArgumentException(
                        "Matrícula duplicada en el fichero: " + vehiculo.getMatricula());
            }
            nuevosVehiculos.add(vehiculo);
        }

        List<Alquiler> nuevosAlquileres = new ArrayList<>();
        Set<String> vehiculosOcupados = new HashSet<>();
        JSONArray jsonAlquileres = datos.getJSONArray("alquileres");
        for (int i = 0; i < jsonAlquileres.length(); i++) {
            JSONObject jsonAlquiler = jsonAlquileres.getJSONObject(i);
            String dni = jsonAlquiler.getJSONObject("cliente").getString("dni");
            String matricula = jsonAlquiler.getJSONObject("vehiculo").getString("matricula");
            Cliente cliente = clientesPorDni.get(dni);
            Vehiculo vehiculo = vehiculosPorMatricula.get(matricula);
            if (cliente == null || vehiculo == null) {
                // No se fabrican objetos durante la carga: las referencias desconocidas indican
                // que el fichero no corresponde a sus propios catálogos.
                throw new IllegalArgumentException(
                        "El alquiler hace referencia a un cliente o vehículo inexistente");
            }
            Alquiler alquiler = FactoriaAlquileres.getAlquiler(jsonAlquiler, cliente, vehiculo);
            if (!alquiler.isDevuelto()) {
                // Set.add informa si la matrícula ya estaba registrada; una lista con contains
                // también serviría, pero sería menos eficiente al crecer el fichero.
                if (!vehiculosOcupados.add(matricula)) {
                    // Solo puede existir un alquiler activo por vehículo; rechazar evita restaurar
                    // un estado imposible para la aplicación.
                    throw new IllegalArgumentException(
                            "Hay más de un alquiler activo para el vehículo: " + matricula);
                }
                if (vehiculo.isDisponible()) {
                    // El estado guardado contradice el alquiler activo, por lo que la carga se aborta
                    // en vez de corregir silenciosamente los datos de entrada.
                    throw new IllegalArgumentException(
                            "Un vehículo con un alquiler activo no puede figurar disponible: " + matricula);
                }
            }
            nuevosAlquileres.add(alquiler);
        }

        // Se conservan las listas finales del gestor y se reemplaza su contenido solo tras validar
        // todo el fichero; crear objetos antes no modifica todavía el estado visible.
        clientes.clear();
        clientes.addAll(nuevosClientes);
        vehiculos.clear();
        vehiculos.addAll(nuevosVehiculos);
        alquileres.clear();
        alquileres.addAll(nuevosAlquileres);
    }

    // Los bucles conservan el orden del catálogo y añaden cada conversión al array JSON;
    // Streams también servirían, pero no simplifican esta operación con efectos de inserción.
    private JSONArray serializarClientes() {
        JSONArray resultado = new JSONArray();
        for (Cliente cliente : clientes) {
            resultado.put(cliente.toJSONObject());
        }
        return resultado;
    }

    private JSONArray serializarVehiculos() {
        JSONArray resultado = new JSONArray();
        for (Vehiculo vehiculo : vehiculos) {
            resultado.put(vehiculo.toJSONObject());
        }
        return resultado;
    }

    private JSONArray serializarAlquileres() {
        JSONArray resultado = new JSONArray();
        for (Alquiler alquiler : alquileres) {
            resultado.put(alquiler.toJSONObject());
        }
        return resultado;
    }

    public Cliente identificarCliente() {
        // El bucle mantiene el menú disponible ante una opción incorrecta; -1 actúa como salida
        // normal y devuelve null, en vez de lanzar una excepción por una cancelación del usuario.
        while (true) {
            System.out.println("Clientes:");
            for (int i = 0; i < clientes.size(); i++) {
                Cliente cliente = clientes.get(i);
                System.out.println(i + " -> " + cliente.getNombre() + " (" + cliente.getDni() + ")");
            }
            System.out.println("Número de cliente (-1 para volver):");
            int indice = KeyBoard.readInt();
            if (indice == -1) {
                return null;
            }
            if (indice >= 0 && indice < clientes.size()) {
                return clientes.get(indice);
            }
            System.out.println("Número de cliente inválido.");
        }
    }

    public Vehiculo seleccionarVehiculo(Cliente cliente) {
        Objects.requireNonNull(cliente, "El cliente no puede ser null");
        String tipo;
        // Se repite la pregunta hasta recibir una opción válida; un número de intentos fijo
        // obligaría al usuario a reiniciar la operación tras varios errores.
        while (true) {
            System.out.println("Tipo: 1) Turismo  2) Motocicleta  3) Vehículo industrial");
            int opcion = KeyBoard.readInt();
            // if/else asigna el texto asociado a cada número; switch sería otra opción equivalente.
            // break sale del bucle de entrada al elegir un tipo válido, no del método completo.
            if (opcion == 1) {
                tipo = "Turismo";
                break;
            } else if (opcion == 2) {
                tipo = "Motocicleta";
                break;
            } else if (opcion == 3) {
                tipo = "VehiculoIndustrial";
                break;
            }
            System.out.println("Tipo de vehículo inválido.");
        }

        while (true) {
            System.out.println("Categoría: 1) Normal  2) Especial  3) Superior  4) Cualquiera");
            int opcion = KeyBoard.readInt();
            Categoria categoria = null;
            if (opcion == 1) {
                categoria = Categoria.NORMAL;
            } else if (opcion == 2) {
                categoria = Categoria.ESPECIAL;
            } else if (opcion == 3) {
                categoria = Categoria.SUPERIOR;
            } else if (opcion != 4) {
                System.out.println("Categoría inválida.");
                // continue vuelve a pedir la categoría sin ejecutar la búsqueda con una opción inválida.
                continue;
            }

            // Se construye una lista aparte para no alterar el catálogo; el bucle selecciona
            // explícitamente solo los candidatos disponibles.
            List<Vehiculo> disponibles = new ArrayList<>();
            // El ternario elige la búsqueda con o sin categoría; un if/else sería más legible
            // si cada alternativa necesitara varias instrucciones.
            List<Vehiculo> candidatos = categoria == null
                    ? obtenerVehiculos(tipo)
                    : obtenerVehiculos(tipo, categoria);
            for (Vehiculo vehiculo : candidatos) {
                if (vehiculo.isDisponible()) {
                    disponibles.add(vehiculo);
                }
            }
            if (disponibles.isEmpty()) {
                System.out.println("No hay vehículos disponibles con esos criterios.");
                return null;
            }

            for (int i = 0; i < disponibles.size(); i++) {
                System.out.println(i + " -> " + disponibles.get(i));
            }
            System.out.println("Seleccione un vehículo:");
            int indice = KeyBoard.readInt();
            if (indice >= 0 && indice < disponibles.size()) {
                return disponibles.get(indice);
            }
            System.out.println("Selección inválida.");
        }
    }

    public void menuPrincipal() {
        boolean salir = false;
        // El indicador permite volver al menú tras cada acción; return terminaría el método
        // en el primer uso y break solo saldría del switch, no del bucle.
        while (!salir) {
            System.out.println("\nGestión de alquileres");
            System.out.println("1) Alquilar  2) Devolver  3) Historial");
            System.out.println("4) Guardar datos P2  5) Recuperar datos P2");
            System.out.println("6) Consultas P3  7) Guardar alquileres P3");
            System.out.println("8) Recuperar alquileres P3  0) Salir");
            int opcion = KeyBoard.readInt();
            // switch expresa opciones discretas del menú; una cadena de if/else sería equivalente,
            // pero menos cómoda de recorrer cuando se añaden casos.
            switch (opcion) {
                // Cada break evita continuar en el siguiente caso del switch; sin ellos habría
                // ejecución en cascada, comportamiento que aquí no se desea.
                case 1:
                    gestionarNuevoAlquiler();
                    break;
                case 2:
                    gestionarDevolucion();
                    break;
                case 3:
                    Cliente cliente = identificarCliente();
                    if (cliente != null) {
                        for (Alquiler alquiler : obtenerAlquileres(cliente)) {
                            System.out.println(alquiler);
                        }
                    }
                    break;
                case 4:
                    guardarDesdeConsola();
                    break;
                case 5:
                    cargarDesdeConsola();
                    break;
                case 6:
                    menuConsultas();
                    break;
                case 7:
                    guardarAlquileresDesdeConsola();
                    break;
                case 8:
                    cargarAlquileresDesdeConsola();
                    break;
                case 0:
                    salir = true;
                    break;
                default:
                    System.out.println("Opción inválida.");
            }
        }
    }

    private void menuConsultas() {
        boolean volver = false;
        while (!volver) {
            System.out.println("\nConsultas de alquileres");
            System.out.println("1) Por cliente  2) Por tipo  3) Por intervalo de fechas");
            System.out.println("4) Cliente y tipo  5) Cliente y fechas  6) Tipo y fechas");
            System.out.println("7) Ordenar por fecha  8) Informe  0) Volver");
            int opcion = KeyBoard.readInt();
            try {
                // El switch despacha las consultas; el bloque try captura entradas inválidas
                // en un único punto porque todas se notifican y permiten volver al menú.
                switch (opcion) {
                    case 1: {
                        Cliente cliente = identificarCliente();
                        if (cliente != null) {
                            mostrarAlquileres(buscarAlquileres(cliente, null, null, null));
                        }
                        break;
                    }
                    case 2:
                        mostrarAlquileres(buscarAlquileres(null, leerTipoVehiculo(), null, null));
                        break;
                    case 3: {
                        IntervaloFechas intervalo = leerIntervaloFechas();
                        mostrarAlquileres(buscarAlquileres(
                                null, null, intervalo.desde, intervalo.hasta));
                        break;
                    }
                    case 4: {
                        Cliente cliente = identificarCliente();
                        if (cliente != null) {
                            mostrarAlquileres(buscarAlquileres(
                                    cliente, leerTipoVehiculo(), null, null));
                        }
                        break;
                    }
                    case 5: {
                        Cliente cliente = identificarCliente();
                        if (cliente != null) {
                            IntervaloFechas intervalo = leerIntervaloFechas();
                            mostrarAlquileres(buscarAlquileres(
                                    cliente, null, intervalo.desde, intervalo.hasta));
                        }
                        break;
                    }
                    case 6: {
                        String tipo = leerTipoVehiculo();
                        IntervaloFechas intervalo = leerIntervaloFechas();
                        mostrarAlquileres(buscarAlquileres(
                                null, tipo, intervalo.desde, intervalo.hasta));
                        break;
                    }
                    case 7:
                        mostrarAlquileres(obtenerAlquileresOrdenadosPorFecha());
                        break;
                    case 8:
                        mostrarInforme(generarInformeAlquileres());
                        break;
                    case 0:
                        volver = true;
                        break;
                    default:
                        System.out.println("Opción inválida.");
                }
            } catch (IllegalArgumentException exception) {
                // El usuario puede corregir la opción; se informa y se deja abierto el menú.
                System.err.println("No se pudo realizar la consulta: " + exception.getMessage());
            }
        }
    }

    private String leerTipoVehiculo() {
        System.out.println("Tipo (Turismo, Motocicleta o VehiculoIndustrial):");
        return KeyBoard.readString().trim();
    }

    private IntervaloFechas leerIntervaloFechas() {
        LocalDate desde = leerFecha("Fecha inicial (yyyy-MM-dd):");
        LocalDate hasta = leerFecha("Fecha final (yyyy-MM-dd):");
        return new IntervaloFechas(desde, hasta);
    }

    private LocalDate leerFecha(String mensaje) {
        // La fecha se vuelve a pedir cuando parse falla; propagar la excepción obligaría a cerrar
        // el flujo de consola aunque el usuario pudiera corregir el formato.
        while (true) {
            System.out.println(mensaje);
            String texto = KeyBoard.readString().trim();
            try {
                return LocalDate.parse(texto);
            } catch (java.time.format.DateTimeParseException exception) {
                // La fecha mal escrita se puede volver a introducir; no hace falta cerrar la consola.
                System.out.println("Fecha inválida; use el formato yyyy-MM-dd.");
            }
        }
    }

    private void mostrarAlquileres(List<Alquiler> resultado) {
        if (resultado.isEmpty()) {
            System.out.println("No hay alquileres que coincidan.");
            return;
        }
        for (Alquiler alquiler : resultado) {
            System.out.println(alquiler);
        }
    }

    private void mostrarInforme(InformeAlquileres informe) {
        System.out.println("Total de alquileres: " + informe.getTotal());
        for (Map.Entry<String, Long> entrada : informe.getRecuentoPorTipo().entrySet()) {
            System.out.println(entrada.getKey() + ": " + entrada.getValue());
        }
    }

    /** Mantiene juntas las dos fechas para no pasar un intervalo incompleto. */
    private static final class IntervaloFechas {
        private final LocalDate desde;
        private final LocalDate hasta;

        private IntervaloFechas(LocalDate desde, LocalDate hasta) {
            this.desde = desde;
            this.hasta = hasta;
        }
    }

    private void guardarAlquileresDesdeConsola() {
        System.out.println("Fichero de destino:");
        // Multi-catch comparte una misma respuesta para dos errores recuperables; catches separados
        // serían preferibles si cada tipo necesitara un mensaje o una recuperación distintos.
        try {
            guardarAlquileres(KeyBoard.readString());
            System.out.println("Alquileres guardados.");
        } catch (IOException | IllegalArgumentException exception) {
            // La consola informa de errores recuperables y continúa; no se captura Exception en
            // general porque eso podría esconder fallos de programación.
            System.err.println("No se pudieron guardar los alquileres: " + exception.getMessage());
        }
    }

    private void cargarAlquileresDesdeConsola() {
        System.out.println("Fichero que desea recuperar:");
        // Ambos errores se presentan igual al usuario; si el tratamiento difiriera, se separarían.
        try {
            cargarAlquileres(KeyBoard.readString());
            System.out.println("Alquileres recuperados.");
        } catch (IOException | IllegalArgumentException exception) {
            // Se capturan solo fallos previstos de archivo y conversión para mantener el estado usable.
            System.err.println("No se pudieron recuperar los alquileres: "
                    + exception.getMessage());
        }
    }

    private void gestionarNuevoAlquiler() {
        Cliente cliente = identificarCliente();
        if (cliente == null) {
            return;
        }
        Vehiculo vehiculo = seleccionarVehiculo(cliente);
        if (vehiculo == null) {
            return;
        }
        System.out.println("Número de días del alquiler:");
        int dias = KeyBoard.readInt();
        if (dias <= 0) {
            System.out.println("La duración debe ser positiva.");
            return;
        }

        PoliticasDePrecios politica = esClienteFrecuente(cliente, 3)
                ? PoliticasDePrecios.ClienteFrecuente
                : PoliticasDePrecios.Normal;
        // El operador ternario resuelve estas dos tarifas; con más criterios convendría un if/switch.
        LocalDate inicio = LocalDate.now();
        Alquiler alquiler = new Alquiler(vehiculo, cliente, inicio, inicio.plusDays(dias - 1), politica);
        agregarAlquiler(alquiler);
        System.out.println("Alquiler realizado con tarifa " + politica
                + ". Precio: " + alquiler.calcularPrecioAlquiler());
    }

    private void gestionarDevolucion() {
        Cliente cliente = identificarCliente();
        if (cliente == null) {
            return;
        }
        List<Alquiler> activos = new ArrayList<>();
        for (Alquiler alquiler : obtenerAlquileres(cliente)) {
            if (!alquiler.isDevuelto()) {
                activos.add(alquiler);
            }
        }
        if (activos.isEmpty()) {
            System.out.println("No hay alquileres pendientes de devolución.");
            return;
        }
        for (int i = 0; i < activos.size(); i++) {
            System.out.println(i + " -> " + activos.get(i));
        }
        System.out.println("Seleccione el alquiler que desea devolver:");
        int indice = KeyBoard.readInt();
        if (indice < 0 || indice >= activos.size()) {
            System.out.println("Selección inválida.");
            return;
        }
        devolverAlquiler(activos.get(indice));
        System.out.println("Vehículo devuelto.");
    }

    private void guardarDesdeConsola() {
        System.out.println("Fichero de destino:");
        try {
            guardarDatos(KeyBoard.readString());
            System.out.println("Datos guardados.");
        } catch (IOException exception) {
            // El fallo de escritura se informa aquí, donde se conoce el canal de consola.
            System.err.println("No se pudieron guardar los datos: " + exception.getMessage());
        }
    }

    private void cargarDesdeConsola() {
        System.out.println("Fichero que desea recuperar:");
        try {
            cargarDatos(KeyBoard.readString());
            System.out.println("Datos recuperados.");
        } catch (IOException | RuntimeException exception) {
            // JSON mal formado genera excepciones de ejecución; aquí se informa del fichero inválido.
            // En código de biblioteca convendría capturar solo JSONException y propagar lo demás.
            System.err.println("No se pudieron recuperar los datos: " + exception.getMessage());
        }
    }

    public void listarAlquileres() {
        for (Alquiler alquiler : alquileres) {
            System.out.println(alquiler);
        }
    }

    public void listarVehiculos() {
        for (Vehiculo vehiculo : vehiculos) {
            System.out.println(vehiculo);
        }
    }

    public static void main(String[] args) {
        new GestorAlquileres().menuPrincipal();
    }
}
