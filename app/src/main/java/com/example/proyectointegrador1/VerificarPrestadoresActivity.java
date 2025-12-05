package com.example.proyectointegrador1;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyectointegrador1.adapters.PrestadorAdapter;
import com.example.proyectointegrador1.models.Usuario;
import com.example.proyectointegrador1.services.UsuarioService;
import com.example.proyectointegrador1.utils.SessionManager;

import java.util.List;

public class VerificarPrestadoresActivity extends AppCompatActivity {

    private RecyclerView prestadoresRecyclerView;
    private TextView sinPrestadoresTextView;
    private PrestadorAdapter adapter;
    private UsuarioService usuarioService;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verificar_prestadores);

        // Verificar sesión
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            finish();
            return;
        }

        // Inicializar servicios
        usuarioService = new UsuarioService(this);

        // Configurar toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Inicializar vistas
        prestadoresRecyclerView = findViewById(R.id.prestadoresRecyclerView);
        sinPrestadoresTextView = findViewById(R.id.sinPrestadoresTextView);

        // Configurar RecyclerView
        prestadoresRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PrestadorAdapter(null, usuarioService, new PrestadorAdapter.OnVerificacionChangedListener() {
            @Override
            public void onVerificacionChanged() {
                // Si el usuario actual fue actualizado, recargar datos
                cargarPrestadores();
            }
        });
        prestadoresRecyclerView.setAdapter(adapter);

        // Cargar prestadores
        cargarPrestadores();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void cargarPrestadores() {
        usuarioService.getPrestadores(new UsuarioService.UsuarioCallback() {
            @Override
            public void onSuccess(List<Usuario> prestadores) {
                if (prestadores == null || prestadores.isEmpty()) {
                    prestadoresRecyclerView.setVisibility(View.GONE);
                    sinPrestadoresTextView.setVisibility(View.VISIBLE);
                } else {
                    prestadoresRecyclerView.setVisibility(View.VISIBLE);
                    sinPrestadoresTextView.setVisibility(View.GONE);
                    adapter.updateData(prestadores);
                }
            }

            @Override
            public void onError(String error) {
                prestadoresRecyclerView.setVisibility(View.GONE);
                sinPrestadoresTextView.setVisibility(View.VISIBLE);
                sinPrestadoresTextView.setText("Error al cargar prestadores: " + error);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargar datos al volver
        cargarPrestadores();
    }
}



