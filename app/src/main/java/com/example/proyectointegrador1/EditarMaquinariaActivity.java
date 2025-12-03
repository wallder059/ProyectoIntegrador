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

import com.example.proyectointegrador1.adapters.PlacaAdapter;
import com.example.proyectointegrador1.models.Maquinaria;
import com.example.proyectointegrador1.models.Placa;
import com.example.proyectointegrador1.models.Usuario;
import com.example.proyectointegrador1.services.MaquinariaService;
import com.example.proyectointegrador1.utils.PlacaTextRecognizer;
import com.example.proyectointegrador1.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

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
    private TextInputEditText tipoEditText;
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
    private RecyclerView placasRecyclerView;
    private MaterialButton agregarPlacaButton;
    private PlacaAdapter placaAdapter;
    private List<Placa> placasList;
    private PlacaTextRecognizer textRecognizer;

    private MaquinariaService maquinariaService;
    private SessionManager sessionManager;
    private Usuario usuarioActual;
    private Maquinaria maquinaria;
    private Uri imagenUri;
    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int SELECT_LOCATION_REQUEST = 2;
    private static final int SELECT_AREA_REQUEST = 3;
    private static final int PICK_PLACA_IMAGE_REQUEST = 4;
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
        sessionManager = new SessionManager(this);
        maquinariaService = new MaquinariaService(this);
        usuarioActual = sessionManager.getCurrentUser();
        calendar = Calendar.getInstance();
        dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        textRecognizer = new PlacaTextRecognizer();
        placasList = new ArrayList<>();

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
        
        // Configurar placas
        setupPlacas();

        // Cargar datos de la maquinaria
        cargarMaquinaria(maquinariaId);
    }

    private void initViews() {
        nombreEditText = findViewById(R.id.nombreEditText);
        descripcionEditText = findViewById(R.id.descripcionEditText);
        precioEditText = findViewById(R.id.precioEditText);
        ubicacionEditText = findViewById(R.id.ubicacionEditText);
        tipoEditText = findViewById(R.id.tipoEditText);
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
        placasRecyclerView = findViewById(R.id.placasRecyclerView);
        agregarPlacaButton = findViewById(R.id.agregarPlacaButton);
    }

    private void cargarMaquinaria(String id) {
        maquinariaService.getMaquinariaById(id, new MaquinariaService.SingleMaquinariaCallback() {
            @Override
            public void onSuccess(Maquinaria maq) {
                maquinaria = maq;
                
                // Verificar que el prestador sea el dueño
                if (usuarioActual == null || !maquinaria.getPrestadorId().equals(usuarioActual.getId())) {
                    Toast.makeText(EditarMaquinariaActivity.this, 
                        "No tienes permiso para editar esta maquinaria", Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
                
                // Cargar datos en los campos
                cargarDatosEnFormulario();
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
        ubicacionEditText.setText(maquinaria.getUbicacion());
        tipoEditText.setText(maquinaria.getTipo());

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

        // Cargar fechas disponibles
        if (maquinaria.getFechasDisponibles() != null && maquinaria.getFechasDisponibles().size() >= 2) {
            fechaInicio = maquinaria.getFechasDisponibles().get(0);
            fechaFin = maquinaria.getFechasDisponibles().get(maquinaria.getFechasDisponibles().size() - 1);
            fechaInicioEditText.setText(dateFormat.format(fechaInicio));
            fechaFinEditText.setText(dateFormat.format(fechaFin));
        }

        // Cargar imagen
        if (maquinaria.getImagenes() != null && !maquinaria.getImagenes().isEmpty()) {
            imagenPathActual = maquinaria.getImagenes().get(0);
            cargarImagen(imagenPathActual);
        }
        
        // Cargar placas
        if (maquinaria.getPlacas() != null && !maquinaria.getPlacas().isEmpty()) {
            placasList.clear();
            placasList.addAll(maquinaria.getPlacas());
            if (placaAdapter != null) {
                placaAdapter.notifyDataSetChanged();
            }
        }
    }

    private void cargarImagen(String imagenPath) {
        try {
            Bitmap bitmap = null;
            File imageFile = new File(imagenPath);
            if (imageFile.exists()) {
                bitmap = BitmapFactory.decodeFile(imagenPath);
            } else {
                try {
                    Uri uri = Uri.parse(imagenPath);
                    bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                } catch (Exception e) {
                    android.util.Log.w("EditarMaquinaria", "No se pudo cargar imagen desde URI: " + imagenPath);
                }
            }
            if (bitmap != null) {
                imagenImageView.setImageBitmap(bitmap);
                seleccionarImagenButton.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            android.util.Log.e("EditarMaquinaria", "Error cargando imagen: " + e.getMessage());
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
        } else if (requestCode == PICK_PLACA_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            // Imagen de placa seleccionada para reconocimiento
            Uri placaImageUri = data.getData();
            reconocerPlacaDesdeImagen(placaImageUri);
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
        String tipo = tipoEditText.getText().toString().trim();
        String categoria = categoriaSpinner.getSelectedItem().toString();

        if (nombre.isEmpty() || descripcion.isEmpty() || precioStr.isEmpty() || ubicacion.isEmpty() || tipo.isEmpty()) {
            Toast.makeText(this, "Por favor complete todos los campos", Toast.LENGTH_SHORT).show();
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

        // Actualizar objeto Maquinaria
        maquinaria.setNombre(nombre);
        maquinaria.setTipo(tipo);
        maquinaria.setCategoria(categoria);
        maquinaria.setDescripcion(descripcion);
        maquinaria.setPrecioPorDia(precio);
        maquinaria.setUbicacion(ubicacion);
        maquinaria.setMetodoPago(metodoPago);
        maquinaria.setAreaHectareas(areaHectareas);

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

        // Actualizar fechas disponibles
        List<Date> fechasDisponibles = new ArrayList<Date>();
        fechasDisponibles.add(fechaInicio);
        fechasDisponibles.add(fechaFin);
        maquinaria.setFechasDisponibles(fechasDisponibles);
        
        // Actualizar placas
        if (placasList != null && !placasList.isEmpty()) {
            maquinaria.setPlacas(placasList);
        } else {
            maquinaria.setPlacas(new ArrayList<Placa>());
        }

        // Deshabilitar botón mientras se actualiza
        actualizarButton.setEnabled(false);
        actualizarButton.setText("Actualizando...");

        // Actualizar maquinaria
        maquinariaService.actualizarMaquinaria(maquinaria, new MaquinariaService.SingleMaquinariaCallback() {
            @Override
            public void onSuccess(Maquinaria maquinaria) {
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

    private void setupPlacas() {
        // Configurar RecyclerView
        placaAdapter = new PlacaAdapter(placasList, position -> {
            placasList.remove(position);
            placaAdapter.notifyItemRemoved(position);
            placaAdapter.notifyItemRangeChanged(position, placasList.size());
        });
        
        placasRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        placasRecyclerView.setAdapter(placaAdapter);

        // Configurar botón de agregar placa
        agregarPlacaButton.setOnClickListener(v -> mostrarDialogoAgregarPlaca());
    }

    private void mostrarDialogoAgregarPlaca() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_agregar_placa, null);
        builder.setView(dialogView);

        TextInputEditText numeroEditText = dialogView.findViewById(R.id.numeroPlacaEditText);
        TextInputEditText descripcionEditText = dialogView.findViewById(R.id.descripcionPlacaEditText);
        MaterialButton reconocerButton = dialogView.findViewById(R.id.reconocerPlacaButton);

        AlertDialog dialog = builder.create();
        dialog.setTitle("Agregar Placa");

        // Botón para reconocer placa desde imagen
        reconocerButton.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            intent.setType("image/*");
            startActivityForResult(Intent.createChooser(intent, "Selecciona una imagen de la placa"), PICK_PLACA_IMAGE_REQUEST);
        });

        dialog.setButton(AlertDialog.BUTTON_POSITIVE, "Agregar", (dialog1, which) -> {
            String numero = numeroEditText.getText().toString().trim();
            String descripcion = descripcionEditText.getText().toString().trim();
            
            if (numero.isEmpty()) {
                Toast.makeText(this, "Por favor ingrese el número de placa", Toast.LENGTH_SHORT).show();
            } else {
                Placa placa = new Placa(numero, descripcion);
                placasList.add(placa);
                placaAdapter.notifyItemInserted(placasList.size() - 1);
                Toast.makeText(this, "Placa agregada exitosamente", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.setButton(AlertDialog.BUTTON_NEGATIVE, "Cancelar", (dialog1, which) -> {
            // El diálogo se cierra automáticamente
        });

        dialog.show();
    }

    private void reconocerPlacaDesdeImagen(Uri imageUri) {
        // Mostrar diálogo de carga
        AlertDialog loadingDialog = new AlertDialog.Builder(this)
                .setMessage("Reconociendo texto en la imagen...")
                .setCancelable(false)
                .create();
        loadingDialog.show();

        textRecognizer.recognizeTextFromUri(this, imageUri, new PlacaTextRecognizer.TextRecognitionCallback() {
            @Override
            public void onSuccess(String recognizedText) {
                loadingDialog.dismiss();
                mostrarDialogoPlacaConTexto(recognizedText);
            }

            @Override
            public void onError(String error) {
                loadingDialog.dismiss();
                Toast.makeText(EditarMaquinariaActivity.this, 
                    "Error: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void mostrarDialogoPlacaConTexto(String textoReconocido) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_agregar_placa, null);
        builder.setView(dialogView);

        TextInputEditText numeroEditText = dialogView.findViewById(R.id.numeroPlacaEditText);
        TextInputEditText descripcionEditText = dialogView.findViewById(R.id.descripcionPlacaEditText);
        MaterialButton reconocerButton = dialogView.findViewById(R.id.reconocerPlacaButton);

        // Pre-llenar con el texto reconocido
        numeroEditText.setText(textoReconocido.trim());
        
        // Ocultar botón de reconocer ya que ya lo hicimos
        reconocerButton.setVisibility(View.GONE);

        builder.setPositiveButton("Agregar", (dialog, which) -> {
            String numero = numeroEditText.getText().toString().trim();
            String descripcion = descripcionEditText.getText().toString().trim();
            
            if (numero.isEmpty()) {
                Toast.makeText(this, "Por favor ingrese el número de placa", Toast.LENGTH_SHORT).show();
            } else {
                Placa placa = new Placa(numero, descripcion);
                placasList.add(placa);
                placaAdapter.notifyItemInserted(placasList.size() - 1);
                Toast.makeText(this, "Placa agregada exitosamente", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancelar", null);
        builder.setTitle("Confirmar Placa Reconocida");
        builder.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (textRecognizer != null) {
            textRecognizer.close();
        }
    }
}

