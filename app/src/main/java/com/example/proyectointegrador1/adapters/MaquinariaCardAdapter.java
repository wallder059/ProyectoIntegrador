package com.example.proyectointegrador1.adapters;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.File;
import java.io.IOException;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyectointegrador1.DetalleMaquinariaActivity;
import com.example.proyectointegrador1.R;
import com.example.proyectointegrador1.models.Maquinaria;
import com.example.proyectointegrador1.models.Placa;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MaquinariaCardAdapter extends RecyclerView.Adapter<MaquinariaCardAdapter.ViewHolder> {

    private List<Maquinaria> maquinarias;
    private NumberFormat currencyFormat;
    private SimpleDateFormat dateFormat;

    public MaquinariaCardAdapter(List<Maquinaria> maquinarias) {
        this.maquinarias = maquinarias;
        this.currencyFormat = null; // No usaremos NumberFormat, usaremos formato personalizado
        this.dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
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
        
        // Mostrar categoría
        if (maquinaria.getCategoria() != null) {
            holder.categoriaTextView.setText(maquinaria.getCategoria());
        } else {
            holder.categoriaTextView.setText("");
        }
        
        // Mostrar método de pago
        String metodoPago = "Método: ";
        if (maquinaria.getMetodoPago() != null) {
            switch (maquinaria.getMetodoPago()) {
                case Maquinaria.METODO_POR_DIAS:
                    metodoPago += "Por Días";
                    break;
                case Maquinaria.METODO_POR_HECTAREAS:
                    metodoPago += "Por Hectáreas";
                    if (maquinaria.getAreaHectareas() > 0) {
                        metodoPago += String.format(Locale.getDefault(), " (%.2f ha)", maquinaria.getAreaHectareas());
                    }
                    break;
                case Maquinaria.METODO_FIJO:
                    metodoPago += "Precio Fijo";
                    break;
                default:
                    metodoPago += "Por Días";
            }
        } else {
            metodoPago += "Por Días";
        }
        holder.metodoPagoTextView.setText(metodoPago);
        
        // Mostrar fechas disponibles
        if (maquinaria.getFechasDisponibles() != null && !maquinaria.getFechasDisponibles().isEmpty()) {
            android.util.Log.d("MaquinariaCardAdapter", "Fechas disponibles encontradas: " + maquinaria.getFechasDisponibles().size());
            if (maquinaria.getFechasDisponibles().size() >= 2) {
                Date fechaInicio = maquinaria.getFechasDisponibles().get(0);
                Date fechaFin = maquinaria.getFechasDisponibles().get(maquinaria.getFechasDisponibles().size() - 1);
                // Formato más corto para las cards
                SimpleDateFormat shortFormat = new SimpleDateFormat("dd/MM", Locale.getDefault());
                String fechasStr = "Disponible: " + shortFormat.format(fechaInicio) + " - " + shortFormat.format(fechaFin);
                holder.fechasTextView.setText(fechasStr);
                android.util.Log.d("MaquinariaCardAdapter", "Fechas mostradas: " + fechasStr);
            } else {
                Date fechaInicio = maquinaria.getFechasDisponibles().get(0);
                SimpleDateFormat shortFormat = new SimpleDateFormat("dd/MM", Locale.getDefault());
                holder.fechasTextView.setText("Disponible: " + shortFormat.format(fechaInicio));
            }
        } else {
            android.util.Log.d("MaquinariaCardAdapter", "No hay fechas disponibles para mostrar");
            holder.fechasTextView.setText("Disponible: Consultar");
        }
        
        // Mostrar placas
        if (maquinaria.getPlacas() != null && !maquinaria.getPlacas().isEmpty()) {
            StringBuilder placasStr = new StringBuilder("🔖 ");
            for (int i = 0; i < maquinaria.getPlacas().size() && i < 2; i++) {
                Placa placa = maquinaria.getPlacas().get(i);
                if (i > 0) placasStr.append(", ");
                placasStr.append(placa.getNumero());
            }
            if (maquinaria.getPlacas().size() > 2) {
                placasStr.append(" +").append(maquinaria.getPlacas().size() - 2).append(" más");
            }
            holder.placasTextView.setText(placasStr.toString());
            holder.placasTextView.setVisibility(android.view.View.VISIBLE);
        } else {
            holder.placasTextView.setVisibility(android.view.View.GONE);
        }
        
        // Mostrar precio según método de pago
        String precioStr;
        String precioFormateado = String.format(Locale.getDefault(), "Bs. %.2f", maquinaria.getPrecioPorDia());
        if (maquinaria.getMetodoPago() != null && maquinaria.getMetodoPago().equals(Maquinaria.METODO_POR_HECTAREAS)) {
            precioStr = precioFormateado + "/ha";
        } else if (maquinaria.getMetodoPago() != null && maquinaria.getMetodoPago().equals(Maquinaria.METODO_FIJO)) {
            precioStr = precioFormateado;
        } else {
            precioStr = precioFormateado + "/día";
        }
        holder.precioTextView.setText(precioStr);
        
        // Cargar imagen desde ruta o URI
        if (maquinaria.getImagenes() != null && !maquinaria.getImagenes().isEmpty()) {
            String imagenPath = maquinaria.getImagenes().get(0);
            if (imagenPath != null && !imagenPath.isEmpty()) {
                try {
                    Bitmap bitmap = null;
                    
                    // Verificar si es una ruta de archivo interno
                    File imageFile = new File(imagenPath);
                    if (imageFile.exists()) {
                        // Cargar desde archivo interno
                        bitmap = BitmapFactory.decodeFile(imagenPath);
                    } else {
                        // Intentar cargar desde URI de contenido
                        try {
                            Uri uri = Uri.parse(imagenPath);
                            bitmap = MediaStore.Images.Media.getBitmap(
                                    holder.itemView.getContext().getContentResolver(), uri);
                        } catch (Exception e) {
                            android.util.Log.w("MaquinariaCardAdapter", "No se pudo cargar imagen desde URI: " + imagenPath);
                        }
                    }
                    
                    if (bitmap != null) {
                        holder.imagenImageView.setImageBitmap(bitmap);
                    } else {
                        holder.imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
                    }
                } catch (Exception e) {
                    android.util.Log.e("MaquinariaCardAdapter", "Error cargando imagen: " + e.getMessage());
                    holder.imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            } else {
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
        TextView categoriaTextView;
        TextView nombreTextView;
        TextView descripcionTextView;
        TextView metodoPagoTextView;
        TextView fechasTextView;
        TextView placasTextView;
        TextView precioTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (CardView) itemView;
            imagenImageView = itemView.findViewById(R.id.cardImage);
            categoriaTextView = itemView.findViewById(R.id.cardCategoria);
            nombreTextView = itemView.findViewById(R.id.cardTitle);
            descripcionTextView = itemView.findViewById(R.id.cardSubtitle);
            metodoPagoTextView = itemView.findViewById(R.id.cardMetodoPago);
            fechasTextView = itemView.findViewById(R.id.cardFechas);
            placasTextView = itemView.findViewById(R.id.cardPlacas);
            precioTextView = itemView.findViewById(R.id.cardPrecio);
        }
    }
}



