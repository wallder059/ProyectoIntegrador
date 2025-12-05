package com.example.proyectointegrador1.api.interceptors;

import android.content.Context;
import android.util.Log;

import com.example.proyectointegrador1.utils.JwtUtils;
import com.example.proyectointegrador1.utils.SessionManager;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Interceptor que agrega automáticamente el token JWT de autenticación
 * a todas las requests que lo requieran.
 * También valida que el token no haya expirado.
 */
public class AuthInterceptor implements Interceptor {
    private static final String TAG = "AuthInterceptor";
    private SessionManager sessionManager;

    public AuthInterceptor(Context context) {
        this.sessionManager = new SessionManager(context);
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request originalRequest = chain.request();
        String url = originalRequest.url().toString();
        
        // Obtener token JWT de la sesión
        String token = sessionManager.getAuthToken();
        
        // Si hay token, validarlo y agregarlo al header
        if (token != null && !token.isEmpty()) {
            // Verificar si el token JWT es válido (no expirado)
            if (!JwtUtils.isTokenValid(token)) {
                Log.w(TAG, "JWT token expirado. Limpiando sesión.");
                // Token expirado, limpiar sesión
                sessionManager.clearTokens();
                sessionManager.logout();
                
                // Continuar con la request sin token (retornará 401)
                // Opcionalmente, podrías intentar refrescar el token aquí
                return chain.proceed(originalRequest);
            }
            
            // Obtener información del token para debug
            JwtUtils.TokenInfo tokenInfo = JwtUtils.getTokenInfo(token);
            if (tokenInfo != null) {
                Log.d(TAG, "Request a: " + url);
                Log.d(TAG, "Token info - UserId: " + tokenInfo.userId + ", Role: " + tokenInfo.role + ", Valid: " + tokenInfo.isValid);
            }
            
            // Token válido, agregarlo al header con formato "Bearer {token}"
            String authHeader = sessionManager.getAuthTokenHeader();
            if (authHeader != null) {
                Log.d(TAG, "Agregando token a request: " + url);
                Request.Builder requestBuilder = originalRequest.newBuilder()
                        .header("Authorization", authHeader);
                
                Request newRequest = requestBuilder.build();
                
                // Hacer la request
                Response response = chain.proceed(newRequest);
                
                // Si la respuesta es 403, loggear información adicional
                if (response.code() == 403) {
                    Log.e(TAG, "⚠ 403 Forbidden en: " + url);
                    Log.e(TAG, "Token role: " + (tokenInfo != null ? tokenInfo.role : "unknown"));
                    Log.e(TAG, "User role from session: " + sessionManager.getUserRole());
                }
                
                return response;
            } else {
                Log.w(TAG, "⚠ No se pudo obtener auth header para: " + url);
            }
        } else {
            Log.w(TAG, "⚠ No hay token JWT disponible para: " + url);
        }
        
        // Si no hay token, proceder con la request original
        return chain.proceed(originalRequest);
    }
}

