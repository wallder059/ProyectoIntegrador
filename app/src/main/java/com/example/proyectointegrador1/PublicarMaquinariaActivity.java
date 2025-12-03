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
import com.example.proyectointegrador1.models.Maquinaria;
import com.example.proyectointegrador1.models.Placa;
import com.example.proyectointegrador1.models.Usuario;
import com.example.proyectointegrador1.services.MaquinariaService;
import com.example.proyectointegrador1.utils.PlacaTextRecognizer;
import com.example.proyectointegrador1.utils.SessionManager;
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
    private TextInputEditText tipoEditText;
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
    private RecyclerView placasRecyclerView;
    private MaterialButton agregarPlacaButton;
    private PlacaAdapter placaAdapter;
    private List<Placa> placasList;
    private PlacaTextRecognizer textRecognizer;

    private MaquinariaService maquinariaService;
    private SessionManager sessionManager;
    private Usuario usuarioActual;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publicar_maquinaria);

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
            Toast.makeText(this, "Solo los prestadores pueden publicar maquinarias", Toast.LENGTH_SHORT).show();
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
        
        // Configurar placas
        setupPlacas();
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
        publicarButton = findViewById(R.id.publicarButton);
        imagenImageView = findViewById(R.id.imagenImageView);
        seleccionarImagenButton = findViewById(R.id.seleccionarImagenButton);
        placasRecyclerView = findViewById(R.id.placasRecyclerView);
        agregarPlacaButton = findViewById(R.id.agregarPlacaButton);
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
                Toast.makeText(this, getString(R.string.imagen_seleccionada), Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                Toast.makeText(this, "Error al cargar la imagen", Toast.LENGTH_SHORT).show();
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
        } else if (requestCode == PICK_PLACA_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            // Imagen de placa seleccionada para reconocimiento
            Uri placaImageUri = data.getData();
            reconocerPlacaDesdeImagen(placaImageUri);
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

    private void publicarMaquinaria() {
        // Validar campos
        String nombre = nombreEditText.getText().toString().trim();
        String descripcion = descripcionEditText.getText().toString().trim();
        String precioStr = precioEditText.getText().toString().trim();
        String ubicacion = ubicacionEditText.getText().toString().trim();
        String tipo = tipoEditText.getText().toString().trim();
        String categoria = categoriaSpinner.getSelectedItem().toString();

        if (nombre.isEmpty() || descripcion.isEmpty() || precioStr.isEmpty() || ubicacion.isEmpty() || tipo.isEmpty()) {
            Toast.makeText(this, getString(R.string.completa_campos), Toast.LENGTH_SHORT).show();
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

        // Validar que se haya seleccionado una ubicación en el mapa
        if (latitud == 0 && longitud == 0) {
            Toast.makeText(this, getString(R.string.selecciona_ubicacion_primero), Toast.LENGTH_SHORT).show();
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

        // Crear objeto Maquinaria
        Maquinaria maquinaria = new Maquinaria(
            nombre,
            tipo,
            categoria,
            descripcion,
            precio,
            ubicacion,
            usuarioActual.getId()
        );

        // Agregar imagen si se seleccionó una (opcional)
        if (imagenUri != null) {
            try {
                // Copiar la imagen a un directorio interno para que sea persistente
                // Usar timestamp como identificador temporal ya que el ID aún no existe
                String imagenPath = copiarImagenAInterno(imagenUri, String.valueOf(System.currentTimeMillis()));
                if (imagenPath != null) {
                    List<String> imagenes = new ArrayList<>();
                    imagenes.add(imagenPath); // Guardamos la ruta del archivo interno
                    maquinaria.setImagenes(imagenes);
                    android.util.Log.d("PublicarMaquinaria", "Imagen guardada en: " + imagenPath);
                } else {
                    // Si falla, intentar guardar la URI original
                    List<String> imagenes = new ArrayList<>();
                    imagenes.add(imagenUri.toString());
                    maquinaria.setImagenes(imagenes);
                    android.util.Log.w("PublicarMaquinaria", "No se pudo copiar imagen, usando URI original");
                }
            } catch (Exception e) {
                android.util.Log.e("PublicarMaquinaria", "Error guardando imagen: " + e.getMessage(), e);
                // Si falla, intentar guardar la URI original
                List<String> imagenes = new ArrayList<>();
                imagenes.add(imagenUri.toString());
                maquinaria.setImagenes(imagenes);
            }
        } else {
            // Si no hay imagen, dejar lista vacía
            maquinaria.setImagenes(new ArrayList<>());
        }

        // Agregar fechas disponibles
        if (fechaInicio != null && fechaFin != null) {
            List<Date> fechasDisponibles = new ArrayList<>();
            fechasDisponibles.add(fechaInicio);
            fechasDisponibles.add(fechaFin);
            maquinaria.setFechasDisponibles(fechasDisponibles);
            android.util.Log.d("PublicarMaquinaria", "Fechas agregadas - Inicio: " + dateFormat.format(fechaInicio) + ", Fin: " + dateFormat.format(fechaFin) + ", Total: " + fechasDisponibles.size());
        } else {
            android.util.Log.e("PublicarMaquinaria", "ERROR: Las fechas son null! fechaInicio=" + fechaInicio + ", fechaFin=" + fechaFin);
            maquinaria.setFechasDisponibles(new ArrayList<>());
        }

        // Agregar método de pago y área
        maquinaria.setMetodoPago(metodoPago);
        maquinaria.setAreaHectareas(areaHectareas);
        
        // Agregar placas (opcional)
        if (placasList != null && !placasList.isEmpty()) {
            maquinaria.setPlacas(placasList);
            android.util.Log.d("PublicarMaquinaria", "Agregando " + placasList.size() + " placas a la maquinaria");
            for (Placa placa : placasList) {
                android.util.Log.d("PublicarMaquinaria", "Placa: " + placa.getNumero() + " - " + placa.getDescripcion());
            }
        } else {
            maquinaria.setPlacas(new ArrayList<>());
            android.util.Log.d("PublicarMaquinaria", "No hay placas para agregar");
        }

        // Deshabilitar botón mientras se guarda
        publicarButton.setEnabled(false);
        publicarButton.setText("Publicando...");

        // Publicar maquinaria
        maquinariaService.publicarMaquinaria(maquinaria, new MaquinariaService.SingleMaquinariaCallback() {
            @Override
            public void onSuccess(Maquinaria maquinaria) {
                Toast.makeText(PublicarMaquinariaActivity.this, 
                    getString(R.string.maquinaria_publicada), Toast.LENGTH_SHORT).show();
                
                // Volver a MainActivity
                Intent intent = new Intent(PublicarMaquinariaActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(PublicarMaquinariaActivity.this, 
                    getString(R.string.error_publicar) + ": " + error, Toast.LENGTH_LONG).show();
                publicarButton.setEnabled(true);
                publicarButton.setText(getString(R.string.publicar));
            }
        });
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
                Toast.makeText(PublicarMaquinariaActivity.this, 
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
                return;
            }

            Placa placa = new Placa(numero, descripcion);
            placasList.add(placa);
            placaAdapter.notifyItemInserted(placasList.size() - 1);
            Toast.makeText(this, "Placa agregada exitosamente", Toast.LENGTH_SHORT).show();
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

