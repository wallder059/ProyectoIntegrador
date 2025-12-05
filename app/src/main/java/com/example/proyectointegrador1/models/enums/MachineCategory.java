package com.example.proyectointegrador1.models.enums;

/**
 * Enum que coincide con MachineCategory del backend C#
 * Valores: Servicios, Semillas, Caña
 */
public enum MachineCategory {
    Servicios,
    Semillas,
    Caña;

    /**
     * Convierte un string del backend a MachineCategory
     * Maneja: "Servicios", "Semillas", "Caña" (con o sin ñ normalizada)
     */
    public static MachineCategory fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            android.util.Log.w("MachineCategory", "Valor null o vacío para fromString");
            return null;
        }
        
        value = value.trim();
        android.util.Log.d("MachineCategory", "fromString() recibió: '" + value + "'");
        
        // Intentar con valor exacto
        try {
            MachineCategory category = MachineCategory.valueOf(value);
            android.util.Log.d("MachineCategory", "✓ Categoría encontrada por valor exacto: " + category);
            return category;
        } catch (IllegalArgumentException e) {
            // Si no coincide exactamente, intentar con case insensitive
            for (MachineCategory category : MachineCategory.values()) {
                String categoryName = category.name();
                if (categoryName.equalsIgnoreCase(value)) {
                    android.util.Log.d("MachineCategory", "✓ Categoría encontrada case insensitive: " + category);
                    return category;
                }
            }
            
            // También intentar normalizar la ñ (por si viene como "Cana" sin tilde)
            String normalizedValue = value;
            if (value.equalsIgnoreCase("Cana") || value.equalsIgnoreCase("Caña")) {
                android.util.Log.d("MachineCategory", "Intentando con Caña (normalizado desde: " + value + ")");
                try {
                    MachineCategory category = MachineCategory.valueOf("Caña");
                    android.util.Log.d("MachineCategory", "✓ Categoría encontrada (Caña normalizada): " + category);
                    return category;
                } catch (IllegalArgumentException e2) {
                    // Continuar
                }
            }
            
            android.util.Log.w("MachineCategory", "⚠ No se pudo convertir: '" + value + "' a MachineCategory");
            return null;
        }
    }

    /**
     * Convierte MachineCategory a string para el backend
     */
    public String toString() {
        return this.name();
    }
}
