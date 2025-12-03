package com.example.proyectointegrador1.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.proyectointegrador1.models.ItemCarrito;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class CarritoManager {
    private static final String PREF_NAME = "CarritoPref";
    private static final String KEY_CARRITO_ITEMS = "carritoItems";

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Gson gson;
    private List<ItemCarrito> items;

    public CarritoManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
        gson = new Gson();
        items = loadItems();
    }

    // Cargar items del carrito desde SharedPreferences
    private List<ItemCarrito> loadItems() {
        String json = pref.getString(KEY_CARRITO_ITEMS, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<List<ItemCarrito>>() {}.getType();
        return gson.fromJson(json, type);
    }

    // Guardar items del carrito
    private void saveItems() {
        String json = gson.toJson(items);
        editor.putString(KEY_CARRITO_ITEMS, json);
        editor.commit();
    }

    // Agregar item al carrito
    public void addItem(ItemCarrito item) {
        // Verificar si ya existe el item (misma maquinaria, mismas fechas)
        for (ItemCarrito existingItem : items) {
            if (existingItem.getMaquinariaId().equals(item.getMaquinariaId()) &&
                existingItem.getFechaInicio().equals(item.getFechaInicio()) &&
                existingItem.getFechaFin().equals(item.getFechaFin())) {
                // Ya existe, no agregar duplicado
                return;
            }
        }
        items.add(item);
        saveItems();
    }

    // Eliminar item del carrito
    public void removeItem(int position) {
        if (position >= 0 && position < items.size()) {
            items.remove(position);
            saveItems();
        }
    }

    // Eliminar item por maquinariaId
    public void removeItemByMaquinariaId(String maquinariaId) {
        items.removeIf(item -> item.getMaquinariaId().equals(maquinariaId));
        saveItems();
    }

    // Obtener todos los items
    public List<ItemCarrito> getItems() {
        return new ArrayList<>(items);
    }

    // Obtener cantidad de items
    public int getItemCount() {
        return items.size();
    }

    // Calcular precio total
    public double getTotalPrice() {
        double total = 0;
        for (ItemCarrito item : items) {
            total += item.getPrecioTotal();
        }
        return total;
    }

    // Limpiar carrito
    public void clear() {
        items.clear();
        saveItems();
    }

    // Verificar si el carrito está vacío
    public boolean isEmpty() {
        return items.isEmpty();
    }
}



