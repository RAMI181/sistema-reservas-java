package com.reservas.modelo;

// Clase modelo que representa un registro de la tabla servicios en la base de datos
// Encapsula los datos de cada prestacion ofrecida por un negocio junto con su duracion y costo
public class Servicio {

    // Atributos privados que corresponden a las columnas de la tabla servicios
    // duracionMin almacena el tiempo estimado en minutos para calcular automaticamente la hora de fin de cada cita
    private int id;
    private int negocioId;
    private String nombre;
    private int duracionMin;
    private double precio;

    // Constructor vacio requerido para instanciar el objeto y permitir el mapeo desde JSON y JDBC
    public Servicio() {
    }

    // Retorna el identificador primario unico del servicio
    public int getId() {
        return id;
    }

    // Asigna el identificador primario unico del servicio
    public void setId(int id) {
        this.id = id;
    }

    // Retorna el identificador del negocio que ofrece este servicio (llave foranea hacia negocios)
    public int getNegocioId() {
        return negocioId;
    }

    // Asigna el identificador del negocio propietario del servicio
    public void setNegocioId(int negocioId) {
        this.negocioId = negocioId;
    }

    // Retorna el nombre descriptivo del servicio ofrecido
    public String getNombre() {
        return nombre;
    }

    // Asigna el nombre descriptivo del servicio ofrecido
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // Retorna la duracion estimada del servicio expresada en minutos
    public int getDuracionMin() {
        return duracionMin;
    }

    // Asigna la duracion estimada del servicio expresada en minutos
    public void setDuracionMin(int duracionMin) {
        this.duracionMin = duracionMin;
    }

    // Retorna el valor monetario o tarifa cobrada por el servicio
    public double getPrecio() {
        return precio;
    }

    // Asigna el valor monetario o tarifa cobrada por el servicio
    public void setPrecio(double precio) {
        this.precio = precio;
    }
}