// Archivo central con funciones reutilizables para comunicacion con el backend, manejo de sesion, notificaciones y construccion de interfaz
// Evita duplicar logica de almacenamiento local, peticiones fetch y creacion de elementos HTML en cada pagina

// Clave utilizada para guardar y consultar los datos del usuario autenticado en localStorage
var CLAVE_USUARIO_EN_SESION = "usuario";

// Clave utilizada para recordar que alertas ya fueron mostradas en ventana emergente del navegador
var CLAVE_ALERTAS_MOSTRADAS = "alertas_reservas_vistas";

// Guarda los datos del usuario en el navegador despues de iniciar sesion correctamente
function guardarUsuarioEnSesion(usuario) {
  localStorage.setItem(CLAVE_USUARIO_EN_SESION, JSON.stringify(usuario));
}

// Recupera el objeto del usuario autenticado desde localStorage o retorna null si no existe sesion activa
function obtenerUsuarioActual() {
  var textoUsuarioGuardado = localStorage.getItem(CLAVE_USUARIO_EN_SESION);
  if (textoUsuarioGuardado === null) {
    return null;
  }
  return JSON.parse(textoUsuarioGuardado);
}

// Elimina los datos de sesion del navegador y redirige hacia la pantalla de inicio de sesion
function cerrarSesion() {
  localStorage.removeItem(CLAVE_USUARIO_EN_SESION);
  window.location.href = "login.html";
}

// Protege las paginas privadas verificando que exista un usuario autenticado o redirigiendo al login
function verificarSesion() {
  var usuarioActual = obtenerUsuarioActual();
  if (usuarioActual === null) {
    window.location.href = "login.html";
    return null;
  }
  return usuarioActual;
}

// Redirige automaticamente al menu principal si el usuario ya tiene una sesion activa en paginas publicas
function redirigirSiHaySesion() {
  if (obtenerUsuarioActual() !== null) {
    window.location.href = "index.html";
    return true;
  }
  return false;
}

// Construye la barra de navegacion superior, activa notificaciones para clientes y configura el cierre de sesion
function configurarBotonCerrarSesion() {
  var barraSuperior = document.getElementById("barra-superior");
  if (barraSuperior === null) {
    return;
  }

  barraSuperior.className = "barra-navegacion";
  barraSuperior.textContent = "";

  var contenedorEnlaces = crearElemento("div", null, "enlaces-navegacion");
  var enlaceInicio = crearElemento("a", "Inicio");
  enlaceInicio.href = "index.html";
  contenedorEnlaces.appendChild(enlaceInicio);

  var contenedorDerecho = crearElemento("div", null, "acciones-barra-superior");
  var usuarioActual = obtenerUsuarioActual();

  // Si el usuario tiene rol CLIENTE se incorpora el boton de notificaciones con panel desplegable
  if (usuarioActual !== null && usuarioActual.rol === "CLIENTE") {
    var botonNotificaciones = crearElemento("button", "Notificaciones (0)", "boton-notificaciones");
    botonNotificaciones.type = "button";

    var panelNotificaciones = crearElemento("div", null, "panel-notificaciones oculto");
    panelNotificaciones.appendChild(crearElemento("h4", "Recordatorios de citas"));

    var listaNotificaciones = crearElemento("div", "Sin recordatorios proximos");
    panelNotificaciones.appendChild(listaNotificaciones);

    botonNotificaciones.addEventListener("click", function () {
      if (panelNotificaciones.classList.contains("oculto")) {
        panelNotificaciones.classList.remove("oculto");
      } else {
        panelNotificaciones.classList.add("oculto");
      }
    });

    contenedorDerecho.appendChild(botonNotificaciones);
    contenedorDerecho.appendChild(panelNotificaciones);

    // Consulta inmediata y verificacion periodica cada 30 segundos para citas a 1 hora y 30 minutos
    actualizarNotificacionesCliente(usuarioActual.id, botonNotificaciones, listaNotificaciones);
    setInterval(function () {
      actualizarNotificacionesCliente(usuarioActual.id, botonNotificaciones, listaNotificaciones);
    }, 30000);
  }

  var botonCerrarSesion = crearElemento("button", "Cerrar sesion", "boton-peligro");
  botonCerrarSesion.id = "boton-cerrar-sesion";
  botonCerrarSesion.type = "button";
  botonCerrarSesion.addEventListener("click", function () {
    cerrarSesion();
  });

  contenedorDerecho.appendChild(botonCerrarSesion);
  barraSuperior.appendChild(contenedorEnlaces);
  barraSuperior.appendChild(contenedorDerecho);
}

// Convierte la fecha YYYY-MM-DD y hora HH:mm de una reserva a milisegundos locales para calcular el tiempo restante
function obtenerMarcaTiempoReserva(fechaTexto, horaTexto) {
  var partesFecha = String(fechaTexto).split("-");
  var partesHora = String(horaTexto).substring(0, 5).split(":");
  if (partesFecha.length < 3 || partesHora.length < 2) {
    return NaN;
  }
  var fechaCita = new Date(
    parseInt(partesFecha[0], 10),
    parseInt(partesFecha[1], 10) - 1,
    parseInt(partesFecha[2], 10),
    parseInt(partesHora[0], 10),
    parseInt(partesHora[1], 10),
    0
  );
  return fechaCita.getTime();
}

// Consulta las reservas del cliente y filtra aquellas activas que inicien dentro de los proximos 90 minutos
async function actualizarNotificacionesCliente(clienteId, botonNotificaciones, listaNotificaciones) {
  try {
    var reservas = await llamarApi("/reservas?clienteId=" + clienteId, "GET", null);
    if (reservas === null) {
      return;
    }

    var ahora = Date.now();
    var limiteNoventaMinutos = 90 * 60 * 1000;
    var alertasActivas = [];

    for (var i = 0; i < reservas.length; i++) {
      var reserva = reservas[i];
      if (reserva.estado === "CANCELADA") {
        continue;
      }

      var tiempoCita = obtenerMarcaTiempoReserva(reserva.fecha, reserva.horaInicio);
      var diferenciaMs = tiempoCita - ahora;

      // Detecta citas que aun no han empezado y faltan 90 minutos o menos (1 hora y 30 minutos)
      if (!isNaN(diferenciaMs) && diferenciaMs > 0 && diferenciaMs <= limiteNoventaMinutos) {
        var minutosRestantes = Math.ceil(diferenciaMs / 60000);
        alertasActivas.push({
          id: reserva.id,
          negocio: reserva.nombreNegocio,
          servicio: reserva.nombreServicio,
          hora: String(reserva.horaInicio).substring(0, 5),
          minutos: minutosRestantes
        });
      }
    }

    botonNotificaciones.textContent = "Notificaciones (" + alertasActivas.length + ")";
    listaNotificaciones.textContent = "";

    if (alertasActivas.length === 0) {
      listaNotificaciones.textContent = "No tienes citas en la proxima hora y 30 minutos";
      return;
    }

    var vistasGuardadas = JSON.parse(localStorage.getItem(CLAVE_ALERTAS_MOSTRADAS) || "{}");

    for (var j = 0; j < alertasActivas.length; j++) {
      var alerta = alertasActivas[j];
      var textoAlerta = "Faltan " + alerta.minutos + " min para " + alerta.servicio + " en " + alerta.negocio + " a las " + alerta.hora;

      var tarjetaAlerta = crearElemento("div", textoAlerta, "item-notificacion");
      listaNotificaciones.appendChild(tarjetaAlerta);

      // Si es la primera vez que se detecta esta alerta lanza tambien una notificacion del sistema si hay permiso
      if (!vistasGuardadas[alerta.id]) {
        vistasGuardadas[alerta.id] = true;
        mostrarNotificacionNavegador(textoAlerta);
      }
    }

    localStorage.setItem(CLAVE_ALERTAS_MOSTRADAS, JSON.stringify(vistasGuardadas));
  } catch (error) {
    // Si hay fallo temporal de red no interrumpe la navegacion del usuario
  }
}

// Solicita permiso al navegador y muestra una notificacion de escritorio cuando faltan 90 minutos o menos
function mostrarNotificacionNavegador(texto) {
  if (!("Notification" in window)) {
    return;
  }
  if (Notification.permission === "granted") {
    new Notification("Recordatorio de reserva", { body: texto });
  } else if (Notification.permission !== "denied") {
    Notification.requestPermission().then(function (permiso) {
      if (permiso === "granted") {
        new Notification("Recordatorio de reserva", { body: texto });
      }
    });
  }
}

// Funcion general para realizar peticiones HTTP al backend utilizando fetch y formato JSON
async function llamarApi(ruta, metodo, cuerpo) {
  var urlCompleta = URL_BASE_API + ruta;

  var opcionesDePeticion = {
    method: metodo,
    headers: {
      "Content-Type": "application/json"
    }
  };

  if (cuerpo !== null && cuerpo !== undefined) {
    opcionesDePeticion.body = JSON.stringify(cuerpo);
  }

  var respuestaDelServidor = await fetch(urlCompleta, opcionesDePeticion);

  var datosDeRespuesta = null;
  var textoDeRespuesta = await respuestaDelServidor.text();
  if (textoDeRespuesta !== "") {
    datosDeRespuesta = JSON.parse(textoDeRespuesta);
  }

  if (!respuestaDelServidor.ok) {
    var mensajeDeError = "Ocurrio un error al comunicarse con el servidor";
    if (datosDeRespuesta !== null && datosDeRespuesta.mensaje) {
      mensajeDeError = datosDeRespuesta.mensaje;
    }
    var errorLanzado = new Error(mensajeDeError);
    errorLanzado.codigoEstado = respuestaDelServidor.status;
    throw errorLanzado;
  }

  return datosDeRespuesta;
}

// Muestra una alerta visual dentro de un elemento contenedor aplicando la clase segun el tipo de mensaje
function mostrarMensajeEnElemento(elemento, texto, tipo) {
  elemento.textContent = texto;
  elemento.className = "mensaje mensaje-" + tipo;
}

// Limpia un contenedor dinamico y dibuja un parrafo informativo para estados de carga o listas vacias
function mostrarAvisoEnContenedor(contenedor, texto) {
  contenedor.textContent = "";
  var parrafoAviso = crearElemento("p", texto, "mensaje mensaje-informacion");
  contenedor.appendChild(parrafoAviso);
}

// Funcion auxiliar que crea un elemento HTML asignando opcionalmente su texto y clase CSS
function crearElemento(etiqueta, texto, clase) {
  var elemento = document.createElement(etiqueta);
  if (texto !== null && texto !== undefined) {
    elemento.textContent = texto;
  }
  if (clase !== null && clase !== undefined) {
    elemento.className = clase;
  }
  return elemento;
}