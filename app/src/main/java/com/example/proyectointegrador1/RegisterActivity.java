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

import com.example.proyectointegrador1.api.ApiClient;
import com.example.proyectointegrador1.models.Usuario;
import com.example.proyectointegrador1.services.ApiAuthService;
import com.example.proyectointegrador1.utils.SessionManager;

public class RegisterActivity extends AppCompatActivity {

    private EditText nombreEditText;
    private EditText telefonoEditText;
    private EditText correoEditText;
    private EditText usuarioEditText; // Se usa como apellido (lastname)
    private EditText contraseñaEditText;
    private RadioGroup rolRadioGroup;
    private RadioButton renterRadioButton;
    private RadioButton providerRadioButton;
    private Button continuarButton;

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
        continuarButton = findViewById(R.id.continuarButton);
        rolRadioGroup = findViewById(R.id.rolRadioGroup);
        renterRadioButton = findViewById(R.id.renterRadioButton);
        providerRadioButton = findViewById(R.id.providerRadioButton);
        
        // Mostrar opciones de rol (ya que el backend no permite cambiar después)
        if (rolRadioGroup != null) {
            rolRadioGroup.setVisibility(View.VISIBLE);
        }
        View rolLabel = findViewById(R.id.rolLabel);
        if (rolLabel != null) {
            rolLabel.setVisibility(View.VISIBLE);
        }
        
        // Por defecto, seleccionar RENTER
        if (renterRadioButton != null) {
            renterRadioButton.setChecked(true);
        }
        
        // Inicializar ApiClient (solo si no se ha hecho antes)
        ApiClient.init(this);

        // Configurar listener del botón
        continuarButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                realizarRegistro();
            }
        });
    }

    private void realizarRegistro() {
        String name = nombreEditText.getText().toString().trim();
        String lastname = usuarioEditText.getText().toString().trim(); // Usar campo usuario como apellido
        String email = correoEditText.getText().toString().trim();
        String password = contraseñaEditText.getText().toString().trim();
        String phone = telefonoEditText.getText().toString().trim();

        // Validaciones
        if (TextUtils.isEmpty(name)) {
            nombreEditText.setError("Ingrese su nombre");
            nombreEditText.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(lastname)) {
            usuarioEditText.setError("Ingrese su apellido");
            usuarioEditText.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(phone)) {
            telefonoEditText.setError("Ingrese su teléfono");
            telefonoEditText.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email)) {
            correoEditText.setError("Ingrese su correo");
            correoEditText.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            correoEditText.setError("Ingrese un correo válido");
            correoEditText.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            contraseñaEditText.setError("Ingrese una contraseña");
            contraseñaEditText.requestFocus();
            return;
        }

        if (password.length() < 6) {
            contraseñaEditText.setError("La contraseña debe tener al menos 6 caracteres");
            contraseñaEditText.requestFocus();
            return;
        }

        // Obtener el rol seleccionado
        String role = Usuario.ROL_RENTER; // Por defecto RENTER
        if (rolRadioGroup != null) {
            int selectedId = rolRadioGroup.getCheckedRadioButtonId();
            if (selectedId == R.id.providerRadioButton) {
                role = Usuario.ROL_PROVIDER;
            } else {
                role = Usuario.ROL_RENTER;
            }
        }

        // Mostrar loading
        continuarButton.setEnabled(false);
        continuarButton.setText("Registrando...");

        // Realizar registro usando ApiAuthService (que envía a la API)
        ApiAuthService apiAuthService = new ApiAuthService(this);
        apiAuthService.register(name, lastname, email, password, phone, role,
                new ApiAuthService.AuthCallback() {
                    @Override
                    public void onSuccess(Usuario usuario) {
                        // Registro exitoso
                        String nombreCompleto = name + " " + lastname;
                        
                        // Verificar el rol del usuario registrado
                        String rolRegistrado = usuario.getRol();
                        android.util.Log.d("RegisterActivity", "Usuario registrado con rol: " + rolRegistrado);
                        
                        // Si es proveedor, asegurarse de que NO esté en modo cliente
                        if (Usuario.ROL_PROVIDER.equals(rolRegistrado) || Usuario.ROL_PRESTADOR.equals(rolRegistrado)) {
                            // Desactivar modo cliente para proveedores (para que vean interfaz de proveedor)
                            SessionManager sessionMgr = new SessionManager(RegisterActivity.this);
                            sessionMgr.setVerComoCliente(false);
                            android.util.Log.d("RegisterActivity", "Usuario es PROVEEDOR - interfaz de proveedor activada");
                            
                            Toast.makeText(RegisterActivity.this, 
                                    "Registro exitoso como PROVEEDOR. Bienvenido " + nombreCompleto, 
                                    Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(RegisterActivity.this, 
                                    "Registro exitoso. Bienvenido " + nombreCompleto, 
                                    Toast.LENGTH_SHORT).show();
                        }
                        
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

