package com.reservas.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// Clase utilitaria encargada de gestionar la conexion JDBC y ejecutar operaciones SQL comunes
// Centraliza la apertura de conexiones, inserciones con llave generada y consultas de listado o busqueda
public class ConexionBD {

    // Interfaz funcional para asignar parametros a una sentencia preparada
    @FunctionalInterface
    public interface AsignadorParametros {
        void asignar(PreparedStatement sentencia) throws SQLException;
    }

    // Interfaz funcional para transformar una fila del ResultSet en un objeto del modelo
    @FunctionalInterface
    public interface MapeadorFila<T> {
        T mapear(ResultSet resultado) throws SQLException;
    }

    // Abre y retorna una nueva conexion activa hacia PostgreSQL leyendo las variables de entorno
    public static Connection obtenerConexion() throws SQLException {
        String url = System.getenv("DB_URL");
        String usuario = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        if (url == null || usuario == null || password == null) {
            throw new SQLException("Faltan variables de entorno: DB_URL, DB_USER o DB_PASSWORD");
        }

        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontro el driver de PostgreSQL");
        }

        return DriverManager.getConnection(url, usuario, password);
    }

    // Ejecuta una sentencia INSERT y retorna el identificador primario generado por la base de datos
    public static int ejecutarInsercionConId(String sql, AsignadorParametros asignador) throws SQLException {
        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (asignador != null) {
                asignador.asignar(sentencia);
            }
            sentencia.executeUpdate();

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getInt("id");
                }
            }
        }
        return 0;
    }

    // Ejecuta una consulta SELECT y transforma todas las filas obtenidas en una lista tipada
    public static <T> List<T> consultarLista(String sql, AsignadorParametros asignador, MapeadorFila<T> mapeador)
            throws SQLException {
        List<T> lista = new ArrayList<>();
        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            if (asignador != null) {
                asignador.asignar(sentencia);
            }
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    lista.add(mapeador.mapear(resultado));
                }
            }
        }
        return lista;
    }

    // Ejecuta una consulta SELECT esperando un unico registro o retorna null si no existe coincidencia
    public static <T> T consultarUno(String sql, AsignadorParametros asignador, MapeadorFila<T> mapeador)
            throws SQLException {
        List<T> resultados = consultarLista(sql, asignador, mapeador);
        return resultados.isEmpty() ? null : resultados.get(0);
    }
}