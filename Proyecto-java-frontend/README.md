Sí, **todo** el contenido del `README.md` (incluyendo la sección de **Estructura de archivos principal** al final), porque las últimas dos líneas de ese archivo no se modificaron ni eliminaron.

Si quieres conservar las dos últimas líneas (`.gitignore` y `README.md`) con el mismo formato sin tildes ni puntos, copia exactamente este bloque completo desde la línea 1 hasta el final para reemplazar todo el `README.md` del frontend:

```markdown
# Sistema web de reservas de citas multi-negocio (Frontend)

## Que es este proyecto
Este proyecto es el frontend de un sistema web de reservas de citas para multiples negocios Permite que los usuarios se registren como **Cliente** o **Dueno de negocio**, inicien sesion y realicen acciones segun su rol

- **Cliente:** puede ver todos los negocios, consultar los servicios disponibles, crear reservas y cancelar sus citas activas
- **Dueno de negocio:** puede registrar sus establecimientos, agregar servicios y confirmar o cancelar las reservas recibidas

El frontend esta construido con **HTML, CSS y JavaScript puro**, sin frameworks ni librerias externas, y se comunica con el backend en Java mediante peticiones HTTP (fetch)

## Como ejecutarlo
1 Asegurate de que el backend este desplegado y ejecutandose en Tomcat
2 Abre la carpeta del proyecto en **Visual Studio Code**
3 Opcion recomendada: usa la extension **Live Server** haciendo clic derecho sobre `login.html` y seleccionando **Open with Live Server**
4 Opcion alternativa: desde la carpeta del proyecto ejecuta en una terminal:
   ```bash
   python -m http.server

```

Luego abre en el navegador: `http://localhost:8000/login.html`

> Nota: abrir los archivos HTML con doble clic directamente desde el explorador puede generar bloqueos CORS en el navegador Usa siempre Live Server o un servidor HTTP local

## Donde cambiar la URL del backend

La URL base del servidor se define una sola vez en el archivo `js/config.js`:

```javascript
var URL_BASE_API = "http://localhost:8080/reservas/api";

```

Si el backend corre en otro puerto o contexto, modifica unicamente esa linea

## Lista de paginas

* `login.html`: inicio de sesion con correo y contrasena Redirige a `index.html` cuando las credenciales son validas
* `registro.html`: registro de cuentas nuevas con rol Cliente o Dueno de negocio
* `index.html`: menu principal con saludo personalizado, rol del usuario y accesos segun el perfil
* `negocios.html`: catalogo general para clientes o formulario de creacion y listado propio para duenos de negocio
* `servicios.html`: listado de servicios de un negocio (`negocioId` en la URL) para agendar citas o agregar nuevas prestaciones
* `reservas.html`: panel para consultar y confirmar o cancelar citas programadas

## Estructura de archivos principal

* `css/estilos.css`: estilos generales, tarjetas, alertas y diseno adaptable
* `js/config.js`: configuracion centralizada de la URL base del backend
* `js/api.js`: nucleo compartido para peticiones fetch, sesion en localStorage, barra superior y utilidades DOM
* `js/login.js`, `js/registro.js`, `js/index.js`, `js/negocios.js`, `js/servicios.js`, `js/reservas.js`: logica especifica de cada vista
* `.gitignore`: archivos y carpetas ignorados por Git
* `README.md`: documentacion general del frontend

```

Solo asegúrate de que en tu carpeta `Proyecto-java-frontend` sigan existiendo exactamente esos archivos (`css/estilos.css`, los 8 archivos dentro de `js/` y los 6 archivos `.html`) y no hayas borrado ni renombrado ninguno[cite: 5, 19].

```