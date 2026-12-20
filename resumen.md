# Resumen de la Práctica 3

## Trabajo realizado

- Se migraron las API de alquileres y catálogos a `List` y se añadieron consultas
  por cliente, tipo e intervalo de fechas, incluidas las combinaciones por parejas.
- Se añadieron la ordenación cronológica sin modificar la lista original y el
  informe agregado por tipo de vehículo.
- Se integró el conversor suministrado por el profesorado y se añadieron lectura y
  escritura JSON UTF-8. La recuperación solo sustituye la lista cuando la lectura
  y la conversión terminan correctamente; como el formato P3 no incluye estado,
  los alquileres recuperados se consideran activos y bloquean sus vehículos.
- Se mantuvo la persistencia completa de P2 y se incorporaron las opciones nuevas
  en la consola.
- Se adaptaron pruebas heredadas y se añadieron pruebas para colecciones, filtros,
  fechas inclusivas, Streams, errores de fichero y estado tras una carga fallida.

## Distribución del trabajo

Laurihsaa (Laura Hinojosa Tortosa) y Fernando Rubio Ortiz realizaron la práctica
en conjunto y participaron en el conjunto de la solución. Laura se centró más en
las pruebas unitarias y funcionales, y Fernando en la implementación principal;
este reparto refleja el énfasis de cada uno, no tareas exclusivas. Los cambios
se publican desde la cuenta Git `laurihsaa`. Ambos deben poder explicar el
conjunto de la solución en la defensa individual.

## Idea principal y decisiones

- Se usan `List` para que los alquileres y los catálogos crezcan sin un tamaño
  fijo. Cada alquiler conserva las referencias a su cliente y a su vehículo.
- Los filtros, la ordenación y el informe usan Streams; las consultas producen
  resultados nuevos y no reordenan ni alteran la lista guardada.
- El conversor solo transforma objetos y JSON. El gestor se ocupa de leer y
  escribir UTF-8. Al cargar, primero se lee y convierte el fichero entero y solo
  entonces se sustituye la lista, de modo que un error no deja datos a medias.
- SQLite y Swing son ampliaciones opcionales del enunciado y no forman parte de
  esta entrega.

## Comandos y verificación

Los comandos de Git se ejecutan desde la raíz del repositorio. Sirven para
revisar los cambios antes de compartirlos:

```text
git status                 # Muestra los archivos modificados o pendientes.
git log -5 --oneline       # Resume los cinco commits recientes.
git diff --check           # Detecta espacios en blanco problemáticos.
```

`git log --oneline` sin `-5` mostraría todo el historial; `git diff` permite
revisar el contenido completo del cambio en vez de comprobar solo sus espacios.
Para publicar un cambio, se seleccionan los archivos concretos con
`git add <archivo>`, se guarda con `git commit -m "mensaje"` y se envía con
`git push origin main`. Se prefiere añadir rutas concretas a `git add .` para no
incluir por accidente archivos ajenos o generados.

Para compilar y probar, entrar en `practica2`. Maven resuelve las dependencias,
compila con la configuración del proyecto y ejecuta JUnit:

```text
mvn clean test       # Limpia la compilación anterior y ejecuta todas las pruebas.
mvn clean verify     # Además completa el ciclo de verificación y empaquetado.
```

Se usa `clean` para comprobar una compilación desde cero; si no hace falta
limpiar, `mvn test` es una alternativa más rápida. `verify` se incluye para
comprobar también las fases posteriores de Maven, no porque sea necesario generar
un instalador.

## Comprobaciones realizadas

- Verificación reproducible realizada el 20-12-2026 con JDK 21.0.12.1 y
  Maven 3.9.11:

  ```text
  mvn clean test
  mvn clean verify
  ```

  Ambas ejecuciones obtuvieron `BUILD SUCCESS`. En cada ejecución se ejecutaron
  28 pruebas JUnit: 0 fallos, 0 errores y 0 omitidas.
- `mvn clean test`: 28 pruebas ejecutadas, 0 fallos y 0 errores. Se mantienen los
  avisos del compilador al usar el nivel Java 8 con un JDK moderno; el nivel 8 se
  conserva por compatibilidad con el enunciado.
- Consola: se creó un alquiler de Turismo Normal de 3 días (150,0), se consultó
  ordenado y en el informe (total 1, Turismo 1), se guardó y recuperó el JSON P3.
  Después falló una recuperación de fichero inexistente: la consola continuó y
  la consulta posterior confirmó que el alquiler seguía registrado.
- El JSON guardado se comprobó con los cuatro campos del contrato P3:
  `dni`, `matricula`, `fechaInicio` y `fechaFin`.
- Las pruebas automatizadas verifican además intervalos inclusivos, filtros por
  parejas, ordenación sin mutación, más de 1.000 registros, archivo vacío,
  sustitución, asociaciones, ocupación de vehículos repetidos y conservación del
  estado tras un error.
- `git diff --check` no detectó errores de espacio en blanco.
