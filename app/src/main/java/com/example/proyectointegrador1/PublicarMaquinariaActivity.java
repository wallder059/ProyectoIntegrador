package com.example.proyectointegrador1;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.view.ViewGroup;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyectointegrador1.adapters.PlacaAdapter;
import com.example.proyectointegrador1.api.ApiClient;
import com.example.proyectointegrador1.api.models.dto.CreateMachineDto;
import com.example.proyectointegrador1.api.models.dto.CategoryDataDto;
import com.example.proyectointegrador1.api.models.dto.LocationDto;
import com.example.proyectointegrador1.models.Maquinaria;
import com.example.proyectointegrador1.models.Placa;
import com.example.proyectointegrador1.models.Usuario;
import com.example.proyectointegrador1.models.enums.MachineCategory;
import com.example.proyectointegrador1.services.ApiMachineService;
import com.example.proyectointegrador1.utils.PlacaTextRecognizer;
import com.example.proyectointegrador1.utils.SessionManager;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PublicarMaquinariaActivity extends AppCompatActivity {

    private TextInputEditText nombreEditText;
    private TextInputEditText descripcionEditText;
    private TextInputEditText precioEditText;
    private TextInputEditText ubicacionEditText;
    private TextInputEditText fechaInicioEditText;
    private TextInputEditText fechaFinEditText;
    private Spinner categoriaSpinner;
    private Spinner metodoPagoSpinner;
    private TextInputEditText areaEditText;
    private MaterialButton seleccionarAreaButton;
    private android.widget.LinearLayout areaLayout;
    private MaterialButton publicarButton;
    private ImageView imagenImageView;
    private MaterialButton seleccionarImagenButton;

    private ApiMachineService apiMachineService;
    private SessionManager sessionManager;
    private Usuario usuarioActual;
    private Uri imagenUri;
    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int CAMERA_REQUEST = 10;
    private Uri cameraImageUri;
    private static final int SELECT_LOCATION_REQUEST = 2;
    private static final int SELECT_AREA_REQUEST = 3;
    private double latitud = 0;
    private double longitud = 0;
    private double areaHectareas = 0;
    
    private Date fechaInicio;
    private Date fechaFin;
    private Calendar calendar;
    private SimpleDateFormat dateFormat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publicar_maquinaria);

        // Inicializar servicios
        sessionManager = new SessionManager(this);
        ApiClient.init(this); // Inicializar API Client
        apiMachineService = new ApiMachineService(this);
        usuarioActual = sessionManager.getCurrentUser();
        calendar = Calendar.getInstance();
        dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        // Verificar que sea prestador
        android.util.Log.d("PublicarMaquinaria", "=== onCreate - Verificación inicial ===");
        android.util.Log.d("PublicarMaquinaria", "Usuario actual: " + (usuarioActual != null ? usuarioActual.getEmail() : "null"));
        android.util.Log.d("PublicarMaquinaria", "Rol del usuario: " + (usuarioActual != null ? usuarioActual.getRol() : "null"));
        android.util.Log.d("PublicarMaquinaria", "Rol en SessionManager: " + sessionManager.getUserRole());
        android.util.Log.d("PublicarMaquinaria", "isPrestador(): " + sessionManager.isPrestador());
        android.util.Log.d("PublicarMaquinaria", "ROL_PROVIDER constante: " + Usuario.ROL_PROVIDER);
        android.util.Log.d("PublicarMaquinaria", "ROL_PRESTADOR constante: " + Usuario.ROL_PRESTADOR);
        
        // Verificar si es proveedor (usando ambos métodos para compatibilidad)
        boolean esProveedor = sessionManager.isPrestador() || 
                             (usuarioActual != null && Usuario.ROL_PROVIDER.equals(usuarioActual.getRol()));
        
        if (usuarioActual == null || !esProveedor) {
            android.util.Log.w("PublicarMaquinaria", "⚠ Acceso denegado - No es proveedor");
            Toast.makeText(this, 
                "Solo los proveedores pueden publicar maquinarias.\n" +
                "Tu rol actual: " + (usuarioActual != null ? usuarioActual.getRol() : "desconocido") + "\n" +
                "Si acabas de convertirte en proveedor, cierra sesión y vuelve a iniciar sesión.", 
                Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Inicializar vistas
        initViews();

        // Configurar spinners
        setupSpinners();

        // Configurar método de pago
        setupMetodoPago();

        // Configurar botón de imagen
        setupImagenButton();

        // Configurar botón de ubicación
        setupUbicacionButton();

        // Configurar campos de fecha
        setupFechas();

        // Configurar botón
        setupButton();
    }

    private void initViews() {
        nombreEditText = findViewById(R.id.nombreEditText);
        descripcionEditText = findViewById(R.id.descripcionEditText);
        precioEditText = findViewById(R.id.precioEditText);
        ubicacionEditText = findViewById(R.id.ubicacionEditText);
        fechaInicioEditText = findViewById(R.id.fechaInicioEditText);
        fechaFinEditText = findViewById(R.id.fechaFinEditText);
        categoriaSpinner = findViewById(R.id.categoriaSpinner);
        metodoPagoSpinner = findViewById(R.id.metodoPagoSpinner);
        areaEditText = findViewById(R.id.areaEditText);
        seleccionarAreaButton = findViewById(R.id.seleccionarAreaButton);
        areaLayout = findViewById(R.id.areaLayout);
        publicarButton = findViewById(R.id.publicarButton);
        imagenImageView = findViewById(R.id.imagenImageView);
        seleccionarImagenButton = findViewById(R.id.seleccionarImagenButton);
    }

    private void setupSpinners() {
        // Spinner de categorías
        String[] categorias = {
            Maquinaria.CATEGORIA_SEMILLAS,
            Maquinaria.CATEGORIA_CANA,
            Maquinaria.CATEGORIA_SERVICIO
        };
        ArrayAdapter<String> categoriaAdapter = new ArrayAdapter<String>(this, 
            android.R.layout.simple_spinner_item, categorias) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setTextColor(ContextCompat.getColor(getContext(), R.color.black));
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setTextColor(ContextCompat.getColor(getContext(), R.color.black));
                return view;
            }
        };
        categoriaAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categoriaSpinner.setAdapter(categoriaAdapter);

        // Spinner de método de pago
        String[] metodosPago = {
            "Por Días",
            "Por Hectáreas Trabajadas",
            "Precio Fijo"
        };
        ArrayAdapter<String> metodoPagoAdapter = new ArrayAdapter<String>(this,
            android.R.layout.simple_spinner_item, metodosPago) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setTextColor(ContextCompat.getColor(getContext(), R.color.black));
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setTextColor(ContextCompat.getColor(getContext(), R.color.black));
                return view;
            }
        };
        metodoPagoAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        metodoPagoSpinner.setAdapter(metodoPagoAdapter);
    }

    private void setupMetodoPago() {
        metodoPagoSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Si es "Por Hectáreas Trabajadas" (posición 1), mostrar layout de área
                if (position == 1) {
                    areaLayout.setVisibility(View.VISIBLE);
                } else {
                    areaLayout.setVisibility(View.GONE);
                    areaHectareas = 0;
                    areaEditText.setText("");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                areaLayout.setVisibility(View.GONE);
            }
        });

        // Configurar botón de seleccionar área
        seleccionarAreaButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirSeleccionarArea();
            }
        });
    }

    private void abrirSeleccionarArea() {
        Intent intent = new Intent(this, SeleccionarAreaActivity.class);
        startActivityForResult(intent, SELECT_AREA_REQUEST);
    }

    /**
     * Copia la imagen desde la URI a un directorio interno de la app para que sea persistente
     */
    private String copiarImagenAInterno(Uri imagenUri, String maquinariaId) {
        try {
            // Crear directorio de imágenes si no existe
            File imagesDir = new File(getFilesDir(), "maquinarias_images");
            if (!imagesDir.exists()) {
                imagesDir.mkdirs();
            }

            // Crear nombre de archivo único
            String fileName = "maquinaria_" + maquinariaId + "_" + System.currentTimeMillis() + ".jpg";
            File imageFile = new File(imagesDir, fileName);

            // Leer la imagen desde la URI
            InputStream inputStream = getContentResolver().openInputStream(imagenUri);
            if (inputStream == null) {
                return null;
            }

            // Copiar a archivo interno
            FileOutputStream outputStream = new FileOutputStream(imageFile);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.close();
            inputStream.close();

            // Retornar la ruta absoluta del archivo
            return imageFile.getAbsolutePath();
        } catch (IOException e) {
            android.util.Log.e("PublicarMaquinaria", "Error copiando imagen: " + e.getMessage(), e);
            return null;
        }
    }

    private void setupImagenButton() {
        seleccionarImagenButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirSelectorImagen();
            }
        });
    }
    
    private void mostrarImagen(Uri uri) {
        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
            imagenImageView.setImageBitmap(bitmap);
            seleccionarImagenButton.setVisibility(View.GONE);
            Toast.makeText(this, getString(R.string.imagen_seleccionada), Toast.LENGTH_SHORT).show();
            android.util.Log.d("PublicarMaquinaria", "Imagen cargada desde URI: " + uri);
        } catch (IOException e) {
            android.util.Log.e("PublicarMaquinaria", "Error al cargar la imagen: " + e.getMessage(), e);
            Toast.makeText(this, "Error al cargar la imagen", Toast.LENGTH_SHORT).show();
        }
    }

    private void abrirSelectorImagen() {
        // Mostrar diálogo para elegir entre cámara o galería
        CharSequence[] options = {"Tomar Foto", "Elegir de Galería", "Cancelar"};
        new AlertDialog.Builder(this)
            .setTitle("Seleccionar Imagen")
            .setItems(options, (dialog, which) -> {
                if (which == 0) {
                    // Tomar foto con la cámara
                    abrirCamara();
                } else if (which == 1) {
                    // Elegir de galería
                    abrirGaleria();
                }
            })
            .show();
    }
    
    private void abrirCamara() {
        try {
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
                // Crear un archivo para guardar la imagen
                android.content.ContentValues values = new android.content.ContentValues();
                values.put(MediaStore.Images.Media.TITLE, "MachinePhoto_" + System.currentTimeMillis());
                values.put(MediaStore.Images.Media.DESCRIPTION, "Foto de maquinaria");
                
                cameraImageUri = getContentResolver().insert(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                
                if (cameraImageUri != null) {
                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri);
                    startActivityForResult(takePictureIntent, CAMERA_REQUEST);
                } else {
                    Toast.makeText(this, "Error al crear archivo para la foto", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "No se encontró una aplicación de cámara", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            android.util.Log.e("PublicarMaquinaria", "Error abriendo cámara: " + e.getMessage(), e);
            Toast.makeText(this, "Error al abrir la cámara: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void abrirGaleria() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Selecciona una imagen"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            // Imagen seleccionada de la galería
            imagenUri = data.getData();
            mostrarImagen(imagenUri);
        } else if (requestCode == CAMERA_REQUEST && resultCode == RESULT_OK) {
            // Foto tomada con la cámara
            if (cameraImageUri != null) {
                imagenUri = cameraImageUri;
                mostrarImagen(imagenUri);
            } else if (data != null && data.getExtras() != null) {
                // Si no se guardó en URI, obtener el thumbnail
                Bitmap thumbnail = (Bitmap) data.getExtras().get("data");
                if (thumbnail != null) {
                    imagenImageView.setImageBitmap(thumbnail);
                    seleccionarImagenButton.setVisibility(View.GONE);
                    // Guardar el thumbnail como URI temporal
                    try {
                        String path = MediaStore.Images.Media.insertImage(
                            getContentResolver(), thumbnail, 
                            "MachinePhoto_" + System.currentTimeMillis(), null);
                        if (path != null) {
                            imagenUri = Uri.parse(path);
                        } else {
                            Toast.makeText(this, "Error al guardar la foto", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        android.util.Log.e("PublicarMaquinaria", "Error guardando foto: " + e.getMessage(), e);
                        Toast.makeText(this, "Error al guardar la foto", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        } else if (requestCode == SELECT_LOCATION_REQUEST && resultCode == RESULT_OK && data != null) {
            // Ubicación seleccionada
            String direccion = data.getStringExtra("UBICACION");
            latitud = data.getDoubleExtra("LATITUD", 0);
            longitud = data.getDoubleExtra("LONGITUD", 0);
            
            if (direccion != null && !direccion.isEmpty()) {
                ubicacionEditText.setText(direccion);
                Toast.makeText(this, getString(R.string.ubicacion_seleccionada), Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == SELECT_AREA_REQUEST && resultCode == RESULT_OK && data != null) {
            // Área seleccionada
            areaHectareas = data.getDoubleExtra("AREA_HECTAREAS", 0);
            double areaM2 = data.getDoubleExtra("AREA_M2", 0);
            
            if (areaHectareas > 0) {
                areaEditText.setText(String.format(Locale.getDefault(), 
                    "%.4f hectáreas (%.2f m²)", areaHectareas, areaM2));
                Toast.makeText(this, "Área seleccionada: " + String.format(Locale.getDefault(), 
                    "%.4f hectáreas", areaHectareas), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void setupUbicacionButton() {
        // Hacer el campo de ubicación clickeable
        ubicacionEditText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirMapa();
            }
        });

        // Botón para seleccionar ubicación
        MaterialButton seleccionarUbicacionButton = findViewById(R.id.seleccionarUbicacionButton);
        seleccionarUbicacionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirMapa();
            }
        });
    }

    private void abrirMapa() {
        Intent intent = new Intent(this, SeleccionarUbicacionActivity.class);
        startActivityForResult(intent, SELECT_LOCATION_REQUEST);
    }

    private void setupFechas() {
        // Configurar fecha de inicio
        fechaInicioEditText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarDatePickerInicio();
            }
        });

        // Configurar fecha de fin
        fechaFinEditText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarDatePickerFin();
            }
        });
    }

    private void mostrarDatePickerInicio() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    fechaInicio = calendar.getTime();
                    fechaInicioEditText.setText(dateFormat.format(fechaInicio));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void mostrarDatePickerFin() {
        Calendar minDate = Calendar.getInstance();
        if (fechaInicio != null) {
            minDate.setTime(fechaInicio);
            minDate.add(Calendar.DAY_OF_MONTH, 1);
        }

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    fechaFin = calendar.getTime();
                    fechaFinEditText.setText(dateFormat.format(fechaFin));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        if (fechaInicio != null) {
            minDate.setTime(fechaInicio);
            minDate.add(Calendar.DAY_OF_MONTH, 1);
            datePickerDialog.getDatePicker().setMinDate(minDate.getTimeInMillis());
        } else {
            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        }
        datePickerDialog.show();
    }

    private void setupButton() {
        publicarButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                publicarMaquinaria();
            }
        });
    }


    private void publicarMaquinaria() {
        // Validar campos
        String nombre = nombreEditText.getText().toString().trim();
        String descripcion = descripcionEditText.getText().toString().trim();
        String precioStr = precioEditText.getText().toString().trim();
        String ubicacion = ubicacionEditText.getText().toString().trim();
        
        if (categoriaSpinner.getSelectedItem() == null) {
            Toast.makeText(this, "Por favor seleccione una categoría", Toast.LENGTH_SHORT).show();
            return;
        }
        String categoria = categoriaSpinner.getSelectedItem().toString();

        // Validar campos obligatorios con mensajes específicos
        if (nombre.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese el nombre de la maquinaria", Toast.LENGTH_SHORT).show();
            nombreEditText.requestFocus();
            return;
        }
        
        // Validar longitud del título (backend requiere mínimo 5, máximo 100 caracteres)
        if (nombre.length() < 5) {
            Toast.makeText(this, "El nombre debe tener al menos 5 caracteres", Toast.LENGTH_SHORT).show();
            nombreEditText.requestFocus();
            return;
        }
        
        if (nombre.length() > 100) {
            Toast.makeText(this, "El nombre no puede tener más de 100 caracteres", Toast.LENGTH_SHORT).show();
            nombreEditText.requestFocus();
            return;
        }
        
        if (descripcion.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese una descripción", Toast.LENGTH_SHORT).show();
            descripcionEditText.requestFocus();
            return;
        }
        
        // Validar longitud de la descripción (backend requiere mínimo 10, máximo 500 caracteres)
        if (descripcion.length() < 10) {
            Toast.makeText(this, "La descripción debe tener al menos 10 caracteres", Toast.LENGTH_SHORT).show();
            descripcionEditText.requestFocus();
            return;
        }
        
        if (descripcion.length() > 500) {
            Toast.makeText(this, "La descripción no puede tener más de 500 caracteres", Toast.LENGTH_SHORT).show();
            descripcionEditText.requestFocus();
            return;
        }
        
        if (precioStr.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese el precio", Toast.LENGTH_SHORT).show();
            precioEditText.requestFocus();
            return;
        }
        
        if (ubicacion.isEmpty()) {
            Toast.makeText(this, getString(R.string.selecciona_ubicacion_primero), Toast.LENGTH_SHORT).show();
            return;
        }

        // Validar fechas
        if (fechaInicio == null || fechaFin == null) {
            Toast.makeText(this, "Por favor seleccione las fechas de disponibilidad", Toast.LENGTH_SHORT).show();
            return;
        }

        if (fechaFin.before(fechaInicio) || fechaFin.equals(fechaInicio)) {
            Toast.makeText(this, "La fecha de entrega debe ser posterior a la fecha de inicio", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validar que se haya seleccionado una ubicación en el mapa con coordenadas válidas
        if (latitud == 0 && longitud == 0) {
            Toast.makeText(this, "Por favor seleccione la ubicación en el mapa (haciendo clic en el botón 'Seleccionar Ubicación')", Toast.LENGTH_LONG).show();
            return;
        }
        
        // Validar que las coordenadas sean razonables (no 0,0 exactamente a menos que sea intencional)
        if (Math.abs(latitud) < 0.0001 && Math.abs(longitud) < 0.0001) {
            Toast.makeText(this, "Por favor seleccione una ubicación válida en el mapa", Toast.LENGTH_SHORT).show();
            return;
        }

        // Obtener método de pago seleccionado
        int metodoPagoIndex = metodoPagoSpinner.getSelectedItemPosition();
        String metodoPago;
        switch (metodoPagoIndex) {
            case 0:
                metodoPago = Maquinaria.METODO_POR_DIAS;
                break;
            case 1:
                metodoPago = Maquinaria.METODO_POR_HECTAREAS;
                // Validar que se haya seleccionado un área si el método es por hectáreas
                if (areaHectareas <= 0) {
                    Toast.makeText(this, "Por favor seleccione el área en el mapa", Toast.LENGTH_SHORT).show();
                    return;
                }
                break;
            case 2:
                metodoPago = Maquinaria.METODO_FIJO;
                break;
            default:
                metodoPago = Maquinaria.METODO_POR_DIAS;
        }

        // Validar precio
        double precio;
        try {
            precio = Double.parseDouble(precioStr);
            if (precio <= 0) {
                Toast.makeText(this, getString(R.string.precio_invalido), Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, getString(R.string.precio_invalido), Toast.LENGTH_SHORT).show();
            return;
        }

        // Nota: Ya no creamos un objeto Maquinaria local porque usamos directamente CreateMachineDto

        // Nota: La imagen se sube después de crear la máquina usando uploadMachinePhotos()
        // Las fechas se bloquean después usando blockDates()

        // Verificar autenticación antes de publicar
        String token = sessionManager.getAuthToken();
        if (token == null || token.isEmpty()) {
            Toast.makeText(this, "Error: No hay sesión activa. Por favor inicia sesión nuevamente.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }
        
        // Verificar rol en sesión local primero (más confiable que el token)
        String userRole = sessionManager.getUserRole();
        android.util.Log.d("PublicarMaquinaria", "=== Verificación de permisos ===");
        android.util.Log.d("PublicarMaquinaria", "Rol en SessionManager: " + userRole);
        android.util.Log.d("PublicarMaquinaria", "isPrestador(): " + sessionManager.isPrestador());
        
        if (!sessionManager.isPrestador()) {
            android.util.Log.w("PublicarMaquinaria", "⚠ Usuario no es prestador según SessionManager");
            android.util.Log.w("PublicarMaquinaria", "⚠ Rol actual: " + userRole);
            android.util.Log.w("PublicarMaquinaria", "⚠ ROL_PROVIDER esperado: " + Usuario.ROL_PROVIDER);
            
            // Verificar si el backend dice que es proveedor pero la sesión local no
            Toast.makeText(this, 
                "No tienes permisos para publicar. Tu rol actual es: " + 
                (userRole != null ? userRole : "desconocido") + 
                ". Si acabas de convertirte en proveedor, por favor cierra sesión y vuelve a iniciar sesión.", 
                Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        
        // Verificar que el token tenga el rol correcto también
        com.example.proyectointegrador1.utils.JwtUtils.TokenInfo tokenInfo = 
            com.example.proyectointegrador1.utils.JwtUtils.getTokenInfo(token);
        if (tokenInfo != null) {
            android.util.Log.d("PublicarMaquinaria", "=== INFORMACIÓN DEL TOKEN ===");
            android.util.Log.d("PublicarMaquinaria", "Token info - UserId: " + tokenInfo.userId);
            android.util.Log.d("PublicarMaquinaria", "Token info - Email: " + tokenInfo.email);
            android.util.Log.d("PublicarMaquinaria", "Token info - Role: " + tokenInfo.role);
            android.util.Log.d("PublicarMaquinaria", "Token info - Valid: " + tokenInfo.isValid);
            if (tokenInfo.fullPayload != null) {
                android.util.Log.d("PublicarMaquinaria", "Token payload completo: " + tokenInfo.fullPayload.toString());
            }
            
            // Normalizar el rol del token (puede venir como "PROVIDER", "Provider", "1", etc.)
            String tokenRole = tokenInfo.role;
            boolean tieneRolProvider = false;
            
            if (tokenRole != null) {
                tokenRole = tokenRole.toUpperCase();
                tieneRolProvider = tokenRole.equals("PROVIDER") || tokenRole.equals("1") || 
                                  tokenRole.equals("PROVIDER") || tokenRole.equals("\"PROVIDER\"");
                android.util.Log.d("PublicarMaquinaria", "Rol normalizado: '" + tokenRole + "', es PROVIDER: " + tieneRolProvider);
            } else {
                android.util.Log.w("PublicarMaquinaria", "⚠ El rol del token es NULL");
            }
            
            if (!tieneRolProvider) {
                android.util.Log.w("PublicarMaquinaria", "⚠⚠⚠ ADVERTENCIA: El token tiene rol: '" + tokenInfo.role + "'");
                android.util.Log.w("PublicarMaquinaria", "⚠ Pero SessionManager dice que es prestador: " + sessionManager.isPrestador());
                
                // Si SessionManager dice que es prestador pero el token no tiene el rol, 
                // intentar de todos modos. El backend validará y si realmente no tiene el rol,
                // retornará un 403. Algunos backends validan el rol desde la BD, no solo del token.
                if (sessionManager.isPrestador()) {
                    android.util.Log.w("PublicarMaquinaria", "⚠ Continuando de todos modos porque SessionManager confirma que es prestador.");
                    android.util.Log.w("PublicarMaquinaria", "⚠ Si el backend retorna 403, entonces sí necesitarás cerrar sesión.");
                    // Continuar con la publicación - el backend puede validar el rol desde la BD
                } else {
                    // SessionManager también dice que no es prestador - entonces sí hay un problema
                    android.util.Log.e("PublicarMaquinaria", "❌ ERROR: Ni el token ni SessionManager confirman que es prestador.");
                    Toast.makeText(this, 
                        "No tienes permisos para publicar. Tu rol actual es: " + 
                        (tokenInfo.role != null ? tokenInfo.role : "desconocido") + 
                        ". Si acabas de convertirte en proveedor, por favor cierra sesión y vuelve a iniciar sesión.", 
                        Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
            } else {
                android.util.Log.d("PublicarMaquinaria", "✓ Token tiene rol PROVIDER - puede continuar");
            }
        } else {
            android.util.Log.w("PublicarMaquinaria", "⚠ No se pudo obtener información del token");
            // Continuar de todos modos si SessionManager dice que es prestador
            // Puede ser un problema de decodificación del token pero el backend puede aceptarlo
        }
        
        // Verificar rol en sesión local también
        if (!sessionManager.isPrestador()) {
            android.util.Log.w("PublicarMaquinaria", "⚠ Usuario no es prestador según SessionManager");
            Toast.makeText(this, "Solo los proveedores pueden publicar. Verifica que tu rol sea correcto.", Toast.LENGTH_LONG).show();
            return;
        }

        // Deshabilitar botón mientras se guarda
        publicarButton.setEnabled(false);
        publicarButton.setText("Publicando...");

        // Convertir categoría string a enum
        MachineCategory categoryEnum;
        // El spinner tiene valores: "SEMILLAS", "CAÑA", "SERVICIO"
        // El enum tiene: "Semillas", "Caña", "Servicios"
        android.util.Log.d("PublicarMaquinaria", "Categoría seleccionada del spinner: '" + categoria + "'");
        
        if (Maquinaria.CATEGORIA_SEMILLAS.equals(categoria) || "SEMILLAS".equalsIgnoreCase(categoria)) {
            categoryEnum = MachineCategory.Semillas;
            android.util.Log.d("PublicarMaquinaria", "✓ Categoría convertida a: Semillas");
        } else if (Maquinaria.CATEGORIA_CANA.equals(categoria) || "CAÑA".equalsIgnoreCase(categoria)) {
            categoryEnum = MachineCategory.Caña;
            android.util.Log.d("PublicarMaquinaria", "✓ Categoría convertida a: Caña");
        } else if (Maquinaria.CATEGORIA_SERVICIO.equals(categoria) || 
                   "SERVICIO".equalsIgnoreCase(categoria) || 
                   "SERVICIOS".equalsIgnoreCase(categoria)) {
            categoryEnum = MachineCategory.Servicios;
            android.util.Log.d("PublicarMaquinaria", "✓ Categoría convertida a: Servicios");
        } else {
            // Intentar con valueOf directamente
            try {
                categoryEnum = MachineCategory.valueOf(categoria);
                android.util.Log.d("PublicarMaquinaria", "✓ Categoría encontrada con valueOf: " + categoryEnum);
            } catch (IllegalArgumentException e) {
                android.util.Log.w("PublicarMaquinaria", "⚠ Categoría no reconocida: '" + categoria + "', usando Servicios por defecto");
                categoryEnum = MachineCategory.Servicios; // Por defecto
            }
        }

        // Crear CategoryDataDto - solo estos campos se envían al backend
        CategoryDataDto categoryData = new CategoryDataDto();
        categoryData.setTarifaBase(BigDecimal.valueOf(precio));
        categoryData.setWithOperator(false); // Por defecto sin operador
        
        // Configurar hectareas, toneladas o kilometros según el método de pago
        if (Maquinaria.METODO_POR_HECTAREAS.equals(metodoPago) && areaHectareas > 0) {
            categoryData.setHectareas(areaHectareas);
            android.util.Log.d("PublicarMaquinaria", "  → Hectáreas: " + areaHectareas);
        }
        // toneladas y kilometros quedan en 0 (null) por defecto
        
        android.util.Log.d("PublicarMaquinaria", "Configurando CategoryData - Tarifa base: " + precio);

        // Crear LocationDto
        LocationDto location = new LocationDto();
        location.setLatitude(latitud);
        location.setLongitude(longitud);
        
        android.util.Log.d("PublicarMaquinaria", "Ubicación - Lat: " + latitud + ", Lng: " + longitud);

        // Crear CreateMachineDto - SOLO estos campos se envían al backend:
        // title, description, category, categoryData, location
        CreateMachineDto createMachineDto = new CreateMachineDto();
        createMachineDto.setTitle(nombre);
        createMachineDto.setDescription(descripcion);
        createMachineDto.setCategory(categoryEnum);
        createMachineDto.setCategoryData(categoryData);
        createMachineDto.setLocation(location);
        
        // Log del DTO completo
        android.util.Log.d("PublicarMaquinaria", "=== DTO para crear máquina ===");
        android.util.Log.d("PublicarMaquinaria", "Title: " + createMachineDto.getTitle());
        android.util.Log.d("PublicarMaquinaria", "Description: " + createMachineDto.getDescription());
        android.util.Log.d("PublicarMaquinaria", "Category: " + createMachineDto.getCategory());
        android.util.Log.d("PublicarMaquinaria", "Location: lat=" + createMachineDto.getLocation().getLatitude() + 
                ", lng=" + createMachineDto.getLocation().getLongitude());
        if (createMachineDto.getCategoryData() != null) {
            android.util.Log.d("PublicarMaquinaria", "CategoryData - TarifaBase: " + 
                    createMachineDto.getCategoryData().getTarifaBase() + 
                    ", Hectareas: " + createMachineDto.getCategoryData().getHectareas());
        }
        android.util.Log.d("PublicarMaquinaria", "===============================");

        // Crear la máquina (solo envía: title, description, category, categoryData, location)
        apiMachineService.createProviderMachine(createMachineDto, new ApiMachineService.MachineCallback() {
            @Override
            public void onSuccess(com.example.proyectointegrador1.api.models.dto.MachineDetailDto machineDto) {
                String machineId = machineDto.getId();
                android.util.Log.d("PublicarMaquinaria", "✓ Máquina creada exitosamente. ID: " + machineId);
                
                // NOTA: NO bloqueamos las fechas porque el backend tiene un bug:
                // Cuando hay fechas "blocked" en el calendario, el backend las trata como ocupadas
                // y rechaza todas las reservas que se solapen con ellas.
                // 
                // SOLUCIÓN TEMPORAL: No usar blockDates. Esto permitirá que los clientes 
                // reserven cualquier fecha. El backend debe ser arreglado para distinguir
                // entre fechas "blocked" (disponibles) y "reserved" (ocupadas).
                //
                // Código comentado hasta que el backend sea arreglado:
                // if (fechaInicio != null && fechaFin != null && machineId != null) {
                //     bloquearFechasMaquinaria(machineId);
                // }
                
                android.util.Log.d("PublicarMaquinaria", "⚠ NO se bloquean fechas debido a bug conocido en el backend");
                
                // Si hay imagen, subirla después y esperar a que termine antes de cerrar la actividad
                if (imagenUri != null && machineId != null) {
                    android.util.Log.d("PublicarMaquinaria", "Hay imagen seleccionada, subiendo foto...");
                    subirFotoMaquinaria(machineId, imagenUri, new Runnable() {
                        @Override
                        public void run() {
                            // Este callback se ejecuta después de que la foto se suba exitosamente
                            android.util.Log.d("PublicarMaquinaria", "Foto subida, cerrando actividad...");
                            cerrarActividadExitosamente();
                        }
                    });
                } else {
                    android.util.Log.d("PublicarMaquinaria", "No hay imagen seleccionada, cerrando actividad...");
                    // Si no hay imagen, cerrar inmediatamente
                    cerrarActividadExitosamente();
                }
            }

            @Override
            public void onError(String error) {
                // Si el error es 403 (sin permisos), mostrar diálogo especial
                if (error != null && (error.contains("403") || error.contains("permisos") || 
                    error.contains("Forbidden") || error.contains("PROVEEDOR"))) {
                    // Mostrar diálogo explicando que necesita cerrar sesión
                    new AlertDialog.Builder(PublicarMaquinariaActivity.this)
                        .setTitle("Token desactualizado")
                        .setMessage("Tu token de autenticación no tiene el rol de PROVEEDOR.\n\n" +
                                   "Esto puede pasar si:\n" +
                                   "• Te registraste como proveedor pero el token no se actualizó correctamente\n" +
                                   "• Tu sesión expiró\n\n" +
                                   "Por favor cierra sesión y vuelve a iniciar sesión para obtener un nuevo token con el rol correcto.\n\n" +
                                   "¿Deseas cerrar sesión ahora?")
                        .setPositiveButton("Cerrar sesión", (dialog, which) -> {
                            sessionManager.logout();
                            Intent intent = new Intent(PublicarMaquinariaActivity.this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        })
                        .setNegativeButton("Cancelar", (dialog, which) -> {
                            // Solo cerrar la actividad, mantener la sesión
                        })
                        .setCancelable(false)
                        .show();
                } else {
                    // Otro tipo de error, mostrar toast normal
                    Toast.makeText(PublicarMaquinariaActivity.this, 
                        getString(R.string.error_publicar) + ": " + error, Toast.LENGTH_LONG).show();
                }
                publicarButton.setEnabled(true);
                publicarButton.setText(getString(R.string.publicar));
            }
        });
    }

    private void subirFotoMaquinaria(String machineId, Uri imagenUri, Runnable onSuccessCallback) {
        try {
            android.util.Log.d("PublicarMaquinaria", "=== Iniciando subida de foto ===");
            android.util.Log.d("PublicarMaquinaria", "Machine ID: " + machineId);
            android.util.Log.d("PublicarMaquinaria", "Image URI: " + imagenUri);
            
            // VERIFICAR ROL ANTES DE SUBIR LA FOTO
            android.util.Log.d("PublicarMaquinaria", "=== Verificación de rol antes de subir foto ===");
            String userRole = sessionManager.getUserRole();
            boolean isProvider = sessionManager.isPrestador();
            android.util.Log.d("PublicarMaquinaria", "Rol en SessionManager: " + userRole);
            android.util.Log.d("PublicarMaquinaria", "isPrestador(): " + isProvider);
            
            // Verificar token también
            String token = sessionManager.getAuthToken();
            if (token != null) {
                com.example.proyectointegrador1.utils.JwtUtils.TokenInfo tokenInfo = 
                    com.example.proyectointegrador1.utils.JwtUtils.getTokenInfo(token);
                if (tokenInfo != null) {
                    android.util.Log.d("PublicarMaquinaria", "Rol en token: " + tokenInfo.role);
                    if (tokenInfo.role == null || 
                        (!tokenInfo.role.toUpperCase().equals("PROVIDER") && 
                         !tokenInfo.role.equals("1"))) {
                        android.util.Log.e("PublicarMaquinaria", "❌ ERROR: El token NO tiene rol PROVIDER");
                        android.util.Log.e("PublicarMaquinaria", "   Rol del token: " + tokenInfo.role);
                        android.util.Log.e("PublicarMaquinaria", "   Esto causará un error 403 o 500 al subir la foto");
                        
                        Toast.makeText(PublicarMaquinariaActivity.this, 
                            "Error: Tu token no tiene rol de PROVEEDOR.\n" +
                            "Por favor cierra sesión y vuelve a iniciar sesión.", 
                            Toast.LENGTH_LONG).show();
                        
                        if (onSuccessCallback != null) {
                            onSuccessCallback.run();
                        }
                        return;
                    }
                } else {
                    android.util.Log.w("PublicarMaquinaria", "⚠ No se pudo obtener información del token");
                }
            }
            
            if (!isProvider) {
                android.util.Log.e("PublicarMaquinaria", "❌ ERROR: Usuario no es prestador según SessionManager");
                Toast.makeText(PublicarMaquinariaActivity.this, 
                    "Error: No tienes rol de PROVEEDOR.\n" +
                    "No puedes subir fotos de máquinas.", 
                    Toast.LENGTH_LONG).show();
                
                if (onSuccessCallback != null) {
                    onSuccessCallback.run();
                }
                return;
            }
            
            android.util.Log.d("PublicarMaquinaria", "✓ Verificación de rol pasada - continuando con subida de foto");
            
            // Leer la imagen desde la URI del celular
            InputStream inputStream = getContentResolver().openInputStream(imagenUri);
            if (inputStream == null) {
                android.util.Log.e("PublicarMaquinaria", "Error: No se pudo abrir el InputStream de la imagen");
                Toast.makeText(this, "Error: No se pudo leer la imagen", Toast.LENGTH_SHORT).show();
                // Si falla leer la imagen, cerrar de todos modos
                if (onSuccessCallback != null) {
                    onSuccessCallback.run();
                }
                return;
            }
            
            // Leer todos los bytes de la imagen correctamente
            // NO usar available() porque no garantiza el tamaño total del archivo
            java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
            byte[] temp = new byte[4096];
            int bytesRead;
            int totalBytes = 0;
            
            while ((bytesRead = inputStream.read(temp)) != -1) {
                buffer.write(temp, 0, bytesRead);
                totalBytes += bytesRead;
            }
            inputStream.close();
            
            byte[] bytes = buffer.toByteArray();
            android.util.Log.d("PublicarMaquinaria", "Imagen leída: " + totalBytes + " bytes");
            
            if (bytes.length <= 0) {
                android.util.Log.e("PublicarMaquinaria", "Error: La imagen está vacía");
                Toast.makeText(this, "Error: La imagen está vacía", Toast.LENGTH_SHORT).show();
                // Si la imagen está vacía, cerrar de todos modos
                if (onSuccessCallback != null) {
                    onSuccessCallback.run();
                }
                return;
            }
            
            // Determinar el tipo MIME y extensión basándose en los primeros bytes del archivo
            String mimeType = "image/jpeg"; // Por defecto
            String extension = ".jpg";
            String fileName = "photo.jpg";
            
            // Detectar el tipo de imagen por los primeros bytes (magic numbers)
            if (bytes.length >= 4) {
                // PNG: 89 50 4E 47
                if (bytes[0] == (byte)0x89 && bytes[1] == 0x50 && bytes[2] == 0x4E && bytes[3] == 0x47) {
                    mimeType = "image/png";
                    extension = ".png";
                    fileName = "photo.png";
                    android.util.Log.d("PublicarMaquinaria", "Tipo detectado: PNG");
                }
                // JPEG: FF D8 FF
                else if (bytes[0] == (byte)0xFF && bytes[1] == (byte)0xD8 && bytes[2] == (byte)0xFF) {
                    mimeType = "image/jpeg";
                    extension = ".jpg";
                    fileName = "photo.jpg";
                    android.util.Log.d("PublicarMaquinaria", "Tipo detectado: JPEG");
                }
            }
            
            // También intentar obtener el tipo MIME desde el ContentResolver
            try {
                String uriMimeType = getContentResolver().getType(imagenUri);
                if (uriMimeType != null && uriMimeType.startsWith("image/")) {
                    mimeType = uriMimeType;
                    if (uriMimeType.equals("image/png")) {
                        extension = ".png";
                        fileName = "photo.png";
                    }
                    android.util.Log.d("PublicarMaquinaria", "Tipo MIME desde URI: " + uriMimeType);
                }
            } catch (Exception e) {
                android.util.Log.w("PublicarMaquinaria", "No se pudo obtener MIME type desde URI: " + e.getMessage());
            }

            // Validar tamaño del archivo ANTES de crear el MultipartBody.Part
            // El límite común es 5MB, pero algunos servidores pueden tener límites menores
            long maxSize = 5 * 1024 * 1024; // 5MB
            if (bytes.length > maxSize) {
                android.util.Log.e("PublicarMaquinaria", "Error: El archivo excede el tamaño máximo permitido");
                android.util.Log.e("PublicarMaquinaria", "Tamaño actual: " + 
                    String.format(Locale.getDefault(), "%.2f", bytes.length / 1024.0 / 1024.0) + "MB");
                android.util.Log.e("PublicarMaquinaria", "Tamaño máximo: 5MB");
                Toast.makeText(this, "Error: La imagen es muy grande (máximo 5MB)", Toast.LENGTH_LONG).show();
                if (onSuccessCallback != null) {
                    onSuccessCallback.run();
                }
                return;
            }
            
            // Crear RequestBody con el tipo MIME correcto - igual que foto de usuario
            RequestBody requestBody = RequestBody.create(
                okhttp3.MediaType.parse(mimeType), 
                bytes
            );
            
            // Crear MultipartBody.Part usando el mismo formato que funciona para foto de usuario
            // El nombre del campo debe ser "photos" para que el backend lo agrupe en List<IFormFile>
            MultipartBody.Part photoPart = MultipartBody.Part.createFormData(
                "photos", // Nombre del campo - debe coincidir con el parámetro del backend
                fileName, // Nombre del archivo
                requestBody
            );
            
            // Crear lista con un solo archivo (igual formato que funciona para usuario)
            List<MultipartBody.Part> photos = new ArrayList<>();
            photos.add(photoPart);
            
            // Log adicional para verificar el formato del multipart
            android.util.Log.d("PublicarMaquinaria", "MultipartBody.Part creado:");
            android.util.Log.d("PublicarMaquinaria", "  - Nombre del campo: photos");
            android.util.Log.d("PublicarMaquinaria", "  - Nombre del archivo: " + fileName);
            android.util.Log.d("PublicarMaquinaria", "  - Tamaño: " + bytes.length + " bytes (" + 
                String.format(Locale.getDefault(), "%.2f", bytes.length / 1024.0 / 1024.0) + "MB)");
            android.util.Log.d("PublicarMaquinaria", "  - MIME type: " + mimeType);

            android.util.Log.d("PublicarMaquinaria", "=== SUBIENDO FOTO ===");
            android.util.Log.d("PublicarMaquinaria", "Machine ID: " + machineId);
            android.util.Log.d("PublicarMaquinaria", "Tamaño de la imagen: " + bytes.length + " bytes (" + 
                String.format(Locale.getDefault(), "%.2f", bytes.length / 1024.0 / 1024.0) + "MB)");
            android.util.Log.d("PublicarMaquinaria", "Tipo MIME: " + mimeType);
            android.util.Log.d("PublicarMaquinaria", "Nombre de archivo: " + fileName);
            android.util.Log.d("PublicarMaquinaria", "Nombre del campo multipart: photos");
            android.util.Log.d("PublicarMaquinaria", "Número de archivos en la lista: " + photos.size());
            android.util.Log.d("PublicarMaquinaria", "Endpoint: POST /api/provider/machines/" + machineId + "/photos");
            android.util.Log.d("PublicarMaquinaria", "Enviando al servidor...");
            
            // Mostrar mensaje de que se está subiendo la foto
            publicarButton.setText("Subiendo foto...");
            
            apiMachineService.uploadMachinePhotos(machineId, photos, new ApiMachineService.ListStringCallback() {
                @Override
                public void onSuccess(List<String> urls) {
                    android.util.Log.d("PublicarMaquinaria", "✓ Foto subida exitosamente!");
                    android.util.Log.d("PublicarMaquinaria", "URLs retornadas: " + urls);
                    
                    if (urls != null && !urls.isEmpty()) {
                        for (int i = 0; i < urls.size(); i++) {
                            String url = urls.get(i);
                            android.util.Log.d("PublicarMaquinaria", "URL foto " + (i + 1) + ": " + url);
                            
                            // Verificar que la URL tenga el formato correcto (debe ser una URL completa)
                            if (url != null && !url.isEmpty()) {
                                if (url.startsWith("http://") || url.startsWith("https://")) {
                                    android.util.Log.d("PublicarMaquinaria", "✓ URL válida (completa): " + url);
                                } else {
                                    android.util.Log.w("PublicarMaquinaria", "⚠ URL relativa (debería ser completa): " + url);
                                }
                            }
                        }
                        
                        String primeraUrl = urls.get(0);
                        android.util.Log.d("PublicarMaquinaria", "URL principal de foto: " + primeraUrl);
                        Toast.makeText(PublicarMaquinariaActivity.this, 
                            "✓ Foto subida correctamente\nURL: " + primeraUrl, Toast.LENGTH_LONG).show();
                    } else {
                        android.util.Log.w("PublicarMaquinaria", "⚠ Lista de URLs vacía o null");
                        Toast.makeText(PublicarMaquinariaActivity.this, 
                            "✓ Foto subida, pero no se recibió URL", Toast.LENGTH_SHORT).show();
                    }
                    
                    // Ejecutar callback para cerrar la actividad
                    if (onSuccessCallback != null) {
                        onSuccessCallback.run();
                    }
                }

                @Override
                public void onError(String error) {
                    android.util.Log.e("PublicarMaquinaria", "✗ Error subiendo foto: " + error);
                    
                    // Si el error es 403 o menciona permisos/rol, mostrar diálogo especial
                    if (error != null && (error.contains("403") || error.contains("permisos") || 
                        error.contains("Forbidden") || error.contains("PROVEEDOR") || error.contains("PROVIDER"))) {
                        new AlertDialog.Builder(PublicarMaquinariaActivity.this)
                            .setTitle("Error de Permisos")
                            .setMessage("No tienes permisos para subir fotos.\n\n" +
                                       "Tu token no tiene el rol de PROVEEDOR.\n\n" +
                                       "Esto puede pasar si:\n" +
                                       "• Acabas de convertirte en proveedor pero el token no se actualizó\n" +
                                       "• Tu sesión expiró\n\n" +
                                       "Por favor cierra sesión y vuelve a iniciar sesión para obtener un nuevo token.\n\n" +
                                       "¿Deseas cerrar sesión ahora?")
                            .setPositiveButton("Cerrar sesión", (dialog, which) -> {
                                sessionManager.logout();
                                Intent intent = new Intent(PublicarMaquinariaActivity.this, LoginActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                finish();
                            })
                            .setNegativeButton("Cancelar", null)
                            .show();
                    } else {
                        // Otro tipo de error
                        Toast.makeText(PublicarMaquinariaActivity.this, 
                            "Advertencia: La máquina se creó pero hubo un error subiendo la foto: " + error, Toast.LENGTH_LONG).show();
                    }
                    
                    // Cerrar de todos modos, pero mostrar el error
                    if (onSuccessCallback != null) {
                        onSuccessCallback.run();
                    }
                }
            });
        } catch (IOException e) {
            android.util.Log.e("PublicarMaquinaria", "Error de IO preparando foto: " + e.getMessage(), e);
            Toast.makeText(this, "Error leyendo la imagen: " + e.getMessage(), Toast.LENGTH_LONG).show();
            // Si hay error, cerrar de todos modos
            if (onSuccessCallback != null) {
                onSuccessCallback.run();
            }
        } catch (Exception e) {
            android.util.Log.e("PublicarMaquinaria", "Error general preparando foto: " + e.getMessage(), e);
            Toast.makeText(this, "Error preparando foto: " + e.getMessage(), Toast.LENGTH_LONG).show();
            // Si hay error, cerrar de todos modos
            if (onSuccessCallback != null) {
                onSuccessCallback.run();
            }
        }
    }
    
    private void cerrarActividadExitosamente() {
        Toast.makeText(PublicarMaquinariaActivity.this, 
            "✓ Maquinaria publicada exitosamente", Toast.LENGTH_SHORT).show();
        
        // Volver a MainActivity
        Intent intent = new Intent(PublicarMaquinariaActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void bloquearFechasMaquinaria(String machineId) {
        if (fechaInicio == null || fechaFin == null) return;

        com.example.proyectointegrador1.api.models.dto.BlockDatesDto blockDatesDto = 
            new com.example.proyectointegrador1.api.models.dto.BlockDatesDto(fechaInicio, fechaFin);

        apiMachineService.blockDates(machineId, blockDatesDto, new ApiMachineService.CalendarEntryCallback() {
            @Override
            public void onSuccess(com.example.proyectointegrador1.models.CalendarEntry entry) {
                android.util.Log.d("PublicarMaquinaria", "Fechas bloqueadas exitosamente");
            }

            @Override
            public void onError(String error) {
                android.util.Log.e("PublicarMaquinaria", "Error bloqueando fechas: " + error);
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}

