package com.ispc.florappmovil;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Patterns;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ispc.florappmovil.api.FlorAppApi;
import com.ispc.florappmovil.api.RetrofitClient;
import com.ispc.florappmovil.models.LoginRequest;
import com.ispc.florappmovil.models.TokenResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    // 1. Declaración de variables para los componentes visuales
    private EditText etUsuario;
    private EditText etPassword;
    private Button btnLogin;
    private TextView tvIrARegistro;
    private TextView tvInvitado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsuario = findViewById(R.id.etUsuario);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvIrARegistro = findViewById(R.id.tvIrARegistro);
        tvInvitado = findViewById(R.id.tvInvitado);

        // Ícono mostrar/ocultar contraseña
        configurarOjo(etPassword);

        tvIrARegistro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            }
        });

        tvInvitado.setOnClickListener(v -> {
            new SessionManager(LoginActivity.this).cerrarSesion(); // invitado: sin sesión
            Intent intent = new Intent(LoginActivity.this, GaleriaActivity.class);
            startActivity(intent);
            finish();
        });

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 4. Extracción y limpieza de datos
                String email = etUsuario.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                // 5. Validación de campos
                if (email.isEmpty() || password.isEmpty()) {
                    if (email.isEmpty()) {
                        etUsuario.setError("Ingrese su correo");
                    }
                    if (password.isEmpty()) {
                        etPassword.setError("Ingrese su contraseña");
                    }
                    Toast.makeText(LoginActivity.this, "Por favor complete todos los campos", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    etUsuario.setError("Ingrese un correo electrónico válido");
                    etUsuario.requestFocus();
                    return;
                }
                realizarLogin(email, password);
            }
        });
    }

    @SuppressLint("ClickableViewAccessibility")
    private void configurarOjo(EditText campo) {
        final boolean[] visible = {false};

        campo.setOnTouchListener((v, event) -> {
            final int DRAWABLE_RIGHT = 2;

            if (event.getAction() == MotionEvent.ACTION_UP) {
                if (campo.getCompoundDrawables()[DRAWABLE_RIGHT] != null) {
                    int iconWidth = campo.getCompoundDrawables()[DRAWABLE_RIGHT].getBounds().width();
                    int padding = 100; // zona segura para tocar

                    if (event.getRawX() >= (campo.getRight() - iconWidth - padding)) {
                        visible[0] = !visible[0];

                        if (visible[0]) {
                            // Mostrar contraseña
                            campo.setInputType(InputType.TYPE_CLASS_TEXT |
                                    InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                            campo.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_ojo_abierto, 0);
                        } else {
                            // Ocultar contraseña
                            campo.setInputType(InputType.TYPE_CLASS_TEXT |
                                    InputType.TYPE_TEXT_VARIATION_PASSWORD);
                            campo.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_ojo_cerrado, 0);
                        }

                        // Mantener el cursor al final
                        campo.setSelection(campo.getText().length());
                        return true;
                    }
                }
            }
            return false;
        });
    }

    // Método para enviar los datos a Django usando Retrofit

    private void realizarLogin(String email, String pass) {
        FlorAppApi api = RetrofitClient.getClient().create(FlorAppApi.class);
        LoginRequest request = new LoginRequest(email, pass);

        api.loginUsuario(request).enqueue(new Callback<TokenResponse>() {
            @Override
            public void onResponse(Call<TokenResponse> call, Response<TokenResponse> response) {
                if (response.isSuccessful() && response.body() != null) {

                    TokenResponse datos = response.body();
                    if (datos.getUser() == null || datos.getUser().getId() == null) {
                        Toast.makeText(LoginActivity.this, "Respuesta inesperada del servidor", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    new SessionManager(LoginActivity.this).guardarSesion(
                            datos.getAccess(), datos.getRefresh(), datos.getUser().getId(), datos.getUser().getRol());

                    Toast.makeText(LoginActivity.this, "¡Bienvenido a FlorApp!", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(LoginActivity.this, GaleriaActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();

                } else if (response.code() == 429) {
                    Toast.makeText(
                            LoginActivity.this,
                            "Demasiados intentos de inicio de sesión. Esperá un minuto e intentá de nuevo.",
                            Toast.LENGTH_LONG
                    ).show();
                } else {
                    Toast.makeText(LoginActivity.this, "Correo o contraseña incorrectos", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TokenResponse> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Error de red: Comprueba tu conexión", Toast.LENGTH_LONG).show();
            }
        });
    }
}
