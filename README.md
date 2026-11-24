# Mi Cuenta Clara — Módulo de Transacciones

Evidencia **GA7-220501096-AA2-EV01** · Codificación de módulos del software
Programa: Análisis y Desarrollo de Software (SENA) · Ficha 3336083
Aprendiz: Nancy Sosa · Instructor: Oscar Fernando Moreno Contreras

Este es el módulo de **Transacciones** de Mi Cuenta Clara: permite registrar los ingresos y gastos de una persona y consultar su balance. Está hecho en **Java** y se conecta a una base de datos **SQLite mediante JDBC**.

## Qué pide la evidencia y dónde está

| Criterio de la lista de chequeo | Dónde se cumple |
|---|---|
| Conexión a base de datos con JDBC | `conexion/ConexionBD.java` (DriverManager + driver `sqlite-jdbc`) |
| CRUD (insertar, consultar, actualizar, eliminar) | `dao/TransaccionDAO.java` |
| Herramienta de versionamiento | Git, con el historial de commits en este repositorio |
| Estándar de codificación definido | `ESTANDAR_CODIFICACION.md` y todo el código |

## Estructura del proyecto

```
MiCuentaClara-Transacciones/
├── pom.xml                         configuración de Maven y del driver JDBC
├── sql/esquema.sql                 tabla de la base de datos
├── ESTANDAR_CODIFICACION.md        reglas de nombres que sigue el código
├── REPOSITORIO.txt                 enlace del repositorio
└── src/main/java/co/sena/micuentaclara/
    ├── modelo/Transaccion.java     la entidad (clase del diagrama de clases)
    ├── conexion/ConexionBD.java    conexión JDBC y creación de la tabla
    ├── dao/TransaccionDAO.java     el CRUD contra la base de datos
    ├── util/Validador.java         validaciones de los datos
    └── app/
        ├── Main.java               menú de consola
        └── PruebaCrud.java         prueba automática del CRUD
```

## Cómo ejecutarlo

Necesitas **Java 17 o superior** y **Maven**. La primera vez, Maven descarga el driver de SQLite solo.

```bash
# Aplicación con menú
mvn compile exec:java

# Prueba automática del CRUD (usa una base temporal)
mvn compile exec:java -Dexec.mainClass=co.sena.micuentaclara.app.PruebaCrud
```

La base de datos se crea sola en `data/micuentaclara.db` la primera vez que se ejecuta.

## Funcionalidades del módulo

1. **Registrar** una transacción (tipo, categoría, descripción, monto y fecha).
2. **Listar** todas las transacciones, de la más reciente a la más antigua.
3. **Buscar** una transacción por su id.
4. **Actualizar** una transacción existente.
5. **Eliminar** una transacción.
6. **Ver el balance** (ingresos menos gastos).

## Validaciones

- El tipo solo puede ser `INGRESO` o `GASTO`.
- La categoría es obligatoria (máximo 50 caracteres) y la descripción admite máximo 100.
- El monto debe ser un número entero mayor que cero (pesos colombianos).
- La fecha debe tener el formato `AAAA-MM-DD`.
- Todas las consultas usan `PreparedStatement`, así que no hay inyección SQL.

## Pruebas realizadas

`PruebaCrud` comprueba 14 casos: inserción, consulta por id y general, id inexistente, actualización, balance, rechazo de monto negativo, tipo inválido y categoría vacía, y eliminación. Todos pasan.
