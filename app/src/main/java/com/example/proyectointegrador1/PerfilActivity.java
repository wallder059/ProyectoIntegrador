package com.example.proyectointegrador1;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyectointegrador1.adapters.MisPublicacionesAdapter;
import com.example.proyectointegrador1.models.Maquinaria;
import com.example.proyectointegrador1.models.Usuario;
import com.example.proyectointegrador1.services.AuthService;
import com.example.proyectointegrador1.services.ApiAuthService;
import com.example.proyectointegrador1.api.ApiClient;
import com.example.proyectointegrador1.services.ApiMachineService;
import com.example.proyectointegrador1.utils.BottomBarHelper;
import com.example.proyectointegrador1.utils.ModelConverter;
import com.example.proyectointegrador1.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class PerfilActivity extends AppCompatActivity {

    private TextView nombreTextView;
    private TextView rolTextView;
    private TextView emailTextView;
    private TextView telefonoTextView;
    private TextView usuarioTextView;
    private TextView rolSectionTitle;
    private TextView rolSectionContent;
    private MaterialButton logoutButton;
    private MaterialButton historialReservasButton;
    private ImageView profileIcon;
    private TextView verificacionStatusTextView;
    private SwitchMaterial verComoClienteSwitch;
    private android.view.View prestadorOptionsCardView;
    private MaterialButton verificarPrestadoresButton;
    private MaterialButton cambiarAProveedorButton;

    private SessionManager sessionManager;
    private AuthService authService;
    private ApiAuthService apiAuthService;
    private ApiMachineService apiMachineService;
    private Usuario usuarioActual;
    
    private RecyclerView publicacionesRecyclerView;
    private TextView sinPublicacionesTextView;
    private android.view.View publicacionesCardView;
    private MisPublicacionesAdapter publicacionesAdapter;
    
    public static final int REQUEST_EDITAR_MAQUINARIA = 100;
    private static final int PICK_PROFILE_IMAGE_REQUEST = 200;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        // Inicializar servicios
        sessionManager = new SessionManager(this);
        authService = new AuthService(this);
        ApiClient.init(this); // Inicializar API Client
        apiAuthService = new ApiAuthService(this);
        apiMachineService = new ApiMachineService(this);
        usuarioActual = sessionManager.getCurrentUser();

        // Verificar sesión
        if (usuarioActual == null || !sessionManager.isLoggedIn()) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        // Inicializar vistas
        initViews();

        // Cargar información del usuario
        cargarInformacionUsuario();

        // Cargar publicaciones si es prestador
        if (sessionManager.isPrestador()) {
            cargarPublicaciones();
        }

        // Configurar botones
        setupLogoutButton();
        setupHistorialButton();

        // Configurar barra inferior de navegación
        BottomBarHelper.setupBottomBarNavigation(this, sessionManager, "PerfilActivity");
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargar datos del usuario para obtener estado actualizado
        if (usuarioActual != null && usuarioActual.getId() != null) {
            authService.refreshCurrentUser(new AuthService.AuthCallback() {
                @Override
                public void onSuccess(Usuario usuario) {
                    usuarioActual = usuario;
                    cargarInformacionUsuario();
                    if (sessionManager.isPrestador()) {
                        cargarPublicaciones();
                    }
                }

                @Override
                public void onError(String error) {
                    android.util.Log.e("PerfilActivity", "Error al recargar usuario: " + error);
                }
            });
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_EDITAR_MAQUINARIA && resultCode == RESULT_OK) {
            // Recargar publicaciones después de editar
            cargarPublicaciones();
        } else if (requestCode == PICK_PROFILE_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            // Imagen de perfil seleccionada
            Uri imagenUri = data.getData();
            guardarFotoPerfil(imagenUri);
        }
    }

    public void recargarPublicaciones() {
        cargarPublicaciones();
    }

    private void initViews() {
        nombreTextView = findViewById(R.id.nombreTextView);
        rolTextView = findViewById(R.id.rolTextView);
        emailTextView = findViewById(R.id.emailTextView);
        telefonoTextView = findViewById(R.id.telefonoTextView);
        usuarioTextView = findViewById(R.id.usuarioTextView);
        rolSectionTitle = findViewById(R.id.rolSectionTitle);
        rolSectionContent = findViewById(R.id.rolSectionContent);
        logoutButton = findViewById(R.id.logoutButton);
        historialReservasButton = findViewById(R.id.historialReservasButton);
        profileIcon = findViewById(R.id.profileIcon);
        verificacionStatusTextView = findViewById(R.id.verificacionStatusTextView);
        verComoClienteSwitch = findViewById(R.id.verComoClienteSwitch);
        prestadorOptionsCardView = findViewById(R.id.prestadorOptionsCardView);
        verificarPrestadoresButton = findViewById(R.id.verificarPrestadoresButton);
        cambiarAProveedorButton = findViewById(R.id.cambiarAProveedorButton);
        
        // Vistas para publicaciones del prestador
        publicacionesRecyclerView = findViewById(R.id.publicacionesRecyclerView);
        sinPublicacionesTextView = findViewById(R.id.sinPublicacionesTextView);
        publicacionesCardView = findViewById(R.id.publicacionesCardView);
        
        // Configurar click en foto de perfil
        if (profileIcon != null) {
            profileIcon.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    abrirSelectorImagen();
                }
            });
        }
        
        // Cargar foto de perfil si existe
        cargarFotoPerfil();
    }

    private void cargarInformacionUsuario() {
        if (usuarioActual == null) return;

        // Información básica
        nombreTextView.setText(usuarioActual.getNombre());
        emailTextView.setText(usuarioActual.getEmail());
        telefonoTextView.setText(usuarioActual.getTelefono() != null ? usuarioActual.getTelefono() : "No especificado");
        usuarioTextView.setText(usuarioActual.getUsuario());

        // Configurar según el rol
        if (sessionManager.isPrestador()) {
            // Prestador
            rolTextView.setText("Prestador de Maquinaria");
            rolSectionTitle.setText(getString(R.string.informacion_prestador));
            rolSectionContent.setText(getString(R.string.descripcion_prestador));
            // Ocultar botón de cambiar a proveedor
            if (cambiarAProveedorButton != null) {
                cambiarAProveedorButton.setVisibility(View.GONE);
            }
            // Mostrar sección de publicaciones
            if (publicacionesCardView != null) {
                publicacionesCardView.setVisibility(View.VISIBLE);
            }
            // Mostrar opciones de prestador (verificación y switch)
            if (prestadorOptionsCardView != null) {
                prestadorOptionsCardView.setVisibility(View.VISIBLE);
            }
            // Mostrar estado de verificación
            if (verificacionStatusTextView != null) {
                if (usuarioActual.isVerificado()) {
                    verificacionStatusTextView.setText("✓ Verificada");
                    verificacionStatusTextView.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark));
                } else {
                    verificacionStatusTextView.setText("No Verificada");
                    verificacionStatusTextView.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
                }
            }
            // Configurar switch de ver como cliente
            if (verComoClienteSwitch != null) {
                verComoClienteSwitch.setChecked(usuarioActual.isVerComoCliente() || sessionManager.isVerComoCliente());
                verComoClienteSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    actualizarVerComoCliente(isChecked);
                });
            }
            // Configurar botón de verificar prestadores
            if (verificarPrestadoresButton != null) {
                verificarPrestadoresButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent intent = new Intent(PerfilActivity.this, VerificarPrestadoresActivity.class);
                        startActivity(intent);
                    }
                });
            }
        } else {
            // Cliente (RENTER)
            rolTextView.setText("Cliente");
            rolSectionTitle.setText(getString(R.string.informacion_cliente));
            rolSectionContent.setText(getString(R.string.descripcion_cliente));
            // Mostrar botón para cambiar a proveedor
            if (cambiarAProveedorButton != null) {
                cambiarAProveedorButton.setVisibility(View.VISIBLE);
                cambiarAProveedorButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        mostrarDialogoCambiarAProveedor();
                    }
                });
            }
            // Ocultar sección de publicaciones
            if (publicacionesCardView != null) {
                publicacionesCardView.setVisibility(View.GONE);
            }
            // Ocultar opciones de prestador
            if (prestadorOptionsCardView != null) {
                prestadorOptionsCardView.setVisibility(View.GONE);
            }
        }
    }

    private void actualizarVerComoCliente(boolean activado) {
        if (usuarioActual == null || usuarioActual.getId() == null) return;
        
        authService.updateVerComoCliente(usuarioActual.getId(), activado, new AuthService.AuthCallback() {
            @Override
            public void onSuccess(Usuario usuario) {
                usuarioActual = usuario;
                sessionManager.setVerComoCliente(activado);
                Toast.makeText(PerfilActivity.this, 
                    activado ? "Ahora puedes ver y alquilar maquinaria como cliente" : "Modo prestador activado",
                    Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                // Revertir el switch si hay error
                if (verComoClienteSwitch != null) {
                    verComoClienteSwitch.setChecked(!activado);
                }
                Toast.makeText(PerfilActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cargarPublicaciones() {
        if (usuarioActual == null || usuarioActual.getId() == null) {
            android.util.Log.e("PerfilActivity", "Usuario actual o ID es null");
            return;
        }

        android.util.Log.d("PerfilActivity", "Cargando publicaciones para prestador ID: " + usuarioActual.getId());

        // Obtener máquinas del provider usando la API
        apiMachineService.getProviderMachines(new ApiMachineService.MachinesCallback() {
            @Override
            public void onSuccess(List<com.example.proyectointegrador1.api.models.dto.MachineDetailDto> machines) {
                // Convertir DTOs a modelos antiguos
                List<Maquinaria> maquinarias = ModelConverter.toMaquinariaList(machines);
                android.util.Log.d("PerfilActivity", "Publicaciones recibidas: " + (maquinarias != null ? maquinarias.size() : 0));
                
                if (publicacionesRecyclerView != null && sinPublicacionesTextView != null) {
                    if (maquinarias == null || maquinarias.isEmpty()) {
                        // No hay publicaciones
                        android.util.Log.d("PerfilActivity", "No hay publicaciones para mostrar");
                        publicacionesRecyclerView.setVisibility(View.GONE);
                        sinPublicacionesTextView.setVisibility(View.VISIBLE);
                        sinPublicacionesTextView.setText("No has publicado ninguna maquinaria aún");
                    } else {
                        // Hay publicaciones, mostrarlas
                        android.util.Log.d("PerfilActivity", "Mostrando " + maquinarias.size() + " publicaciones");
                        for (Maquinaria m : maquinarias) {
                            android.util.Log.d("PerfilActivity", "- Publicación: " + m.getNombre() + " (ID: " + m.getId() + ")");
                        }
                        
                        publicacionesRecyclerView.setVisibility(View.VISIBLE);
                        sinPublicacionesTextView.setVisibility(View.GONE);
                        
                        // Configurar RecyclerView vertical - siempre reconfigurar para asegurar que funcione
                        LinearLayoutManager layoutManager = new LinearLayoutManager(PerfilActivity.this);
                        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
                        layoutManager.setStackFromEnd(false);
                        publicacionesRecyclerView.setLayoutManager(layoutManager);
                        publicacionesRecyclerView.setHasFixedSize(false);
                        publicacionesRecyclerView.setNestedScrollingEnabled(false);
                        
                        // Actualizar o crear adapter
                        if (publicacionesAdapter == null) {
                            publicacionesAdapter = new MisPublicacionesAdapter(maquinarias, PerfilActivity.this);
                            publicacionesRecyclerView.setAdapter(publicacionesAdapter);
                        } else {
                            publicacionesAdapter.updateData(maquinarias);
                        }
                        
                        // Log para verificar que el adapter tiene los datos correctos
                        android.util.Log.d("PerfilActivity", "Adapter tiene " + publicacionesAdapter.getItemCount() + " items");
                        
                        // Forzar recálculo de layout
                        publicacionesRecyclerView.post(new Runnable() {
                            @Override
                            public void run() {
                                publicacionesRecyclerView.getAdapter().notifyDataSetChanged();
                                publicacionesRecyclerView.requestLayout();
                            }
                        });
                    }
                }
            }

            @Override
            public void onError(String error) {
                android.util.Log.e("PerfilActivity", "Error al cargar publicaciones: " + error);
                if (publicacionesRecyclerView != null && sinPublicacionesTextView != null) {
                    publicacionesRecyclerView.setVisibility(View.GONE);
                    sinPublicacionesTextView.setVisibility(View.VISIBLE);
                    sinPublicacionesTextView.setText("Error al cargar publicaciones: " + error);
                }
            }
        });
    }

    private void setupLogoutButton() {
        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarDialogoLogout();
            }
        });
    }

    private void setupHistorialButton() {
        historialReservasButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PerfilActivity.this, HistorialReservasActivity.class);
                startActivity(intent);
            }
        });
    }

    private void mostrarDialogoLogout() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.cerrar_sesion))
                .setMessage(getString(R.string.confirmar_cerrar_sesion))
                .setPositiveButton(getString(R.string.si), (dialog, which) -> {
                    cerrarSesion();
                })
                .setNegativeButton(getString(R.string.no), null)
                .show();
    }

    private void cerrarSesion() {
        // Cerrar sesión
        authService.logout();

        // Mostrar mensaje
        Toast.makeText(this, getString(R.string.sesion_cerrada), Toast.LENGTH_SHORT).show();

        // Redirigir a Login
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void mostrarDialogoCambiarAProveedor() {
        new AlertDialog.Builder(this)
                .setTitle("Convertirse en Proveedor")
                .setMessage("¿Deseas convertirte en proveedor? Podrás publicar maquinarias y recibir reservas. Esta acción actualizará tu perfil.")
                .setPositiveButton("Sí, convertirme", (dialog, which) -> {
                    cambiarAProveedor();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void cambiarAProveedor() {
        if (usuarioActual == null || usuarioActual.getId() == null) {
            Toast.makeText(this, "Error: No se pudo identificar al usuario", Toast.LENGTH_SHORT).show();
            return;
        }

        // Verificar si ya es proveedor
        if (sessionManager.isPrestador()) {
            Toast.makeText(this, "Ya eres un proveedor", Toast.LENGTH_SHORT).show();
            return;
        }

        // Mostrar diálogo de confirmación
        new AlertDialog.Builder(this)
            .setTitle("Convertirse en Proveedor")
            .setMessage("¿Estás seguro de que deseas convertirte en proveedor?\n\n" +
                       "Podrás publicar maquinarias y recibir reservas. Esta acción no se puede deshacer.")
            .setPositiveButton("Sí, convertirme", (dialog, which) -> {
                // Actualizar el rol usando el nuevo endpoint
                actualizarRolAProveedor();
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    private void actualizarRolAProveedor() {
        if (usuarioActual == null || usuarioActual.getId() == null) {
            Toast.makeText(this, "Error: No se pudo identificar al usuario", Toast.LENGTH_SHORT).show();
            return;
        }

        // Mostrar loading
        Toast.makeText(this, "Actualizando rol...", Toast.LENGTH_SHORT).show();

        // Usar ApiAuthService para actualizar el rol
        apiAuthService.updateUserRole(usuarioActual.getId(), Usuario.ROL_PROVIDER, new ApiAuthService.AuthCallback() {
            @Override
            public void onSuccess(Usuario usuario) {
                android.util.Log.d("PerfilActivity", "✓ Rol actualizado exitosamente a PROVIDER");
                
                // Actualizar el usuario actual
                usuarioActual = usuario;
                
                // Mostrar mensaje de éxito
                Toast.makeText(PerfilActivity.this, 
                    "¡Felicidades! Ahora eres un proveedor. Puedes publicar maquinarias.",
                    Toast.LENGTH_LONG).show();
                
                // Recargar la información del perfil para mostrar la interfaz de proveedor
                cargarInformacionUsuario();
                
                // Actualizar el bottom bar
                BottomBarHelper.setupBottomBarNavigation(PerfilActivity.this, sessionManager, "PerfilActivity");
                
                // Opcional: Redirigir a MainActivity para ver la nueva interfaz
                Handler handler = new Handler(Looper.getMainLooper());
                handler.postDelayed(() -> {
                    Intent intent = new Intent(PerfilActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                }, 1500); // Esperar 1.5 segundos para que el usuario vea el mensaje
            }

            @Override
            public void onError(String error) {
                android.util.Log.e("PerfilActivity", "Error al actualizar rol: " + error);
                Toast.makeText(PerfilActivity.this, 
                    "Error al convertirse en proveedor: " + error,
                    Toast.LENGTH_LONG).show();
            }
        });
    }

    private void abrirSelectorImagen() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Selecciona una imagen"), PICK_PROFILE_IMAGE_REQUEST);
    }

    private void guardarFotoPerfil(Uri imagenUri) {
        try {
            // Crear directorio de fotos de perfil si no existe
            File profileDir = new File(getFilesDir(), "profile_images");
            if (!profileDir.exists()) {
                profileDir.mkdirs();
            }

            // Crear nombre de archivo único basado en el ID del usuario
            String fileName = "profile_" + usuarioActual.getId() + ".jpg";
            File imageFile = new File(profileDir, fileName);

            // Leer y redimensionar la imagen
            InputStream inputStream = getContentResolver().openInputStream(imagenUri);
            if (inputStream == null) {
                Toast.makeText(this, "Error al leer la imagen", Toast.LENGTH_SHORT).show();
                return;
            }

            Bitmap originalBitmap = BitmapFactory.decodeStream(inputStream);
            inputStream.close();

            // Redimensionar a un tamaño razonable (300x300)
            Bitmap resizedBitmap = Bitmap.createScaledBitmap(originalBitmap, 300, 300, true);
            originalBitmap.recycle();

            // Guardar imagen
            FileOutputStream outputStream = new FileOutputStream(imageFile);
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream);
            outputStream.close();
            resizedBitmap.recycle();

            // Guardar la ruta en SharedPreferences
            sessionManager.saveProfileImagePath(imageFile.getAbsolutePath());

            // Mostrar la imagen
            cargarFotoPerfil();
            Toast.makeText(this, "Foto de perfil actualizada", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            android.util.Log.e("PerfilActivity", "Error guardando foto de perfil: " + e.getMessage(), e);
            Toast.makeText(this, "Error al guardar la foto", Toast.LENGTH_SHORT).show();
        }
    }

    private void cargarFotoPerfil() {
        if (profileIcon == null || usuarioActual == null) return;

        try {
            String fotoPath = sessionManager.getProfileImagePath();
            if (fotoPath != null && !fotoPath.isEmpty()) {
                File imageFile = new File(fotoPath);
                if (imageFile.exists()) {
                    Bitmap bitmap = BitmapFactory.decodeFile(fotoPath);
                    if (bitmap != null) {
                        profileIcon.setImageBitmap(bitmap);
                        profileIcon.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        return;
                    }
                }
            }
        } catch (Exception e) {
            android.util.Log.e("PerfilActivity", "Error cargando foto de perfil: " + e.getMessage(), e);
        }

        // Si no hay foto o hubo error, usar icono por defecto
        profileIcon.setImageResource(android.R.drawable.ic_menu_camera);
        profileIcon.setScaleType(ImageView.ScaleType.CENTER);
    }
}



