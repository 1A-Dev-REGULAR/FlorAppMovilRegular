package com.ispc.florappmovil.flujos;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.accessibility.AccessibilityChecks;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.ispc.florappmovil.IngresoActivity;
import com.ispc.florappmovil.SessionManager;
import com.ispc.florappmovil.screens.IngresoScreen;

import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * AUT-ESP-01: flujo crítico de login con Espresso + Screen Object.
 * Ingreso -> Login -> credenciales -> Galería ("Mi Perfil") -> Atrás -> modal -> Aceptar -> Ingreso.
 * Además revisa la accesibilidad en cada acción (contraste, tamaño de botones, etiquetas).
 *
 * Antes de ejecutar:
 *  - Dispositivo conectado o emulador listo
 *  - Backend activo y accesible desde BASE_URL
 *  - Usuario de prueba registrado: admin@florapp / 12345678admin
 */
@RunWith(AndroidJUnit4.class)
public class LoginFlujoCriticoTest {

    private static final String EMAIL = "admin@florapp";
    private static final String PASSWORD = "12345678admin";

    private ActivityScenario<IngresoActivity> escenario;

    @BeforeClass
    public static void activarChequeosDeAccesibilidad() {
        AccessibilityChecks.enable().setRunChecksFromRootView(true);
    }

    @Before
    public void abrirApp() {
        new SessionManager(ApplicationProvider.getApplicationContext()).cerrarSesion();
        escenario = ActivityScenario.launch(IngresoActivity.class);
    }

    @After
    public void cerrarApp() {
        if (escenario != null) {
            escenario.close();
        }
    }

    @Test
    public void loginExitoso_yCierreDeSesionDesdeGaleria() {
        new IngresoScreen()
                .verificarVisible()
                .tocarIniciarSesion()
                .iniciarSesion(EMAIL, PASSWORD)
                .verificarSesionActiva()
                .presionarAtras()
                .aceptarCerrarSesion()
                .verificarVisible();
    }
}