# 📖 Guía de Uso de la API

Esta guía explica cómo usar la API en tu aplicación Android.

## ✅ Lo que ya está configurado

1. ✅ Retrofit configurado con todas las dependencias
2. ✅ `ApiClient` con URL base y configuración
3. ✅ `MachlyApiService` con todos los endpoints
4. ✅ `AuthInterceptor` para agregar tokens automáticamente
5. ✅ `ApiResponseHandler` para manejar errores
6. ✅ `ApiAuthService` como ejemplo de integración

## 🚀 Cómo usar la API

### 1. Inicializar ApiClient

**Importante:** Debes inicializar `ApiClient` una vez al inicio de tu aplicación.

**Opción A: En tu `Application` class (recomendado)**

Si tienes una clase `Application`, inicializa ahí:

```java
public class MyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ApiClient.init(this);
    }
}
```

Y registra en `AndroidManifest.xml`:
```xml
<application
    android:name=".MyApplication"
    ...>
```

**Opción B: En tu primera Activity (LoginActivity o SplashActivity)**

```java
@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    ApiClient.init(this); // Inicializar aquí
    // ... resto del código
}
```

### 2. Usar la API - Ejemplo con Login

Ya tienes un ejemplo completo en `ApiAuthService.java`. Aquí te muestro cómo usarlo:

**En LoginActivity:**
```java
private void realizarLogin() {
    String usuario = usuarioEditText.getText().toString().trim();
    String contraseña = contraseñaEditText.getText().toString().trim();

    // Usar ApiAuthService en lugar de AuthService
    ApiAuthService apiAuthService = new ApiAuthService(this);
    
    apiAuthService.login(usuario, contraseña, new ApiAuthService.AuthCallback() {
        @Override
        public void onSuccess(Usuario usuario) {
            Toast.makeText(LoginActivity.this, "Bienvenido " + usuario.getNombre(), Toast.LENGTH_SHORT).show();
            
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }

        @Override
        public void onError(String error) {
            Toast.makeText(LoginActivity.this, "Error: " + error, Toast.LENGTH_LONG).show();
            ingresarButton.setEnabled(true);
            ingresarButton.setText("Ingresar");
        }
    });
}
```

### 3. Usar la API directamente (sin servicio wrapper)

Si prefieres usar la API directamente:

```java
MachlyApiService apiService = ApiClient.getApiService();
SessionManager sessionManager = new SessionManager(this);
String token = sessionManager.getAuthTokenHeader();

// Ejemplo: Obtener todas las maquinarias
Call<ApiResponse<List<Maquinaria>>> call = apiService.getAllMaquinarias();
call.enqueue(new Callback<ApiResponse<List<Maquinaria>>>() {
    @Override
    public void onResponse(Call<ApiResponse<List<Maquinaria>>> call, 
                          Response<ApiResponse<List<Maquinaria>>> response) {
        ApiResponseHandler.handleResponse(call, response, new ApiResponseHandler.ApiCallback<List<Maquinaria>>() {
            @Override
            public void onSuccess(List<Maquinaria> maquinarias) {
                // Usar las maquinarias
                Log.d(TAG, "Maquinarias obtenidas: " + maquinarias.size());
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Error: " + error);
                Toast.makeText(context, error, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onFailure(Call<ApiResponse<List<Maquinaria>>> call, Throwable t) {
        ApiResponseHandler.handleFailure(call, t, new ApiResponseHandler.ApiCallback<List<Maquinaria>>() {
            @Override
            public void onSuccess(List<Maquinaria> maquinarias) {}

            @Override
            public void onError(String error) {
                Toast.makeText(context, error, Toast.LENGTH_LONG).show();
            }
        });
    }
});
```

## 🔐 Manejo de Tokens

El `AuthInterceptor` agrega automáticamente el token a todas las requests. Solo necesitas:

1. **Guardar el token después del login:**
```java
// Esto ya lo hace ApiAuthService automáticamente
sessionManager.saveAuthToken(token);
```

2. **El interceptor lo agrega automáticamente** a todas las requests que requieren autenticación.

## 📝 Crear nuevos servicios (ejemplo: MaquinariaService con API)

Puedes crear servicios similares a `ApiAuthService` para otras funcionalidades:

```java
public class ApiMaquinariaService {
    private MachlyApiService apiService;
    private Context context;

    public ApiMaquinariaService(Context context) {
        this.context = context;
        ApiClient.init(context); // Solo si no se ha inicializado
        this.apiService = ApiClient.getApiService();
    }

    public void getAllMaquinarias(MaquinariaCallback callback) {
        Call<ApiResponse<List<Maquinaria>>> call = apiService.getAllMaquinarias();
        call.enqueue(new Callback<ApiResponse<List<Maquinaria>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Maquinaria>>> call, 
                                  Response<ApiResponse<List<Maquinaria>>> response) {
                ApiResponseHandler.handleResponse(call, response, 
                    new ApiResponseHandler.ApiCallback<List<Maquinaria>>() {
                        @Override
                        public void onSuccess(List<Maquinaria> maquinarias) {
                            callback.onSuccess(maquinarias);
                        }

                        @Override
                        public void onError(String error) {
                            callback.onError(error);
                        }
                    });
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Maquinaria>>> call, Throwable t) {
                ApiResponseHandler.handleFailure(call, t, 
                    new ApiResponseHandler.ApiCallback<List<Maquinaria>>() {
                        @Override
                        public void onSuccess(List<Maquinaria> maquinarias) {}

                        @Override
                        public void onError(String error) {
                            callback.onError(error);
                        }
                    });
            }
        });
    }

    public interface MaquinariaCallback {
        void onSuccess(List<Maquinaria> maquinarias);
        void onError(String error);
    }
}
```

## 🔄 Modo Híbrido (API + SQLite Local)

Puedes mantener ambos servicios y elegir cuál usar:

```java
public class HybridMaquinariaService {
    private ApiMaquinariaService apiService;
    private MaquinariaService localService;
    private boolean useApi = true; // Cambiar según conexión

    public void getAllMaquinarias(MaquinariaCallback callback) {
        if (useApi && isOnline()) {
            // Usar API
            apiService.getAllMaquinarias(callback);
        } else {
            // Usar SQLite local
            localService.getAllMaquinarias(callback);
        }
    }
}
```

## 📱 Subida de Imágenes (Multipart)

Para subir fotos:

```java
// Preparar la imagen
File imageFile = new File(imagePath);
RequestBody requestBody = RequestBody.create(MediaType.parse("image/*"), imageFile);
MultipartBody.Part photoPart = MultipartBody.Part.createFormData("photo", imageFile.getName(), requestBody);

// Llamar a la API
MachlyApiService apiService = ApiClient.getApiService();
String token = sessionManager.getAuthTokenHeader();
Call<ApiResponse<Usuario>> call = apiService.uploadUserPhoto(token, userId, photoPart);
call.enqueue(...);
```

## ⚠️ Errores Comunes

1. **"No se encuentra el token"**: Asegúrate de guardar el token después del login
2. **"Connection timeout"**: Verifica tu conexión a internet
3. **"401 Unauthorized"**: El token expiró, necesitas hacer login nuevamente
4. **"ApiClient no inicializado"**: Llama a `ApiClient.init(context)` primero

## 🎯 Próximos Pasos

1. ✅ Reemplazar `AuthService` por `ApiAuthService` en LoginActivity
2. ✅ Crear `ApiMaquinariaService` similar a `ApiAuthService`
3. ✅ Crear `ApiReservaService` para reservas
4. ✅ Actualizar todas las Activities para usar los nuevos servicios

¿Necesitas ayuda con algún paso específico?


