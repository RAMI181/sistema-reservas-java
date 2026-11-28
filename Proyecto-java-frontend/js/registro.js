// Script de la pagina de registro de cuentas
// Permite crear un perfil nuevo con rol CLIENTE o NEGOCIO en la base de datos

document.addEventListener("DOMContentLoaded", function () {
  // Si el usuario ya tiene sesion activa evita mostrar el formulario de registro
  if (redirigirSiHaySesion()) {
    return;
  }

  var formularioRegistro = document.getElementById("formulario-registro");
  var elementoMensajeRegistro = document.getElementById("mensaje-registro");

  // Escucha el envio del formulario para registrar una nueva cuenta
  formularioRegistro.addEventListener("submit", async function (evento) {
    evento.preventDefault();

    var datosParaRegistrarUsuario = {
      nombre: document.getElementById("nombre-completo").value.trim(),
      email: document.getElementById("correo-electronico").value.trim(),
      password: document.getElementById("contrasena").value,
      rol: document.getElementById("rol-usuario").value
    };

    try {
      mostrarMensajeEnElemento(elementoMensajeRegistro, "Registrando usuario", "informacion");
      await llamarApi("/usuarios", "POST", datosParaRegistrarUsuario);

      mostrarMensajeEnElemento(
        elementoMensajeRegistro,
        "Registro exitoso ahora seras redirigido a iniciar sesion",
        "exito"
      );

      // Espera un segundo y medio antes de redirigir al formulario de acceso
      setTimeout(function () {
        window.location.href = "login.html";
      }, 1500);
    } catch (error) {
      mostrarMensajeEnElemento(elementoMensajeRegistro, error.message, "error");
    }
  });
});