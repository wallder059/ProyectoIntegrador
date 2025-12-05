package com.example.proyectointegrador1.api.adapters;

import com.example.proyectointegrador1.models.enums.MachineCategory;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;

/**
 * Adaptador personalizado para deserializar MachineCategory desde JSON
 * Maneja correctamente los valores: "Servicios", "Semillas", "Caña"
 */
public class MachineCategoryTypeAdapter extends TypeAdapter<MachineCategory> {

    @Override
    public void write(JsonWriter out, MachineCategory value) throws IOException {
        if (value == null) {
            out.nullValue();
            return;
        }
        // El backend espera el enum como número (0, 1, 2)
        // Servicios=0, Semillas=1, Caña=2
        int ordinal = value.ordinal();
        android.util.Log.d("MachineCategoryAdapter", "Serializando categoría: " + value.name() + " -> número: " + ordinal);
        out.value(ordinal);
    }

    @Override
    public MachineCategory read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }
        
        // El backend puede enviar category como número (0, 1, 2) o como string
        JsonToken token = in.peek();
        
        if (token == JsonToken.NUMBER) {
            // Si viene como número, mapearlo según el ordinal del enum
            int value = in.nextInt();
            android.util.Log.d("MachineCategoryAdapter", "Deserializando categoría desde número: " + value);
            
            // Mapeo según el orden del enum: Servicios=0, Semillas=1, Caña=2
            MachineCategory[] values = MachineCategory.values();
            if (value >= 0 && value < values.length) {
                MachineCategory category = values[value];
                android.util.Log.d("MachineCategoryAdapter", "✓ Categoría encontrada desde número " + value + ": " + category);
                return category;
            } else {
                android.util.Log.w("MachineCategoryAdapter", "⚠ Número de categoría inválido: " + value + ", valores válidos: 0-2");
                return null;
            }
        } else if (token == JsonToken.STRING) {
            // Si viene como string, intentar parsearlo
            String value = in.nextString();
            if (value == null || value.isEmpty()) {
                return null;
            }
            
            // Normalizar el string (trim y case insensitive)
            value = value.trim();
            
            android.util.Log.d("MachineCategoryAdapter", "Deserializando categoría desde string: '" + value + "'");
            
            // Intentar encontrar el enum por nombre exacto
            try {
                MachineCategory category = MachineCategory.valueOf(value);
                android.util.Log.d("MachineCategoryAdapter", "✓ Categoría encontrada por nombre exacto: " + category);
                return category;
            } catch (IllegalArgumentException e) {
                // Si no coincide exactamente, buscar case insensitive
                for (MachineCategory category : MachineCategory.values()) {
                    if (category.name().equalsIgnoreCase(value)) {
                        android.util.Log.d("MachineCategoryAdapter", "✓ Categoría encontrada case insensitive: " + category);
                        return category;
                    }
                }
                
                // También intentar con el método fromString del enum
                MachineCategory category = MachineCategory.fromString(value);
                if (category != null) {
                    android.util.Log.d("MachineCategoryAdapter", "✓ Categoría encontrada con fromString: " + category);
                    return category;
                }
                
                android.util.Log.w("MachineCategoryAdapter", "⚠ No se pudo deserializar categoría desde string: '" + value + "'");
                return null;
            }
        } else {
            // Tipo inesperado
            android.util.Log.w("MachineCategoryAdapter", "⚠ Tipo de token inesperado para categoría: " + token);
            in.skipValue();
            return null;
        }
    }
}

