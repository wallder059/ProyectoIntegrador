package com.example.proyectointegrador1.utils;

import android.util.Base64;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.nio.charset.StandardCharsets;

/**
 * Utilidades para manejar tokens JWT
 * Decodifica y valida tokens JWT sin necesidad de verificar la firma
 * (la verificación de firma se hace en el servidor)
 */
public class JwtUtils {
    private static final String TAG = "JwtUtils";

    /**
     * Decodifica el payload de un JWT token
     * Los JWT tienen formato: header.payload.signature
     */
    public static JsonObject decodeJwtPayload(String token) {
        try {
            if (token == null || token.isEmpty()) {
                return null;
            }

            // Remover "Bearer " si existe
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            // Dividir el token en partes
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                Log.e(TAG, "JWT token inválido: no tiene 3 partes");
                return null;
            }

            // Decodificar el payload (segunda parte)
            String payload = parts[1];
            
            // Base64 decode
            byte[] decodedBytes = Base64.decode(payload, Base64.URL_SAFE);
            String decodedString = new String(decodedBytes, StandardCharsets.UTF_8);

            // Parsear JSON
            return JsonParser.parseString(decodedString).getAsJsonObject();
        } catch (Exception e) {
            Log.e(TAG, "Error decodificando JWT: " + e.getMessage(), e);
            return null;
        }
    }

    /**
     * Extrae el ID de usuario del JWT
     */
    public static String getUserIdFromToken(String token) {
        JsonObject payload = decodeJwtPayload(token);
        if (payload != null) {
            // Intentar diferentes nombres comunes para el campo de ID
            if (payload.has("sub")) {
                return payload.get("sub").getAsString();
            } else if (payload.has("userId")) {
                return payload.get("userId").getAsString();
            } else if (payload.has("id")) {
                return payload.get("id").getAsString();
            } else if (payload.has("user_id")) {
                return payload.get("user_id").getAsString();
            }
        }
        return null;
    }

    /**
     * Extrae el email del usuario del JWT
     */
    public static String getEmailFromToken(String token) {
        JsonObject payload = decodeJwtPayload(token);
        if (payload != null && payload.has("email")) {
            return payload.get("email").getAsString();
        }
        return null;
    }

    /**
     * Extrae el rol del usuario del JWT
     * Maneja tanto string ("PROVIDER", "RENTER", "ADMIN") como números (1, 2, 0)
     */
    public static String getRoleFromToken(String token) {
        JsonObject payload = decodeJwtPayload(token);
        if (payload != null) {
            if (payload.has("role")) {
                // El rol puede venir como string o como número
                if (payload.get("role").isJsonPrimitive()) {
                    if (payload.get("role").getAsJsonPrimitive().isNumber()) {
                        // El rol viene como número: 0=ADMIN, 1=PROVIDER, 2=RENTER
                        int roleInt = payload.get("role").getAsInt();
                        Log.d(TAG, "Rol en token como número: " + roleInt);
                        switch (roleInt) {
                            case 0:
                                return "ADMIN";
                            case 1:
                                return "PROVIDER";
                            case 2:
                                return "RENTER";
                            default:
                                Log.w(TAG, "Número de rol desconocido en token: " + roleInt);
                                return String.valueOf(roleInt);
                        }
                    } else {
                        // El rol viene como string
                        String roleString = payload.get("role").getAsString();
                        Log.d(TAG, "Rol en token como string: " + roleString);
                        return roleString;
                    }
                }
            } else if (payload.has("rol")) {
                // Fallback a "rol" (en español)
                if (payload.get("rol").isJsonPrimitive()) {
                    if (payload.get("rol").getAsJsonPrimitive().isNumber()) {
                        int roleInt = payload.get("rol").getAsInt();
                        Log.d(TAG, "Rol en token (campo 'rol') como número: " + roleInt);
                        switch (roleInt) {
                            case 0:
                                return "ADMIN";
                            case 1:
                                return "PROVIDER";
                            case 2:
                                return "RENTER";
                            default:
                                return String.valueOf(roleInt);
                        }
                    } else {
                        return payload.get("rol").getAsString();
                    }
                }
            }
        }
        return null;
    }

    /**
     * Verifica si el token JWT ha expirado
     * Retorna true si el token es válido (no ha expirado o no tiene expiración)
     */
    public static boolean isTokenValid(String token) {
        JsonObject payload = decodeJwtPayload(token);
        if (payload == null) {
            return false;
        }

        // Verificar expiración (exp claim)
        if (payload.has("exp")) {
            long exp = payload.get("exp").getAsLong();
            long currentTime = System.currentTimeMillis() / 1000; // Convertir a segundos
            
            if (currentTime >= exp) {
                Log.w(TAG, "JWT token expirado. Exp: " + exp + ", Current: " + currentTime);
                return false;
            }
        }

        return true;
    }

    /**
     * Obtiene el tiempo de expiración del token
     * Retorna -1 si no tiene expiración
     */
    public static long getExpirationTime(String token) {
        JsonObject payload = decodeJwtPayload(token);
        if (payload != null && payload.has("exp")) {
            return payload.get("exp").getAsLong() * 1000; // Convertir a milisegundos
        }
        return -1;
    }

    /**
     * Obtiene toda la información del payload del JWT
     */
    public static JsonObject getTokenPayload(String token) {
        return decodeJwtPayload(token);
    }

    /**
     * Extrae información del usuario desde el token
     */
    public static TokenInfo getTokenInfo(String token) {
        JsonObject payload = decodeJwtPayload(token);
        if (payload == null) {
            return null;
        }

        TokenInfo info = new TokenInfo();
        info.userId = getUserIdFromToken(token);
        info.email = getEmailFromToken(token);
        info.role = getRoleFromToken(token);
        info.isValid = isTokenValid(token);
        info.expirationTime = getExpirationTime(token);
        info.fullPayload = payload;

        return info;
    }

    /**
     * Clase para almacenar información extraída del token
     */
    public static class TokenInfo {
        public String userId;
        public String email;
        public String role;
        public boolean isValid;
        public long expirationTime;
        public JsonObject fullPayload;

        @Override
        public String toString() {
            return "TokenInfo{" +
                    "userId='" + userId + '\'' +
                    ", email='" + email + '\'' +
                    ", role='" + role + '\'' +
                    ", isValid=" + isValid +
                    ", expirationTime=" + expirationTime +
                    '}';
        }
    }
}


