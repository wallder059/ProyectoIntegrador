package com.example.proyectointegrador1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyectointegrador1.adapters.CarritoAdapter;
import com.example.proyectointegrador1.models.ItemCarrito;
import com.example.proyectointegrador1.models.Reserva;
import com.example.proyectointegrador1.models.Usuario;
import com.example.proyectointegrador1.services.ReservaService;
import com.example.proyectointegrador1.utils.CarritoManager;
import com.example.proyectointegrador1.utils.SessionManager;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CarritoActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView totalTextView;
    private Button confirmarButton;
    private CarritoManager carritoManager;
    private SessionManager sessionManager;
    private CarritoAdapter adapter;
    private ReservaService reservaService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_carrito);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicializar
        carritoManager = new CarritoManager(this);
        sessionManager = new SessionManager(this);
        reservaService = new ReservaService(this);

        // Inicializar vistas
        recyclerView = findViewById(R.id.carritoRecyclerView);
        totalTextView = findViewById(R.id.totalTextView);
        confirmarButton = findViewById(R.id.confirmarButton);

        // Configurar RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        // Cargar items del carrito
        cargarCarrito();

        // Configurar botón de confirmar
        confirmarButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmarReservas();
            }
        });
<<<<<<< HEAD
        
        // Configurar bottom bar navigation
        setupBottomBarNavigation();
=======
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
    }

    private void cargarCarrito() {
        List<ItemCarrito> items = carritoManager.getItems();
        
        if (items.isEmpty()) {
            totalTextView.setText("Total: $0.00 USD");
            confirmarButton.setEnabled(false);
            Toast.makeText(this, "El carrito está vacío", Toast.LENGTH_SHORT).show();
        } else {
            adapter = new CarritoAdapter(items, new CarritoAdapter.OnItemClickListener() {
                @Override
                public void onRemoveClick(int position) {
                    carritoManager.removeItem(position);
                    cargarCarrito(); // Recargar
                }
            });
            recyclerView.setAdapter(adapter);
            actualizarTotal();
        }
    }

    private void actualizarTotal() {
        double total = carritoManager.getTotalPrice();
        NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.US);
        totalTextView.setText("Total: " + formatter.format(total));
    }

    private void confirmarReservas() {
        List<ItemCarrito> items = carritoManager.getItems();
        if (items.isEmpty()) {
            Toast.makeText(this, "El carrito está vacío", Toast.LENGTH_SHORT).show();
            return;
        }

        Usuario usuario = sessionManager.getCurrentUser();
        if (usuario == null) {
            Toast.makeText(this, "Error: No hay sesión activa", Toast.LENGTH_SHORT).show();
            return;
        }

        // Deshabilitar botón mientras se procesa
        confirmarButton.setEnabled(false);
        confirmarButton.setText("Procesando...");

        // Crear reservas para cada item
        int totalItems = items.size();
        final int[] procesados = {0};
        final boolean[] errorOcurrido = {false};

        for (ItemCarrito item : items) {
            Reserva reserva = new Reserva(
                    usuario.getId(),
                    item.getMaquinariaId(),
                    item.getFechaInicio(),
                    item.getFechaFin(),
                    item.getDias(),
                    item.getPrecioTotal()
            );

            reservaService.crearReserva(reserva, new ReservaService.ReservaCallback() {
                @Override
                public void onSuccess(Reserva reserva) {
                    procesados[0]++;
                    if (procesados[0] == totalItems && !errorOcurrido[0]) {
                        // Todas las reservas se crearon exitosamente
                        carritoManager.clear();
                        Toast.makeText(CarritoActivity.this, 
                                "Reservas confirmadas exitosamente", Toast.LENGTH_LONG).show();
                        
                        // Navegar de vuelta a MainActivity
                        Intent intent = new Intent(CarritoActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(intent);
                        finish();
                    }
                }

                @Override
                public void onError(String error) {
                    errorOcurrido[0] = true;
                    confirmarButton.setEnabled(true);
                    confirmarButton.setText("Confirmar Reservas");
                    Toast.makeText(CarritoActivity.this, "Error: " + error, Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargar carrito cuando se vuelve a la actividad
        cargarCarrito();
    }
<<<<<<< HEAD
    
    private void setupBottomBarNavigation() {
        // Botón Menú
        View menuButton = findViewById(R.id.menuButton);
        TextView menuText = findViewById(R.id.menuText);
        
        if (sessionManager.isPrestador()) {
            // Para prestadores: cambiar texto a "Publicar"
            menuText.setText("Publicar");
            menuButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(CarritoActivity.this, PublicarMaquinariaActivity.class);
                    startActivity(intent);
                }
            });
        } else {
            // Para clientes: navegar al menú
            menuText.setText(getString(R.string.menu));
            menuButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(CarritoActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish();
                }
            });
        }

        // Botón Carrito - Ya estamos aquí
        View cartButton = findViewById(R.id.cartButton);
        cartButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Ya estamos en el carrito, no hacer nada
            }
        });

        // Botón Perfil
        View profileButton = findViewById(R.id.profileButton);
        profileButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CarritoActivity.this, PerfilActivity.class);
                startActivity(intent);
            }
        });
    }
=======
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
}

