# Instrucciones para Probar la Aplicación con SQLite

## ✅ Configuración Completada

La aplicación ahora usa **SQLite nativo de Android** en lugar de Firebase. No se requiere configuración adicional de servicios externos.

## 🚀 Pasos para Probar

### 1. Sincronizar el Proyecto
- Abre Android Studio
- Haz clic en **File > Sync Project with Gradle Files** o presiona `Ctrl+Shift+O` (Windows/Linux) o `Cmd+Shift+O` (Mac)
- Espera a que termine la sincronización

### 2. Ejecutar la Aplicación
- Conecta un dispositivo Android o inicia un emulador
- Haz clic en el botón **Run** (▶️) o presiona `Shift+F10`
- La aplicación se instalará y ejecutará automáticamente

### 3. Datos de Prueba Incluidos

La base de datos se inicializa automáticamente con los siguientes datos de ejemplo:

#### Maquinarias Disponibles:

**Categoría: SEMILLAS**
- Tractor John Deere 5075E - $150/día
- Cosechadora de Semillas Case IH - $200/día

**Categoría: CAÑA**
- Cosechadora de Caña New Holland - $180/día
- Tractor para Caña Massey Ferguson - $140/día

**Categoría: SERVICIO**
- Servicio de Siembra - $120/día
- Servicio de Fumigación - $100/día

### 4. Crear Cuenta de Prueba

1. En la pantalla de **Login**, toca "No tienes cuenta? Regístrate"
2. Completa el formulario:
   - **Nombre**: Tu nombre completo
   - **Teléfono**: Tu número de teléfono
   - **Correo**: Un correo válido (ej: test@test.com)
   - **Usuario**: Un nombre de usuario único
   - **Contraseña**: Mínimo 6 caracteres
   - **Rol**: Selecciona "Cliente" o "Prestador"
3. Toca **Continuar**

### 5. Probar Funcionalidades

#### Como Cliente:
- ✅ Ver maquinarias disponibles en el menú principal
- ✅ Buscar maquinarias por nombre
- ✅ Filtrar por categorías (Caña, Semillas, Servicio)
- ✅ Ver detalles de maquinaria
- ✅ Seleccionar fechas de reserva
- ✅ Agregar al carrito
- ✅ Ver carrito y confirmar reservas

#### Como Prestador:
- ✅ Ver maquinarias disponibles
- ✅ (Futuro) Publicar nuevas maquinarias

### 6. Ubicación de la Base de Datos

La base de datos SQLite se guarda en:
```
/data/data/com.example.proyectointegrador1/databases/maquinaria_db
```

Para ver la base de datos:
1. Abre **Device File Explorer** en Android Studio
2. Navega a `/data/data/com.example.proyectointegrador1/databases/`
3. Descarga el archivo `maquinaria_db` para inspeccionarlo con un visor SQLite

## 🔧 Ventajas de SQLite

- ✅ **Sin configuración externa**: No necesitas Firebase, servidores, ni internet
- ✅ **Funciona offline**: Todos los datos se guardan localmente
- ✅ **Rápido**: Acceso directo a la base de datos local
- ✅ **Simple**: No requiere autenticación de servicios externos
- ✅ **Gratis**: Sin límites ni costos

## ⚠️ Limitaciones

- ❌ **Solo local**: Los datos no se sincronizan entre dispositivos
- ❌ **Sin backup automático**: Los datos se pierden si desinstalas la app
- ❌ **Sin sincronización en tiempo real**: No hay actualizaciones automáticas

## 🐛 Solución de Problemas

### Error: "No se pueden cargar maquinarias"
- Verifica que la aplicación tenga permisos de almacenamiento
- Reinicia la aplicación
- Si persiste, desinstala y vuelve a instalar la app

### Error: "Usuario o contraseña incorrectos"
- Asegúrate de usar el mismo email/usuario y contraseña que registraste
- Verifica que no haya espacios en blanco al inicio o final

### La base de datos no se inicializa
- La base de datos se crea automáticamente en el primer inicio
- Si no aparecen datos, desinstala la app y vuelve a instalarla

## 📝 Notas Importantes

- Los datos se mantienen mientras la aplicación esté instalada
- Si desinstalas la app, todos los datos se eliminan
- Para producción, considera agregar funcionalidad de exportar/importar datos
- El hash de contraseñas usa SHA-256 (en producción usar bcrypt)
