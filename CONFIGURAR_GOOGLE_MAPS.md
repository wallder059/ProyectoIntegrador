# Configuración de Google Maps

## ⚠️ IMPORTANTE: Configurar API Key

Para que Google Maps funcione, necesitas configurar tu API Key.

### Pasos para obtener tu API Key:

1. **Ve a Google Cloud Console**
   - Abre: https://console.cloud.google.com/

2. **Crea un nuevo proyecto o selecciona uno existente**

3. **Habilita la API de Maps SDK for Android**
   - Ve a "APIs & Services" > "Library"
   - Busca "Maps SDK for Android"
   - Haz clic en "Enable"

4. **Crea una API Key**
   - Ve a "APIs & Services" > "Credentials"
   - Haz clic en "Create Credentials" > "API Key"
   - Copia la API Key generada

5. **Configura restricciones (Recomendado)**
   - Edita la API Key
   - En "Application restrictions", selecciona "Android apps"
   - Agrega el package name: `com.example.proyectointegrador1`
   - Agrega el SHA-1 de tu certificado de firma

6. **Agregar API Key al proyecto**
   - Abre `app/src/main/AndroidManifest.xml`
   - Busca la línea: `<meta-data android:name="com.google.android.geo.API_KEY" android:value="YOUR_API_KEY_HERE" />`
   - Reemplaza `YOUR_API_KEY_HERE` con tu API Key real

### Obtener SHA-1 para restricciones:

**En Windows (PowerShell):**
```powershell
cd "C:\Program Files\Java\jdk-*\bin"
.\keytool.exe -list -v -keystore "%USERPROFILE%\.android\debug.keystore" -alias androiddebugkey -storepass android -keypass android
```

**En Mac/Linux:**
```bash
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
```

Copia el SHA-1 que aparece en "Certificate fingerprints".

### Nota sobre facturación:

- Google Maps requiere una cuenta de facturación habilitada
- Tienes $200 USD de crédito gratuito mensual
- Para desarrollo y pruebas, esto es más que suficiente

## ✅ Una vez configurado:

1. Sincroniza el proyecto: **File > Sync Project with Gradle Files**
2. Ejecuta la aplicación
3. Al publicar una maquinaria, toca "Seleccionar Ubicación en Mapa"
4. Toca en el mapa para colocar el marcador
5. Confirma la ubicación

## 🎯 Funcionalidades:

- ✅ Mapa interactivo de Google Maps
- ✅ Selección de ubicación tocando el mapa
- ✅ Marcador visual en la ubicación seleccionada
- ✅ Obtención automática de dirección desde coordenadas
- ✅ Guardado de coordenadas (latitud/longitud)
- ✅ Validación de ubicación antes de publicar



