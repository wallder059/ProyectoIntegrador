package com.example.proyectointegrador1.services;

import android.content.Context;

import com.example.proyectointegrador1.database.DatabaseHelper;
import com.example.proyectointegrador1.models.Reserva;

import java.util.List;

public class ReservaService {
    private static final String TAG = "ReservaService";
    private DatabaseHelper dbHelper;
    private Context context;

    public ReservaService(Context context) {
        this.context = context;
        this.dbHelper = new DatabaseHelper(context);
    }

    // Interfaz para callbacks
    public interface ReservaCallback {
        void onSuccess(Reserva reserva);
        void onError(String error);
    }

    public interface ReservasCallback {
        void onSuccess(List<Reserva> reservas);
        void onError(String error);
    }

    // Crear nueva reserva
    public void crearReserva(Reserva reserva, ReservaCallback callback) {
        try {
            // Validar que la maquinaria existe y que las fechas no tienen conflictos
            long maquinariaId = Long.parseLong(reserva.getMaquinariaId());
            
            // Verificar si hay conflictos de fechas con reservas existentes
            if (dbHelper.hayConflictoFechas(maquinariaId, reserva.getFechaInicio(), reserva.getFechaFin())) {
                callback.onError("Las fechas seleccionadas ya están reservadas. Por favor, seleccione otras fechas.");
                return;
            }
            
            // Si no hay conflictos, crear la reserva
            long id = dbHelper.insertReserva(reserva);
            reserva.setId(String.valueOf(id));
            callback.onSuccess(reserva);
        } catch (NumberFormatException e) {
            callback.onError("Error: ID de maquinaria inválido");
        } catch (Exception e) {
            callback.onError("Error al crear reserva: " + e.getMessage());
        }
    }

    // Obtener reservas de un cliente
    public void getReservasByCliente(String clienteId, ReservasCallback callback) {
        try {
            long id = Long.parseLong(clienteId);
            List<Reserva> reservas = dbHelper.getReservasByCliente(id);
            callback.onSuccess(reservas);
        } catch (Exception e) {
            callback.onError("Error al obtener reservas: " + e.getMessage());
        }
    }

    // Obtener reserva por ID
    public void getReservaById(String id, ReservaCallback callback) {
        try {
            long reservaId = Long.parseLong(id);
            Reserva reserva = dbHelper.getReservaById(reservaId);
            if (reserva != null) {
                callback.onSuccess(reserva);
            } else {
                callback.onError("Reserva no encontrada");
            }
        } catch (Exception e) {
            callback.onError("Error: " + e.getMessage());
        }
    }

    // Cancelar reserva
    public void cancelarReserva(String reservaId, ReservaCallback callback) {
        try {
            long id = Long.parseLong(reservaId);
            dbHelper.updateReservaEstado(id, Reserva.ESTADO_CANCELADA);
            getReservaById(reservaId, callback);
        } catch (Exception e) {
            callback.onError("Error al cancelar reserva: " + e.getMessage());
        }
    }

    // Obtener reservas por prestador
    public void getReservasByPrestador(String prestadorId, ReservasCallback callback) {
        try {
            long id = Long.parseLong(prestadorId);
            List<Reserva> reservas = dbHelper.getReservasByPrestador(id);
            callback.onSuccess(reservas);
        } catch (Exception e) {
            callback.onError("Error al obtener reservas: " + e.getMessage());
        }
    }

    // Obtener reservas por cliente con filtros
    public void getReservasByClienteWithFilters(String clienteId, String estado, 
                                                 java.util.Date fechaDesde, java.util.Date fechaHasta, 
                                                 ReservasCallback callback) {
        try {
            long id = Long.parseLong(clienteId);
            List<Reserva> reservas = dbHelper.getReservasByClienteWithFilters(id, estado, fechaDesde, fechaHasta);
            callback.onSuccess(reservas);
        } catch (Exception e) {
            callback.onError("Error al obtener reservas: " + e.getMessage());
        }
    }

    // Obtener reservas por prestador con filtros
    public void getReservasByPrestadorWithFilters(String prestadorId, String estado, 
                                                   java.util.Date fechaDesde, java.util.Date fechaHasta, 
                                                   ReservasCallback callback) {
        try {
            long id = Long.parseLong(prestadorId);
            List<Reserva> reservas = dbHelper.getReservasByPrestadorWithFilters(id, estado, fechaDesde, fechaHasta);
            callback.onSuccess(reservas);
        } catch (Exception e) {
            callback.onError("Error al obtener reservas: " + e.getMessage());
        }
    }

    // Actualizar estado de reserva
    public void actualizarEstadoReserva(String reservaId, String nuevoEstado, ReservaCallback callback) {
        try {
            long id = Long.parseLong(reservaId);
            dbHelper.updateReservaEstado(id, nuevoEstado);
            getReservaById(reservaId, callback);
        } catch (Exception e) {
            callback.onError("Error al actualizar estado: " + e.getMessage());
        }
    }

    // Obtener reservas activas de una maquinaria
    public void getReservasActivasByMaquinaria(String maquinariaId, ReservasCallback callback) {
        try {
            long id = Long.parseLong(maquinariaId);
            List<Reserva> reservas = dbHelper.getReservasActivasByMaquinaria(id);
            callback.onSuccess(reservas);
        } catch (Exception e) {
            callback.onError("Error al obtener reservas: " + e.getMessage());
        }
    }

    // Verificar si un rango de fechas está disponible
    public void verificarDisponibilidadFechas(String maquinariaId, java.util.Date fechaInicio, 
                                              java.util.Date fechaFin, 
                                              android.os.Handler handler,
                                              OnDisponibilidadChecked callback) {
        new Thread(() -> {
            try {
                long id = Long.parseLong(maquinariaId);
                boolean disponible = !dbHelper.hayConflictoFechas(id, fechaInicio, fechaFin);
                
                handler.post(() -> {
                    if (disponible) {
                        callback.onDisponible();
                    } else {
                        callback.onNoDisponible("Las fechas seleccionadas ya están reservadas");
                    }
                });
            } catch (Exception e) {
                handler.post(() -> callback.onError("Error al verificar disponibilidad: " + e.getMessage()));
            }
        }).start();
    }

    public interface OnDisponibilidadChecked {
        void onDisponible();
        void onNoDisponible(String motivo);
        void onError(String error);
    }
}
