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
        if (Usuario.ROL_PRESTADOR.equals(usuario.getRol())) {
            editor.putBoolean(KEY_VER_COMO_CLIENTE, usuario.isVerComoCliente());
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
        return Usuario.ROL_CLIENTE.equals(getUserRole());
    }

    // Verificar si es prestador
    public boolean isPrestador() {
        return Usuario.ROL_PRESTADOR.equals(getUserRole());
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
}



