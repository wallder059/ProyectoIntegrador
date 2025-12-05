package com.example.proyectointegrador1.services;

import android.content.Context;
import android.util.Log;

import com.example.proyectointegrador1.api.ApiClient;
import com.example.proyectointegrador1.api.MachlyApiService;
import com.example.proyectointegrador1.api.models.dto.BookingDetailDto;
import com.example.proyectointegrador1.api.models.dto.CreateBookingDto;
import com.example.proyectointegrador1.api.models.dto.UpdateStatusDto;
import com.example.proyectointegrador1.models.enums.BookingStatus;

import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Servicio que maneja operaciones con bookings (reservas) usando la API
 */
public class ApiBookingService {
    private static final String TAG = "ApiBookingService";
    private MachlyApiService apiService;
    private Context context;

    public ApiBookingService(Context context) {
        this.context = context;
        ApiClient.init(context);
        this.apiService = ApiClient.getApiService();
    }

    // ============ CALLBACKS ============

    public interface BookingCallback {
        void onSuccess(BookingDetailDto booking);
        void onError(String error);
    }

    public interface BookingsCallback {
        void onSuccess(List<BookingDetailDto> bookings);
        void onError(String error);
    }

    public interface VoidCallback {
        void onSuccess();
        void onError(String error);
    }

    // ============ BOOKINGS GENERALES ============

    /**
     * Crear nueva reserva (booking)
     * Requiere rol RENTER
     */
    public void createBooking(CreateBookingDto dto, BookingCallback callback) {
        Log.d(TAG, "=== Creando reserva ===");
        Log.d(TAG, "Machine ID: " + dto.getMachineId());
        Log.d(TAG, "Start: " + (dto.getStart() != null ? dto.getStart().toString() : "null"));
        Log.d(TAG, "End: " + (dto.getEnd() != null ? dto.getEnd().toString() : "null"));
        Log.d(TAG, "Quantity: " + dto.getQuantity());
        
        // Log del JSON completo que se va a enviar
        try {
            com.google.gson.Gson gson = new com.google.gson.GsonBuilder()
                    .setPrettyPrinting()
                    .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
                    .create();
            String json = gson.toJson(dto);
            Log.d(TAG, "JSON completo a enviar:\n" + json);
        } catch (Exception e) {
            Log.w(TAG, "No se pudo serializar DTO a JSON: " + e.getMessage());
        }

        Call<BookingDetailDto> call = apiService.createBooking(dto);
        call.enqueue(new Callback<BookingDetailDto>() {
            @Override
            public void onResponse(Call<BookingDetailDto> call, Response<BookingDetailDto> response) {
                Log.d(TAG, "=== Respuesta del servidor ===");
                Log.d(TAG, "Código HTTP: " + response.code());
                Log.d(TAG, "¿Es exitosa?: " + response.isSuccessful());

                if (response.isSuccessful() && response.body() != null) {
                    BookingDetailDto bookingDto = response.body();
                    Log.d(TAG, "✓ Reserva creada exitosamente");
                    Log.d(TAG, "  Booking ID: " + bookingDto.getId());
                    Log.d(TAG, "  Status: " + bookingDto.getStatus());
                    Log.d(TAG, "  Total Price: " + bookingDto.getTotalPrice());
                    callback.onSuccess(bookingDto);
                } else {
                    String error = "Error " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                            Log.e(TAG, "✗ Error creando reserva - Código: " + response.code() + ", Body: " + errorBody);
                            
                            // Manejar errores específicos
                            if (response.code() == 400) {
                                if (errorBody.contains("not available") || errorBody.contains("Machine is not available")) {
                                    error = "Las fechas seleccionadas no están disponibles";
                                } else if (errorBody.contains("validation") || errorBody.contains("Validation")) {
                                    error = "Error de validación: " + errorBody;
                                } else {
                                    error = "Error de validación: " + errorBody;
                                }
                            } else if (response.code() == 401) {
                                error = "Sesión expirada. Por favor inicia sesión nuevamente.";
                            } else if (response.code() == 403) {
                                error = "No tienes permisos para crear reservas. Verifica que tengas rol de CLIENTE (RENTER).";
                            } else if (response.code() == 404) {
                                error = "Máquina no encontrada";
                            } else if (!errorBody.isEmpty()) {
                                error = errorBody;
                            }
                        } else {
                            Log.e(TAG, "✗ Error sin body - Código: " + response.code());
                            if (response.code() == 403) {
                                error = "No tienes permisos para crear reservas (403).";
                            } else {
                                error = "Error del servidor. Código: " + response.code();
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error leyendo respuesta de error", e);
                        if (response.code() == 403) {
                            error = "No tienes permisos (403). Verifica tu rol.";
                        } else {
                            error = "Error " + response.code() + ": No se pudo leer el mensaje de error";
                        }
                    }
                    callback.onError(error);
                }
            }

            @Override
            public void onFailure(Call<BookingDetailDto> call, Throwable t) {
                Log.e(TAG, "✗ Error de conexión creando reserva: " + t.getMessage(), t);
                String errorMsg = "Error de conexión. ";
                if (t.getMessage() != null) {
                    if (t.getMessage().contains("Unable to resolve host")) {
                        errorMsg += "No se puede conectar al servidor. Verifica tu conexión a internet.";
                    } else if (t.getMessage().contains("timeout")) {
                        errorMsg += "Tiempo de espera agotado. El servidor tarda mucho en responder.";
                    } else {
                        errorMsg += t.getMessage();
                    }
                }
                callback.onError(errorMsg);
            }
        });
    }

    /**
     * Obtener reserva por ID
     */
    public void getBookingById(String id, BookingCallback callback) {
        Call<BookingDetailDto> call = apiService.getBookingById(id);
        call.enqueue(new Callback<BookingDetailDto>() {
            @Override
            public void onResponse(Call<BookingDetailDto> call, Response<BookingDetailDto> response) {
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
            public void onFailure(Call<BookingDetailDto> call, Throwable t) {
                Log.e(TAG, "Error obteniendo reserva", t);
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }

    /**
     * Actualizar estado de reserva
     * Requiere rol PROVIDER
     */
    public void updateBookingStatus(String id, BookingStatus status, VoidCallback callback) {
        UpdateStatusDto dto = new UpdateStatusDto(status);
        Call<ResponseBody> call = apiService.updateBookingStatus(id, dto);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess();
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
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e(TAG, "Error actualizando estado", t);
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }

    /**
     * Check-in de reserva
     */
    public void checkinBooking(String id, List<MultipartBody.Part> photos, String notes, VoidCallback callback) {
        RequestBody notesBody = null;
        if (notes != null && !notes.isEmpty()) {
            notesBody = RequestBody.create(okhttp3.MediaType.parse("text/plain"), notes);
        }
        
        Call<ResponseBody> call = apiService.checkinBooking(id, photos, notesBody);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess();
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
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e(TAG, "Error en check-in", t);
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }

    /**
     * Check-out de reserva
     */
    public void checkoutBooking(String id, List<MultipartBody.Part> photos, String notes, VoidCallback callback) {
        RequestBody notesBody = null;
        if (notes != null && !notes.isEmpty()) {
            notesBody = RequestBody.create(okhttp3.MediaType.parse("text/plain"), notes);
        }
        
        Call<ResponseBody> call = apiService.checkoutBooking(id, photos, notesBody);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess();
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
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e(TAG, "Error en check-out", t);
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }

    // ============ RESERVAS DEL PROVIDER ============

    /**
     * Obtener reservas del provider actual
     * Requiere rol PROVIDER
     */
    public void getProviderBookings(BookingsCallback callback) {
        Call<List<BookingDetailDto>> call = apiService.getProviderBookings();
        call.enqueue(new Callback<List<BookingDetailDto>>() {
            @Override
            public void onResponse(Call<List<BookingDetailDto>> call, Response<List<BookingDetailDto>> response) {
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
            public void onFailure(Call<List<BookingDetailDto>> call, Throwable t) {
                Log.e(TAG, "Error obteniendo reservas del provider", t);
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }

    // ============ RESERVAS DEL RENTER ============

    /**
     * Obtener reservas del renter (cliente) actual
     * Requiere rol RENTER
     */
    public void getRenterBookings(BookingsCallback callback) {
        Call<List<BookingDetailDto>> call = apiService.getRenterBookings();
        call.enqueue(new Callback<List<BookingDetailDto>>() {
            @Override
            public void onResponse(Call<List<BookingDetailDto>> call, Response<List<BookingDetailDto>> response) {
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
            public void onFailure(Call<List<BookingDetailDto>> call, Throwable t) {
                Log.e(TAG, "Error obteniendo reservas del renter", t);
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }
}
