package com.reservas.modelo;

// Clase modelo que representa un registro de la tabla reservas en la base de datos
// Encapsula los datos de la cita programada junto con campos descriptivos obtenidos mediante uniones JOIN
public class Reserva {

    // Atributos privados que corresponden directamente a las columnas de la tabla reservas
    // La fecha y las horas se almacenan como texto (formato YYYY-MM-DD y HH:mm) para simplificar la serializacion JSON
    private int id;
    private int clienteId;
    private int servicioId;
    private String fecha;
    private String horaInicio;
    private String horaFin;
    private String estado;

    // Atributos auxiliares que no pertenecen fisicamente a la tabla reservas
    // Se cargan al consultar listados para evitar peticiones adicionales desde el frontend
    private String nombreServicio;
    private String nombreNegocio;
    private String nombreCliente;

    // Constructor vacio requerido para instanciar el objeto y permitir el mapeo desde JSON y JDBC
    public Reserva() {
    }

    // Retorna el identificador primario unico de la reserva
    public int getId() {
        return id;
    }

    // Asigna el identificador primario unico de la reserva
    public void setId(int id) {
        this.id = id;
    }

    // Retorna el identificador del usuario cliente que solicito la reserva (llave foranea hacia usuarios)
    public int getClienteId() {
        return clienteId;
    }

    // Asigna el identificador del usuario cliente que solicito la reserva
    public void setClienteId(int clienteId) {
        this.clienteId = clienteId;
    }

    // Retorna el identificador del servicio reservado (llave foranea hacia servicios)
    public int getServicioId() {
        return servicioId;
    }

    // Asigna el identificador del servicio reservado
    public void setServicioId(int servicioId) {
        this.servicioId = servicioId;
    }

    // Retorna la fecha programada de la reserva en formato texto YYYY-MM-DD
    public String getFecha() {
        return fecha;
    }

    // Asigna la fecha programada de la reserva
    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    // Retorna la hora de inicio del bloque reservado en formato texto HH:mm
    public String getHoraInicio() {
        return horaInicio;
    }

    // Asigna la hora de inicio del bloque reservado
    public void setHoraInicio(String horaInicio) {
        this.horaInicio = horaInicio;
    }

    // Retorna la hora de finalizacion del bloque reservado en formato texto HH:mm
    public String getHoraFin() {
        return horaFin;
    }

    // Asigna la hora de finalizacion del bloque reservado
    public void setHoraFin(String horaFin) {
        this.horaFin = horaFin;
    }

    // Retorna el estado actual de la reserva (PENDIENTE, CONFIRMADA o CANCELADA)
    public String getEstado() {
        return estado;
    }

    // Asigna el estado actual de la reserva
    public void setEstado(String estado) {
        this.estado = estado;
    }

    // Retorna el nombre descriptivo del servicio asociado a la reserva
    public String getNombreServicio() {
        return nombreServicio;
    }

    // Asigna el nombre descriptivo del servicio asociado a la reserva
    public void setNombreServicio(String nombreServicio) {
        this.nombreServicio = nombreServicio;
    }

    // Retorna el nombre comercial del negocio que presta el servicio reservado
    public String getNombreNegocio() {
        return nombreNegocio;
    }

    // Asigna el nombre comercial del negocio que presta el servicio reservado
    public void setNombreNegocio(String nombreNegocio) {
        this.nombreNegocio = nombreNegocio;
    }

    // Retorna el nombre completo del cliente que realizo la reserva
    public String getNombreCliente() {
        return nombreCliente;
    }

    // Asigna el nombre completo del cliente que realizo la reserva
    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }
}