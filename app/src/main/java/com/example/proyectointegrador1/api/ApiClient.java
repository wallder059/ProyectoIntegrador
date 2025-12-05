package com.example.proyectointegrador1.api;

import android.content.Context;

import com.example.proyectointegrador1.api.adapters.DateTypeAdapter;
import com.example.proyectointegrador1.api.adapters.MachineCategoryTypeAdapter;
import com.example.proyectointegrador1.api.interceptors.AuthInterceptor;
import com.example.proyectointegrador1.models.enums.MachineCategory;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.Date;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    // URL base de la API
    private static final String BASE_URL = "https://machlyapi.onrender.com/";
    
    private static Retrofit retrofit = null;
    private static MachlyApiService apiService = null;
    private static Context appContext = null;

    /**
     * Inicializar ApiClient con contexto (llamar una vez en Application o primera Activity)
     */
    public static void init(Context context) {
        appContext = context.getApplicationContext();
        // Resetear instancias para que se recree con el interceptor
        retrofit = null;
        apiService = null;
    }

    /**
     * Obtiene la instancia de Retrofit configurada
     */
    public static Retrofit getRetrofitInstance() {
        if (retrofit == null) {
            // Configurar logging interceptor para debug
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
            
            // Construir OkHttpClient
            OkHttpClient.Builder clientBuilder = new OkHttpClient.Builder()
                    .addInterceptor(loggingInterceptor)
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS);
            
            // Agregar interceptor de autenticación si tenemos contexto
            if (appContext != null) {
                clientBuilder.addInterceptor(new AuthInterceptor(appContext));
            }
            
            OkHttpClient okHttpClient = clientBuilder.build();
            
            // Configurar Gson con adaptadores personalizados
            Gson gson = new GsonBuilder()
                    .registerTypeAdapter(Date.class, new DateTypeAdapter())
                    .registerTypeAdapter(MachineCategory.class, new MachineCategoryTypeAdapter())
                    .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
                    .create();
            
            // Crear instancia de Retrofit
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create(gson))
                    .build();
        }
        return retrofit;
    }

    /**
     * Obtiene el servicio de API configurado
     */
    public static MachlyApiService getApiService() {
        if (apiService == null) {
            apiService = getRetrofitInstance().create(MachlyApiService.class);
        }
        return apiService;
    }

    /**
     * Permite cambiar la URL base (útil para testing o diferentes entornos)
     */
    public static void setBaseUrl(String baseUrl) {
        retrofit = null;
        apiService = null;
        // Nota: Si necesitas cambiar la URL base dinámicamente,
        // necesitarías modificar esta clase para aceptar una URL base como parámetro
    }
}

