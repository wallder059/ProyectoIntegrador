# 🔧 Instrucciones para Desinstalar y Reinstalar la App

## ⚠️ Problema
Cuando se actualiza la estructura de la base de datos, a veces es necesario desinstalar y reinstalar la aplicación para que la base de datos se recree con la nueva estructura.

## 📱 Pasos para Desinstalar

### Opción 1: Desde Android Studio
1. Abre Android Studio
2. Ve a **Device Manager** o conecta tu dispositivo/emulador
3. En la terminal, ejecuta:
   ```bash
   adb uninstall com.example.proyectointegrador1
   ```
4. O simplemente ejecuta la app de nuevo desde Android Studio (reinstalará automáticamente)

### Opción 2: Desde el Dispositivo
1. Ve a **Configuración** → **Apps**
2. Busca **ProyectoIntegrador1** o el nombre de tu app
3. Toca en la app
4. Toca **Desinstalar**
5. Confirma la desinstalación

## 🚀 Pasos para Reinstalar

### Desde Android Studio:
1. Conecta tu dispositivo/emulador
2. Haz clic en el botón **Run** (▶️) o presiona `Shift + F10`
3. La app se instalará automáticamente con la nueva estructura de base de datos

## ✅ Verificación

Después de reinstalar:
1. La base de datos se creará automáticamente con todas las columnas necesarias:
   - ✅ metodoPago
   - ✅ areaHectareas
   - ✅ placas

2. Verifica en Logcat (Android Studio):
   - Busca logs con tag: `DatabaseHelper`
   - Deberías ver: `"Columna metodoPago agregada exitosamente"` (si migra)
   - O si es instalación nueva: la tabla se creará directamente

3. Prueba publicar una maquinaria:
   - Debería aparecer inmediatamente en las cards
   - Las placas deberían guardarse correctamente

## 🔍 Verificar Errores (Si Persiste)

Si después de desinstalar/reinstalar sigue sin funcionar:

1. Abre **Logcat** en Android Studio
2. Filtra por tag: `DatabaseHelper` o `MaquinariaService`
3. Busca líneas con `✗ ERROR` o `EXCEPCIÓN`
4. Comparte los errores para diagnosticar

## 📝 Nota Importante

**⚠️ PERDERÁS TODOS TUS DATOS** al desinstalar:
- Usuarios registrados
- Maquinarias publicadas
- Reservas

Si necesitas conservar datos, deberás exportarlos antes o usar una versión de la base de datos con migración más robusta.





