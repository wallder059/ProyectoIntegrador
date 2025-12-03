package com.example.proyectointegrador1.services;

import android.content.Context;
import android.util.Log;

import com.example.proyectointegrador1.database.DatabaseHelper;
import com.example.proyectointegrador1.models.Usuario;
import com.example.proyectointegrador1.utils.SessionManager;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class AuthService {
    private static final String TAG = "AuthService";
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private Context context;

    public AuthService(Context context) {
        this.context = context;
        dbHelper = new DatabaseHelper(context);
        sessionManager = new SessionManager(context);
    }

    // Interfaz para callbacks
    public interface AuthCallback {
        void onSuccess(Usuario usuario);
        void onError(String error);
    }

    // Hash simple de contraseña (en producción usar bcrypt o similar)
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            return password; // Fallback si falla el hash
        }
    }

    // Registrar nuevo usuario
    public void register(String email, String password, String nombre, String telefono, 
                        String username, String rol, AuthCallback callback) {
        // Verificar si el email ya existe
        Usuario existing = dbHelper.getUsuarioByEmail(email);
        if (existing != null) {
            callback.onError("El correo ya está registrado");
            return;
        }

        // Verificar si el username ya existe
        existing = dbHelper.getUsuarioByUsername(username);
        if (existing != null) {
            callback.onError("El usuario ya está registrado");
            return;
        }

        // Crear nuevo usuario
        Usuario usuario = new Usuario(null, nombre, email, telefono, username, rol);
        String hashedPassword = hashPassword(password);

        try {
            long id = dbHelper.insertUsuario(usuario, hashedPassword);
            usuario.setId(String.valueOf(id));
            
            // Guardar sesión
            sessionManager.createLoginSession(usuario);
            callback.onSuccess(usuario);
        } catch (Exception e) {
            callback.onError("Error al registrar usuario: " + e.getMessage());
        }
    }

    // Iniciar sesión (acepta email o username)
    public void login(String emailOrUsername, String password, AuthCallback callback) {
        try {
            String hashedPassword = hashPassword(password);
            Usuario usuario = dbHelper.login(emailOrUsername, hashedPassword);
            
            if (usuario != null) {
                sessionManager.createLoginSession(usuario);
                callback.onSuccess(usuario);
            } else {
                callback.onError("Usuario o contraseña incorrectos");
            }
        } catch (Exception e) {
            callback.onError("Error al iniciar sesión: " + e.getMessage());
        }
    }

    // Cerrar sesión
    public void logout() {
        sessionManager.logout();
    }

    // Verificar si hay usuario logueado
    public boolean isLoggedIn() {
        return sessionManager.isLoggedIn();
    }

    // Obtener usuario actual
    public Usuario getCurrentUser() {
        return sessionManager.getCurrentUser();
    }

    // Actualizar estado de verificación del usuario
    public void updateVerificacion(String usuarioId, boolean verificado, AuthCallback callback) {
        try {
            long id = Long.parseLong(usuarioId);
            dbHelper.updateVerificacionUsuario(id, verificado);
            
            // Actualizar en sesión
            Usuario usuario = dbHelper.getUsuarioById(id);
            if (usuario != null) {
                sessionManager.updateUserData(usuario);
                callback.onSuccess(usuario);
            } else {
                callback.onError("Usuario no encontrado");
            }
        } catch (Exception e) {
            callback.onError("Error al actualizar verificación: " + e.getMessage());
        }
    }

    // Actualizar estado de verComoCliente del usuario
    public void updateVerComoCliente(String usuarioId, boolean verComoCliente, AuthCallback callback) {
        try {
            long id = Long.parseLong(usuarioId);
            dbHelper.updateVerComoClienteUsuario(id, verComoCliente);
            
            // Actualizar en sesión
            Usuario usuario = dbHelper.getUsuarioById(id);
            if (usuario != null) {
                sessionManager.updateUserData(usuario);
                sessionManager.setVerComoCliente(verComoCliente);
                callback.onSuccess(usuario);
            } else {
                callback.onError("Usuario no encontrado");
            }
        } catch (Exception e) {
            callback.onError("Error al actualizar preferencia: " + e.getMessage());
        }
    }

    // Recargar usuario actual desde la base de datos
    public void refreshCurrentUser(AuthCallback callback) {
        Usuario currentUser = sessionManager.getCurrentUser();
        if (currentUser != null && currentUser.getId() != null) {
            try {
                long id = Long.parseLong(currentUser.getId());
                Usuario usuario = dbHelper.getUsuarioById(id);
                if (usuario != null) {
                    sessionManager.updateUserData(usuario);
                    sessionManager.setVerComoCliente(usuario.isVerComoCliente());
                    callback.onSuccess(usuario);
                } else {
                    callback.onError("Usuario no encontrado");
                }
            } catch (Exception e) {
                callback.onError("Error al recargar usuario: " + e.getMessage());
            }
        } else {
            callback.onError("No hay usuario logueado");
        }
    }
}
