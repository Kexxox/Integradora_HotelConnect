# Hotel Connect

Sistema web de reservación hotelera desarrollado como proyecto integrador de **Estructura de Datos** (grupo 4C).

Los clientes pueden registrarse, iniciar sesión, consultar habitaciones y reservar. El administrador puede agregar habitaciones, ver el mapa de estados (Disponible, Rentada, En Reparación, Desactivada) y consultar la bitácora de movimientos.

## Equipo

| Integrante | Matrícula |
|---|---|
| Kevin Rios Robles | 20253ds063 |
| Luis Felipe Jimenez Quintero | 20253ds69 |
| Pedro Gael Bahena Hernandez | 20253ds072 |
| Josue Salvador Pantaleon Avila | 20243ds088 |

## Estructura del repositorio

```
Integradora_HotelConnect
├── test1/                    -> Backend (Spring Boot + MySQL)
│   └── src/main/java/com/example/test1
│       ├── controller/       -> API REST (HotelController)
│       ├── service/          -> Lógica del sistema (HotelService)
│       ├── model/            -> Entidades (Habitacion, Reservacion, Usuario, Movimiento)
│       ├── repository/       -> Acceso a la base de datos (JPA)
│       ├── estructuras/      -> ListaEnlazada, PilaGenerica, ColaGenerica
│       └── algoritmos/       -> Ordenamiento y Busqueda
└── HotelConnect-Vistas3/     -> Frontend (HTML, Bootstrap y JavaScript)
```

## Requisitos académicos y dónde se cumplen

| Requisito | Implementación |
|---|---|
| Tres estructuras de datos | `ListaEnlazada` (habitaciones, reservaciones y usuarios), `PilaGenerica` (bitácora operativa, LIFO) y `ColaGenerica` (lista de espera de reservaciones, FIFO) |
| Algoritmo de ordenamiento | Ordenamiento por inserción (`Ordenamiento.insercion`) aplicado a las habitaciones por precio por noche |
| Búsqueda binaria | `Busqueda.binaria` para buscar habitaciones por precio por noche |
| Tipo Abstracto de Datos (TAD) | `Habitacion` (con operaciones `ocupar`, `liberar`, `cambiarEstado`, `estaDisponible`) y `PilaGenerica` |

## Requisitos para ejecutarlo

- JDK 17 o superior
- MySQL Server en ejecución (puerto `3306` por defecto)
- IntelliJ IDEA o cualquier IDE para Java (también funciona con el Maven Wrapper incluido)
- Un navegador web

## Configuración de la base de datos (`application.properties`)

Antes de ejecutar, abre el archivo:

```
test1/src/main/resources/application.properties
```

Su contenido es:

```properties
spring.application.name=test1
spring.datasource.url=jdbc:mysql://localhost:3306/hotelDatabase?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=root
spring.jpa.hibernate.ddl-auto=update
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
```

### Qué significa cada línea

| Propiedad | Qué hace | ¿Debes cambiarla? |
|---|---|---|
| `spring.application.name` | Nombre de la aplicación | No |
| `spring.datasource.url` | Dirección de conexión a MySQL: `localhost` (tu equipo), `3306` (puerto de MySQL) y `hotelDatabase` (**nombre de la base de datos**) | **Sí, si quieres otro nombre de base de datos o tu MySQL usa otro puerto** |
| `spring.datasource.username` | **Nombre de tu usuario de MySQL** (el usuario con el que entras a MySQL Workbench o a la consola de MySQL) | **Sí, ponlo tal cual lo tienes en tu equipo.** Por defecto MySQL usa `root`, pero si el tuyo se llama distinto, cámbialo |
| `spring.datasource.password` | **Contraseña de tu MySQL** | **Sí, ponla tal cual la configuraste en tu equipo** |
| `spring.jpa.hibernate.ddl-auto=update` | Crea y actualiza las tablas automáticamente según las entidades | No |
| `spring.jpa.database-platform` | Indica que se usa MySQL | No |

### Qué debes poner tú

1. **Nombre de la base de datos:** en la línea `spring.datasource.url`, cambia `hotelDatabase` por el nombre que quieras. Es la palabra que está entre `3306/` y `?`.

   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/NOMBRE_DE_TU_BD?createDatabaseIfNotExist=true
   ```

2. **Nombre de tu usuario (root):** en `spring.datasource.username`, escribe el nombre del usuario de MySQL de tu equipo. Normalmente es `root`, pero debe ser **el mismo usuario con el que entras a MySQL**.

   ```properties
   spring.datasource.username=root
   ```

   Si tu usuario se llama distinto (por ejemplo `admin` o `kevin`), cámbialo aquí:

   ```properties
   spring.datasource.username=TU_USUARIO
   ```

3. **Contraseña:** en `spring.datasource.password`, escribe la contraseña **de ese mismo usuario** de MySQL.

   ```properties
   spring.datasource.password=TU_CONTRASEÑA
   ```

> Si el usuario o la contraseña no coinciden con los de tu MySQL, el backend no arranca y muestra el error `Access denied for user`.

> **No necesitas crear la base de datos a mano.** Gracias a `createDatabaseIfNotExist=true`, MySQL la crea al arrancar, y `ddl-auto=update` crea las tablas (`usuarios`, `habitaciones`, `reservaciones`, `movimientos`).

> **Importante:** no subas a GitHub tu contraseña real. Deja un valor de ejemplo en el repositorio y cambia el valor solo en tu equipo.

## Cómo ejecutar el proyecto

### 1. Iniciar el backend

1. Asegúrate de que MySQL esté encendido.
2. Configura `application.properties` como se explicó arriba.
3. Abre la carpeta `test1` en IntelliJ y ejecuta `Test1Application`.
   También puedes ejecutarlo desde la terminal dentro de `test1`:

   ```bash
   # Windows
   mvnw.cmd spring-boot:run

   # Linux / macOS
   ./mvnw spring-boot:run
   ```
4. El servidor queda disponible en `http://localhost:8080`.

Al primer arranque se crean automáticamente dos usuarios de prueba:

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | `admin@hotel.com` | `admin123` |
| Cliente | `cliente@hotel.com` | `123456` |

### 2. Abrir el frontend

1. Abre la carpeta `HotelConnect-Vistas3`.
2. Abre `index.html` en el navegador (por ejemplo, desde IntelliJ con el ícono del navegador, o con doble clic).
3. El frontend se comunica con el backend en `http://localhost:8080`, así que el backend debe estar encendido.

### 3. Flujo sugerido de prueba

1. Inicia sesión como administrador y agrega habitaciones con distintos precios.
2. Entra a **Habitaciones**: se muestran ordenadas por precio y puedes buscar por precio exacto (búsqueda binaria).
3. Inicia sesión como cliente y haz una reservación.
4. Renta todas las habitaciones de un tipo y reserva ese tipo: la reservación entra a la lista de espera (cola). Cuando el administrador libera una habitación de ese tipo, se asigna automáticamente.
5. Revisa la bitácora en el panel del administrador: el último movimiento aparece arriba (pila).

## Endpoints de la API

Base URL: `http://localhost:8080/api/hotel`

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/login` | Inicia sesión (correo y contraseña) |
| POST | `/registro` | Registra un cliente nuevo |
| GET | `/habitaciones` | Lista todas las habitaciones |
| GET | `/habitaciones/ordenadas` | Habitaciones ordenadas por precio (inserción) |
| GET | `/habitaciones/buscar?precio=199` | Busca habitaciones por precio (búsqueda binaria) |
| POST | `/habitaciones` | Agrega una habitación |
| PUT | `/habitaciones/{id}/estado` | Cambia el estado de una habitación |
| GET | `/reservas` | Lista las reservaciones |
| GET | `/reservas/espera` | Lista las reservaciones en espera (cola) |
| POST | `/reservas` | Crea una reservación (requiere sesión iniciada) |
| GET | `/bitacora` | Movimientos del sistema, del más reciente al más antiguo |

## Tecnologías

- Java, Spring Boot, Spring Data JPA, Lombok
- MySQL
- HTML, CSS (Bootstrap) y JavaScript
- Maven

## Notas

- La lista de espera de reservaciones vive en memoria, por lo que se vacía al reiniciar el servidor.
- El control de acceso por rol (administrador / cliente) se valida en el frontend; el proyecto es de uso académico.
