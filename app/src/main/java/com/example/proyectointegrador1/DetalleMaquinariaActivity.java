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
import com.example.proyectointegrador1.models.ItemCarrito;
import com.example.proyectointegrador1.models.Maquinaria;
import com.example.proyectointegrador1.models.Placa;
import com.example.proyectointegrador1.models.Reserva;
import com.example.proyectointegrador1.services.MaquinariaService;
import com.example.proyectointegrador1.services.ReservaService;
import com.example.proyectointegrador1.utils.CarritoManager;
import com.example.proyectointegrador1.utils.SessionManager;
import android.os.Handler;
import java.util.List;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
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
    private ReservaService reservaService;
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
        reservaService = new ReservaService(this);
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
        MaquinariaService service = new MaquinariaService(this);
        service.getMaquinariaById(id, new MaquinariaService.SingleMaquinariaCallback() {
            @Override
            public void onSuccess(Maquinaria maq) {
                maquinaria = maq;
                mostrarDatos();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(DetalleMaquinariaActivity.this, error, Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void mostrarDatos() {
        if (maquinaria == null) return;

        nombreTextView.setText(maquinaria.getNombre());
        categoriaTextView.setText("Categoría: " + maquinaria.getCategoria());
        tipoTextView.setText("Tipo: " + maquinaria.getTipo());
        ubicacionTextView.setText("Ubicación: " + maquinaria.getUbicacion());
        
        // Mostrar descripción
        if (maquinaria.getDescripcion() != null && !maquinaria.getDescripcion().isEmpty()) {
            descripcionTextView.setText(maquinaria.getDescripcion());
        } else {
            descripcionTextView.setText("Sin descripción disponible");
        }

        // Mostrar método de pago
        String metodoPago = "Método de Pago: ";
        if (maquinaria.getMetodoPago() != null) {
            switch (maquinaria.getMetodoPago()) {
                case Maquinaria.METODO_POR_DIAS:
                    metodoPago += "Por Días";
                    break;
                case Maquinaria.METODO_POR_HECTAREAS:
                    metodoPago += "Por Hectáreas Trabajadas";
                    break;
                case Maquinaria.METODO_FIJO:
                    metodoPago += "Precio Fijo";
                    break;
                default:
                    metodoPago += "Por Días";
            }
        } else {
            metodoPago += "Por Días";
        }
        metodoPagoTextView.setText(metodoPago);

        // Mostrar área si el método es por hectáreas
        if (maquinaria.getMetodoPago() != null && 
            maquinaria.getMetodoPago().equals(Maquinaria.METODO_POR_HECTAREAS) &&
            maquinaria.getAreaHectareas() > 0) {
            areaTextView.setText(String.format(Locale.getDefault(), 
                "Área disponible: %.4f hectáreas (%.2f m²)", 
                maquinaria.getAreaHectareas(), 
                maquinaria.getAreaHectareas() * 10000));
            areaTextView.setVisibility(View.VISIBLE);
        } else {
            areaTextView.setVisibility(View.GONE);
        }

        // Mostrar precio según método de pago
        String precioStr;
        if (maquinaria.getMetodoPago() != null && maquinaria.getMetodoPago().equals(Maquinaria.METODO_POR_HECTAREAS)) {
            precioStr = "Bs. " + String.format(Locale.getDefault(), "%.2f", maquinaria.getPrecioPorDia()) + "/hectárea";
        } else if (maquinaria.getMetodoPago() != null && maquinaria.getMetodoPago().equals(Maquinaria.METODO_FIJO)) {
            precioStr = "Bs. " + String.format(Locale.getDefault(), "%.2f", maquinaria.getPrecioPorDia()) + " (Precio Fijo)";
        } else {
            precioStr = "Bs. " + String.format(Locale.getDefault(), "%.2f", maquinaria.getPrecioPorDia()) + "/día";
        }
        precioTextView.setText(precioStr);

        // Mostrar fechas disponibles
        if (maquinaria.getFechasDisponibles() != null && maquinaria.getFechasDisponibles().size() >= 2) {
            Date fechaInicio = maquinaria.getFechasDisponibles().get(0);
            Date fechaFin = maquinaria.getFechasDisponibles().get(maquinaria.getFechasDisponibles().size() - 1);
            String fechasStr = "Disponible desde: " + dateFormat.format(fechaInicio) + " hasta: " + dateFormat.format(fechaFin);
            fechasDisponiblesTextView.setText(fechasStr);
        } else {
            fechasDisponiblesTextView.setText("Disponible: Consultar fechas");
        }

        // Cargar imagen desde ruta o URI
        if (maquinaria.getImagenes() != null && !maquinaria.getImagenes().isEmpty()) {
            String imagenPath = maquinaria.getImagenes().get(0);
            if (imagenPath != null && !imagenPath.isEmpty()) {
                try {
                    Bitmap bitmap = null;
                    
                    // Verificar si es una ruta de archivo interno
                    File imageFile = new File(imagenPath);
                    if (imageFile.exists()) {
                        // Cargar desde archivo interno
                        bitmap = BitmapFactory.decodeFile(imagenPath);
                    } else {
                        // Intentar cargar desde URI de contenido
                        try {
                            Uri uri = Uri.parse(imagenPath);
                            bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                        } catch (Exception e) {
                            android.util.Log.w("DetalleMaquinaria", "No se pudo cargar imagen desde URI: " + imagenPath);
                        }
                    }
                    
                    if (bitmap != null) {
                        imagenImageView.setImageBitmap(bitmap);
                    } else {
                        imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
                    }
                } catch (Exception e) {
                    android.util.Log.e("DetalleMaquinaria", "Error cargando imagen: " + e.getMessage());
                    imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            } else {
                imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } else {
            imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
        }
        
        // Mostrar placas
        if (maquinaria.getPlacas() != null && !maquinaria.getPlacas().isEmpty()) {
            tituloPlacasTextView.setVisibility(View.VISIBLE);
            placasRecyclerView.setVisibility(View.VISIBLE);
            // Crear nuevo adapter con las placas (null = no se pueden eliminar en vista de detalle)
            placaAdapter = new PlacaAdapter(maquinaria.getPlacas(), null);
            placasRecyclerView.setAdapter(placaAdapter);
            placaAdapter.notifyDataSetChanged();
        } else {
            tituloPlacasTextView.setVisibility(View.GONE);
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
                    if (fechaDisponibleInicio != null && fechaDisponibleFin != null) {
                        if (fechaSeleccionada.before(fechaDisponibleInicio) || fechaSeleccionada.after(fechaDisponibleFin)) {
                            Toast.makeText(this, "Esta fecha no está disponible. Seleccione una fecha entre " + 
                                    dateFormat.format(fechaDisponibleInicio) + " y " + dateFormat.format(fechaDisponibleFin), 
                                    Toast.LENGTH_LONG).show();
                            return;
                        }
                    }
                    
                    fechaInicio = fechaSeleccionada;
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
                    
                    // Validar que la fecha esté dentro del rango disponible
                    if (fechaDisponibleInicio != null && fechaDisponibleFin != null) {
                        if (fechaSeleccionada.before(fechaDisponibleInicio) || fechaSeleccionada.after(fechaDisponibleFin)) {
                            Toast.makeText(this, "Esta fecha no está disponible. Seleccione una fecha entre " + 
                                    dateFormat.format(fechaDisponibleInicio) + " y " + dateFormat.format(fechaDisponibleFin), 
                                    Toast.LENGTH_LONG).show();
                            fechaFinTextView.setText("Fecha fin: No seleccionada");
                            fechaFinTextView.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
                            agregarCarritoButton.setEnabled(false);
                            return;
                        }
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
                    
                    // Validar que ambas fechas estén dentro del rango disponible
                    if (validarFechasDisponibles()) {
                        // Verificar también contra reservas existentes
                        verificarDisponibilidadReservas();
                    } else {
                        agregarCarritoButton.setEnabled(false);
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
     */
    private boolean validarFechasDisponibles() {
        if (maquinaria == null || maquinaria.getFechasDisponibles() == null || 
            maquinaria.getFechasDisponibles().size() < 2) {
            // Si no hay fechas disponibles definidas, permitir cualquier fecha
            return true;
        }
        
        if (fechaInicio == null || fechaFin == null) {
            return false;
        }
        
        Date fechaDisponibleInicio = maquinaria.getFechasDisponibles().get(0);
        Date fechaDisponibleFin = maquinaria.getFechasDisponibles().get(maquinaria.getFechasDisponibles().size() - 1);
        
        // Verificar que ambas fechas estén dentro del rango disponible
        boolean fechaInicioValida = !fechaInicio.before(fechaDisponibleInicio) && !fechaInicio.after(fechaDisponibleFin);
        boolean fechaFinValida = !fechaFin.before(fechaDisponibleInicio) && !fechaFin.after(fechaDisponibleFin);
        
        if (!fechaInicioValida || !fechaFinValida) {
            fechaInicioTextView.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
            fechaFinTextView.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
            Toast.makeText(this, "Las fechas seleccionadas no están disponibles. " +
                    "Deben estar entre " + dateFormat.format(fechaDisponibleInicio) + 
                    " y " + dateFormat.format(fechaDisponibleFin), Toast.LENGTH_LONG).show();
            return false;
        }
        
        // Si son válidas, restaurar color normal
        fechaInicioTextView.setTextColor(ContextCompat.getColor(this, android.R.color.black));
        fechaFinTextView.setTextColor(ContextCompat.getColor(this, android.R.color.black));
        return true;
    }

    /**
     * Verifica si las fechas seleccionadas tienen conflictos con reservas existentes
     */
    private void verificarDisponibilidadReservas() {
        if (maquinaria == null || fechaInicio == null || fechaFin == null) {
            agregarCarritoButton.setEnabled(false);
            return;
        }

        reservaService.verificarDisponibilidadFechas(
            maquinaria.getId(),
            fechaInicio,
            fechaFin,
            handler,
            new ReservaService.OnDisponibilidadChecked() {
                @Override
                public void onDisponible() {
                    agregarCarritoButton.setEnabled(true);
                    fechaInicioTextView.setTextColor(ContextCompat.getColor(DetalleMaquinariaActivity.this, android.R.color.black));
                    fechaFinTextView.setTextColor(ContextCompat.getColor(DetalleMaquinariaActivity.this, android.R.color.black));
                }

                @Override
                public void onNoDisponible(String motivo) {
                    agregarCarritoButton.setEnabled(false);
                    fechaInicioTextView.setTextColor(ContextCompat.getColor(DetalleMaquinariaActivity.this, android.R.color.holo_red_dark));
                    fechaFinTextView.setTextColor(ContextCompat.getColor(DetalleMaquinariaActivity.this, android.R.color.holo_red_dark));
                    Toast.makeText(DetalleMaquinariaActivity.this, motivo, Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String error) {
                    // En caso de error, habilitar el botón pero mostrar advertencia
                    agregarCarritoButton.setEnabled(true);
                    android.util.Log.w("DetalleMaquinaria", "Error verificando disponibilidad: " + error);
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

        // Verificar disponibilidad contra reservas existentes
        agregarCarritoButton.setEnabled(false);
        agregarCarritoButton.setText("Verificando...");
        
        reservaService.verificarDisponibilidadFechas(
            maquinaria.getId(),
            fechaInicio,
            fechaFin,
            handler,
            new ReservaService.OnDisponibilidadChecked() {
                @Override
                public void onDisponible() {
                    // Las fechas están disponibles, proceder a agregar al carrito
                    agregarAlCarritoValidado();
                }

                @Override
                public void onNoDisponible(String motivo) {
                    agregarCarritoButton.setEnabled(true);
                    agregarCarritoButton.setText("Agregar al Carrito");
                    Toast.makeText(DetalleMaquinariaActivity.this, motivo, Toast.LENGTH_LONG).show();
                    fechaInicioTextView.setTextColor(ContextCompat.getColor(DetalleMaquinariaActivity.this, android.R.color.holo_red_dark));
                    fechaFinTextView.setTextColor(ContextCompat.getColor(DetalleMaquinariaActivity.this, android.R.color.holo_red_dark));
                }

                @Override
                public void onError(String error) {
                    agregarCarritoButton.setEnabled(true);
                    agregarCarritoButton.setText("Agregar al Carrito");
                    Toast.makeText(DetalleMaquinariaActivity.this, error, Toast.LENGTH_SHORT).show();
                }
            }
        );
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

