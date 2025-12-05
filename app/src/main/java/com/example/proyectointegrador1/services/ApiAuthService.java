package com.example.proyectointegrador1.services;

import android.content.Context;
import android.util.Log;

import com.example.proyectointegrador1.api.ApiClient;
import com.example.proyectointegrador1.api.ApiResponseHandler;
import com.example.proyectointegrador1.api.MachlyApiService;
import com.example.proyectointegrador1.api.models.ApiResponse;
import com.example.proyectointegrador1.api.models.LoginRequest;
import com.example.proyectointegrador1.api.models.LoginResponse;
import com.example.proyectointegrador1.api.models.RegisterRequest;
import com.example.proyectointegrador1.api.models.dto.UpdateRoleDto;
import com.example.proyectointegrador1.api.models.dto.UpdateUserDto;
import com.example.proyectointegrador1.api.models.dto.UserDto;
import com.example.proyectointegrador1.api.models.dto.UserRoleResponseDto;
import com.example.proyectointegrador1.models.Usuario;
import com.example.proyectointegrador1.utils.JwtUtils;
import com.example.proyectointegrador1.utils.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Servicio que maneja autenticación usando la API
 * Este es un ejemplo de cómo integrar la API en los servicios existentes
 */
public class ApiAuthService {
    private static final String TAG = "ApiAuthService";
    private MachlyApiService apiService;
    private SessionManager sessionManager;
    private Context context;

    public ApiAuthService(Context context) {
        this.context = context;
        // Inicializar ApiClient si no se ha hecho
        ApiClient.init(context);
        this.apiService = ApiClient.getApiService();
        this.sessionManager = new SessionManager(context);
    }

    // Interfaz para callbacks (compatible con AuthService existente)
    public interface AuthCallback {
        void onSuccess(Usuario usuario);
        void onError(String error);
    }

    /**
     * Registrar nuevo usuario en la API
     * @param name Nombre del usuario
     * @param lastname Apellido del usuario
     * @param email Email del usuario
     * @param password Contraseña
     * @param phone Teléfono del usuario
     * @param role Rol del usuario (PROVIDER o RENTER)
     */
    public void register(String name, String lastname, String email, String password, String phone, String role,
                        AuthCallback callback) {
        
        // Log para debug
        Log.d(TAG, "Registrando usuario: " + email + ", Rol String: " + role);
        
        RegisterRequest request = new RegisterRequest(name, lastname, email, password, phone, role);
        
        // Verificar que el rol se haya convertido correctamente
        Log.d(TAG, "Rol convertido a Integer: " + request.getRole());
        
        // El backend retorna directamente LoginResponse (no ApiResponse wrapper)
        Call<LoginResponse> call = apiService.register(request);
        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse loginResponse = response.body();
                    
                    // Declarar jwtToken fuera del if para que esté disponible después
                    String jwtToken = null;
                    
                    // Guardar token JWT
                    if (loginResponse.getToken() != null) {
                        jwtToken = loginResponse.getToken();
                        if (com.example.proyectointegrador1.utils.JwtUtils.isTokenValid(jwtToken)) {
                            sessionManager.saveAuthToken(jwtToken);
                            Log.d(TAG, "JWT token guardado después del registro");
                        } else {
                            Log.w(TAG, "JWT token recibido pero no es válido");
                            callback.onError("Token de autenticación inválido");
                            return;
                        }
                    }
                    
                    // Convertir LoginResponse a Usuario
                    Usuario usuario = loginResponse.toUsuario();
                    usuario.setLastname(lastname); // Establecer lastname del registro
                    
                    // Asegurar que el rol se normalice correctamente
                    String roleFromResponse = loginResponse.getRole();
                    Log.d(TAG, "=== REGISTRO EXITOSO ===");
                    Log.d(TAG, "Rol desde LoginResponse: " + roleFromResponse);
                    if (roleFromResponse != null) {
                        roleFromResponse = roleFromResponse.toUpperCase();
                        if (roleFromResponse.equals("PROVIDER") || roleFromResponse.equals("1")) {
                            usuario.setRole(Usuario.ROL_PROVIDER);
                            Log.d(TAG, "✓ Registro: Rol normalizado a PROVIDER");
                        } else if (roleFromResponse.equals("RENTER") || roleFromResponse.equals("2")) {
                            usuario.setRole(Usuario.ROL_RENTER);
                            Log.d(TAG, "✓ Registro: Rol normalizado a RENTER");
                        } else if (roleFromResponse.equals("ADMIN") || roleFromResponse.equals("0")) {
                            usuario.setRole(Usuario.ROL_ADMIN);
                            Log.d(TAG, "✓ Registro: Rol normalizado a ADMIN");
                        }
                    }
                    
                    Log.d(TAG, "Rol final del usuario registrado: " + usuario.getRol());
                    
                    // Verificar el token JWT después del registro
                    if (jwtToken != null) {
                        com.example.proyectointegrador1.utils.JwtUtils.TokenInfo tokenInfo = 
                            com.example.proyectointegrador1.utils.JwtUtils.getTokenInfo(jwtToken);
                        if (tokenInfo != null) {
                            Log.d(TAG, "=== TOKEN DESPUÉS DEL REGISTRO ===");
                            Log.d(TAG, "Token UserId: " + tokenInfo.userId);
                            Log.d(TAG, "Token Email: " + tokenInfo.email);
                            Log.d(TAG, "Token Role: " + tokenInfo.role);
                            Log.d(TAG, "Token Valid: " + tokenInfo.isValid);
                            if (tokenInfo.fullPayload != null) {
                                Log.d(TAG, "Token Payload completo: " + tokenInfo.fullPayload.toString());
                            }
                            
                            // Verificar que el rol del token coincida con el rol del usuario
                            String tokenRole = tokenInfo.role;
                            if (tokenRole != null) {
                                tokenRole = tokenRole.toUpperCase();
                                String expectedRole = usuario.getRol() != null ? usuario.getRol().toUpperCase() : null;
                                
                                if ((expectedRole != null && expectedRole.equals("PROVIDER")) && 
                                    !tokenRole.equals("PROVIDER") && !tokenRole.equals("1")) {
                                    Log.w(TAG, "⚠⚠⚠ PROBLEMA: Usuario es PROVIDER pero el token tiene rol: " + tokenInfo.role);
                                    Log.w(TAG, "⚠ Esto causará problemas al intentar publicar máquinas.");
                                } else {
                                    Log.d(TAG, "✓ El rol del token coincide con el rol del usuario");
                                }
                            }
                        } else {
                            Log.w(TAG, "⚠ No se pudo decodificar el token después del registro");
                        }
                    }
                    
                    // Si es proveedor, desactivar modo cliente por defecto
                    if (Usuario.ROL_PROVIDER.equals(usuario.getRol()) || Usuario.ROL_PRESTADOR.equals(usuario.getRol())) {
                        sessionManager.setVerComoCliente(false);
                        Log.d(TAG, "Usuario es PROVEEDOR - modo cliente desactivado por defecto");
                    }
                    
                    // Guardar usuario en sesión local
                    sessionManager.createLoginSession(usuario);
                    callback.onSuccess(usuario);
                } else {
                    String errorMsg = "Error " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                            Log.e(TAG, "Error en registro - Código: " + response.code() + ", Body: " + errorBody);
                            
                            // Intentar parsear el mensaje de error del backend
                            if (errorBody.contains("Email already registered") || errorBody.contains("already exists")) {
                                errorMsg = "Este email ya está registrado. Inicia sesión o usa otro email.";
                            } else if (errorBody.contains("role") || errorBody.contains("Role")) {
                                errorMsg = "Error en el rol. Asegúrate de usar un rol válido (RENTER, PROVIDER, ADMIN).";
                            } else if (errorBody.contains("Invalid") || errorBody.contains("invalid")) {
                                errorMsg = "Datos inválidos: " + errorBody;
                            } else if (errorBody.contains("message") || errorBody.contains("\"message\"")) {
                                // Intentar extraer mensaje de JSON
                                try {
                                    if (errorBody.contains("{")) {
                                        errorMsg = "Error del servidor: " + errorBody;
                                    } else {
                                        errorMsg = errorBody;
                                    }
                                } catch (Exception e2) {
                                    errorMsg = "Error al registrarse: " + errorBody;
                                }
                            } else {
                                errorMsg = "Error al registrarse (" + response.code() + "): " + errorBody;
                            }
                        } else {
                            // Sin errorBody, usar código HTTP
                            switch (response.code()) {
                                case 400:
                                    errorMsg = "Datos inválidos. Verifica que todos los campos estén correctos.";
                                    break;
                                case 409:
                                    errorMsg = "Este email ya está registrado.";
                                    break;
                                case 500:
                                    errorMsg = "Error en el servidor. Intenta más tarde.";
                                    break;
                                default:
                                    errorMsg = "Error al registrarse. Código: " + response.code();
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error leyendo respuesta", e);
                        if (response.code() == 400) {
                            errorMsg = "Datos inválidos. Verifica que todos los campos estén correctos.";
                        } else if (response.code() == 409) {
                            errorMsg = "Este email ya está registrado.";
                        } else {
                            errorMsg = "Error al registrarse. Código: " + response.code();
                        }
                    }
                    callback.onError(errorMsg);
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Log.e(TAG, "Fallo en la conexión de registro: " + t.getMessage(), t);
                String errorMsg = "Error de conexión. ";
                if (t.getMessage() != null && t.getMessage().contains("Unable to resolve host")) {
                    errorMsg += "No se puede conectar al servidor. Verifica tu conexión a internet.";
                } else {
                    errorMsg += t.getMessage();
                }
                callback.onError(errorMsg);
            }
        });
    }

    /**
     * Iniciar sesión en la API
     * El backend retorna directamente LoginResponseDto (no ApiResponse wrapper)
     */
    public void login(String email, String password, AuthCallback callback) {
        LoginRequest request = new LoginRequest(email, password);
        
        // El backend retorna directamente LoginResponse (no ApiResponse wrapper)
        Call<LoginResponse> call = apiService.login(request);
        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse loginResponse = response.body();
                    
                    // Declarar jwtToken fuera del if para que esté disponible después
                    String jwtToken = null;
                    
                    // Guardar token JWT
                    if (loginResponse.getToken() != null) {
                        jwtToken = loginResponse.getToken();
                        
                        // Validar que sea un JWT válido
                        if (com.example.proyectointegrador1.utils.JwtUtils.isTokenValid(jwtToken)) {
                            sessionManager.saveAuthToken(jwtToken);
                            
                            Log.d(TAG, "JWT token guardado y validado. Token info: " + 
                                    com.example.proyectointegrador1.utils.JwtUtils.getTokenInfo(jwtToken));
                        } else {
                            Log.w(TAG, "JWT token recibido pero no es válido o está expirado");
                            callback.onError("Token de autenticación inválido");
                            return;
                        }
                    }
                    
                    // Log para debug: ver qué retornó el backend
                    Log.d(TAG, "=== LOGIN EXITOSO ===");
                    Log.d(TAG, "User ID: " + loginResponse.getUserId());
                    Log.d(TAG, "Email: " + loginResponse.getEmail());
                    Log.d(TAG, "Rol desde backend (LoginResponse.role string): " + loginResponse.getRole());
                    Log.d(TAG, "Rol desde backend (LoginResponse.roleInt): " + loginResponse.getRoleInt());
                    
                    // Verificar el rol en el token JWT también (solo si tenemos token)
                    if (jwtToken != null) {
                        JwtUtils.TokenInfo tokenInfo = JwtUtils.getTokenInfo(jwtToken);
                        if (tokenInfo != null) {
                            Log.d(TAG, "Token JWT - UserId: " + tokenInfo.userId);
                            Log.d(TAG, "Token JWT - Role: " + tokenInfo.role);
                            Log.d(TAG, "Token JWT - Valid: " + tokenInfo.isValid);
                            if (tokenInfo.fullPayload != null) {
                                Log.d(TAG, "Token JWT - Payload completo: " + tokenInfo.fullPayload.toString());
                            }
                            
                            // COMPARAR: El rol en el token debería coincidir con el rol en LoginResponse
                            if (tokenInfo.role != null && loginResponse.getRole() != null) {
                                String tokenRole = tokenInfo.role.toUpperCase();
                                String responseRole = loginResponse.getRole().toUpperCase();
                                if (!tokenRole.equals(responseRole) && 
                                    !(tokenRole.equals("1") && responseRole.equals("PROVIDER")) &&
                                    !(tokenRole.equals("2") && responseRole.equals("RENTER"))) {
                                    Log.w(TAG, "⚠ ADVERTENCIA: El rol en el token (" + tokenInfo.role + 
                                            ") no coincide con el rol en LoginResponse (" + loginResponse.getRole() + ")");
                                }
                            }
                        }
                    } else {
                        Log.w(TAG, "No hay token JWT para verificar");
                    }
                    
                    // Convertir LoginResponse a Usuario usando el método toUsuario()
                    Usuario usuario = loginResponse.toUsuario();
                    
                    // Log después de convertir
                    Log.d(TAG, "Rol en objeto Usuario después de toUsuario(): " + usuario.getRol());
                    
                    // Normalizar el rol por si viene en diferentes formatos
                    String roleFromResponse = loginResponse.getRole();
                    Log.d(TAG, "Rol raw desde LoginResponse.getRole(): '" + roleFromResponse + "'");
                    
                    if (roleFromResponse != null) {
                        roleFromResponse = roleFromResponse.toUpperCase();
                        if (roleFromResponse.equals("PROVIDER") || roleFromResponse.equals("1")) {
                            usuario.setRole(Usuario.ROL_PROVIDER);
                            Log.d(TAG, "✓✓✓ Rol normalizado a PROVIDER");
                        } else if (roleFromResponse.equals("RENTER") || roleFromResponse.equals("2")) {
                            usuario.setRole(Usuario.ROL_RENTER);
                            Log.d(TAG, "✓✓✓ Rol normalizado a RENTER");
                            Log.w(TAG, "⚠⚠⚠ Si esperabas PROVIDER, el backend está retornando RENTER. Verifica que el cambio de rol se haya guardado correctamente.");
                        } else if (roleFromResponse.equals("ADMIN") || roleFromResponse.equals("0")) {
                            usuario.setRole(Usuario.ROL_ADMIN);
                            Log.d(TAG, "✓✓✓ Rol normalizado a ADMIN");
                        } else {
                            Log.w(TAG, "⚠ Rol desconocido: '" + roleFromResponse + "'");
                        }
                    } else {
                        Log.w(TAG, "⚠⚠⚠ El rol desde LoginResponse es NULL. Esto es un problema.");
                    }
                    
                    Log.d(TAG, "Rol final guardado: " + usuario.getRol());
                    
                    // Guardar usuario en sesión
                    sessionManager.createLoginSession(usuario);
                    
                    // Verificar que se guardó correctamente
                    Log.d(TAG, "Rol guardado en SessionManager: " + sessionManager.getUserRole());
                    Log.d(TAG, "isPrestador(): " + sessionManager.isPrestador());
                    
                    callback.onSuccess(usuario);
                } else {
                    String errorMsg = "Error " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                            Log.e(TAG, "Error en login - Código: " + response.code() + ", Body: " + errorBody);
                            
                            // Intentar parsear el mensaje de error del backend
                            if (errorBody.contains("Invalid credentials")) {
                                errorMsg = "Credenciales inválidas. Verifica tu email y contraseña.";
                            } else if (errorBody.contains("message")) {
                                // Intentar extraer el mensaje del JSON
                                errorMsg = "Error: " + errorBody;
                            } else {
                                errorMsg = "Error al iniciar sesión: " + errorBody;
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error leyendo respuesta", e);
                        if (response.code() == 401) {
                            errorMsg = "Credenciales inválidas. Verifica tu email y contraseña.";
                        } else if (response.code() == 404) {
                            errorMsg = "Usuario no encontrado.";
                        } else {
                            errorMsg = "Error al iniciar sesión. Código: " + response.code();
                        }
                    }
                    callback.onError(errorMsg);
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Log.e(TAG, "Fallo en la conexión de login: " + t.getMessage(), t);
                String errorMsg = "Error de conexión. ";
                if (t.getMessage() != null && t.getMessage().contains("Unable to resolve host")) {
                    errorMsg += "No se puede conectar al servidor. Verifica tu conexión a internet.";
                } else if (t.getMessage() != null && t.getMessage().contains("timeout")) {
                    errorMsg += "Tiempo de espera agotado. El servidor tarda mucho en responder.";
                } else {
                    errorMsg += t.getMessage();
                }
                callback.onError(errorMsg);
            }
        });
    }

    /**
     * Cerrar sesión (limpia tokens localmente)
     */
    public void logout() {
        sessionManager.clearTokens();
        sessionManager.logout();
    }

    /**
     * Verificar si hay usuario logueado
     */
    public boolean isLoggedIn() {
        return sessionManager.isLoggedIn();
    }

    /**
     * Obtener usuario actual
     */
    public Usuario getCurrentUser() {
        return sessionManager.getCurrentUser();
    }
    
    /**
     * Actualizar el rol del usuario (cambiar de RENTER a PROVIDER)
     * Usa el nuevo endpoint PUT /api/users/{id}/role
     */
    public void updateUserRole(String userId, String newRole, AuthCallback callback) {
        Log.d(TAG, "=== ACTUALIZANDO ROL DEL USUARIO ===");
        Log.d(TAG, "User ID: " + userId);
        Log.d(TAG, "Nuevo rol (string): " + newRole);
        
        // Validar que el nuevo rol sea PROVIDER (solo se puede cambiar de RENTER a PROVIDER)
        if (!Usuario.ROL_PROVIDER.equals(newRole) && !Usuario.ROL_PRESTADOR.equals(newRole)) {
            Log.e(TAG, "❌ Solo se puede cambiar el rol a PROVIDER. Rol solicitado: " + newRole);
            callback.onError("Solo se puede cambiar el rol a PROVIDER");
            return;
        }
        
        // Crear UpdateRoleDto con rol PROVIDER (1)
        UpdateRoleDto updateRoleDto = new UpdateRoleDto();
        updateRoleDto.setRole("PROVIDER"); // Esto convierte a Integer (1)
        
        // Log del DTO que se está enviando
        Log.d(TAG, "UpdateRoleDto.role (Integer): " + updateRoleDto.getRole());
        
        // Log del JSON completo que se va a enviar
        try {
            com.google.gson.Gson gson = new com.google.gson.GsonBuilder()
                    .setPrettyPrinting()
                    .create();
            String json = gson.toJson(updateRoleDto);
            Log.d(TAG, "JSON completo que se enviará al backend (PUT /api/users/{id}/role):\n" + json);
        } catch (Exception e) {
            Log.w(TAG, "No se pudo serializar UpdateRoleDto a JSON: " + e.getMessage());
        }
        
        Call<UserRoleResponseDto> call = apiService.updateUserRole(userId, updateRoleDto);
        call.enqueue(new Callback<UserRoleResponseDto>() {
            @Override
            public void onResponse(Call<UserRoleResponseDto> call, Response<UserRoleResponseDto> response) {
                Log.d(TAG, "Respuesta del servidor - Código: " + response.code());
                
                // Log de la respuesta completa si hay error
                if (!response.isSuccessful()) {
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                            Log.e(TAG, "❌ Error en PUT /api/users/{id}/role - Body: " + errorBody);
                            
                            // Extraer mensaje de error más legible
                            if (errorBody.contains("Cannot change role from PROVIDER to RENTER")) {
                                callback.onError("No se puede cambiar de Proveedor a Cliente");
                                return;
                            } else if (errorBody.contains("Cannot change role to ADMIN")) {
                                callback.onError("No se puede cambiar el rol a Administrador");
                                return;
                            } else if (errorBody.contains("already a PROVIDER")) {
                                callback.onError("Ya eres un Proveedor");
                                return;
                            } else if (errorBody.contains("already a RENTER")) {
                                callback.onError("Ya eres un Cliente");
                                return;
                            } else if (errorBody.contains("Invalid role change")) {
                                callback.onError("Cambio de rol inválido. Solo puedes cambiar de Cliente a Proveedor.");
                                return;
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error leyendo errorBody", e);
                    }
                }
                
                if (response.isSuccessful() && response.body() != null) {
                    UserRoleResponseDto userRoleResponse = response.body();
                    
                    Log.d(TAG, "=== RESPUESTA DEL BACKEND (PUT /api/users/{id}/role) ===");
                    Log.d(TAG, "User ID: " + userRoleResponse.getId());
                    Log.d(TAG, "Nombre: " + userRoleResponse.getName());
                    Log.d(TAG, "Email: " + userRoleResponse.getEmail());
                    Log.d(TAG, "Rol desde backend (Role int): " + userRoleResponse.getRoleInt());
                    Log.d(TAG, "Rol desde backend (Role string): " + userRoleResponse.getRole());
                    
                    // Convertir UserRoleResponseDto a Usuario
                    Usuario usuario = new Usuario();
                    usuario.setId(userRoleResponse.getId());
                    usuario.setName(userRoleResponse.getName());
                    usuario.setLastname(userRoleResponse.getLastname());
                    usuario.setEmail(userRoleResponse.getEmail());
                    usuario.setPhone(userRoleResponse.getPhone());
                    
                    // El rol viene como int en UserRoleResponseDto
                    String roleFromDto = userRoleResponse.getRole(); // Ya viene normalizado a string
                    Log.d(TAG, "Rol recibido del backend (string): '" + roleFromDto + "'");
                    
                    if (roleFromDto != null) {
                        // Normalizar el rol
                        String normalizedRole = roleFromDto.toUpperCase();
                        if (normalizedRole.equals("PROVIDER") || normalizedRole.equals("1")) {
                            usuario.setRole(Usuario.ROL_PROVIDER);
                            Log.d(TAG, "✓✓✓ Rol actualizado a PROVIDER exitosamente");
                        } else if (normalizedRole.equals("RENTER") || normalizedRole.equals("2")) {
                            usuario.setRole(Usuario.ROL_RENTER);
                            Log.w(TAG, "⚠ El backend retornó RENTER en lugar de PROVIDER");
                        } else if (normalizedRole.equals("ADMIN") || normalizedRole.equals("0")) {
                            usuario.setRole(Usuario.ROL_ADMIN);
                            Log.d(TAG, "✓ Rol normalizado a ADMIN");
                        } else {
                            usuario.setRole(roleFromDto);
                            Log.w(TAG, "⚠ Rol desconocido, usando valor original: " + roleFromDto);
                        }
                    } else {
                        // Si no viene rol, usar el que se intentó actualizar
                        Log.w(TAG, "⚠ El backend no retornó rol, usando el solicitado: " + newRole);
                        usuario.setRole(newRole);
                    }
                    
                    usuario.setPhotoUrl(userRoleResponse.getPhotoUrl());
                    usuario.setVerificado(userRoleResponse.getVerified() != null && userRoleResponse.getVerified());
                    
                    Log.d(TAG, "Rol final asignado al usuario: " + usuario.getRol());
                    
                    // Si es proveedor, desactivar modo cliente por defecto
                    if (Usuario.ROL_PROVIDER.equals(usuario.getRol()) || Usuario.ROL_PRESTADOR.equals(usuario.getRol())) {
                        sessionManager.setVerComoCliente(false);
                        Log.d(TAG, "Usuario ahora es PROVEEDOR - modo cliente desactivado");
                    }
                    
                    // Actualizar sesión
                    sessionManager.updateUserData(usuario);
                    
                    // Verificar que se guardó
                    Log.d(TAG, "Rol guardado en SessionManager: " + sessionManager.getUserRole());
                    Log.d(TAG, "isPrestador después de actualizar: " + sessionManager.isPrestador());
                    
                    // No necesitamos verificar desde el backend porque el endpoint ya retorna el rol actualizado
                    callback.onSuccess(usuario);
                } else {
                    String errorMsg = "Error al actualizar rol";
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                            Log.e(TAG, "❌ Error actualizando rol - Código: " + response.code() + ", Body: " + errorBody);
                            errorMsg = "Error: " + errorBody;
                        } else {
                            Log.e(TAG, "❌ Error sin body - Código: " + response.code());
                            errorMsg = "Error al actualizar rol. Código: " + response.code();
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error leyendo respuesta", e);
                        errorMsg = "Error al actualizar rol. Código: " + response.code();
                    }
                    callback.onError(errorMsg);
                }
            }

            @Override
            public void onFailure(Call<UserRoleResponseDto> call, Throwable t) {
                Log.e(TAG, "Fallo en la conexión al actualizar rol: " + t.getMessage(), t);
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }
    
    /**
     * Verifica directamente desde el backend que el rol se guardó correctamente
     */
    private void verificarRolDesdeBackend(String userId, String expectedRole, Usuario usuarioActualizado, AuthCallback callback) {
        Log.d(TAG, "=== VERIFICANDO ROL DESDE BACKEND ===");
        Log.d(TAG, "Consultando GET /api/users/" + userId + " para verificar el rol");
        
        Call<UserDto> call = apiService.getUsuarioById(userId);
        call.enqueue(new Callback<UserDto>() {
            @Override
            public void onResponse(Call<UserDto> call, Response<UserDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserDto userDto = response.body();
                    String rolRealEnBackend = userDto.getRole();
                    
                    Log.d(TAG, "=== VERIFICACIÓN DESDE BACKEND ===");
                    Log.d(TAG, "Rol esperado: " + expectedRole);
                    Log.d(TAG, "Rol real en backend (GET): '" + rolRealEnBackend + "'");
                    
                    if (rolRealEnBackend != null) {
                        String normalizedBackendRole = rolRealEnBackend.toUpperCase();
                        String expectedNormalized = expectedRole.toUpperCase();
                        
                        boolean coincide = normalizedBackendRole.equals(expectedNormalized) ||
                                         (normalizedBackendRole.equals("1") && expectedNormalized.equals("PROVIDER")) ||
                                         (normalizedBackendRole.equals("2") && expectedNormalized.equals("RENTER")) ||
                                         (normalizedBackendRole.equals("0") && expectedNormalized.equals("ADMIN"));
                        
                        if (!coincide) {
                            Log.e(TAG, "❌❌❌ ERROR CRÍTICO: El rol NO se guardó correctamente en el backend");
                            Log.e(TAG, "   Rol esperado: " + expectedRole);
                            Log.e(TAG, "   Rol en backend: " + rolRealEnBackend);
                            Log.e(TAG, "   Esto significa que el endpoint PUT /api/users/{id} NO está funcionando correctamente");
                            
                            // Actualizar el usuario con el rol real del backend
                            if (normalizedBackendRole.equals("1") || normalizedBackendRole.equals("PROVIDER")) {
                                usuarioActualizado.setRole(Usuario.ROL_PROVIDER);
                            } else if (normalizedBackendRole.equals("2") || normalizedBackendRole.equals("RENTER")) {
                                usuarioActualizado.setRole(Usuario.ROL_RENTER);
                            }
                            
                            sessionManager.updateUserData(usuarioActualizado);
                            
                            callback.onError("El backend no guardó el cambio de rol. Rol actual en backend: " + rolRealEnBackend);
                            return;
                        } else {
                            Log.d(TAG, "✓✓✓ El rol se guardó correctamente en el backend");
                        }
                    } else {
                        Log.w(TAG, "⚠ El backend no retornó rol en GET /api/users/{id}");
                    }
                } else {
                    Log.w(TAG, "⚠ No se pudo verificar el rol desde el backend. Código: " + response.code());
                }
                
                // Continuar con el callback de éxito
                if (!sessionManager.isPrestador() && Usuario.ROL_PROVIDER.equals(expectedRole)) {
                    Log.e(TAG, "❌ ERROR: El rol no se guardó correctamente en SessionManager");
                    Log.e(TAG, "   Rol en usuario: " + usuarioActualizado.getRol());
                    Log.e(TAG, "   Rol en SessionManager: " + sessionManager.getUserRole());
                }
                
                callback.onSuccess(usuarioActualizado);
            }

            @Override
            public void onFailure(Call<UserDto> call, Throwable t) {
                Log.w(TAG, "⚠ No se pudo verificar el rol desde el backend: " + t.getMessage());
                // Continuar de todos modos con el callback
                callback.onSuccess(usuarioActualizado);
            }
        });
    }
}

