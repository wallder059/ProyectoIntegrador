package com.example.proyectointegrador1.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyectointegrador1.R;
import com.example.proyectointegrador1.models.Usuario;
import com.example.proyectointegrador1.services.UsuarioService;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PrestadorAdapter extends RecyclerView.Adapter<PrestadorAdapter.PrestadorViewHolder> {
    private List<Usuario> prestadores;
    private UsuarioService usuarioService;
    private OnVerificacionChangedListener listener;

    public interface OnVerificacionChangedListener {
        void onVerificacionChanged();
    }

    public PrestadorAdapter(List<Usuario> prestadores, UsuarioService usuarioService, OnVerificacionChangedListener listener) {
        this.prestadores = prestadores != null ? prestadores : new ArrayList<>();
        this.usuarioService = usuarioService;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PrestadorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_prestador, parent, false);
        return new PrestadorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PrestadorViewHolder holder, int position) {
        Usuario prestador = prestadores.get(position);
        holder.bind(prestador);
    }

    @Override
    public int getItemCount() {
        return prestadores.size();
    }

    public void updateData(List<Usuario> nuevosPrestadores) {
        this.prestadores = nuevosPrestadores != null ? nuevosPrestadores : new ArrayList<>();
        notifyDataSetChanged();
    }

    class PrestadorViewHolder extends RecyclerView.ViewHolder {
        private TextView nombreTextView;
        private TextView emailTextView;
        private TextView telefonoTextView;
        private TextView estadoVerificacionTextView;
        private MaterialButton verificarButton;
        private CardView cardView;

        public PrestadorViewHolder(@NonNull View itemView) {
            super(itemView);
            nombreTextView = itemView.findViewById(R.id.nombreTextView);
            emailTextView = itemView.findViewById(R.id.emailTextView);
            telefonoTextView = itemView.findViewById(R.id.telefonoTextView);
            estadoVerificacionTextView = itemView.findViewById(R.id.estadoVerificacionTextView);
            verificarButton = itemView.findViewById(R.id.verificarButton);
            cardView = itemView.findViewById(R.id.cardView);
        }

        public void bind(Usuario prestador) {
            nombreTextView.setText(prestador.getNombre());
            emailTextView.setText(prestador.getEmail());
            telefonoTextView.setText(prestador.getTelefono() != null ? prestador.getTelefono() : "No especificado");
            
            // Actualizar estado de verificación
            if (prestador.isVerificado()) {
                estadoVerificacionTextView.setText("✓ Verificada");
                estadoVerificacionTextView.setTextColor(ContextCompat.getColor(itemView.getContext(), android.R.color.holo_green_dark));
                verificarButton.setText("Desverificar");
                verificarButton.setBackgroundTintList(ContextCompat.getColorStateList(itemView.getContext(), android.R.color.holo_red_dark));
            } else {
                estadoVerificacionTextView.setText("No Verificada");
                estadoVerificacionTextView.setTextColor(ContextCompat.getColor(itemView.getContext(), android.R.color.holo_red_dark));
                verificarButton.setText("Verificar");
                verificarButton.setBackgroundTintList(ContextCompat.getColorStateList(itemView.getContext(), R.color.primary_green));
            }

            verificarButton.setOnClickListener(v -> {
                boolean nuevoEstado = !prestador.isVerificado();
                usuarioService.verificarPrestador(prestador.getId(), nuevoEstado, new UsuarioService.SingleUsuarioCallback() {
                    @Override
                    public void onSuccess(Usuario usuario) {
                        // Actualizar el objeto en la lista
                        prestador.setVerificado(nuevoEstado);
                        notifyItemChanged(getAdapterPosition());
                        if (listener != null) {
                            listener.onVerificacionChanged();
                        }
                        Toast.makeText(itemView.getContext(), 
                            nuevoEstado ? "Prestador verificado" : "Verificación removida", 
                            Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(itemView.getContext(), "Error: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            });
        }
    }
}

