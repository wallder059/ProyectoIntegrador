package com.example.proyectointegrador1.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.proyectointegrador1.models.Usuario;
import com.google.gson.Gson;

public class SessionManager {
    private static final String PREF_NAME = "MaquinariaConectadaPref";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USER_DATA = "userData";
    private static final String KEY_USER_ROLE = "userRole";
    private static final String KEY_PROFILE_IMAGE_PATH = "profileImagePath";
    private static final String KEY_VER_COMO_CLIENTE = "verComoCliente";
    private static final String KEY_AUTH_TOKEN = "authToken";
    private static final String KEY_REFRESH_TOKEN = "refreshToken";

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context context;
    private Gson gson;

    public SessionManager(Context context) {
        this.context = context;
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
        gson = new Gson();
    }

    // Guardar sesión de usuario
    public void createLoginSession(Usuario usuario) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USER_ID, usuario.getId());
        editor.putString(KEY_USER_ROLE, usuario.getRol());
        
        // Guardar objeto usuario completo como JSON
        String userJson = gson.toJson(usuario);
        editor.putString(KEY_USER_DATA, userJson);
        
        // Si es prestador, guardar también el estado de verComoCliente
        // Por defecto, los proveedores NO ven como cliente (false) para que vean interfaz de proveedor
        if (Usuario.ROL_PRESTADOR.equals(usuario.getRol()) || Usuario.ROL_PROVIDER.equals(usuario.getRol())) {
            boolean verComoCliente = usuario.isVerComoCliente();
            // Si no está explícitamente establecido, usar false (interfaz de proveedor)
            editor.putBoolean(KEY_VER_COMO_CLIENTE, verComoCliente);
        }
        
        editor.commit();
    }

    // Obtener usuario actual
    public Usuario getCurrentUser() {
        String userJson = pref.getString(KEY_USER_DATA, null);
        if (userJson != null) {
            return gson.fromJson(userJson, Usuario.class);
        }
        return null;
    }

    // Verificar si está logueado
    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    // Obtener ID de usuario
    public String getUserId() {
        return pref.getString(KEY_USER_ID, null);
    }

    // Obtener rol de usuario
    public String getUserRole() {
        return pref.getString(KEY_USER_ROLE, null);
    }

    // Verificar si es cliente
    public boolean isCliente() {
        // Verificar primero desde el usuario actual (más confiable si se actualizó recientemente)
        Usuario usuario = getCurrentUser();
        if (usuario != null && usuario.getRol() != null) {
            String rol = usuario.getRol();
            if (Usuario.ROL_CLIENTE.equals(rol) || Usuario.ROL_RENTER.equals(rol)) {
                return true;
            }
        }
        
        // Si no está en el usuario, verificar desde SharedPreferences
        String userRole = getUserRole();
        return Usuario.ROL_CLIENTE.equals(userRole) || Usuario.ROL_RENTER.equals(userRole);
    }

    // Verificar si es prestador
    public boolean isPrestador() {
        // Verificar primero desde el usuario actual (más confiable si se actualizó recientemente)
        Usuario usuario = getCurrentUser();
        if (usuario != null && usuario.getRol() != null) {
            String rol = usuario.getRol();
            if (Usuario.ROL_PRESTADOR.equals(rol) || Usuario.ROL_PROVIDER.equals(rol)) {
                return true;
            }
        }
        
        // Si no está en el usuario, verificar desde SharedPreferences
        String userRole = getUserRole();
        return Usuario.ROL_PRESTADOR.equals(userRole) || Usuario.ROL_PROVIDER.equals(userRole);
    }

    // Cerrar sesión
    public void logout() {
        editor.clear();
        editor.commit();
    }

    // Actualizar datos de usuario
    public void updateUserData(Usuario usuario) {
        String userJson = gson.toJson(usuario);
        editor.putString(KEY_USER_DATA, userJson);
        editor.putString(KEY_USER_ROLE, usuario.getRol());
        editor.commit();
    }

    // Guardar ruta de foto de perfil
    public void saveProfileImagePath(String imagePath) {
        editor.putString(KEY_PROFILE_IMAGE_PATH, imagePath);
        editor.commit();
    }

    // Obtener ruta de foto de perfil
    public String getProfileImagePath() {
        return pref.getString(KEY_PROFILE_IMAGE_PATH, null);
    }

    // Guardar estado de ver como cliente (para prestadores)
    public void setVerComoCliente(boolean verComoCliente) {
        editor.putBoolean(KEY_VER_COMO_CLIENTE, verComoCliente);
        editor.commit();
    }

    // Obtener estado de ver como cliente
    public boolean isVerComoCliente() {
        return pref.getBoolean(KEY_VER_COMO_CLIENTE, false);
    }

    // Verificar si puede ver interfaz de cliente (cliente real o prestador con switch activado)
    public boolean puedeVerComoCliente() {
        return isCliente() || (isPrestador() && isVerComoCliente());
    }

    // ============ Métodos para manejo de tokens de autenticación ============
    
    /**
     * Guardar token de autenticación (JWT, Bearer token, etc.)
     */
    public void saveAuthToken(String token) {
        editor.putString(KEY_AUTH_TOKEN, token);
        editor.commit();
    }

    /**
     * Obtener token de autenticación
     */
    public String getAuthToken() {
        return pref.getString(KEY_AUTH_TOKEN, null);
    }

    /**
     * Guardar refresh token (si la API lo requiere)
     */
    public void saveRefreshToken(String refreshToken) {
        editor.putString(KEY_REFRESH_TOKEN, refreshToken);
        editor.commit();
    }

    /**
     * Obtener refresh token
     */
    public String getRefreshToken() {
        return pref.getString(KEY_REFRESH_TOKEN, null);
    }

    /**
     * Obtener token formateado para headers (ej: "Bearer {token}")
     * Formato estándar para JWT: "Bearer {token}"
     */
    public String getAuthTokenHeader() {
        String token = getAuthToken();
        if (token != null && !token.isEmpty()) {
            // Si el token ya incluye "Bearer", retornarlo tal cual
            // Si no, agregarlo (formato estándar JWT)
            if (token.startsWith("Bearer ")) {
                return token;
            } else {
                return "Bearer " + token;
            }
        }
        return null;
    }

    /**
     * Verificar si el token JWT actual es válido (no expirado)
     */
    public boolean isTokenValid() {
        String token = getAuthToken();
        if (token == null || token.isEmpty()) {
            return false;
        }
        return com.example.proyectointegrador1.utils.JwtUtils.isTokenValid(token);
    }

    /**
     * Obtener información del token JWT (ID de usuario, rol, etc.)
     */
    public com.example.proyectointegrador1.utils.JwtUtils.TokenInfo getTokenInfo() {
        String token = getAuthToken();
        if (token == null || token.isEmpty()) {
            return null;
        }
        return com.example.proyectointegrador1.utils.JwtUtils.getTokenInfo(token);
    }

    /**
     * Limpiar tokens (útil al cerrar sesión)
     */
    public void clearTokens() {
        editor.remove(KEY_AUTH_TOKEN);
        editor.remove(KEY_REFRESH_TOKEN);
        editor.commit();
    }
}



