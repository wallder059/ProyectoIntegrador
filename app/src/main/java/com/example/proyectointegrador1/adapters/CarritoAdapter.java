package com.example.proyectointegrador1.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyectointegrador1.R;
import com.example.proyectointegrador1.models.ItemCarrito;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.ViewHolder> {

    private List<ItemCarrito> items;
    private OnItemClickListener listener;
    private SimpleDateFormat dateFormat;
    private NumberFormat currencyFormat;

    public interface OnItemClickListener {
        void onRemoveClick(int position);
    }

    public CarritoAdapter(List<ItemCarrito> items, OnItemClickListener listener) {
        this.items = items;
        this.listener = listener;
        this.dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        this.currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_carrito, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ItemCarrito item = items.get(position);
        
        holder.nombreTextView.setText(item.getNombreMaquinaria());
        holder.fechaInicioTextView.setText("Inicio: " + dateFormat.format(item.getFechaInicio()));
        holder.fechaFinTextView.setText("Fin: " + dateFormat.format(item.getFechaFin()));
        holder.diasTextView.setText(item.getDias() + " día(s)");
        holder.precioTextView.setText(currencyFormat.format(item.getPrecioTotal()));

        // TODO: Cargar imagen con Glide
        // if (!TextUtils.isEmpty(item.getImagenUrl())) {
        //     Glide.with(holder.itemView.getContext()).load(item.getImagenUrl()).into(holder.imagenImageView);
        // }

        holder.eliminarButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onRemoveClick(holder.getAdapterPosition());
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imagenImageView;
        TextView nombreTextView;
        TextView fechaInicioTextView;
        TextView fechaFinTextView;
        TextView diasTextView;
        TextView precioTextView;
        TextView eliminarButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imagenImageView = itemView.findViewById(R.id.imagenImageView);
            nombreTextView = itemView.findViewById(R.id.nombreTextView);
            fechaInicioTextView = itemView.findViewById(R.id.fechaInicioTextView);
            fechaFinTextView = itemView.findViewById(R.id.fechaFinTextView);
            diasTextView = itemView.findViewById(R.id.diasTextView);
            precioTextView = itemView.findViewById(R.id.precioTextView);
            eliminarButton = itemView.findViewById(R.id.eliminarButton);
        }
    }
}



