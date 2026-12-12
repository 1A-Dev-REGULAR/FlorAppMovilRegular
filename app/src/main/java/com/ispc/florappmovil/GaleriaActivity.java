package com.ispc.florappmovil;

import androidx.activity.OnBackPressedCallback;
import android.view.ViewGroup;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.widget.Button;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.ispc.florappmovil.ui.galeria.FotosCarruselAdapter;
import com.ispc.florappmovil.api.RetrofitClient;
import android.widget.Spinner;
import java.util.ArrayList;
import java.util.List;

public class GaleriaActivity extends AppCompatActivity {
    private static final String URL_ESPECIES = RetrofitClient.getBaseUrl() + "api/flora/especies/";
    private static final String URL_CATEGORIAS = RetrofitClient.getBaseUrl() + "api/flora/categorias/";
    // A14: ángulo en el que la tarjeta está casi de canto y se cambia el contenido
    private static final float ANGULO_DE_CANTO = 88f;
    private LinearLayout contenedorEspecies;
    private Spinner spinnerCategorias;
    private List<String> listaCategorias = new ArrayList<>();
    private JSONArray todasLasEspecies = new JSONArray();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_galeria);
        spinnerCategorias = findViewById(R.id.spinnerCategorias);
        contenedorEspecies = findViewById(R.id.contenedorEspecies);
        spinnerCategorias.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String categoriaSeleccionada = listaCategorias.get(position);
                filtrarYMostrarEspecies(categoriaSeleccionada);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        obtenerCategoriasBackend();

        NavbarManager.setupNavbar(this, "fichas");


        // Al precionar Atrás en la Galería: preguntar antes de salir
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmarSalida();
            }
        });
    }


    // Modal al tocar Atrás: Aceptar vuelve a Ingreso; Cancelar se queda en la Galería
    private void confirmarSalida() {
        SessionManager sesion = new SessionManager(this);
        boolean haySesion = sesion.haySesion();

        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.modal_salir);
        dialog.setCancelable(false);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        TextView tvTitulo = dialog.findViewById(R.id.tvModalSalirTitulo);
        Button btnAceptar = dialog.findViewById(R.id.btnModalSalirAceptar);
        Button btnCancelar = dialog.findViewById(R.id.btnModalSalirCancelar);

        tvTitulo.setText(haySesion ? "¿Deseás cerrar sesión?" : "¿Deseás salir?");

        btnAceptar.setOnClickListener(v -> {
            dialog.dismiss();
            if (haySesion) {
                sesion.cerrarSesion();
                Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
            }
            Intent intent = new Intent(this, IngresoActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        btnCancelar.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
        // Mismo ancho siempre (80% de la pantalla), sin importar el largo del texto
        if (dialog.getWindow() != null) {
            int ancho = (int) (getResources().getDisplayMetrics().widthPixels * 0.80);
            dialog.getWindow().setLayout(ancho, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private void obtenerCategoriasBackend() {
        new Thread(() -> {
            try {
                URL url = new URL(URL_CATEGORIAS);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(8000);

                if (conn.getResponseCode() == 200) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String linea;
                    while ((linea = reader.readLine()) != null) sb.append(linea);
                    reader.close();
                    JSONArray arrayCat = new JSONArray(sb.toString());
                    listaCategorias.clear();
                    listaCategorias.add("Todas las categorías");

                    for (int i = 0; i < arrayCat.length(); i++) {
                        JSONObject cat = arrayCat.getJSONObject(i);
                        String nombreCat = cat.optString("categoria", "");


                        if (!nombreCat.isEmpty()) {
                            listaCategorias.add(nombreCat);
                        }
                    }
                    runOnUiThread(this::actualizarSpinner);
                }
                conn.disconnect();
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(GaleriaActivity.this, "Error al cargar categorías", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
    private void actualizarSpinner() {

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        listaCategorias
                );
        spinnerCategorias.setAdapter(adapter);
    }

    private void obtenerEspeciesBackend() {
        new Thread(() -> {
            String respuestaJson = "";
            int codigoRespuesta = -1;
            HttpURLConnection conn = null;

            try {
                URL url = new URL(URL_ESPECIES);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Accept", "application/json");
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                codigoRespuesta = conn.getResponseCode();

                if (codigoRespuesta == 200) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String linea;
                    while ((linea = reader.readLine()) != null) {
                        sb.append(linea);
                    }
                    reader.close();
                    respuestaJson = sb.toString();
                }
            } catch (Exception e) {
                codigoRespuesta = -1;
            } finally {
                if (conn != null) conn.disconnect();
            }

            final int estado = codigoRespuesta;
            final String jsonFinal = respuestaJson;

            runOnUiThread(() -> manejarRespuestaEspecies(estado, jsonFinal));
        }).start();
    }
    public void recargarDatos() {
        obtenerEspeciesBackend();
    }

    @Override
    protected void onResume() {
        super.onResume();
        recargarDatos();
    }
    private void manejarRespuestaEspecies(int codigo, String json) {
        if (codigo == 200 && !json.isEmpty()) {
            try {
                todasLasEspecies = new JSONArray(json);

                String categoriaSeleccionada = spinnerCategorias.getSelectedItem() != null ?
                        spinnerCategorias.getSelectedItem().toString() : "Todas las categorías";

                filtrarYMostrarEspecies(categoriaSeleccionada);
            } catch (Exception e) {
                Toast.makeText(this, "Error al procesar los datos de las plantas", Toast.LENGTH_SHORT).show();
            }
        } else if (codigo == -1) {
            Toast.makeText(this, "No se pudo conectar con el servidor", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Error del servidor (" + codigo + ")", Toast.LENGTH_LONG).show();
        }
    }

    private void filtrarYMostrarEspecies(String categoriaFiltro) {
        contenedorEspecies.removeAllViews();
        int contadorEspeciesMostradas = 0;
        try {
            for (int i = 0; i < todasLasEspecies.length(); i++) {
                JSONObject especie = todasLasEspecies.getJSONObject(i);
                JSONObject categoriaDetalle =
                        especie.optJSONObject("categoria_detalle");
                String catEspecie = "";

                if (categoriaDetalle != null) {
                    catEspecie =
                            categoriaDetalle.optString(
                                    "categoria",
                                    ""
                            );
                }
                boolean mostrarTodas = categoriaFiltro.equals("Todas las categorías");
                boolean coincideCategoria = catEspecie.equalsIgnoreCase(categoriaFiltro);

                if (mostrarTodas || coincideCategoria) {
                    crearTarjetaEspecie(especie);
                    contadorEspeciesMostradas++;
                }
            }

            if (contadorEspeciesMostradas == 0) {
                TextView tvSinEspecies = new TextView(this);
                tvSinEspecies.setText("Esta categoría todavía no cuenta con fichas cargadas.");
                tvSinEspecies.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                tvSinEspecies.setTextColor(getResources().getColor(R.color.gris, null));
                tvSinEspecies.setTextSize(14);
                tvSinEspecies.setPadding(32, 64, 32, 32);

                contenedorEspecies.addView(tvSinEspecies);
            }
        } catch (Exception ignored) {
        }
    }
    private void crearTarjetaEspecie(JSONObject especie) {

        try {
            View ficha = getLayoutInflater().inflate(
                    R.layout.item_ficha,
                    contenedorEspecies,
                    false
            );
            // A15: frente de la tarjeta con el carrusel de fotos y sus puntitos
            View contenedorFotos =
                    ficha.findViewById(R.id.contenedorFotos);
            ViewPager2 carruselFotos =
                    ficha.findViewById(R.id.carruselFotos);
            TabLayout puntosCarrusel =
                    ficha.findViewById(R.id.puntosCarrusel);
            TextView tvDescripcion =
                    ficha.findViewById(
                            R.id.tvDescripcion
                    );
            // A14: el dorso es la descripción dentro de su propio desplazamiento
            View scrollDescripcion =
                    ficha.findViewById(R.id.scrollDescripcion);
            TextView tvNombreComun =
                    ficha.findViewById(R.id.tvNombreComun);
            TextView tvNombreCientifico =
                    ficha.findViewById(R.id.tvNombreCientifico);
            TextView tvCategoria =
                    ficha.findViewById(R.id.tvCategoria);
            String descripcion =
                    especie.optString(
                            "descripcion",
                            ""
                    );
            JSONObject categoriaDetalle =
                    especie.optJSONObject(
                            "categoria_detalle"
                    );
            String categoria = "";
            if (categoriaDetalle != null) {
                categoria =
                        categoriaDetalle.optString(
                                "categoria",
                                ""
                        );
            }
            String nombreComun =
                    especie.optString(
                            "nombre_comun",
                            "Sin nombre"
                    );
            String nombreCientifico =
                    especie.optString(
                            "nombre_cientifico",
                            "Sin nombre científico"
                    );
            tvDescripcion.setText(descripcion);
            tvNombreComun.setText(nombreComun);
            tvNombreCientifico.setText(nombreCientifico);
            tvCategoria.setText(categoria);
            // A15: juntar todas las URLs de fotos de la ficha
            List<String> urlsFotos = new ArrayList<>();
            JSONArray imagenes =
                    especie.optJSONArray("imagenes");
            if (imagenes != null) {
                for (int i = 0; i < imagenes.length(); i++) {
                    JSONObject imagen = imagenes.optJSONObject(i);
                    if (imagen != null) {
                        String url = imagen.optString("url", "");
                        if (!url.isEmpty()) {
                            urlsFotos.add(url);
                        }
                    }
                }
            }
            if (urlsFotos.isEmpty()) {
                urlsFotos.add(""); // sin fotos: el adaptador muestra la imagen de reemplazo
            }

            // A14: el giro se dispara al tocar la tarjeta o cualquier foto del carrusel
            Runnable girar = () -> girarTarjeta(ficha, contenedorFotos, tvCategoria, scrollDescripcion);

            FotosCarruselAdapter adaptador = new FotosCarruselAdapter(urlsFotos, girar);
            carruselFotos.setAdapter(adaptador);

            // A15: con 2 fotos o más, carrusel circular con puntitos
            if (adaptador.getCantidadFotos() > 1) {
                configurarPuntos(carruselFotos, puntosCarrusel, adaptador);
            }

            ficha.setOnClickListener(v -> girar.run());
            tvDescripcion.setOnClickListener(v -> girar.run());

            // A14: si la descripción es larga, se desplaza dentro de la tarjeta.
            // Al tocarla, se le pide a la Galería que no se quede con el movimiento.
            scrollDescripcion.setOnTouchListener((v, evento) -> {
                if (evento.getAction() == MotionEvent.ACTION_DOWN
                        && (v.canScrollVertically(1) || v.canScrollVertically(-1))) {
                    v.getParent().requestDisallowInterceptTouchEvent(true);
                }
                return false;
            });
            contenedorEspecies.addView(ficha);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // A15: crea un puntito por foto y los mantiene sincronizados con el carrusel circular.
    // El carrusel tiene muchas vueltas, por eso el puntito es la posición % cantidad de fotos.
    private void configurarPuntos(ViewPager2 carrusel, TabLayout puntos, FotosCarruselAdapter adaptador) {
        int total = adaptador.getCantidadFotos();
        puntos.setVisibility(View.VISIBLE);
        for (int i = 0; i < total; i++) {
            TabLayout.Tab punto = puntos.newTab();
            punto.setContentDescription("Foto " + (i + 1) + " de " + total);
            puntos.addTab(punto, false);
        }

        // Al deslizar: se marca el puntito de la foto que se ve
        carrusel.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int posicion) {
                TabLayout.Tab punto = puntos.getTabAt(posicion % total);
                if (punto != null && !punto.isSelected()) {
                    punto.select();
                }
            }
        });

        // Al tocar un puntito: se va a esa foto dentro de la vuelta actual
        puntos.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab punto) {
                int actual = carrusel.getCurrentItem();
                int destino = actual - (actual % total) + punto.getPosition();
                if (destino != actual) {
                    carrusel.setCurrentItem(destino, true);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab punto) { }

            @Override
            public void onTabReselected(TabLayout.Tab punto) { }
        });

        // Arranca en la primera foto, en la mitad de las vueltas
        carrusel.setCurrentItem(adaptador.getPosicionInicial(), false);
    }

    // A14: gira la tarjeta sobre su eje vertical. Cuando está casi de canto (88°) no se ve el contenido:
    // ahí cambia el frente (fotos y categoría) por el dorso (descripción), y termina de girar.
    // Si el celular tiene las animaciones desactivadas, Android hace el cambio sin girar.
    private void girarTarjeta(View ficha, View frente, View tvCategoria, View dorso) {
        if (ficha.getRotationY() != 0f) {
            return; // ya está girando: se ignora el toque
        }
        boolean mostrarDescripcion = dorso.getVisibility() == View.GONE;

        // La tarjeta conserva el mismo alto de los dos lados: se fija el alto actual (el del frente)
        ViewGroup.LayoutParams medidas = ficha.getLayoutParams();
        if (medidas.height != ficha.getHeight()) {
            medidas.height = ficha.getHeight();
            ficha.setLayoutParams(medidas);
        }
        float densidad = getResources().getDisplayMetrics().density;
        ficha.setCameraDistance(8000 * densidad); // evita que la tarjeta se deforme al girar

        // Durante el giro se quita la sombra (elevation): con la tarjeta de canto, el cálculo de la
        // sombra hace fallar el dibujo en algunos celulares. Por eso tampoco se llega a 90° exactos.
        float elevacionOriginal = ficha.getElevation();
        ficha.setElevation(0f);

        ficha.animate()
                .rotationY(ANGULO_DE_CANTO)
                .setDuration(150)
                .withEndAction(() -> {
                    frente.setVisibility(mostrarDescripcion ? View.GONE : View.VISIBLE);
                    tvCategoria.setVisibility(mostrarDescripcion ? View.GONE : View.VISIBLE);
                    dorso.setVisibility(mostrarDescripcion ? View.VISIBLE : View.GONE);
                    dorso.scrollTo(0, 0); // la descripción siempre arranca desde el principio
                    ficha.setRotationY(-ANGULO_DE_CANTO);
                    ficha.animate()
                            .rotationY(0f)
                            .setDuration(150)
                            .withEndAction(() -> {
                                ficha.setElevation(elevacionOriginal);
                                ficha.invalidateOutline(); // vuelve a aplicar las esquinas redondeadas
                            })
                            .start();
                })
                .start();
    }
}