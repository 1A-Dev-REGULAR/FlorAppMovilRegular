#  FlorApp Móvil - Concientización sobre Flora Autóctona de Córdoba

> **Extensión Android Nativa** del ecosistema **FlorApp** para la consulta pública, gestión de docentes y concientización sobre la flora nativa de la provincia de Córdoba.

---

##  Visión General del Proyecto

**FlorApp Móvil** forma parte de un proyecto integrador desarrollado para el **Instituto Superior Politécnico Córdoba (ISPC)** en la *Tecnicatura Superior en Desarrollo Web y Aplicaciones Digitales*. 

Mientras la Plataforma Web administra integralmente los contenidos y el catálogo (ABM de especies), la **Aplicación Móvil** se enfoca en brindar una **experiencia ágil e interactiva en dispositivos Android**, con soporte para:
* **Modo Invitado:** Acceso directo para niños y estudiantes para explorar el catálogo y fichas informativas sin requerir registro.
* **Modo Docente:** Inicio de sesión seguro mediante tokens JWT para la gestión exclusiva, creación, modificación y eliminación de fichas propias.
* **Modo Administrador:** Control absoluto del sistema mediante paneles de gestión global de fichas de todo el sistema y gestión completa de usuarios y roles.

---

##  Arquitectura y Tecnologías

El proyecto sigue un esquema desacoplado Cliente-Servidor:

* **Cliente Móvil (Frontend):** Android Nativo desarrollado en **Java 17 (JDK 17)** sobre **Android Studio**.
* **Servidor (Backend):** API REST desarrollada en **Django REST Framework** con base de datos **MySQL** y autenticación **JWT** (JSON Web Tokens).
* **Protocolo de Comunicación:** HTTP/HTTPS mediante consumo de endpoints JSON.
* **Diseño UI/UX:** XML con paleta cromática personalizada (fonts, botones y estilos globales).

---

##  Flujo de Navegación y Pantallas Principales

1. **Bienvenida / Ingreso:** Verificación automática de sesión guardada localmente u opciones de acceso libre.
2. **Galería:** Catálogo interactivo con filtros dinámicos mediante un `Spinner` de categorías. Cada ficha muestra imagen, categoría, nombre común y científico; al hacer toque sobre la ficha, la interfaz oculta la imagen temporalmente para desplegar la **descripción detallada**.
3. **Perfil:** Consulta y modificación de datos personales (`nombre`, `apellido`, `email`) y cierre de sesión seguro.
4. **Contacto:** Formulario directo de consultas generales accesible tanto para usuarios registrados como para invitados.
5. **Autenticación:** Formularios de ingreso y registro docente con validaciones en el cliente.
6. **Panel de Gestión de Docentes:** Visualización exclusiva de las especies creadas por el docente logueado, permitiendo añadir nuevas fichas o actualizar/eliminar las fichas propias. 
7. **Panel de Gestión de Administradores:** Gestión global de todas las fichas del sistema e interfaz dedicada a la administración de usuarios (creación de cuentas especificando rol, actualización de datos o bajas).
8. **Barra de Navegación:** Con rol diferido:
    - *Invitado:* Fichas, Contacto e Ingreso.
    - *Docente / Administrador:* Fichas, Contacto, Mi Perfil y Gestión.

---

##  Estrategia de Ramas y Control de Versiones (GitFlow)

El desarrollo del repositorio se organiza estrictamente mediante **GitFlow**:

* `main`: Contiene únicamente versiones estables y entregables del software.
* `develop`: Integración de las funcionalidades terminadas y validadas.
* `Feature/Nombre-InicialApellido`: Ramas de trabajo individual donde cada integrante desarrolla sus funcionalidades antes de enviar un **Pull Request** hacia `develop`.

---

##  Equipo de Desarrollo (1A> DEVELOPERS)

| Integrante | Rol en el Proyecto |
| :--- | :--- |
| **Carlos Eduardo Balbastro** | Product Owner / Dev / Tester / Analista de Ciberseguridad |
| **Ignacio Martín Bentivoglio** | Scrum Master / Dev / Tester / Analista de Ciberseguridad |
| **Ruben Dario Bosque** | Dev / Tester / Analista de Ciberseguridad |
| **Kiara Fernandez** | Dev / Tester / Analista de Ciberseguridad |
| **Eric Victor Hugo Heredia** | Dev / Tester / Analista de Ciberseguridad |
| **María Florencia Lorenzati** | Scrum Master / Dev / Tester / Analista de Ciberseguridad |

---

##  Requisitos para la Compilación

* **Android Studio:** Jellyfish / Koala o superior.
* **JDK:** Java 17.
* **Sistema Operativo Objetivo:** Android 8.0 (API Level 26 - Oreo) o superior.
* **RAM Mínima:** 2 GB.

---

##  Configuración de la Conexión con el Backend

La app consume la API REST de Django del repositorio [moduloweb](https://github.com/1Adevelopers/moduloweb).
La IP del servidor **se configura en un único lugar**: el archivo `Gradle Scripts/local.properties`, que es propio de cada computadora.

## Instalación y configuración

### 1. Clonar el repositorio

```bash

git clone https://github.com/1Adevelopers/moduloweb.git

cd moduloweb

```

---

### 2. Backend (Django)

```bash

# Acceder al directorio del backend
cd backend

# Crear entorno virtual
python -m venv env

# Activar entorno virtual
# En Windows:
env\Scripts\activate
# En Linux/macOS:
source env/bin/activate

# Instalar dependencias
pip install -r requirements.txt

#Importante:
Crear el archivo .env en la carpeta backend (Click derecho en carpeta backend nuevo archivo `.env`, enter)
Abrir el archivo .env_ejemplo copiar y pegarlo dentro del archivo `.env`, cambiando los parametros de ejemplo por los reales

# Aplicar migraciones
python manage.py migrate

# Ejecutar el servidor
python manage.py runserver 0.0.0.0:8000

```

> **Importante:** Antes de correr el backend de FlorApp, es necesario cargar estos fixtures:

    cd 1ADevelopers/backend

    - En la consola escribir:
        python manage.py loaddata categorias.json
        python manage.py loaddata usuarios.json
        python manage.py loaddata especies.json

**De esta manera ya contaremos con 2 usuarios creados con 5 fichas cargadas:**
- email: admin@gmail.com
- contraseña: 123456

- email: profe@gmail.com
- contraseña: 123456

> **** En caso de querer cargar mas fichas, dejamos la biblioteca de especies [Biblioteca Digital](https://docs.google.com/document/d/1L7RHo08NYPlwv7Eu4EYWFAa6pMuoNQeuAel_XPOghBY/edit?tab=t.9k9bncmu1pot#heading=h.be42dv9srvcy)
---

### 3. Obtener la IP de tu PC

En una terminal de Windows ejecutar `ipconfig` y copiar la **Dirección IPv4** del adaptador **Wi-Fi** (por ejemplo `192.168.0.74`).

> ⚠️ No usar IPs de adaptadores virtuales como VirtualBox (`192.168.56.x`): el celular no puede alcanzarlas.

### 4. Configurar la IP en la app

> Abrir `local.properties` (en Android Studio: *Gradle Scripts → local.properties*) y agregar al final:
>
>    florapp.ip=TU_IP

Luego hacer **Sync Project** y **Run**. Si la línea no existe, la app usa `10.0.2.2`, que sirve para el emulador.

### ¿Cómo funciona?

* `app/build.gradle` lee `florapp.ip` y genera `BuildConfig.BASE_URL` (`http://TU_IP:8000/`).
* `RetrofitClient`, `ContactoActivity` y `RegisterActivity` toman la URL desde ahí, sin IPs escritas en el código.
* `app/src/debug/res/xml/network_security_config.xml` permite HTTP **solo en la versión de desarrollo** (botón Run). La versión *release* usa el archivo de `src/main`, que exige HTTPS.


### Solución de problemas

| Síntoma | Causa probable |
| :--- | :--- |
| "Error de red" / "No se pudo conectar con el servidor" | El servidor no se inició con `0.0.0.0:8000`, la IP es incorrecta o el celular está en otra red Wi-Fi. |
| Desde el celular no carga `http://TU_IP:8000/api/flora/categorias/` | El **firewall de Windows o el antivirus** (por ejemplo, Avast) bloquea el puerto 8000. Permitir el puerto o marcar la red como privada. |
| Funcionaba y dejó de funcionar | El router cambió la IP de la PC. Volver a revisar `ipconfig` y actualizar `local.properties` y el `.env`. |
| Error 400 "DisallowedHost" en la consola de Django | Falta la IP en `ALLOWED_HOSTS` del `.env`. |

# Deploy del Backend de FlorApp en PythonAnywhere

Guía completa paso a paso para publicar, configurar, actualizar y mantener el backend de FlorApp (API Django REST) en PythonAnywhere, basada en el deploy realizado el 05/12/2026 por el equipo 1A-Developers - TSDWAD - ISPC.

Importante: Donde en los ejemplos o rutas figura ericheredia o [ericheredia.pythonanywhere.com](https://ericheredia.pythonanywhere.com), quien ejecute el despliegue en su propia cuenta debe reemplazarlo por su propio nombre de usuario de PythonAnywhere. Este documento no incluye contraseñas ni claves secretas.

## Tabla de contenidos

1. Datos generales
2. Requisitos y decisiones técnicas
3. Parte 1: Cambios en el repositorio del backend
4. Parte 2: Preparar el servidor
5. Parte 3: Configurar la Web app
6. Parte 4: Conectar la app Android
7. Actualizar el deploy
8. Problemas encontrados y soluciones
9. Seguridad y mantenimiento

## Datos generales

URL pública: [https://ericheredia.pythonanywhere.com/](https://ericheredia.pythonanywhere.com/)
Prueba rápida: [https://ericheredia.pythonanywhere.com/api/flora/categorias/](https://ericheredia.pythonanywhere.com/api/flora/categorias/) → 200 OK
Admin de Django: [https://ericheredia.pythonanywhere.com/admin/](https://ericheredia.pythonanywhere.com/admin/)
Proveedor: PythonAnywhere, plan gratuito (Beginner)
Cuenta: ericheredia (Eric Heredia)
Repositorio: [https://github.com/1A-Dev-REGULAR/FlorAppBackEndRegular](https://github.com/1A-Dev-REGULAR/FlorAppBackEndRegular)
Rama desplegada originalmente: feature/deploy (pasa a develop al mergear su PR y a main en G5)
Carpeta del proyecto en el servidor: /home/ericheredia/FlorAppBackEndRegular/1ADevelopers/backend
Entorno virtual: /home/ericheredia/.virtualenvs/florapp-venv (Python 3.11)
Base de datos: SQLite: db.sqlite3 en la carpeta del backend
Archivos estáticos: /home/ericheredia/FlorAppBackEndRegular/1ADevelopers/backend/staticfiles
Framework: Django 4.2.30 + Django REST Framework 3.17.1 + SimpleJWT 5.5.1

## Requisitos y decisiones técnicas

### Requisitos previos

- Una cuenta en [https://www.pythonanywhere.com](https://www.pythonanywhere.com) (plan gratuito).
- Acceso al repositorio del backend en GitHub (el repositorio es público: clonar no pide usuario).
- El repositorio local del backend y de la app, con permiso para crear ramas y Pull Requests (PR).
- Postman para probar la API.

### Decisiones técnicas

SQLite en el servidor, MySQL en local: Las cuentas gratuitas creadas después del 15/01/2026 no incluyen MySQL. La variable DB_ENGINE del .env elige el motor; sin ella se usa MySQL, así que las PC del equipo no cambian.
Web app con Manual configuration: La opción "Django" del asistente crea un proyecto nuevo y vacío. Con Manual se usa el proyecto clonado.
Python 3.11: Compatible con Django 4.2; tiene que coincidir entre el entorno virtual y la Web app.
.env propio del servidor con una SECRET_KEY nueva: Si se usara la misma clave que en local, quien la conozca podría firmar tokens JWT válidos para el servidor.
Rama y PR separados para el deploy (feature/deploy): Los cambios de configuración no se mezclan con otros PR abiertos y cada PR se revisa por su tema.

### Límites del plan gratuito

- Una sola Web app en [usuario.pythonanywhere.com](https://usuario.pythonanywhere.com).
- 2 consolas.
- 512 MB de disco.
- 100 segundos de CPU por día.
- Acceso a internet saliente solo a sitios permitidos (GitHub y PyPI lo están).

## Parte 1: Cambios en el repositorio del backend

Se hacen una sola vez y ya están en la rama feature/deploy (PR a develop). Quien repita el deploy no los vuelve a hacer: solo verifica que estén.

### Paso 1.1 – Crear la rama desde develop

En la terminal Bash local, dentro de la carpeta del repositorio:
git fetch origin
git checkout -b feature/deploy origin/develop
El origin/develop final es obligatorio: sin él, la rama sale de la rama actual y arrastra sus commits.

### Paso 1.2 – Motor de base de datos por .env

En 1ADevelopers/backend/floraCbapp/settings.py, reemplazar el bloque DATABASES por:

## Motor de base de datos según el entorno (.env):

## DB_ENGINE=mysql  -> desarrollo local con MySQL (valor por defecto)

## DB_ENGINE=sqlite -> servidor de PythonAnywhere (cuenta gratuita sin MySQL)

DB_ENGINE = os.getenv('DB_ENGINE', 'mysql')
if DB_ENGINE == 'sqlite':
DATABASES = {
'default': {
'ENGINE': 'django.db.backends.sqlite3',
'NAME': BASE_DIR / 'db.sqlite3',
}
}
else:
DATABASES = {
'default': {
'ENGINE': 'django.db.backends.mysql',
'NAME': os.getenv('DB_NAME', 'tu_base_de_datos'),
'USER': os.getenv('DB_USER', 'root'),
'PASSWORD': os.getenv('DB_PASSWORD', ''),
'HOST': os.getenv('DB_HOST', '[localhost](https://localhost)'),
'PORT': os.getenv('DB_PORT', '3306'),
'OPTIONS': {
'init_command': "SET sql_mode='STRICT_TRANS_TABLES'",
},
}
}

### Paso 1.3 – Carpeta de estáticos

En el mismo archivo (1ADevelopers/backend/floraCbapp/settings.py), debajo de STATIC_URL:
STATIC_ROOT = BASE_DIR / 'staticfiles'
Sin esto, collectstatic no tiene dónde copiar y el admin se ve sin estilos con DEBUG=False.

### Paso 1.4 – Ignorar lo que genera el servidor

Al final de 1ADevelopers/backend/.gitignore:

# Deploy (PythonAnywhere)

db.sqlite3
staticfiles/

### Paso 1.5 – Documentar la variable nueva

Al final de 1ADevelopers/backend/.env_modelo (sin valores secretos):

# Motor de base de datos: mysql (local) o sqlite (PythonAnywhere)

DB_ENGINE=mysql

### Paso 1.6 – Probar en local, commit, push y PR

Con runserver, [http://127.0.0.1:8000/api/flora/categorias/](http://127.0.0.1:8000/api/flora/categorias/) tiene que responder 200 leyendo de MySQL. Después:
git add 1ADevelopers/backend/.env_modelo 1ADevelopers/backend/.gitignore 1ADevelopers/backend/floraCbapp/settings.py
git commit -m "chore: configurar SQLite opcional y STATIC_ROOT para el deploy en PythonAnywhere"
git push -u origin feature/deploy
Crear el PR: base develop, compare feature/deploy, con un revisor del equipo.

## Parte 2: Preparar el servidor

Todo se escribe en una consola Bash de PythonAnywhere: Dashboard → Consoles → New console: Bash. Para pegar en esa consola se usa Ctrl + Shift + V o clic derecho → Pegar. Donde dice ericheredia, cada uno pone su propio usuario.

### Paso 2.1 – Clonar el repo

Con la palabra develop después de -b:
git clone -b develop [https://github.com/1A-Dev-REGULAR/FlorAppBackEndRegular.git](https://github.com/1A-Dev-REGULAR/FlorAppBackEndRegular.git)
Resultado esperado: Cloning into 'FlorAppBackEndRegular' y Updating files: 100%.

### Paso 2.2 – Crear el entorno virtual

Sin ruta completa del Python:
mkvirtualenv --python=python3.11 florapp-venv
pip --version
Resultado esperado: El prompt pasa a empezar con (florapp-venv) y pip --version responde pip 24.x (Python 3.11) sin errores.
En otra consola, el entorno se activa con:
workon florapp-venv

### Paso 2.3 – Instalar dependencias

cd ~/FlorAppBackEndRegular/1ADevelopers/backend
pip install -r requirements.txt
Resultado esperado: Successfully installed Django-4.2.30 ... djangorestframework_simplejwt-5.5.1 (Python 3.11).

### Paso 2.4 – Elegir la rama a publicar

Mientras el PR de feature/deploy no esté mergeado, el servidor usa esa rama:
cd ~/FlorAppBackEndRegular
git fetch origin
git checkout feature/deploy
Cuando el PR se mergee, se cambia con git checkout develop.

### Paso 2.5 – Crear el .env del servidor

El bloque genera una SECRET_KEY al azar y la escribe en el archivo sin mostrarla en pantalla. Se pega completo, de cat a EOF:
cd ~/FlorAppBackEndRegular/1ADevelopers/backend
cat > .env << EOF
DB_ENGINE=sqlite
SECRET_KEY='$(python -c "from django.core.management.utils import get_random_secret_key; print(get_random_secret_key())")'
DEBUG=False
ALLOWED_HOSTS=[ericheredia.pythonanywhere.com](https://ericheredia.pythonanywhere.com)
EOF
chmod 600 .env
cut -d= -f1 .env
El cut muestra solo los nombres: DB_ENGINE, SECRET_KEY, DEBUG, ALLOWED_HOSTS. El chmod 600 deja el archivo legible solo para el dueño de la cuenta.

### Paso 2.6 – Crear las tablas

python manage.py migrate
Resultado esperado: 26 migraciones con ok, incluida usuarios.0003_hashear_contrasenas. Se crea db.sqlite3.

### Paso 2.7 – Cargar los datos iniciales

En este orden, porque las especies dependen de usuarios y categorías:
python manage.py loaddata usuarios
python manage.py loaddata categorias
python manage.py loaddata especies
Resultado esperado: Cada uno termina con Installed N object(s) from 1 fixture(s). Los avisos models.W042 son advertencias, no errores.

### Paso 2.8 – Crear el administrador de la app

Es una sola línea: pide la contraseña dos veces sin mostrarla y la guarda hasheada. La contraseña se escribe a mano, nunca se pega:
python manage.py shell -c "from getpass import getpass; from django.contrib.auth.hashers import make_password; from usuarios.models import Usuario, Rol; p=getpass('Contraseña: '); p2=getpass('Repetila: '); assert p==p2, 'NO COINCIDEN'; assert len(p)>=12, 'MUY CORTA'; u=Usuario.objects.create(nombre='Nombre', apellido='Apellido', email='admin@florapp.com', contrasena=make_password(p), rol=Rol.objects.get(pk=1)); print('Creado:', u.id, u.email, u.rol.nombre_rol)"
Resultado esperado: Creado: N admin@florapp.com Administrador.
Si el usuario ya existe, se usa el comando de cambio de contraseña de la sección Seguridad y mantenimiento.

### Paso 2.9 – Superusuario del panel /admin/

Es otra tabla, distinta de los usuarios de la app:
python manage.py createsuperuser

### Paso 2.10 – Juntar los archivos estáticos

python manage.py collectstatic --noinput
Resultado esperado: 152 static files copied to '/home/ericheredia/FlorAppBackEndRegular/1ADevelopers/backend/staticfiles'.

## Parte 3: Configurar la Web app

Se hace en la pestaña Web de PythonAnywhere. Cada campo se confirma con el ✓.

### Paso 3.1 – Crear la Web app

Add a new web app → Next → Manual configuration (including virtualenvs) → Python 3.11 → Next. No elegir la opción "Django".

### Paso 3.2 – Completar la configuración

Code - Source code: /home/ericheredia/FlorAppBackEndRegular/1ADevelopers/backend
Code - Working directory: /home/ericheredia/FlorAppBackEndRegular/1ADevelopers/backend
Virtualenv - Path: /home/ericheredia/.virtualenvs/florapp-venv
Static files - URL: /static/
Static files - Directory: /home/ericheredia/FlorAppBackEndRegular/1ADevelopers/backend/staticfiles
Security - Force HTTPS: Enabled
Security - Password protection: Disabled (si se activa, la app no puede usar la API)

### Paso 3.3 – Archivo WSGI

En Code, abrir el link WSGI configuration file (/var/www/ericheredia_pythonanywhere_com_wsgi.py), borrar todo su contenido, pegar esto y tocar Save:
import os
import sys

# Carpeta donde está manage.py

path = '/home/ericheredia/FlorAppBackEndRegular/1ADevelopers/backend'
if path not in sys.path:
sys.path.insert(0, path)

# Configuración de Django del proyecto

os.environ['DJANGO_SETTINGS_MODULE'] = 'floraCbapp.settings'
from django.core.wsgi import get_wsgi_application
application = get_wsgi_application()
El .env no se carga acá: settings.py ya lo lee con load_dotenv(os.path.join(BASE_DIR, '.env')).

### Paso 3.4 – Recargar

Botón verde Reload [ericheredia.pythonanywhere.com](https://ericheredia.pythonanywhere.com), arriba de la pestaña Web. Cualquier cambio de configuración o de código se aplica recién después de recargar.

### Paso 3.5 – Probar

Navegador: [https://ericheredia.pythonanywhere.com/api/flora/categorias/](https://ericheredia.pythonanywhere.com/api/flora/categorias/) → 200 OK con las 5 categorías y candado de HTTPS
Postman: POST /api/token/ con email y password del admin → 200 OK con access, refresh y "rol": 1
Navegador: [https://ericheredia.pythonanywhere.com/admin/](https://ericheredia.pythonanywhere.com/admin/) → Pantalla de login del admin con estilos (Pendiente)
El login de la API exige el campo password en el JSON; con solo contrasena responde 400.

## Parte 4: Conectar la app Android

Los cambios están en la rama feature/deploy del repo de la app (PR a develop). Toda la app usa una sola dirección, BuildConfig.BASE_URL, que se arma en app/build.gradle.

### Paso 4.1 – URL configurable

En app/build.gradle, debajo de la línea de florappIp:
// URL completa del servidor (por ejemplo [https://ericheredia.pythonanywhere.com/](https://ericheredia.pythonanywhere.com/)).
// Si está en local.properties (florapp.baseUrl=...), tiene prioridad sobre florapp.ip.
def florappBaseUrl = localProps.getProperty('florapp.baseUrl', "http://\({florappIp}:8000/").trim()
Y en defaultConfig, la línea de BASE_URL queda así, sin http:// adelante:
buildConfigField "String", "BASE_URL", "\"\){florappBaseUrl}""

### Paso 4.2 – El APK de release siempre apunta al servidor

Dentro de buildTypes { release { } }:
// El APK de release siempre usa el servidor publicado (HTTPS)
buildConfigField "String", "BASE_URL", ""[https://ericheredia.pythonanywhere.com/](https://ericheredia.pythonanywhere.com/)""
La barra final / es obligatoria: Retrofit da error si la baseUrl no termina en /.

### Paso 4.3 – Elegir el servidor en cada PC

Con local.properties, en la raíz del proyecto (no se sube a GitHub):
florapp.ip=192.168.0.74
florapp.baseUrl=[https://ericheredia.pythonanywhere.com/](https://ericheredia.pythonanywhere.com/)
Con florapp.baseUrl, la app de debug usa el servidor publicado. Para volver a la PC local, se comenta esa línea con #. Después de cambiarla: Sync Now y Run.

### Paso 4.4 – Log de red sin datos sensibles

En api/RetrofitClient.java:
logging.setLevel(HttpLoggingInterceptor.Level.HEADERS);
Con BODY, el Logcat mostraba en texto las contraseñas del login y del registro. Con HEADERS se ven método, URL, código de respuesta y encabezados; el token sigue oculto por redactHeader("Authorization").

### Paso 4.5 – Probar con Django local apagado

Mejor con datos móviles en el celular:
Login → Entra; en el Logcat <-- 200 OK [https://ericheredia.pythonanywhere.com/api/token/](https://ericheredia.pythonanywhere.com/api/token/)
Registro de un usuario nuevo → <-- 201 Created .../api/usuarios/
Actualizar datos de un usuario → Se guarda correctamente

