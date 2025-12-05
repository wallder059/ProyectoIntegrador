package com.example.proyectointegrador1;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyectointegrador1.adapters.ReservaAdapter;
import com.example.proyectointegrador1.models.Reserva;
import com.example.proyectointegrador1.models.Usuario;
import com.example.proyectointegrador1.api.ApiClient;
import com.example.proyectointegrador1.services.ApiBookingService;
import com.example.proyectointegrador1.utils.ModelConverter;
import com.example.proyectointegrador1.utils.SessionManager;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistorialReservasActivity extends AppCompatActivity {

    private RecyclerView reservasRecyclerView;
    private TextView sinReservasTextView;
    private Spinner estadoSpinner;
    private MaterialButton filtrarFechaButton;
    private MaterialButton limpiarFiltrosButton;
    private TextView fechaFiltroTextView;

    private ApiBookingService apiBookingService;
    private SessionManager sessionManager;
    private Usuario usuarioActual;
    private ReservaAdapter adapter;

    private String estadoFiltro = "TODAS";
    private Date fechaDesde = null;
    private Date fechaHasta = null;
    private Calendar calendar;
    private SimpleDateFormat dateFormat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial_reservas);

        // Inicializar servicios
        ApiClient.init(this); // Inicializar API Client
        apiBookingService = new ApiBookingService(this);
        sessionManager = new SessionManager(this);
        usuarioActual = sessionManager.getCurrentUser();
        calendar = Calendar.getInstance();
        dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        // Verificar sesión
        if (usuarioActual == null || !sessionManager.isLoggedIn()) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        // Inicializar vistas
        initViews();

        // Configurar spinner de estados
        setupEstadoSpinner();

        // Configurar botones
        setupButtons();

        // Cargar reservas
        cargarReservas();
    }

    private void initViews() {
        reservasRecyclerView = findViewById(R.id.reservasRecyclerView);
        sinReservasTextView = findViewById(R.id.sinReservasTextView);
        estadoSpinner = findViewById(R.id.estadoSpinner);
        filtrarFechaButton = findViewById(R.id.filtrarFechaButton);
        limpiarFiltrosButton = findViewById(R.id.limpiarFiltrosButton);
        fechaFiltroTextView = findViewById(R.id.fechaFiltroTextView);

        // Configurar RecyclerView
        reservasRecyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private void setupEstadoSpinner() {
        String[] estados = {
            "TODAS",
            Reserva.ESTADO_PENDIENTE,
            Reserva.ESTADO_CONFIRMADA,
            Reserva.ESTADO_EN_CURSO,
            Reserva.ESTADO_COMPLETADA,
            Reserva.ESTADO_CANCELADA
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, estados);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        estadoSpinner.setAdapter(adapter);

        estadoSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                estadoFiltro = estados[position];
                cargarReservas();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupButtons() {
        filtrarFechaButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarDialogoFiltroFecha();
            }
        });

        limpiarFiltrosButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                estadoFiltro = "TODAS";
                fechaDesde = null;
                fechaHasta = null;
                estadoSpinner.setSelection(0);
                fechaFiltroTextView.setText("");
                cargarReservas();
            }
        });
    }

    private void mostrarDialogoFiltroFecha() {
        // Mostrar diálogo para seleccionar rango de fechas
        new android.app.AlertDialog.Builder(this)
                .setTitle("Filtrar por Fecha")
                .setMessage("Selecciona el rango de fechas")
                .setPositiveButton("Desde", (dialog, which) -> {
                    mostrarDatePickerDesde();
                })
                .setNeutralButton("Hasta", (dialog, which) -> {
                    mostrarDatePickerHasta();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarDatePickerDesde() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    fechaDesde = calendar.getTime();
                    actualizarTextoFiltroFecha();
                    cargarReservas();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void mostrarDatePickerHasta() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    fechaHasta = calendar.getTime();
                    actualizarTextoFiltroFecha();
                    cargarReservas();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        if (fechaDesde != null) {
            datePickerDialog.getDatePicker().setMinDate(fechaDesde.getTime());
        }
        datePickerDialog.show();
    }

    private void actualizarTextoFiltroFecha() {
        if (fechaDesde != null && fechaHasta != null) {
            fechaFiltroTextView.setText(dateFormat.format(fechaDesde) + " - " + dateFormat.format(fechaHasta));
        } else if (fechaDesde != null) {
            fechaFiltroTextView.setText("Desde: " + dateFormat.format(fechaDesde));
        } else if (fechaHasta != null) {
            fechaFiltroTextView.setText("Hasta: " + dateFormat.format(fechaHasta));
        } else {
            fechaFiltroTextView.setText("");
        }
    }

    private void cargarReservas() {
        if (usuarioActual == null || usuarioActual.getId() == null) {
            return;
        }

        // Mostrar loading
        reservasRecyclerView.setVisibility(View.GONE);
        sinReservasTextView.setVisibility(View.GONE);

        if (sessionManager.isPrestador()) {
            // Cargar reservas del prestador
            // Cargar reservas del provider usando la API
            apiBookingService.getProviderBookings(new ApiBookingService.BookingsCallback() {
                @Override
                public void onSuccess(List<com.example.proyectointegrador1.api.models.dto.BookingDetailDto> bookings) {
                    // Convertir DTOs a modelos antiguos y filtrar localmente
                    List<Reserva> reservas = ModelConverter.toReservaList(bookings);
                    reservas = filtrarReservas(reservas, estadoFiltro, fechaDesde, fechaHasta);
                    mostrarReservas(reservas);
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(HistorialReservasActivity.this, error, Toast.LENGTH_SHORT).show();
                    sinReservasTextView.setText("Error al cargar reservas");
                    sinReservasTextView.setVisibility(View.VISIBLE);
                }
            });
        } else {
            // Cargar reservas del renter usando la API
            apiBookingService.getRenterBookings(new ApiBookingService.BookingsCallback() {
                @Override
                public void onSuccess(List<com.example.proyectointegrador1.api.models.dto.BookingDetailDto> bookings) {
                    // Convertir DTOs a modelos antiguos y filtrar localmente
                    List<Reserva> reservas = ModelConverter.toReservaList(bookings);
                    reservas = filtrarReservas(reservas, estadoFiltro, fechaDesde, fechaHasta);
                    mostrarReservas(reservas);
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(HistorialReservasActivity.this, error, Toast.LENGTH_SHORT).show();
                    sinReservasTextView.setText("Error al cargar reservas");
                    sinReservasTextView.setVisibility(View.VISIBLE);
                }
            });
        }
    }

    private List<Reserva> filtrarReservas(List<Reserva> reservas, String estadoFiltro, Date fechaDesde, Date fechaHasta) {
        if (reservas == null) {
            return new ArrayList<>();
        }
        
        List<Reserva> reservasFiltradas = new ArrayList<>();
        
        for (Reserva reserva : reservas) {
            // Filtrar por estado
            if (!"TODAS".equals(estadoFiltro)) {
                if (reserva.getEstado() == null || !reserva.getEstado().equals(estadoFiltro)) {
                    continue;
                }
            }
            
            // Filtrar por fecha
            if (fechaDesde != null && reserva.getFechaInicio() != null) {
                if (reserva.getFechaInicio().before(fechaDesde)) {
                    continue;
                }
            }
            
            if (fechaHasta != null && reserva.getFechaInicio() != null) {
                if (reserva.getFechaInicio().after(fechaHasta)) {
                    continue;
                }
            }
            
            reservasFiltradas.add(reserva);
        }
        
        return reservasFiltradas;
    }

    private void mostrarReservas(List<Reserva> reservas) {
        if (reservas == null || reservas.isEmpty()) {
            reservasRecyclerView.setVisibility(View.GONE);
            sinReservasTextView.setVisibility(View.VISIBLE);
            sinReservasTextView.setText("No hay reservas con los filtros seleccionados");
        } else {
            reservasRecyclerView.setVisibility(View.VISIBLE);
            sinReservasTextView.setVisibility(View.GONE);
            adapter = new ReservaAdapter(reservas, this, sessionManager.isPrestador());
            reservasRecyclerView.setAdapter(adapter);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargar reservas al volver a la actividad
        cargarReservas();
    }

    public void recargarReservas() {
        cargarReservas();
    }
}

