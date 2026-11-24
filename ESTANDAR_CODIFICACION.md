# Estándar de codificación — Mi Cuenta Clara (Java)

Es el estándar que sigue todo el código del módulo. Se basa en las convenciones de código de Java (Oracle/Google) y en los componentes formativos del programa.

## Nombramiento

| Elemento | Regla | Ejemplo en el proyecto |
|---|---|---|
| **Paquetes** | Todo en minúscula, sin guiones bajos, empezando por el dominio al revés | `co.sena.micuentaclara.dao` |
| **Clases e interfaces** | `PascalCase`, sustantivos | `Transaccion`, `TransaccionDAO`, `ConexionBD` |
| **Métodos** | `camelCase`, empiezan con un verbo | `insertar`, `consultarPorId`, `calcularBalance` |
| **Variables y parámetros** | `camelCase`, nombres que dicen qué guardan | `transaccion`, `idGenerado`, `conexion` |
| **Constantes** | `MAYUSCULAS_CON_GUION_BAJO` y `static final` | `TIPO_INGRESO`, `SQL_INSERTAR` |

## Reglas generales

1. El código y los nombres están en español, para que coincidan con los artefactos del proyecto (diagrama de clases, casos de uso, historias de usuario).
2. Una clase, un archivo, y el archivo se llama igual que la clase.
3. Cada clase y cada método público llevan un comentario Javadoc (`/** ... */`) que explica para qué sirve.
4. Se comenta el porqué de las decisiones que no son obvias, no cada línea.
5. Indentación de 4 espacios y llaves siempre, incluso en `if` de una sola línea.
6. Un método hace una sola cosa y cabe en una pantalla.
7. Los recursos JDBC (`Connection`, `PreparedStatement`, `ResultSet`) se abren con `try-with-resources` para que siempre se cierren.
8. Las consultas SQL van en constantes y siempre con `PreparedStatement` y parámetros `?`.
9. Las clases de utilidad (`ConexionBD`, `Validador`) son `final` y con constructor privado.

## Organización en paquetes

| Paquete | Responsabilidad |
|---|---|
| `modelo` | Clases que representan los datos del negocio |
| `conexion` | Conexión a la base de datos |
| `dao` | Acceso a datos (CRUD) |
| `util` | Validaciones y utilidades |
| `app` | Interfaz de consola y pruebas |

## Control de versiones

- Un commit por cambio con sentido, con mensaje corto en español y en infinitivo (por ejemplo, "Agregar el DAO con el CRUD").
- Archivos generados (`target/`, `data/*.db`) no se suben: están en `.gitignore`.
