package com.example.proyectointegrador1;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.HorizontalScrollView;

import java.io.File;
import java.io.IOException;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.switchmaterial.SwitchMaterial;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyectointegrador1.adapters.MaquinariaCardAdapter;
import com.example.proyectointegrador1.models.Maquinaria;
import com.example.proyectointegrador1.models.Usuario;
import com.example.proyectointegrador1.services.AuthService;
import com.example.proyectointegrador1.services.MaquinariaService;
import com.example.proyectointegrador1.utils.BottomBarHelper;
import com.example.proyectointegrador1.utils.CarritoManager;
import com.example.proyectointegrador1.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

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
    private ImageView category1Icon, category2Icon, category3Icon;
    
    private List<Maquinaria> todasLasMaquinarias;
    private List<Maquinaria> maquinariasSemilla;
    private List<Maquinaria> maquinariasCana;
    private List<Maquinaria> maquinariasServicio;
    
    private MaquinariaCardAdapter semillaAdapter;
    private MaquinariaCardAdapter canaAdapter;
    
    private String categoriaFiltro = null; // null = todas, "SEMILLAS", "CAÑA", "SERVICIO"
    private SimpleDateFormat dateFormat;
    
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ActionBarDrawerToggle drawerToggle;
    private SwitchMaterial navSwitchModoCliente;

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
        dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        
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
        
        // Verificar que navigationView se inicializó correctamente
        if (navigationView == null || drawerLayout == null) {
            android.util.Log.e("MainActivity", "Error: navigationView o drawerLayout es null");
            Toast.makeText(this, "Error al inicializar la aplicación", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Configurar Navigation Drawer
        setupNavigationDrawer();
        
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
        // Inicializar Navigation Drawer primero
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navView);
        
        searchEditText = findViewById(R.id.searchEditText);
        section1Title = findViewById(R.id.section1Title);
        section2Title = findViewById(R.id.section2Title);
        section3Title = findViewById(R.id.section3Title);
        category1 = findViewById(R.id.category1);
        category2 = findViewById(R.id.category2);
        category3 = findViewById(R.id.category3);
        category1Icon = findViewById(R.id.category1Icon);
        category2Icon = findViewById(R.id.category2Icon);
        category3Icon = findViewById(R.id.category3Icon);
        
        // Configurar imágenes de categorías
        configurarIconosCategorias();
        
        // Obtener RecyclerViews desde los HorizontalScrollView
        // Como no podemos usar RecyclerView dentro de HorizontalScrollView fácilmente,
        // vamos a usar los LinearLayout existentes y crear cards programáticamente
    }

    private void setupNavigationDrawer() {
        // Verificar que navigationView no sea null
        if (navigationView == null || drawerLayout == null) {
            android.util.Log.e("MainActivity", "setupNavigationDrawer: navigationView o drawerLayout es null");
            return;
        }
        
        // Botón hamburguesa
        ImageView menuHamburguesaButton = findViewById(R.id.menuHamburguesaButton);
        if (menuHamburguesaButton != null) {
            menuHamburguesaButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (drawerLayout != null && navigationView != null) {
                        drawerLayout.openDrawer(navigationView);
                    }
                }
            });
        }

        // Configurar header del drawer
        View headerView = navigationView.getHeaderView(0);
        if (headerView != null) {
            TextView navHeaderNombre = headerView.findViewById(R.id.navHeaderNombre);
            TextView navHeaderEmail = headerView.findViewById(R.id.navHeaderEmail);
            
            Usuario usuario = sessionManager.getCurrentUser();
            if (usuario != null) {
                if (navHeaderNombre != null) {
                    navHeaderNombre.setText(usuario.getNombre());
                }
                if (navHeaderEmail != null) {
                    navHeaderEmail.setText(usuario.getEmail());
                }
            }
        }

        // Switch de modo cliente (solo para prestadores)
        navSwitchModoCliente = navigationView.findViewById(R.id.navSwitchModoCliente);
        TextView navModoClienteTitle = navigationView.findViewById(R.id.navModoClienteTitle);
        TextView navModoClienteDesc = navigationView.findViewById(R.id.navModoClienteDesc);
        
        if (sessionManager.isPrestador()) {
            // Mostrar switch y textos relacionados para prestadores
            if (navSwitchModoCliente != null) {
                navSwitchModoCliente.setVisibility(View.VISIBLE);
                navSwitchModoCliente.setChecked(sessionManager.isVerComoCliente() || 
                    (sessionManager.getCurrentUser() != null && sessionManager.getCurrentUser().isVerComoCliente()));
                navSwitchModoCliente.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    actualizarModoCliente(isChecked);
                });
            }
            if (navModoClienteTitle != null) {
                navModoClienteTitle.setVisibility(View.VISIBLE);
            }
            if (navModoClienteDesc != null) {
                navModoClienteDesc.setVisibility(View.VISIBLE);
            }
        } else {
            // Ocultar para clientes
            if (navSwitchModoCliente != null) {
                navSwitchModoCliente.setVisibility(View.GONE);
            }
            if (navModoClienteTitle != null) {
                navModoClienteTitle.setVisibility(View.GONE);
            }
            if (navModoClienteDesc != null) {
                navModoClienteDesc.setVisibility(View.GONE);
            }
        }

        // Configurar menú del drawer
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(android.view.MenuItem item) {
                int itemId = item.getItemId();
                
                if (itemId == R.id.nav_inicio) {
                    // Ya estamos en inicio, solo cerrar el drawer
                    drawerLayout.closeDrawer(navigationView);
                    return true;
                } else if (itemId == R.id.nav_publicar) {
                    if (sessionManager.isPrestador()) {
                        Intent intent = new Intent(MainActivity.this, PublicarMaquinariaActivity.class);
                        startActivity(intent);
                        drawerLayout.closeDrawer(navigationView);
                        return true;
                    }
                } else if (itemId == R.id.nav_carrito) {
                    if (sessionManager.puedeVerComoCliente()) {
                        Intent intent = new Intent(MainActivity.this, CarritoActivity.class);
                        startActivity(intent);
                        drawerLayout.closeDrawer(navigationView);
                        return true;
                    }
                } else if (itemId == R.id.nav_mapa) {
                    if (sessionManager.puedeVerComoCliente()) {
                        Intent intent = new Intent(MainActivity.this, MapaMaquinariasActivity.class);
                        startActivity(intent);
                        drawerLayout.closeDrawer(navigationView);
                        return true;
                    }
                } else if (itemId == R.id.nav_perfil) {
                    Intent intent = new Intent(MainActivity.this, PerfilActivity.class);
                    startActivity(intent);
                    drawerLayout.closeDrawer(navigationView);
                    return true;
                } else if (itemId == R.id.nav_verificar_prestadores) {
                    Intent intent = new Intent(MainActivity.this, VerificarPrestadoresActivity.class);
                    startActivity(intent);
                    drawerLayout.closeDrawer(navigationView);
                    return true;
                }
                
                drawerLayout.closeDrawer(navigationView);
                return false;
            }
        });

        // Configurar visibilidad de opciones del menú
        actualizarMenuDrawer();
    }

    private void actualizarMenuDrawer() {
        if (navigationView == null) return;
        
        android.view.Menu menu = navigationView.getMenu();
        
        // Mostrar/ocultar opción de publicar según el rol
        menu.findItem(R.id.nav_publicar).setVisible(sessionManager.isPrestador());
        
        // Mostrar/ocultar opciones de cliente según pueda ver como cliente
        boolean puedeVerComoCliente = sessionManager.puedeVerComoCliente();
        menu.findItem(R.id.nav_carrito).setVisible(puedeVerComoCliente);
        menu.findItem(R.id.nav_mapa).setVisible(puedeVerComoCliente);
        
        // Opción de verificar prestadores (solo para prestadores)
        menu.findItem(R.id.nav_verificar_prestadores).setVisible(sessionManager.isPrestador());
    }

    private void actualizarModoCliente(boolean activado) {
        Usuario usuario = sessionManager.getCurrentUser();
        if (usuario == null || usuario.getId() == null) return;
        
        AuthService authService = new AuthService(this);
        authService.updateVerComoCliente(usuario.getId(), activado, new AuthService.AuthCallback() {
            @Override
            public void onSuccess(Usuario usuarioActualizado) {
                sessionManager.setVerComoCliente(activado);
                Toast.makeText(MainActivity.this, 
                    activado ? "Modo cliente activado" : "Modo prestador activado",
                    Toast.LENGTH_SHORT).show();
                // Actualizar menú y navegación
                actualizarMenuDrawer();
                setupBottomBarNavigation();
            }

            @Override
            public void onError(String error) {
                // Revertir el switch si hay error
                if (navSwitchModoCliente != null) {
                    navSwitchModoCliente.setChecked(!activado);
                }
                Toast.makeText(MainActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupRecyclerViews() {
        // Para simplificar, usaremos los LinearLayout existentes
        // En producción, sería mejor usar RecyclerView horizontal
    }

    private void configurarIconosCategorias() {
        // Categoría 1 - Caña (usar imagen de cana)
        // Los archivos han sido renombrados a nombres válidos sin espacios ni caracteres especiales
        String[] nombresCana = {
            "cana"                        // Nombre simple y válido
        };
        setImageResource(category1Icon, nombresCana, "cana");
        
        // Categoría 2 - Semillas (usar imagen de semilla)
        String[] nombresSemilla = {
            "semilla"                     // Nombre simple y válido
        };
        setImageResource(category2Icon, nombresSemilla, "semilla");
        
        // Categoría 3 - Servicio (usar imagen de tractor)
        String[] nombresTractor = {
            "tractor"                     // Nombre simple y válido
        };
        setImageResource(category3Icon, nombresTractor, "tractor");
    }
    
    private void setImageResource(ImageView imageView, String[] nombres, String tipo) {
        // Primero intentar con los nombres exactos
        for (String nombre : nombres) {
            try {
                int resId = getResources().getIdentifier(nombre, "drawable", getPackageName());
                if (resId != 0) {
                    imageView.setImageResource(resId);
                    android.util.Log.d("MainActivity", "✓ Imagen de " + tipo + " cargada: " + nombre + " (resId: " + resId + ")");
                    return;
                }
            } catch (Exception e) {
                android.util.Log.d("MainActivity", "Error al intentar cargar " + nombre + ": " + e.getMessage());
            }
        }
        
        // Si no se encuentra, buscar recursos que contengan la palabra clave usando reflexión
        try {
            java.lang.reflect.Field[] fields = R.drawable.class.getFields();
            for (java.lang.reflect.Field field : fields) {
                try {
                    String fieldName = field.getName();
                    // Buscar campos que contengan la palabra clave (ignorando mayúsculas/minúsculas)
                    if (fieldName.toLowerCase().contains(tipo.toLowerCase()) && 
                        !fieldName.contains("background") && 
                        !fieldName.contains("foreground")) {
                        int resId = field.getInt(null);
                        if (resId != 0) {
                            imageView.setImageResource(resId);
                            android.util.Log.d("MainActivity", "✓ Imagen de " + tipo + " encontrada por búsqueda: " + fieldName + " (resId: " + resId + ")");
                            return;
                        }
                    }
                } catch (Exception e) {
                    // Continuar con el siguiente campo
                }
            }
        } catch (Exception e) {
            android.util.Log.d("MainActivity", "Error en búsqueda de recursos: " + e.getMessage());
        }
        
        android.util.Log.w("MainActivity", "⚠ No se pudo cargar imagen de " + tipo + ". Intentados: " + java.util.Arrays.toString(nombres));
        // Si no se encuentra ninguna imagen, mantener el icono por defecto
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
        // Usar BottomBarHelper para mantener consistencia
        BottomBarHelper.setupBottomBarNavigation(this, sessionManager, "MainActivity");
        
        // Para MainActivity, el botón de inicio debe recargar los datos
        View menuButton = findViewById(R.id.menuButton);
        TextView menuText = findViewById(R.id.menuText);
        
        if (menuButton != null && menuText != null) {
            menuText.setText("Inicio");
            menuButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Recargar MainActivity
                    cargarMaquinarias();
                }
            });
        }
        
        // Para prestadores, agregar funcionalidad al drawer para publicar
        // Ya está implementado en el Navigation Drawer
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
                ImageView imagenImageView = cardView.findViewById(R.id.cardImage);
                TextView categoriaTextView = cardView.findViewById(R.id.cardCategoria);
                TextView nombreTextView = cardView.findViewById(R.id.cardTitle);
                TextView descripcionTextView = cardView.findViewById(R.id.cardSubtitle);
                TextView metodoPagoTextView = cardView.findViewById(R.id.cardMetodoPago);
                TextView fechasTextView = cardView.findViewById(R.id.cardFechas);
                TextView placasTextView = cardView.findViewById(R.id.cardPlacas);
                TextView precioTextView = cardView.findViewById(R.id.cardPrecio);
                
                // Categoría
                if (categoriaTextView != null && maquinaria.getCategoria() != null) {
                    categoriaTextView.setText(maquinaria.getCategoria());
                }
                
                // Nombre
                if (nombreTextView != null) {
                    nombreTextView.setText(maquinaria.getNombre() != null ? maquinaria.getNombre() : "Sin nombre");
                }
                
                // Descripción
                if (descripcionTextView != null) {
                    descripcionTextView.setText(maquinaria.getDescripcion() != null ? maquinaria.getDescripcion() : "Sin descripción");
                }
                
                // Método de pago
                if (metodoPagoTextView != null) {
                    String metodoPago = "Método: ";
                    if (maquinaria.getMetodoPago() != null) {
                        switch (maquinaria.getMetodoPago()) {
                            case Maquinaria.METODO_POR_DIAS:
                                metodoPago += "Por Días";
                                break;
                            case Maquinaria.METODO_POR_HECTAREAS:
                                metodoPago += "Por Hectáreas";
                                if (maquinaria.getAreaHectareas() > 0) {
                                    metodoPago += String.format(Locale.getDefault(), " (%.2f ha)", maquinaria.getAreaHectareas());
                                }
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
                }
                
                // Fechas disponibles
                if (fechasTextView != null) {
                    if (maquinaria.getFechasDisponibles() != null && !maquinaria.getFechasDisponibles().isEmpty()) {
                        android.util.Log.d("MainActivity", "Fechas disponibles encontradas: " + maquinaria.getFechasDisponibles().size());
                        if (maquinaria.getFechasDisponibles().size() >= 2) {
                            Date fechaInicio = maquinaria.getFechasDisponibles().get(0);
                            Date fechaFin = maquinaria.getFechasDisponibles().get(maquinaria.getFechasDisponibles().size() - 1);
                            // Formato más corto para las cards
                            SimpleDateFormat shortFormat = new SimpleDateFormat("dd/MM", Locale.getDefault());
                            String fechasStr = "Disponible: " + shortFormat.format(fechaInicio) + " - " + shortFormat.format(fechaFin);
                            fechasTextView.setText(fechasStr);
                            android.util.Log.d("MainActivity", "Fechas mostradas: " + fechasStr);
                        } else {
                            Date fechaInicio = maquinaria.getFechasDisponibles().get(0);
                            SimpleDateFormat shortFormat = new SimpleDateFormat("dd/MM", Locale.getDefault());
                            fechasTextView.setText("Disponible: " + shortFormat.format(fechaInicio));
                        }
                    } else {
                        android.util.Log.d("MainActivity", "No hay fechas disponibles para mostrar");
                        fechasTextView.setText("Disponible: Consultar");
                    }
                }
                
                // Mostrar placas
                if (placasTextView != null) {
                    if (maquinaria.getPlacas() != null && !maquinaria.getPlacas().isEmpty()) {
                        StringBuilder placasStr = new StringBuilder("🔖 ");
                        for (int i = 0; i < maquinaria.getPlacas().size() && i < 2; i++) {
                            com.example.proyectointegrador1.models.Placa placa = maquinaria.getPlacas().get(i);
                            if (i > 0) placasStr.append(", ");
                            placasStr.append(placa.getNumero());
                        }
                        if (maquinaria.getPlacas().size() > 2) {
                            placasStr.append(" +").append(maquinaria.getPlacas().size() - 2).append(" más");
                        }
                        placasTextView.setText(placasStr.toString());
                        placasTextView.setVisibility(View.VISIBLE);
                    } else {
                        placasTextView.setVisibility(View.GONE);
                    }
                }
                
                // Precio según método de pago
                if (precioTextView != null) {
                    String precioStr;
                    if (maquinaria.getMetodoPago() != null && maquinaria.getMetodoPago().equals(Maquinaria.METODO_POR_HECTAREAS)) {
                        precioStr = String.format(Locale.getDefault(), "Bs. %.2f/ha", maquinaria.getPrecioPorDia());
                    } else if (maquinaria.getMetodoPago() != null && maquinaria.getMetodoPago().equals(Maquinaria.METODO_FIJO)) {
                        precioStr = String.format(Locale.getDefault(), "Bs. %.2f", maquinaria.getPrecioPorDia());
                    } else {
                        precioStr = String.format(Locale.getDefault(), "Bs. %.2f/día", maquinaria.getPrecioPorDia());
                    }
                    precioTextView.setText(precioStr);
                }
                
                // Cargar imagen desde ruta o URI
                if (imagenImageView != null) {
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
                                        bitmap = MediaStore.Images.Media.getBitmap(
                                                getContentResolver(), uri);
                                    } catch (Exception e) {
                                        android.util.Log.w("MainActivity", "No se pudo cargar imagen desde URI: " + imagenPath);
                                    }
                                }
                                
                                if (bitmap != null) {
                                    imagenImageView.setImageBitmap(bitmap);
                                } else {
                                    imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
                                }
                            } catch (Exception e) {
                                android.util.Log.e("MainActivity", "Error cargando imagen: " + e.getMessage());
                                imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
                            }
                        } else {
                            imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
                        }
                    } else {
                        imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
                    }
                }
                
                // Configurar click
                final String maquinariaId = maquinaria.getId();
                cardView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (maquinariaId != null) {
                            abrirDetalle(maquinariaId);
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
        Intent intent = new Intent(this, DetalleMaquinariaActivity.class);
        intent.putExtra("MAQUINARIA_ID", maquinariaId);
        startActivity(intent);
    }

}
