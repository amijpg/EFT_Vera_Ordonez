# ArteMuro · Órdenes de decoración

Aplicación de escritorio en **JavaFX** para gestionar las órdenes de decoración de **ArteMuro** (pintura y vinilo). Usa el patrón **MVC** con **DAO + Repository** y guarda los datos en **MySQL**.

Evaluación Final Transversal (EFT) · DSY1102 Desarrollo Orientado a Objetos · Duoc UC.

## Equipo

| Integrante | GitHub |
|---|---|
| Eymi Ordoñez R. | [amijpg](https://github.com/amijpg) |
| Gerardo Vera | [geverar-collab](https://github.com/geverar-collab) |

Repositorio: https://github.com/amijpg/EFT_Vera_Ordonez

## Variantes del caso

| Variante | Qué pide | Dónde está |
|---|---|---|
| **R2** | Cada cliente puede tener como máximo **5 solicitudes**, en cualquier estado (Pendiente, En proceso o Finalizada). | `OrdenRepository.agregarOrden()` consulta `OrdenDAO.contarPorCliente()` antes de guardar y lanza `ReglaNegocioException` si ya hay 5. |
| **I4** | El **total de solicitudes** y la **suma de valores** están siempre visibles y se actualizan después de cada operación. | Barra superior de la ventana principal. Se calculan con `getTotalOrdenes()` y `getSumaValores()` del Repository. |

## Tecnologías

Java 21 (Temurin) · JavaFX 21.0.6 · Maven · MySQL · JDBC (mysql-connector-j 9.2.0) · IntelliJ IDEA · Git y GitHub.

## Cómo ejecutar

1. **Crear la base de datos.** En MySQL Workbench abre `sql/artemuro.sql` y ejecútalo completo. Crea el esquema `artemuro`, las 4 tablas y datos de ejemplo. *Ojo: vuelve a crear las tablas y borra los registros anteriores.*
2. **Crear el usuario de la aplicación** (si no existe) con permisos solo sobre `artemuro`:
   ```sql
   CREATE USER IF NOT EXISTS 'alumno_java'@'localhost' IDENTIFIED BY 'duoc2026';
   GRANT SELECT, INSERT, UPDATE, DELETE ON artemuro.* TO 'alumno_java'@'localhost';
   ```
3. **Revisar la conexión.** Los parámetros están en una sola clase, `src/main/java/cl/duoc/arte/database/ConexionMySQL.java` (`URL`, `USUARIO` y `CLAVE`). Si tu MySQL usa otra clave, cámbiala ahí.
4. **Ejecutar.**
    - En IntelliJ: panel **Maven → Plugins → javafx → `javafx:run`**.
    - O desde una terminal en la carpeta del proyecto: `mvn javafx:run`.

La clase principal es `cl.duoc.arte.app.App` (el proyecto no usa `module-info`).

Con los datos de ejemplo, la ventana debe mostrar **2 solicitudes** y una suma de **$15000** (MUR-0001 Pintura $3000 y MUR-0002 Vinilo $12000).

## Qué puede hacer la aplicación

- **Tabla de órdenes** (`TableView` con `ObservableList`): código, cliente, tipo, descripción, sectores, estado y valor.
- **Búsqueda en vivo** por código de la orden o nombre del cliente, sin botón, más un filtro por estado.
- **Nueva orden** en una ventana secundaria. Se elige un cliente existente o se registra uno nuevo en ese mismo momento con el botón **Nuevo cliente**.
- Los campos de **Pintura** y de **Vinilo** solo se habilitan según el tipo elegido.
- **Editar** una orden con los datos cargados. El código, el cliente y el tipo quedan bloqueados.
- **Eliminar** una orden con confirmación.
- **Ventana de clientes**: crear, editar y eliminar clientes (no deja eliminar un cliente que tiene órdenes).
- Estilo propio en una sola hoja, `style.css`, aplicada a las tres ventanas.

### Reglas de validación

| Dato | Regla |
|---|---|
| Código de cliente | `ENT-` y 4 dígitos (ENT-0001) |
| Código de orden | `MUR-` y 4 dígitos (MUR-0001), no cambia una vez creado |
| Correo | un solo `@`, sin espacios y con un punto después del `@` |
| Sectores | número entero entre 1 y 100 |
| Metros cuadrados (Pintura) | número entero entre 1 y 500 |
| Superficie | Lisa o Rugosa |
| Material (Vinilo) | Papel o PVC |
| Acabado (Vinilo) | Mate o Brillante |
| Estado | Pendiente, En proceso o Finalizada (toda orden nueva parte en Pendiente) |

Cuando una regla no se cumple, el modelo lanza `ReglaNegocioException`. Si falla MySQL, el DAO lanza `PersistenciaException`. El controlador atrapa las dos y muestra el mensaje en pantalla.

### Cómo se calcula el valor

El valor no se guarda en la base de datos: cada orden lo calcula con `calcularValor()` (polimorfismo).

| Tipo | Fórmula |
|---|---|
| **Pintura** | sectores × metros cuadrados × tarifa (Lisa $50, Rugosa $150) |
| **Vinilo** | sectores × (material + acabado). Material: Papel $2000, PVC $3500. Acabado: Mate $0, Brillante $500 |

## Arquitectura

![Diagrama de arquitectura](docs/Diagrama_Arquitectura.png)

La aplicación se divide en capas y cada capa solo habla con la de abajo:

| Capa | Paquete o recurso | Qué hace |
|---|---|---|
| Vista | `src/main/resources` (`.fxml` y `style.css`) | Lo que ve la persona usuaria. Sin lógica. |
| Controlador | `cl.duoc.arte.controller` y `cl.duoc.arte.app` | Recibe los clics, arma los objetos y muestra los mensajes. Solo habla con el Repository. |
| Repositorio | `cl.duoc.arte.repository` | Reglas del negocio (R2 e I4), búsqueda y listas en memoria. |
| DAO | `cl.duoc.arte.dao` | Único lugar con SQL. Una interfaz y una implementación MySQL por entidad. |
| Conexión | `cl.duoc.arte.database` | `ConexionMySQL` con `abrir()` y `cerrar()`. |
| Modelo | `cl.duoc.arte.model` | Los objetos que viajan entre las capas, con sus propias validaciones. |

El `OrdenRepository` recibe los DAO **por su constructor y como interfaz** (`ClienteDAO` y `OrdenDAO`), así no depende de MySQL. Quien lo crea (`MainController`) es el que elige `ClienteMySQLDAO` y `OrdenMySQLDAO`.

## Diagrama de clases

![Diagrama de clases](docs/Diagrama_Clases.png)

Puntos principales:

- `Resumible` (interfaz) la implementa `OrdenDecoracion` (clase abstracta).
- `Pintura` y `Vinilo` heredan de `OrdenDecoracion` y sobrescriben `calcularValor()` y `obtenerResumen()`.
- Un `Cliente` se relaciona con 0 o más órdenes.
- `OrdenRepository` guarda las listas en memoria y tiene el método `buscar` **sobrecargado**: `buscar(texto)` y `buscar(texto, estado)`.

## Modelo de datos (MER)

![Modelo entidad-relación](docs/MER_ArteMuro.png)

Base `artemuro` en tercera forma normal (3FN):

- `clientes` y `ordenes` (relación 1 a N: un cliente tiene muchas órdenes).
- `pinturas` y `viniles` guardan los datos propios de cada tipo. Su clave primaria `id_orden` es también clave foránea de `ordenes`, con `ON DELETE CASCADE`: al borrar una orden se borra su detalle.
- Cada tabla tiene `id` autoincremental y los códigos (`ENT-0000`, `MUR-0000`) son `UNIQUE`.
- Hay restricciones `CHECK` (sectores, estado, tipo, metros, superficie, material y acabado).

Guardar o actualizar una orden usa dos sentencias SQL (la tabla `ordenes` y la de su tipo) dentro de **una transacción**: si falla una, se hace `rollback` y no queda nada a medias.

## Estructura del proyecto

```
EFT_Vera_Ordonez/
├── docs/
│   ├── Diagrama_Arquitectura.png
│   ├── Diagrama_Clases.png
│   ├── MER_ArteMuro.png
│   └── MER_ArteMuro.mwb
├── sql/
│   └── artemuro.sql                      # esquema + datos de ejemplo
├── src/main/
│   ├── java/cl/duoc/arte/
│   │   ├── app/
│   │   │   └── App.java                  # arranque de JavaFX
│   │   ├── controller/
│   │   │   ├── MainController.java       # ventana principal
│   │   │   ├── OrdenFormController.java  # formulario de orden (crear / editar)
│   │   │   └── ClientesController.java   # ventana de clientes
│   │   ├── dao/
│   │   │   ├── ClienteDAO.java           # interfaz
│   │   │   ├── ClienteMySQLDAO.java
│   │   │   ├── OrdenDAO.java             # interfaz
│   │   │   ├── OrdenMySQLDAO.java
│   │   │   └── PersistenciaException.java
│   │   ├── database/
│   │   │   └── ConexionMySQL.java        # URL, usuario y clave; abrir() y cerrar()
│   │   ├── model/
│   │   │   ├── Resumible.java            # interfaz
│   │   │   ├── OrdenDecoracion.java      # clase abstracta
│   │   │   ├── Pintura.java
│   │   │   ├── Vinilo.java
│   │   │   ├── Cliente.java
│   │   │   └── ReglaNegocioException.java
│   │   └── repository/
│   │       └── OrdenRepository.java      # reglas R2 e I4, búsqueda
│   └── resources/
│       ├── main-view.fxml
│       ├── orden-form.fxml
│       ├── clientes-view.fxml
│       └── style.css
├── pom.xml
└── README.md
```

## Decisiones de diseño

- **El controlador solo habla con el Repository.** Ni el controlador ni el modelo tienen SQL.
- **DAO por interfaz.** Cada DAO tiene su interfaz y su implementación MySQL, y el Repository los recibe por constructor.
- **Conexión en una sola clase.** `ConexionMySQL` es la única que conoce la URL, el usuario y la clave. Los DAO piden la conexión con `abrir()` y la cierran con `try-with-resources`.
- **El código es inmutable.** `codigo` es `final` en `OrdenDecoracion` y nunca se actualiza. Los DAO identifican clientes y órdenes por `codigo`.
- **Tipo bloqueado al editar.** Cambiar de Pintura a Vinilo obligaría a mover la orden de una tabla a otra y perder sus datos propios; para eso se elimina la orden y se crea una nueva.
- **Validar en el modelo.** Los constructores usan los `set`, así no se puede crear un objeto con datos inválidos.
- **Valor calculado, no guardado** (3FN).

## Flujo de trabajo en Git

- `main` es la versión estable. Solo recibe cambios mediante Pull Request.
- Cada integrante trabaja en su rama (`eymi` y `gerardo`) y antes de empezar trae los cambios de `main` a su rama.
- Los Pull Request se integran con **Create a merge commit**, para conservar el historial de commits de cada integrante.
- `.gitignore`: `target/`, `.idea/`, `*.iml`, `.DS_Store`.