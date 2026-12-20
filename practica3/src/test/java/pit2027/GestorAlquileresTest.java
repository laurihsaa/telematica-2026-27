package pit2027;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Verifica el ciclo de vida de los alquileres, las consultas y la persistencia.
 * Los ficheros temporales mantienen las pruebas aisladas de datos del usuario o del proyecto.
 * assertTrue/assertFalse comprueban predicados booleanos de forma directa; assertEquals compara
 * cantidades y valores. assertSame/assertNotSame comprueban identidad de referencia, no igualdad
 * de contenido, necesaria aquí para verificar que alquileres reutilizan el catálogo del gestor.
 */
public class GestorAlquileresTest {
    // JUnit crea y limpia esta carpeta para cada prueba; usar rutas fijas dejaría residuos
    // y podría hacer que el resultado dependiera de una ejecución anterior.
    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /** Comprueba el filtrado por tipo y categoría, incluido el resultado vacío para un tipo ausente. */
    @Test
    public void filtraVehiculosPorTipoYCategoria() {
        GestorAlquileres gestor = new GestorAlquileres();

        assertEquals(3, gestor.obtenerVehiculos("Turismo").size());
        assertEquals(1, gestor.obtenerVehiculos("Motocicleta", Categoria.SUPERIOR).size());
        assertEquals(0, gestor.obtenerVehiculos("Avion").size());
    }

    /** Comprueba que registrar y devolver un alquiler actualiza su estado y disponibilidad. */
    @Test
    public void registraFiltraYDevuelveAlquileres() {
        GestorAlquileres gestor = new GestorAlquileres();
        Cliente cliente = gestor.obtenerClientes().get(0);
        Vehiculo vehiculo = gestor.obtenerVehiculos("Turismo", Categoria.NORMAL).get(0);
        Alquiler alquiler = new Alquiler(vehiculo, cliente,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 2));

        gestor.agregarAlquiler(alquiler);
        assertFalse(vehiculo.isDisponible());
        assertEquals(1, gestor.obtenerAlquileres(cliente).size());
        assertFalse(gestor.esClienteFrecuente(cliente, 2));

        gestor.devolverAlquiler(alquiler);
        assertTrue(alquiler.isDevuelto());
        assertTrue(vehiculo.isDisponible());
    }

    /** Comprueba que el cliente alcanza la condición de frecuente justo al llegar al umbral. */
    @Test
    public void consideraFrecuenteAlClienteAlAlcanzarElUmbral() {
        GestorAlquileres gestor = new GestorAlquileres();
        Cliente cliente = gestor.obtenerClientes().get(0);
        List<Vehiculo> vehiculos = gestor.obtenerTodosLosVehiculos();

        assertFalse(gestor.esClienteFrecuente(cliente, 3));
        for (int i = 0; i < 3; i++) {
            gestor.agregarAlquiler(new Alquiler(vehiculos.get(i), cliente,
                    LocalDate.of(2026, 1, i + 1), LocalDate.of(2026, 1, i + 1)));
        }
        assertTrue(gestor.esClienteFrecuente(cliente, 3));
    }

    /**
     * Registra 1200 alquileres para detectar límites artificiales; el módulo cíclico reutiliza
     * vehículos después de devolverlos, en lugar de depender de disponer de 1200 vehículos.
     */
    @Test
    public void registraMasDeMilAlquileresSinLimiteArtificial() {
        GestorAlquileres gestor = new GestorAlquileres();
        Cliente cliente = gestor.obtenerClientes().get(0);
        List<Vehiculo> vehiculos = gestor.obtenerTodosLosVehiculos();

        for (int i = 0; i < 1200; i++) {
            Vehiculo vehiculo = vehiculos.get(i % vehiculos.size());
            Alquiler alquiler = new Alquiler(vehiculo, cliente,
                    LocalDate.of(2026, 1, 1).plusDays(i),
                    LocalDate.of(2026, 1, 1).plusDays(i));
            gestor.agregarAlquiler(alquiler);
            gestor.devolverAlquiler(alquiler);
        }

        assertEquals(1200, gestor.obtenerAlquileres().size());
    }

    /** Usa expected para verificar que un vehículo ocupado no admite otro alquiler activo. */
    @Test(expected = IllegalStateException.class)
    public void noPermiteAlquilarDosVecesUnVehiculoNoDisponible() {
        GestorAlquileres gestor = new GestorAlquileres();
        Cliente cliente = gestor.obtenerClientes().get(0);
        Vehiculo vehiculo = gestor.obtenerVehiculos("Turismo").get(0);
        gestor.agregarAlquiler(new Alquiler(vehiculo, cliente,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 1)));
        gestor.agregarAlquiler(new Alquiler(vehiculo, cliente,
                LocalDate.of(2026, 1, 2), LocalDate.of(2026, 1, 2)));
    }

    /** Comprueba que el gestor rechaza clientes que no pertenecen a su catálogo. */
    @Test(expected = IllegalArgumentException.class)
    public void noPermiteRegistrarUnAlquilerDeUnClienteAjenoAlGestor() {
        GestorAlquileres gestor = new GestorAlquileres();
        Vehiculo vehiculo = gestor.obtenerVehiculos("Turismo").get(0);
        Cliente clienteAjeno = new Cliente("Cliente externo", "EXT");

        gestor.agregarAlquiler(new Alquiler(vehiculo, clienteAjeno,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 1)));
    }

    /**
     * Comprueba que guardar y cargar restaura catálogos, relaciones y disponibilidad.
     * throws Exception deja que JUnit marque cualquier error de E/S como fallo, sin ocultarlo
     * dentro de un catch que solo reenvíe la excepción.
     */
    @Test
    public void guardaYRecuperaClientesVehiculosAlquileresYDisponibilidad() throws Exception {
        GestorAlquileres original = new GestorAlquileres();
        Cliente cliente = original.obtenerClientes().get(0);
        Vehiculo vehiculo = original.obtenerVehiculos("Turismo", Categoria.NORMAL).get(0);
        original.agregarAlquiler(new Alquiler(vehiculo, cliente,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 3),
                PoliticasDePrecios.Oferton));
        File fichero = temporaryFolder.newFile("datos.json");
        original.guardarDatos(fichero.getAbsolutePath());

        GestorAlquileres recuperado = new GestorAlquileres();
        recuperado.cargarDatos(fichero.getAbsolutePath());
        List<Alquiler> alquileres = recuperado.obtenerAlquileres();

        assertEquals(original.obtenerClientes().size(), recuperado.obtenerClientes().size());
        assertEquals(original.obtenerTodosLosVehiculos().size(),
                recuperado.obtenerTodosLosVehiculos().size());
        assertEquals(1, alquileres.size());
        assertEquals(PoliticasDePrecios.Oferton, alquileres.get(0).getPoliticaPrecio());
        assertSame(recuperado.obtenerClientes().get(0), alquileres.get(0).getCliente());
        assertSame(recuperado.obtenerVehiculos("Turismo", Categoria.NORMAL).get(0),
                alquileres.get(0).getVehiculo());
        assertFalse(alquileres.get(0).getVehiculo().isDisponible());
        assertNotSame(original.obtenerClientes().get(0), recuperado.obtenerClientes().get(0));
    }

    /**
     * Verifica que un fichero inválido se rechaza sin reemplazar el estado ya existente.
     * El catch manual permite comprobar el estado después del error; expected no permitiría
     * continuar con esas aserciones posteriores a la excepción.
     */
    @Test
    public void rechazaDosAlquileresActivosDelMismoVehiculoSinCambiarElGestor() throws Exception {
        GestorAlquileres original = new GestorAlquileres();
        Cliente cliente = original.obtenerClientes().get(0);
        Vehiculo vehiculo = original.obtenerVehiculos("Turismo", Categoria.NORMAL).get(0);
        original.agregarAlquiler(new Alquiler(vehiculo, cliente,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 1)));
        File fichero = temporaryFolder.newFile("datos-duplicados.json");
        original.guardarDatos(fichero.getAbsolutePath());

        JSONObject datos = new JSONObject(new String(
                Files.readAllBytes(fichero.toPath()), StandardCharsets.UTF_8));
        JSONArray alquileres = datos.getJSONArray("alquileres");
        alquileres.put(new JSONObject(alquileres.getJSONObject(0).toString()));
        Files.write(fichero.toPath(), datos.toString(2).getBytes(StandardCharsets.UTF_8));

        GestorAlquileres destino = new GestorAlquileres();
        List<Cliente> clientesAntes = destino.obtenerClientes();
        List<Vehiculo> vehiculosAntes = destino.obtenerTodosLosVehiculos();
        try {
            destino.cargarDatos(fichero.getAbsolutePath());
            org.junit.Assert.fail("Se deben rechazar alquileres activos duplicados");
        } catch (IllegalArgumentException expected) {
            assertEquals(0, destino.obtenerAlquileres().size());
            assertSame(clientesAntes.get(0), destino.obtenerClientes().get(0));
            assertSame(vehiculosAntes.get(0), destino.obtenerTodosLosVehiculos().get(0));
        }
    }

    /** Prueba filtros individuales y combinados, con ambos extremos del intervalo incluidos. */
    @Test
    public void filtraPorCriteriosIndividualesYParejasConFechasInclusivas() {
        GestorAlquileres gestor = new GestorAlquileres();
        Cliente primero = gestor.obtenerClientes().get(0);
        Cliente segundo = gestor.obtenerClientes().get(1);
        List<Vehiculo> vehiculos = gestor.obtenerTodosLosVehiculos();

        registrarYDevolver(gestor, primero, vehiculos.get(0), LocalDate.of(2026, 1, 10));
        registrarYDevolver(gestor, segundo, vehiculos.get(1), LocalDate.of(2026, 1, 15));
        registrarYDevolver(gestor, primero, vehiculos.get(2), LocalDate.of(2026, 1, 20));
        registrarYDevolver(gestor, primero, vehiculos.get(3), LocalDate.of(2026, 2, 10));

        assertEquals(3, gestor.buscarAlquileres(primero, null, null, null).size());
        assertEquals(2, gestor.buscarAlquileres(null, "turismo", null, null).size());
        assertEquals(3, gestor.buscarAlquileres(
                null, null, LocalDate.of(2026, 1, 15), LocalDate.of(2026, 2, 10)).size());
        assertEquals(2, gestor.buscarAlquileres(primero, "Turismo", null, null).size());
        assertEquals(2, gestor.buscarAlquileres(
                primero, null, LocalDate.of(2026, 1, 10), LocalDate.of(2026, 1, 20)).size());
        assertEquals(1, gestor.buscarAlquileres(
                null, "Turismo", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1)).size());
        assertTrue(gestor.buscarAlquileres(
                null, "Avion", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1)).isEmpty());
    }

    /**
     * Comprueba que ordenar produce una vista ordenada sin cambiar el orden interno
     * y que el informe cuenta los alquileres por tipo.
     */
    @Test
    public void ordenaSinCambiarLaListaYGeneraInformePorTipo() {
        GestorAlquileres gestor = new GestorAlquileres();
        Cliente cliente = gestor.obtenerClientes().get(0);
        List<Vehiculo> vehiculos = gestor.obtenerTodosLosVehiculos();

        Alquiler posterior = registrarYDevolver(
                gestor, cliente, vehiculos.get(0), LocalDate.of(2026, 2, 10));
        Alquiler anterior = registrarYDevolver(
                gestor, cliente, vehiculos.get(1), LocalDate.of(2026, 1, 10));
        registrarYDevolver(gestor, cliente, vehiculos.get(2), LocalDate.of(2026, 1, 20));

        List<Alquiler> ordenados = gestor.obtenerAlquileresOrdenadosPorFecha();
        assertSame(anterior, ordenados.get(0));
        assertSame(posterior, ordenados.get(2));
        assertSame(posterior, gestor.obtenerAlquileres().get(0));

        GestorAlquileres.InformeAlquileres informe = gestor.generarInformeAlquileres();
        assertEquals(3, informe.getTotal());
        assertEquals(Long.valueOf(1), informe.getRecuentoPorTipo().get("Turismo"));
        assertEquals(Long.valueOf(1), informe.getRecuentoPorTipo().get("Motocicleta"));
        assertEquals(Long.valueOf(1), informe.getRecuentoPorTipo().get("VehiculoIndustrial"));
    }

    /** Comprueba el informe vacío y el rechazo explícito de un intervalo invertido. */
    @Test
    public void informeVacioYConsultasInvalidasSeComportanCorrectamente() {
        GestorAlquileres gestor = new GestorAlquileres();
        assertEquals(0, gestor.generarInformeAlquileres().getTotal());
        assertTrue(gestor.generarInformeAlquileres().getRecuentoPorTipo().isEmpty());

        try {
            gestor.buscarAlquileres(null, null,
                    LocalDate.of(2026, 2, 1), LocalDate.of(2026, 1, 1));
            org.junit.Assert.fail("El intervalo invertido debe rechazarse");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("anterior"));
        }
    }

    /**
     * Comprueba el formato JSON de P3, la reutilización de objetos del catálogo destino
     * y el reemplazo de su lista anterior de alquileres.
     */
    @Test
    public void guardaYRecuperaAlquileresP3ReutilizandoCatalogosYReemplazandoLista()
            throws Exception {
        GestorAlquileres original = new GestorAlquileres();
        Cliente cliente = original.obtenerClientes().get(0);
        Vehiculo turismo = original.obtenerVehiculos("Turismo").get(0);
        Vehiculo moto = original.obtenerVehiculos("Motocicleta").get(0);
        registrarYDevolver(original, cliente, turismo, LocalDate.of(2026, 1, 10));
        registrarYDevolver(original, cliente, moto, LocalDate.of(2026, 1, 15));
        File fichero = temporaryFolder.newFile("alquileres-p3.json");
        original.guardarAlquileres(fichero.getAbsolutePath());

        JSONArray json = new JSONArray(new String(
                Files.readAllBytes(fichero.toPath()), StandardCharsets.UTF_8));
        assertEquals(2, json.length());
        assertEquals(4, json.getJSONObject(0).length());
        assertEquals("001", json.getJSONObject(0).getString("dni"));

        GestorAlquileres destino = new GestorAlquileres();
        Cliente clienteDestino = destino.obtenerClientes().get(0);
        Vehiculo previo = destino.obtenerVehiculos("VehiculoIndustrial").get(0);
        destino.agregarAlquiler(new Alquiler(previo, clienteDestino,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 1)));
        destino.cargarAlquileres(fichero.getAbsolutePath());

        List<Alquiler> recuperados = destino.obtenerAlquileres();
        assertEquals(2, recuperados.size());
        assertEquals(LocalDate.of(2026, 1, 10), recuperados.get(0).getFechaInicio());
        assertSame(clienteDestino, recuperados.get(0).getCliente());
        assertSame(destino.obtenerVehiculos("Turismo").get(0),
                recuperados.get(0).getVehiculo());
        assertEquals("MNA2021", recuperados.get(1).getVehiculo().getMatricula());
        assertFalse(recuperados.get(0).getVehiculo().isDisponible());
        assertFalse(recuperados.get(1).getVehiculo().isDisponible());
        assertTrue(previo.isDisponible());
    }

    /**
     * Comprueba que dos registros activos de la misma matrícula mantienen el vehículo ocupado
     * hasta que se devuelve el último, no solo el primero.
     */
    @Test
    public void alquileresP3RepetidosMantienenElVehiculoOcupadoHastaLaUltimaDevolucion()
            throws Exception {
        GestorAlquileres gestor = new GestorAlquileres();
        File fichero = temporaryFolder.newFile("repetidos.json");
        String registro = "{\"dni\":\"001\",\"matricula\":\"TNA2020\","
                + "\"fechaInicio\":\"2026-01-03\",\"fechaFin\":\"2026-01-03\"}";
        Files.write(fichero.toPath(), ("[" + registro + "," + registro + "]")
                .getBytes(StandardCharsets.UTF_8));

        gestor.cargarAlquileres(fichero.getAbsolutePath());

        List<Alquiler> recuperados = gestor.obtenerAlquileres();
        Vehiculo vehiculo = gestor.obtenerVehiculos("Turismo").get(0);
        assertEquals(2, recuperados.size());
        assertFalse(vehiculo.isDisponible());
        gestor.devolverAlquiler(recuperados.get(0));
        assertFalse(vehiculo.isDisponible());
        gestor.devolverAlquiler(recuperados.get(1));
        assertTrue(vehiculo.isDisponible());
    }

    /**
     * Comprueba que un fichero vacío reemplaza los alquileres y que una carga inválida
     * no deja un estado parcial.
     */
    @Test
    public void cargarAlquileresVacioYAnteFalloConservaElEstadoAnterior() throws Exception {
        GestorAlquileres gestor = new GestorAlquileres();
        Cliente cliente = gestor.obtenerClientes().get(0);
        Vehiculo vehiculo = gestor.obtenerVehiculos("Turismo").get(0);
        File jsonVacio = temporaryFolder.newFile("vacio.json");
        gestor.guardarAlquileres(jsonVacio.getAbsolutePath());
        assertEquals("[]", new String(
                Files.readAllBytes(jsonVacio.toPath()), StandardCharsets.UTF_8));

        Alquiler existente = new Alquiler(vehiculo, cliente,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 1));
        gestor.agregarAlquiler(existente);

        gestor.cargarAlquileres(jsonVacio.getAbsolutePath());
        assertTrue(gestor.obtenerAlquileres().isEmpty());
        assertTrue(vehiculo.isDisponible());

        gestor.agregarAlquiler(new Alquiler(vehiculo, cliente,
                LocalDate.of(2026, 1, 2), LocalDate.of(2026, 1, 2)));
        Alquiler alquilerAntesDelError = gestor.obtenerAlquileres().get(0);
        File jsonInvalido = temporaryFolder.newFile("invalido.json");
        String contenido = "["
                + "{\"dni\":\"001\",\"matricula\":\"TNA2020\","
                + "\"fechaInicio\":\"2026-01-03\",\"fechaFin\":\"2026-01-03\"},"
                + "{\"dni\":\"NO-EXISTE\",\"matricula\":\"TNA2020\","
                + "\"fechaInicio\":\"2026-01-04\",\"fechaFin\":\"2026-01-04\"}]";
        Files.write(jsonInvalido.toPath(), contenido.getBytes(StandardCharsets.UTF_8));

        try {
            gestor.cargarAlquileres(jsonInvalido.getAbsolutePath());
            org.junit.Assert.fail("El identificador desconocido debe rechazarse");
        } catch (IllegalArgumentException expected) {
            assertEquals(1, gestor.obtenerAlquileres().size());
            assertSame(alquilerAntesDelError, gestor.obtenerAlquileres().get(0));
            assertFalse(vehiculo.isDisponible());
        }
    }

    /**
     * Comprueba errores de lectura y escritura; los catches permiten verificar además
     * que el gestor conserva sus datos ante ambos fallos de E/S.
     */
    @Test
    public void comunicaErroresDeLecturaYEscritura() throws Exception {
        GestorAlquileres gestor = new GestorAlquileres();
        Cliente cliente = gestor.obtenerClientes().get(0);
        Vehiculo vehiculo = gestor.obtenerVehiculos("Turismo").get(0);
        Alquiler existente = new Alquiler(vehiculo, cliente,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 1));
        gestor.agregarAlquiler(existente);
        File inexistente = new File(temporaryFolder.getRoot(), "no-existe.json");
        try {
            gestor.cargarAlquileres(inexistente.getAbsolutePath());
            org.junit.Assert.fail("El fichero inexistente debe producir IOException");
        } catch (IOException expected) {
            assertEquals(1, gestor.obtenerAlquileres().size());
            assertSame(existente, gestor.obtenerAlquileres().get(0));
            assertFalse(vehiculo.isDisponible());
        }

        File directorio = temporaryFolder.newFolder("destino");
        try {
            gestor.guardarAlquileres(directorio.getAbsolutePath());
            org.junit.Assert.fail("No se puede escribir sobre un directorio");
        } catch (IOException expected) {
            assertEquals(1, gestor.obtenerAlquileres().size());
            assertSame(existente, gestor.obtenerAlquileres().get(0));
        }
    }

    /**
     * Reduce la duplicación del flujo habitual de las pruebas: crear, registrar y devolver.
     * Se devuelve el objeto para que cada prueba pueda verificar también su identidad u orden.
     */
    private Alquiler registrarYDevolver(GestorAlquileres gestor, Cliente cliente,
            Vehiculo vehiculo, LocalDate fechaInicio) {
        Alquiler alquiler = new Alquiler(vehiculo, cliente, fechaInicio, fechaInicio);
        gestor.agregarAlquiler(alquiler);
        gestor.devolverAlquiler(alquiler);
        return alquiler;
    }
}
