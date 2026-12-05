# ExamenFinalPOO – BiciLog

Examen final de Programación Orientada a Objetos (DSY1102), desarrollado en pareja por **Emiliano Serey** y **Franco Fuentealba**.

## Descripción

Aplicación de escritorio en JavaFX para gestionar las órdenes de envío en bicicleta de BiciLog (servicio ficticio). Reemplaza las planillas: permite registrar, listar, actualizar y eliminar órdenes, calcula su valor y las guarda en MySQL.

## Variantes asignadas

- **R3:** máximo 10 órdenes de documentos y 8 de paquetes activas (Pendiente o En proceso; las Finalizadas no cuentan). Se valida en `OrdenEnvioRepository`.
- **I1:** tema visual BiciLog en `bicilog.css` (azul petróleo con acento naranja).

## Tecnologías

Java 21 · Maven · JavaFX 21 + FXML · MySQL 8 · JDBC · IntelliJ IDEA

## Estructura

```
src/main/java/cl/examenfinal/
├── controlador/   OrdenEnvioController
├── dao/           OrdenEnvioDAO, OrdenEnvioMySQLDAO
├── excepciones/   PersistenciaException
├── modelo/        OrdenEnvio (abstracta), EnvioDocumentos, EnvioPaquete, Remitente, Resumible
├── repositorio/   OrdenEnvioRepository (regla R3)
├── util/          ConexionBD
├── App.java
└── Launcher.java
src/main/resources/cl/examenfinal/vista/
├── OrdenEnvioView.fxml
└── bicilog.css
sql/   sqlBicilog.sql, crear_usuario.sql
docs/  bicilog.mwb, bicilogpng.png (MER)
```

## Arquitectura

- **MVC:** vista FXML, controlador y modelo separados.
- **Herencia y polimorfismo:** `OrdenEnvio` abstracta con `getTipo()`, `getDetalle()` y `calcularValor()` implementados en cada subclase.
- **Interfaz:** `Resumible` con `obtenerResumen()`.
- **DAO:** `OrdenEnvioDAO` (interfaz) y `OrdenEnvioMySQLDAO` con `PreparedStatement`.
- **Repository:** `OrdenEnvioRepository` aplica la regla R3 antes de llamar al DAO.

## Diagrama de arquitectura

```mermaid
flowchart TD
    U([Usuario]) --> V[Vista<br/>OrdenEnvioView.fxml + bicilog.css]
    V --> C[Controlador<br/>OrdenEnvioController]
    C --> R[Repository<br/>OrdenEnvioRepository<br/>regla R3]
    R --> D[DAO<br/>OrdenEnvioDAO / OrdenEnvioMySQLDAO]
    D --> CX[ConexionBD<br/>JDBC]
    CX --> BD[(MySQL<br/>bicilog)]
    C -. usa .-> M[Modelo<br/>OrdenEnvio, EnvioDocumentos,<br/>EnvioPaquete, Remitente]
    R -. usa .-> M
    D -. usa .-> M
```

## Cómo ejecutar

1. En MySQL Workbench (como `root`), ejecutar `sql/sqlBicilog.sql` y luego `sql/crear_usuario.sql`.
2. Abrir el proyecto en IntelliJ y esperar que Maven descargue las dependencias.
3. Ejecutar `Launcher.java`.

## Modelo de datos

![MER BiciLog](docs/bicilogpng.png)

## División del trabajo

- **Franco Fuentealba:** modelo, base de datos (MER y script MySQL), conexión JDBC y DAO.
- **Emiliano Serey:** vista FXML, controlador, Repository con regla R3 y CSS (I1).
