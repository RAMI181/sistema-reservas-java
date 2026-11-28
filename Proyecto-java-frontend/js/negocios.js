// Script de la pagina de gestion y consulta de negocios
// Muestra el catalogo completo a clientes o permite registrar establecimientos propios a duenos

document.addEventListener("DOMContentLoaded", function () {
  var usuarioActual = verificarSesion();
  if (usuarioActual === null) {
    return;
  }

  configurarBotonCerrarSesion();

  var elementoMensajeNegocios = document.getElementById("mensaje-negocios");
  var seccionCrearNegocio = document.getElementById("seccion-crear-negocio");
  var formularioCrearNegocio = document.getElementById("formulario-crear-negocio");
  var selectorCategoria = document.getElementById("categoria-negocio");
  var campoDireccion = document.getElementById("direccion-negocio");
  var botonVerMapa = document.getElementById("boton-ver-mapa");
  var visorMapa = document.getElementById("visor-mapa-negocio");
  var contenedorListaNegocios = document.getElementById("contenedor-lista-negocios");
  var tituloListaNegocios = document.getElementById("titulo-lista-negocios");

  // Actualiza el iframe de Google Maps con la direccion ingresada por el usuario
  function actualizarVistaPreviaMapa() {
    var direccionTexto = campoDireccion.value.trim();
    var consultaMapa = direccionTexto !== "" ? direccionTexto : "Bucaramanga Santander";
    visorMapa.src = "https://maps.google.com/maps?q=" + encodeURIComponent(consultaMapa) + "&t=&z=16&ie=UTF8&iwloc=&output=embed";
  }

  // Habilita el formulario de creacion unicamente cuando el usuario tiene rol NEGOCIO
  if (usuarioActual.rol === "NEGOCIO") {
    seccionCrearNegocio.style.display = "block";
    tituloListaNegocios.textContent = "Mis negocios";
    sincronizarCategoriasExistentes();

    botonVerMapa.addEventListener("click", actualizarVistaPreviaMapa);
    campoDireccion.addEventListener("change", actualizarVistaPreviaMapa);

    formularioCrearNegocio.addEventListener("submit", async function (evento) {
      evento.preventDefault();

      var categoriaElegida = selectorCategoria.value.trim();
      if (categoriaElegida === "") {
        mostrarMensajeEnElemento(elementoMensajeNegocios, "Debes seleccionar una categoria", "error");
        return;
      }

      var datosParaCrearNegocio = {
        usuarioId: usuarioActual.id,
        nombre: document.getElementById("nombre-negocio").value.trim(),
        categoria: categoriaElegida,
        direccion: campoDireccion.value.trim(),
        descripcion: document.getElementById("descripcion-negocio").value.trim()
      };

      try {
        mostrarMensajeEnElemento(elementoMensajeNegocios, "Creando negocio", "informacion");
        await llamarApi("/negocios", "POST", datosParaCrearNegocio);
        mostrarMensajeEnElemento(elementoMensajeNegocios, "Negocio creado correctamente", "exito");
        formularioCrearNegocio.reset();
        actualizarVistaPreviaMapa();
        await cargarNegociosSegunRol();
      } catch (error) {
        mostrarMensajeEnElemento(elementoMensajeNegocios, error.message, "error");
      }
    });
  } else {
    tituloListaNegocios.textContent = "Todos los negocios disponibles";
  }

  // Consulta todos los negocios registrados para incorporar al selector cualquier categoria existente sin duplicar por tildes
  async function sincronizarCategoriasExistentes() {
    try {
      var todosLosNegocios = await llamarApi("/negocios", "GET", null);
      if (todosLosNegocios === null) {
        return;
      }

      function normalizarTexto(texto) {
        return texto.trim().toLowerCase().normalize("NFD").replace(/[\u0300-\u036f]/g, "");
      }

      var categoriasEnSelect = {};
      for (var i = 0; i < selectorCategoria.options.length; i++) {
        var valorOpcion = selectorCategoria.options[i].value;
        if (valorOpcion !== "") {
          categoriasEnSelect[normalizarTexto(valorOpcion)] = true;
        }
      }

      for (var j = 0; j < todosLosNegocios.length; j++) {
        var categoriaNegocio = todosLosNegocios[j].categoria;
        if (categoriaNegocio && categoriaNegocio.trim() !== "") {
          var limpio = categoriaNegocio.trim();
          var clave = normalizarTexto(limpio);
          if (!categoriasEnSelect[clave]) {
            var textoVisible = limpio.charAt(0).toUpperCase() + limpio.slice(1);
            var nuevaOpcion = crearElemento("option", textoVisible);
            nuevaOpcion.value = textoVisible;
            selectorCategoria.appendChild(nuevaOpcion);
            categoriasEnSelect[clave] = true;
          }
        }
      }
    } catch (error) {
      // Si falla la carga auxiliar se conservan las categorias base definidas en el HTML
    }
  }

  // Consulta en el backend los negocios filtrados por propietario o el listado general
  async function cargarNegociosSegunRol() {
    mostrarAvisoEnContenedor(contenedorListaNegocios, "Cargando");

    try {
      var rutaConsulta = usuarioActual.rol === "NEGOCIO"
        ? "/negocios?usuarioId=" + usuarioActual.id
        : "/negocios";

      var listaDeNegocios = await llamarApi(rutaConsulta, "GET", null);
      mostrarListaDeNegocios(listaDeNegocios);
    } catch (error) {
      contenedorListaNegocios.textContent = "";
      mostrarMensajeEnElemento(elementoMensajeNegocios, error.message, "error");
    }
  }

  // Construye las tarjetas visuales de cada negocio dentro del contenedor principal
  function mostrarListaDeNegocios(listaDeNegocios) {
    contenedorListaNegocios.textContent = "";

    if (listaDeNegocios === null || listaDeNegocios.length === 0) {
      mostrarAvisoEnContenedor(contenedorListaNegocios, "No hay negocios para mostrar");
      return;
    }

    var listaTarjetas = crearElemento("div", null, "lista-tarjetas");

    for (var indiceNegocio = 0; indiceNegocio < listaDeNegocios.length; indiceNegocio++) {
      var negocioActual = listaDeNegocios[indiceNegocio];
      var tarjetaNegocio = crearElemento("div", null, "item-tarjeta");

      tarjetaNegocio.appendChild(crearElemento("h3", negocioActual.nombre));
      tarjetaNegocio.appendChild(crearElemento("p", "Categoria: " + negocioActual.categoria));
      tarjetaNegocio.appendChild(crearElemento("p", "Direccion: " + negocioActual.direccion));
      tarjetaNegocio.appendChild(crearElemento("p", "Descripcion: " + negocioActual.descripcion));

      // Contenedor con botones para ver servicios y abrir ubicacion en Google Maps
      var contenedorBotones = crearElemento("div", null, "acciones-reserva");

      var textoBoton = usuarioActual.rol === "NEGOCIO" ? "Gestionar servicios" : "Ver servicios";
      var enlaceServicios = crearElemento("a", textoBoton, "boton");
      enlaceServicios.href = "servicios.html?negocioId=" + negocioActual.id;
      contenedorBotones.appendChild(enlaceServicios);

      var enlaceMapa = crearElemento("a", "Ver en Google Maps", "boton boton-secundario");
      enlaceMapa.href = "https://www.google.com/maps/search/?api=1&query=" + encodeURIComponent(negocioActual.direccion);
      enlaceMapa.target = "_blank";
      enlaceMapa.rel = "noopener noreferrer";
      contenedorBotones.appendChild(enlaceMapa);

      tarjetaNegocio.appendChild(contenedorBotones);
      listaTarjetas.appendChild(tarjetaNegocio);
    }

    contenedorListaNegocios.appendChild(listaTarjetas);
  }

  // Carga inicial al abrir la pagina
  cargarNegociosSegunRol();
});