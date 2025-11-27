# Instrucciones para Probar la Aplicación

## ✅ Configuración

La aplicación ahora usa **SQLite nativo de Android**. **NO se requiere Firebase ni configuración externa**.

## 🚀 Pasos para Probar

### 1. Sincronizar el Proyecto
- En Android Studio: **File → Sync Project with Gradle Files** o presiona `Ctrl+Shift+O`
- Espera a que termine la sincronización

### 2. Ejecutar la Aplicación
- Conecta un dispositivo Android o inicia un emulador
- Haz clic en **Run** (▶️) en Android Studio
- La app iniciará en `SplashActivity`

### 3. Datos de Prueba Incluidos

La base de datos se inicializa automáticamente con datos de ejemplo:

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

#### Opción A: Cliente
1. En la pantalla de Login, toca "No tienes cuenta? Regístrate"
2. Completa el formulario:
   - **Nombre**: Tu nombre completo
   - **Teléfono**: Tu número de teléfono
   - **Correo**: Un correo válido (ej: test@test.com)
   - **Usuario**: Un nombre de usuario único
   - **Contraseña**: Mínimo 6 caracteres
3. Selecciona **"Cliente"** como tipo de cuenta
4. Toca "Continuar"
5. Serás redirigido a la pantalla principal

#### Opción B: Prestador
- Mismo proceso, pero selecciona **"Prestador"** como tipo de cuenta

### 5. Probar Funcionalidades

#### Como Cliente:

**Búsqueda:**
- Toca la barra de búsqueda
- Escribe el nombre de una maquinaria (ej: "Tractor", "Cosechadora")
- Verás resultados en tiempo real

**Filtros por Categoría:**
- Toca "Caña", "Semillas" o "Servicio" en la parte superior
- Verás solo las maquinarias de esa categoría

**Ver Detalle:**
- Toca cualquier card de maquinaria
- Verás información completa (nombre, tipo, categoría, precio, ubicación, descripción)
- Selecciona fechas de inicio y fin usando los botones de fecha
- Toca "Agregar al Carrito"

**Carrito:**
- Toca el botón "Carrito" (🛒) en la barra inferior
- Verás todos los items agregados con fechas y precios
- Puedes eliminar items individuales
- Verás el total a pagar
- Toca "Confirmar Reservas" para crear las reservas

#### Como Prestador:
- Verás las mismas opciones pero **sin poder agregar al carrito**
- (La funcionalidad de publicar maquinaria será en Fase 3)

## ⚠️ Problemas Comunes

### Error: "No hay maquinarias disponibles"
- **Solución**: La base de datos se inicializa automáticamente. Si no aparecen datos:
  - Desinstala la app completamente
  - Vuelve a instalar y ejecutar
  - Los datos de ejemplo se crearán automáticamente

### Error: "Error al cargar maquinarias"
- **Solución**: 
  - Verifica que la aplicación tenga permisos de almacenamiento
  - Reinicia la aplicación
  - Si persiste, desinstala y vuelve a instalar

### Error: "Usuario o contraseña incorrectos"
- **Solución**: 
  - Asegúrate de usar el mismo email/usuario y contraseña que registraste
  - Verifica que no haya espacios en blanco al inicio o final
  - Si olvidaste la contraseña, crea una nueva cuenta

### La app se cierra al iniciar
- **Solución**: 
  - Sincroniza el proyecto con Gradle
  - Verifica que no haya errores de compilación
  - Limpia el proyecto: **Build → Clean Project**

## ✅ Checklist de Funcionalidades

- [x] Splash Screen → Login/Register
- [x] Login con email/usuario y contraseña
- [x] Registro con selección de rol (Cliente/Prestador)
- [x] Pantalla principal con búsqueda
- [x] Filtros por categoría (Caña, Semillas, Servicio)
- [x] Cards de maquinarias clickeables
- [x] Detalle de maquinaria
- [x] Selección de fechas (DatePicker)
- [x] Agregar al carrito (solo Clientes)
- [x] Ver carrito
- [x] Eliminar del carrito
- [x] Confirmar reservas
- [x] Datos de ejemplo incluidos automáticamente

## 🔄 Próximos Pasos (Fase 3)

- Pantalla para publicar maquinaria (Prestadores)
- Pantalla de mis publicaciones (Prestadores)
- Pantalla de mis reservas (Clientes)
- Mejoras visuales y carga de imágenes
- Exportar/importar datos

## 📝 Notas Importantes

- ✅ **Sin configuración externa**: No necesitas Firebase, servidores, ni internet
- ✅ **Funciona offline**: Todos los datos se guardan localmente
- ✅ **Datos de ejemplo incluidos**: La base de datos se inicializa automáticamente
- ⚠️ **Solo local**: Los datos no se sincronizan entre dispositivos
- ⚠️ **Sin backup automático**: Los datos se pierden si desinstalas la app

## 📍 Ubicación de la Base de Datos

La base de datos SQLite se guarda en:
```
/data/data/com.example.proyectointegrador1/databases/maquinaria_db
```

Para ver la base de datos:
1. Abre **Device File Explorer** en Android Studio
2. Navega a `/data/data/com.example.proyectointegrador1/databases/`
3. Descarga el archivo `maquinaria_db` para inspeccionarlo con un visor SQLite
