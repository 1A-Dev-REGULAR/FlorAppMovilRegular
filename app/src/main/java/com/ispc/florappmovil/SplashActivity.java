package com.ispc.florappmovil;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final long MIN_SPLASH_TIME_MS = 5000;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        animateWelcome();

        new Handler(Looper.getMainLooper()).postDelayed(this::goToNextScreen, MIN_SPLASH_TIME_MS);
    }

    private void animateWelcome() {
        View logo = findViewById(R.id.florapp_logo);
        View tagline = findViewById(R.id.txtTagline);
        View progress = findViewById(R.id.progressSplash);

        // 1) El imagotipo aparece y crece hasta su tamaño real
        ObjectAnimator logoFade = ObjectAnimator.ofFloat(logo, View.ALPHA, 0f, 1f);
        ObjectAnimator logoScaleX = ObjectAnimator.ofFloat(logo, View.SCALE_X, 0.6f, 1f);
        ObjectAnimator logoScaleY = ObjectAnimator.ofFloat(logo, View.SCALE_Y, 0.6f, 1f);

        AnimatorSet logoSet = new AnimatorSet();
        logoSet.playTogether(logoFade, logoScaleX, logoScaleY);
        logoSet.setDuration(1200);
        logoSet.setInterpolator(new DecelerateInterpolator());

        // 2) Después aparecen juntos el subtítulo y el indicador de carga
        ObjectAnimator taglineFade = ObjectAnimator.ofFloat(tagline, View.ALPHA, 0f, 1f);
        ObjectAnimator progressFade = ObjectAnimator.ofFloat(progress, View.ALPHA, 0f, 1f);

        AnimatorSet textSet = new AnimatorSet();
        textSet.playTogether(taglineFade, progressFade);
        textSet.setDuration(800);

        AnimatorSet fullSequence = new AnimatorSet();
        fullSequence.playSequentially(logoSet, textSet);
        fullSequence.start();
    }

    private void goToNextScreen() {
        Intent intent = new Intent(SplashActivity.this, IngresoActivity.class);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}