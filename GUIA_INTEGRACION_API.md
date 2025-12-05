# 🔌 Guía de Integración de API

Esta guía explica cómo integrar tu API de Machly con la aplicación Android.

## 📋 Estado Actual

✅ **Completado:**
- ✅ Retrofit configurado con dependencias
- ✅ ApiClient creado con URL base: `https://machlyapi.onrender.com/`
- ✅ Interfaz `MachlyApiService` con endpoints base
- ✅ Modelos Request/Response (DTOs) creados
- ✅ Adaptador de fechas personalizado para Gson
- ✅ Logging de requests habilitado para debug

⚠️ **Pendiente de Ajustar:**
- ⚠️ Endpoints específicos según tu documentación Swagger
- ⚠️ Manejo de tokens de autenticación
- ⚠️ Integración con servicios existentes (AuthService, MaquinariaService, etc.)

## 🔍 Pasos para Completar la Integración

### 1. Revisar tu API en Swagger

Visita: https://machlyapi.onrender.com/swagger/index.html

**Revisa los siguientes puntos:**

1. **Estructura de Endpoints:**
   - ¿Los endpoints siguen el patrón `/api/auth/login`, `/api/maquinarias`, etc.?
   - ¿O usan otro prefijo como `/v1/auth/login`?

2. **Autenticación:**
   - ¿Cómo se maneja? (JWT Token, Bearer Token, API Key)
   - ¿En qué formato se envía? (Header `Authorization: Bearer {token}`, etc.)
   - ¿El login retorna un token?

3. **Estructura de Respuestas:**
   - ¿Las respuestas son: `{ success: true, data: {...} }`?
   - ¿O directamente retornan los objetos: `{ id: 1, nombre: "..." }`?
   - ¿Cómo se manejan los errores?

4. **Formato de Fechas:**
   - ¿Qué formato usan? (`2024-12-03T10:30:00Z`, `2024-12-03`, etc.)

### 2. Ajustar `MachlyApiService.java`

Edita el archivo: `app/src/main/java/com/example/proyectointegrador1/api/MachlyApiService.java`

**Ejemplo de cambios necesarios:**

Si tu API tiene endpoints diferentes:
```java
// Cambiar de:
@POST("api/auth/login")
// A (si fuera):
@POST("v1/auth/login")
```

Si tu API no usa `ApiResponse<T>`:
```java
// Cambiar de:
Call<ApiResponse<Usuario>> register(@Body RegisterRequest request);
// A:
Call<Usuario> register(@Body RegisterRequest request);
```

### 3. Actualizar SessionManager para Tokens

Si tu API usa tokens JWT, actualiza `SessionManager.java`:

```java
private static final String KEY_AUTH_TOKEN = "authToken";

public void saveAuthToken(String token) {
    editor.putString(KEY_AUTH_TOKEN, token);
    editor.commit();
}

public String getAuthToken() {
    return pref.getString(KEY_AUTH_TOKEN, null);
}
```

### 4. Crear Servicio Wrapper (Opcional pero Recomendado)

Crea un servicio que envuelva las llamadas a la API y maneje errores:

```java
public class ApiAuthService {
    private MachlyApiService apiService;
    private SessionManager sessionManager;
    
    public void login(String email, String password, AuthCallback callback) {
        LoginRequest request = new LoginRequest(email, password);
        apiService.login(request).enqueue(new Callback<ApiResponse<LoginResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<LoginResponse>> call, 
                                 Response<ApiResponse<LoginResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<LoginResponse> apiResponse = response.body();
                    if (apiResponse.isSuccess()) {
                        LoginResponse loginResponse = apiResponse.getData();
                        // Guardar token y usuario
                        sessionManager.saveAuthToken(loginResponse.getToken());
                        sessionManager.createLoginSession(loginResponse.getUsuario());
                        callback.onSuccess(loginResponse.getUsuario());
                    } else {
                        callback.onError(apiResponse.getMessage());
                    }
                } else {
                    callback.onError("Error en la respuesta del servidor");
                }
            }
            
            @Override
            public void onFailure(Call<ApiResponse<LoginResponse>> call, Throwable t) {
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }
}
```

### 5. Modo Híbrido: API + SQLite Local (Recomendado)

**Ventajas:**
- Funciona offline (usa SQLite)
- Sincroniza cuando hay conexión (usa API)
- Mejor experiencia de usuario

**Estrategia:**
1. Intentar primero con API
2. Si falla, usar SQLite local
3. Cuando haya conexión, sincronizar

## 🔧 Configuración Actual

### URL Base
```java
private static final String BASE_URL = "https://machlyapi.onrender.com/";
```

### Dependencias Agregadas
- Retrofit 2.9.0
- Gson Converter 2.9.0
- OkHttp Logging Interceptor 4.12.0

### Estructura de Archivos Creada
```
app/src/main/java/com/example/proyectointegrador1/
├── api/
│   ├── ApiClient.java                    # Configuración de Retrofit
│   ├── MachlyApiService.java             # Interface de endpoints
│   ├── adapters/
│   │   └── DateTypeAdapter.java          # Manejo de fechas
│   └── models/
│       ├── ApiResponse.java              # Wrapper de respuestas
│       ├── LoginRequest.java             # Request de login
│       ├── LoginResponse.java            # Response de login
│       ├── RegisterRequest.java          # Request de registro
│       ├── VerificacionRequest.java      # Request de verificación
│       ├── VerComoClienteRequest.java    # Request ver como cliente
│       ├── EstadoReservaRequest.java     # Request cambio estado
│       └── DisponibilidadResponse.java   # Response disponibilidad
```

## 🚀 Próximos Pasos

1. **Revisa tu Swagger** y compara con `MachlyApiService.java`
2. **Ajusta los endpoints** según tu API real
3. **Prueba una llamada simple** (ej: obtener todas las maquinarias)
4. **Implementa el manejo de tokens** si tu API lo requiere
5. **Integra con los servicios existentes** (AuthService, MaquinariaService, etc.)

## 📝 Notas Importantes

- **Logging habilitado**: Los requests/responses se mostrarán en Logcat (útil para debug)
- **Timeouts**: Configurados en 30 segundos (ajustar si necesario)
- **Fechas**: El adaptador soporta múltiples formatos comunes
- **Offline**: Por ahora solo está configurado para API, considera agregar cache local

## ❓ ¿Necesitas Ayuda?

Si me pasas:
1. Ejemplos de requests/responses de tu API
2. Estructura exacta de tus endpoints
3. Formato de autenticación

Puedo ayudarte a ajustar el código específicamente para tu API.


