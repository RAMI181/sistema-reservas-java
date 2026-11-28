// Script de la pagina de administracion y seguimiento de reservas
// Permite al cliente cancelar sus citas y al dueno de negocio confirmarlas o cancelarlas

document.addEventListener("DOMContentLoaded", function () {
  var usuarioActual = verificarSesion();
  if (usuarioActual === null) {
    return;
  }

  configurarBotonCerrarSesion();

  var elementoMensajeReservas = document.getElementById("mensaje-reservas");
  var seccionSelectorNegocio = document.getElementById("seccion-selector-negocio");
  var selectorNegocio = document.getElementById("selector-negocio");
  var contenedorTablaReservas = document.getElementById("contenedor-tabla-reservas");
  var tituloTablaReservas = document.getElementById("titulo-tabla-reservas");

  // Configura la vista inicial segun el rol del usuario autenticado
  if (usuarioActual.rol === "CLIENTE") {
    tituloTablaReservas.textContent = "Mis reservas";
    cargarReservasDelCliente();
  } else if (usuarioActual.rol === "NEGOCIO") {
    tituloTablaReservas.textContent = "Reservas del negocio seleccionado";
    seccionSelectorNegocio.style.display = "block";
    cargarNegociosDelDuenoParaSelector();

    selectorNegocio.addEventListener("change", function () {
      cargarReservasDelNegocioSeleccionado();
    });
  } else {
    mostrarMensajeEnElemento(
      elementoMensajeReservas,
      "El rol del usuario no es valido para ver reservas",
      "error"
    );
  }

  // Carga en el selector desplegable los negocios pertenecientes al propietario
  async function cargarNegociosDelDuenoParaSelector() {
    selectorNegocio.textContent = "";
    var opcionCargando = crearElemento("option", "Cargando negocios");
    opcionCargando.value = "";
    selectorNegocio.appendChild(opcionCargando);

    try {
      var listaDeNegociosDelDueno = await llamarApi(
        "/negocios?usuarioId=" + usuarioActual.id,
        "GET",
        null
      );

      selectorNegocio.textContent = "";

      if (listaDeNegociosDelDueno === null || listaDeNegociosDelDueno.length === 0) {
        var opcionSinNegocios = crearElemento("option", "No tienes negocios registrados");
        opcionSinNegocios.value = "";
        selectorNegocio.appendChild(opcionSinNegocios);

        mostrarAvisoEnContenedor(contenedorTablaReservas, "No hay negocios para mostrar reservas");
        return;
      }

      for (var indiceNegocio = 0; indiceNegocio < listaDeNegociosDelDueno.length; indiceNegocio++) {
        var negocioActual = listaDeNegociosDelDueno[indiceNegocio];
        var opcionNegocio = crearElemento("option", negocioActual.nombre);
        opcionNegocio.value = negocioActual.id;
        selectorNegocio.appendChild(opcionNegocio);
      }

      cargarReservasDelNegocioSeleccionado();
    } catch (error) {
      selectorNegocio.textContent = "";
      mostrarMensajeEnElemento(elementoMensajeReservas, error.message, "error");
    }
  }

  // Consulta las reservas agendadas por el cliente autenticado
  async function cargarReservasDelCliente() {
    mostrarAvisoEnContenedor(contenedorTablaReservas, "Cargando");
    try {
      var listaDeReservas = await llamarApi(
        "/reservas?clienteId=" + usuarioActual.id,
        "GET",
        null
      );
      mostrarTablaDeReservas(listaDeReservas);
    } catch (error) {
      contenedorTablaReservas.textContent = "";
      mostrarMensajeEnElemento(elementoMensajeReservas, error.message, "error");
    }
  }

  // Consulta las reservas recibidas por el negocio elegido en el selector
  async function cargarReservasDelNegocioSeleccionado() {
    var identificadorNegocioSeleccionado = selectorNegocio.value;
    if (identificadorNegocioSeleccionado === "") {
      contenedorTablaReservas.textContent = "";
      return;
    }

    mostrarAvisoEnContenedor(contenedorTablaReservas, "Cargando");
    try {
      var listaDeReservas = await llamarApi(
        "/reservas?negocioId=" + identificadorNegocioSeleccionado,
        "GET",
        null
      );
      mostrarTablaDeReservas(listaDeReservas);
    } catch (error) {
      contenedorTablaReservas.textContent = "";
      mostrarMensajeEnElemento(elementoMensajeReservas, error.message, "error");
    }
  }

  // Construye y renderiza la tabla HTML con las reservas y sus botones de accion
  function mostrarTablaDeReservas(listaDeReservas) {
    contenedorTablaReservas.textContent = "";

    if (listaDeReservas === null || listaDeReservas.length === 0) {
      mostrarAvisoEnContenedor(contenedorTablaReservas, "No hay reservas para mostrar");
      return;
    }

    var tablaReservas = document.createElement("table");
    var encabezadoTabla = document.createElement("thead");
    var filaEncabezado = document.createElement("tr");

    var columnaPrincipal = usuarioActual.rol === "CLIENTE" ? "Negocio" : "Cliente";
    var titulosColumnas = [columnaPrincipal, "Servicio", "Fecha", "Hora", "Estado", "Acciones"];

    for (var indiceTitulo = 0; indiceTitulo < titulosColumnas.length; indiceTitulo++) {
      filaEncabezado.appendChild(crearElemento("th", titulosColumnas[indiceTitulo]));
    }
    encabezadoTabla.appendChild(filaEncabezado);
    tablaReservas.appendChild(encabezadoTabla);

    var cuerpoTabla = document.createElement("tbody");

    for (var indiceReserva = 0; indiceReserva < listaDeReservas.length; indiceReserva++) {
      var reservaActual = listaDeReservas[indiceReserva];
      var filaReserva = document.createElement("tr");

      var nombrePersonaONegocio = usuarioActual.rol === "CLIENTE"
        ? reservaActual.nombreNegocio
        : reservaActual.nombreCliente;

      filaReserva.appendChild(crearElemento("td", nombrePersonaONegocio));
      filaReserva.appendChild(crearElemento("td", reservaActual.nombreServicio));
      filaReserva.appendChild(crearElemento("td", reservaActual.fecha));

      var bloqueHorario = formatearHoraCorta(reservaActual.horaInicio) + " - " + formatearHoraCorta(reservaActual.horaFin);
      filaReserva.appendChild(crearElemento("td", bloqueHorario));

      var celdaEstado = document.createElement("td");
      var claseEstado = "estado-" + reservaActual.estado.toLowerCase();
      celdaEstado.appendChild(crearElemento("span", reservaActual.estado, "estado-reserva " + claseEstado));
      filaReserva.appendChild(celdaEstado);

      var celdaAcciones = document.createElement("td");
      var contenedorAcciones = crearElemento("div", null, "acciones-reserva");
      agregarBotonesDeAccionSegunRol(contenedorAcciones, reservaActual);
      celdaAcciones.appendChild(contenedorAcciones);
      filaReserva.appendChild(celdaAcciones);

      cuerpoTabla.appendChild(filaReserva);
    }

    tablaReservas.appendChild(cuerpoTabla);
    contenedorTablaReservas.appendChild(tablaReservas);
  }

  // Extrae los primeros cinco caracteres de la hora en formato HH:MM
  function formatearHoraCorta(horaCompleta) {
    if (horaCompleta === null || horaCompleta === undefined) {
      return "";
    }
    return String(horaCompleta).substring(0, 5);
  }

  // Crea un boton reutilizable para cambiar el estado de una reserva
  function crearBotonAccionReserva(texto, clase, idReserva, nuevoEstado) {
    var boton = crearElemento("button", texto, clase);
    boton.addEventListener("click", function () {
      cambiarEstadoDeReserva(idReserva, nuevoEstado);
    });
    return boton;
  }

  // Agrega los botones de confirmar o cancelar segun el rol del usuario y el estado actual
  function agregarBotonesDeAccionSegunRol(contenedorAcciones, reservaActual) {
    if (reservaActual.estado === "CANCELADA") {
      contenedorAcciones.textContent = "Sin acciones";
      return;
    }

    if (usuarioActual.rol === "NEGOCIO" && reservaActual.estado === "PENDIENTE") {
      contenedorAcciones.appendChild(
        crearBotonAccionReserva("Confirmar", "boton-exito", reservaActual.id, "CONFIRMADA")
      );
    }

    // Tanto cliente como negocio pueden cancelar reservas en estado PENDIENTE o CONFIRMADA
    contenedorAcciones.appendChild(
      crearBotonAccionReserva("Cancelar", "boton-peligro", reservaActual.id, "CANCELADA")
    );
  }

  // Envia la peticion PUT al backend para actualizar el estado y recarga la tabla
  async function cambiarEstadoDeReserva(identificadorReserva, nuevoEstado) {
    try {
      mostrarMensajeEnElemento(elementoMensajeReservas, "Actualizando reserva", "informacion");
      await llamarApi(
        "/reservas?id=" + identificadorReserva + "&estado=" + nuevoEstado,
        "PUT",
        null
      );
      mostrarMensajeEnElemento(elementoMensajeReservas, "Reserva actualizada correctamente", "exito");

      if (usuarioActual.rol === "CLIENTE") {
        await cargarReservasDelCliente();
      } else if (usuarioActual.rol === "NEGOCIO") {
        await cargarReservasDelNegocioSeleccionado();
      }
    } catch (error) {
      mostrarMensajeEnElemento(elementoMensajeReservas, error.message, "error");
    }
  }
});