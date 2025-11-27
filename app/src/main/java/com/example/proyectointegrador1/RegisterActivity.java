package com.example.proyectointegrador1;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.proyectointegrador1.models.Usuario;
import com.example.proyectointegrador1.services.AuthService;

public class RegisterActivity extends AppCompatActivity {

    private EditText nombreEditText;
    private EditText telefonoEditText;
    private EditText correoEditText;
    private EditText usuarioEditText;
    private EditText contraseñaEditText;
    private RadioGroup rolRadioGroup;
    private Button continuarButton;
    private AuthService authService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.logoContainer), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicializar vistas
        nombreEditText = findViewById(R.id.nombreEditText);
        telefonoEditText = findViewById(R.id.telefonoEditText);
        correoEditText = findViewById(R.id.correoEditText);
        usuarioEditText = findViewById(R.id.usuarioEditText);
        contraseñaEditText = findViewById(R.id.contraseñaEditText);
        rolRadioGroup = findViewById(R.id.rolRadioGroup);
        continuarButton = findViewById(R.id.continuarButton);

        authService = new AuthService(this);

        // Configurar listener del botón
        continuarButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                realizarRegistro();
            }
        });
    }

    private void realizarRegistro() {
        String nombre = nombreEditText.getText().toString().trim();
        String telefono = telefonoEditText.getText().toString().trim();
        String correo = correoEditText.getText().toString().trim();
        String usuario = usuarioEditText.getText().toString().trim();
        String contraseña = contraseñaEditText.getText().toString().trim();

        // Validaciones
        if (TextUtils.isEmpty(nombre)) {
            nombreEditText.setError("Ingrese su nombre");
            nombreEditText.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(telefono)) {
            telefonoEditText.setError("Ingrese su teléfono");
            telefonoEditText.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(correo)) {
            correoEditText.setError("Ingrese su correo");
            correoEditText.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            correoEditText.setError("Ingrese un correo válido");
            correoEditText.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(usuario)) {
            usuarioEditText.setError("Ingrese un usuario");
            usuarioEditText.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(contraseña)) {
            contraseñaEditText.setError("Ingrese una contraseña");
            contraseñaEditText.requestFocus();
            return;
        }

        if (contraseña.length() < 6) {
            contraseñaEditText.setError("La contraseña debe tener al menos 6 caracteres");
            contraseñaEditText.requestFocus();
            return;
        }

        // Obtener rol seleccionado
        int selectedId = rolRadioGroup.getCheckedRadioButtonId();
        String rol = Usuario.ROL_CLIENTE; // Por defecto

        if (selectedId != -1) {
            RadioButton radioButton = findViewById(selectedId);
            rol = radioButton.getText().toString().equals("Cliente") ? 
                    Usuario.ROL_CLIENTE : Usuario.ROL_PRESTADOR;
        }

        // Mostrar loading
        continuarButton.setEnabled(false);
        continuarButton.setText("Registrando...");

        // Realizar registro
        authService.register(correo, contraseña, nombre, telefono, usuario, rol, 
                new AuthService.AuthCallback() {
                    @Override
                    public void onSuccess(Usuario usuario) {
                        // Registro exitoso
                        Toast.makeText(RegisterActivity.this, 
                                "Registro exitoso. Bienvenido " + usuario.getNombre(), 
                                Toast.LENGTH_SHORT).show();
                        
                        // Navegar a MainActivity
                        Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }

                    @Override
                    public void onError(String error) {
                        // Error en registro
                        Toast.makeText(RegisterActivity.this, "Error: " + error, Toast.LENGTH_LONG).show();
                        continuarButton.setEnabled(true);
                        continuarButton.setText("Continuar");
                    }
                });
    }
}

