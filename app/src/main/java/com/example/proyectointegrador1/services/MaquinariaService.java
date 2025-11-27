package com.example.proyectointegrador1.services;

import android.content.Context;

import com.example.proyectointegrador1.database.DatabaseHelper;
import com.example.proyectointegrador1.models.Maquinaria;

import java.util.List;

public class MaquinariaService {
    private static final String TAG = "MaquinariaService";
    private DatabaseHelper dbHelper;
    private Context context;

    public MaquinariaService(Context context) {
        this.context = context;
        this.dbHelper = new DatabaseHelper(context);
    }

    // Interfaz para callbacks
    public interface MaquinariaCallback {
        void onSuccess(List<Maquinaria> maquinarias);
        void onError(String error);
    }

    public interface SingleMaquinariaCallback {
        void onSuccess(Maquinaria maquinaria);
        void onError(String error);
    }

    // Obtener todas las maquinarias
    public void getAllMaquinarias(MaquinariaCallback callback) {
        try {
            List<Maquinaria> maquinarias = dbHelper.getAllMaquinarias();
            callback.onSuccess(maquinarias);
        } catch (Exception e) {
            callback.onError("Error al obtener maquinarias: " + e.getMessage());
        }
    }

    // Obtener maquinarias por categoría
    public void getMaquinariasByCategoria(String categoria, MaquinariaCallback callback) {
        try {
            List<Maquinaria> maquinarias = dbHelper.getMaquinariasByCategoria(categoria);
            callback.onSuccess(maquinarias);
        } catch (Exception e) {
            callback.onError("Error al obtener maquinarias: " + e.getMessage());
        }
    }

    // Obtener maquinaria por ID
    public void getMaquinariaById(String id, SingleMaquinariaCallback callback) {
        try {
            long maquinariaId = Long.parseLong(id);
            Maquinaria maquinaria = dbHelper.getMaquinariaById(maquinariaId);
            if (maquinaria != null) {
                callback.onSuccess(maquinaria);
            } else {
                callback.onError("Maquinaria no encontrada");
            }
        } catch (Exception e) {
            callback.onError("Error: " + e.getMessage());
        }
    }

    // Buscar maquinarias por nombre
    public void searchMaquinarias(String searchText, MaquinariaCallback callback) {
        try {
            List<Maquinaria> maquinarias = dbHelper.searchMaquinarias(searchText);
            callback.onSuccess(maquinarias);
        } catch (Exception e) {
            callback.onError("Error al buscar maquinarias: " + e.getMessage());
        }
    }

    // Publicar nueva maquinaria (para prestadores)
    public void publicarMaquinaria(Maquinaria maquinaria, SingleMaquinariaCallback callback) {
        try {
            long id = dbHelper.insertMaquinaria(maquinaria);
            maquinaria.setId(String.valueOf(id));
            callback.onSuccess(maquinaria);
        } catch (Exception e) {
            callback.onError("Error al publicar: " + e.getMessage());
        }
    }

    // Obtener maquinarias por prestador
    public void getMaquinariasByPrestador(String prestadorId, MaquinariaCallback callback) {
        try {
            long id = Long.parseLong(prestadorId);
            List<Maquinaria> maquinarias = dbHelper.getMaquinariasByPrestador(id);
            callback.onSuccess(maquinarias);
        } catch (Exception e) {
            callback.onError("Error al obtener maquinarias: " + e.getMessage());
        }
    }
}
