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

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyectointegrador1.DetalleMaquinariaActivity;
import com.example.proyectointegrador1.EditarMaquinariaActivity;
import com.example.proyectointegrador1.PerfilActivity;
import com.example.proyectointegrador1.R;
import com.example.proyectointegrador1.api.ApiClient;
import com.example.proyectointegrador1.models.Maquinaria;
import com.example.proyectointegrador1.services.ApiMachineService;
import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.IOException;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MisPublicacionesAdapter extends RecyclerView.Adapter<MisPublicacionesAdapter.ViewHolder> {

    private List<Maquinaria> maquinarias;
    private NumberFormat currencyFormat;
    private SimpleDateFormat dateFormat;
    private PerfilActivity activity;

    public MisPublicacionesAdapter(List<Maquinaria> maquinarias, PerfilActivity activity) {
        this.maquinarias = maquinarias;
        this.activity = activity;
        this.currencyFormat = null; // No usaremos NumberFormat, usaremos formato personalizado
        this.dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_mis_publicaciones, parent, false);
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
            if (maquinaria.getFechasDisponibles().size() >= 2) {
                Date fechaInicio = maquinaria.getFechasDisponibles().get(0);
                Date fechaFin = maquinaria.getFechasDisponibles().get(maquinaria.getFechasDisponibles().size() - 1);
                SimpleDateFormat shortFormat = new SimpleDateFormat("dd/MM", Locale.getDefault());
                String fechasStr = "Disponible: " + shortFormat.format(fechaInicio) + " - " + shortFormat.format(fechaFin);
                holder.fechasTextView.setText(fechasStr);
            } else {
                Date fechaInicio = maquinaria.getFechasDisponibles().get(0);
                SimpleDateFormat shortFormat = new SimpleDateFormat("dd/MM", Locale.getDefault());
                holder.fechasTextView.setText("Disponible: " + shortFormat.format(fechaInicio));
            }
        } else {
            holder.fechasTextView.setText("Disponible: Consultar");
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
        
        // Mostrar estado
        if (maquinaria.getEstado() != null) {
            holder.estadoTextView.setText("Estado: " + maquinaria.getEstado());
        } else {
            holder.estadoTextView.setText("Estado: DISPONIBLE");
        }
        
        // Cargar imagen desde URL HTTP (retornada por el backend) o ruta local
        if (maquinaria.getImagenes() != null && !maquinaria.getImagenes().isEmpty()) {
            String imagenPath = maquinaria.getImagenes().get(0);
            android.util.Log.d("MisPublicacionesAdapter", "=== Cargando imagen para máquina: " + maquinaria.getNombre() + " ===");
            android.util.Log.d("MisPublicacionesAdapter", "Total de fotos: " + maquinaria.getImagenes().size());
            android.util.Log.d("MisPublicacionesAdapter", "Primera foto: " + imagenPath);
            
            if (imagenPath != null && !imagenPath.isEmpty()) {
                // Verificar si es una URL HTTP/HTTPS
                if (imagenPath.startsWith("http://") || imagenPath.startsWith("https://")) {
                    // Es una URL del servidor - usar Glide para cargar desde internet
                    android.util.Log.d("MisPublicacionesAdapter", "✓ Es una URL HTTP/HTTPS - usando Glide para cargar desde internet");
                    com.bumptech.glide.Glide.with(holder.itemView.getContext())
                        .load(imagenPath)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_menu_gallery)
                        .centerCrop()
                        .into(holder.imagenImageView);
                    android.util.Log.d("MisPublicacionesAdapter", "Glide configurado para cargar: " + imagenPath);
                } else {
                    // Es una ruta local o URI - cargar desde archivo/URI
                    android.util.Log.d("MisPublicacionesAdapter", "Es una ruta local o URI - intentando cargar desde archivo");
                    try {
                        Bitmap bitmap = null;
                        File imageFile = new File(imagenPath);
                        if (imageFile.exists()) {
                            android.util.Log.d("MisPublicacionesAdapter", "✓ Archivo encontrado: " + imagenPath);
                            bitmap = BitmapFactory.decodeFile(imagenPath);
                        } else {
                            android.util.Log.d("MisPublicacionesAdapter", "Archivo no encontrado, intentando como URI: " + imagenPath);
                            try {
                                Uri uri = Uri.parse(imagenPath);
                                bitmap = MediaStore.Images.Media.getBitmap(
                                        holder.itemView.getContext().getContentResolver(), uri);
                                android.util.Log.d("MisPublicacionesAdapter", "✓ Imagen cargada desde URI");
                            } catch (Exception e) {
                                android.util.Log.w("MisPublicacionesAdapter", "✗ No se pudo cargar imagen desde URI: " + imagenPath + " - " + e.getMessage());
                            }
                        }
                        if (bitmap != null) {
                            holder.imagenImageView.setImageBitmap(bitmap);
                            android.util.Log.d("MisPublicacionesAdapter", "✓ Imagen mostrada desde archivo local");
                        } else {
                            android.util.Log.w("MisPublicacionesAdapter", "✗ No se pudo cargar la imagen, mostrando placeholder");
                            holder.imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
                        }
                    } catch (Exception e) {
                        android.util.Log.e("MisPublicacionesAdapter", "✗ Error cargando imagen local: " + e.getMessage(), e);
                        holder.imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
                    }
                }
            } else {
                android.util.Log.w("MisPublicacionesAdapter", "✗ La URL/ruta de imagen está vacía");
                holder.imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } else {
            android.util.Log.d("MisPublicacionesAdapter", "✗ No hay imágenes para la máquina: " + maquinaria.getNombre());
            holder.imagenImageView.setImageResource(android.R.drawable.ic_menu_gallery);
        }
        
        // Configurar botón ver detalle
        holder.verDetalleButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), DetalleMaquinariaActivity.class);
                intent.putExtra("MAQUINARIA_ID", maquinaria.getId());
                v.getContext().startActivity(intent);
            }
        });
        
        // Configurar botón editar
        holder.editarButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), EditarMaquinariaActivity.class);
                intent.putExtra("MAQUINARIA_ID", maquinaria.getId());
                activity.startActivityForResult(intent, PerfilActivity.REQUEST_EDITAR_MAQUINARIA);
            }
        });
        
        // Configurar botón eliminar
        holder.eliminarButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarDialogoEliminar(maquinaria, holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        int count = maquinarias != null ? maquinarias.size() : 0;
        android.util.Log.d("MisPublicacionesAdapter", "getItemCount: " + count);
        return count;
    }

    public void updateData(List<Maquinaria> newMaquinarias) {
        if (newMaquinarias == null) {
            this.maquinarias = new ArrayList<>();
        } else {
            this.maquinarias = new ArrayList<>(newMaquinarias);
        }
        android.util.Log.d("MisPublicacionesAdapter", "updateData: Actualizando con " + this.maquinarias.size() + " publicaciones");
        notifyDataSetChanged();
    }

    public void removeItem(int position) {
        if (position >= 0 && position < maquinarias.size()) {
            maquinarias.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, maquinarias.size());
        }
    }

    private void mostrarDialogoEliminar(Maquinaria maquinaria, int position) {
        new AlertDialog.Builder(activity)
                .setTitle("Eliminar Publicación")
                .setMessage("¿Estás seguro de que deseas eliminar '" + maquinaria.getNombre() + "'? Esta acción no se puede deshacer.")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    eliminarMaquinaria(maquinaria.getId(), position);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarMaquinaria(String maquinariaId, int position) {
        ApiClient.init(activity);
        ApiMachineService service = new ApiMachineService(activity);
        service.deleteProviderMachine(maquinariaId, new ApiMachineService.VoidCallback() {
            @Override
            public void onSuccess() {
                android.util.Log.d("MisPublicacionesAdapter", "Maquinaria eliminada: " + maquinariaId);
                removeItem(position);
                activity.recargarPublicaciones();
                android.widget.Toast.makeText(activity, "Publicación eliminada exitosamente", android.widget.Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                android.widget.Toast.makeText(activity, "Error al eliminar: " + error, android.widget.Toast.LENGTH_LONG).show();
            }
        });
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        ImageView imagenImageView;
        TextView categoriaTextView;
        TextView nombreTextView;
        TextView descripcionTextView;
        TextView metodoPagoTextView;
        TextView fechasTextView;
        TextView precioTextView;
        TextView estadoTextView;
        MaterialButton verDetalleButton;
        MaterialButton editarButton;
        MaterialButton eliminarButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (CardView) itemView;
            imagenImageView = itemView.findViewById(R.id.imagenImageView);
            categoriaTextView = itemView.findViewById(R.id.categoriaTextView);
            nombreTextView = itemView.findViewById(R.id.nombreTextView);
            descripcionTextView = itemView.findViewById(R.id.descripcionTextView);
            metodoPagoTextView = itemView.findViewById(R.id.metodoPagoTextView);
            fechasTextView = itemView.findViewById(R.id.fechasTextView);
            precioTextView = itemView.findViewById(R.id.precioTextView);
            estadoTextView = itemView.findViewById(R.id.estadoTextView);
            verDetalleButton = itemView.findViewById(R.id.verDetalleButton);
            editarButton = itemView.findViewById(R.id.editarButton);
            eliminarButton = itemView.findViewById(R.id.eliminarButton);
        }
    }
}

