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
            long id = dbHelper.insertReserva(reserva);
            reserva.setId(String.valueOf(id));
            callback.onSuccess(reserva);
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
}
