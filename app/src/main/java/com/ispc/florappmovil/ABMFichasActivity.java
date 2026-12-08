package com.ispc.florappmovil;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import com.bumptech.glide.Glide;
import com.google.gson.JsonObject;
import com.ispc.florappmovil.api.FlorAppApi;
import com.ispc.florappmovil.api.RetrofitClient;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Response;

public class ABMFichasActivity extends AppCompatActivity {

    private TextView tvGestionFichas;
    // A13: la foto se achica a 1280 px de lado y menos de 500 KB antes de subirla
    private static final int LADO_MAXIMO = 1280;
    private static final int PESO_MAXIMO_BYTES = 500 * 1024;

    private EditText etNombreComun, etNombreCientifico, etDescripcion;
    private Spinner spinnerCategorias;
    private Button btnGuardar, btnGaleria;

    // A13: se usa cuando el servidor responde 401 al subir una foto
    private static class SesionVencidaException extends Exception { }
    private LinearLayout contenedorImagenesDinamicas;
    private String modo = "CREAR";
    private int especieId = -1;
    private int categoriaIdActual = -1;
    private final List<String> listaCategorias = new ArrayList<>();
    private final List<Integer> listaCategoriasId = new ArrayList<>();
    private final List<String> listaUrlsImagenes = new ArrayList<>();

    // A13: abre el selector de fotos de Android (Photo Picker). No necesita permisos:
    // la app solo recibe la foto que el usuario elige.
    // La foto NO se sube todavía: se guarda su dirección local (content://) y se muestra.
    // Se sube recién al tocar Guardar, así no quedan fotos huérfanas en el servidor.
    private final ActivityResultLauncher<PickVisualMediaRequest> selectorDeFotos =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    String fotoLocal = uri.toString();
                    listaUrlsImagenes.add(fotoLocal);
                    agregarVistaImagenDinamica(fotoLocal);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_abm_fichas);
        validarRolUsuario();
        vincularVistas();
        configurarModoPantalla();
        obtenerCategoriasBackend();
        configurarListeners();
    }

    private void validarRolUsuario() {
        int rolId = new SessionManager(this).obtenerRolId();
        if (rolId != 1 && rolId != 2) {
            Toast.makeText(this, "No tenés permisos para acceder a esta sección", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void vincularVistas() {
        tvGestionFichas = findViewById(R.id.tvGestionFichas);
        etNombreComun = findViewById(R.id.etNombreComun);
        etNombreCientifico = findViewById(R.id.etNombreCientifico);
        etDescripcion = findViewById(R.id.etDescripcion);
        spinnerCategorias = findViewById(R.id.spinnerCategorias);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnGaleria = findViewById(R.id.btnGaleria);
        contenedorImagenesDinamicas = findViewById(R.id.contenedorImagenesDinamicas);
    }

    private void configurarModoPantalla() {
        if (getIntent() != null && getIntent().hasExtra("MODO")) {
            modo = getIntent().getStringExtra("MODO");
        }
        if ("ACTUALIZAR".equals(modo)) {
            tvGestionFichas.setText("Actualizar ficha");
            btnGuardar.setText("Actualizar");
            especieId = getIntent().getIntExtra("ESPECIE_ID", -1);
            etNombreComun.setText(getIntent().getStringExtra("NOMBRE_COMUN"));
            etNombreCientifico.setText(getIntent().getStringExtra("NOMBRE_CIENTIFICO"));
            etDescripcion.setText(getIntent().getStringExtra("DESCRIPCION"));
            categoriaIdActual = getIntent().getIntExtra("CATEGORIA_ID", -1);
            ArrayList<String> imagenesActuales = getIntent().getStringArrayListExtra("IMAGENES");
            if (imagenesActuales != null) {
                for (String url : imagenesActuales) {
                    listaUrlsImagenes.add(url);
                    agregarVistaImagenDinamica(url);
                }
            }
        } else {
            tvGestionFichas.setText("Agregar ficha");
            btnGuardar.setText("Guardar");
        }
    }
    private void configurarListeners() {
        // A13: el botón + abre la galería, solo con imágenes
        btnGaleria.setOnClickListener(v -> selectorDeFotos.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));
        findViewById(R.id.btnCancelar).setOnClickListener(v -> finish());
        btnGuardar.setOnClickListener(v -> validarYGuardar());
    }
    private void validarYGuardar() {
        String nombreComun = etNombreComun.getText().toString().trim();
        String nombreCientifico = etNombreCientifico.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();

        if (nombreComun.isEmpty() || nombreCientifico.isEmpty() || descripcion.isEmpty()) {
            Toast.makeText(this, "Por favor complete todos los campos obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }
        if (listaCategoriasId.isEmpty() || spinnerCategorias.getSelectedItemPosition() < 0) {
            Toast.makeText(this, "Selecciona una categoría válida", Toast.LENGTH_SHORT).show();
            return;
        }
        int categoriaId = listaCategoriasId.get(spinnerCategorias.getSelectedItemPosition());
        SessionManager session = new SessionManager(this);

        enviarFichaBackend(nombreComun, nombreCientifico, descripcion, categoriaId, session.obtenerUsuarioId(), session.obtenerToken());
    }
    private void enviarFichaBackend(String comun, String cientifico, String desc, int catId, int userId, String token) {
        btnGuardar.setEnabled(false);
        Toast.makeText(this, "Guardando...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            // A13: primero se suben las fotos nuevas y se reemplazan por la URL del servidor
            List<String> urlsFinales;
            try {
                urlsFinales = subirFotosNuevas("Bearer " + token);
            } catch (SesionVencidaException e) {
                runOnUiThread(() -> SessionManager.manejarSesionVencida(this));
                return;
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "No se pudo subir la foto, revisá tu conexión", Toast.LENGTH_LONG).show();
                    btnGuardar.setEnabled(true);
                });
                return;
            }

            try {
                String urlStr = RetrofitClient.getBaseUrl() + "api/flora/especies/";
                String metodo = "POST";
                if ("ACTUALIZAR".equals(modo)) {
                    urlStr += especieId + "/";
                    metodo = "PUT";
                }
                HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
                conn.setRequestMethod(metodo);
                conn.setRequestProperty("Content-Type", "application/json; utf-8");
                conn.setRequestProperty("Authorization", "Bearer " + token);
                conn.setDoOutput(true);

                JSONObject jsonBody = new JSONObject();
                jsonBody.put("nombre_comun", comun);
                jsonBody.put("nombre_cientifico", cientifico);
                jsonBody.put("descripcion", desc);
                jsonBody.put("categoria", catId);
                jsonBody.put("usuario", userId);

                JSONArray jsonImagenes = new JSONArray();
                for (String imgUrl : urlsFinales) {
                    JSONObject imgObj = new JSONObject();
                    imgObj.put("url", imgUrl);
                    jsonImagenes.put(imgObj);
                }
                jsonBody.put("imagenes", jsonImagenes);

                try (OutputStream os = conn.getOutputStream()) {
                    byte[] input = jsonBody.toString().getBytes("utf-8");
                    os.write(input, 0, input.length);
                }

                int code = conn.getResponseCode();
                if (code == 401) {
                    conn.disconnect();
                    runOnUiThread(() -> SessionManager.manejarSesionVencida(this));
                    return;
                }
                runOnUiThread(() -> {
                    if (code == 200 || code == 201) {
                        Toast.makeText(this, "¡Ficha guardada!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Error al guardar (Código: " + code + ")", Toast.LENGTH_LONG).show();
                        btnGuardar.setEnabled(true);
                    }
                });
                conn.disconnect();
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error de red: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    btnGuardar.setEnabled(true);
                });
            }
        }).start();
    }
    private void obtenerCategoriasBackend() {
        new Thread(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(RetrofitClient.getBaseUrl() + "api/flora/categorias/").openConnection();
                conn.setRequestMethod("GET");

                if (conn.getResponseCode() == 200) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String linea;
                    while ((linea = reader.readLine()) != null) sb.append(linea);
                    reader.close();

                    JSONArray categorias = new JSONArray(sb.toString());
                    listaCategorias.clear();
                    listaCategoriasId.clear();

                    for (int i = 0; i < categorias.length(); i++) {
                        JSONObject cat = categorias.getJSONObject(i);
                        listaCategorias.add(cat.getString("categoria"));
                        listaCategoriasId.add(cat.getInt("id"));
                    }
                    runOnUiThread(() -> {
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listaCategorias);
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        spinnerCategorias.setAdapter(adapter);
                        int pos = listaCategoriasId.indexOf(categoriaIdActual);
                        if (pos >= 0) {
                            spinnerCategorias.setSelection(pos);
                        }
                    });
                }
                conn.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
    private void agregarVistaImagenDinamica(String urlImagen) {
        View vistaItem = getLayoutInflater().inflate(R.layout.item_imagen_gestion, contenedorImagenesDinamicas, false);
        ImageView imgMiniatura = vistaItem.findViewById(R.id.imgMiniatura);
        Glide.with(this).load(urlImagen).placeholder(R.drawable.ic_launcher_foreground).into(imgMiniatura);
        vistaItem.findViewById(R.id.btnEliminarImagen).setOnClickListener(v -> {
            contenedorImagenesDinamicas.removeView(vistaItem);
            listaUrlsImagenes.remove(urlImagen);
        });
        contenedorImagenesDinamicas.addView(vistaItem);
    }

    // A13: recorre las imágenes de la ficha. Las que ya son URLs (https://) quedan igual.
    // Las fotos nuevas del celular (content://) se suben y se reemplazan por la URL del servidor.
    // Se ejecuta en un hilo aparte (lo llama enviarFichaBackend).
    private List<String> subirFotosNuevas(String headerAutorizacion) throws Exception {
        List<String> urlsFinales = new ArrayList<>();
        for (String imagen : new ArrayList<>(listaUrlsImagenes)) {
            if (imagen.startsWith("content://")) {
                urlsFinales.add(subirUnaFoto(Uri.parse(imagen), headerAutorizacion));
            } else {
                urlsFinales.add(imagen);
            }
        }
        return urlsFinales;
    }

    // A13: comprime una foto y la sube al servidor (B12). Devuelve la URL https que responde.
    private String subirUnaFoto(Uri uri, String headerAutorizacion) throws Exception {
        byte[] fotoComprimida = comprimirFoto(uri);

        RequestBody cuerpo = RequestBody.create(fotoComprimida, MediaType.parse("image/jpeg"));
        MultipartBody.Part parte = MultipartBody.Part.createFormData("imagen", "foto.jpg", cuerpo);

        Response<JsonObject> respuesta = RetrofitClient.getClient()
                .create(FlorAppApi.class)
                .subirImagen(headerAutorizacion, parte)
                .execute();

        if (respuesta.code() == 401) {
            throw new SesionVencidaException();
        }
        if (respuesta.code() != 201 || respuesta.body() == null) {
            throw new Exception("El servidor respondió " + respuesta.code());
        }
        return respuesta.body().get("url").getAsString();
    }

    // A13: achica la foto para que suba rápido y no ocupe espacio de más en el servidor.
    private byte[] comprimirFoto(Uri uri) throws Exception {
        // 1. Leer solo el tamaño de la foto, sin cargarla entera en memoria
        BitmapFactory.Options opciones = new BitmapFactory.Options();
        opciones.inJustDecodeBounds = true;
        try (InputStream entrada = getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(entrada, null, opciones);
        }

        // 2. Cargarla reducida: se divide por 2 mientras el lado más largo siga siendo grande
        int escala = 1;
        while (Math.max(opciones.outWidth, opciones.outHeight) / (escala * 2) >= LADO_MAXIMO) {
            escala *= 2;
        }
        opciones.inJustDecodeBounds = false;
        opciones.inSampleSize = escala;
        Bitmap foto;
        try (InputStream entrada = getContentResolver().openInputStream(uri)) {
            foto = BitmapFactory.decodeStream(entrada, null, opciones);
        }
        if (foto == null) {
            throw new Exception("No se pudo leer la imagen");
        }

        // 3. Enderezar la foto si el celular la guardó girada (dato EXIF de orientación)
        int orientacion;
        try (InputStream entrada = getContentResolver().openInputStream(uri)) {
            orientacion = new ExifInterface(entrada).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        }
        int grados = 0;
        if (orientacion == ExifInterface.ORIENTATION_ROTATE_90) grados = 90;
        if (orientacion == ExifInterface.ORIENTATION_ROTATE_180) grados = 180;
        if (orientacion == ExifInterface.ORIENTATION_ROTATE_270) grados = 270;
        if (grados != 0) {
            Matrix giro = new Matrix();
            giro.postRotate(grados);
            foto = Bitmap.createBitmap(foto, 0, 0, foto.getWidth(), foto.getHeight(), giro, true);
        }

        // 4. Pasarla a JPEG y bajar la calidad hasta que pese menos de 500 KB
        int calidad = 85;
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        foto.compress(Bitmap.CompressFormat.JPEG, calidad, salida);
        while (salida.size() > PESO_MAXIMO_BYTES && calidad > 40) {
            calidad -= 10;
            salida.reset();
            foto.compress(Bitmap.CompressFormat.JPEG, calidad, salida);
        }
        foto.recycle();
        return salida.toByteArray();
    }
}