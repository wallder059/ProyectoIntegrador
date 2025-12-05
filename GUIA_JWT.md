# 🔐 Guía de Autenticación JWT

Esta guía explica cómo funciona la autenticación JWT en la aplicación.

## ✅ Lo que está configurado

1. ✅ **Librería JWT** (`jjwt`) agregada para decodificar tokens
2. ✅ **JwtUtils** para decodificar y validar tokens JWT
3. ✅ **AuthInterceptor** actualizado para validar tokens antes de enviarlos
4. ✅ **SessionManager** con métodos para validar tokens JWT
5. ✅ **ApiAuthService** actualizado para validar tokens al hacer login

## 🔑 Cómo funciona JWT

### Estructura de un JWT Token

Un JWT tiene 3 partes separadas por puntos (`.`):
```
header.payload.signature
```

**Ejemplo:**
```
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c
```

1. **Header**: Tipo de token y algoritmo
2. **Payload**: Datos del usuario (ID, email, rol, expiración, etc.)
3. **Signature**: Firma para verificar integridad

### Información típica en el Payload (Claims)

```json
{
  "sub": "1234567890",           // Subject (ID del usuario)
  "email": "usuario@ejemplo.com",
  "role": "CLIENTE",             // Rol del usuario
  "iat": 1516239022,            // Issued At (cuándo se emitió)
  "exp": 1516242622             // Expiration (cuándo expira)
}
```

## 🛠️ Uso en la Aplicación

### 1. Login y Guardar Token

Cuando el usuario hace login, el token JWT se guarda automáticamente:

```java
ApiAuthService apiAuthService = new ApiAuthService(this);
apiAuthService.login(email, password, new ApiAuthService.AuthCallback() {
    @Override
    public void onSuccess(Usuario usuario) {
        // El token JWT ya está guardado y validado
        // Ahora puedes hacer requests autenticadas
    }
});
```

### 2. Token se Agrega Automáticamente

El `AuthInterceptor` agrega automáticamente el token a todas las requests:

```java
// No necesitas hacer nada, el interceptor lo hace automáticamente
MachlyApiService apiService = ApiClient.getApiService();
Call<ApiResponse<List<Maquinaria>>> call = apiService.getAllMaquinarias();
// El header "Authorization: Bearer {token}" se agrega automáticamente
```

### 3. Validación Automática de Expiración

El interceptor valida que el token no haya expirado antes de enviarlo:

- ✅ Si el token es válido → se envía la request
- ❌ Si el token expiró → se limpia la sesión y se retorna 401

### 4. Extraer Información del Token

Puedes extraer información del usuario desde el token JWT:

```java
SessionManager sessionManager = new SessionManager(this);

// Verificar si el token es válido
boolean isValid = sessionManager.isTokenValid();

// Obtener información completa del token
JwtUtils.TokenInfo tokenInfo = sessionManager.getTokenInfo();
if (tokenInfo != null) {
    String userId = tokenInfo.userId;
    String email = tokenInfo.email;
    String role = tokenInfo.role;
    long expirationTime = tokenInfo.expirationTime;
}

// O métodos directos
String userId = JwtUtils.getUserIdFromToken(token);
String email = JwtUtils.getEmailFromToken(token);
String role = JwtUtils.getRoleFromToken(token);
```

## 🔄 Refresh Token (Opcional)

Si tu API usa refresh tokens, están guardados en `SessionManager`:

```java
// Guardar refresh token (ya se hace automáticamente en login)
sessionManager.saveRefreshToken(refreshToken);

// Obtener refresh token
String refreshToken = sessionManager.getRefreshToken();

// Implementar lógica para refrescar el token cuando expire
// (esto dependería de si tu API tiene un endpoint para refrescar tokens)
```

## ⚠️ Manejo de Tokens Expirados

Cuando un token expira:

1. **El AuthInterceptor detecta** que el token expiró
2. **Limpia la sesión** automáticamente
3. **Retorna 401** al usuario

**Para mejorar la experiencia, puedes:**

```java
// En tu Activity/Fragment, detectar 401 y redirigir a login
if (error.contains("401") || error.contains("No autorizado")) {
    Toast.makeText(context, "Tu sesión expiró. Por favor inicia sesión nuevamente.", 
                   Toast.LENGTH_LONG).show();
    Intent intent = new Intent(context, LoginActivity.class);
    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
    startActivity(intent);
}
```

## 📋 Métodos Disponibles

### JwtUtils

```java
// Decodificar payload del token
JsonObject payload = JwtUtils.decodeJwtPayload(token);

// Extraer información
String userId = JwtUtils.getUserIdFromToken(token);
String email = JwtUtils.getEmailFromToken(token);
String role = JwtUtils.getRoleFromToken(token);

// Validar token
boolean isValid = JwtUtils.isTokenValid(token);

// Obtener tiempo de expiración
long expTime = JwtUtils.getExpirationTime(token); // en milisegundos

// Información completa
JwtUtils.TokenInfo info = JwtUtils.getTokenInfo(token);
```

### SessionManager

```java
// Guardar token JWT
sessionManager.saveAuthToken(jwtToken);

// Obtener token
String token = sessionManager.getAuthToken();

// Obtener token formateado para headers
String header = sessionManager.getAuthTokenHeader(); // "Bearer {token}"

// Validar token
boolean isValid = sessionManager.isTokenValid();

// Información del token
JwtUtils.TokenInfo info = sessionManager.getTokenInfo();
```

## 🔒 Seguridad

### Buenas Prácticas

1. ✅ **El token se guarda en SharedPreferences** (privado, solo tu app puede acceder)
2. ✅ **Validación de expiración** antes de cada request
3. ✅ **Formato estándar** "Bearer {token}" en headers
4. ✅ **Limpieza automática** cuando el token expira

### ⚠️ Notas Importantes

- **NO compartas tokens JWT** públicamente
- **NO los envíes en URLs** (usar headers siempre)
- El token se decodifica pero **NO se verifica la firma** (el servidor lo hace)
- Si el token expira, el usuario debe hacer login nuevamente

## 🧪 Probar JWT

### Ver el contenido de un token

Puedes usar herramientas online como:
- https://jwt.io/ para decodificar y ver el contenido

O en la app:
```java
JwtUtils.TokenInfo info = sessionManager.getTokenInfo();
Log.d(TAG, "Token info: " + info);
```

### Debug en Logcat

El `AuthInterceptor` y `ApiAuthService` loguean información sobre tokens:
- ✅ Token válido guardado
- ⚠️ Token expirado
- ❌ Token inválido

## 🎯 Próximos Pasos

1. ✅ Probar login y verificar que el token se guarda
2. ✅ Verificar que las requests autenticadas funcionan
3. ✅ Probar con un token expirado para ver el manejo
4. ⏳ Implementar refresh token si tu API lo soporta

¿Tienes preguntas sobre JWT? ¡Pregúntame!


