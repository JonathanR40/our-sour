# Our Sour · DSY1105 · Desarrollo de Aplicaciones Móviles

App Android + backend Spring Boot para **Our Sour**: el consumidor elige los ingredientes que tiene en casa,
ve las recetas compatibles, escanea el QR de la botella y pide lo que le falta. El catálogo es como el de una botillería:
jarabes y tónica Our Sour, destilados, bebidas, cerveza, vino y hielo.

- **Integrante:** Jonathan Rodríguez
- **Docente:** Fernando Antonio Sepúlveda Ramírez
- **Sección:** DESARROLLO DE APLICACIONES MOVILES_007V · Sede Padre Alonso Ovalle

## Contenido del repositorio
| Carpeta | Qué es | Cómo se abre |
|---|---|---|
| `mobile/` | App Android: Kotlin, Jetpack Compose, MVVM, Room, Retrofit y QR ZXing | Android Studio |
| `backend/` | API REST: Spring Boot 4.1.2, Java 21, MySQL, JWT | IntelliJ IDEA |

## Arquitectura
```
 App Android (MVVM)                         Backend Spring Boot                 MySQL Server   
 View → ViewModel → Repository ──Retrofit──▶ Controller → Service → Repository ─▶ db_our_sour
                       │        (JSON+JWT)   SecurityConfig + JwtAuthFilter
                       └──▶ Room (sesión, carrito, mis ingredientes)
```

## Puesta en marcha (en este orden)
1. **MySQL**: abre MySQL Workbench → Local instance (debe conectar). Escribe tu clave de root en
   `backend/src/main/resources/application.properties`. XAMPP es opcional (ver `backend/README.md`).
2. **Backend:** IntelliJ → abrir `backend` → ▶ `OurSourBackendApplication`. Prueba: http://localhost:8080/api/productos
3. **App:** Android Studio → abrir `mobile` → ▶ en el emulador.
4. Ingresa con `cliente@oursour.cl` / `cliente` o `admin@oursour.cl` / `admin`.

Detalles en `backend/README.md` y `mobile/README.md`. El APK firmado se explica en `mobile/FIRMAR_APK.md`.

## Subir a GitHub (primera vez)
1. En github.com → **New repository** → nombre `our-sour` → **Public** → *sin* README → Create.
2. En una terminal dentro de esta carpeta (la que contiene `mobile` y `backend`):
```bash
git init
git add .
git commit -m "Our Sour: app móvil + backend Spring Boot"
git branch -M main
git remote add origin https://github.com/TU_USUARIO/our-sour.git
git push -u origin main
```
3. Para cambios posteriores: `git add .` → `git commit -m "mensaje"` → `git push`.

El `.gitignore` deja fuera `local.properties`, las carpetas `build`/`target` y el keystore del APK.

⚠️ **Antes del primer push**, borra tu contraseña de `backend/src/main/resources/application.properties`
(deja `spring.datasource.password=` vacío) para no publicarla en GitHub.
