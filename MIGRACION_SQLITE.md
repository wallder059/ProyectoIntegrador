# Migración a SQLite (Sin Firebase)

## ✅ Ventajas
- No requiere configuración externa
- Funciona inmediatamente
- Datos locales en el dispositivo
- Perfecto para desarrollo y pruebas

## ⚠️ Limitaciones
- Datos solo en el dispositivo actual
- No sincroniza entre dispositivos
- No hay backend en la nube

## 🔧 Cambios Necesarios

1. **Remover Firebase** del build.gradle
2. **Agregar Room Database**
3. **Crear entidades y DAOs**
4. **Reescribir servicios**

¿Quieres que implemente la versión con SQLite ahora? Será más simple para probar.



