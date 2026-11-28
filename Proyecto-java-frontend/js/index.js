// Script del menu principal del sistema
// Muestra el saludo personalizado y construye los enlaces de navegacion segun el rol del usuario

document.addEventListener("DOMContentLoaded", function () {
  // Verifica que exista una sesion activa antes de cargar la interfaz
  var usuarioActual = verificarSesion();
  if (usuarioActual === null) {
    return;
  }

  // Activa la funcionalidad del boton para cerrar sesion
  configurarBotonCerrarSesion();

  var elementoSaludoUsuario = document.getElementById("saludo-usuario");
  var elementoMensajeMenu = document.getElementById("mensaje-menu");
  var contenedorOpcionesMenu = document.getElementById("contenedor-opciones-menu");

  // Muestra el nombre y el perfil asignado al usuario autenticado
  elementoSaludoUsuario.textContent =
    "Hola " + usuarioActual.nombre + " tu rol es " + usuarioActual.rol;

  contenedorOpcionesMenu.textContent = "";

  // Define las rutas disponibles dependiendo de si el perfil corresponde a cliente o dueno de negocio
  var opcionesDisponibles = [];
  if (usuarioActual.rol === "CLIENTE") {
    opcionesDisponibles = [
      { texto: "Buscar negocios", destino: "negocios.html", clase: "boton" },
      { texto: "Mis reservas", destino: "reservas.html", clase: "boton boton-secundario" }
    ];
  } else if (usuarioActual.rol === "NEGOCIO") {
    opcionesDisponibles = [
      { texto: "Mis negocios", destino: "negocios.html", clase: "boton" },
      { texto: "Reservas de mis negocios", destino: "reservas.html", clase: "boton boton-secundario" }
    ];
  } else {
    mostrarMensajeEnElemento(
      elementoMensajeMenu,
      "El rol del usuario no es valido para mostrar opciones",
      "error"
    );
    return;
  }

  // Construye dinamicamente los botones de navegacion en el contenedor principal
  var contenedorEnlaces = crearElemento("div", null, "acciones-reserva");
  for (var indice = 0; indice < opcionesDisponibles.length; indice++) {
    var opcionActual = opcionesDisponibles[indice];
    var enlace = crearElemento("a", opcionActual.texto, opcionActual.clase);
    enlace.href = opcionActual.destino;
    contenedorEnlaces.appendChild(enlace);
  }

  contenedorOpcionesMenu.appendChild(contenedorEnlaces);
});