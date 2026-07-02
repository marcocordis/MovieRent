# Firebase Setup Guide - MovieRent

## 1. Crear proyecto en Firebase Console

1. Ve a https://console.firebase.google.com/
2. Haz clic en **Crear un proyecto** (o agregar uno existente)
3. Dale un nombre (ej: `MovieRent`)
4. Puedes desactivar Google Analytics (opcional)
5. Espera a que se cree el proyecto

## 2. Registrar la app Android

1. Dentro del proyecto, haz clic en el icono de **Android** (`< />`)
2. **Package name:** `com.example.movierent`
3. **App nickname:** MovieRent
4. **SHA-1:** (opcional por ahora, necesario para Google Sign-In después)
5. Haz clic en **Registrar app**

## 3. Descargar google-services.json

1. Firebase te dará un archivo `google-services.json`
2. Descárgalo y **reemplaza** el archivo en:
   ```
   app/google-services.json
   ```
3. Haz clic en **Siguiente** y luego en **Continuar en la consola**

## 4. Habilitar autenticación Email/Password

1. En la consola de Firebase, ve a **Authentication** → **Sign-in method**
2. Haz clic en **Email/Password**
3. Activa el toggle **Habilitar**
4. Haz clic en **Guardar**

## 5. Compilar y probar

```bash
# Con Android Studio:
# File → Sync Project with Gradle Files
# Luego Run ▶
```

## Estructura agregada

| Archivo | Propósito |
|---|---|
| `app/google-services.json` | Configuración de Firebase (reemplazar con el tuyo) |
| `app/.../AuthManager.java` | Manejo de sesión Firebase Auth |
| `app/.../LoginActivity.java` | Pantalla de login/registro |
| `app/.../res/layout/activity_login.xml` | Layout del login |
| `app/build.gradle.kts` | Dependencias Firebase + Google Services plugin |
| `build.gradle.kts` | Google Services plugin agregado |
| `gradle/libs.versions.toml` | Firebase BoM + Auth versiones |
