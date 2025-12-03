package com.example.proyectointegrador1.utils;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.proyectointegrador1.CarritoActivity;
import com.example.proyectointegrador1.MainActivity;
import com.example.proyectointegrador1.MapaMaquinariasActivity;
import com.example.proyectointegrador1.PerfilActivity;
import com.example.proyectointegrador1.PublicarMaquinariaActivity;

public class BottomBarHelper {
    
    public static void setupBottomBarNavigation(Context context, SessionManager sessionManager, 
                                                 String currentActivity) {
        View menuButton = ((android.app.Activity) context).findViewById(com.example.proyectointegrador1.R.id.menuButton);
        View cartButton = ((android.app.Activity) context).findViewById(com.example.proyectointegrador1.R.id.cartButton);
        View mapButton = ((android.app.Activity) context).findViewById(com.example.proyectointegrador1.R.id.mapButton);
        View profileButton = ((android.app.Activity) context).findViewById(com.example.proyectointegrador1.R.id.profileButton);
        
        TextView menuText = ((android.app.Activity) context).findViewById(com.example.proyectointegrador1.R.id.menuText);
        
        if (menuButton != null && menuText != null) {
            // Siempre mostrar "Inicio" que lleva al MainActivity
            menuText.setText("Inicio");
            menuButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!currentActivity.equals(MainActivity.class.getSimpleName())) {
                        Intent intent = new Intent(context, MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        context.startActivity(intent);
                        if (context instanceof android.app.Activity) {
                            ((android.app.Activity) context).finish();
                        }
                    }
                }
            });
        }
        
        // Botón Carrito / Publicar
        if (cartButton != null) {
            ImageView cartIcon = ((android.app.Activity) context).findViewById(com.example.proyectointegrador1.R.id.cartIcon);
            TextView cartText = ((android.app.Activity) context).findViewById(com.example.proyectointegrador1.R.id.cartText);
            
            if (sessionManager.puedeVerComoCliente()) {
                // Mostrar como Carrito
                cartButton.setVisibility(View.VISIBLE);
                if (cartText != null) {
                    cartText.setText(context.getString(com.example.proyectointegrador1.R.string.carrito));
                }
                if (cartIcon != null) {
                    cartIcon.setImageResource(android.R.drawable.ic_menu_agenda);
                }
                cartButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (!currentActivity.equals(CarritoActivity.class.getSimpleName())) {
                            Intent intent = new Intent(context, CarritoActivity.class);
                            context.startActivity(intent);
                        }
                    }
                });
            } else if (sessionManager.isPrestador()) {
                // Para prestadores, mostrar como Publicar
                cartButton.setVisibility(View.VISIBLE);
                if (cartText != null) {
                    cartText.setText("Publicar");
                }
                if (cartIcon != null) {
                    // Usar icono de editar para representar "Publicar"
                    cartIcon.setImageResource(android.R.drawable.ic_menu_edit);
                }
                cartButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (!currentActivity.equals(PublicarMaquinariaActivity.class.getSimpleName())) {
                            Intent intent = new Intent(context, PublicarMaquinariaActivity.class);
                            context.startActivity(intent);
                        }
                    }
                });
            } else {
                cartButton.setVisibility(View.GONE);
            }
        }
        
        // Botón Mapa
        if (mapButton != null) {
            if (sessionManager.puedeVerComoCliente()) {
                mapButton.setVisibility(View.VISIBLE);
                mapButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (!currentActivity.equals(MapaMaquinariasActivity.class.getSimpleName())) {
                            Intent intent = new Intent(context, MapaMaquinariasActivity.class);
                            context.startActivity(intent);
                        }
                    }
                });
            } else {
                mapButton.setVisibility(View.GONE);
            }
        }
        
        // Botón Perfil
        if (profileButton != null) {
            profileButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!currentActivity.equals(PerfilActivity.class.getSimpleName())) {
                        Intent intent = new Intent(context, PerfilActivity.class);
                        context.startActivity(intent);
                    }
                }
            });
        }
    }
}

