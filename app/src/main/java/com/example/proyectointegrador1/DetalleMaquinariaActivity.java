package com.example.proyectointegrador1;

import android.app.DatePickerDialog;
<<<<<<< HEAD
import android.net.Uri;
=======
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

<<<<<<< HEAD
import com.bumptech.glide.Glide;

=======
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
import com.example.proyectointegrador1.models.ItemCarrito;
import com.example.proyectointegrador1.models.Maquinaria;
import com.example.proyectointegrador1.services.MaquinariaService;
import com.example.proyectointegrador1.utils.CarritoManager;
import com.example.proyectointegrador1.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DetalleMaquinariaActivity extends AppCompatActivity {

    private TextView nombreTextView;
    private TextView categoriaTextView;
    private TextView tipoTextView;
    private TextView descripcionTextView;
    private TextView precioTextView;
    private TextView ubicacionTextView;
    private TextView fechaInicioTextView;
    private TextView fechaFinTextView;
    private Button seleccionarFechasButton;
    private Button agregarCarritoButton;
    private ImageView imagenImageView;

    private Maquinaria maquinaria;
    private Date fechaInicio;
    private Date fechaFin;
    private Calendar calendar;
    private SimpleDateFormat dateFormat;
    private CarritoManager carritoManager;
    private SessionManager sessionManager;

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
        calendar = Calendar.getInstance();
        dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        // Verificar si es cliente (solo clientes pueden agregar al carrito)
        if (!sessionManager.isCliente()) {
<<<<<<< HEAD
            // Si es prestador, ocultar botones y secciones de reserva
            findViewById(R.id.agregarCarritoButton).setVisibility(View.GONE);
            findViewById(R.id.seleccionarFechasButton).setVisibility(View.GONE);
            // Ocultar también los TextViews de fechas
            findViewById(R.id.fechasLabel).setVisibility(View.GONE);
            findViewById(R.id.fechaInicioTextView).setVisibility(View.GONE);
            findViewById(R.id.fechaFinTextView).setVisibility(View.GONE);
=======
            // Si es prestador, ocultar botón de agregar al carrito
            findViewById(R.id.agregarCarritoButton).setVisibility(View.GONE);
            findViewById(R.id.seleccionarFechasButton).setVisibility(View.GONE);
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
        }

        // Obtener ID de maquinaria del Intent
        String maquinariaId = getIntent().getStringExtra("MAQUINARIA_ID");
<<<<<<< HEAD
        android.util.Log.d("DetalleMaquinariaActivity", "ID recibido: " + maquinariaId);
=======
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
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
        precioTextView = findViewById(R.id.precioTextView);
        ubicacionTextView = findViewById(R.id.ubicacionTextView);
        fechaInicioTextView = findViewById(R.id.fechaInicioTextView);
        fechaFinTextView = findViewById(R.id.fechaFinTextView);
        seleccionarFechasButton = findViewById(R.id.seleccionarFechasButton);
        agregarCarritoButton = findViewById(R.id.agregarCarritoButton);
        imagenImageView = findViewById(R.id.imagenImageView);
    }

    private void cargarMaquinaria(String id) {
<<<<<<< HEAD
        android.util.Log.d("DetalleMaquinariaActivity", "Cargando maquinaria con ID: " + id);
=======
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
        MaquinariaService service = new MaquinariaService(this);
        service.getMaquinariaById(id, new MaquinariaService.SingleMaquinariaCallback() {
            @Override
            public void onSuccess(Maquinaria maq) {
<<<<<<< HEAD
                if (maq == null) {
                    android.util.Log.e("DetalleMaquinariaActivity", "Maquinaria es null!");
                    Toast.makeText(DetalleMaquinariaActivity.this, "Error: Maquinaria no encontrada", Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
                android.util.Log.d("DetalleMaquinariaActivity", "Maquinaria cargada - ID: " + maq.getId() + ", Nombre: " + maq.getNombre());
=======
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
                maquinaria = maq;
                mostrarDatos();
            }

            @Override
            public void onError(String error) {
<<<<<<< HEAD
                android.util.Log.e("DetalleMaquinariaActivity", "Error cargando maquinaria: " + error);
=======
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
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
<<<<<<< HEAD
        
        // Mostrar descripción completa
        String descripcion = maquinaria.getDescripcion();
        android.util.Log.d("DetalleMaquinariaActivity", "Descripción cargada - Longitud: " + 
                (descripcion != null ? descripcion.length() : 0) + ", Contenido: " + descripcion);
        
        if (descripcion != null && !descripcion.isEmpty()) {
            descripcionTextView.setText(descripcion);
        } else {
            descripcionTextView.setText("Sin descripción disponible");
        }
        
        precioTextView.setText("$" + String.format("%.2f", maquinaria.getPrecioPorDia()) + " USD/día");
        ubicacionTextView.setText("Ubicación: " + maquinaria.getUbicacion());

        // Cargar imagen con Glide
        if (maquinaria.getImagenes() != null && !maquinaria.getImagenes().isEmpty() && maquinaria.getImagenes().get(0) != null) {
            String imagenUriString = maquinaria.getImagenes().get(0);
            android.util.Log.d("DetalleMaquinariaActivity", "URI de imagen: " + imagenUriString);
            try {
                Uri imagenUri = Uri.parse(imagenUriString);
                
                // Intentar cargar con Glide
                Glide.with(this)
                        .load(imagenUri)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_menu_gallery)
                        .centerCrop()
                        .into(imagenImageView);
                
                android.util.Log.d("DetalleMaquinariaActivity", "Imagen cargada con Glide");
            } catch (Exception e) {
                android.util.Log.e("DetalleMaquinariaActivity", "Error cargando imagen con Glide: " + e.getMessage(), e);
                // Intentar cargar directamente desde ContentResolver como fallback
                try {
                    Uri imagenUri = Uri.parse(imagenUriString);
                    android.graphics.Bitmap bitmap = android.provider.MediaStore.Images.Media.getBitmap(getContentResolver(), imagenUri);
                    imagenImageView.setImageBitmap(bitmap);
                    android.util.Log.d("DetalleMaquinariaActivity", "Imagen cargada con ContentResolver");
                } catch (Exception e2) {
                    android.util.Log.e("DetalleMaquinariaActivity", "Error cargando imagen con ContentResolver: " + e2.getMessage(), e2);
                    imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            }
        } else {
            android.util.Log.d("DetalleMaquinariaActivity", "No hay imágenes disponibles para esta maquinaria");
            imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
=======
        descripcionTextView.setText(maquinaria.getDescripcion());
        precioTextView.setText("$" + String.format("%.2f", maquinaria.getPrecioPorDia()) + " USD/día");
        ubicacionTextView.setText("Ubicación: " + maquinaria.getUbicacion());

        // TODO: Cargar imagen con Glide o similar
        if (maquinaria.getImagenes() != null && !maquinaria.getImagenes().isEmpty()) {
            // imagenImageView.setImageURI(Uri.parse(maquinaria.getImagenes().get(0)));
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
        }
    }

    private void mostrarDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    fechaInicio = calendar.getTime();
                    fechaInicioTextView.setText("Fecha inicio: " + dateFormat.format(fechaInicio));
                    
                    // Mostrar segundo date picker para fecha fin
                    mostrarDatePickerFin();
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
                    fechaFinTextView.setText("Fecha fin: " + dateFormat.format(fechaFin));
                    
                    // Habilitar botón de agregar al carrito
                    agregarCarritoButton.setEnabled(true);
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

        // Calcular días
        long diff = fechaFin.getTime() - fechaInicio.getTime();
        int dias = (int) (diff / (1000 * 60 * 60 * 24));

        if (dias <= 0) {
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
        
        // Deshabilitar botón temporalmente
        agregarCarritoButton.setEnabled(false);
        fechaInicio = null;
        fechaFin = null;
        fechaInicioTextView.setText("Fecha inicio: No seleccionada");
        fechaFinTextView.setText("Fecha fin: No seleccionada");
    }
}

