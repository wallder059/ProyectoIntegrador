package com.example.proyectointegrador1.api;

import android.util.Log;

import com.example.proyectointegrador1.api.models.ApiResponse;

import java.io.IOException;
import java.net.SocketTimeoutException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Helper para manejar respuestas de la API de forma consistente
 */
public class ApiResponseHandler {
    private static final String TAG = "ApiResponseHandler";

    /**
     * Maneja una respuesta genérica de la API
     */
    public static <T> void handleResponse(Call<ApiResponse<T>> call, Response<ApiResponse<T>> response,
                                          ApiCallback<T> callback) {
        if (response.isSuccessful() && response.body() != null) {
            ApiResponse<T> apiResponse = response.body();
            
            if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                callback.onSuccess(apiResponse.getData());
            } else {
                String errorMsg = apiResponse.getMessage() != null 
                        ? apiResponse.getMessage() 
                        : apiResponse.getError() != null 
                            ? apiResponse.getError() 
                            : "Error desconocido en la respuesta";
                callback.onError(errorMsg);
            }
        } else {
            // Manejar errores HTTP
            String errorMsg = "Error " + response.code();
            try {
                if (response.errorBody() != null) {
                    String errorBody = response.errorBody().string();
                    Log.e(TAG, "Error body: " + errorBody);
                    // Puedes parsear el errorBody si tu API retorna errores estructurados
                    errorMsg = parseErrorResponse(errorBody, response.code());
                }
            } catch (IOException e) {
                Log.e(TAG, "Error leyendo errorBody", e);
            }
            callback.onError(errorMsg);
        }
    }

    /**
     * Maneja errores de conexión
     */
    public static <T> void handleFailure(Call<ApiResponse<T>> call, Throwable t,
                                         ApiCallback<T> callback) {
        String errorMsg;
        
        if (t instanceof SocketTimeoutException) {
            errorMsg = "Tiempo de espera agotado. Verifica tu conexión a internet.";
        } else if (t instanceof IOException) {
            errorMsg = "Error de conexión. Verifica tu conexión a internet.";
        } else {
            errorMsg = "Error: " + t.getMessage();
        }
        
        Log.e(TAG, "Error en request", t);
        callback.onError(errorMsg);
    }

    /**
     * Parsear respuesta de error (ajustar según formato de tu API)
     */
    private static String parseErrorResponse(String errorBody, int code) {
        // Aquí puedes parsear el errorBody si tu API retorna JSON con errores
        // Por ahora retornamos un mensaje genérico
        switch (code) {
            case 400:
                return "Solicitud inválida: " + errorBody;
            case 401:
                return "No autorizado. Por favor, inicia sesión nuevamente.";
            case 403:
                return "No tienes permiso para realizar esta acción.";
            case 404:
                return "Recurso no encontrado.";
            case 500:
                return "Error del servidor. Intenta más tarde.";
            default:
                return "Error " + code + ": " + errorBody;
        }
    }

    /**
     * Interfaz para callbacks de la API
     */
    public interface ApiCallback<T> {
        void onSuccess(T data);
        void onError(String error);
    }
}


