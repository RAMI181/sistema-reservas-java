package com.reservas.modelo;

// Clase modelo que representa un registro de la tabla usuarios en la base de datos
// Encapsula los datos personales, credenciales de acceso y el rol asignado (CLIENTE o NEGOCIO)
public class Usuario {

    // Atributos privados que corresponden directamente a las columnas de la tabla usuarios
    private int id;
    private String nombre;
    private String email;
    private String password;
    private String rol;

    // Constructor vacio requerido por la libreria Gson para instanciar y deserializar el objeto desde JSON
    public Usuario() {
    }

    // Retorna el identificador primario unico del usuario
    public int getId() {
        return id;
    }

    // Asigna el identificador primario unico del usuario
    public void setId(int id) {
        this.id = id;
    }

    // Retorna el nombre completo del usuario registrado
    public String getNombre() {
        return nombre;
    }

    // Asigna el nombre completo del usuario registrado
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // Retorna el correo electronico utilizado como identificador de inicio de sesion
    public String getEmail() {
        return email;
    }

    // Asigna el correo electronico utilizado como identificador de inicio de sesion
    public void setEmail(String email) {
        this.email = email;
    }

    // Retorna la contrasena asociada a la cuenta del usuario
    public String getPassword() {
        return password;
    }

    // Asigna la contrasena asociada a la cuenta del usuario
    public void setPassword(String password) {
        this.password = password;
    }

    // Retorna el rol del usuario dentro de la plataforma (CLIENTE o NEGOCIO)
    public String getRol() {
        return rol;
    }

    // Asigna el rol del usuario dentro de la plataforma (CLIENTE o NEGOCIO)
    public void setRol(String rol) {
        this.rol = rol;
    }
}