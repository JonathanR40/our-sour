# Cómo generar el APK firmado (Android Studio)

Un APK **firmado** lleva un certificado digital (el *keystore*) que prueba quién hizo la app.
Android no instala actualizaciones de una app si la firma no coincide con la anterior, y Google Play no acepta apps sin firma.

## Antes de firmar
1. En `app/src/main/java/.../remote/RetrofitClient.kt` revisa `USAR_CELULAR`:
   - `false` → el APK funciona en el **emulador** (10.0.2.2).
   - `true` → el APK funciona en tu **celular** (pon tu IP en `IP_CELULAR` y en `res/xml/network_security_config.xml`).
2. Ten MySQL encendido (Workbench → Local instance) y el backend corriendo para probar después.

## Opción A: con el asistente (la más fácil)
1. Menú **Build → Generate Signed App Bundle or APK…**
2. Elige **APK** → Next.
3. En *Key store path* presiona **Create new…**
   - **Key store path:** una carpeta fuera del proyecto, por ejemplo `C:\Users\TU_USUARIO\oursour.jks`
   - **Password:** inventa una clave y **anótala** (si la pierdes, no podrás actualizar la app).
   - **Alias:** `oursour`, y su **Password** (puede ser la misma).
   - **Validity:** 25 años.
   - **Certificate:** tu nombre (Jonathan Rodríguez), Organización: Duoc UC, País: CL.
   - OK.
4. Next → elige la variante **release** → **Create**.
5. Al terminar aparece el aviso "APK(s) generated successfully" → **locate**.
   El archivo queda en `app/release/app-release.apk`.

## Opción B: automática con keystore.properties
1. Crea el keystore como en el paso 3 de la opción A y guárdalo como `mobile/oursour.jks`.
2. Copia `keystore.properties.ejemplo` como `keystore.properties` y escribe tus claves.
3. Panel **Gradle → app → Tasks → build → assembleRelease** (o en la terminal: `gradlew assembleRelease`).
4. El APK queda en `app/build/outputs/apk/release/app-release.apk`.

`build.gradle.kts` lee esos datos solo si el archivo existe. Tanto el `.jks` como `keystore.properties` están en `.gitignore`: **las claves nunca se suben a GitHub**.

## Instalarlo en el celular
- Pasa `app-release.apk` al teléfono (cable, Drive o correo) y ábrelo. Acepta "instalar apps desconocidas".
- O, con el celular conectado por USB: `adb install app-release.apk`.
- Si ya tenías la versión de pruebas (debug), **desinstálala primero**: tienen firmas distintas.

## ¿Cómo compruebo que está firmado?
En la terminal de Android Studio:
```
%ANDROID_HOME%\build-tools\<versión>\apksigner verify --print-certs app-release.apk
```
Debe mostrar tu nombre en "Signer #1 certificate DN".
