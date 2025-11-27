package com.example.proyectointegrador1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyectointegrador1.adapters.MaquinariaCardAdapter;
import com.example.proyectointegrador1.models.Maquinaria;
import com.example.proyectointegrador1.models.Usuario;
import com.example.proyectointegrador1.services.AuthService;
import com.example.proyectointegrador1.services.MaquinariaService;
import com.example.proyectointegrador1.utils.SessionManager;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class PerfilActivity extends AppCompatActivity {

    private TextView nombreTextView;
    private TextView rolTextView;
    private TextView emailTextView;
    private TextView telefonoTextView;
    private TextView usuarioTextView;
    private TextView rolSectionTitle;
    private TextView rolSectionContent;
    private MaterialButton logoutButton;

    private SessionManager sessionManager;
    private AuthService authService;
    private MaquinariaService maquinariaService;
    private Usuario usuarioActual;
    
    private RecyclerView publicacionesRecyclerView;
    private TextView sinPublicacionesTextView;
    private android.view.View publicacionesCardView;
    private MaquinariaCardAdapter publicacionesAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        // Inicializar servicios
        sessionManager = new SessionManager(this);
        authService = new AuthService(this);
        maquinariaService = new MaquinariaService(this);
        usuarioActual = sessionManager.getCurrentUser();

        // Verificar sesión
        if (usuarioActual == null || !sessionManager.isLoggedIn()) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        // Inicializar vistas
        initViews();

        // Cargar información del usuario
        cargarInformacionUsuario();

        // Cargar publicaciones si es prestador
        if (sessionManager.isPrestador()) {
            cargarPublicaciones();
        }

        // Configurar botón de logout
        setupLogoutButton();
<<<<<<< HEAD
        
        // Configurar bottom bar navigation
        setupBottomBarNavigation();
=======
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargar publicaciones si es prestador
        if (sessionManager.isPrestador() && usuarioActual != null) {
            cargarPublicaciones();
        }
    }

    private void initViews() {
        nombreTextView = findViewById(R.id.nombreTextView);
        rolTextView = findViewById(R.id.rolTextView);
        emailTextView = findViewById(R.id.emailTextView);
        telefonoTextView = findViewById(R.id.telefonoTextView);
        usuarioTextView = findViewById(R.id.usuarioTextView);
        rolSectionTitle = findViewById(R.id.rolSectionTitle);
        rolSectionContent = findViewById(R.id.rolSectionContent);
        logoutButton = findViewById(R.id.logoutButton);
        
        // Vistas para publicaciones del prestador
        publicacionesRecyclerView = findViewById(R.id.publicacionesRecyclerView);
        sinPublicacionesTextView = findViewById(R.id.sinPublicacionesTextView);
        publicacionesCardView = findViewById(R.id.publicacionesCardView);
    }

    private void cargarInformacionUsuario() {
        if (usuarioActual == null) return;

        // Información básica
        nombreTextView.setText(usuarioActual.getNombre());
        emailTextView.setText(usuarioActual.getEmail());
        telefonoTextView.setText(usuarioActual.getTelefono() != null ? usuarioActual.getTelefono() : "No especificado");
        usuarioTextView.setText(usuarioActual.getUsuario());

        // Configurar según el rol
        if (sessionManager.isPrestador()) {
            // Prestador
            rolTextView.setText("Prestador de Maquinaria");
            rolSectionTitle.setText(getString(R.string.informacion_prestador));
            rolSectionContent.setText(getString(R.string.descripcion_prestador));
            // Mostrar sección de publicaciones
            if (publicacionesCardView != null) {
                publicacionesCardView.setVisibility(View.VISIBLE);
            }
        } else {
            // Cliente
            rolTextView.setText("Cliente");
            rolSectionTitle.setText(getString(R.string.informacion_cliente));
            rolSectionContent.setText(getString(R.string.descripcion_cliente));
            // Ocultar sección de publicaciones
            if (publicacionesCardView != null) {
                publicacionesCardView.setVisibility(View.GONE);
            }
        }
    }

    private void cargarPublicaciones() {
        if (usuarioActual == null || usuarioActual.getId() == null) {
            return;
        }

        maquinariaService.getMaquinariasByPrestador(usuarioActual.getId(), new MaquinariaService.MaquinariaCallback() {
            @Override
            public void onSuccess(List<Maquinaria> maquinarias) {
                if (publicacionesRecyclerView != null && sinPublicacionesTextView != null) {
                    if (maquinarias == null || maquinarias.isEmpty()) {
                        // No hay publicaciones
                        publicacionesRecyclerView.setVisibility(View.GONE);
                        sinPublicacionesTextView.setVisibility(View.VISIBLE);
                    } else {
                        // Hay publicaciones, mostrarlas
                        publicacionesRecyclerView.setVisibility(View.VISIBLE);
                        sinPublicacionesTextView.setVisibility(View.GONE);
                        
                        // Configurar RecyclerView
                        publicacionesRecyclerView.setLayoutManager(new LinearLayoutManager(PerfilActivity.this, LinearLayoutManager.HORIZONTAL, false));
                        publicacionesAdapter = new MaquinariaCardAdapter(maquinarias);
                        publicacionesRecyclerView.setAdapter(publicacionesAdapter);
                    }
                }
            }

            @Override
            public void onError(String error) {
                if (publicacionesRecyclerView != null && sinPublicacionesTextView != null) {
                    publicacionesRecyclerView.setVisibility(View.GONE);
                    sinPublicacionesTextView.setVisibility(View.VISIBLE);
                    sinPublicacionesTextView.setText("Error al cargar publicaciones");
                }
            }
        });
    }

    private void setupLogoutButton() {
        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarDialogoLogout();
            }
        });
    }

    private void mostrarDialogoLogout() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.cerrar_sesion))
                .setMessage(getString(R.string.confirmar_cerrar_sesion))
                .setPositiveButton(getString(R.string.si), (dialog, which) -> {
                    cerrarSesion();
                })
                .setNegativeButton(getString(R.string.no), null)
                .show();
    }

    private void cerrarSesion() {
        // Cerrar sesión
        authService.logout();

        // Mostrar mensaje
        Toast.makeText(this, getString(R.string.sesion_cerrada), Toast.LENGTH_SHORT).show();

        // Redirigir a Login
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
<<<<<<< HEAD
    
    private void setupBottomBarNavigation() {
        // Botón Menú
        View menuButton = findViewById(R.id.menuButton);
        TextView menuText = findViewById(R.id.menuText);
        
        if (sessionManager.isPrestador()) {
            // Para prestadores: cambiar texto a "Publicar"
            menuText.setText("Publicar");
            menuButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(PerfilActivity.this, PublicarMaquinariaActivity.class);
                    startActivity(intent);
                }
            });
        } else {
            // Para clientes: navegar al menú
            menuText.setText(getString(R.string.menu));
            menuButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(PerfilActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish();
                }
            });
        }

        // Botón Carrito - Solo visible para clientes
        View cartButton = findViewById(R.id.cartButton);
        if (sessionManager.isCliente()) {
            cartButton.setVisibility(View.VISIBLE);
            cartButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(PerfilActivity.this, CarritoActivity.class);
                    startActivity(intent);
                }
            });
        } else {
            // Ocultar carrito para prestadores
            cartButton.setVisibility(View.GONE);
        }

        // Botón Perfil - Ya estamos aquí, no hacer nada o resaltar
        View profileButton = findViewById(R.id.profileButton);
        profileButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Ya estamos en el perfil, no hacer nada
                // O podrías hacer scroll al inicio
            }
        });
    }
=======
>>>>>>> 2db8aca59567fb4d81c5185dff883b45bab1d8a0
}



