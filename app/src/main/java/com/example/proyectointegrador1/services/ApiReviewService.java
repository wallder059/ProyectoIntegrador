package com.example.proyectointegrador1.services;

import android.content.Context;
import android.util.Log;

import com.example.proyectointegrador1.api.ApiClient;
import com.example.proyectointegrador1.api.MachlyApiService;
import com.example.proyectointegrador1.api.models.dto.CreateReviewDto;
import com.example.proyectointegrador1.api.models.dto.ReviewDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Servicio que maneja operaciones con reviews (reseñas) usando la API
 */
public class ApiReviewService {
    private static final String TAG = "ApiReviewService";
    private MachlyApiService apiService;
    private Context context;

    public ApiReviewService(Context context) {
        this.context = context;
        ApiClient.init(context);
        this.apiService = ApiClient.getApiService();
    }

    // ============ CALLBACKS ============

    public interface ReviewCallback {
        void onSuccess(ReviewDto review);
        void onError(String error);
    }

    public interface ReviewsCallback {
        void onSuccess(List<ReviewDto> reviews);
        void onError(String error);
    }

    // ============ REVIEWS ============

    /**
     * Obtener reseñas de una máquina
     */
    public void getMachineReviews(String machineId, ReviewsCallback callback) {
        Call<List<ReviewDto>> call = apiService.getMachineReviews(machineId);
        call.enqueue(new Callback<List<ReviewDto>>() {
            @Override
            public void onResponse(Call<List<ReviewDto>> call, Response<List<ReviewDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    String error = "Error " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            error = response.errorBody().string();
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error leyendo respuesta", e);
                    }
                    callback.onError(error);
                }
            }

            @Override
            public void onFailure(Call<List<ReviewDto>> call, Throwable t) {
                Log.e(TAG, "Error obteniendo reseñas", t);
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }

    /**
     * Crear reseña para una máquina
     * Requiere rol RENTER
     */
    public void createMachineReview(String machineId, CreateReviewDto dto, ReviewCallback callback) {
        Call<ReviewDto> call = apiService.createMachineReview(machineId, dto);
        call.enqueue(new Callback<ReviewDto>() {
            @Override
            public void onResponse(Call<ReviewDto> call, Response<ReviewDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    String error = "Error " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            error = response.errorBody().string();
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error leyendo respuesta", e);
                    }
                    callback.onError(error);
                }
            }

            @Override
            public void onFailure(Call<ReviewDto> call, Throwable t) {
                Log.e(TAG, "Error creando reseña", t);
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }
}
