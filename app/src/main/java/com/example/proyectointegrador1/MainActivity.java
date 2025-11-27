package com.example.proyectointegrador1;

import android.content.Intent;
<<<<<<< HEAD
import android.net.Uri;
=======
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
<<<<<<< HEAD
import android.widget.ImageView;
=======
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.HorizontalScrollView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

<<<<<<< HEAD
import com.bumptech.glide.Glide;
=======
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
import com.example.proyectointegrador1.adapters.MaquinariaCardAdapter;
import com.example.proyectointegrador1.models.Maquinaria;
import com.example.proyectointegrador1.services.AuthService;
import com.example.proyectointegrador1.services.MaquinariaService;
import com.example.proyectointegrador1.utils.CarritoManager;
import com.example.proyectointegrador1.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private AuthService authService;
    private MaquinariaService maquinariaService;
    private CarritoManager carritoManager;
    
    private EditText searchEditText;
    private RecyclerView semillaRecyclerView;
    private RecyclerView canaRecyclerView;
    private TextView section1Title;
    private TextView section2Title;
    private TextView section3Title;
    private View category1, category2, category3;
    
    private List<Maquinaria> todasLasMaquinarias;
    private List<Maquinaria> maquinariasSemilla;
    private List<Maquinaria> maquinariasCana;
    private List<Maquinaria> maquinariasServicio;
    
    private MaquinariaCardAdapter semillaAdapter;
    private MaquinariaCardAdapter canaAdapter;
    
    private String categoriaFiltro = null; // null = todas, "SEMILLAS", "CAÑA", "SERVICIO"

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicializar servicios
        sessionManager = new SessionManager(this);
        authService = new AuthService(this);
        maquinariaService = new MaquinariaService(this);
        carritoManager = new CarritoManager(this);
        
        // La base de datos se inicializa automáticamente con datos de ejemplo
        // cuando se crea DatabaseHelper por primera vez

        // Verificar si hay sesión activa
        if (!authService.isLoggedIn() || !sessionManager.isLoggedIn()) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        // Inicializar vistas
        initViews();
        
        // Configurar RecyclerViews
        setupRecyclerViews();
        
        // Configurar navegación del bottom bar
        setupBottomBarNavigation();
        
        // Configurar categorías
        setupCategorias();
        
        // Configurar búsqueda
        setupSearch();
        
        // Cargar maquinarias
        cargarMaquinarias();
        
        // Hacer las cards del XML clickeables (si existen)
        hacerCardsXMLClickeables();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Verificar sesión cada vez que se resume la actividad
        if (!authService.isLoggedIn() || !sessionManager.isLoggedIn()) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }
        // Recargar maquinarias cuando se vuelve a la actividad
        // (útil cuando se publica una nueva maquinaria)
        cargarMaquinarias();
    }
    
    private void hacerCardsXMLClickeables() {
        // Las cards estáticas del XML han sido eliminadas
        // Solo se mostrarán las cards dinámicas creadas desde la base de datos
    }

    private void initViews() {
        searchEditText = findViewById(R.id.searchEditText);
        section1Title = findViewById(R.id.section1Title);
        section2Title = findViewById(R.id.section2Title);
        section3Title = findViewById(R.id.section3Title);
        category1 = findViewById(R.id.category1);
        category2 = findViewById(R.id.category2);
        category3 = findViewById(R.id.category3);
        
        // Obtener RecyclerViews desde los HorizontalScrollView
        // Como no podemos usar RecyclerView dentro de HorizontalScrollView fácilmente,
        // vamos a usar los LinearLayout existentes y crear cards programáticamente
    }

    private void setupRecyclerViews() {
        // Para simplificar, usaremos los LinearLayout existentes
        // En producción, sería mejor usar RecyclerView horizontal
    }

    private void setupCategorias() {
        // Categoría 1 - Caña
        category1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                filtrarPorCategoria(Maquinaria.CATEGORIA_CANA);
            }
        });

        // Categoría 2 - Semillas
        category2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                filtrarPorCategoria(Maquinaria.CATEGORIA_SEMILLAS);
            }
        });

        // Categoría 3 - Servicio
        category3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                filtrarPorCategoria(Maquinaria.CATEGORIA_SERVICIO);
            }
        });
    }

    private void filtrarPorCategoria(String categoria) {
        categoriaFiltro = categoria;
        searchEditText.setText(""); // Limpiar búsqueda
        
        if (categoria == null) {
            // Mostrar todas
            mostrarMaquinariasAgrupadas();
        } else {
            // Filtrar por categoría
            maquinariaService.getMaquinariasByCategoria(categoria, new MaquinariaService.MaquinariaCallback() {
                @Override
                public void onSuccess(List<Maquinaria> maquinarias) {
                    // Mostrar solo las de esta categoría
                    mostrarMaquinariasFiltradas(maquinarias, categoria);
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(MainActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void setupBottomBarNavigation() {
        // Botón Menú - Para prestadores muestra "Publicar", para clientes muestra "Menú"
        View menuButton = findViewById(R.id.menuButton);
        TextView menuText = findViewById(R.id.menuText);
        
        if (sessionManager.isPrestador()) {
            // Para prestadores: cambiar texto a "Publicar"
            menuText.setText("Publicar");
            menuButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, PublicarMaquinariaActivity.class);
                    startActivity(intent);
                }
            });
        } else {
<<<<<<< HEAD
            // Para clientes: menú normal - navegar a MainActivity
=======
            // Para clientes: menú normal
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
            menuText.setText(getString(R.string.menu));
            menuButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
<<<<<<< HEAD
                    // Si ya estamos en MainActivity, solo refrescar
                    // Si estamos en otra actividad, navegar a MainActivity
                    Intent intent = new Intent(MainActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    // Refrescar datos
                    cargarMaquinarias();
=======
                    Toast.makeText(MainActivity.this, "Menú - Próximamente", Toast.LENGTH_SHORT).show();
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
                }
            });
        }

        // Botón Carrito - Solo visible para clientes
        View cartButton = findViewById(R.id.cartButton);
        if (sessionManager.isCliente()) {
            cartButton.setVisibility(View.VISIBLE);
            cartButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, CarritoActivity.class);
                    startActivity(intent);
                }
            });
        } else {
            // Ocultar carrito para prestadores
            cartButton.setVisibility(View.GONE);
        }

        // Botón Perfil
        findViewById(R.id.profileButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, PerfilActivity.class);
                startActivity(intent);
            }
        });
    }

    private void setupSearch() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String searchText = s.toString().trim();
                if (searchText.isEmpty()) {
                    // Mostrar todas las maquinarias agrupadas
                    categoriaFiltro = null;
                    mostrarMaquinariasAgrupadas();
                } else {
                    // Buscar
                    buscarMaquinarias(searchText);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void cargarMaquinarias() {
        maquinariaService.getAllMaquinarias(new MaquinariaService.MaquinariaCallback() {
            @Override
            public void onSuccess(List<Maquinaria> maquinarias) {
                todasLasMaquinarias = maquinarias;
                // Filtrar nulls por si acaso
                if (todasLasMaquinarias != null) {
                    todasLasMaquinarias.removeIf(m -> m == null);
                }
                filtrarPorCategoria();
                mostrarMaquinariasAgrupadas();
                
                // Debug: mostrar cantidad
                if (todasLasMaquinarias != null && !todasLasMaquinarias.isEmpty()) {
                    android.util.Log.d("MainActivity", "Maquinarias cargadas: " + todasLasMaquinarias.size());
                }
            }

            @Override
            public void onError(String error) {
                // Si no hay datos, mostrar mensaje
                android.util.Log.e("MainActivity", "Error cargando maquinarias: " + error);
                Toast.makeText(MainActivity.this, 
                        "No hay maquinarias disponibles. " + error, 
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void filtrarPorCategoria() {
        maquinariasSemilla = new ArrayList<>();
        maquinariasCana = new ArrayList<>();
        maquinariasServicio = new ArrayList<>();
        
        if (todasLasMaquinarias != null) {
            for (Maquinaria m : todasLasMaquinarias) {
                if (m == null) continue; // Saltar si es null
                if (Maquinaria.CATEGORIA_SEMILLAS.equals(m.getCategoria())) {
                    maquinariasSemilla.add(m);
                } else if (Maquinaria.CATEGORIA_CANA.equals(m.getCategoria())) {
                    maquinariasCana.add(m);
                } else if (Maquinaria.CATEGORIA_SERVICIO.equals(m.getCategoria())) {
                    maquinariasServicio.add(m);
                }
            }
        }
    }

    private void mostrarMaquinariasAgrupadas() {
        // Limpiar contenedores primero
        limpiarContenedores();
        
        // Mostrar sección de semillas
        if (maquinariasSemilla != null && !maquinariasSemilla.isEmpty()) {
            section1Title.setText(getString(R.string.maquinaria_semilla));
            section1Title.setVisibility(View.VISIBLE);
            findViewById(R.id.semillaScrollView).setVisibility(View.VISIBLE);
            LinearLayout semillaContainer = (LinearLayout) ((android.widget.HorizontalScrollView) 
                    findViewById(R.id.semillaScrollView)).getChildAt(0);
            if (semillaContainer != null) {
                crearCardsEnContenedor(maquinariasSemilla, semillaContainer);
            }
        } else {
            section1Title.setVisibility(View.GONE);
            findViewById(R.id.semillaScrollView).setVisibility(View.GONE);
        }
        
        // Mostrar sección de caña
        if (maquinariasCana != null && !maquinariasCana.isEmpty()) {
            section2Title.setText(getString(R.string.maquinaria_cana));
            section2Title.setVisibility(View.VISIBLE);
            findViewById(R.id.canaScrollView).setVisibility(View.VISIBLE);
            LinearLayout canaContainer = (LinearLayout) ((android.widget.HorizontalScrollView) 
                    findViewById(R.id.canaScrollView)).getChildAt(0);
            if (canaContainer != null) {
                crearCardsEnContenedor(maquinariasCana, canaContainer);
            }
        } else {
            section2Title.setVisibility(View.GONE);
            findViewById(R.id.canaScrollView).setVisibility(View.GONE);
        }
        
        // Mostrar sección de servicio
        if (maquinariasServicio != null && !maquinariasServicio.isEmpty()) {
            section3Title.setText("Servicios");
            section3Title.setVisibility(View.VISIBLE);
            findViewById(R.id.servicioScrollView).setVisibility(View.VISIBLE);
            LinearLayout servicioContainer = (LinearLayout) ((android.widget.HorizontalScrollView) 
                    findViewById(R.id.servicioScrollView)).getChildAt(0);
            if (servicioContainer != null) {
                crearCardsEnContenedor(maquinariasServicio, servicioContainer);
            }
        } else {
            section3Title.setVisibility(View.GONE);
            findViewById(R.id.servicioScrollView).setVisibility(View.GONE);
        }
    }

    private void mostrarMaquinariasFiltradas(List<Maquinaria> maquinarias, String categoria) {
        limpiarContenedores();
        
        if (maquinarias.isEmpty()) {
            section1Title.setVisibility(View.GONE);
            section2Title.setVisibility(View.GONE);
            section3Title.setVisibility(View.GONE);
            findViewById(R.id.semillaScrollView).setVisibility(View.GONE);
            findViewById(R.id.canaScrollView).setVisibility(View.GONE);
            findViewById(R.id.servicioScrollView).setVisibility(View.GONE);
            Toast.makeText(this, "No hay maquinarias en esta categoría", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Mostrar en la sección correspondiente
        if (Maquinaria.CATEGORIA_SEMILLAS.equals(categoria)) {
            section1Title.setVisibility(View.VISIBLE);
            section2Title.setVisibility(View.GONE);
            section3Title.setVisibility(View.GONE);
            findViewById(R.id.semillaScrollView).setVisibility(View.VISIBLE);
            findViewById(R.id.canaScrollView).setVisibility(View.GONE);
            findViewById(R.id.servicioScrollView).setVisibility(View.GONE);
            crearCardsEnContenedor(maquinarias, 
                    (LinearLayout) ((android.widget.HorizontalScrollView) 
                            findViewById(R.id.semillaScrollView)).getChildAt(0));
        } else if (Maquinaria.CATEGORIA_CANA.equals(categoria)) {
            section1Title.setVisibility(View.GONE);
            section2Title.setVisibility(View.VISIBLE);
            section3Title.setVisibility(View.GONE);
            findViewById(R.id.semillaScrollView).setVisibility(View.GONE);
            findViewById(R.id.canaScrollView).setVisibility(View.VISIBLE);
            findViewById(R.id.servicioScrollView).setVisibility(View.GONE);
            crearCardsEnContenedor(maquinarias, 
                    (LinearLayout) ((android.widget.HorizontalScrollView) 
                            findViewById(R.id.canaScrollView)).getChildAt(0));
        } else if (Maquinaria.CATEGORIA_SERVICIO.equals(categoria)) {
            // Servicio
            section1Title.setVisibility(View.GONE);
            section2Title.setVisibility(View.GONE);
            section3Title.setVisibility(View.VISIBLE);
            findViewById(R.id.semillaScrollView).setVisibility(View.GONE);
            findViewById(R.id.canaScrollView).setVisibility(View.GONE);
            findViewById(R.id.servicioScrollView).setVisibility(View.VISIBLE);
            crearCardsEnContenedor(maquinarias, 
                    (LinearLayout) ((android.widget.HorizontalScrollView) 
                            findViewById(R.id.servicioScrollView)).getChildAt(0));
        } else {
            // Otra categoría
            section1Title.setText("Maquinarias de " + categoria);
            section1Title.setVisibility(View.VISIBLE);
            section2Title.setVisibility(View.GONE);
            section3Title.setVisibility(View.GONE);
            findViewById(R.id.semillaScrollView).setVisibility(View.VISIBLE);
            findViewById(R.id.canaScrollView).setVisibility(View.GONE);
            findViewById(R.id.servicioScrollView).setVisibility(View.GONE);
            crearCardsEnContenedor(maquinarias, 
                    (LinearLayout) ((android.widget.HorizontalScrollView) 
                            findViewById(R.id.semillaScrollView)).getChildAt(0));
        }
    }

    private void limpiarContenedores() {
        View semillaScrollView = findViewById(R.id.semillaScrollView);
        View canaScrollView = findViewById(R.id.canaScrollView);
        View servicioScrollView = findViewById(R.id.servicioScrollView);
        
        if (semillaScrollView != null && semillaScrollView instanceof android.widget.HorizontalScrollView) {
            LinearLayout container = (LinearLayout) ((android.widget.HorizontalScrollView) semillaScrollView).getChildAt(0);
            if (container != null) {
                // Eliminar solo las cards dinámicas (mantener las del XML si existen)
                int childCount = container.getChildCount();
                for (int i = childCount - 1; i >= 0; i--) {
                    View child = container.getChildAt(i);
                    if (child.getTag() != null && child.getTag().equals("dynamic_card")) {
                        container.removeViewAt(i);
                    }
                }
            }
        }
        
        if (canaScrollView != null && canaScrollView instanceof android.widget.HorizontalScrollView) {
            LinearLayout container = (LinearLayout) ((android.widget.HorizontalScrollView) canaScrollView).getChildAt(0);
            if (container != null) {
                int childCount = container.getChildCount();
                for (int i = childCount - 1; i >= 0; i--) {
                    View child = container.getChildAt(i);
                    if (child.getTag() != null && child.getTag().equals("dynamic_card")) {
                        container.removeViewAt(i);
                    }
                }
            }
        }
        
        if (servicioScrollView != null && servicioScrollView instanceof android.widget.HorizontalScrollView) {
            LinearLayout container = (LinearLayout) ((android.widget.HorizontalScrollView) servicioScrollView).getChildAt(0);
            if (container != null) {
                int childCount = container.getChildCount();
                for (int i = childCount - 1; i >= 0; i--) {
                    View child = container.getChildAt(i);
                    if (child.getTag() != null && child.getTag().equals("dynamic_card")) {
                        container.removeViewAt(i);
                    }
                }
            }
        }
    }

    private void buscarMaquinarias(String searchText) {
        maquinariaService.searchMaquinarias(searchText, new MaquinariaService.MaquinariaCallback() {
            @Override
            public void onSuccess(List<Maquinaria> maquinarias) {
                limpiarContenedores();
                
                if (maquinarias.isEmpty()) {
                    section1Title.setVisibility(View.GONE);
                    section2Title.setVisibility(View.GONE);
                    section3Title.setVisibility(View.GONE);
                    findViewById(R.id.semillaScrollView).setVisibility(View.GONE);
                    findViewById(R.id.canaScrollView).setVisibility(View.GONE);
                    findViewById(R.id.servicioScrollView).setVisibility(View.GONE);
                    Toast.makeText(MainActivity.this, "No se encontraron resultados", 
                            Toast.LENGTH_SHORT).show();
                } else {
                    section1Title.setText("Resultados de búsqueda");
                    section1Title.setVisibility(View.VISIBLE);
                    section2Title.setVisibility(View.GONE);
                    section3Title.setVisibility(View.GONE);
                    findViewById(R.id.semillaScrollView).setVisibility(View.VISIBLE);
                    findViewById(R.id.canaScrollView).setVisibility(View.GONE);
                    findViewById(R.id.servicioScrollView).setVisibility(View.GONE);
                    crearCardsEnContenedor(maquinarias, 
                            (LinearLayout) ((android.widget.HorizontalScrollView) 
                                    findViewById(R.id.semillaScrollView)).getChildAt(0));
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(MainActivity.this, "Error en búsqueda: " + error, 
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void crearCardsEnContenedor(List<Maquinaria> maquinarias, LinearLayout container) {
        if (container == null) {
            android.util.Log.e("MainActivity", "Container es null!");
            return;
        }
        
        if (maquinarias == null || maquinarias.isEmpty()) {
            android.util.Log.d("MainActivity", "Lista de maquinarias vacía o null");
            return;
        }
        
        // Limpiar cards dinámicas existentes
        int childCount = container.getChildCount();
        for (int i = childCount - 1; i >= 0; i--) {
            View child = container.getChildAt(i);
            if (child.getTag() != null && child.getTag().equals("dynamic_card")) {
                container.removeViewAt(i);
            }
        }
        
        // Crear nuevas cards
        int cardsCreadas = 0;
        for (Maquinaria maquinaria : maquinarias) {
            if (maquinaria == null) {
                android.util.Log.w("MainActivity", "Maquinaria null encontrada, saltando...");
                continue;
            }
            
            try {
                View cardView = LayoutInflater.from(this).inflate(R.layout.item_maquinaria_card, container, false);
                cardView.setTag("dynamic_card");
                
                // Configurar datos
                TextView nombreTextView = cardView.findViewById(R.id.cardTitle);
                TextView descripcionTextView = cardView.findViewById(R.id.cardSubtitle);
                TextView precioTextView = cardView.findViewById(R.id.cardPrecio);
<<<<<<< HEAD
                ImageView imagenImageView = cardView.findViewById(R.id.cardImage);
=======
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
                
                if (nombreTextView != null) {
                    nombreTextView.setText(maquinaria.getNombre() != null ? maquinaria.getNombre() : "Sin nombre");
                }
                if (descripcionTextView != null) {
                    descripcionTextView.setText(maquinaria.getDescripcion() != null ? maquinaria.getDescripcion() : "Sin descripción");
                }
                if (precioTextView != null) {
                    precioTextView.setText(String.format("$%.2f/día", maquinaria.getPrecioPorDia()));
                }
                
<<<<<<< HEAD
                // Cargar imagen
                if (imagenImageView != null) {
                    if (maquinaria.getImagenes() != null && !maquinaria.getImagenes().isEmpty() && maquinaria.getImagenes().get(0) != null) {
                        try {
                            Uri imagenUri = Uri.parse(maquinaria.getImagenes().get(0));
                            Glide.with(this)
                                    .load(imagenUri)
                                    .placeholder(android.R.drawable.ic_menu_gallery)
                                    .error(android.R.drawable.ic_menu_gallery)
                                    .centerCrop()
                                    .into(imagenImageView);
                        } catch (Exception e) {
                            android.util.Log.e("MainActivity", "Error cargando imagen: " + e.getMessage());
                            imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
                        }
                    } else {
                        imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
                    }
                }
                
                // Configurar click - asegurarse de que el ID se pase correctamente
                final String maquinariaId = maquinaria.getId();
                final String maquinariaNombre = maquinaria.getNombre(); // Para logging
                cardView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        android.util.Log.d("MainActivity", "Card clickeada - ID: " + maquinariaId + ", Nombre: " + maquinariaNombre);
                        if (maquinariaId != null && !maquinariaId.isEmpty()) {
                            abrirDetalle(maquinariaId);
                        } else {
                            android.util.Log.e("MainActivity", "ID de maquinaria es null o vacío!");
                            Toast.makeText(MainActivity.this, "Error: ID de maquinaria no válido", Toast.LENGTH_SHORT).show();
=======
                // Configurar click
                final String maquinariaId = maquinaria.getId();
                cardView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (maquinariaId != null) {
                            abrirDetalle(maquinariaId);
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
                        }
                    }
                });
                
                container.addView(cardView);
                cardsCreadas++;
            } catch (Exception e) {
                android.util.Log.e("MainActivity", "Error creando card: " + e.getMessage(), e);
            }
        }
        
        android.util.Log.d("MainActivity", "Cards creadas: " + cardsCreadas + " de " + maquinarias.size());
    }

    private void abrirDetalle(String maquinariaId) {
<<<<<<< HEAD
        android.util.Log.d("MainActivity", "Abriendo detalle para ID: " + maquinariaId);
=======
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
        Intent intent = new Intent(this, DetalleMaquinariaActivity.class);
        intent.putExtra("MAQUINARIA_ID", maquinariaId);
        startActivity(intent);
    }

}
