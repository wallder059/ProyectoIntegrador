package com.example.proyectointegrador1.services;

import android.content.Context;

import com.example.proyectointegrador1.database.DatabaseHelper;
import com.example.proyectointegrador1.models.Usuario;

import java.util.List;

public class UsuarioService {
    private DatabaseHelper dbHelper;

    public UsuarioService(Context context) {
        this.dbHelper = new DatabaseHelper(context);
    }

    public interface UsuarioCallback {
        void onSuccess(List<Usuario> usuarios);
        void onError(String error);
    }

    public interface SingleUsuarioCallback {
        void onSuccess(Usuario usuario);
        void onError(String error);
    }

    // Obtener todos los prestadores
    public void getPrestadores(UsuarioCallback callback) {
        try {
            List<Usuario> prestadores = dbHelper.getPrestadores();
            callback.onSuccess(prestadores);
        } catch (Exception e) {
            callback.onError("Error al obtener prestadores: " + e.getMessage());
        }
    }

    // Obtener prestadores no verificados
    public void getPrestadoresNoVerificados(UsuarioCallback callback) {
        try {
            List<Usuario> prestadores = dbHelper.getPrestadoresNoVerificados();
            callback.onSuccess(prestadores);
        } catch (Exception e) {
            callback.onError("Error al obtener prestadores no verificados: " + e.getMessage());
        }
    }

    // Verificar o desverificar un prestador
    public void verificarPrestador(String usuarioId, boolean verificado, SingleUsuarioCallback callback) {
        try {
            long id = Long.parseLong(usuarioId);
            dbHelper.updateVerificacionUsuario(id, verificado);
            Usuario usuario = dbHelper.getUsuarioById(id);
            if (usuario != null) {
                callback.onSuccess(usuario);
            } else {
                callback.onError("Usuario no encontrado");
            }
        } catch (Exception e) {
            callback.onError("Error al verificar prestador: " + e.getMessage());
        }
    }
}



