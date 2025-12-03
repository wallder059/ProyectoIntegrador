package com.example.proyectointegrador1.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyectointegrador1.R;
import com.example.proyectointegrador1.models.Placa;
import com.google.android.material.button.MaterialButton;

import java.util.List;

/**
 * Adapter para mostrar la lista de placas en un RecyclerView
 */
public class PlacaAdapter extends RecyclerView.Adapter<PlacaAdapter.PlacaViewHolder> {
    private List<Placa> placas;
    private OnPlacaClickListener listener;

    public interface OnPlacaClickListener {
        void onDeleteClick(int position);
    }

    public PlacaAdapter(List<Placa> placas, OnPlacaClickListener listener) {
        this.placas = placas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PlacaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_placa, parent, false);
        return new PlacaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlacaViewHolder holder, int position) {
        Placa placa = placas.get(position);
        holder.numeroTextView.setText(placa.getNumero());
        
        if (placa.getDescripcion() != null && !placa.getDescripcion().isEmpty()) {
            holder.descripcionTextView.setText(placa.getDescripcion());
            holder.descripcionTextView.setVisibility(View.VISIBLE);
        } else {
            holder.descripcionTextView.setVisibility(View.GONE);
        }

        // Mostrar/ocultar botón de eliminar según si hay listener
        if (listener != null) {
            holder.deleteButton.setVisibility(View.VISIBLE);
            holder.deleteButton.setOnClickListener(v -> {
                listener.onDeleteClick(position);
            });
        } else {
            holder.deleteButton.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return placas != null ? placas.size() : 0;
    }

    static class PlacaViewHolder extends RecyclerView.ViewHolder {
        TextView numeroTextView;
        TextView descripcionTextView;
        MaterialButton deleteButton;

        PlacaViewHolder(@NonNull View itemView) {
            super(itemView);
            numeroTextView = itemView.findViewById(R.id.numeroTextView);
            descripcionTextView = itemView.findViewById(R.id.descripcionTextView);
            deleteButton = itemView.findViewById(R.id.deletePlacaButton);
        }
    }
}

