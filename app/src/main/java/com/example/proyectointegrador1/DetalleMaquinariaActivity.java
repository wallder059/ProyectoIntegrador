package com.example.proyectointegrador1;

import android.app.DatePickerDialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyectointegrador1.adapters.PlacaAdapter;
import com.example.proyectointegrador1.api.ApiClient;
import com.example.proyectointegrador1.api.models.dto.MachineDetailDto;
import com.example.proyectointegrador1.models.ItemCarrito;
import com.example.proyectointegrador1.models.Maquinaria;
import com.example.proyectointegrador1.models.Placa;
import com.example.proyectointegrador1.models.Reserva;
import com.example.proyectointegrador1.services.ApiMachineService;
import com.example.proyectointegrador1.utils.CarritoManager;
import com.example.proyectointegrador1.utils.ModelConverter;
import com.example.proyectointegrador1.utils.SessionManager;
import com.example.proyectointegrador1.utils.DateUtils;
import android.os.Handler;
import java.util.List;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DetalleMaquinariaActivity extends AppCompatActivity {

    private TextView nombreTextView;
    private TextView categoriaTextView;
    private TextView tipoTextView;
    private TextView descripcionTextView;
    private TextView metodoPagoTextView;
    private TextView areaTextView;
    private TextView precioTextView;
    private TextView fechasDisponiblesTextView;
    private TextView ubicacionTextView;
    private TextView fechaInicioTextView;
    private TextView fechaFinTextView;
    private TextView tituloPlacasTextView;
    private Button seleccionarFechasButton;
    private Button agregarCarritoButton;
    private ImageView imagenImageView;
    private RecyclerView placasRecyclerView;
    private PlacaAdapter placaAdapter;

    private Maquinaria maquinaria;
    private Date fechaInicio;
    private Date fechaFin;
    private Calendar calendar;
    private SimpleDateFormat dateFormat;
    private CarritoManager carritoManager;
    private SessionManager sessionManager;
    private ApiMachineService apiMachineService;
    private Handler handler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalle_maquinaria);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicializar
        carritoManager = new CarritoManager(this);
        sessionManager = new SessionManager(this);
        ApiClient.init(this); // Inicializar API Client
        apiMachineService = new ApiMachineService(this);
        handler = new Handler();
        calendar = Calendar.getInstance();
        dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        // Verificar si puede ver como cliente (clientes reales o prestadores con switch activado)
        if (!sessionManager.puedeVerComoCliente()) {
            // Si es prestador sin switch activado, ocultar botón de agregar al carrito
            findViewById(R.id.agregarCarritoButton).setVisibility(View.GONE);
            findViewById(R.id.seleccionarFechasButton).setVisibility(View.GONE);
        }

        // Obtener ID de maquinaria del Intent
        String maquinariaId = getIntent().getStringExtra("MAQUINARIA_ID");
        if (maquinariaId == null) {
            Toast.makeText(this, "Error: No se encontró la maquinaria", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Inicializar vistas
        initViews();

        // Cargar datos de la maquinaria
        cargarMaquinaria(maquinariaId);

        // Configurar listeners
        seleccionarFechasButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarDatePicker();
            }
        });

        agregarCarritoButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                agregarAlCarrito();
            }
        });
    }

    private void initViews() {
        nombreTextView = findViewById(R.id.nombreTextView);
        categoriaTextView = findViewById(R.id.categoriaTextView);
        tipoTextView = findViewById(R.id.tipoTextView);
        descripcionTextView = findViewById(R.id.descripcionTextView);
        metodoPagoTextView = findViewById(R.id.metodoPagoTextView);
        areaTextView = findViewById(R.id.areaTextView);
        precioTextView = findViewById(R.id.precioTextView);
        fechasDisponiblesTextView = findViewById(R.id.fechasDisponiblesTextView);
        ubicacionTextView = findViewById(R.id.ubicacionTextView);
        fechaInicioTextView = findViewById(R.id.fechaInicioTextView);
        fechaFinTextView = findViewById(R.id.fechaFinTextView);
        tituloPlacasTextView = findViewById(R.id.tituloPlacasTextView);
        seleccionarFechasButton = findViewById(R.id.seleccionarFechasButton);
        agregarCarritoButton = findViewById(R.id.agregarCarritoButton);
        imagenImageView = findViewById(R.id.imagenImageView);
        placasRecyclerView = findViewById(R.id.placasRecyclerView);
        
        // Configurar RecyclerView para placas (solo lectura, no se puede eliminar)
        placaAdapter = new PlacaAdapter(new java.util.ArrayList<>(), null); // null porque no queremos que se puedan eliminar
        placasRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        placasRecyclerView.setAdapter(placaAdapter);
    }

    private void cargarMaquinaria(String id) {
        apiMachineService.getMachineById(id, new ApiMachineService.MachineCallback() {
            @Override
            public void onSuccess(MachineDetailDto machineDto) {
                // Convertir DTO a modelo antiguo para mantener compatibilidad
                maquinaria = ModelConverter.toMaquinaria(machineDto);
                
                // Cargar calendario para obtener fechas disponibles (inicio y fin que el proveedor estableció)
                apiMachineService.getMachineCalendar(id, new ApiMachineService.CalendarCallback() {
                    @Override
                    public void onSuccess(List<com.example.proyectointegrador1.models.CalendarEntry> calendar) {
                        // Buscar la entrada de calendario con status "blocked" que representa el rango de fechas disponibles
                        // (estas son las fechas que el proveedor estableció al publicar)
                        if (calendar != null && !calendar.isEmpty()) {
                            Date fechaInicioDisponible = null;
                            Date fechaFinDisponible = null;
                            
                            for (com.example.proyectointegrador1.models.CalendarEntry entry : calendar) {
                                if (entry != null && "blocked".equals(entry.getStatus()) && entry.getBookingId() == null) {
                                    // Si es una entrada bloqueada sin bookingId, es el rango de disponibilidad del proveedor
                                    // Tomar la primera entrada encontrada como referencia del rango completo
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
                            
                            // Guardar las fechas disponibles en la maquinaria
                            if (fechaInicioDisponible != null && fechaFinDisponible != null && maquinaria != null) {
                                List<Date> fechasDisponibles = new ArrayList<>();
                                fechasDisponibles.add(fechaInicioDisponible);
                                fechasDisponibles.add(fechaFinDisponible);
                                maquinaria.setFechasDisponibles(fechasDisponibles);
                                android.util.Log.d("DetalleMaquinaria", "Fechas disponibles establecidas: " + 
                                    dateFormat.format(fechaInicioDisponible) + " - " + dateFormat.format(fechaFinDisponible));
                            }
                        }
                        mostrarDatos();
                    }

                    @Override
                    public void onError(String error) {
                        android.util.Log.w("DetalleMaquinaria", "Error cargando calendario: " + error);
                        mostrarDatos(); // Mostrar datos de todos modos
                    }
                });
            }

            @Override
            public void onError(String error) {
                Toast.makeText(DetalleMaquinariaActivity.this, "Error: " + error, Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void mostrarDatos() {
        if (maquinaria == null) return;

        // SOLO mostrar los campos que se envían al backend: title, description, category, tarifaBase, location
        nombreTextView.setText(maquinaria.getNombre());
        
        // Categoría - convertir a formato legible
        String categoriaTexto = maquinaria.getCategoria();
        if (categoriaTexto != null) {
            if (Maquinaria.CATEGORIA_CANA.equals(categoriaTexto)) {
                categoriaTextView.setText("Categoría: Caña");
            } else if (Maquinaria.CATEGORIA_SEMILLAS.equals(categoriaTexto)) {
                categoriaTextView.setText("Categoría: Semillas");
            } else if (Maquinaria.CATEGORIA_SERVICIO.equals(categoriaTexto)) {
                categoriaTextView.setText("Categoría: Servicios");
            } else {
                categoriaTextView.setText("Categoría: " + categoriaTexto);
            }
        } else {
            categoriaTextView.setText("Categoría: No especificada");
        }
        
        // Ocultar campos que no se envían al backend
        if (tipoTextView != null) {
            tipoTextView.setVisibility(View.GONE);
        }
        
        // Ubicación (opcional - mostrar solo si está disponible desde location del backend)
        if (maquinaria.getUbicacion() != null && !maquinaria.getUbicacion().isEmpty()) {
            ubicacionTextView.setText("Ubicación: " + maquinaria.getUbicacion());
            ubicacionTextView.setVisibility(View.VISIBLE);
        } else {
            ubicacionTextView.setVisibility(View.GONE);
        }
        
        // Descripción
        if (maquinaria.getDescripcion() != null && !maquinaria.getDescripcion().isEmpty()) {
            descripcionTextView.setText(maquinaria.getDescripcion());
        } else {
            descripcionTextView.setText("Sin descripción disponible");
        }

        // Ocultar método de pago - no se envía en el POST
        if (metodoPagoTextView != null) {
            metodoPagoTextView.setVisibility(View.GONE);
        }

        // Ocultar área - no se envía directamente en el POST (está en categoryData.hectareas)
        if (areaTextView != null) {
            areaTextView.setVisibility(View.GONE);
        }

        // Mostrar precio (tarifaBase) - solo mostrar el precio base
        String precioStr = "Bs. " + String.format(Locale.getDefault(), "%.2f", maquinaria.getPrecioPorDia());
        precioTextView.setText(precioStr);

        // Mostrar fechas disponibles (fecha de inicio y fin que el proveedor estableció)
        if (fechasDisponiblesTextView != null) {
            if (maquinaria.getFechasDisponibles() != null && maquinaria.getFechasDisponibles().size() >= 2) {
                Date fechaInicioDisponible = maquinaria.getFechasDisponibles().get(0);
                Date fechaFinDisponible = maquinaria.getFechasDisponibles().get(maquinaria.getFechasDisponibles().size() - 1);
                String fechasStr = "Disponible desde: " + dateFormat.format(fechaInicioDisponible) + " hasta: " + dateFormat.format(fechaFinDisponible);
                fechasDisponiblesTextView.setText(fechasStr);
                fechasDisponiblesTextView.setVisibility(View.VISIBLE);
                android.util.Log.d("DetalleMaquinaria", "Mostrando fechas disponibles: " + fechasStr);
            } else {
                fechasDisponiblesTextView.setText("Disponible: Consultar fechas");
                fechasDisponiblesTextView.setVisibility(View.VISIBLE);
                android.util.Log.d("DetalleMaquinaria", "No se encontraron fechas disponibles definidas por el proveedor");
            }
        }

        // Cargar imagen desde URL HTTP (retornada por el backend) o ruta local
        if (maquinaria.getImagenes() != null && !maquinaria.getImagenes().isEmpty()) {
            String imagenPath = maquinaria.getImagenes().get(0);
            android.util.Log.d("DetalleMaquinaria", "=== Cargando imagen para máquina: " + maquinaria.getNombre() + " ===");
            android.util.Log.d("DetalleMaquinaria", "Total de fotos: " + maquinaria.getImagenes().size());
            android.util.Log.d("DetalleMaquinaria", "Primera foto: " + imagenPath);
            
            if (imagenPath != null && !imagenPath.isEmpty()) {
                // Verificar si es una URL HTTP/HTTPS
                if (imagenPath.startsWith("http://") || imagenPath.startsWith("https://")) {
                    // Es una URL del servidor - usar Glide para cargar desde internet
                    android.util.Log.d("DetalleMaquinaria", "✓ Es una URL HTTP/HTTPS - usando Glide para cargar desde internet");
                    com.bumptech.glide.Glide.with(DetalleMaquinariaActivity.this)
                        .load(imagenPath)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_menu_gallery)
                        .centerCrop()
                        .into(imagenImageView);
                    android.util.Log.d("DetalleMaquinaria", "Glide configurado para cargar: " + imagenPath);
                } else {
                    // Es una ruta local o URI - cargar desde archivo/URI
                    android.util.Log.d("DetalleMaquinaria", "Es una ruta local o URI - intentando cargar desde archivo");
                    try {
                        Bitmap bitmap = null;
                        
                        // Verificar si es una ruta de archivo interno
                        File imageFile = new File(imagenPath);
                        if (imageFile.exists()) {
                            // Cargar desde archivo interno
                            android.util.Log.d("DetalleMaquinaria", "✓ Archivo encontrado: " + imagenPath);
                            bitmap = BitmapFactory.decodeFile(imagenPath);
                        } else {
                            // Intentar cargar desde URI de contenido
                            android.util.Log.d("DetalleMaquinaria", "Archivo no encontrado, intentando como URI: " + imagenPath);
                            try {
                                Uri uri = Uri.parse(imagenPath);
                                bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                                android.util.Log.d("DetalleMaquinaria", "✓ Imagen cargada desde URI");
                            } catch (Exception e) {
                                android.util.Log.w("DetalleMaquinaria", "✗ No se pudo cargar imagen desde URI: " + imagenPath + " - " + e.getMessage());
                            }
                        }
                        
                        if (bitmap != null) {
                            imagenImageView.setImageBitmap(bitmap);
                            android.util.Log.d("DetalleMaquinaria", "✓ Imagen mostrada desde archivo local");
                        } else {
                            android.util.Log.w("DetalleMaquinaria", "✗ No se pudo cargar la imagen, mostrando placeholder");
                            imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
                        }
                    } catch (Exception e) {
                        android.util.Log.e("DetalleMaquinaria", "✗ Error cargando imagen local: " + e.getMessage(), e);
                        imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
                    }
                }
            } else {
                android.util.Log.w("DetalleMaquinaria", "✗ La URL/ruta de imagen está vacía");
                imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } else {
            android.util.Log.d("DetalleMaquinaria", "✗ No hay imágenes para la máquina: " + maquinaria.getNombre());
            imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
        }
        
        // Ocultar placas - no se envían en el POST
        if (tituloPlacasTextView != null) {
            tituloPlacasTextView.setVisibility(View.GONE);
        }
        if (placasRecyclerView != null) {
            placasRecyclerView.setVisibility(View.GONE);
        }
    }

    private void mostrarDatePicker() {
        // Obtener fechas disponibles de la maquinaria
        final Date fechaDisponibleInicio;
        final Date fechaDisponibleFin;
        if (maquinaria != null && maquinaria.getFechasDisponibles() != null && maquinaria.getFechasDisponibles().size() >= 2) {
            fechaDisponibleInicio = maquinaria.getFechasDisponibles().get(0);
            fechaDisponibleFin = maquinaria.getFechasDisponibles().get(maquinaria.getFechasDisponibles().size() - 1);
        } else {
            fechaDisponibleInicio = null;
            fechaDisponibleFin = null;
        }

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    Date fechaSeleccionada = calendar.getTime();
                    
                    // Validar que la fecha esté dentro del rango disponible
                    // Validar que la fecha esté dentro del rango disponible (si está definido)
                    if (fechaDisponibleInicio != null && fechaDisponibleFin != null) {
                        // Comparación más permisiva: permite las fechas límite
                        boolean dentroDelRango = (fechaSeleccionada.equals(fechaDisponibleInicio) || fechaSeleccionada.after(fechaDisponibleInicio)) &&
                                                 (fechaSeleccionada.equals(fechaDisponibleFin) || fechaSeleccionada.before(fechaDisponibleFin));
                        
                        if (!dentroDelRango) {
                            android.util.Log.w("DetalleMaquinaria", "⚠ Fecha inicio fuera del rango disponible: " + dateFormat.format(fechaSeleccionada));
                            Toast.makeText(this, "Esta fecha no está disponible. Seleccione una fecha entre " + 
                                    dateFormat.format(fechaDisponibleInicio) + " y " + dateFormat.format(fechaDisponibleFin), 
                                    Toast.LENGTH_LONG).show();
                            return;
                        }
                    } else {
                        android.util.Log.d("DetalleMaquinaria", "No hay rango de fechas disponible definido - permitiendo cualquier fecha");
                    }
                    
                    fechaInicio = fechaSeleccionada;
                    android.util.Log.d("DetalleMaquinaria", "Fecha inicio seleccionada: " + dateFormat.format(fechaInicio));
                    fechaInicioTextView.setText("Fecha inicio: " + dateFormat.format(fechaInicio));
                    fechaInicioTextView.setTextColor(ContextCompat.getColor(this, android.R.color.black));
                    
                    // Limpiar fecha fin si ya estaba seleccionada
                    fechaFin = null;
                    fechaFinTextView.setText("Fecha fin: No seleccionada");
                    fechaFinTextView.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray));
                    agregarCarritoButton.setEnabled(false);
                    
                    // Mostrar segundo date picker para fecha fin
                    mostrarDatePickerFin();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        // Establecer límites de fecha - solo permitir fechas dentro del rango disponible
        if (fechaDisponibleInicio != null && fechaDisponibleFin != null) {
            // La fecha mínima es la mayor entre hoy y la fecha de inicio disponible
            long minDate = Math.max(System.currentTimeMillis() - 1000, fechaDisponibleInicio.getTime());
            long maxDate = fechaDisponibleFin.getTime();
            
            datePickerDialog.getDatePicker().setMinDate(minDate);
            datePickerDialog.getDatePicker().setMaxDate(maxDate);
        } else if (fechaDisponibleInicio != null) {
            // Si solo hay fecha de inicio, no permitir fechas anteriores
            long minDate = Math.max(System.currentTimeMillis() - 1000, fechaDisponibleInicio.getTime());
            datePickerDialog.getDatePicker().setMinDate(minDate);
        } else {
            // Si no hay fechas disponibles, solo no permitir fechas pasadas
            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        }
        
        datePickerDialog.show();
    }

    private void mostrarDatePickerFin() {
        if (fechaInicio == null) {
            Toast.makeText(this, "Primero seleccione la fecha de inicio", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Obtener fechas disponibles de la maquinaria
        final Date fechaDisponibleInicio;
        final Date fechaDisponibleFin;
        if (maquinaria != null && maquinaria.getFechasDisponibles() != null && maquinaria.getFechasDisponibles().size() >= 2) {
            fechaDisponibleInicio = maquinaria.getFechasDisponibles().get(0);
            fechaDisponibleFin = maquinaria.getFechasDisponibles().get(maquinaria.getFechasDisponibles().size() - 1);
        } else {
            fechaDisponibleInicio = null;
            fechaDisponibleFin = null;
        }

        Calendar minDate = Calendar.getInstance();
        minDate.setTime(fechaInicio);
        minDate.add(Calendar.DAY_OF_MONTH, 1);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    Date fechaSeleccionada = calendar.getTime();
                    
                    // Validar que la fecha esté dentro del rango disponible (si está definido)
                    if (fechaDisponibleInicio != null && fechaDisponibleFin != null) {
                        // Comparación más permisiva: permite las fechas límite
                        boolean dentroDelRango = (fechaSeleccionada.equals(fechaDisponibleInicio) || fechaSeleccionada.after(fechaDisponibleInicio)) &&
                                                 (fechaSeleccionada.equals(fechaDisponibleFin) || fechaSeleccionada.before(fechaDisponibleFin));
                        
                        if (!dentroDelRango) {
                            android.util.Log.w("DetalleMaquinaria", "⚠ Fecha fin fuera del rango disponible: " + dateFormat.format(fechaSeleccionada));
                            Toast.makeText(this, "Esta fecha no está disponible. Seleccione una fecha entre " + 
                                    dateFormat.format(fechaDisponibleInicio) + " y " + dateFormat.format(fechaDisponibleFin), 
                                    Toast.LENGTH_LONG).show();
                            fechaFinTextView.setText("Fecha fin: No seleccionada");
                            fechaFinTextView.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
                            agregarCarritoButton.setEnabled(false);
                            return;
                        }
                    } else {
                        android.util.Log.d("DetalleMaquinaria", "No hay rango de fechas disponible definido - permitiendo cualquier fecha");
                    }
                    
                    // Validar que la fecha fin sea posterior a la fecha inicio
                    if (fechaSeleccionada.before(fechaInicio) || fechaSeleccionada.equals(fechaInicio)) {
                        Toast.makeText(this, "La fecha fin debe ser posterior a la fecha inicio", Toast.LENGTH_SHORT).show();
                        fechaFinTextView.setText("Fecha fin: No seleccionada");
                        fechaFinTextView.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
                        agregarCarritoButton.setEnabled(false);
                        return;
                    }
                    
                    fechaFin = fechaSeleccionada;
                    fechaFinTextView.setText("Fecha fin: " + dateFormat.format(fechaFin));
                    fechaFinTextView.setTextColor(ContextCompat.getColor(this, android.R.color.black));
                    
                    // Validar que ambas fechas estén dentro del rango disponible (si está definido)
                    // Si no hay rango definido, permitir y verificar en el backend
                    boolean validacionLocal = validarFechasDisponibles();
                    android.util.Log.d("DetalleMaquinaria", "Validación local de fechas: " + validacionLocal);
                    
                    if (validacionLocal) {
                        // Verificar también contra reservas existentes en el backend
                        verificarDisponibilidadReservas();
                    } else {
                        // Si la validación local falla, deshabilitar el botón
                        agregarCarritoButton.setEnabled(false);
                        android.util.Log.w("DetalleMaquinaria", "⚠ Botón deshabilitado por validación local fallida");
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        // Establecer límites de fecha - solo permitir fechas dentro del rango disponible
        long minDateMillis = minDate.getTimeInMillis();
        
        if (fechaDisponibleFin != null) {
            // No permitir fechas después de la fecha fin disponible
            long maxDateMillis = fechaDisponibleFin.getTime();
            datePickerDialog.getDatePicker().setMinDate(minDateMillis);
            datePickerDialog.getDatePicker().setMaxDate(maxDateMillis);
        } else {
            datePickerDialog.getDatePicker().setMinDate(minDateMillis);
        }
        
        datePickerDialog.show();
    }
    
    /**
     * Valida que las fechas seleccionadas estén dentro del rango disponible
     * NOTA: Esta validación es solo visual. La validación real se hace en el backend
     */
    private boolean validarFechasDisponibles() {
        if (maquinaria == null) {
            android.util.Log.w("DetalleMaquinaria", "⚠ Máquina es null - permitiendo cualquier fecha");
            return true;
        }
        
        if (maquinaria.getFechasDisponibles() == null || maquinaria.getFechasDisponibles().size() < 2) {
            // Si no hay fechas disponibles definidas, permitir cualquier fecha
            // El backend verificará si realmente están disponibles
            android.util.Log.d("DetalleMaquinaria", "No hay fechas disponibles definidas - permitiendo cualquier fecha");
            return true;
        }
        
        if (fechaInicio == null || fechaFin == null) {
            android.util.Log.w("DetalleMaquinaria", "⚠ Fechas no seleccionadas");
            return false;
        }
        
        Date fechaDisponibleInicio = maquinaria.getFechasDisponibles().get(0);
        Date fechaDisponibleFin = maquinaria.getFechasDisponibles().get(maquinaria.getFechasDisponibles().size() - 1);
        
        android.util.Log.d("DetalleMaquinaria", "Validando fechas:");
        android.util.Log.d("DetalleMaquinaria", "  Rango disponible: " + dateFormat.format(fechaDisponibleInicio) + 
                " - " + dateFormat.format(fechaDisponibleFin));
        android.util.Log.d("DetalleMaquinaria", "  Fecha inicio seleccionada: " + dateFormat.format(fechaInicio));
        android.util.Log.d("DetalleMaquinaria", "  Fecha fin seleccionada: " + dateFormat.format(fechaFin));
        
        // Verificar que ambas fechas estén dentro del rango disponible
        // Usar comparación más permisiva (incluye los límites)
        boolean fechaInicioValida = (fechaInicio.equals(fechaDisponibleInicio) || fechaInicio.after(fechaDisponibleInicio)) && 
                                     (fechaInicio.equals(fechaDisponibleFin) || fechaInicio.before(fechaDisponibleFin));
        boolean fechaFinValida = (fechaFin.equals(fechaDisponibleInicio) || fechaFin.after(fechaDisponibleInicio)) && 
                                 (fechaFin.equals(fechaDisponibleFin) || fechaFin.before(fechaDisponibleFin));
        
        android.util.Log.d("DetalleMaquinaria", "  Fecha inicio válida: " + fechaInicioValida);
        android.util.Log.d("DetalleMaquinaria", "  Fecha fin válida: " + fechaFinValida);
        
        if (!fechaInicioValida || !fechaFinValida) {
            android.util.Log.w("DetalleMaquinaria", "⚠ Fechas fuera del rango disponible");
            fechaInicioTextView.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
            fechaFinTextView.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
            Toast.makeText(this, "Las fechas seleccionadas no están disponibles. " +
                    "Deben estar entre " + dateFormat.format(fechaDisponibleInicio) + 
                    " y " + dateFormat.format(fechaDisponibleFin), Toast.LENGTH_LONG).show();
            return false;
        }
        
        // Si son válidas, restaurar color normal
        android.util.Log.d("DetalleMaquinaria", "✓ Fechas dentro del rango disponible (validación local)");
        fechaInicioTextView.setTextColor(ContextCompat.getColor(this, android.R.color.black));
        fechaFinTextView.setTextColor(ContextCompat.getColor(this, android.R.color.black));
        return true;
    }

    /**
     * Verifica si las fechas seleccionadas tienen conflictos con reservas existentes
     * NOTA: El endpoint checkAvailability del backend tiene un bug: trata las fechas "blocked" 
     * como ocupadas cuando en realidad son el período disponible. Por eso hacemos una validación
     * local primero y solo confiamos en el backend para verificar reservas reales.
     */
    private void verificarDisponibilidadReservas() {
        if (maquinaria == null || fechaInicio == null || fechaFin == null) {
            android.util.Log.w("DetalleMaquinaria", "⚠ No se puede verificar disponibilidad: datos faltantes");
            agregarCarritoButton.setEnabled(false);
            return;
        }

        android.util.Log.d("DetalleMaquinaria", "=== Verificando disponibilidad de fechas ===");
        android.util.Log.d("DetalleMaquinaria", "Machine ID: " + maquinaria.getId());
        android.util.Log.d("DetalleMaquinaria", "Fecha inicio: " + dateFormat.format(fechaInicio));
        android.util.Log.d("DetalleMaquinaria", "Fecha fin: " + dateFormat.format(fechaFin));

        // Primero verificar que las fechas estén dentro del rango disponible (validación local)
        boolean dentroDelRango = validarFechasDisponibles();
        if (!dentroDelRango) {
            android.util.Log.w("DetalleMaquinaria", "⚠ Fechas fuera del rango disponible (validación local)");
            agregarCarritoButton.setEnabled(false);
            return;
        }

        // Si están dentro del rango disponible, habilitar el botón
        // El backend validará correctamente cuando se intente crear la reserva
        // Nota: El endpoint checkAvailability puede retornar false incorrectamente porque
        // trata las fechas "blocked" como ocupadas, pero en realidad son el período disponible
        android.util.Log.d("DetalleMaquinaria", "✓ Fechas dentro del rango disponible (validación local) - habilitando botón");
        agregarCarritoButton.setEnabled(true);
        fechaInicioTextView.setTextColor(ContextCompat.getColor(this, android.R.color.black));
        fechaFinTextView.setTextColor(ContextCompat.getColor(this, android.R.color.black));
        
        // Opcionalmente, intentar verificar en el backend, pero ignorar si retorna false
        // porque el backend puede tener el bug mencionado
        apiMachineService.checkAvailability(
            maquinaria.getId(),
            fechaInicio,
            fechaFin,
            new ApiMachineService.BooleanCallback() {
                @Override
                public void onSuccess(boolean disponible) {
                    handler.post(() -> {
                        android.util.Log.d("DetalleMaquinaria", "Respuesta de checkAvailability: " + (disponible ? "DISPONIBLE" : "NO DISPONIBLE"));
                        // NOTA: Ignoramos el resultado del backend porque tiene un bug:
                        // trata las fechas "blocked" (período disponible) como ocupadas.
                        // La validación local ya confirmó que las fechas están en el rango disponible.
                        // El backend validará correctamente al crear la reserva.
                        android.util.Log.d("DetalleMaquinaria", "✓ Validación local exitosa - el botón ya está habilitado");
                        android.util.Log.d("DetalleMaquinaria", "  (Ignorando resultado del backend debido a bug conocido)");
                    });
                }

                @Override
                public void onError(String error) {
                    handler.post(() -> {
                        android.util.Log.w("DetalleMaquinaria", "⚠ Error verificando en backend: " + error);
                        android.util.Log.d("DetalleMaquinaria", "  (El botón ya está habilitado por validación local)");
                        // No hacer nada - el botón ya está habilitado por la validación local
                    });
                }
            }
        );
    }

    private void agregarAlCarrito() {
        if (maquinaria == null) {
            Toast.makeText(this, "Error: No hay información de la maquinaria", Toast.LENGTH_SHORT).show();
            return;
        }

        if (fechaInicio == null || fechaFin == null) {
            Toast.makeText(this, "Por favor seleccione las fechas", Toast.LENGTH_SHORT).show();
            return;
        }

        if (fechaFin.before(fechaInicio) || fechaFin.equals(fechaInicio)) {
            Toast.makeText(this, "La fecha fin debe ser posterior a la fecha inicio", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validar que las fechas estén dentro del rango disponible
        if (!validarFechasDisponibles()) {
            // El mensaje de error ya se muestra en validarFechasDisponibles
            return;
        }

        // NOTA: El endpoint checkAvailability del backend tiene un bug conocido:
        // trata las fechas "blocked" (período disponible) como ocupadas.
        // Por eso procedemos directamente a agregar al carrito si la validación local pasó.
        // El backend validará correctamente cuando se intente crear la reserva (booking).
        android.util.Log.d("DetalleMaquinaria", "✓ Validación local exitosa - procediendo a agregar al carrito");
        agregarAlCarritoValidado();
    }

    private void agregarAlCarritoValidado() {
        // Calcular días
        long diff = fechaFin.getTime() - fechaInicio.getTime();
        int dias = (int) (diff / (1000 * 60 * 60 * 24));

        if (dias <= 0) {
            agregarCarritoButton.setEnabled(true);
            agregarCarritoButton.setText("Agregar al Carrito");
            Toast.makeText(this, "Debe seleccionar al menos 1 día", Toast.LENGTH_SHORT).show();
            return;
        }

        // Crear item del carrito
        String imagenUrl = (maquinaria.getImagenes() != null && !maquinaria.getImagenes().isEmpty()) ?
                maquinaria.getImagenes().get(0) : "";

        ItemCarrito item = new ItemCarrito(
                maquinaria.getId(),
                maquinaria.getNombre(),
                imagenUrl,
                fechaInicio,
                fechaFin,
                dias,
                maquinaria.getPrecioPorDia()
        );

        // Agregar al carrito
        carritoManager.addItem(item);
        Toast.makeText(this, "Agregado al carrito", Toast.LENGTH_SHORT).show();
        
        // Restaurar botón
        agregarCarritoButton.setEnabled(false);
        agregarCarritoButton.setText("Agregar al Carrito");
        fechaInicio = null;
        fechaFin = null;
        fechaInicioTextView.setText("Fecha inicio: No seleccionada");
        fechaFinTextView.setText("Fecha fin: No seleccionada");
        fechaInicioTextView.setTextColor(ContextCompat.getColor(this, android.R.color.black));
        fechaFinTextView.setTextColor(ContextCompat.getColor(this, android.R.color.black));
    }
}

