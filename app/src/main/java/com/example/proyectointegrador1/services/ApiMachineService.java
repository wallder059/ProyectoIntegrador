package com.example.proyectointegrador1.services;

import android.content.Context;
import android.util.Log;

import com.example.proyectointegrador1.api.ApiClient;
import com.example.proyectointegrador1.api.MachlyApiService;
import com.example.proyectointegrador1.api.models.dto.CreateMachineDto;
import com.example.proyectointegrador1.api.models.dto.MachineDetailDto;
import com.example.proyectointegrador1.models.CalendarEntry;
import com.example.proyectointegrador1.models.Machine;
import com.example.proyectointegrador1.models.enums.MachineCategory;

import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Servicio que maneja operaciones con máquinas usando la API
 */
public class ApiMachineService {
    private static final String TAG = "ApiMachineService";
    private MachlyApiService apiService;
    private Context context;

    public ApiMachineService(Context context) {
        this.context = context;
        ApiClient.init(context);
        this.apiService = ApiClient.getApiService();
    }

    // ============ CALLBACKS ============

    public interface MachineCallback {
        void onSuccess(MachineDetailDto machine);
        void onError(String error);
    }

    public interface MachinesCallback {
        void onSuccess(List<MachineDetailDto> machines);
        void onError(String error);
    }

    public interface CalendarCallback {
        void onSuccess(List<CalendarEntry> calendar);
        void onError(String error);
    }

    public interface BooleanCallback {
        void onSuccess(boolean result);
        void onError(String error);
    }

    public interface ListStringCallback {
        void onSuccess(List<String> urls);
        void onError(String error);
    }

    public interface VoidCallback {
        void onSuccess();
        void onError(String error);
    }

    // ============ MÁQUINAS PÚBLICAS ============

    /**
     * Buscar máquinas con filtros opcionales
     */
    public void searchMachines(Double lat, Double lng, Double radius, MachineCategory category, 
                               MachinesCallback callback) {
        Call<List<MachineDetailDto>> call = apiService.searchMachines(lat, lng, radius, category);
        call.enqueue(new Callback<List<MachineDetailDto>>() {
            @Override
            public void onResponse(Call<List<MachineDetailDto>> call, Response<List<MachineDetailDto>> response) {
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
            public void onFailure(Call<List<MachineDetailDto>> call, Throwable t) {
                Log.e(TAG, "Error buscando máquinas", t);
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }

    /**
     * Obtener máquina por ID
     */
    public void getMachineById(String id, MachineCallback callback) {
        Call<MachineDetailDto> call = apiService.getMachineById(id);
        call.enqueue(new Callback<MachineDetailDto>() {
            @Override
            public void onResponse(Call<MachineDetailDto> call, Response<MachineDetailDto> response) {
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
            public void onFailure(Call<MachineDetailDto> call, Throwable t) {
                Log.e(TAG, "Error obteniendo máquina", t);
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }

    /**
     * Obtener calendario de una máquina
     */
    public void getMachineCalendar(String machineId, CalendarCallback callback) {
        Call<List<CalendarEntry>> call = apiService.getMachineCalendar(machineId);
        call.enqueue(new Callback<List<CalendarEntry>>() {
            @Override
            public void onResponse(Call<List<CalendarEntry>> call, Response<List<CalendarEntry>> response) {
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
            public void onFailure(Call<List<CalendarEntry>> call, Throwable t) {
                Log.e(TAG, "Error obteniendo calendario", t);
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }

    /**
     * Verificar disponibilidad de una máquina
     * @param machineId ID de la máquina
     * @param start Fecha de inicio (Date será convertida a ISO 8601 string)
     * @param end Fecha de fin (Date será convertida a ISO 8601 string)
     */
    public void checkAvailability(String machineId, java.util.Date start, java.util.Date end, BooleanCallback callback) {
        // Convertir Date a string ISO 8601
        String startStr = com.example.proyectointegrador1.utils.DateUtils.toIso8601String(start);
        String endStr = com.example.proyectointegrador1.utils.DateUtils.toIso8601String(end);
        
        checkAvailabilityString(machineId, startStr, endStr, callback);
    }

    /**
     * Verificar disponibilidad de una máquina (con strings ISO 8601)
     */
    public void checkAvailabilityString(String machineId, String start, String end, BooleanCallback callback) {
        Log.d(TAG, "=== Verificando disponibilidad ===");
        Log.d(TAG, "Machine ID: " + machineId);
        Log.d(TAG, "Start: " + start);
        Log.d(TAG, "End: " + end);
        
        Call<Boolean> call = apiService.checkAvailability(machineId, start, end);
        call.enqueue(new Callback<Boolean>() {
            @Override
            public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                Log.d(TAG, "=== Respuesta de checkAvailability ===");
                Log.d(TAG, "Código HTTP: " + response.code());
                Log.d(TAG, "¿Es exitosa?: " + response.isSuccessful());
                
                if (response.isSuccessful() && response.body() != null) {
                    boolean disponible = response.body();
                    Log.d(TAG, "✓ Disponibilidad: " + (disponible ? "DISPONIBLE" : "NO DISPONIBLE"));
                    Log.d(TAG, "  Fechas: " + start + " hasta " + end);
                    callback.onSuccess(disponible);
                } else {
                    String error = "Error " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            error = response.errorBody().string();
                            Log.e(TAG, "✗ Error verificando disponibilidad - Body: " + error);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error leyendo respuesta", e);
                    }
                    Log.e(TAG, "✗ Error verificando disponibilidad - Código: " + response.code() + ", Mensaje: " + error);
                    callback.onError(error);
                }
            }

            @Override
            public void onFailure(Call<Boolean> call, Throwable t) {
                Log.e(TAG, "Error verificando disponibilidad", t);
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }

    // ============ MÁQUINAS DEL PROVIDER ============

    /**
     * Obtener todas las máquinas del provider actual
     */
    public void getProviderMachines(MachinesCallback callback) {
        Call<List<MachineDetailDto>> call = apiService.getProviderMachines();
        call.enqueue(new Callback<List<MachineDetailDto>>() {
            @Override
            public void onResponse(Call<List<MachineDetailDto>> call, Response<List<MachineDetailDto>> response) {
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
            public void onFailure(Call<List<MachineDetailDto>> call, Throwable t) {
                Log.e(TAG, "Error obteniendo máquinas del provider", t);
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }

    /**
     * Crear nueva máquina (provider)
     */
    public void createProviderMachine(CreateMachineDto dto, MachineCallback callback) {
        // Log del DTO antes de enviar
        Log.d(TAG, "=== CREANDO MÁQUINA ===");
        Log.d(TAG, "Title: " + dto.getTitle());
        Log.d(TAG, "Description: " + dto.getDescription());
        Log.d(TAG, "Category: " + (dto.getCategory() != null ? dto.getCategory().name() : "null"));
        if (dto.getLocation() != null) {
            Log.d(TAG, "Location: lat=" + dto.getLocation().getLatitude() + 
                    ", lng=" + dto.getLocation().getLongitude());
        } else {
            Log.w(TAG, "⚠ Location es null!");
        }
        if (dto.getCategoryData() != null) {
            Log.d(TAG, "CategoryData - TarifaBase: " + dto.getCategoryData().getTarifaBase() + 
                    ", Hectareas: " + dto.getCategoryData().getHectareas() + 
                    ", WithOperator: " + dto.getCategoryData().getWithOperator() +
                    ", Toneladas: " + dto.getCategoryData().getToneladas() +
                    ", Kilometros: " + dto.getCategoryData().getKilometros());
        } else {
            Log.w(TAG, "⚠ CategoryData es null!");
        }
        
        // Log del JSON completo que se va a enviar
        try {
            com.google.gson.Gson gson = new com.google.gson.GsonBuilder()
                    .setPrettyPrinting()
                    .create();
            String json = gson.toJson(dto);
            Log.d(TAG, "JSON completo a enviar:\n" + json);
        } catch (Exception e) {
            Log.w(TAG, "No se pudo serializar DTO a JSON: " + e.getMessage());
        }
        
        // Verificar token antes de enviar
        String token = context instanceof android.content.Context ? 
                new com.example.proyectointegrador1.utils.SessionManager((android.content.Context) context).getAuthToken() : null;
        if (token != null) {
            com.example.proyectointegrador1.utils.JwtUtils.TokenInfo tokenInfo = 
                com.example.proyectointegrador1.utils.JwtUtils.getTokenInfo(token);
            if (tokenInfo != null) {
                Log.d(TAG, "Token info antes de crear máquina:");
                Log.d(TAG, "  - UserId: " + tokenInfo.userId);
                Log.d(TAG, "  - Role: " + tokenInfo.role);
                Log.d(TAG, "  - Valid: " + tokenInfo.isValid);
                if (!tokenInfo.isValid) {
                    Log.w(TAG, "⚠ Token JWT no es válido o está expirado");
                }
                if (tokenInfo.role == null || (!"PROVIDER".equalsIgnoreCase(tokenInfo.role) && !"1".equals(tokenInfo.role))) {
                    Log.e(TAG, "❌ Token no tiene rol PROVIDER. Rol actual: " + tokenInfo.role);
                    Log.e(TAG, "   Esto causará un error 403. Por favor cierra sesión y vuelve a iniciar sesión.");
                }
            } else {
                Log.w(TAG, "⚠ No se pudo decodificar el token JWT");
            }
        } else {
            Log.e(TAG, "❌ No hay token de autenticación");
        }
        
        Call<MachineDetailDto> call = apiService.createProviderMachine(dto);
        call.enqueue(new Callback<MachineDetailDto>() {
            @Override
            public void onResponse(Call<MachineDetailDto> call, Response<MachineDetailDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "✓ Máquina creada exitosamente. ID: " + response.body().getId());
                    callback.onSuccess(response.body());
                } else {
                    String error = "Error " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                            Log.e(TAG, "✗ Error creando máquina - Código: " + response.code() + ", Body: " + errorBody);
                            
                            // Manejar errores específicos
                            if (response.code() == 403) {
                                error = "No tienes permisos para publicar máquinas. Verifica que:\n" +
                                       "1. Tu cuenta tenga rol de PROVEEDOR\n" +
                                       "2. Si acabas de convertirte en proveedor, cierra sesión y vuelve a iniciar sesión\n" +
                                       "3. Tu token JWT sea válido";
                                Log.e(TAG, "403 Forbidden - Posibles causas:");
                                Log.e(TAG, "  - Usuario no tiene rol PROVIDER");
                                Log.e(TAG, "  - Token JWT expirado o inválido");
                                Log.e(TAG, "  - Token no tiene permisos de proveedor");
                            } else if (response.code() == 400) {
                                // Error de validación del backend
                                if (errorBody.contains("Title") && errorBody.contains("minimum length")) {
                                    error = "El nombre debe tener al menos 5 caracteres y máximo 100 caracteres.";
                                } else if (errorBody.contains("Description") && errorBody.contains("minimum length")) {
                                    error = "La descripción debe tener al menos 10 caracteres y máximo 500 caracteres.";
                                } else if (errorBody.contains("validation") || errorBody.contains("Validation")) {
                                    error = "Error de validación: " + errorBody;
                                } else {
                                    error = "Error de validación. Verifica que todos los campos cumplan con los requisitos:\n" +
                                           "- Nombre: 5-100 caracteres\n" +
                                           "- Descripción: 10-500 caracteres";
                                }
                                Log.e(TAG, "400 Bad Request - Error de validación: " + errorBody);
                            } else if (response.code() == 401) {
                                error = "Sesión expirada. Por favor inicia sesión nuevamente.";
                            } else if (errorBody.contains("validation") || errorBody.contains("Validation")) {
                                error = "Error de validación: " + errorBody;
                            } else if (errorBody.contains("required") || errorBody.contains("Required")) {
                                error = "Faltan campos requeridos: " + errorBody;
                            } else if (errorBody.contains("location") || errorBody.contains("Location")) {
                                error = "Error en la ubicación: " + errorBody;
                            } else if (errorBody.contains("category") || errorBody.contains("Category")) {
                                error = "Error en la categoría: " + errorBody;
                            } else if (!errorBody.isEmpty()) {
                                error = "Error del servidor (" + response.code() + "): " + errorBody;
                            } else {
                                error = "Error del servidor. Código: " + response.code();
                            }
                        } else {
                            Log.e(TAG, "✗ Error sin body - Código: " + response.code());
                            if (response.code() == 403) {
                                error = "No tienes permisos para esta acción (403). Verifica que tengas rol de PROVEEDOR y que tu sesión sea válida.";
                            } else {
                                error = "Error del servidor. Código: " + response.code();
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error leyendo respuesta de error", e);
                        if (response.code() == 403) {
                            error = "No tienes permisos (403). Verifica tu rol y sesión.";
                        } else {
                            error = "Error " + response.code() + ": No se pudo leer el mensaje de error";
                        }
                    }
                    callback.onError(error);
                }
            }

            @Override
            public void onFailure(Call<MachineDetailDto> call, Throwable t) {
                Log.e(TAG, "✗ Error de conexión creando máquina: " + t.getMessage(), t);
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
     * Actualizar máquina del provider
     */
    public void updateProviderMachine(String id, CreateMachineDto dto, VoidCallback callback) {
        Call<ResponseBody> call = apiService.updateProviderMachine(id, dto);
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
                Log.e(TAG, "Error actualizando máquina", t);
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }

    /**
     * Eliminar máquina del provider
     */
    public void deleteProviderMachine(String id, VoidCallback callback) {
        Call<ResponseBody> call = apiService.deleteProviderMachine(id);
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
                Log.e(TAG, "Error eliminando máquina", t);
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }

    /**
     * Subir fotos de una máquina
     * Usa el endpoint: POST /api/provider/machines/{id}/photos
     * Requiere autenticación con rol PROVIDER
     */
    public void uploadMachinePhotos(String id, List<MultipartBody.Part> photos, ListStringCallback callback) {
        Log.d(TAG, "=== SUBIENDO FOTOS DE MÁQUINA ===");
        Log.d(TAG, "Endpoint: POST /api/provider/machines/" + id + "/photos");
        Log.d(TAG, "Machine ID: " + id);
        Log.d(TAG, "Número de fotos: " + (photos != null ? photos.size() : 0));
        
        if (photos == null || photos.isEmpty()) {
            Log.e(TAG, "Error: La lista de fotos está vacía o es null");
            callback.onError("No hay fotos para subir");
            return;
        }
        
        // Log detallado de cada foto
        for (int i = 0; i < photos.size(); i++) {
            MultipartBody.Part part = photos.get(i);
            if (part != null) {
                okhttp3.Headers headers = part.headers();
                Log.d(TAG, "Foto " + (i + 1) + " - Headers: " + headers);
            }
        }
        
        Call<List<String>> call = apiService.uploadMachinePhotos(id, photos);
        call.enqueue(new Callback<List<String>>() {
            @Override
            public void onResponse(Call<List<String>> call, Response<List<String>> response) {
                Log.d(TAG, "=== RESPUESTA DEL SERVIDOR ===");
                Log.d(TAG, "Código HTTP: " + response.code());
                Log.d(TAG, "¿Es exitosa?: " + response.isSuccessful());
                Log.d(TAG, "Headers: " + response.headers());
                
                if (response.isSuccessful() && response.body() != null) {
                    List<String> urls = response.body();
                    Log.d(TAG, "✓ Fotos subidas exitosamente. Número de URLs: " + (urls != null ? urls.size() : 0));
                    if (urls != null) {
                        for (int i = 0; i < urls.size(); i++) {
                            Log.d(TAG, "  URL " + (i + 1) + ": " + urls.get(i));
                        }
                    }
                    callback.onSuccess(urls);
                } else {
                    String error = "Error " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = "";
                            try {
                                // Leer el errorBody
                                errorBody = response.errorBody().string();
                            } catch (Exception e) {
                                Log.e(TAG, "Error leyendo errorBody", e);
                            }
                            
                            Log.e(TAG, "✗✗✗ ERROR SUBIENDO FOTOS ✗✗✗");
                            Log.e(TAG, "Código: " + response.code());
                            Log.e(TAG, "Mensaje HTTP: " + response.message());
                            Log.e(TAG, "Body del error: " + (errorBody != null && !errorBody.isEmpty() ? errorBody : "(vacío)"));
                            
                            // Log de headers para debug
                            Log.e(TAG, "--- Headers de respuesta ---");
                            for (String headerName : response.headers().names()) {
                                Log.e(TAG, "  " + headerName + ": " + response.headers().get(headerName));
                            }
                            Log.e(TAG, "--- Fin headers ---");
                            
                            if (response.code() == 401) {
                                error = "Sesión expirada. Por favor inicia sesión nuevamente.";
                            } else if (response.code() == 403) {
                                error = "No tienes permisos para subir fotos (403 Forbidden). " +
                                       "Verifica que:\n" +
                                       "1. Tu cuenta tenga rol de PROVEEDOR\n" +
                                       "2. Si acabas de convertirte en proveedor, cierra sesión y vuelve a iniciar sesión\n" +
                                       "3. Tu token JWT sea válido y tenga el rol correcto";
                                Log.e(TAG, "403 Forbidden - Usuario no tiene permisos de PROVIDER");
                            } else if (response.code() == 404) {
                                error = "La máquina no fue encontrada.";
                            } else if (response.code() == 413 || response.code() == 400) {
                                error = "El archivo es muy grande (máximo 5MB) o formato inválido. Error: " + errorBody;
                            } else if (response.code() == 500) {
                                error = "Error interno del servidor (500). " + 
                                        (errorBody != null && !errorBody.isEmpty() ? 
                                         "Detalles: " + errorBody : 
                                         "Posibles causas:\n" +
                                         "1. Tu token no tiene rol de PROVEEDOR (revisa los logs)\n" +
                                         "2. Tamaño de archivo excede límite\n" +
                                         "3. Formato no soportado\n" +
                                         "4. Problema en el servidor\n\n" +
                                         "Solución: Cierra sesión y vuelve a iniciar sesión para obtener un token actualizado.");
                                Log.e(TAG, "500 Error - Puede ser por rol incorrecto o problema del servidor");
                                Log.e(TAG, "Si acabas de convertirte en proveedor, cierra sesión y vuelve a iniciar sesión");
                            } else if (!errorBody.isEmpty()) {
                                error = "Error del servidor (" + response.code() + "): " + errorBody;
                            } else {
                                error = "Error del servidor. Código: " + response.code();
                            }
                        } else {
                            Log.e(TAG, "✗ Error sin body - Código: " + response.code());
                            Log.e(TAG, "Mensaje HTTP: " + response.message());
                            if (response.code() == 500) {
                                error = "Error interno del servidor (500). Verifica: tamaño del archivo (máx 5MB), formato (jpg/png), y que la máquina exista.";
                            } else {
                                error = "Error del servidor. Código: " + response.code();
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error leyendo respuesta de error", e);
                        error = "Error " + response.code() + ": No se pudo leer el mensaje de error. " + e.getMessage();
                    }
                    callback.onError(error);
                }
            }

            @Override
            public void onFailure(Call<List<String>> call, Throwable t) {
                Log.e(TAG, "✗ Error de conexión subiendo fotos: " + t.getMessage(), t);
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }

    /**
     * Bloquear fechas en el calendario de una máquina
     */
    public void blockDates(String id, com.example.proyectointegrador1.api.models.dto.BlockDatesDto dto, 
                          com.example.proyectointegrador1.services.ApiMachineService.CalendarEntryCallback callback) {
        Call<CalendarEntry> call = apiService.blockDates(id, dto);
        call.enqueue(new Callback<CalendarEntry>() {
            @Override
            public void onResponse(Call<CalendarEntry> call, Response<CalendarEntry> response) {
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
            public void onFailure(Call<CalendarEntry> call, Throwable t) {
                Log.e(TAG, "Error bloqueando fechas", t);
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }

    /**
     * Desbloquear fechas del calendario de una máquina
     */
    public void unblockDates(String id, String entryId, VoidCallback callback) {
        Call<ResponseBody> call = apiService.unblockDates(id, entryId);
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
                Log.e(TAG, "Error desbloqueando fechas", t);
                callback.onError("Error de conexión: " + t.getMessage());
            }
        });
    }

    public interface CalendarEntryCallback {
        void onSuccess(CalendarEntry entry);
        void onError(String error);
    }
}
