# Our Sour – App Android (Kotlin + Jetpack Compose + Retrofit + Room)

App para el consumidor de Our Sour: elige los ingredientes que tiene en casa, ve las recetas compatibles,
escanea el QR de la botella, arma su carrito y confirma pedidos. El administrador mantiene el catálogo.

La app está conectada al backend Spring Boot (carpeta `backend`). El catálogo es como el de una botillería:
jarabes y tónica Our Sour, destilados, bebidas, cerveza, vino y hielo.

## Arquitectura MVVM
```
View (Compose) → ViewModel → Repository ─┬→ Retrofit (remote) → Backend Spring Boot → MySQL
                                         └→ DAO (Room)       → base local del teléfono
```

| Dato | Dónde vive | Cómo llega |
|---|---|---|
| Usuarios (registro, login, perfil) | MySQL | API (`api/auth`, `api/usuarios/me`) |
| Catálogo de productos | MySQL | API (`api/productos`) |
| Ingredientes y recetas | MySQL | API (`api/ingredientes`, `api/recetas`) |
| Pedidos | MySQL | API (`api/pedidos`) |
| Sesión + token JWT | Room (`sesion`) | local |
| Carrito | Room (`carro`) | local; al confirmar se envía al backend |
| Mis ingredientes | Room (`usuario_ingrediente`) | local |

## Cómo ejecutarla
1. Enciende el backend (ver `backend/README.md`): MySQL encendido (Workbench → Local instance), luego IntelliJ → ▶.
2. Android Studio → **Open** → esta carpeta (`mobile`) y espera el *Gradle Sync*.
3. Si tenías instalada una versión anterior de Our Sour, **desinstálala** (cambiaron las tablas de Room).
4. Ejecuta ▶ en el emulador.
5. Cuentas de prueba (creadas por el backend):
   - Cliente: `cliente@oursour.cl` / `cliente`
   - Administrador: `admin@oursour.cl` / `admin`

## Emulador o celular físico
La dirección del backend se cambia en **dos líneas**:

| | `remote/RetrofitClient.kt` | `res/xml/network_security_config.xml` |
|---|---|---|
| Emulador | `USAR_CELULAR = false` (usa 10.0.2.2) | ya incluye 10.0.2.2 |
| Celular | `USAR_CELULAR = true` y tu IP en `IP_CELULAR` | la misma IP en el tercer `<domain>` |

Para ver tu IP: en Windows abre **cmd** y escribe `ipconfig` → "Dirección IPv4" del adaptador Wi-Fi (ej. 192.168.1.15).
El celular y el PC deben estar en la **misma red Wi-Fi**. Si no conecta, permite Java en el Firewall de Windows.

Prueba rápida desde el navegador del celular: `http://TU_IP:8080/api/productos` tiene que mostrar el JSON.

## Packages
| Package | Responsabilidad |
|---|---|
| `model` | Clases de datos. `Sesion`, `Carro` y `UsuarioIngrediente` son tablas de Room (`@Entity`) |
| `dao` | Consultas de Room (`@Query`, `@Insert`, `@Update`, `@Delete`) |
| `database` | `AppDatabase` (Room 3, Singleton, base `db_our_sour_local`) |
| `remote` | Retrofit: `RetrofitClient` (URL + token), `OurSourApi` (peticiones), `ApiDto` (JSON) y `ErrorApi` (mensajes de error) |
| `repository` | Intermediario: decide si el dato va a la API o a Room |
| `viewmodel` | Estado de cada pantalla y lógica (corrutinas con `viewModelScope`) |
| `view` | Pantallas Compose: 5 del cliente, 2 del admin, más login y registro |
| `navigation` | `Routes`, `AppNavigation` (NavHost) y las barras inferiores |
| `ui` | Tema (paleta de `Color.kt`) y componentes reutilizables |
| `util` | Validación del RUT, formato de precios y fechas, QR y compatibilidad de recetas |

## Lector QR (ZXing)
El botón flotante de **Recetas** abre la cámara. El texto leído (ej. `OURSOUR-P-1`) se envía al backend:
`GET api/productos/qr/OURSOUR-P-1`. Si el producto existe, se puede agregar al carrito; si responde 404, el código no es de Our Sour.
El código QR de cada botella aparece en **Editar producto** (administrador).

## APK firmado
Ver **FIRMAR_APK.md**.

## Pruebas unitarias
`app/src/test/.../ValidacionesTest.kt` (clic derecho → Run).
