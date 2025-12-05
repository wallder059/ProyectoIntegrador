package com.example.proyectointegrador1.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyectointegrador1.DetalleMaquinariaActivity;
import com.example.proyectointegrador1.HistorialReservasActivity;
import com.example.proyectointegrador1.R;
import com.example.proyectointegrador1.api.ApiClient;
import com.example.proyectointegrador1.models.Maquinaria;
import com.example.proyectointegrador1.models.Reserva;
import com.example.proyectointegrador1.models.enums.BookingStatus;
import com.example.proyectointegrador1.services.ApiBookingService;
import com.example.proyectointegrador1.services.ApiMachineService;
import com.example.proyectointegrador1.utils.ModelConverter;

import java.io.File;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReservaAdapter extends RecyclerView.Adapter<ReservaAdapter.ViewHolder> {

    private List<Reserva> reservas;
    private Context context;
    private boolean esPrestador;
    private SimpleDateFormat dateFormat;
    private NumberFormat currencyFormat;
    private ApiMachineService apiMachineService;

    public ReservaAdapter(List<Reserva> reservas, Context context, boolean esPrestador) {
        this.reservas = reservas;
        this.context = context;
        this.esPrestador = esPrestador;
        this.dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        this.currencyFormat = null; // No usaremos NumberFormat, usaremos formato personalizado
        ApiClient.init(context); // Inicializar API Client
        this.apiMachineService = new ApiMachineService(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reserva, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Reserva reserva = reservas.get(position);
        
        // Cargar información de la maquinaria usando la API
        apiMachineService.getMachineById(reserva.getMaquinariaId(), new ApiMachineService.MachineCallback() {
            @Override
            public void onSuccess(com.example.proyectointegrador1.api.models.dto.MachineDetailDto machineDto) {
                // Convertir DTO a modelo antiguo
                Maquinaria maquinaria = ModelConverter.toMaquinaria(machineDto);
                if (maquinaria != null) {
                    holder.nombreMaquinariaTextView.setText(maquinaria.getNombre());
                    holder.categoriaTextView.setText(maquinaria.getCategoria());
                    
                    // Cargar imagen
                    if (maquinaria.getImagenes() != null && !maquinaria.getImagenes().isEmpty()) {
                        String imagenPath = maquinaria.getImagenes().get(0);
                        cargarImagen(holder, imagenPath);
                    }
                }
            }

            @Override
            public void onError(String error) {
                holder.nombreMaquinariaTextView.setText("Maquinaria no encontrada");
            }
        });

        // Mostrar fechas
        if (reserva.getFechaInicio() != null) {
            holder.fechaInicioTextView.setText("Inicio: " + dateFormat.format(reserva.getFechaInicio()));
        }
        if (reserva.getFechaFin() != null) {
            holder.fechaFinTextView.setText("Fin: " + dateFormat.format(reserva.getFechaFin()));
        }

        // Mostrar días y precio
        holder.diasTextView.setText(reserva.getDias() + " día(s)");
        holder.precioTextView.setText("Bs. " + String.format(java.util.Locale.getDefault(), "%.2f", reserva.getPrecioTotal()));

        // Mostrar estado con color
        String estado = reserva.getEstado();
        if (estado == null || estado.isEmpty()) {
            estado = Reserva.ESTADO_PENDIENTE;
        }
        holder.estadoTextView.setText(estado);
        int colorEstado = ContextCompat.getColor(context, Reserva.getColorEstado(estado));
        holder.estadoTextView.setTextColor(colorEstado);
        holder.estadoTextView.setBackgroundColor(ContextCompat.getColor(context, android.R.color.transparent));

        // Mostrar fecha de creación
        if (reserva.getFechaCreacion() != null) {
            holder.fechaCreacionTextView.setText("Reservado: " + dateFormat.format(reserva.getFechaCreacion()));
        }

        // Configurar botón ver detalle
        holder.verDetalleButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, DetalleMaquinariaActivity.class);
                intent.putExtra("MAQUINARIA_ID", reserva.getMaquinariaId());
                context.startActivity(intent);
            }
        });

        // Configurar acciones según el estado y el rol
        configurarAcciones(holder, reserva);
    }

    private void cargarImagen(ViewHolder holder, String imagenPath) {
        try {
            Bitmap bitmap = null;
            File imageFile = new File(imagenPath);
            if (imageFile.exists()) {
                bitmap = BitmapFactory.decodeFile(imagenPath);
            } else {
                try {
                    Uri uri = Uri.parse(imagenPath);
                    bitmap = MediaStore.Images.Media.getBitmap(context.getContentResolver(), uri);
                } catch (Exception e) {
                    android.util.Log.w("ReservaAdapter", "No se pudo cargar imagen desde URI: " + imagenPath);
                }
            }
            if (bitmap != null) {
                holder.imagenImageView.setImageBitmap(bitmap);
            } else {
                holder.imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } catch (Exception e) {
            holder.imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
        }
    }

    private void configurarAcciones(ViewHolder holder, Reserva reserva) {
        String estado = reserva.getEstado();
        holder.accionButton.setVisibility(View.VISIBLE);

        if (esPrestador) {
            // Acciones para prestador
            if (Reserva.ESTADO_PENDIENTE.equals(estado)) {
                holder.accionButton.setText("Confirmar");
                holder.accionButton.setOnClickListener(v -> confirmarReserva(reserva, holder.getAdapterPosition()));
            } else if (Reserva.ESTADO_CONFIRMADA.equals(estado)) {
                // Verificar si la fecha de inicio ya pasó
                if (reserva.getFechaInicio() != null && reserva.getFechaInicio().before(new Date())) {
                    holder.accionButton.setText("Marcar En Curso");
                    holder.accionButton.setOnClickListener(v -> marcarEnCurso(reserva, holder.getAdapterPosition()));
                } else {
                    holder.accionButton.setVisibility(View.GONE);
                }
            } else if (Reserva.ESTADO_EN_CURSO.equals(estado)) {
                // Verificar si la fecha de fin ya pasó
                if (reserva.getFechaFin() != null && reserva.getFechaFin().before(new Date())) {
                    holder.accionButton.setText("Completar");
                    holder.accionButton.setOnClickListener(v -> completarReserva(reserva, holder.getAdapterPosition()));
                } else {
                    holder.accionButton.setVisibility(View.GONE);
                }
            } else {
                holder.accionButton.setVisibility(View.GONE);
            }
        } else {
            // Acciones para cliente
            if (Reserva.ESTADO_PENDIENTE.equals(estado) || Reserva.ESTADO_CONFIRMADA.equals(estado)) {
                holder.accionButton.setText("Cancelar");
                holder.accionButton.setOnClickListener(v -> cancelarReserva(reserva, holder.getAdapterPosition()));
            } else {
                holder.accionButton.setVisibility(View.GONE);
            }
        }
    }

    private void confirmarReserva(Reserva reserva, int position) {
        new AlertDialog.Builder(context)
                .setTitle("Confirmar Reserva")
                .setMessage("¿Confirmar esta reserva?")
                .setPositiveButton("Confirmar", (dialog, which) -> {
                    actualizarEstado(reserva, Reserva.ESTADO_CONFIRMADA, position);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void marcarEnCurso(Reserva reserva, int position) {
        actualizarEstado(reserva, Reserva.ESTADO_EN_CURSO, position);
    }

    private void completarReserva(Reserva reserva, int position) {
        new AlertDialog.Builder(context)
                .setTitle("Completar Reserva")
                .setMessage("¿Marcar esta reserva como completada?")
                .setPositiveButton("Completar", (dialog, which) -> {
                    actualizarEstado(reserva, Reserva.ESTADO_COMPLETADA, position);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void cancelarReserva(Reserva reserva, int position) {
        new AlertDialog.Builder(context)
                .setTitle("Cancelar Reserva")
                .setMessage("¿Estás seguro de que deseas cancelar esta reserva?")
                .setPositiveButton("Cancelar Reserva", (dialog, which) -> {
                    actualizarEstado(reserva, Reserva.ESTADO_CANCELADA, position);
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void actualizarEstado(Reserva reserva, String nuevoEstado, int position) {
        // Convertir string de estado a BookingStatus enum
        BookingStatus statusEnum = null;
        if (Reserva.ESTADO_CANCELADA.equals(nuevoEstado)) {
            statusEnum = BookingStatus.Canceled;
        } else if (Reserva.ESTADO_CONFIRMADA.equals(nuevoEstado)) {
            statusEnum = BookingStatus.Confirmed;
        } else if (Reserva.ESTADO_COMPLETADA.equals(nuevoEstado)) {
            statusEnum = BookingStatus.Finished;
        } else if (Reserva.ESTADO_PENDIENTE.equals(nuevoEstado)) {
            statusEnum = BookingStatus.Pending;
        }
        
        if (statusEnum == null) {
            android.widget.Toast.makeText(context, "Estado inválido", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        
        ApiClient.init(context);
        ApiBookingService service = new ApiBookingService(context);
        service.updateBookingStatus(reserva.getId(), statusEnum, new ApiBookingService.VoidCallback() {
            @Override
            public void onSuccess() {
                reserva.setEstado(nuevoEstado);
                notifyItemChanged(position);
                if (context instanceof HistorialReservasActivity) {
                    ((HistorialReservasActivity) context).recargarReservas();
                }
                android.widget.Toast.makeText(context, "Estado actualizado", android.widget.Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                android.widget.Toast.makeText(context, "Error: " + error, android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return reservas != null ? reservas.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        android.widget.ImageView imagenImageView;
        TextView categoriaTextView;
        TextView nombreMaquinariaTextView;
        TextView fechaInicioTextView;
        TextView fechaFinTextView;
        TextView diasTextView;
        TextView precioTextView;
        TextView estadoTextView;
        TextView fechaCreacionTextView;
        com.google.android.material.button.MaterialButton verDetalleButton;
        com.google.android.material.button.MaterialButton accionButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (CardView) itemView;
            imagenImageView = itemView.findViewById(R.id.imagenImageView);
            categoriaTextView = itemView.findViewById(R.id.categoriaTextView);
            nombreMaquinariaTextView = itemView.findViewById(R.id.nombreMaquinariaTextView);
            fechaInicioTextView = itemView.findViewById(R.id.fechaInicioTextView);
            fechaFinTextView = itemView.findViewById(R.id.fechaFinTextView);
            diasTextView = itemView.findViewById(R.id.diasTextView);
            precioTextView = itemView.findViewById(R.id.precioTextView);
            estadoTextView = itemView.findViewById(R.id.estadoTextView);
            fechaCreacionTextView = itemView.findViewById(R.id.fechaCreacionTextView);
            verDetalleButton = itemView.findViewById(R.id.verDetalleButton);
            accionButton = itemView.findViewById(R.id.accionButton);
        }
    }
}

