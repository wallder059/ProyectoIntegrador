package com.example.proyectointegrador1;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyectointegrador1.api.ApiClient;
import com.example.proyectointegrador1.api.models.dto.CreateMachineDto;
import com.example.proyectointegrador1.api.models.dto.CategoryDataDto;
import com.example.proyectointegrador1.api.models.dto.LocationDto;
import com.example.proyectointegrador1.models.Maquinaria;
import com.example.proyectointegrador1.models.Usuario;
import com.example.proyectointegrador1.models.enums.MachineCategory;
import com.example.proyectointegrador1.services.ApiMachineService;
import com.example.proyectointegrador1.utils.ModelConverter;
import com.example.proyectointegrador1.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.bumptech.glide.Glide;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EditarMaquinariaActivity extends AppCompatActivity {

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
    private MaterialButton actualizarButton;
    private ImageView imagenImageView;
    private MaterialButton seleccionarImagenButton;

    private ApiMachineService apiMachineService;
    private SessionManager sessionManager;
    private Usuario usuarioActual;
    private Maquinaria maquinaria;
    private Uri imagenUri;
    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int SELECT_LOCATION_REQUEST = 2;
    private static final int SELECT_AREA_REQUEST = 3;
    private double latitud = 0;
    private double longitud = 0;
    private double areaHectareas = 0;
    
    private Date fechaInicio;
    private Date fechaFin;
    private Calendar calendar;
    private SimpleDateFormat dateFormat;
    private String imagenPathActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publicar_maquinaria);

        // Obtener ID de maquinaria del Intent
        String maquinariaId = getIntent().getStringExtra("MAQUINARIA_ID");
        if (maquinariaId == null) {
            Toast.makeText(this, "Error: No se encontró la maquinaria", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Inicializar servicios
        ApiClient.init(this); // Inicializar API Client
        sessionManager = new SessionManager(this);
        apiMachineService = new ApiMachineService(this);
        usuarioActual = sessionManager.getCurrentUser();
        calendar = Calendar.getInstance();
        dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        // Verificar que sea prestador
        if (usuarioActual == null || !sessionManager.isPrestador()) {
            Toast.makeText(this, "Solo los prestadores pueden editar maquinarias", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Inicializar vistas
        initViews();

        // Cambiar título del botón
        actualizarButton.setText("Actualizar");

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

        // Cargar datos de la maquinaria
        cargarMaquinaria(maquinariaId);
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
        actualizarButton = findViewById(R.id.publicarButton);
        imagenImageView = findViewById(R.id.imagenImageView);
        seleccionarImagenButton = findViewById(R.id.seleccionarImagenButton);
    }

    private void cargarMaquinaria(String id) {
        apiMachineService.getMachineById(id, new ApiMachineService.MachineCallback() {
            @Override
            public void onSuccess(com.example.proyectointegrador1.api.models.dto.MachineDetailDto machineDto) {
                // Convertir DTO a modelo antiguo
                maquinaria = ModelConverter.toMaquinaria(machineDto);
                
                // Verificar que el prestador sea el dueño
                if (usuarioActual == null || maquinaria == null || 
                    !maquinaria.getPrestadorId().equals(usuarioActual.getId())) {
                    Toast.makeText(EditarMaquinariaActivity.this, 
                        "No tienes permiso para editar esta maquinaria", Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
                
                // Cargar coordenadas desde LocationDto
                if (machineDto.getLocation() != null) {
                    latitud = machineDto.getLocation().getLatitude();
                    longitud = machineDto.getLocation().getLongitude();
                    android.util.Log.d("EditarMaquinaria", "Coordenadas cargadas - Lat: " + latitud + ", Lng: " + longitud);
                } else {
                    android.util.Log.w("EditarMaquinaria", "No hay ubicación en el DTO");
                }
                
                // Cargar calendario para obtener fechas disponibles
                apiMachineService.getMachineCalendar(id, new ApiMachineService.CalendarCallback() {
                    @Override
                    public void onSuccess(List<com.example.proyectointegrador1.models.CalendarEntry> calendar) {
                        // Buscar la entrada de calendario con status "blocked" que representa el rango de fechas disponibles
                        if (calendar != null && !calendar.isEmpty()) {
                            Date fechaInicioDisponible = null;
                            Date fechaFinDisponible = null;
                            
                            for (com.example.proyectointegrador1.models.CalendarEntry entry : calendar) {
                                if (entry != null && "blocked".equals(entry.getStatus()) && entry.getBookingId() == null) {
                                    // Si es una entrada bloqueada sin bookingId, es el rango de disponibilidad del proveedor
                                    if (fechaInicioDisponible == null || 
                                        (entry.getStart() != null && entry.getStart().before(fechaInicioDisponible))) {
                                        fechaInicioDisponible = entry.getStart();
                                    }
                                    if (fechaFinDisponible == null || 
                                        (entry.getEnd() != null && entry.getEnd().after(fechaFinDisponible))) {
                                        fechaFinDisponible = entry.getEnd();
                                    }
                                }
                            }
                            
                            // Guardar las fechas disponibles
                            if (fechaInicioDisponible != null && fechaFinDisponible != null) {
                                fechaInicio = fechaInicioDisponible;
                                fechaFin = fechaFinDisponible;
                                android.util.Log.d("EditarMaquinaria", "Fechas cargadas desde calendario - Inicio: " + 
                                    dateFormat.format(fechaInicio) + ", Fin: " + dateFormat.format(fechaFin));
                            } else {
                                android.util.Log.w("EditarMaquinaria", "No se encontraron fechas bloqueadas en el calendario");
                            }
                        } else {
                            android.util.Log.w("EditarMaquinaria", "El calendario está vacío o es null");
                        }
                        
                        // Cargar datos en los campos después de obtener el calendario
                        cargarDatosEnFormulario();
                    }

                    @Override
                    public void onError(String error) {
                        android.util.Log.e("EditarMaquinaria", "Error cargando calendario: " + error);
                        // Continuar cargando el formulario aunque falle el calendario
                        cargarDatosEnFormulario();
                    }
                });
            }

            @Override
            public void onError(String error) {
                Toast.makeText(EditarMaquinariaActivity.this, error, Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void cargarDatosEnFormulario() {
        if (maquinaria == null) return;

        // Cargar datos básicos
        nombreEditText.setText(maquinaria.getNombre());
        descripcionEditText.setText(maquinaria.getDescripcion());
        precioEditText.setText(String.valueOf(maquinaria.getPrecioPorDia()));
        
        // Cargar ubicación - mostrar texto descriptivo si hay coordenadas
        if (latitud != 0 && longitud != 0) {
            ubicacionEditText.setText(String.format(Locale.getDefault(), 
                "Lat: %.6f, Lng: %.6f", latitud, longitud));
            android.util.Log.d("EditarMaquinaria", "Ubicación cargada en campo de texto");
        } else if (maquinaria.getUbicacion() != null && !maquinaria.getUbicacion().isEmpty()) {
            ubicacionEditText.setText(maquinaria.getUbicacion());
        } else {
            ubicacionEditText.setText("Seleccione una ubicación");
        }

        // Cargar categoría en spinner
        if (maquinaria.getCategoria() != null) {
            ArrayAdapter adapter = (ArrayAdapter) categoriaSpinner.getAdapter();
            int position = adapter.getPosition(maquinaria.getCategoria());
            if (position >= 0) {
                categoriaSpinner.setSelection(position);
            }
        }

        // Cargar método de pago en spinner
        if (maquinaria.getMetodoPago() != null) {
            int position = 0;
            switch (maquinaria.getMetodoPago()) {
                case Maquinaria.METODO_POR_DIAS:
                    position = 0;
                    break;
                case Maquinaria.METODO_POR_HECTAREAS:
                    position = 1;
                    areaHectareas = maquinaria.getAreaHectareas();
                    if (areaHectareas > 0) {
                        areaEditText.setText(String.format(Locale.getDefault(), 
                            "%.4f hectáreas (%.2f m²)", areaHectareas, areaHectareas * 10000));
                    }
                    areaLayout.setVisibility(View.VISIBLE);
                    break;
                case Maquinaria.METODO_FIJO:
                    position = 2;
                    break;
            }
            metodoPagoSpinner.setSelection(position);
        }

        // Cargar fechas disponibles - usar las fechas cargadas desde el calendario
        if (fechaInicio != null && fechaFin != null) {
            fechaInicioEditText.setText(dateFormat.format(fechaInicio));
            fechaFinEditText.setText(dateFormat.format(fechaFin));
            android.util.Log.d("EditarMaquinaria", "Fechas cargadas en campos: " + 
                dateFormat.format(fechaInicio) + " - " + dateFormat.format(fechaFin));
        } else if (maquinaria.getFechasDisponibles() != null && maquinaria.getFechasDisponibles().size() >= 2) {
            // Fallback a fechas disponibles del modelo antiguo
            fechaInicio = maquinaria.getFechasDisponibles().get(0);
            fechaFin = maquinaria.getFechasDisponibles().get(maquinaria.getFechasDisponibles().size() - 1);
            fechaInicioEditText.setText(dateFormat.format(fechaInicio));
            fechaFinEditText.setText(dateFormat.format(fechaFin));
            android.util.Log.d("EditarMaquinaria", "Fechas cargadas desde fechasDisponibles (fallback)");
        } else {
            android.util.Log.w("EditarMaquinaria", "No hay fechas disponibles para mostrar");
            fechaInicioEditText.setText("Seleccione fecha de inicio");
            fechaFinEditText.setText("Seleccione fecha de fin");
        }

        // Cargar imagen
        if (maquinaria.getImagenes() != null && !maquinaria.getImagenes().isEmpty()) {
            imagenPathActual = maquinaria.getImagenes().get(0);
            cargarImagen(imagenPathActual);
        }
    }

    private void cargarImagen(String imagenPath) {
        if (imagenPath == null || imagenPath.isEmpty()) {
            android.util.Log.w("EditarMaquinaria", "Ruta de imagen vacía");
            return;
        }
        
        try {
            // Verificar si es una URL HTTP/HTTPS
            if (imagenPath.startsWith("http://") || imagenPath.startsWith("https://")) {
                // Es una URL del servidor - usar Glide para cargar desde internet
                android.util.Log.d("EditarMaquinaria", "Cargando imagen desde URL: " + imagenPath);
                Glide.with(EditarMaquinariaActivity.this)
                    .load(imagenPath)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_gallery)
                    .centerCrop()
                    .into(imagenImageView);
                seleccionarImagenButton.setVisibility(View.GONE);
            } else {
                // Es una ruta local o URI - cargar desde archivo/URI
                Bitmap bitmap = null;
                File imageFile = new File(imagenPath);
                if (imageFile.exists()) {
                    android.util.Log.d("EditarMaquinaria", "Cargando imagen desde archivo: " + imagenPath);
                    bitmap = BitmapFactory.decodeFile(imagenPath);
                } else {
                    try {
                        Uri uri = Uri.parse(imagenPath);
                        bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                        android.util.Log.d("EditarMaquinaria", "Cargando imagen desde URI: " + imagenPath);
                    } catch (Exception e) {
                        android.util.Log.w("EditarMaquinaria", "No se pudo cargar imagen desde URI: " + imagenPath);
                    }
                }
                if (bitmap != null) {
                    imagenImageView.setImageBitmap(bitmap);
                    seleccionarImagenButton.setVisibility(View.GONE);
                } else {
                    android.util.Log.w("EditarMaquinaria", "No se pudo cargar la imagen, mostrando placeholder");
                }
            }
        } catch (Exception e) {
            android.util.Log.e("EditarMaquinaria", "Error cargando imagen: " + e.getMessage(), e);
        }
    }

    private void setupSpinners() {
        // Spinner de categorías
        String[] categorias = {
            Maquinaria.CATEGORIA_SEMILLAS,
            Maquinaria.CATEGORIA_CANA,
            Maquinaria.CATEGORIA_SERVICIO
        };
        ArrayAdapter<String> categoriaAdapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_item, categorias);
        categoriaAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categoriaSpinner.setAdapter(categoriaAdapter);

        // Spinner de método de pago
        String[] metodosPago = {
            "Por Días",
            "Por Hectáreas Trabajadas",
            "Precio Fijo"
        };
        ArrayAdapter<String> metodoPagoAdapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, metodosPago);
        metodoPagoAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        metodoPagoSpinner.setAdapter(metodoPagoAdapter);
    }

    private void setupMetodoPago() {
        metodoPagoSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 1) {
                    areaLayout.setVisibility(View.VISIBLE);
                } else {
                    areaLayout.setVisibility(View.GONE);
                    if (position != 1) {
                        areaHectareas = 0;
                        areaEditText.setText("");
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                areaLayout.setVisibility(View.GONE);
            }
        });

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

    private String copiarImagenAInterno(Uri imagenUri, String maquinariaId) {
        try {
            File imagesDir = new File(getFilesDir(), "maquinarias_images");
            if (!imagesDir.exists()) {
                imagesDir.mkdirs();
            }

            String fileName = "maquinaria_" + maquinariaId + "_" + System.currentTimeMillis() + ".jpg";
            File imageFile = new File(imagesDir, fileName);

            InputStream inputStream = getContentResolver().openInputStream(imagenUri);
            if (inputStream == null) {
                return null;
            }

            FileOutputStream outputStream = new FileOutputStream(imageFile);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.close();
            inputStream.close();

            return imageFile.getAbsolutePath();
        } catch (IOException e) {
            android.util.Log.e("EditarMaquinaria", "Error copiando imagen: " + e.getMessage(), e);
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

    private void abrirSelectorImagen() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Selecciona una imagen"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imagenUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imagenUri);
                imagenImageView.setImageBitmap(bitmap);
                seleccionarImagenButton.setVisibility(View.GONE);
                Toast.makeText(this, "Imagen seleccionada", Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                Toast.makeText(this, "Error al cargar la imagen", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == SELECT_LOCATION_REQUEST && resultCode == RESULT_OK && data != null) {
            String direccion = data.getStringExtra("UBICACION");
            latitud = data.getDoubleExtra("LATITUD", 0);
            longitud = data.getDoubleExtra("LONGITUD", 0);
            
            if (direccion != null && !direccion.isEmpty()) {
                ubicacionEditText.setText(direccion);
                Toast.makeText(this, "Ubicación seleccionada", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == SELECT_AREA_REQUEST && resultCode == RESULT_OK && data != null) {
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
        ubicacionEditText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirMapa();
            }
        });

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
        fechaInicioEditText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarDatePickerInicio();
            }
        });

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
        actualizarButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                actualizarMaquinaria();
            }
        });
    }

    private void actualizarMaquinaria() {
        if (maquinaria == null) {
            Toast.makeText(this, "Error: No se encontró la maquinaria", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validar campos
        String nombre = nombreEditText.getText().toString().trim();
        String descripcion = descripcionEditText.getText().toString().trim();
        String precioStr = precioEditText.getText().toString().trim();
        String ubicacion = ubicacionEditText.getText().toString().trim();
        String categoria = categoriaSpinner.getSelectedItem().toString();

        if (nombre.isEmpty() || descripcion.isEmpty() || precioStr.isEmpty() || ubicacion.isEmpty()) {
            Toast.makeText(this, "Por favor complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Validar longitud del título (backend requiere mínimo 5, máximo 100 caracteres)
        if (nombre.length() < 5) {
            Toast.makeText(this, "El nombre debe tener al menos 5 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (nombre.length() > 100) {
            Toast.makeText(this, "El nombre no puede tener más de 100 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Validar longitud de la descripción (backend requiere mínimo 10, máximo 500 caracteres)
        if (descripcion.length() < 10) {
            Toast.makeText(this, "La descripción debe tener al menos 10 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (descripcion.length() > 500) {
            Toast.makeText(this, "La descripción no puede tener más de 500 caracteres", Toast.LENGTH_SHORT).show();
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

        // Obtener método de pago seleccionado
        int metodoPagoIndex = metodoPagoSpinner.getSelectedItemPosition();
        String metodoPago;
        switch (metodoPagoIndex) {
            case 0:
                metodoPago = Maquinaria.METODO_POR_DIAS;
                break;
            case 1:
                metodoPago = Maquinaria.METODO_POR_HECTAREAS;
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
                Toast.makeText(this, "El precio debe ser mayor a 0", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Precio inválido", Toast.LENGTH_SHORT).show();
            return;
        }

        // Nota: Ya no actualizamos el objeto Maquinaria local directamente, usamos CreateMachineDto

        // Actualizar imagen si se seleccionó una nueva
        if (imagenUri != null) {
            try {
                String nuevaImagenPath = copiarImagenAInterno(imagenUri, maquinaria.getId());
                if (nuevaImagenPath != null) {
                    List<String> imagenes = new ArrayList<String>();
                    imagenes.add(nuevaImagenPath);
                    maquinaria.setImagenes(imagenes);
                } else {
                    // Si falla, mantener la imagen actual
                    if (imagenPathActual != null) {
                        List<String> imagenes = new ArrayList<String>();
                        imagenes.add(imagenPathActual);
                        maquinaria.setImagenes(imagenes);
                    }
                }
            } catch (Exception e) {
                android.util.Log.e("EditarMaquinaria", "Error guardando imagen: " + e.getMessage());
            }
        } else if (imagenPathActual != null) {
            // Mantener la imagen actual si no se seleccionó una nueva
            List<String> imagenes = new ArrayList<String>();
            imagenes.add(imagenPathActual);
            maquinaria.setImagenes(imagenes);
        }

        // Nota: Las fechas se bloquean después usando blockDates()

        // Deshabilitar botón mientras se actualiza
        actualizarButton.setEnabled(false);
        actualizarButton.setText("Actualizando...");

        // Convertir categoría string a enum
        MachineCategory categoryEnum;
        try {
            categoryEnum = MachineCategory.valueOf(categoria);
        } catch (IllegalArgumentException e) {
            // Mapear categorías en español a enum
            if ("SEMILLAS".equalsIgnoreCase(categoria)) {
                categoryEnum = MachineCategory.Semillas;
            } else if ("CAÑA".equalsIgnoreCase(categoria)) {
                categoryEnum = MachineCategory.Caña;
            } else if ("SERVICIO".equalsIgnoreCase(categoria) || "SERVICIOS".equalsIgnoreCase(categoria)) {
                categoryEnum = MachineCategory.Servicios;
            } else {
                categoryEnum = MachineCategory.Servicios; // Por defecto
            }
        }

        // Crear CategoryDataDto
        CategoryDataDto categoryData = new CategoryDataDto();
        categoryData.setTarifaBase(java.math.BigDecimal.valueOf(precio));
        categoryData.setWithOperator(false); // Por defecto sin operador
        
        // Configurar según método de pago
        if (Maquinaria.METODO_POR_HECTAREAS.equals(metodoPago) && areaHectareas > 0) {
            categoryData.setHectareas(areaHectareas);
        }

        // Crear LocationDto
        LocationDto location = new LocationDto();
        location.setLatitude(latitud);
        location.setLongitude(longitud);

        // Crear CreateMachineDto
        CreateMachineDto createMachineDto = new CreateMachineDto();
        createMachineDto.setTitle(nombre);
        createMachineDto.setDescription(descripcion);
        createMachineDto.setCategory(categoryEnum);
        createMachineDto.setCategoryData(categoryData);
        createMachineDto.setLocation(location);

        // Actualizar maquinaria usando la API
        apiMachineService.updateProviderMachine(maquinaria.getId(), createMachineDto, new ApiMachineService.VoidCallback() {
            @Override
            public void onSuccess() {
                // Si hay nueva imagen, subirla después
                if (imagenUri != null && maquinaria.getId() != null) {
                    subirFotoMaquinaria(maquinaria.getId(), imagenUri);
                }
                
                // Bloquear fechas disponibles si se actualizaron
                if (fechaInicio != null && fechaFin != null && maquinaria.getId() != null) {
                    bloquearFechasMaquinaria(maquinaria.getId());
                }
                
                Toast.makeText(EditarMaquinariaActivity.this, 
                    "Maquinaria actualizada exitosamente", Toast.LENGTH_SHORT).show();
                
                // Retornar resultado exitoso
                setResult(RESULT_OK);
                finish();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(EditarMaquinariaActivity.this, 
                    "Error al actualizar: " + error, Toast.LENGTH_LONG).show();
                actualizarButton.setEnabled(true);
                actualizarButton.setText("Actualizar");
            }
        });
    }
    
    private void subirFotoMaquinaria(String machineId, Uri imagenUri) {
        try {
            // Leer la imagen desde la URI del celular
            InputStream inputStream = getContentResolver().openInputStream(imagenUri);
            if (inputStream == null) {
                android.util.Log.e("EditarMaquinaria", "Error: No se pudo abrir el InputStream de la imagen");
                return;
            }
            
            // Leer todos los bytes de la imagen correctamente
            java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
            byte[] temp = new byte[4096];
            int bytesRead;
            
            while ((bytesRead = inputStream.read(temp)) != -1) {
                buffer.write(temp, 0, bytesRead);
            }
            inputStream.close();
            
            byte[] bytes = buffer.toByteArray();
            
            if (bytes.length <= 0) {
                android.util.Log.e("EditarMaquinaria", "Error: La imagen está vacía");
                return;
            }

            // Crear RequestBody con el tipo MIME correcto
            okhttp3.RequestBody requestBody = okhttp3.RequestBody.create(
                okhttp3.MediaType.parse("image/*"), 
                bytes
            );
            
            // Crear MultipartBody.Part con el nombre correcto para el endpoint POST /api/provider/machines/{id}/photos
            // El backend espera un parámetro llamado "photos" con el archivo
            okhttp3.MultipartBody.Part photoPart = okhttp3.MultipartBody.Part.createFormData(
                "photos", // Nombre del parámetro que espera el backend
                "photo.jpg", 
                requestBody
            );

            List<okhttp3.MultipartBody.Part> photos = new ArrayList<>();
            photos.add(photoPart);

            android.util.Log.d("EditarMaquinaria", "=== Subiendo foto usando POST /api/provider/machines/{id}/photos ===");
            android.util.Log.d("EditarMaquinaria", "Machine ID: " + machineId);
            android.util.Log.d("EditarMaquinaria", "Tamaño de la imagen: " + bytes.length + " bytes");
            android.util.Log.d("EditarMaquinaria", "Enviando al servidor...");

            apiMachineService.uploadMachinePhotos(machineId, photos, new ApiMachineService.ListStringCallback() {
                @Override
                public void onSuccess(List<String> urls) {
                    android.util.Log.d("EditarMaquinaria", "✓ Foto subida exitosamente!");
                }

                @Override
                public void onError(String error) {
                    android.util.Log.e("EditarMaquinaria", "✗ Error subiendo foto: " + error);
                }
            });
        } catch (Exception e) {
            android.util.Log.e("EditarMaquinaria", "Error preparando foto: " + e.getMessage(), e);
        }
    }
    
    private void bloquearFechasMaquinaria(String machineId) {
        if (fechaInicio == null || fechaFin == null) return;

        com.example.proyectointegrador1.api.models.dto.BlockDatesDto blockDatesDto = 
            new com.example.proyectointegrador1.api.models.dto.BlockDatesDto(fechaInicio, fechaFin);

        apiMachineService.blockDates(machineId, blockDatesDto, new ApiMachineService.CalendarEntryCallback() {
            @Override
            public void onSuccess(com.example.proyectointegrador1.models.CalendarEntry entry) {
                android.util.Log.d("EditarMaquinaria", "Fechas bloqueadas exitosamente");
            }

            @Override
            public void onError(String error) {
                android.util.Log.e("EditarMaquinaria", "Error bloqueando fechas: " + error);
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}

