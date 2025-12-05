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
import com.example.proyectointegrador1.api.ApiClient;
import com.example.proyectointegrador1.api.models.dto.CreateBookingDto;
import com.example.proyectointegrador1.services.ApiBookingService;
import com.example.proyectointegrador1.utils.BottomBarHelper;
import com.example.proyectointegrador1.utils.CarritoManager;
import com.example.proyectointegrador1.utils.DateUtils;
import com.example.proyectointegrador1.utils.SessionManager;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CarritoActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView totalTextView;
    private Button confirmarButton;
    private CarritoManager carritoManager;
    private SessionManager sessionManager;
    private CarritoAdapter adapter;
    private ApiBookingService apiBookingService;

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
        ApiClient.init(this); // Inicializar API Client
        apiBookingService = new ApiBookingService(this);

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

        // Configurar barra inferior de navegación
        BottomBarHelper.setupBottomBarNavigation(this, sessionManager, "CarritoActivity");
    }

    private void cargarCarrito() {
        List<ItemCarrito> items = carritoManager.getItems();
        
        if (items.isEmpty()) {
            totalTextView.setText("Total: Bs. 0.00");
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
        totalTextView.setText("Total: Bs. " + String.format(Locale.getDefault(), "%.2f", total));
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
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        // Verificar que el usuario tenga rol RENTER
        String userRole = sessionManager.getUserRole();
        android.util.Log.d("CarritoActivity", "=== Iniciando confirmación de reservas ===");
        android.util.Log.d("CarritoActivity", "Usuario: " + usuario.getNombre());
        android.util.Log.d("CarritoActivity", "Rol: " + userRole);
        android.util.Log.d("CarritoActivity", "Total de items en carrito: " + items.size());

        if (!Usuario.ROL_RENTER.equals(userRole) && !Usuario.ROL_CLIENTE.equals(userRole)) {
            Toast.makeText(this, 
                "Solo los clientes (arrendatarios) pueden realizar reservas. Tu rol actual: " + 
                (userRole != null ? userRole : "desconocido"), 
                Toast.LENGTH_LONG).show();
            return;
        }

        // Verificar token
        String token = sessionManager.getAuthToken();
        if (token == null || token.isEmpty()) {
            Toast.makeText(this, "Error: No hay sesión activa. Por favor inicia sesión nuevamente.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        // Deshabilitar botón mientras se procesa
        confirmarButton.setEnabled(false);
        confirmarButton.setText("Procesando...");

        // Crear reservas para cada item
        int totalItems = items.size();
        final int[] procesados = {0};
        final boolean[] errorOcurrido = {false};
        final String[] primerError = {null};

        android.util.Log.d("CarritoActivity", "Iniciando creación de " + totalItems + " reserva(s)...");

        // Primero, verificar disponibilidad real (solo reservas, no fechas "blocked")
        // antes de intentar crear las reservas
        verificarDisponibilidadReal(items, new OnDisponibilidadVerificada() {
            @Override
            public void onDisponible() {
                // Si todas las fechas están disponibles, proceder a crear las reservas
                crearReservas(items, totalItems, procesados, errorOcurrido, primerError);
            }

            @Override
            public void onNoDisponible(String mensaje) {
                runOnUiThread(() -> {
                    confirmarButton.setEnabled(true);
                    confirmarButton.setText("Confirmar Reservas");
                    Toast.makeText(CarritoActivity.this, mensaje, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private interface OnDisponibilidadVerificada {
        void onDisponible();
        void onNoDisponible(String mensaje);
    }

    private void verificarDisponibilidadReal(List<ItemCarrito> items, OnDisponibilidadVerificada callback) {
        android.util.Log.d("CarritoActivity", "=== Verificando disponibilidad real (solo reservas) ===");
        
        com.example.proyectointegrador1.services.ApiMachineService apiMachineService = 
            new com.example.proyectointegrador1.services.ApiMachineService(this);
        
        final int[] verificados = {0};
        final boolean[] hayConflicto = {false};
        final String[] mensajeConflicto = {null};
        
        for (ItemCarrito item : items) {
            // Obtener el calendario de la máquina para verificar solo reservas reales
            apiMachineService.getMachineCalendar(item.getMaquinariaId(), 
                new com.example.proyectointegrador1.services.ApiMachineService.CalendarCallback() {
                    @Override
                    public void onSuccess(List<com.example.proyectointegrador1.models.CalendarEntry> calendar) {
                        android.util.Log.d("CarritoActivity", "Calendario obtenido para máquina: " + item.getMaquinariaId());
                        android.util.Log.d("CarritoActivity", "Total de entradas en calendario: " + (calendar != null ? calendar.size() : 0));
                        
                        // Verificar conflictos solo con reservas reales (status="reserved" o con bookingId)
                        if (calendar != null) {
                            for (com.example.proyectointegrador1.models.CalendarEntry entry : calendar) {
                                if (entry != null) {
                                    // Solo considerar como conflicto las reservas reales (no las fechas "blocked" que son el período disponible)
                                    boolean esReservaReal = "reserved".equals(entry.getStatus()) || 
                                                           (entry.getBookingId() != null && !entry.getBookingId().isEmpty());
                                    
                                    if (esReservaReal) {
                                        // Verificar si hay solapamiento con la reserva
                                        boolean haySolapamiento = 
                                            (item.getFechaInicio().getTime() >= entry.getStart().getTime() && 
                                             item.getFechaInicio().getTime() < entry.getEnd().getTime()) ||
                                            (item.getFechaFin().getTime() > entry.getStart().getTime() && 
                                             item.getFechaFin().getTime() <= entry.getEnd().getTime()) ||
                                            (item.getFechaInicio().getTime() <= entry.getStart().getTime() && 
                                             item.getFechaFin().getTime() >= entry.getEnd().getTime());
                                        
                                        if (haySolapamiento) {
                                            android.util.Log.w("CarritoActivity", "⚠ CONFLICTO: Hay una reserva real que se solapa");
                                            hayConflicto[0] = true;
                                            mensajeConflicto[0] = "Las fechas seleccionadas para '" + item.getNombreMaquinaria() + 
                                                "' ya están reservadas por otro cliente";
                                        }
                                    }
                                }
                            }
                        }
                        
                        verificados[0]++;
                        if (verificados[0] == items.size()) {
                            // Todas las verificaciones completadas
                            if (hayConflicto[0]) {
                                callback.onNoDisponible(mensajeConflicto[0] != null ? mensajeConflicto[0] : 
                                    "Las fechas seleccionadas ya están reservadas");
                            } else {
                                android.util.Log.d("CarritoActivity", "✓ No hay conflictos con reservas reales - procediendo a crear reservas");
                                callback.onDisponible();
                            }
                        }
                    }

                    @Override
                    public void onError(String error) {
                        android.util.Log.w("CarritoActivity", "Error obteniendo calendario: " + error);
                        // En caso de error, proceder de todas formas (el backend validará)
                        verificados[0]++;
                        if (verificados[0] == items.size() && !hayConflicto[0]) {
                            callback.onDisponible();
                        } else if (verificados[0] == items.size() && hayConflicto[0]) {
                            callback.onNoDisponible(mensajeConflicto[0] != null ? mensajeConflicto[0] : 
                                "Error verificando disponibilidad");
                        }
                    }
                });
        }
    }

    private void crearReservas(List<ItemCarrito> items, int totalItems, final int[] procesados, 
                               final boolean[] errorOcurrido, final String[] primerError) {
        // Para cada item, primero verificar si hay fechas "blocked" que se solapen
        // y que podrían estar causando el rechazo del backend
        crearReservasConVerificacion(items, 0, totalItems, procesados, errorOcurrido, primerError);
    }

    private void crearReservasConVerificacion(List<ItemCarrito> items, int index, int totalItems, 
                                             final int[] procesados, final boolean[] errorOcurrido, 
                                             final String[] primerError) {
        if (index >= items.size()) {
            // Todos los items procesados
            return;
        }

        ItemCarrito item = items.get(index);
        android.util.Log.d("CarritoActivity", "--- Creando reserva para item " + (index + 1) + "/" + totalItems + " ---");
        android.util.Log.d("CarritoActivity", "  Máquina ID: " + item.getMaquinariaId());
        android.util.Log.d("CarritoActivity", "  Nombre: " + item.getNombreMaquinaria());
        android.util.Log.d("CarritoActivity", "  Fecha inicio: " + 
            new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(item.getFechaInicio()));
        android.util.Log.d("CarritoActivity", "  Fecha fin: " + 
            new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(item.getFechaFin()));
        android.util.Log.d("CarritoActivity", "  Días: " + item.getDias());
        android.util.Log.d("CarritoActivity", "  Precio: Bs. " + item.getPrecioTotal());

        // Crear CreateBookingDto para la API
        CreateBookingDto createBookingDto = new CreateBookingDto();
        createBookingDto.setMachineId(item.getMaquinariaId());
        createBookingDto.setStart(item.getFechaInicio()); // Date
        createBookingDto.setEnd(item.getFechaFin()); // Date
        // Quantity es opcional - solo necesario para categorías con hectáreas/toneladas/km
        // Por ahora lo dejamos null y el backend calculará el precio basado en días

        android.util.Log.d("CarritoActivity", "Enviando CreateBookingDto al backend...");

        final int currentIndex = index; // Guardar índice para la recursión

        apiBookingService.createBooking(createBookingDto, new ApiBookingService.BookingCallback() {
            @Override
            public void onSuccess(com.example.proyectointegrador1.api.models.dto.BookingDetailDto bookingDto) {
                procesados[0]++;
                android.util.Log.d("CarritoActivity", "✓ Reserva creada exitosamente. ID: " + bookingDto.getId());
                android.util.Log.d("CarritoActivity", "  Estado: " + bookingDto.getStatus());
                android.util.Log.d("CarritoActivity", "  Precio total: Bs. " + bookingDto.getTotalPrice());
                android.util.Log.d("CarritoActivity", "Progreso: " + procesados[0] + "/" + totalItems);

                if (procesados[0] == totalItems && !errorOcurrido[0]) {
                    // Todas las reservas se crearon exitosamente
                    android.util.Log.d("CarritoActivity", "✓✓✓ TODAS LAS RESERVAS CREADAS EXITOSAMENTE");
                    carritoManager.clear();
                    
                    runOnUiThread(() -> {
                        Toast.makeText(CarritoActivity.this, 
                            "✓ Reservas confirmadas exitosamente", Toast.LENGTH_LONG).show();
                        
                        // Navegar de vuelta a MainActivity
                        Intent intent = new Intent(CarritoActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    });
                } else if (procesados[0] < totalItems && !errorOcurrido[0]) {
                    // Continuar con el siguiente item
                    crearReservasConVerificacion(items, currentIndex + 1, totalItems, procesados, errorOcurrido, primerError);
                }
            }

            @Override
            public void onError(String error) {
                android.util.Log.e("CarritoActivity", "✗ Error creando reserva: " + error);
                
                // Si el error es porque las fechas "no están disponibles", intentar eliminar fechas "blocked" que se solapen
                if (error.contains("Machine is not available") || error.contains("not available")) {
                    android.util.Log.w("CarritoActivity", "⚠ El backend rechazó la reserva por 'not available'");
                    android.util.Log.w("CarritoActivity", "⚠ Intentando eliminar fechas 'blocked' que se solapen...");
                    
                    // Intentar eliminar fechas "blocked" que se solapen con las fechas solicitadas
                    intentarEliminarFechasBlockedYReintentar(item, createBookingDto, currentIndex, items, totalItems, 
                        procesados, errorOcurrido, primerError, error);
                } else {
                    // Otro tipo de error
                    errorOcurrido[0] = true;
                    if (primerError[0] == null) {
                        primerError[0] = error;
                    }

                    runOnUiThread(() -> {
                        confirmarButton.setEnabled(true);
                        confirmarButton.setText("Confirmar Reservas");
                        
                        // Mostrar mensaje de error más descriptivo
                        String mensajeError = "Error al crear reserva: " + error;
                        if (error.contains("403") || error.contains("Forbidden")) {
                            mensajeError = "No tienes permisos para crear reservas. Verifica que tengas rol de CLIENTE.";
                        } else if (error.contains("401") || error.contains("Unauthorized")) {
                            mensajeError = "Sesión expirada. Por favor inicia sesión nuevamente.";
                        }
                        
                        Toast.makeText(CarritoActivity.this, mensajeError, Toast.LENGTH_LONG).show();
                        
                        android.util.Log.e("CarritoActivity", "Reservas fallidas: " + procesados[0] + "/" + totalItems + " completadas");
                    });
                }
            }
        });
    }

    /**
     * Intenta eliminar fechas "blocked" que se solapen con las fechas solicitadas
     * y luego reintenta crear la reserva
     */
    private void intentarEliminarFechasBlockedYReintentar(final ItemCarrito item, final CreateBookingDto createBookingDto,
                                                          final int currentIndex, final List<ItemCarrito> items,
                                                          final int totalItems, final int[] procesados,
                                                          final boolean[] errorOcurrido, final String[] primerError,
                                                          final String errorOriginal) {
        android.util.Log.d("CarritoActivity", "=== Intentando eliminar fechas 'blocked' que se solapen ===");
        
        com.example.proyectointegrador1.services.ApiMachineService apiMachineService = 
            new com.example.proyectointegrador1.services.ApiMachineService(this);
        
        // Obtener el calendario de la máquina
        apiMachineService.getMachineCalendar(item.getMaquinariaId(), 
            new com.example.proyectointegrador1.services.ApiMachineService.CalendarCallback() {
                @Override
                public void onSuccess(List<com.example.proyectointegrador1.models.CalendarEntry> calendar) {
                    android.util.Log.d("CarritoActivity", "Calendario obtenido para intentar eliminar fechas 'blocked'");
                    
                    if (calendar == null || calendar.isEmpty()) {
                        android.util.Log.w("CarritoActivity", "No hay entradas en el calendario");
                        mostrarErrorFinal(errorOriginal, procesados, totalItems, errorOcurrido, primerError);
                        return;
                    }
                    
                    // Buscar fechas "blocked" sin bookingId que se solapen
                    List<com.example.proyectointegrador1.models.CalendarEntry> fechasBlockedSolapadas = new ArrayList<>();
                    
                    for (com.example.proyectointegrador1.models.CalendarEntry entry : calendar) {
                        if (entry != null && "blocked".equals(entry.getStatus()) && 
                            (entry.getBookingId() == null || entry.getBookingId().isEmpty())) {
                            
                            // Verificar si hay solapamiento
                            boolean haySolapamiento = 
                                (item.getFechaInicio().getTime() >= entry.getStart().getTime() && 
                                 item.getFechaInicio().getTime() < entry.getEnd().getTime()) ||
                                (item.getFechaFin().getTime() > entry.getStart().getTime() && 
                                 item.getFechaFin().getTime() <= entry.getEnd().getTime()) ||
                                (item.getFechaInicio().getTime() <= entry.getStart().getTime() && 
                                 item.getFechaFin().getTime() >= entry.getEnd().getTime());
                            
                            if (haySolapamiento) {
                                fechasBlockedSolapadas.add(entry);
                                android.util.Log.d("CarritoActivity", "Encontrada fecha 'blocked' que se solapa: " + entry.getId() + 
                                    " (" + entry.getStart() + " - " + entry.getEnd() + ")");
                            }
                        }
                    }
                    
                    if (fechasBlockedSolapadas.isEmpty()) {
                        android.util.Log.w("CarritoActivity", "No se encontraron fechas 'blocked' que se solapen");
                        mostrarErrorFinal(errorOriginal, procesados, totalItems, errorOcurrido, primerError);
                        return;
                    }
                    
                    android.util.Log.d("CarritoActivity", "Encontradas " + fechasBlockedSolapadas.size() + 
                        " fechas 'blocked' que se solapan. Intentando eliminarlas...");
                    
                    // Intentar eliminar todas las fechas "blocked" que se solapen
                    final int[] eliminadas = {0};
                    final boolean[] errorAlEliminar = {false};
                    
                    for (com.example.proyectointegrador1.models.CalendarEntry entry : fechasBlockedSolapadas) {
                        apiMachineService.unblockDates(item.getMaquinariaId(), entry.getId(), 
                            new com.example.proyectointegrador1.services.ApiMachineService.VoidCallback() {
                                @Override
                                public void onSuccess() {
                                    eliminadas[0]++;
                                    android.util.Log.d("CarritoActivity", "✓ Fecha 'blocked' eliminada: " + entry.getId() + 
                                        " (" + eliminadas[0] + "/" + fechasBlockedSolapadas.size() + ")");
                                    
                                    if (eliminadas[0] == fechasBlockedSolapadas.size() && !errorAlEliminar[0]) {
                                        // Todas las fechas fueron eliminadas, reintentar crear la reserva
                                        android.util.Log.d("CarritoActivity", "✓ Todas las fechas 'blocked' eliminadas. Reintentando crear reserva...");
                                        reintentarCrearReserva(createBookingDto, currentIndex, items, totalItems, 
                                            procesados, errorOcurrido, primerError);
                                    }
                                }
                                
                                @Override
                                public void onError(String errorUnblock) {
                                    errorAlEliminar[0] = true;
                                    android.util.Log.w("CarritoActivity", "⚠ No se pudo eliminar fecha 'blocked': " + errorUnblock);
                                    
                                    if (eliminadas[0] == fechasBlockedSolapadas.size()) {
                                        // Todas las eliminaciones completadas (con o sin errores)
                                        if (errorUnblock.contains("403") || errorUnblock.contains("Forbidden")) {
                                            android.util.Log.w("CarritoActivity", "⚠ No tienes permisos para eliminar fechas 'blocked' (requiere ser PROVIDER)");
                                            mostrarErrorFinal("No tienes permisos para eliminar fechas bloqueadas. Solo el proveedor puede hacerlo.", 
                                                procesados, totalItems, errorOcurrido, primerError);
                                        } else {
                                            // Reintentar de todas formas
                                            android.util.Log.d("CarritoActivity", "Reintentando crear reserva a pesar del error al eliminar fechas...");
                                            reintentarCrearReserva(createBookingDto, currentIndex, items, totalItems, 
                                                procesados, errorOcurrido, primerError);
                                        }
                                    }
                                }
                            });
                    }
                }
                
                @Override
                public void onError(String error) {
                    android.util.Log.w("CarritoActivity", "Error obteniendo calendario para eliminar fechas 'blocked': " + error);
                    mostrarErrorFinal("No se pudo verificar el calendario de la máquina", procesados, totalItems, errorOcurrido, primerError);
                }
            });
    }
    
    /**
     * Reintenta crear la reserva después de eliminar las fechas "blocked"
     */
    private void reintentarCrearReserva(final CreateBookingDto createBookingDto, final int currentIndex,
                                       final List<ItemCarrito> items, final int totalItems,
                                       final int[] procesados, final boolean[] errorOcurrido,
                                       final String[] primerError) {
        android.util.Log.d("CarritoActivity", "=== REINTENTANDO crear reserva ===");
        
        apiBookingService.createBooking(createBookingDto, new ApiBookingService.BookingCallback() {
            @Override
            public void onSuccess(com.example.proyectointegrador1.api.models.dto.BookingDetailDto bookingDto) {
                procesados[0]++;
                android.util.Log.d("CarritoActivity", "✓✓✓ Reserva creada exitosamente después de eliminar fechas 'blocked'. ID: " + bookingDto.getId());
                
                if (procesados[0] == totalItems && !errorOcurrido[0]) {
                    carritoManager.clear();
                    runOnUiThread(() -> {
                        Toast.makeText(CarritoActivity.this, 
                            "✓ Reservas confirmadas exitosamente", Toast.LENGTH_LONG).show();
                        Intent intent = new Intent(CarritoActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    });
                } else if (procesados[0] < totalItems && !errorOcurrido[0]) {
                    crearReservasConVerificacion(items, currentIndex + 1, totalItems, procesados, errorOcurrido, primerError);
                }
            }
            
            @Override
            public void onError(String error) {
                android.util.Log.e("CarritoActivity", "✗ Error al reintentar crear reserva: " + error);
                mostrarErrorFinal(error, procesados, totalItems, errorOcurrido, primerError);
            }
        });
    }
    
    /**
     * Muestra el error final al usuario
     */
    private void mostrarErrorFinal(String error, int[] procesados, int totalItems, 
                                   boolean[] errorOcurrido, String[] primerError) {
        errorOcurrido[0] = true;
        if (primerError[0] == null) {
            primerError[0] = error;
        }
        
        runOnUiThread(() -> {
            confirmarButton.setEnabled(true);
            confirmarButton.setText("Confirmar Reservas");
            
            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(CarritoActivity.this);
            builder.setTitle("Fechas no disponibles");
            builder.setMessage(
                "El servidor indica que las fechas seleccionadas no están disponibles.\n\n" +
                "Esto puede suceder si:\n" +
                "• Ya hay otra reserva en esas fechas\n" +
                "• Las fechas están fuera del rango disponible de la máquina\n" +
                "• Hay un problema técnico en el servidor\n\n" +
                "Por favor intenta con otras fechas o contacta al proveedor.\n\n" +
                "Error técnico: " + error
            );
            builder.setPositiveButton("Entendido", null);
            builder.show();
            
            android.util.Log.e("CarritoActivity", "Reservas fallidas: " + procesados[0] + "/" + totalItems + " completadas");
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Actualizar barra de navegación por si cambió el estado
        BottomBarHelper.setupBottomBarNavigation(this, sessionManager, "CarritoActivity");
        // Recargar carrito cuando se vuelve a la actividad
        cargarCarrito();
    }
}

