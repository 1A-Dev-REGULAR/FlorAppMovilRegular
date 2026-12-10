package com.ispc.florappmovil;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ispc.florappmovil.api.FlorAppApi;
import com.ispc.florappmovil.api.RetrofitClient;
import com.ispc.florappmovil.models.Usuario;

import java.io.IOException;
import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private EditText etNombre;
    private EditText etApellido;
    private EditText etEmail;
    private Button btnModificar;

    private SessionManager sesion;
    private FlorAppApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sesion = new SessionManager(this);

        // Un invitado no tiene token: no puede ver el perfil
        if (!sesion.haySesion()) {
            Toast.makeText(this, "Iniciá sesión para ver tu perfil", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        api = RetrofitClient.getClient().create(FlorAppApi.class);

        Button btnCerrar = findViewById(R.id.btnCerrar);
        btnModificar = findViewById(R.id.btnModificar);
        etNombre = findViewById(R.id.etNombre);
        etApellido = findViewById(R.id.etApellido);
        etEmail = findViewById(R.id.etEmail);

        btnModificar.setOnClickListener(v -> actualizarPerfil());
        btnCerrar.setOnClickListener(v -> cerrarSesion());

        cargarPerfil();

        NavbarManager.setupNavbar(this, "perfil");
    }

    // GET /api/usuarios/{id}/ : trae los datos del usuario logueado
    private void cargarPerfil() {
        api.obtenerUsuario(sesion.obtenerHeaderAutorizacion(), sesion.obtenerUsuarioId())
                .enqueue(new Callback<Usuario>() {
                    @Override
                    public void onResponse(Call<Usuario> call, Response<Usuario> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Usuario usuario = response.body();
                            etNombre.setText(usuario.getNombre());
                            etApellido.setText(usuario.getApellido());
                            etEmail.setText(usuario.getEmail());
                        } else if (response.code() == 401) {
                            sesionVencida();
                        } else {
                            Toast.makeText(ProfileActivity.this,
                                    "No se pudieron cargar los datos (" + response.code() + ")",
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Usuario> call, Throwable t) {
                        Toast.makeText(ProfileActivity.this,
                                "Error de red: comprobá tu conexión", Toast.LENGTH_LONG).show();
                    }
                });
    }

    // PUT /api/usuarios/{id}/ : guarda los cambios del perfil
    private void actualizarPerfil() {
        String nombre = etNombre.getText() != null ? etNombre.getText().toString().trim() : "";
        String apellido = etApellido.getText() != null ? etApellido.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";

        limpiarErrores();

        boolean esValido = true;
        View primerCampoError = null;

        if (!esNombreOApellidoValido(nombre)) {
            etNombre.setError("Ingresá un nombre de 2 a 100 caracteres (solo letras y espacios)");
            primerCampoError = etNombre;
            esValido = false;
        }

        if (!esNombreOApellidoValido(apellido)) {
            etApellido.setError("Ingresá un apellido de 2 a 100 caracteres (solo letras y espacios)");
            if (primerCampoError == null) {
                primerCampoError = etApellido;
            }
            esValido = false;
        }

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Ingresá un correo electrónico válido");
            if (primerCampoError == null) {
                primerCampoError = etEmail;
            }
            esValido = false;
        }

        if (!esValido) {
            if (primerCampoError != null) {
                primerCampoError.requestFocus();
            }
            return;
        }

        btnModificar.setEnabled(false); // evita envíos dobles
        Usuario datos = new Usuario(nombre, apellido, email);

        api.actualizarUsuario(sesion.obtenerHeaderAutorizacion(), sesion.obtenerUsuarioId(), datos)
                .enqueue(new Callback<Usuario>() {
                    @Override
                    public void onResponse(Call<Usuario> call, Response<Usuario> response) {
                        btnModificar.setEnabled(true);
                        if (response.isSuccessful()) {
                            Toast.makeText(ProfileActivity.this,
                                    "Perfil actualizado con éxito", Toast.LENGTH_SHORT).show();
                        } else if (response.code() == 401) {
                            sesionVencida();
                        } else if (response.code() == 400) {
                            manejarError400(response.errorBody());
                        } else if (response.code() == 403) {
                            Toast.makeText(ProfileActivity.this,
                                    "No tenés permiso para modificar este perfil", Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(ProfileActivity.this,
                                    "Error del servidor (" + response.code() + ")", Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Usuario> call, Throwable t) {
                        btnModificar.setEnabled(true);
                        Toast.makeText(ProfileActivity.this,
                                "Error de red: comprobá tu conexión", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private boolean esNombreOApellidoValido(String valor) {
        if (TextUtils.isEmpty(valor) || valor.length() < 2 || valor.length() > 100) {
            return false;
        }
        return valor.matches("^[\\p{L} ]+$");
    }

    private void limpiarErrores() {
        etNombre.setError(null);
        etApellido.setError(null);
        etEmail.setError(null);
    }

    private void manejarError400(ResponseBody errorBody) {
        String detalle = leerCuerpoError(errorBody);
        String detalleLower = detalle.toLowerCase(Locale.ROOT);

        if (detalleLower.contains("email") || detalleLower.contains("correo")
                || detalleLower.contains("existe") || detalleLower.contains("already")
                || detalleLower.contains("unique")) {
            etEmail.setError("Este correo electrónico ya está en uso");
            etEmail.requestFocus();
            return;
        }

        Toast.makeText(this,
                detalle.isEmpty() ? "Datos inválidos" : detalle,
                Toast.LENGTH_LONG).show();
    }

    private String leerCuerpoError(ResponseBody errorBody) {
        if (errorBody == null) {
            return "";
        }
        try {
            return errorBody.string();
        } catch (IOException e) {
            return "";
        }
    }

    // El token venció (dura 30 minutos): se borra la sesión y se pide login otra vez
    private void sesionVencida() {
        sesion.cerrarSesion();
        Toast.makeText(this, "Tu sesión venció. Volvé a iniciar sesión.", Toast.LENGTH_LONG).show();
        irA(LoginActivity.class);
    }

    // Cerrar sesión: borra el token y vuelve a la pantalla de ingreso
    private void cerrarSesion() {
        sesion.cerrarSesion();
        Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
        irA(IngresoActivity.class);
    }

    // Abre una pantalla y borra el historial, así con "Atrás" no se vuelve al perfil
    private void irA(Class<?> destino) {
        Intent intent = new Intent(this, destino);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}