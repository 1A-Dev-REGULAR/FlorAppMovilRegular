package com.ispc.florappmovil;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.ispc.florappmovil.data.ContactoRepository;
import com.ispc.florappmovil.models.ContactoRequest;

import retrofit2.Response;

public class ContactoActivity extends AppCompatActivity {

    private EditText etNombre;
    private EditText etEmail;
    private EditText etMensaje;
    private Button btnEnviarContacto;
    private ContactoRepository contactoRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contacto);

        etNombre = findViewById(R.id.etNombre);
        etEmail = findViewById(R.id.etEmail);
        etMensaje = findViewById(R.id.etMensaje);
        btnEnviarContacto = findViewById(R.id.btnEnviarContacto);

        contactoRepository = new ContactoRepository();

        btnEnviarContacto.setOnClickListener(v -> validarYEnviar());

        NavbarManager.setupNavbar(this, "contacto");
    }

    private void validarYEnviar() {
        etNombre.setError(null);
        etEmail.setError(null);
        etMensaje.setError(null);

        String nombre = etNombre.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String mensaje = etMensaje.getText().toString().trim();

        boolean esValido = true;

        if (!ContactoRequest.esNombreValido(nombre)) {
            etNombre.setError("Ingresá un nombre válido");
            etNombre.requestFocus();
            esValido = false;
        }

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Ingresá un correo electrónico válido");
            if (esValido) {
                etEmail.requestFocus();
            }
            esValido = false;
        }


        if (mensaje.length() < 10 || mensaje.length() > 1000) {
            etMensaje.setError("El mensaje debe tener entre 10 y 1000 caracteres");
            if (esValido) {
                etMensaje.requestFocus();
            }
            esValido = false;
        }

        if (!esValido) {
            return;
        }



        btnEnviarContacto.setEnabled(false);

        new Thread(() -> {
            try {
                boolean enviado = contactoRepository.enviarMensajeContacto(nombre, email, mensaje);
                runOnUiThread(() -> {
                    btnEnviarContacto.setEnabled(true);
                    if (enviado) {
                        Toast.makeText(ContactoActivity.this, "¡Consulta enviada con éxito!", Toast.LENGTH_LONG).show();
                        etNombre.setText("");
                        etEmail.setText("");
                        etMensaje.setText("");
                    } else {
                        Toast.makeText(ContactoActivity.this, "No se pudo enviar la consulta. Revisá los datos.", Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    btnEnviarContacto.setEnabled(true);
                    Toast.makeText(ContactoActivity.this, "Error de conexión con el servidor", Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private void manejarRespuesta(int codigo) {
        btnEnviarContacto.setEnabled(true);

        if (codigo == 201) {
            Toast.makeText(ContactoActivity.this, "¡Consulta enviada con éxito!", Toast.LENGTH_LONG).show();
            etNombre.setText("");
            etEmail.setText("");
            etMensaje.setText("");
        } else if (codigo == 400) {
            Toast.makeText(ContactoActivity.this, "Datos inválidos o incompletos en el servidor", Toast.LENGTH_LONG).show();
        } else if (codigo == -1) {
            Toast.makeText(ContactoActivity.this, "No se pudo conectar con el servidor", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(ContactoActivity.this, "Error del servidor (" + codigo + ")", Toast.LENGTH_LONG).show();
        }
    }
}