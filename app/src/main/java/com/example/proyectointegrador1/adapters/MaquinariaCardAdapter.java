package com.example.proyectointegrador1.adapters;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.proyectointegrador1.DetalleMaquinariaActivity;
import com.example.proyectointegrador1.R;
import com.example.proyectointegrador1.models.Maquinaria;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class MaquinariaCardAdapter extends RecyclerView.Adapter<MaquinariaCardAdapter.ViewHolder> {

    private List<Maquinaria> maquinarias;
    private NumberFormat currencyFormat;

    public MaquinariaCardAdapter(List<Maquinaria> maquinarias) {
        this.maquinarias = maquinarias;
        this.currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_maquinaria_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Maquinaria maquinaria = maquinarias.get(position);
        
        holder.nombreTextView.setText(maquinaria.getNombre());
        holder.descripcionTextView.setText(maquinaria.getDescripcion());
        holder.precioTextView.setText(currencyFormat.format(maquinaria.getPrecioPorDia()) + "/día");
        
        // Cargar imagen con Glide
        if (maquinaria.getImagenes() != null && !maquinaria.getImagenes().isEmpty() && maquinaria.getImagenes().get(0) != null) {
            try {
                Uri imagenUri = Uri.parse(maquinaria.getImagenes().get(0));
                Glide.with(holder.itemView.getContext())
                        .load(imagenUri)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_menu_gallery)
                        .centerCrop()
                        .into(holder.imagenImageView);
            } catch (Exception e) {
                android.util.Log.e("MaquinariaCardAdapter", "Error cargando imagen: " + e.getMessage());
                holder.imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } else {
            holder.imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
        }
        
        holder.cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), DetalleMaquinariaActivity.class);
                intent.putExtra("MAQUINARIA_ID", maquinaria.getId());
                v.getContext().startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return maquinarias != null ? maquinarias.size() : 0;
    }

    public void updateData(List<Maquinaria> newMaquinarias) {
        this.maquinarias = newMaquinarias;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        ImageView imagenImageView;
        TextView nombreTextView;
        TextView descripcionTextView;
        TextView precioTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (CardView) itemView;
            imagenImageView = itemView.findViewById(R.id.cardImage);
            nombreTextView = itemView.findViewById(R.id.cardTitle);
            descripcionTextView = itemView.findViewById(R.id.cardSubtitle);
            precioTextView = itemView.findViewById(R.id.cardPrecio);
        }
    }
}



