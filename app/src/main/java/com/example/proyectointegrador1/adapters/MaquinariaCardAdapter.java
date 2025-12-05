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
        
        // SOLO mostrar los campos que se envían al backend: title, description, category, tarifaBase
        holder.nombreTextView.setText(maquinaria.getNombre());
        holder.descripcionTextView.setText(maquinaria.getDescripcion());
        
        // Mostrar categoría
        if (maquinaria.getCategoria() != null) {
            String categoriaTexto = maquinaria.getCategoria();
            // Convertir a formato legible
            if (Maquinaria.CATEGORIA_CANA.equals(categoriaTexto)) {
                holder.categoriaTextView.setText("Caña");
            } else if (Maquinaria.CATEGORIA_SEMILLAS.equals(categoriaTexto)) {
                holder.categoriaTextView.setText("Semillas");
            } else if (Maquinaria.CATEGORIA_SERVICIO.equals(categoriaTexto)) {
                holder.categoriaTextView.setText("Servicios");
            } else {
                holder.categoriaTextView.setText(categoriaTexto);
            }
        } else {
            holder.categoriaTextView.setText("");
        }
        
        // Ocultar campos que no se envían al backend
        if (holder.metodoPagoTextView != null) {
            holder.metodoPagoTextView.setVisibility(android.view.View.GONE);
        }
        
        // Ocultar fechas - no se envía en el POST
        if (holder.fechasTextView != null) {
            holder.fechasTextView.setVisibility(android.view.View.GONE);
        }
        
        // Ocultar placas - no se envía en el POST
        if (holder.placasTextView != null) {
            holder.placasTextView.setVisibility(android.view.View.GONE);
        }
        
        // Mostrar precio (tarifaBase) - solo mostrar el precio base
        String precioStr = String.format(Locale.getDefault(), "Bs. %.2f", maquinaria.getPrecioPorDia());
        holder.precioTextView.setText(precioStr);
        
        // Cargar imagen desde URL HTTP (retornada por el backend) o ruta local
        if (maquinaria.getImagenes() != null && !maquinaria.getImagenes().isEmpty()) {
            String imagenPath = maquinaria.getImagenes().get(0);
            android.util.Log.d("MaquinariaCardAdapter", "=== Cargando imagen para máquina: " + maquinaria.getNombre() + " ===");
            android.util.Log.d("MaquinariaCardAdapter", "Total de fotos: " + maquinaria.getImagenes().size());
            android.util.Log.d("MaquinariaCardAdapter", "Primera foto: " + imagenPath);
            
            if (imagenPath != null && !imagenPath.isEmpty()) {
                // Verificar si es una URL HTTP/HTTPS
                if (imagenPath.startsWith("http://") || imagenPath.startsWith("https://")) {
                    // Es una URL del servidor - usar Glide para cargar desde internet
                    android.util.Log.d("MaquinariaCardAdapter", "✓ Es una URL HTTP/HTTPS - usando Glide para cargar desde internet");
                    com.bumptech.glide.Glide.with(holder.itemView.getContext())
                        .load(imagenPath)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_menu_gallery)
                        .centerCrop()
                        .into(holder.imagenImageView);
                    android.util.Log.d("MaquinariaCardAdapter", "Glide configurado para cargar: " + imagenPath);
                } else {
                    // Es una ruta local o URI - cargar desde archivo/URI
                    android.util.Log.d("MaquinariaCardAdapter", "Es una ruta local o URI - intentando cargar desde archivo");
                    try {
                        Bitmap bitmap = null;
                        
                        // Verificar si es una ruta de archivo interno
                        File imageFile = new File(imagenPath);
                        if (imageFile.exists()) {
                            // Cargar desde archivo interno
                            android.util.Log.d("MaquinariaCardAdapter", "✓ Archivo encontrado: " + imagenPath);
                            bitmap = BitmapFactory.decodeFile(imagenPath);
                        } else {
                            // Intentar cargar desde URI de contenido
                            android.util.Log.d("MaquinariaCardAdapter", "Archivo no encontrado, intentando como URI: " + imagenPath);
                            try {
                                Uri uri = Uri.parse(imagenPath);
                                bitmap = MediaStore.Images.Media.getBitmap(
                                        holder.itemView.getContext().getContentResolver(), uri);
                                android.util.Log.d("MaquinariaCardAdapter", "✓ Imagen cargada desde URI");
                            } catch (Exception e) {
                                android.util.Log.w("MaquinariaCardAdapter", "✗ No se pudo cargar imagen desde URI: " + imagenPath + " - " + e.getMessage());
                            }
                        }
                        
                        if (bitmap != null) {
                            holder.imagenImageView.setImageBitmap(bitmap);
                            android.util.Log.d("MaquinariaCardAdapter", "✓ Imagen mostrada desde archivo local");
                        } else {
                            android.util.Log.w("MaquinariaCardAdapter", "✗ No se pudo cargar la imagen, mostrando placeholder");
                            holder.imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
                        }
                    } catch (Exception e) {
                        android.util.Log.e("MaquinariaCardAdapter", "✗ Error cargando imagen local: " + e.getMessage(), e);
                        holder.imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
                    }
                }
            } else {
                android.util.Log.w("MaquinariaCardAdapter", "✗ La URL/ruta de imagen está vacía");
                holder.imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } else {
            android.util.Log.d("MaquinariaCardAdapter", "✗ No hay imágenes para la máquina: " + maquinaria.getNombre());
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



