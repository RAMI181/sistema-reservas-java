// Script de la pagina de inicio de sesion
// Envia las credenciales al backend para autenticar al usuario y guardar su sesion local

document.addEventListener("DOMContentLoaded", function () {
  // Si el usuario ya inicio sesion previamente lo envia directo al menu principal
  if (redirigirSiHaySesion()) {
    return;
  }

  var formularioLogin = document.getElementById("formulario-login");
  var elementoMensajeLogin = document.getElementById("mensaje-login");

  // Escucha el envio del formulario de acceso
  formularioLogin.addEventListener("submit", async function (evento) {
    evento.preventDefault();

    var datosParaIniciarSesion = {
      email: document.getElementById("correo-electronico").value.trim(),
      password: document.getElementById("contrasena").value
    };

    try {
      mostrarMensajeEnElemento(elementoMensajeLogin, "Iniciando sesion", "informacion");
      var usuarioAutenticado = await llamarApi("/login", "POST", datosParaIniciarSesion);
      guardarUsuarioEnSesion(usuarioAutenticado);
      window.location.href = "index.html";
    } catch (error) {
      mostrarMensajeEnElemento(elementoMensajeLogin, error.message, "error");
    }
  });
});