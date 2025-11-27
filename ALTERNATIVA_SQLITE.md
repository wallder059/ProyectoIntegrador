# Alternativa: Usar SQLite en lugar de Firebase

## 📋 Cambios Necesarios

### Ventajas de SQLite:
- ✅ No requiere configuración externa
- ✅ Funciona offline
- ✅ Más rápido para desarrollo
- ✅ No necesita internet
- ✅ Datos locales en el dispositivo

### Desventajas:
- ❌ No sincroniza entre dispositivos
- ❌ Datos solo en el dispositivo actual
- ❌ No hay backend en la nube

## 🔄 Pasos para Migrar

1. **Remover dependencias de Firebase**
2. **Agregar Room Database (SQLite moderno)**
3. **Crear entidades (DAO)**
4. **Reescribir servicios para usar Room**
5. **Implementar autenticación local simple**

¿Quieres que implemente la versión con SQLite? Sería más simple para probar sin necesidad de Firebase.



