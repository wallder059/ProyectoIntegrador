package com.example.proyectointegrador1;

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
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.proyectointegrador1.models.Maquinaria;
import com.example.proyectointegrador1.models.Usuario;
import com.example.proyectointegrador1.services.MaquinariaService;
import com.example.proyectointegrador1.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class PublicarMaquinariaActivity extends AppCompatActivity {

    private TextInputEditText nombreEditText;
    private TextInputEditText descripcionEditText;
    private TextInputEditText precioEditText;
    private TextInputEditText ubicacionEditText;
    private TextInputEditText tipoEditText;
    private Spinner categoriaSpinner;
    private MaterialButton publicarButton;
    private ImageView imagenImageView;
    private MaterialButton seleccionarImagenButton;

    private MaquinariaService maquinariaService;
    private SessionManager sessionManager;
    private Usuario usuarioActual;
    private Uri imagenUri;
    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int SELECT_LOCATION_REQUEST = 2;
    private double latitud = 0;
    private double longitud = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publicar_maquinaria);

        // Inicializar servicios
        sessionManager = new SessionManager(this);
        maquinariaService = new MaquinariaService(this);
        usuarioActual = sessionManager.getCurrentUser();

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

        // Configurar botón de imagen
        setupImagenButton();

        // Configurar botón de ubicación
        setupUbicacionButton();

        // Configurar botón
        setupButton();
    }

    private void initViews() {
        nombreEditText = findViewById(R.id.nombreEditText);
        descripcionEditText = findViewById(R.id.descripcionEditText);
        precioEditText = findViewById(R.id.precioEditText);
        ubicacionEditText = findViewById(R.id.ubicacionEditText);
        tipoEditText = findViewById(R.id.tipoEditText);
        categoriaSpinner = findViewById(R.id.categoriaSpinner);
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
        ArrayAdapter<String> categoriaAdapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_item, categorias);
        categoriaAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categoriaSpinner.setAdapter(categoriaAdapter);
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
<<<<<<< HEAD
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
=======
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
        startActivityForResult(Intent.createChooser(intent, "Selecciona una imagen"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imagenUri = data.getData();
<<<<<<< HEAD
            
            // Solicitar permiso persistente para la URI (necesario en Android 10+)
            try {
                int flags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
                getContentResolver().takePersistableUriPermission(imagenUri, flags);
                android.util.Log.d("PublicarMaquinariaActivity", "Permiso persistente obtenido para: " + imagenUri.toString());
            } catch (SecurityException e) {
                android.util.Log.w("PublicarMaquinariaActivity", "No se pudo obtener permiso persistente: " + e.getMessage());
            }
            
=======
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imagenUri);
                imagenImageView.setImageBitmap(bitmap);
                seleccionarImagenButton.setVisibility(View.GONE);
                Toast.makeText(this, getString(R.string.imagen_seleccionada), Toast.LENGTH_SHORT).show();
<<<<<<< HEAD
                android.util.Log.d("PublicarMaquinariaActivity", "Imagen cargada correctamente. URI: " + imagenUri.toString());
            } catch (IOException e) {
                android.util.Log.e("PublicarMaquinariaActivity", "Error al cargar la imagen: " + e.getMessage());
=======
            } catch (IOException e) {
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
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
        String tipo = tipoEditText.getText().toString().trim();
        String categoria = categoriaSpinner.getSelectedItem().toString();

        if (nombre.isEmpty() || descripcion.isEmpty() || precioStr.isEmpty() || ubicacion.isEmpty() || tipo.isEmpty()) {
            Toast.makeText(this, getString(R.string.completa_campos), Toast.LENGTH_SHORT).show();
            return;
        }

        // Validar que se haya seleccionado una ubicación en el mapa
        if (latitud == 0 && longitud == 0) {
            Toast.makeText(this, getString(R.string.selecciona_ubicacion_primero), Toast.LENGTH_SHORT).show();
            return;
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
            List<String> imagenes = new ArrayList<>();
            imagenes.add(imagenUri.toString()); // Guardamos la URI como string
            maquinaria.setImagenes(imagenes);
        } else {
            // Si no hay imagen, dejar lista vacía
            maquinaria.setImagenes(new ArrayList<>());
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
}

