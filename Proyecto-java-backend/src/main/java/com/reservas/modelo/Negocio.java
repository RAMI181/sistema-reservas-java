package com.reservas.modelo;

// Clase modelo que representa un registro de la tabla negocios en la base de datos
// Encapsula la informacion basica de cada establecimiento y la referencia a su propietario
public class Negocio {

    // Atributos privados que corresponden a las columnas de la tabla negocios
    private int id;
    private int usuarioId;
    private String nombre;
    private String categoria;
    private String direccion;
    private String descripcion;

    // Constructor vacio requerido para instanciar el objeto y permitir la serializacion o mapeo desde JSON y JDBC
    public Negocio() {
    }

    // Retorna el identificador primario unico del negocio
    public int getId() {
        return id;
    }

    // Asigna el identificador primario unico del negocio
    public void setId(int id) {
        this.id = id;
    }

    // Retorna el identificador del usuario dueno del negocio (llave foranea hacia usuarios)
    public int getUsuarioId() {
        return usuarioId;
    }

    // Asigna el identificador del usuario dueno del negocio
    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    // Retorna el nombre comercial del negocio
    public String getNombre() {
        return nombre;
    }

    // Asigna el nombre comercial del negocio
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // Retorna la categoria o sector al que pertenece el negocio
    public String getCategoria() {
        return categoria;
    }

    // Asigna la categoria o sector al que pertenece el negocio
    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    // Retorna la direccion fisica donde se ubica el establecimiento
    public String getDireccion() {
        return direccion;
    }

    // Asigna la direccion fisica donde se ubica el establecimiento
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    // Retorna la descripcion detallada de los servicios o caracteristicas del negocio
    public String getDescripcion() {
        return descripcion;
    }

    // Asigna la descripcion detallada de los servicios o caracteristicas del negocio
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}