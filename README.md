# Tracker de Candidaturas Laborales - v3.0

## Descripción Breve
Aplicación Java de escritorio para gestionar y seguir las candidaturas laborales durante la búsqueda de empleo.

La versión 3.0 amplía la v2.0 con:
* **Hibernate (JPA)** en lugar de JDBC, con consultas en **HQL**;
* base de datos **MySQL** en lugar de SQLite;
* **contactos profesionales**, **notas con fecha** y una pantalla de **estadísticas con gráficos**;
* mejoras de **accesibilidad** y **pruebas automáticas**.

## Integrantes del Equipo
* **Juan Antonio Díaz Castro**
* **Adrián Sánchez Muñoz**

## Tecnologías Utilizadas
* **Lenguaje:** Java 25 (OpenJDK)
* **Gestor de dependencias:** Maven
* **Interfaz gráfica:** JavaFX 21 (controls + fxml), vistas en FXML y estilos en CSS
* **Persistencia:** Hibernate ORM 7.4 (anotaciones JPA y HQL)
* **Base de datos:** MySQL, en un contenedor de Docker
* **CSV:** Jackson Dataformat CSV 3.2.4
* **Pruebas:** JUnit 5, Mockito y H2 en memoria
* **Prototipado y Diseño:** Figma
* **Control de Versiones:** Git / GitHub

## Instrucciones de Compilación y Ejecución
Hace falta tener instalado **Java 25** y **Docker Desktop** abierto.

1. Arrancar la base de datos, desde la carpeta del proyecto:
   ```bash
   docker compose up -d
   ```
   La primera vez MySQL puede tardar cerca de un minuto en estar listo.
2. Ejecutar la aplicación:
   * **IntelliJ:** ejecutar la clase `candidaturas.Lanzador`.
   * **Maven:** `mvn clean javafx:run`
3. Cargar los datos de prueba: en la pantalla Candidaturas, pulsar **Importar CSV** y elegir `candidaturas.csv`.

Para parar la base de datos sin perder los datos: `docker compose down`.

La conexión se configura en `config.properties`. Para usar otro servidor MySQL basta con cambiar la URL, el usuario y la contraseña:
```properties
hibernate.connection.url=jdbc:mysql://localhost:3308/tracker
hibernate.connection.username=tracker
hibernate.connection.password=tracker
```

## Funcionalidades
* **Candidaturas:** alta, edición, borrado y cambio de estado desde la tabla. Filtros combinados por texto, empresa, estado, salario mínimo y fechas.
* **Detalle de la candidatura:** datos de la oferta y paneles plegables con sus entrevistas, sus notas y los contactos de la empresa.
* **Entrevistas y notas:** alta, edición y borrado desde el detalle. Cada nota guarda su fecha.
* **Empresas:** alta, edición y borrado, con el número de candidaturas de cada una. No se puede borrar una empresa que tenga ofertas o contactos.
* **Contactos:** alta, edición y borrado de los contactos profesionales, cada uno con su empresa, puesto, email, teléfono y notas.
* **Estadísticas:** ofertas por empresa y por mes en gráficos de barras, y total y porcentaje de cada estado. El porcentaje de éxito es el de las ofertas aceptadas.
* **Importar CSV:** carga las candidaturas de la v1.0 en una única transacción.

## Base de Datos
Hibernate crea las tablas a partir de las entidades la primera vez que se abre la aplicación (`hbm2ddl.auto=update`).

| Entidad      | Contenido                                                      | Relaciones |
|--------------|----------------------------------------------------------------|------------|
| `Empresa`    | nombre (único), sector, web, fecha de registro                 | `@OneToMany` con `Oferta` y `Contacto` |
| `Oferta`     | título, estado, fecha de postulación, enlace, descripción, salario | `@ManyToOne` con `Empresa`; `@OneToMany` con `Entrevista` y `Nota` |
| `Entrevista` | fecha, tipo, notas, resultado                                  | `@ManyToOne` con `Oferta` |
| `Nota`       | contenido, fecha                                               | `@ManyToOne` con `Oferta` |
| `Contacto`   | nombre, email, teléfono, puesto, fecha de contacto, notas      | `@ManyToOne` con `Empresa` |

Al borrar una oferta se borran también sus entrevistas y sus notas (`cascade` y `orphanRemoval`).

## Estructura del Proyecto
```
src/main/java/candidaturas/
├── App.java / Lanzador.java   -> arranque de la aplicación JavaFX
├── bd/HibernateUtil.java      -> crea la SessionFactory de Hibernate
├── modelo/                    -> entidades JPA
├── dao/                       -> consultas HQL, CRUD e importador del CSV
├── servicio/                  -> cálculo de las estadísticas
└── controlador/               -> controladores de cada vista FXML
src/main/resources/
├── hibernate.cfg.xml          -> configuración de Hibernate y entidades
└── vista/                     -> archivos .fxml y estilos.css
src/test/java/candidaturas/    -> pruebas de los DAO y de las estadísticas
```

## Pruebas
```bash
mvn test
```
Hay 21 pruebas. Las de los DAO (CRUD, filtros, estadísticas e importación del CSV) usan **H2 en memoria**, así que no necesitan Docker ni tocan los datos de MySQL. Las de los porcentajes simulan el DAO con **Mockito**.

## Accesibilidad
* Todos los campos de los formularios y los filtros tienen una descripción para los lectores de pantalla (`accessibleText`).
* Se puede usar con el teclado: **Tab** para moverse, **Enter** para guardar o abrir la candidatura seleccionada, **Esc** para cerrar los formularios y **Alt + letra** para los botones del menú y los principales (al pulsar Alt se subraya la letra).
* El botón que tiene el foco del teclado se marca con un borde.
* Los errores de los formularios se explican con texto, no solo con el color.

## Archivo de Datos de Prueba
En la raíz del proyecto está `candidaturas.csv`, con 15 candidaturas de prueba. Usa `;` como separador y estas columnas: `id;titulo;empresa;estado;fechaPostulacion;enlace;notas`, con la fecha en formato `dd/MM/yyyy`.

## Prototipo y Diseño
* **Prototipo de Figma (solo lectura):** https://www.figma.com/design/s8JNiH1ELBpmdLWOnrn1Up/Job-Tracker-Landing-Page---Website-Designs---Free-Website-Templates---Web-Design-Inspiration--Community-?node-id=0-1&t=AePawSa73hcBCvLL-1
* **Manual de Estilo:** `docs/Manual de Estilo - Tracker de Candidaturas.pdf`. La interfaz usa sus colores: principal `#2563EB`, texto `#1E293B` y fondo `#F8FAFC`.

## Contribuciones

| Entrega | Juan Antonio Díaz | Adrián Sánchez |
|---------|-------------------|----------------|
| **v1.0** | Configuración de Maven y Jackson CSV, comandos `-añadir`, `-ver` e `-importar`, CSV de prueba y documentación | Modelo `Candidatura`, lectura y escritura del CSV, comandos `-listar` con filtros y `-borrar` |
| **v2.0** | Base de datos SQLite y conexión JDBC, modelos, `OfertaDAO`, importación del CSV, ventana principal, pantalla de candidaturas con filtros, formulario y detalle | `EmpresaDAO`, `EntrevistaDAO`, pantalla de empresas, formulario de entrevistas, candidaturas por empresa y README |
| **v3.0** | Configuración de Hibernate y MySQL, `OfertaDAO` e importador con HQL, notas, estadísticas, contactos, accesibilidad, pruebas y README | `EmpresaDAO` y `EntrevistaDAO` con Hibernate y HQL, entidad `Entrevista` y eliminación de JDBC |
