# Práctica 3: colecciones, Streams y persistencia

Ampliación del gestor de alquileres de la Práctica 2. Se mantienen los catálogos
iniciales, las asociaciones entre alquileres, clientes y vehículos, las políticas
de precios y las operaciones de consola anteriores.

## Cambios de P3

- Los alquileres, clientes y vehículos se gestionan con colecciones genéricas
  (`List`). Los métodos que exponen colecciones devuelven copias para evitar que
  el llamante altere las listas internas.
- `buscarAlquileres` admite filtros opcionales por cliente, tipo de vehículo e
  intervalo de fechas de inicio; los extremos del intervalo son inclusivos.
- `obtenerAlquileresOrdenadosPorFecha` devuelve una lista nueva y ordenada.
- `generarInformeAlquileres` calcula el total y los recuentos por tipo.
- `guardarAlquileres` y `cargarAlquileres` aplican el contrato de P3: JSON UTF-8
  con solo DNI, matrícula y fechas. La carga crea la lista completa antes de
  sustituir la anterior; una lectura o conversión fallida deja intactos los
  alquileres existentes.
- `guardarDatos` y `cargarDatos` conservan la persistencia completa de P2. En la
  consola siguen disponibles, además de las nuevas opciones de consultas y
  persistencia de P3.

El formato de P3 no almacena disponibilidad, estado de devolución ni política de
precios. Por eso, al recuperar un registro P3 se considera activo y se bloquea el
vehículo asociado hasta su devolución. La persistencia completa de P2 sigue
disponible cuando se necesite conservar los estados originales. Las ampliaciones
opcionales de SQLite y Swing no se han incluido.

## Compilar y probar

Desde la carpeta del módulo `practica3`, ejecutar:

```text
mvn test
```

La aplicación de consola se inicia ejecutando `pit2027.GestorAlquileres` desde
VS Code con el proyecto Maven cargado. Las pruebas incluyen las heredadas de P2,
consultas y ordenación con Streams, informes vacíos y no vacíos, más de 1.000
alquileres, y persistencia P3 con sustitución y recuperación segura.

El resumen de trabajo, los resultados y los comandos explicados están en
[`../resumen.md`](../resumen.md), en la raíz del repositorio.
