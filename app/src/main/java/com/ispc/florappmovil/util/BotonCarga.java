package com.ispc.florappmovil.util;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.Button;

import com.ispc.florappmovil.R;
public final class BotonCarga {

    private static final int NIVEL_MAXIMO = 10000;
    private static final int NIVEL_ESPERA = 9000;
    private static final long DURACION_ESPERA_MS = 4000;
    private static final long DURACION_FINAL_MS = 200;

    private BotonCarga() {
    }

    /** Lo que se guarda en el botón para poder dejarlo como estaba. */
    private static class Estado {
        final Drawable fondoOriginal;
        final CharSequence textoOriginal;
        final Drawable relleno;
        final ValueAnimator animacion;

        Estado(Drawable fondoOriginal, CharSequence textoOriginal, Drawable relleno, ValueAnimator animacion) {
            this.fondoOriginal = fondoOriginal;
            this.textoOriginal = textoOriginal;
            this.relleno = relleno;
            this.animacion = animacion;
        }
    }

    /** Pone el botón en modo "cargando". Si ya estaba cargando, no hace nada. */
    public static void iniciar(Button boton, String textoCargando) {
        if (boton.getTag(R.id.tag_boton_carga) != null) {
            return;
        }

        Drawable fondoOriginal = boton.getBackground();
        CharSequence textoOriginal = boton.getText();

        boton.setEnabled(false);
        boton.setText(textoCargando);
        boton.setBackgroundResource(R.drawable.boton_progreso);
        boton.announceForAccessibility(textoCargando);

        LayerDrawable capas = (LayerDrawable) boton.getBackground();
        Drawable relleno = capas.findDrawableByLayerId(R.id.capa_relleno);

        ValueAnimator animacion = ValueAnimator.ofInt(0, NIVEL_ESPERA);
        animacion.setDuration(DURACION_ESPERA_MS);
        animacion.setInterpolator(new DecelerateInterpolator(2f));
        animacion.addUpdateListener(a -> relleno.setLevel((int) a.getAnimatedValue()));

        if (animacionesActivadas()) {
            animacion.start();
        } else {
            relleno.setLevel(NIVEL_MAXIMO);
        }

        boton.setTag(R.id.tag_boton_carga, new Estado(fondoOriginal, textoOriginal, relleno, animacion));
    }

    /** Completa el barrido y devuelve el botón a su estado normal. Se llama siempre, haya salido bien o mal. */
    public static void detener(Button boton) {
        Object tag = boton.getTag(R.id.tag_boton_carga);
        if (!(tag instanceof Estado)) {
            return;
        }
        Estado estado = (Estado) tag;
        boton.setTag(R.id.tag_boton_carga, null);

        estado.animacion.cancel();

        if (!animacionesActivadas()) {
            restaurar(boton, estado);
            return;
        }

        ValueAnimator cierre = ValueAnimator.ofInt(estado.relleno.getLevel(), NIVEL_MAXIMO);
        cierre.setDuration(DURACION_FINAL_MS);
        cierre.setInterpolator(new LinearInterpolator());
        cierre.addUpdateListener(a -> estado.relleno.setLevel((int) a.getAnimatedValue()));
        cierre.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                restaurar(boton, estado);
            }
        });
        cierre.start();
    }

    private static void restaurar(Button boton, Estado estado) {
        boton.setBackground(estado.fondoOriginal);
        boton.setText(estado.textoOriginal);
        boton.setEnabled(true);
    }

    private static boolean animacionesActivadas() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return ValueAnimator.areAnimatorsEnabled();
        }
        return true;
    }
}