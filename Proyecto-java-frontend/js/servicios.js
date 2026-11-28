// Script de la pagina de servicios de un negocio
// Permite al propietario agregar prestaciones en pesos colombianos COP o al cliente agendar una reserva

document.addEventListener("DOMContentLoaded", function () {
  var usuarioActual = verificarSesion();
  if (usuarioActual === null) {
    return;
  }

  configurarBotonCerrarSesion();

  var elementoMensajeServicios = document.getElementById("mensaje-servicios");
  var seccionAgregarServicio = document.getElementById("seccion-agregar-servicio");
  var formularioAgregarServicio = document.getElementById("formulario-agregar-servicio");
  var campoPrecioServicio = document.getElementById("precio-servicio");
  var contenedorListaServicios = document.getElementById("contenedor-lista-servicios");

  // Extrae el identificador del negocio desde los parametros de la URL
  var parametrosDeLaUrl = new URLSearchParams(window.location.search);
  var identificadorNegocio = parseInt(parametrosDeLaUrl.get("negocioId"), 10);

  if (isNaN(identificadorNegocio)) {
    mostrarMensajeEnElemento(
      elementoMensajeServicios,
      "No se indico un negocio valido en la direccion",
      "error"
    );
    contenedorListaServicios.textContent = "";
    return;
  }

  // Convierte el texto ingresado en el campo precio a un numero entero en pesos colombianos
  function convertirPrecioCopANumero(textoPrecio) {
    var soloDigitos = String(textoPrecio).replace(/[^0-9]/g, "");
    if (soloDigitos === "") {
      return NaN;
    }
    return parseInt(soloDigitos, 10);
  }

  // Formatea un valor numerico como moneda colombiana COP utilizando comas para miles
  function formatearMonedaCop(valorNumerico) {
    var entero = Math.round(Number(valorNumerico));
    var textoFormateado = String(entero).replace(/\B(?=(\d{3})+(?!\d))/g, ",");
    return "$ " + textoFormateado + " COP";
  }

  // Muestra el formulario de creacion de servicios cuando el usuario es dueno de negocio
  if (usuarioActual.rol === "NEGOCIO") {
    seccionAgregarServicio.style.display = "block";

    // Formatea visualmente con separadores mientras el usuario escribe el monto en COP
    campoPrecioServicio.addEventListener("input", function () {
      var numeroLimpio = convertirPrecioCopANumero(campoPrecioServicio.value);
      if (isNaN(numeroLimpio)) {
        campoPrecioServicio.value = "";
      } else {
        campoPrecioServicio.value = String(numeroLimpio).replace(/\B(?=(\d{3})+(?!\d))/g, ",");
      }
    });

    formularioAgregarServicio.addEventListener("submit", async function (evento) {
      evento.preventDefault();

      var precioEnPesos = convertirPrecioCopANumero(campoPrecioServicio.value);
      if (isNaN(precioEnPesos) || precioEnPesos < 0) {
        mostrarMensajeEnElemento(elementoMensajeServicios, "Ingresa un precio valido en pesos COP", "error");
        return;
      }

      var datosParaCrearServicio = {
        negocioId: identificadorNegocio,
        nombre: document.getElementById("nombre-servicio").value.trim(),
        duracionMin: parseInt(document.getElementById("duracion-servicio").value, 10),
        precio: precioEnPesos
      };

      try {
        mostrarMensajeEnElemento(elementoMensajeServicios, "Agregando servicio", "informacion");
        await llamarApi("/servicios", "POST", datosParaCrearServicio);
        mostrarMensajeEnElemento(elementoMensajeServicios, "Servicio agregado correctamente", "exito");
        formularioAgregarServicio.reset();
        await cargarServiciosDelNegocio();
      } catch (error) {
        mostrarMensajeEnElemento(elementoMensajeServicios, error.message, "error");
      }
    });
  }

  // Consulta al backend los servicios registrados para el negocio actual
  async function cargarServiciosDelNegocio() {
    mostrarAvisoEnContenedor(contenedorListaServicios, "Cargando");

    try {
      var listaDeServicios = await llamarApi(
        "/servicios?negocioId=" + identificadorNegocio,
        "GET",
        null
      );
      mostrarListaDeServicios(listaDeServicios);
    } catch (error) {
      contenedorListaServicios.textContent = "";
      mostrarMensajeEnElemento(elementoMensajeServicios, error.message, "error");
    }
  }

  // Renderiza las tarjetas de servicios y adjunta el formulario de reserva si el usuario es cliente
  function mostrarListaDeServicios(listaDeServicios) {
    contenedorListaServicios.textContent = "";

    if (listaDeServicios === null || listaDeServicios.length === 0) {
      mostrarAvisoEnContenedor(contenedorListaServicios, "No hay servicios para mostrar");
      return;
    }

    var listaTarjetas = crearElemento("div", null, "lista-tarjetas");

    for (var indiceServicio = 0; indiceServicio < listaDeServicios.length; indiceServicio++) {
      var servicioActual = listaDeServicios[indiceServicio];
      var tarjetaServicio = crearElemento("div", null, "item-tarjeta");

      tarjetaServicio.appendChild(crearElemento("h3", servicioActual.nombre));
      tarjetaServicio.appendChild(crearElemento("p", "Duracion: " + servicioActual.duracionMin + " minutos"));
      tarjetaServicio.appendChild(crearElemento("p", "Precio: " + formatearMonedaCop(servicioActual.precio)));

      if (usuarioActual.rol === "CLIENTE") {
        tarjetaServicio.appendChild(crearFormularioReservaServicio(servicioActual));
      }

      listaTarjetas.appendChild(tarjetaServicio);
    }

    contenedorListaServicios.appendChild(listaTarjetas);
  }

  // Construye un grupo de etiqueta y campo de entrada reutilizable para el formulario de reserva
  function crearCampoFormulario(textoEtiqueta, tipoEntrada) {
    var grupo = crearElemento("div", null, "grupo-formulario");
    var etiqueta = crearElemento("label", textoEtiqueta);
    var campo = document.createElement("input");
    campo.type = tipoEntrada;
    campo.required = true;
    grupo.appendChild(etiqueta);
    grupo.appendChild(campo);
    return { grupo: grupo, campo: campo };
  }

  // Genera el formulario de seleccion de fecha y hora para agendar una cita sobre un servicio
  function crearFormularioReservaServicio(servicioActual) {
    var contenedorFormulario = document.createElement("div");
    var formularioReserva = document.createElement("form");

    var grupoFecha = crearCampoFormulario("Fecha", "date");
    var grupoHora = crearCampoFormulario("Hora", "time");

    var botonReservar = crearElemento("button", "Reservar");
    botonReservar.type = "submit";

    var mensajeReservaServicio = document.createElement("div");

    formularioReserva.appendChild(grupoFecha.grupo);
    formularioReserva.appendChild(grupoHora.grupo);
    formularioReserva.appendChild(botonReservar);

    formularioReserva.addEventListener("submit", async function (evento) {
      evento.preventDefault();

      var datosParaCrearReserva = {
        clienteId: usuarioActual.id,
        servicioId: servicioActual.id,
        fecha: grupoFecha.campo.value,
        horaInicio: grupoHora.campo.value
      };

      try {
        mostrarMensajeEnElemento(mensajeReservaServicio, "Creando reserva", "informacion");
        await llamarApi("/reservas", "POST", datosParaCrearReserva);
        mostrarMensajeEnElemento(mensajeReservaServicio, "Reserva creada correctamente", "exito");
        formularioReserva.reset();
      } catch (error) {
        if (error.codigoEstado === 409) {
          mostrarMensajeEnElemento(
            mensajeReservaServicio,
            "Ese horario ya esta ocupado elige otro",
            "error"
          );
        } else {
          mostrarMensajeEnElemento(mensajeReservaServicio, error.message, "error");
        }
      }
    });

    contenedorFormulario.appendChild(formularioReserva);
    contenedorFormulario.appendChild(mensajeReservaServicio);
    return contenedorFormulario;
  }

  // Carga inicial al abrir la pagina
  cargarServiciosDelNegocio();
});