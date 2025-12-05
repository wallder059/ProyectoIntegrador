package com.example.proyectointegrador1;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.proyectointegrador1.api.ApiClient;
import com.example.proyectointegrador1.models.Usuario;
import com.example.proyectointegrador1.services.ApiAuthService;

public class LoginActivity extends AppCompatActivity {

    private EditText usuarioEditText;
    private EditText contraseñaEditText;
    private Button ingresarButton;
    private TextView registerLink;
    private ApiAuthService apiAuthService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.headerCard), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicializar vistas
        usuarioEditText = findViewById(R.id.usuarioEditText);
        contraseñaEditText = findViewById(R.id.contraseñaEditText);
        ingresarButton = findViewById(R.id.ingresarButton);
        registerLink = findViewById(R.id.registerLink);

        // Inicializar ApiClient
        ApiClient.init(this);
        apiAuthService = new ApiAuthService(this);

        // Configurar listeners
        ingresarButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                realizarLogin();
            }
        });

        registerLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navegar a RegisterActivity
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }

    private void realizarLogin() {
        String email = usuarioEditText.getText().toString().trim();
        String contraseña = contraseñaEditText.getText().toString().trim();

        // Validaciones
        if (TextUtils.isEmpty(email)) {
            usuarioEditText.setError("Ingrese su correo electrónico");
            usuarioEditText.requestFocus();
            return;
        }

        // Validar formato de email
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            usuarioEditText.setError("Ingrese un correo válido");
            usuarioEditText.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(contraseña)) {
            contraseñaEditText.setError("Ingrese su contraseña");
            contraseñaEditText.requestFocus();
            return;
        }

        // Mostrar loading
        ingresarButton.setEnabled(false);
        ingresarButton.setText("Ingresando...");

        // Realizar login usando ApiAuthService (el backend solo acepta email)
        apiAuthService.login(email, contraseña, new ApiAuthService.AuthCallback() {
            @Override
            public void onSuccess(Usuario usuario) {
                // Login exitoso
                String nombreCompleto = usuario.getName() + (usuario.getLastname() != null ? " " + usuario.getLastname() : "");
                Toast.makeText(LoginActivity.this, "Bienvenido " + nombreCompleto, Toast.LENGTH_SHORT).show();
                
                // Navegar a MainActivity
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String error) {
                // Error en login
                Toast.makeText(LoginActivity.this, "Error: " + error, Toast.LENGTH_LONG).show();
                ingresarButton.setEnabled(true);
                ingresarButton.setText("Ingresar");
            }
        });
    }
}

