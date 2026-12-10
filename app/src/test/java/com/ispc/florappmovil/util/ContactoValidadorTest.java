package com.ispc.florappmovil.util;

import org.junit.Test;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ContactoValidadorTest {

        // =========================================================================
        // Valores límite de nombre / apellido (2, 4, 29, 30, 31 caracteres y null)
        // =========================================================================

        @Test
        public void validarNombre_conNull_retornaFalse() {
            // Arrange
            String nombre = null;

            // Act
            boolean resultado = ContactoValidador.esNombreValido(nombre);

            // Assert
            assertFalse("Un valor null debe ser rechazado", resultado);
        }

        @Test
        public void validarNombre_con2Caracteres_retornaFalse() {
            // Arrange
            String nombre = "Ab"; // 2 caracteres

            // Act
            boolean resultado = ContactoValidador.esNombreValido(nombre);

            // Assert
            assertFalse("Un nombre de 2 caracteres debe ser rechazado", resultado);
        }

        @Test
        public void validarNombre_con4Caracteres_retornaTrue() {
            // Arrange
            String nombre = "Anaí"; // 4 caracteres

            // Act
            boolean resultado = ContactoValidador.esNombreValido(nombre);

            // Assert
            assertTrue("Un nombre de 4 caracteres debe ser aceptado", resultado);
        }

        @Test
        public void validarNombre_con29Caracteres_retornaTrue() {
            // Arrange
            String nombre = "María Guadalupe de los Ángele"; // 29 caracteres

            // Act
            boolean resultado = ContactoValidador.esNombreValido(nombre);

            // Assert
            assertTrue("Un nombre de 29 caracteres debe ser aceptado", resultado);
        }

        @Test
        public void validarNombre_con30Caracteres_retornaTrue() {
            // Arrange
            String nombre = "María Guadalupe de los Ángeles"; // 30 caracteres

            // Act
            boolean resultado = ContactoValidador.esNombreValido(nombre);

            // Assert
            assertTrue("Un nombre de 30 caracteres debe ser aceptado", resultado);
        }

        @Test
        public void validarNombre_con31Caracteres_retornaFalse() {
            // Arrange
            String nombre = "María Guadalupe de los ÁngelesA"; // 31 caracteres

            // Act
            boolean resultado = ContactoValidador.esNombreValido(nombre);

            // Assert
            assertFalse("Un nombre de 31 caracteres debe ser rechazado", resultado);
        }

        @Test
        public void validarNombre_conNumeros_retornaFalse() {
            // Arrange
            String nombre = "Kiara123";

            // Act
            boolean resultado = ContactoValidador.esNombreValido(nombre);

            // Assert
            assertFalse("Un nombre con números debe ser rechazado", resultado);
        }

        // =========================================================================
        // Pruebas de correo electrónico
        // =========================================================================

        @Test
        public void validarEmail_conFormatoValido_retornaTrue() {
            // Arrange
            String email = "kiara.fernandez@ispc.edu.ar";

            // Act
            boolean resultado = ContactoValidador.esEmailValido(email);

            // Assert
            assertTrue("Un correo electrónico válido debe ser aceptado", resultado);
        }

        @Test
        public void validarEmail_conNull_retornaFalse() {
            // Arrange
            String email = null;

            // Act
            boolean resultado = ContactoValidador.esEmailValido(email);

            // Assert
            assertFalse("Un correo null debe ser rechazado", resultado);
        }

        @Test
        public void validarEmail_sinArroba_retornaFalse() {
            // Arrange
            String email = "kiara.ispc.edu.ar";

            // Act
            boolean resultado = ContactoValidador.esEmailValido(email);

            // Assert
            assertFalse("Un correo sin '@' debe ser rechazado", resultado);
        }

        @Test
        public void validarEmail_sinDominioValido_retornaFalse() {
            // Arrange
            String email = "kiara@dominio";

            // Act
            boolean resultado = ContactoValidador.esEmailValido(email);

            // Assert
            assertFalse("Un correo sin dominio válido debe ser rechazado", resultado);
        }
    }