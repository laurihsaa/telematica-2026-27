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

## Comandos, motivos y alternativas

Los comandos de Git se ejecutan desde la raíz del repositorio
`telematica-2026-27` y los de Maven desde `practica2`.

```powershell
# 1. Comprobar la rama y detectar cambios ajenos antes de editar.
git status --short --branch
# Se prefiere a `git diff --name-only`: también muestra archivos sin seguimiento.
# `git status` es equivalente, pero produce una salida más extensa.
# `git status --porcelain=v1` también sirve, aunque está pensado para scripts.

# 2. Revisar la identidad del remoto y el historial de P2.
git remote -v
git log -5 --oneline
# Se usan para confirmar el repositorio y entender sus commits recientes.
# `git remote get-url origin` es equivalente si solo interesa la URL de origin.

# 3. Ejecutar compilación y pruebas desde la carpeta Maven.
mvn clean test
# `clean` evita que clases anteriores oculten problemas de compilación;
# `test` compila y ejecuta la batería JUnit.
# `mvn test` también es válido y es más rápido si no se necesita limpiar.
# No se usa `javac` directamente: no resuelve las dependencias de Maven/JUnit.
# No se usa `mvn package`: generar un JAR no es necesario para verificar P3.

# 4. Revisar formato y alcance antes de registrar el trabajo.
git diff --check
git diff --stat
git status --short
# `git diff` permite revisar el contenido completo; `--stat` da un resumen breve.
# No se usa `git add -A`, para no incluir archivos ajenos o generados.

# 5. Registrar solamente los archivos de esta práctica en una rama propia.
git switch -c practica3-colecciones-streams
git add practica2 resumen.md
git commit -m "Completar práctica 3 de alquileres"
# `git add -p` sería útil para seleccionar fragmentos, pero aquí las dos rutas
# explícitas contienen todos y solo los archivos de esta práctica.
# `git commit --amend` no se usa: no hace falta reescribir commits previos.

# 6. Integrar la rama en main y publicar la entrega en el remoto de la pareja.
git switch main
git merge --no-ff practica3-colecciones-streams
git push origin main
# La integración no destructiva conserva en el historial el trabajo de la rama.
# `git merge --squash` también integra los cambios, pero pierde los commits
# individuales de la rama; `git push --force` no se usa porque reescribe historia.
```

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
