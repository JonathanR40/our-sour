# Our Sour – Backend (Spring Boot 4.1.2 + MySQL + JWT)

API REST de **Our Sour**. La app Android la consume con Retrofit: registro, login, catálogo,
ingredientes, recetas y pedidos quedan guardados en MySQL (`db_our_sour`).

El catálogo funciona como el de una botillería: jarabes y tónica Our Sour, destilados (pisco, ron, vodka,
whisky, gin), bebidas (cola, ginger ale), cerveza, vino y hielo.

## Tecnologías
- Java 21 y Spring Boot 4.1.2 (Web MVC, Data JPA, Validation y Security), la misma versión del ejemplo del profesor
- MySQL Server (administrado con MySQL Workbench), puerto 3306, usuario `root`
- XAMPP es **opcional** (ver más abajo)
- JWT (JJWT 0.12.6) y contraseñas cifradas con BCrypt
- Arquitectura en capas: **Controller → Service → Repository → MySQL**, con DTO

## Cómo ejecutarlo
1. Abre **MySQL Workbench** y entra a **Local instance**: si se conecta, MySQL está encendido.
   Si no conecta: Windows + R → `services.msc` → **MySQL80** → clic derecho → **Iniciar**.
   Escribe tu clave de root en `src/main/resources/application.properties` (`spring.datasource.password=`).
2. Abre esta carpeta en **IntelliJ IDEA** (File → Open → carpeta `backend`) y espera a que Maven descargue las dependencias.
3. Ejecuta `OurSourBackendApplication` con el botón ▶ verde.
   La base `db_our_sour` y sus tablas se crean solas, y se cargan los datos iniciales.
4. Prueba en el navegador: http://localhost:8080/api/productos

Si aparece **Access denied for user 'root'**, revisa la clave en `application.properties`, en la línea `spring.datasource.password=`.

### XAMPP (opcional)
XAMPP instala y enciende MySQL con un botón (**Start**) y trae phpMyAdmin para ver las tablas.
Se usa en los computadores del instituto porque ahí suele haber varios programas usando el mismo puerto por defecto
(MySQL usa el 3306), y XAMPP permite cambiarlo fácilmente (Config → my.ini).
Con XAMPP, root viene sin contraseña: deja `spring.datasource.password=` vacío.

**Si MySQL usa otro puerto** (por ejemplo 3307), cambia el número en `spring.datasource.url=jdbc:mysql://localhost:3307/db_our_sour?...`.
Es el único cambio: la app Android no se toca.

## Usuarios de prueba
| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@oursour.cl | admin |
| Cliente | cliente@oursour.cl | cliente |

## Endpoints
| Método | Ruta | Quién puede usarla |
|---|---|---|
| POST | /api/auth/registro | público |
| POST | /api/auth/login | público |
| GET | /api/usuarios/me | con token |
| GET | /api/productos, /api/productos/{id} | público |
| GET | /api/productos/qr/{codigo} (ej. `OURSOUR-P-1`) | público |
| POST / PUT / DELETE | /api/productos, /api/productos/{id} | ADMIN |
| GET | /api/ingredientes | público |
| GET | /api/recetas | público |
| POST | /api/pedidos | CLIENTE |
| GET | /api/pedidos/mis-pedidos | con token |
| GET | /api/pedidos/{id} | dueño del pedido o ADMIN |
| GET | /api/pedidos | ADMIN |
| PUT | /api/pedidos/{id}/estado | ADMIN |

Las rutas protegidas llevan el header `Authorization: Bearer <token>`.

## Códigos de respuesta
| Código | Cuándo |
|---|---|
| 200 / 201 / 204 | OK / creado / eliminado |
| 400 | Datos inválidos (`@Valid`) |
| 401 | Sin token, token vencido o contraseña incorrecta |
| 403 | Tiene token pero no el rol (ej.: un cliente intenta crear un producto) |
| 404 | No existe (producto, pedido, QR que no es de Our Sour) |
| 409 | Regla del negocio (correo repetido, stock insuficiente) |

## Paquetes
| Paquete | Qué contiene |
|---|---|
| `model` | Entidades `@Entity`, una por tabla: Usuario, Producto, Ingrediente, Receta, Pedido, PedidoDetalle |
| `repository` | Interfaces `JpaRepository` (save, findAll, findById…) |
| `dto` | Forma del JSON que entra y sale (records) |
| `service` | Lógica del negocio (stock, BCrypt, token) |
| `controller` | Endpoints REST |
| `security` | `SecurityConfig` (reglas y BCrypt), `JwtService` (crea y valida el token) y `JwtAuthFilter` (revisa el token en cada petición) |
| `exception` | `GlobalExceptionHandler`: convierte los errores en JSON con su código HTTP |
| `config` | `DatosIniciales`: carga los usuarios, el catálogo, los ingredientes y las recetas |
| `util` | Validación del RUT y lectura del QR |

## Pruebas
- **Postman:** importa `postman/OurSour.postman_collection.json`. Ejecuta primero "Login cliente" y "Login admin"; el token se guarda solo.
- **IntelliJ:** abre `api.http`.
- **MySQL Workbench:** abre `sql/our_sour_mysql.sql` (File → Open SQL Script) y ejecuta las consultas con ⚡.
- **Pruebas unitarias** (JUnit 5 + Mockito, no necesitan MySQL): en `src/test`, clic derecho → Run.

## Celular físico
`server.address=0.0.0.0` deja que el celular se conecte al PC por la red Wi-Fi.
Si no conecta, permite Java en el **Firewall de Windows** (redes privadas).
