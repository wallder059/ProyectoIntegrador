# ⚠️ Firebase ya NO es necesario

**La aplicación ahora usa SQLite nativo de Android.**

Este archivo se mantiene solo como referencia histórica. Para instrucciones actuales, consulta:
- `INSTRUCCIONES_PRUEBA.md` - Cómo probar la aplicación
- `INSTRUCCIONES_SQLITE.md` - Información sobre SQLite

---

# Configuración de Firebase (OBSOLETO)

## ⚠️ Ya no se requiere Firebase. La aplicación usa SQLite.

## Pasos para configurar Firebase en tu proyecto (NO NECESARIO)

### 1. Crear proyecto en Firebase Console
1. Ve a [Firebase Console](https://console.firebase.google.com/)
2. Haz clic en "Agregar proyecto" o selecciona un proyecto existente
3. Sigue los pasos del asistente

### 2. Agregar app Android
1. En la consola de Firebase, haz clic en el ícono de Android
2. Ingresa el **Package name**: `com.example.proyectointegrador1`
3. Descarga el archivo `google-services.json`

### 3. Agregar google-services.json
1. Copia el archivo `google-services.json` descargado
2. Pégalo en: `app/` (al mismo nivel que `build.gradle.kts`)
3. La estructura debe quedar así:
   ```
   app/
   ├── google-services.json  ← Aquí
   ├── build.gradle.kts
   └── src/
   ```

### 4. Habilitar servicios en Firebase Console
1. Ve a **Authentication** → **Sign-in method**
   - Habilita **Email/Password**
2. Ve a **Firestore Database**
   - Crea la base de datos en modo de prueba
   - Configura las reglas de seguridad (temporalmente para desarrollo):
   ```javascript
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       match /{document=**} {
         allow read, write: if request.auth != null;
       }
     }
   }
   ```

### 5. Sincronizar proyecto
1. En Android Studio, haz clic en **Sync Now** cuando aparezca la notificación
2. O ve a **File** → **Sync Project with Gradle Files**

## Estructura de Firestore

El proyecto creará automáticamente las siguientes colecciones:

- **usuarios**: Datos de los usuarios registrados
- **maquinarias**: Maquinarias publicadas por los prestadores
- **reservas**: Reservas realizadas por los clientes

## Notas importantes

- El archivo `google-services.json` es específico para tu proyecto
- No compartas este archivo públicamente
- Las reglas de Firestore deben ajustarse según tus necesidades de seguridad

