# FlorApp Móvil - Concientización sobre Flora Autóctona de Córdoba

> Aplicación **Android nativa** del ecosistema **FlorApp** para la consulta pública, la gestión docente y la concientización sobre la flora nativa de la provincia de Córdoba.

---

## Visión general del proyecto

**FlorApp Móvil** es un proyecto integrador desarrollado para el **Instituto Superior Politécnico Córdoba (ISPC)**, en la *Tecnicatura Superior en Desarrollo Web y Aplicaciones Digitales* (módulo Programador de Aplicaciones para Móviles).

La aplicación ofrece una experiencia ágil e interactiva en dispositivos Android, con tres modos de uso:

* **Modo invitado:** niños y estudiantes exploran el catálogo y las fichas informativas sin registrarse.
* **Modo docente:** inicio de sesión con token JWT para crear, modificar y eliminar las fichas propias.
* **Modo administrador:** gestión de todas las fichas del sistema y de los usuarios y sus roles.

---

## Arquitectura y tecnologías

El proyecto sigue un esquema cliente-servidor desacoplado:

| Capa | Tecnología |
| :--- | :--- |
| Cliente móvil | Android nativo en **Java 17**, desarrollado en Android Studio |
| Comunicación | API REST con JSON sobre **HTTPS** (Retrofit / OkHttp y HttpURLConnection) |
| Imágenes | Glide (carga y caché), Photo Picker de Android (selección desde la galería) |
| Sesión | `EncryptedSharedPreferences` (token cifrado con el Android Keystore) |
| Servidor | API REST en **Django REST Framework** con autenticación **JWT** ([repositorio del backend](https://github.com/1A-Dev-REGULAR/FlorAppBackEndRegular)) |
| Base de datos | MySQL en desarrollo local, SQLite en el servidor publicado |
| Servidor publicado | [https://ericheredia.pythonanywhere.com](https://ericheredia.pythonanywhere.com/api/flora/categorias/) (PythonAnywhere) |

---

## Pantallas y funcionalidades

1. **Bienvenida / ingreso:** verifica si hay una sesión guardada y ofrece iniciar sesión, registrarse o entrar como invitado.
2. **Galería:** catálogo de fichas con filtro por categoría.
   * Cada tarjeta muestra un **carrusel con todas las fotos** de la ficha (circular, con puntitos que marcan la foto actual).
   * Al tocar la tarjeta, **gira** y muestra la descripción; con otro toque vuelve a las fotos. Si el celular tiene las animaciones desactivadas, el cambio se hace sin girar.
3. **Perfil:** consulta y modificación de los datos personales, y cierre de sesión.
4. **Contacto:** formulario de consultas para usuarios registrados e invitados, con validaciones.
5. **Autenticación:** inicio de sesión y registro docente con validaciones en el cliente (`setError`).
6. **Gestión del docente:** lista de las fichas propias; alta, edición y baja.
7. **Gestión del administrador:** todas las fichas del sistema y ABM de usuarios con rol.
8. **Formulario de fichas:** las imágenes se agregan con el botón **+**, que abre la galería del dispositivo. La foto se comprime (máximo 1280 px y menos de 500 KB) y se sube recién al guardar la ficha.
9. **Barra de navegación según el rol:**
   * *Invitado:* Fichas, Contacto e Ingreso.
   * *Docente / administrador:* Fichas, Contacto, Mi Perfil y Gestión.

---

## Seguridad

* **Token cifrado:** el token JWT se guarda con `EncryptedSharedPreferences`, no en texto plano.
* **Sesión vencida:** si el servidor responde 401, la app cierra la sesión y vuelve al inicio con el mensaje "Tu sesión venció, volvé a iniciar sesión".
* **HTTPS obligatorio en release:** la versión de desarrollo permite HTTP solo para probar con un backend local; la versión release exige HTTPS.
* **Sin datos sensibles en el Logcat:** el registro de red muestra solo los encabezados y oculta el header `Authorization`.
* **Límite de intentos de login:** si el servidor responde 429 (más de 5 intentos por minuto), la app muestra un aviso.
* **Fotos sin permisos de almacenamiento:** el Photo Picker entrega solo la foto que elige el usuario.

---

## Estrategia de ramas (GitFlow)

* `main`: versiones estables y entregables.
* `develop`: integración de las funcionalidades terminadas y revisadas.
* `feature/<nombre>`: ramas de trabajo individual. Cada cambio llega a `develop` mediante un **Pull Request** revisado por otro integrante.

---

## Equipo de desarrollo (1A> DEVELOPERS)

| Integrante | Rol en el proyecto |
| :--- | :--- |
| **Carlos Eduardo Balbastro** | Product Owner / Dev / Tester / Analista de Ciberseguridad |
| **Ruben Dario Bosque** | Dev / Tester / Analista de Ciberseguridad |
| **Kiara Fernandez** | Dev / Tester / Analista de Ciberseguridad |
| **Eric Victor Hugo Heredia** | Dev / Tester / Analista de Ciberseguridad |

Participaron en los Sprints 1 y 2: **Ignacio Martín Bentivoglio** y **María Florencia Lorenzati** (Scrum Masters / Dev / Tester / Analistas de Ciberseguridad).

---

## Descargar e instalar la app

La última versión está en la sección **[Releases](https://github.com/1A-Dev-REGULAR/FlorAppMovilRegular/releases)** del repositorio.

1. Descargar el archivo `.apk` de la última versión desde el celular.
2. Abrirlo y aceptar la instalación. Si Android lo pide, permitir la instalación desde esa fuente (*Instalar apps desconocidas*).
3. La app se conecta sola al servidor publicado por HTTPS; no hace falta configurar nada.

---

## Requisitos para compilar

* **Android Studio:** Iguana o superior.
* **JDK:** Java 17.
* **Dispositivo:** Android 7.0 (API 24) o superior.

---

## Instalación y configuración

### 1. Clonar el repositorio

```bash
git clone https://github.com/1A-Dev-REGULAR/FlorAppMovilRegular.git
```

Abrir la carpeta `FlorAppMovilRegular` en Android Studio y esperar a que termine la sincronización de Gradle.

### 2. Elegir a qué servidor se conecta la app

La dirección del servidor se configura en un único lugar: el archivo `local.properties` (en Android Studio: *Gradle Scripts → local.properties*). Ese archivo es propio de cada computadora y no se sube al repositorio.

**Opción A: servidor publicado (recomendada).** Agregar al final de `local.properties`:

```
florapp.baseUrl=https://ericheredia.pythonanywhere.com/
```

**Opción B: backend local.** Levantar el backend en la PC siguiendo el [README del backend](https://github.com/1A-Dev-REGULAR/FlorAppBackEndRegular) con `python manage.py runserver 0.0.0.0:8000`, y agregar la IP de la PC:

```
florapp.ip=TU_IP
```

Para obtener la IP, ejecutar `ipconfig` en Windows y copiar la **Dirección IPv4** del adaptador **Wi-Fi** (por ejemplo `192.168.0.74`). No usar IPs de adaptadores virtuales como VirtualBox (`192.168.56.x`). Si no se configura nada, la app usa `10.0.2.2`, que apunta a la PC desde el emulador.

Después de cambiar `local.properties`: **Sync Project** y **Run**.

### Cómo funciona

* `app/build.gradle` lee `florapp.baseUrl` (o arma `http://florapp.ip:8000/`) y genera `BuildConfig.BASE_URL`. Ninguna clase tiene direcciones escritas en el código.
* La versión **release** siempre usa el servidor publicado por HTTPS, sin importar lo que diga `local.properties`.
* `app/src/debug/res/xml/network_security_config.xml` permite HTTP **solo en la versión de desarrollo**.

### Usuarios de prueba

* **Backend local:** al cargar los fixtures del backend se crean un administrador y un docente de ejemplo. Sus datos están en el README del backend y **solo sirven para la base local**.
* **Servidor publicado:** las credenciales no se publican en el repositorio. Se entregan al docente por un medio privado.

---

## Pruebas

* **Tests unitarios y de UI (Espresso):** ver [Testing.md](Testing.md).
* **Tests de Appium:** carpeta `appium-tests/`. Requieren la app instalada (identificador `com.ispc.florappmovil.regular`) y Appium Server en `http://127.0.0.1:4723/wd/hub`.

---

## Solución de problemas

| Síntoma | Causa probable |
| :--- | :--- |
| "No se pudo conectar con el servidor" | Con el backend local: el servidor no se inició con `0.0.0.0:8000`, la IP es incorrecta o el celular está en otra red Wi-Fi. |
| Desde el celular no carga `http://TU_IP:8000/api/flora/categorias/` | El firewall de Windows o el antivirus bloquea el puerto 8000. Permitir el puerto o marcar la red como privada. |
| Funcionaba y dejó de funcionar (backend local) | El router cambió la IP de la PC. Revisar `ipconfig` y actualizar `local.properties` y el `ALLOWED_HOSTS` del `.env`. |
| "Tu sesión venció, volvé a iniciar sesión" | El token expiró o el servidor cambió su clave de firma. Volver a iniciar sesión. |
| Aviso de demasiados intentos al iniciar sesión | Se superaron los 5 intentos por minuto. Esperar un minuto y volver a intentar. |
| Quedan dos íconos de FlorApp en el celular | Una versión anterior usaba otro identificador. Desinstalar la versión vieja. |

---

> Proyecto académico — Instituto Superior Politécnico Córdoba (ISPC) — Cohorte 2026
